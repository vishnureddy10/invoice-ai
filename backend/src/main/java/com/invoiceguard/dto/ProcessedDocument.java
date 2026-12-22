package com.invoiceguard.dto;

import java.util.List;
import java.util.stream.Collectors;

import com.invoiceguard.enums.DocumentType;
import com.invoiceguard.enums.PageProcessingMode;

public record ProcessedDocument(

    DocumentType documentType,

    int pageCount,

    List<ProcessedPage> pages

) {

    public String getCombinedText() {

        return pages.stream()

            .filter(page -> page.text() != null
                         && !page.text().isBlank())

            .map(page -> "--- PAGE "
                    + page.pageNumber()
                    + " ---\n"
                    + page.text())

            .collect(Collectors.joining("\n\n"));
    }

    public boolean requiresVision() {

        return pages.stream()

            .anyMatch(page ->
                page.processingMode()
                    == PageProcessingMode.VISION);
    }
}