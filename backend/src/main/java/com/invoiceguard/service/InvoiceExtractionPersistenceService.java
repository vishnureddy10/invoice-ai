package com.invoiceguard.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.invoiceguard.dto.InvoiceExtractionResponse;
import com.invoiceguard.entity.Invoice;
import com.invoiceguard.entity.InvoiceLineItem;
import com.invoiceguard.enums.AuditAction;
import com.invoiceguard.enums.InvoiceStatus;
import com.invoiceguard.exceptions.InvoiceNotFoundException;
import com.invoiceguard.exceptions.InvalidInvoiceStateException;
import com.invoiceguard.repository.InvoiceRepository;



@Service
public class InvoiceExtractionPersistenceService {

    public InvoiceExtractionPersistenceService(InvoiceRepository invoiceRepository, AuditService auditService) {
		super();
		this.invoiceRepository = invoiceRepository;
		this.auditService = auditService;
	}

	private final InvoiceRepository invoiceRepository;

    private final AuditService auditService;

    @Transactional
    public void startExtraction(Long id) {

        Invoice invoice = findInvoice(id);

        if (invoice.getStatus()
                != InvoiceStatus.DOCUMENT_PROCESSED) {

            throw new InvalidInvoiceStateException(
                    "Invoice is not ready for AI extraction");
        }

        invoice.setStatus(InvoiceStatus.PROCESSING);

        invoice.setProcessingError(null);

        auditService.log(
            invoice,
            AuditAction.EXTRACTION_STARTED,
            "SYSTEM",
            "AI extraction started"
        );
    }

    @Transactional
    public void saveExtraction(
            Long id,
            InvoiceExtractionResponse response) {

        Invoice invoice = findInvoice(id);

        validateState(invoice);

        invoice.setVendorName(response.vendorName());

        invoice.setInvoiceNumber(response.invoiceNumber());

        invoice.setInvoiceDate(response.invoiceDate());

        invoice.setDueDate(response.dueDate());

        invoice.setCurrency(response.currency());

        invoice.setSubtotal(response.subtotal());

        invoice.setTaxAmount(response.taxAmount());

        invoice.setDiscountAmount(response.discountAmount());

        invoice.setShippingAmount(response.shippingAmount());

        invoice.setTotalAmount(response.totalAmount());

        invoice.getLineItems().clear();

        int lineNumber = 1;

        if (response.lineItems() != null) {

            for (var extracted : response.lineItems()) {

                InvoiceLineItem item =
                        new InvoiceLineItem();

                item.setLineNumber(lineNumber++);

                item.setDescription(extracted.description());

                item.setQuantity(extracted.quantity());

                item.setUnitPrice(extracted.unitPrice());

                item.setAmount(extracted.amount());

                item.setSourcePage(extracted.sourcePage());

                item.setSourceEvidence(
                        extracted.sourceEvidence());

                invoice.addLineItem(item);
            }
        }

        invoice.setStatus(InvoiceStatus.EXTRACTED);

        auditService.log(
            invoice,
            AuditAction.EXTRACTION_COMPLETED,
            "SYSTEM",
            "Invoice information extracted using AI"
        );
    }

    @Transactional
    public void failExtraction(Long id) {

        Invoice invoice = findInvoice(id);

        validateState(invoice);

        invoice.setStatus(InvoiceStatus.FAILED);

        invoice.setProcessingError(
                "AI extraction failed. Human review required.");

        auditService.log(
            invoice,
            AuditAction.EXTRACTION_FAILED,
            "SYSTEM",
            "AI extraction failed"
        );
    }

    private Invoice findInvoice(Long id) {

        return invoiceRepository.findById(id)

            .orElseThrow(() ->
                new InvoiceNotFoundException(id));
    }

    private void validateState(Invoice invoice) {

        if (invoice.getStatus()
                != InvoiceStatus.PROCESSING) {

            throw new InvalidInvoiceStateException(
                    "Invoice is not undergoing AI extraction");
        }
    }
}