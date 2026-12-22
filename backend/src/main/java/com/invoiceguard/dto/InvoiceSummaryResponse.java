package com.invoiceguard.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.invoiceguard.enums.InvoiceStatus;

public record InvoiceSummaryResponse(

    Long id,

    String originalFileName,

    String vendorName,

    String invoiceNumber,

    LocalDate invoiceDate,

    String currency,

    BigDecimal totalAmount,

    InvoiceStatus status,

    Instant createdAt

) {}