package com.invoiceguard.service;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.invoiceguard.dto.ProcessedDocument;
import com.invoiceguard.entity.Invoice;
import com.invoiceguard.enums.AuditAction;
import com.invoiceguard.enums.InvoiceStatus;
import com.invoiceguard.exceptions.InvoiceNotFoundException;
import com.invoiceguard.exceptions.InvalidInvoiceStateException;
import com.invoiceguard.repository.InvoiceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvoiceProcessingStateService {

	private final InvoiceRepository invoiceRepository;

	private final AuditService auditService;

	@Transactional
	public Invoice startProcessing(Long id) {

		Invoice invoice = findInvoice(id);

		if (invoice.getStatus() != InvoiceStatus.UPLOADED) {

			throw new InvalidInvoiceStateException("Invoice cannot be processed in state: " + invoice.getStatus());
		}

		invoice.setStatus(InvoiceStatus.DOCUMENT_PROCESSING);

		invoice.setProcessingError(null);

		auditService.log(

				invoice, AuditAction.DOCUMENT_PROCESSING_STARTED, "SYSTEM", "Document processing started");

		return invoice;
	}

	@Transactional
	public void completeProcessing(Long id, ProcessedDocument document) {

		Invoice invoice = findInvoice(id);

		validateProcessingState(invoice);

		invoice.setDocumentType(document.documentType());

		invoice.setPageCount(document.pageCount());

		invoice.setVisionRequired(document.requiresVision());

		invoice.setExtractedText(document.getCombinedText());

		invoice.setDocumentProcessedAt(Instant.now());

		invoice.setStatus(InvoiceStatus.DOCUMENT_PROCESSED);

		auditService.log(

				invoice, AuditAction.DOCUMENT_PROCESSING_COMPLETED, "SYSTEM",
				"Document type: " + document.documentType());
	}

	@Transactional
	public void failProcessing(Long id, String message) {

		Invoice invoice = findInvoice(id);

		validateProcessingState(invoice);

		invoice.setStatus(InvoiceStatus.FAILED);

		invoice.setProcessingError(message);

		auditService.log(

				invoice, AuditAction.DOCUMENT_PROCESSING_FAILED, "SYSTEM", message);
	}

	private Invoice findInvoice(Long id) {

		return invoiceRepository.findById(id)

				.orElseThrow(() -> new InvoiceNotFoundException(id));
	}

	private void validateProcessingState(Invoice invoice) {

		if (invoice.getStatus() != InvoiceStatus.DOCUMENT_PROCESSING) {

			throw new InvalidInvoiceStateException("Invoice is not being processed");
		}
	}
}