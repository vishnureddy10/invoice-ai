package com.invoiceguard.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.invoiceguard.dto.InvoiceExtractionResponse;
import com.invoiceguard.dto.InvoiceUploadResponse;
import com.invoiceguard.dto.InvoiceWorkflowResponse;
import com.invoiceguard.dto.ProcessedDocument;
import com.invoiceguard.entity.Invoice;
import com.invoiceguard.enums.InvoiceStatus;
import com.invoiceguard.exceptions.InvoiceNotFoundException;
import com.invoiceguard.repository.InvoiceRepository;

@Service
public class InvoiceWorkflowService {

	public InvoiceWorkflowService(InvoiceVerificationService verificationService,
			InvoiceAiExtractionService aiExtractionService,
			InvoiceExtractionPersistenceService extractionPersistenceService, InvoiceUploadService uploadService,
			InvoiceDocumentService documentService, InvoiceRepository invoiceRepository) {
		super();
		this.verificationService = verificationService;
		this.aiExtractionService = aiExtractionService;
		this.extractionPersistenceService = extractionPersistenceService;
		this.uploadService = uploadService;
		this.documentService = documentService;
		this.invoiceRepository = invoiceRepository;
	}

	private final InvoiceVerificationService verificationService;

	private final InvoiceAiExtractionService aiExtractionService;

	private final InvoiceExtractionPersistenceService extractionPersistenceService;

	private final InvoiceUploadService uploadService;

	private final InvoiceDocumentService documentService;

	private final InvoiceRepository invoiceRepository;

	public InvoiceWorkflowResponse execute(MultipartFile file) {

		// Phase 3: Upload and persist invoice
		InvoiceUploadResponse uploaded = uploadService.uploadInvoice(file);

		// Stop processing if duplicate
		if (uploaded.duplicate()) {

			return new InvoiceWorkflowResponse(

					uploaded.id(), uploaded.originalFileName(), InvoiceStatus.POTENTIAL_DUPLICATE, true,
					uploaded.matchingInvoiceIds(), null, null, null, "Duplicate invoice requires human review");
		}

		try {

			// Phase 4: Automatically process document
			ProcessedDocument document = documentService.processInvoice(uploaded.id());
			// Phase 5: Start AI extraction

			extractionPersistenceService.startExtraction(uploaded.id());

			try {

				InvoiceExtractionResponse extracted = aiExtractionService.extract(document);

				if (extracted == null) {

					throw new IllegalStateException("AI returned an empty response");
				}

				extractionPersistenceService.saveExtraction(uploaded.id(), extracted);

			} catch (RuntimeException e) {
				e.printStackTrace();

				extractionPersistenceService.failExtraction(uploaded.id());

				throw e;
			}
			// Phase 6: Verify extracted invoice

			InvoiceStatus finalStatus = verificationService.verifyInvoice(uploaded.id());

			return new InvoiceWorkflowResponse(uploaded.id(), uploaded.originalFileName(), finalStatus,
					finalStatus == InvoiceStatus.POTENTIAL_DUPLICATE, uploaded.matchingInvoiceIds(),

					document.documentType(),

					document.pageCount(),

					document.requiresVision(),

					"Invoice verification completed: " + finalStatus);

		} catch (RuntimeException e) {

			Invoice invoice = invoiceRepository.findById(uploaded.id())

					.orElseThrow(() -> new InvoiceNotFoundException(uploaded.id()));

			// Return a failure response only if the
			// failure state was successfully persisted.
			if (invoice.getStatus() != InvoiceStatus.FAILED) {

				throw e;
			}

			return new InvoiceWorkflowResponse(

					uploaded.id(), uploaded.originalFileName(), invoice.getStatus(), false,
					uploaded.matchingInvoiceIds(), invoice.getDocumentType(), invoice.getPageCount(),
					invoice.getVisionRequired(), invoice.getProcessingError());
		}

	}
}