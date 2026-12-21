package com.invoiceguard.service;

import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.invoiceguard.dto.InvoiceUploadResponse;
import com.invoiceguard.entity.Invoice;
import com.invoiceguard.entity.ValidationIssue;
import com.invoiceguard.enums.AuditAction;
import com.invoiceguard.enums.InvoiceFileType;
import com.invoiceguard.enums.InvoiceStatus;
import com.invoiceguard.enums.IssueType;
import com.invoiceguard.enums.Severity;
import com.invoiceguard.exceptions.FileStorageException;
import com.invoiceguard.repository.InvoiceRepository;
import com.invoiceguard.util.FileHashUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceUploadService {

    private final FileValidationService validationService;

    private final FileStorageService storageService;

    private final InvoiceRepository invoiceRepository;

    private final AuditService auditService;

    private final TransactionTemplate transactionTemplate;

    public InvoiceUploadResponse uploadInvoice(
            MultipartFile file) {

        // 1. Validate metadata
        validationService.validateMetadata(file);

        // 2. Read file content
        byte[] content = readFile(file);

        // 3. Validate actual file signature
        InvoiceFileType fileType =
                validationService.validateContent(
                        file.getOriginalFilename(),
                        content
                );

        // 4. Generate SHA-256 hash
        String fileHash =
                FileHashUtil.generateSHA256(content);

        // 5. Store file
        String storedFilename =
                storageService.store(content, fileType);

        try {

            // 6. Execute database transaction
            return transactionTemplate.execute(status ->

                persistInvoice(
                        file.getOriginalFilename(),
                        storedFilename,
                        fileHash,
                        fileType
                )
            );

        } catch (RuntimeException exception) {

            // Compensating cleanup
            try {

                storageService.delete(storedFilename);

            } catch (RuntimeException cleanupException) {

                exception.addSuppressed(cleanupException);

                log.error(
                    "Failed to clean up stored invoice {}",
                    storedFilename,
                    cleanupException
                );
            }

            throw exception;
        }
    }

    private InvoiceUploadResponse persistInvoice(
            String originalFilename,
            String storedFilename,
            String fileHash,
            InvoiceFileType fileType) {

        // 7. Find matching files
        List<Invoice> existingInvoices =
                invoiceRepository.findByFileHash(fileHash);

        boolean duplicate = !existingInvoices.isEmpty();

        List<Long> matchingIds = existingInvoices
                .stream()
                .map(Invoice::getId)
                .toList();

        // 8. Prepare invoice entity
        Invoice invoice = new Invoice();

        invoice.setOriginalFileName(originalFilename);
        invoice.setFilePath(storedFilename);
        invoice.setFileHash(fileHash);
        invoice.setContentType(fileType.getContentType());

        invoice.setStatus(
                duplicate
                    ? InvoiceStatus.POTENTIAL_DUPLICATE
                    : InvoiceStatus.UPLOADED
        );

        // 9. Record duplicate issue
        if (duplicate) {

            ValidationIssue issue = new ValidationIssue();

            issue.setIssueType(IssueType.DUPLICATE_FILE);
            issue.setSeverity(Severity.ERROR);
            issue.setFieldName("fileHash");

            issue.setMessage(
                "Identical invoice file already exists. "
                + "Matching invoice IDs: " + matchingIds
            );

            invoice.addValidationIssue(issue);
        }

        // 10. Persist invoice and validation issues
        Invoice saved =
                invoiceRepository.saveAndFlush(invoice);

        // 11. Record audit event
        auditService.log(
                saved,
                AuditAction.INVOICE_UPLOADED,
                "DEMO_CLERK",
                "Invoice uploaded successfully"
        );

        if (duplicate) {

            auditService.log(
                    saved,
                    AuditAction.DUPLICATE_DETECTED,
                    "SYSTEM",
                    "Matching invoice IDs: " + matchingIds
            );
        }

        // 12. Return response
        return new InvoiceUploadResponse(

                saved.getId(),
                saved.getOriginalFileName(),
                saved.getContentType(),
                saved.getStatus(),
                duplicate,
                matchingIds,

                duplicate
                    ? "Identical invoice detected. "
                      + "Human review required."
                    : "Invoice uploaded successfully.",

                saved.getCreatedAt()
        );
    }

    private byte[] readFile(MultipartFile file) {

        try {

            return file.getBytes();

        } catch (IOException e) {

            throw new FileStorageException(
                    "Could not read uploaded invoice", e);
        }
    }
}