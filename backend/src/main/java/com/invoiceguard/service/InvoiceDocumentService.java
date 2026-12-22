package com.invoiceguard.service;

import org.springframework.stereotype.Service;

import com.invoiceguard.dto.ProcessedDocument;
import com.invoiceguard.entity.Invoice;
import com.invoiceguard.exceptions.DocumentProcessingException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class InvoiceDocumentService {

    private final InvoiceProcessingStateService stateService;

    private final DocumentProcessingService documentService;

    public ProcessedDocument processInvoice(Long id) {

        // Transaction 1
        Invoice invoice =
                stateService.startProcessing(id);

        try {

            // Outside transaction
            ProcessedDocument document =
                    documentService.process(invoice);

            // Transaction 2
            stateService.completeProcessing(id, document);

            return document;

        } catch (RuntimeException e) {

            String message =
                    e instanceof DocumentProcessingException

                    ? e.getMessage()

                    : "Unexpected document processing failure";

            try {

                stateService.failProcessing(id, message);

            } catch (RuntimeException stateException) {

                e.addSuppressed(stateException);

                log.error(
                    "Unable to persist failure state for invoice {}",
                    id,
                    stateException
                );

                throw e;
            }

            log.error(
                    "Document processing failed for invoice {}",
                    id,
                    e
            );

            throw e;
        }
    }

	public InvoiceDocumentService(InvoiceProcessingStateService stateService,
			DocumentProcessingService documentService) {
		super();
		this.stateService = stateService;
		this.documentService = documentService;
	}
}