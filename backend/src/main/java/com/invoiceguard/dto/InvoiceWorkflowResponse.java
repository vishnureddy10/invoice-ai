package com.invoiceguard.dto;

import java.util.List;

import com.invoiceguard.enums.DocumentType;
import com.invoiceguard.enums.InvoiceStatus;

public record InvoiceWorkflowResponse(

    Long invoiceId,

    String originalFileName,

    InvoiceStatus status,

    boolean duplicate,

    List<Long> matchingInvoiceIds,

    DocumentType documentType,

    Integer pageCount,

    Boolean visionRequired,

    String message

) {}