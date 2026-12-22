package com.invoiceguard.service;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.invoiceguard.entity.Invoice;
import com.invoiceguard.entity.InvoiceLineItem;
import com.invoiceguard.entity.ValidationIssue;
import com.invoiceguard.enums.*;
import com.invoiceguard.exceptions.InvoiceNotFoundException;
import com.invoiceguard.exceptions.InvalidInvoiceStateException;
import com.invoiceguard.repository.InvoiceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvoiceVerificationService {

	private final InvoiceRepository invoiceRepository;

	private final AuditService auditService;

	private static final BigDecimal TOLERANCE = new BigDecimal("0.01");

	@Transactional
	public InvoiceStatus verifyInvoice(Long id) {

		Invoice invoice = invoiceRepository.findById(id).orElseThrow(() -> new InvoiceNotFoundException(id));

		if (invoice.getStatus() != InvoiceStatus.EXTRACTED) {

			throw new InvalidInvoiceStateException("Invoice is not ready for verification");
		}

		// 1. Mandatory fields
		validateMandatoryFields(invoice);

		validateNonNegativeAmounts(invoice);

		validateLineItems(invoice);

		validateSubtotal(invoice);

		validateGrandTotal(invoice);

		// 5. Duplicate detection
		boolean fileDuplicate = checkFileDuplicate(invoice);

		boolean businessDuplicate = checkDuplicate(invoice);

		boolean duplicate = fileDuplicate || businessDuplicate;
		// Assign final status
		boolean hasIssues = invoice.getValidationIssues().stream()
				.anyMatch(issue -> !issue.isResolved() && issue.getSeverity() != Severity.INFO);

		if (duplicate) {

			invoice.setStatus(InvoiceStatus.POTENTIAL_DUPLICATE);

		} else if (hasIssues) {

			invoice.setStatus(InvoiceStatus.NEEDS_REVIEW);

		} else {

			invoice.setStatus(InvoiceStatus.READY_FOR_APPROVAL);
		}

		auditService.log(invoice, AuditAction.VALIDATION_COMPLETED, "SYSTEM",
				"Verification completed: " + invoice.getStatus());

		return invoice.getStatus();
	}

	private boolean isBlank(String value) {

		return value == null || value.isBlank();
	}

	private void validateMandatoryFields(Invoice invoice) {
		if (!isBlank(invoice.getCurrency())) {

		    try {

		        java.util.Currency.getInstance(invoice.getCurrency());

		    } catch (IllegalArgumentException e) {

		        addIssue(

		            invoice,
		            IssueType.UNSUPPORTED_CURRENCY,
		            "currency",
		            "Invalid currency code"
		        );
		    }
		}

		if (isBlank(invoice.getVendorName())) {

			addIssue(invoice, IssueType.MISSING_FIELD, "vendorName", "Vendor name is missing");
		}

		if (isBlank(invoice.getInvoiceNumber())) {

			addIssue(invoice, IssueType.MISSING_FIELD, "invoiceNumber", "Invoice number is missing");
		}

		if (invoice.getInvoiceDate() == null) {

			addIssue(invoice, IssueType.MISSING_FIELD, "invoiceDate", "Invoice date is missing");
		}

		if (isBlank(invoice.getCurrency())) {

			addIssue(invoice, IssueType.MISSING_FIELD, "currency", "Currency is missing");
		}

		if (invoice.getTotalAmount() == null) {

			addIssue(invoice, IssueType.MISSING_FIELD, "totalAmount", "Total amount is missing");
		}

		if (invoice.getInvoiceDate() != null && invoice.getDueDate() != null
				&& invoice.getDueDate().isBefore(invoice.getInvoiceDate())) {

			addIssue(invoice, IssueType.INVALID_DATE, "dueDate", "Due date is before invoice date");
		}
	}

	private void validateLineItems(Invoice invoice) {

		if (invoice.getLineItems().isEmpty()) {

			addIssue(invoice, IssueType.MISSING_FIELD, "lineItems", "No line items extracted");

			return;
		}

		for (InvoiceLineItem item : invoice.getLineItems()) {

			String field = "lineItems[" + item.getLineNumber() + "]";

			if (item.getQuantity() == null || item.getUnitPrice() == null || item.getAmount() == null) {

				addIssue(invoice, IssueType.MISSING_FIELD, field, "Line item information is missing");

				continue;
			}
			if (item.getQuantity().signum() <= 0 || item.getUnitPrice().signum() < 0 || item.getAmount().signum() < 0) {

				addIssue(

						invoice, IssueType.INVALID_AMOUNT, field, "Invalid quantity or negative line-item amount");
			}

			BigDecimal expected = item.getQuantity().multiply(item.getUnitPrice());

			if (!amountMatches(expected, item.getAmount())) {

				addIssue(invoice, IssueType.LINE_ITEM_MISMATCH, field,
						"Expected amount: " + expected + ", Actual amount: " + item.getAmount());
			}
		}
	}

	private void validateSubtotal(Invoice invoice) {

		if (invoice.getSubtotal() == null) {

			addIssue(invoice, IssueType.MISSING_FIELD, "subtotal", "Subtotal is missing");

			return;
		}

		if (invoice.getLineItems().isEmpty()) {

			return;
		}

		boolean missingAmount = invoice.getLineItems().stream().anyMatch(item -> item.getAmount() == null);

		if (missingAmount) {

			return;
		}

		BigDecimal expectedSubtotal = invoice.getLineItems()

				.stream()

				.map(InvoiceLineItem::getAmount)

				.reduce(BigDecimal.ZERO, BigDecimal::add);

		if (!amountMatches(expectedSubtotal, invoice.getSubtotal())) {

			addIssue(invoice, IssueType.SUBTOTAL_MISMATCH, "subtotal",
					"Expected subtotal: " + expectedSubtotal + ", Actual subtotal: " + invoice.getSubtotal());
		}
	}

	private void validateGrandTotal(Invoice invoice) {

		if (invoice.getSubtotal() == null || invoice.getTotalAmount() == null) {

			return;
		}

		BigDecimal expectedTotal = invoice.getSubtotal()

				.add(zeroIfNull(invoice.getTaxAmount()))

				.add(zeroIfNull(invoice.getShippingAmount()))

				.subtract(zeroIfNull(invoice.getDiscountAmount()));

		if (!amountMatches(expectedTotal, invoice.getTotalAmount())) {

			addIssue(invoice, IssueType.TOTAL_MISMATCH, "totalAmount",
					"Expected total: " + expectedTotal + ", Actual total: " + invoice.getTotalAmount());
		}
	}

	private BigDecimal zeroIfNull(BigDecimal value) {

		return value == null ? BigDecimal.ZERO : value;
	}

	private boolean checkDuplicate(Invoice invoice) {

		String vendor = normalize(invoice.getVendorName());

		String number = normalize(invoice.getInvoiceNumber());

		invoice.setNormalizedVendorName(vendor);

		invoice.setNormalizedInvoiceNumber(number);

		if (vendor == null || number == null) {

			return false;
		}

		boolean duplicate = invoiceRepository

				.findByNormalizedVendorNameAndNormalizedInvoiceNumber(vendor, number)

				.stream()

				.anyMatch(existing ->

				!Objects.equals(existing.getId(), invoice.getId())

						&& existing.getStatus() != InvoiceStatus.REJECTED);

		if (duplicate) {

			addIssue(invoice, IssueType.DUPLICATE_INVOICE, "invoiceNumber",
					"An invoice with the same vendor " + "and invoice number already exists");

			auditService.log(invoice, AuditAction.DUPLICATE_DETECTED, "SYSTEM",
					"Vendor: " + vendor + ", Invoice: " + number);
		}

		return duplicate;
	}

	private String normalize(String value) {

		if (value == null || value.isBlank()) {

			return null;
		}

		return value.strip()

				.toLowerCase(Locale.ROOT)

				.replaceAll("\\s+", " ");
	}

	private boolean amountMatches(BigDecimal expected, BigDecimal actual) {

		return expected.subtract(actual)

				.abs()

				.compareTo(TOLERANCE) <= 0;
	}

	private void addIssue(Invoice invoice, IssueType type, String field, String message) {

		ValidationIssue issue = new ValidationIssue();

		issue.setIssueType(type);

		issue.setSeverity(Severity.ERROR);

		issue.setFieldName(field);

		issue.setMessage(message);

		invoice.addValidationIssue(issue);
	}

	private void supersedePreviousIssues(Invoice invoice) {

		for (ValidationIssue issue : invoice.getValidationIssues()) {

			boolean rechecked = switch (issue.getIssueType()) {

			case MISSING_FIELD, INVALID_DATE, INVALID_AMOUNT, LINE_ITEM_MISMATCH, SUBTOTAL_MISMATCH, TOTAL_MISMATCH,
					DUPLICATE_FILE, DUPLICATE_INVOICE, UNSUPPORTED_CURRENCY ->
				true;

			default -> false;
			};

			if (!issue.isResolved() && rechecked) {

				issue.setResolved(true);
				issue.setResolvedBy("SYSTEM");
				issue.setResolvedAt(java.time.Instant.now());

				issue.setResolutionNote("Superseded by a new verification run");
			}
		}
	}

	private boolean checkFileDuplicate(Invoice invoice) {

		boolean duplicate = invoiceRepository

				.findByFileHash(invoice.getFileHash())

				.stream()

				.anyMatch(existing ->

				!Objects.equals(existing.getId(), invoice.getId())

						&& existing.getStatus() != InvoiceStatus.REJECTED);

		if (duplicate) {

			addIssue(

					invoice, IssueType.DUPLICATE_FILE, "fileHash", "An identical invoice file already exists");
		}

		return duplicate;
	}

	private void validateNonNegativeAmounts(Invoice invoice) {

		BigDecimal[] amounts = {

				invoice.getSubtotal(), invoice.getTaxAmount(), invoice.getShippingAmount(), invoice.getDiscountAmount(),
				invoice.getTotalAmount() };

		for (BigDecimal amount : amounts) {

			if (amount != null && amount.signum() < 0) {

				addIssue(

						invoice, IssueType.INVALID_AMOUNT, "amounts", "Negative invoice amounts require review");

				break;
			}
		}
	}

}