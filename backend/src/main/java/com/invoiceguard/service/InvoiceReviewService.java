package com.invoiceguard.service;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.invoiceguard.dto.InvoiceSummaryResponse;
import com.invoiceguard.dto.InvoiceDetailResponse;

import com.invoiceguard.entity.Invoice;
import com.invoiceguard.entity.InvoiceLineItem;
import com.invoiceguard.entity.ValidationIssue;

import com.invoiceguard.enums.*;

import com.invoiceguard.exceptions.InvoiceNotFoundException;
import com.invoiceguard.exceptions.InvalidInvoiceStateException;

import com.invoiceguard.repository.InvoiceRepository;
import com.invoiceguard.repository.AuditLogRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvoiceReviewService {

	private final InvoiceRepository invoiceRepository;

	private final AuditLogRepository auditLogRepository;

	private final FileStorageService storageService;

	private final AuditService auditService;

	// 1. Retrieve all invoices

	@Transactional(readOnly = true)
	public List<InvoiceSummaryResponse> getAllInvoices() {

		return invoiceRepository.findAll(

				Sort.by(Sort.Direction.DESC, "createdAt", "id")

		).stream()

				.map(invoice -> new InvoiceSummaryResponse(

						invoice.getId(), invoice.getOriginalFileName(), invoice.getVendorName(),
						invoice.getInvoiceNumber(), invoice.getInvoiceDate(), invoice.getCurrency(),
						invoice.getTotalAmount(), invoice.getStatus(), invoice.getCreatedAt()

				)).toList();
	}

	// 2. Retrieve complete invoice details

	@Transactional(readOnly = true)
	public InvoiceDetailResponse getInvoiceDetails(Long id) {

		Invoice invoice = findInvoice(id);

		var lineItems = invoice.getLineItems()

				.stream()

				.sorted(Comparator.comparing(InvoiceLineItem::getLineNumber,
						Comparator.nullsLast(Comparator.naturalOrder())))

				.map(item -> new InvoiceDetailResponse.LineItem(

						item.getId(), item.getLineNumber(), item.getDescription(), item.getQuantity(),
						item.getUnitPrice(), item.getAmount(), item.getSourcePage(), item.getSourceEvidence()

				)).toList();

		var validationIssues = invoice.getValidationIssues()

				.stream()

				.map(issue -> new InvoiceDetailResponse.Issue(

						issue.getId(), issue.getIssueType(), issue.getSeverity(), issue.getFieldName(),
						issue.getMessage(), issue.isResolved()

				)).toList();

		var auditLogs = auditLogRepository

				.findByInvoice_IdOrderByCreatedAtAscIdAsc(id)

				.stream()

				.map(log -> new InvoiceDetailResponse.AuditEvent(

						log.getId(), log.getAction(), log.getPerformedBy(), log.getDetails(), log.getCreatedAt()

				)).toList();

		return new InvoiceDetailResponse(

				invoice.getId() ,invoice.getVersion(),invoice.getOriginalFileName(), invoice.getContentType(), invoice.getPageCount(),

				invoice.getVendorName(), invoice.getInvoiceNumber(), invoice.getInvoiceDate(), invoice.getDueDate(),
				invoice.getCurrency(),

				invoice.getSubtotal(), invoice.getTaxAmount(), invoice.getDiscountAmount(), invoice.getShippingAmount(),
				invoice.getTotalAmount(),

				invoice.getStatus(), invoice.getProcessingError(), invoice.getCreatedAt(),

				lineItems, validationIssues, auditLogs);
	}

	// 3. Retrieve original invoice file

	@Transactional(readOnly = true)
	public StoredInvoiceFile getInvoiceFile(Long id) {

		Invoice invoice = findInvoice(id);

		Path path = storageService.getFilePath(invoice.getFilePath());

		return new StoredInvoiceFile(

				path, invoice.getOriginalFileName(), invoice.getContentType());
	}

	// 4. Update issue resolution

	@Transactional
	public void updateIssue(Long invoiceId, Long issueId, boolean resolved) {

		Invoice invoice = findInvoice(invoiceId);

		if (invoice.getStatus() == InvoiceStatus.APPROVED || invoice.getStatus() == InvoiceStatus.REJECTED) {

			throw new InvalidInvoiceStateException("Finalized invoices cannot be modified");
		}

		ValidationIssue issue = invoice.getValidationIssues()

				.stream()

				.filter(item -> item.getId().equals(issueId))

				.findFirst()

				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Validation issue not found"));

		if (issue.isResolved() == resolved) {
			return;
		}

		boolean duplicateIssue = switch (issue.getIssueType()) {

		case DUPLICATE_FILE, DUPLICATE_INVOICE, POSSIBLE_DUPLICATE -> true;

		default -> false;
		};

		// Blocking issues require correction and revalidation.

		if (resolved && (issue.getSeverity() == Severity.ERROR || duplicateIssue)) {

			throw new InvalidInvoiceStateException("Blocking issues require correction and revalidation");
		}

		issue.setResolved(resolved);

		issue.setResolvedBy(resolved ? "DEMO_CLERK" : null);

		issue.setResolvedAt(resolved ? Instant.now() : null);

		issue.setResolutionNote(resolved ? "Manually reviewed" : null);

		// Reopening a warning cannot leave the invoice marked ready.

		if (!resolved && issue.getSeverity() != Severity.INFO
				&& invoice.getStatus() == InvoiceStatus.READY_FOR_APPROVAL) {

			invoice.setStatus(InvoiceStatus.NEEDS_REVIEW);
		}

		auditService.log(

				invoice,

				resolved ? AuditAction.ISSUE_RESOLVED : AuditAction.ISSUE_REOPENED,

				"DEMO_CLERK",

				"Updated validation issue: " + issueId);
	}

	private Invoice findInvoice(Long id) {

		return invoiceRepository.findById(id)

				.orElseThrow(() -> new InvoiceNotFoundException(id));
	}

	public record StoredInvoiceFile(

			Path path, String originalFileName, String contentType

	) {
	}
}