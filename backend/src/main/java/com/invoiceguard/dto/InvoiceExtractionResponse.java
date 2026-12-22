package com.invoiceguard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record InvoiceExtractionResponse(

    String vendorName,

    String invoiceNumber,

    LocalDate invoiceDate,

    LocalDate dueDate,

    String currency,

    BigDecimal subtotal,

    BigDecimal taxAmount,

    BigDecimal discountAmount,

    BigDecimal shippingAmount,

    BigDecimal totalAmount,

    List<LineItem> lineItems

) {

    public record LineItem(

        String description,

        BigDecimal quantity,

        BigDecimal unitPrice,

        BigDecimal amount,

        Integer sourcePage,

        String sourceEvidence

    ) {}
}