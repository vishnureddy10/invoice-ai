package com.invoiceguard.service;

import java.nio.file.Path;

import org.springframework.stereotype.Service;

import com.invoiceguard.dto.ProcessedDocument;
import com.invoiceguard.entity.Invoice;
import com.invoiceguard.exceptions.DocumentProcessingException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentProcessingService {

    private final FileStorageService storageService;

    private final PdfProcessingService pdfProcessingService;

    private final ImageProcessingService imageProcessingService;

    public ProcessedDocument process(Invoice invoice) {

        Path filePath = storageService.getFilePath(
                invoice.getFilePath());

        return switch (invoice.getContentType()) {

            case "application/pdf" ->

                pdfProcessingService.process(filePath);

            case "image/png", "image/jpeg" ->

                imageProcessingService.process(filePath);

            default ->

                throw new DocumentProcessingException(
                        "Unsupported document type");
        };
    }
}