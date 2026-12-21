package com.invoiceguard.dto;

import java.time.Instant;
import java.util.List;

import com.invoiceguard.enums.InvoiceStatus;

public record InvoiceUploadResponse(

        Long id,

        String originalFileName,

        String contentType,

        InvoiceStatus status,

        boolean duplicate,

        List<Long> matchingInvoiceIds,

        String message,

        Instant createdAt

) {}