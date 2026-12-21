package com.invoiceguard.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum InvoiceFileType {

    PDF("pdf", "application/pdf"),

    PNG("png", "image/png"),

    JPEG("jpg", "image/jpeg");

    private final String extension;

    private final String contentType;
}