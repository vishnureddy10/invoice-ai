package com.invoiceguard.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.invoiceguard.enums.*;

public record InvoiceDetailResponse(

		Long id, Long version,String originalFileName, String contentType, Integer pageCount,

		String vendorName, String invoiceNumber, LocalDate invoiceDate, LocalDate dueDate, String currency,

		BigDecimal subtotal, BigDecimal taxAmount, BigDecimal discountAmount, BigDecimal shippingAmount,
		BigDecimal totalAmount,

		InvoiceStatus status, String processingError, Instant createdAt,

		List<LineItem> lineItems, List<Issue> validationIssues, List<AuditEvent> auditLogs

) {

	public record LineItem(

			Long id, Integer lineNumber, String description, BigDecimal quantity, BigDecimal unitPrice,
			BigDecimal amount, Integer sourcePage, String sourceEvidence

	) {
	}

	public record Issue(

			Long id, IssueType issueType, Severity severity, String fieldName, String message, boolean resolved

	) {
	}

	public record AuditEvent(

			Long id, AuditAction action, String performedBy, String details, Instant createdAt

	) {
	}
}