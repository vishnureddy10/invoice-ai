package com.invoiceguard.dto;

import com.invoiceguard.enums.PageProcessingMode;

public record ProcessedPage(

    int pageNumber,

    String text,

    byte[] imageBytes,

    String imageContentType,

    PageProcessingMode processingMode

) {}