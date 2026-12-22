package com.invoiceguard.service;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.invoiceguard.dto.InvoiceDetailResponse;
import com.invoiceguard.dto.InvoiceReviewRequest;

import com.invoiceguard.entity.Invoice;
import com.invoiceguard.entity.InvoiceLineItem;

import com.invoiceguard.enums.*;

import com.invoiceguard.exceptions.InvoiceNotFoundException;
import com.invoiceguard.exceptions.InvalidInvoiceStateException;

import com.invoiceguard.repository.InvoiceRepository;
import com.invoiceguard.util.FileHashUtil;

import lombok.RequiredArgsConstructor;

@Service

public class InvoiceDecisionService {

	private final InvoiceRepository invoiceRepository;

	private final InvoiceVerificationService verificationService;

	private final InvoiceReviewService reviewService;

	private final AuditService auditService;

	public InvoiceDecisionService(InvoiceRepository invoiceRepository, InvoiceVerificationService verificationService,
			InvoiceReviewService reviewService, AuditService auditService) {
		super();
		this.invoiceRepository = invoiceRepository;
		this.verificationService = verificationService;
		this.reviewService = reviewService;
		this.auditService = auditService;
	}

	@Transactional
	public InvoiceDetailResponse correctInvoice(

			Long id, InvoiceReviewRequest.Correction request) {

		Invoice invoice = findInvoice(id);

		validateVersion(invoice, request.version());

		if (!EnumSet.of(

				InvoiceStatus.EXTRACTED, InvoiceStatus.NEEDS_REVIEW, InvoiceStatus.READY_FOR_APPROVAL,
				InvoiceStatus.POTENTIAL_DUPLICATE

		).contains(invoice.getStatus())) {

			throw new InvalidInvoiceStateException("Invoice cannot be corrected in its current state");
		}

		String reason = request.reason().trim();

		change(invoice, "vendorName", invoice.getVendorName(), request.vendorName(), invoice::setVendorName, reason);

		change(invoice, "invoiceNumber", invoice.getInvoiceNumber(), request.invoiceNumber(), invoice::setInvoiceNumber,
				reason);

		change(invoice, "invoiceDate", invoice.getInvoiceDate(), request.invoiceDate(), invoice::setInvoiceDate,
				reason);

		change(invoice, "dueDate", invoice.getDueDate(), request.dueDate(), invoice::setDueDate, reason);

		String currency = request.currency() == null ? null : request.currency().trim().toUpperCase(Locale.ROOT);

		change(invoice, "currency", invoice.getCurrency(), currency, invoice::setCurrency, reason);

		change(invoice, "subtotal", invoice.getSubtotal(), request.subtotal(), invoice::setSubtotal, reason);

		change(invoice, "taxAmount", invoice.getTaxAmount(), request.taxAmount(), invoice::setTaxAmount, reason);

		change(invoice, "discountAmount", invoice.getDiscountAmount(), request.discountAmount(),
				invoice::setDiscountAmount, reason);

		change(invoice, "shippingAmount", invoice.getShippingAmount(), request.shippingAmount(),
				invoice::setShippingAmount, reason);

		change(invoice, "totalAmount", invoice.getTotalAmount(), request.totalAmount(), invoice::setTotalAmount,
				reason);

		replaceLineItems(invoice, request.lineItems(), reason);

		invoice.setStatus(InvoiceStatus.EXTRACTED);

		verificationService.verifyInvoice(id);

		invoiceRepository.flush();

		return reviewService.getInvoiceDetails(id);
	}

	// 2. Approve invoice

	@Transactional
	public InvoiceDetailResponse approveInvoice(

			Long id, InvoiceReviewRequest.Decision request) {

		Invoice invoice = findInvoice(id);

		validateVersion(invoice, request.version());

		validateConfirmation(request);

		if (invoice.getStatus() != InvoiceStatus.READY_FOR_APPROVAL) {

			throw new InvalidInvoiceStateException("Only verified invoices can be approved");
		}

		// Perform verification again before final approval.

		invoice.setStatus(InvoiceStatus.EXTRACTED);

		InvoiceStatus verifiedStatus = verificationService.verifyInvoice(id);

		if (verifiedStatus != InvoiceStatus.READY_FOR_APPROVAL) {

			// Persist new warnings instead of rolling them back.

			invoiceRepository.flush();

			return reviewService.getInvoiceDetails(id);
		}

		String vendor = invoice.getNormalizedVendorName();

		String number = invoice.getNormalizedInvoiceNumber();

		String identity = vendor.length() + ":" + vendor + number;

		String approvedKey = FileHashUtil.generateSHA256(

				identity.getBytes(StandardCharsets.UTF_8));

		invoice.setApprovedBusinessKey(approvedKey);

		invoice.setApprovedFileHash(invoice.getFileHash());

		invoice.setStatus(InvoiceStatus.APPROVED);

		auditService.log(

				invoice, AuditAction.INVOICE_APPROVED, "DEMO_CLERK", request.reason());

		invoiceRepository.flush();

		return reviewService.getInvoiceDetails(id);
	}

	// 3. Reject invoice

	@Transactional
	public InvoiceDetailResponse rejectInvoice(

			Long id, InvoiceReviewRequest.Decision request) {

		Invoice invoice = findInvoice(id);

		validateVersion(invoice, request.version());

		validateConfirmation(request);

		if (EnumSet.of(

				InvoiceStatus.APPROVED, InvoiceStatus.REJECTED, InvoiceStatus.PROCESSING,
				InvoiceStatus.DOCUMENT_PROCESSING

		).contains(invoice.getStatus())) {

			throw new InvalidInvoiceStateException("Invoice cannot be rejected in its current state");
		}

		invoice.setStatus(InvoiceStatus.REJECTED);

		auditService.log(

				invoice, AuditAction.INVOICE_REJECTED, "DEMO_CLERK", request.reason());

		invoiceRepository.flush();

		return reviewService.getInvoiceDetails(id);
	}

	// Helpers

	private Invoice findInvoice(Long id) {

		return invoiceRepository.findById(id)

				.orElseThrow(() -> new InvoiceNotFoundException(id));
	}

	private void validateVersion(Invoice invoice, Long version) {

		if (!Objects.equals(invoice.getVersion(), version)) {

			throw new InvalidInvoiceStateException("Invoice has changed. Refresh and review again.");
		}
	}

	private void validateConfirmation(InvoiceReviewRequest.Decision request) {

		if (!Boolean.TRUE.equals(request.confirmed())) {

			throw new InvalidInvoiceStateException("Human confirmation is required");
		}
	}

	private <T> void change(Invoice invoice, String field, T oldValue, T newValue, Consumer<T> setter, String reason) {

		if (!Objects.equals(oldValue, newValue)) {

			setter.accept(newValue);

			auditService.logFieldChange(

					invoice, field, Objects.toString(oldValue, null), Objects.toString(newValue, null), reason);
		}
	}

	private void replaceLineItems(

			Invoice invoice, List<InvoiceReviewRequest.Line> requested, String reason) {

		List<InvoiceLineItem> previous = new ArrayList<>(invoice.getLineItems());

		previous.sort(
				Comparator.comparing(InvoiceLineItem::getLineNumber, Comparator.nullsLast(Comparator.naturalOrder())));

		Map<Long, InvoiceLineItem> originalById = new HashMap<>();

		for (InvoiceLineItem item : previous) {

			originalById.put(item.getId(), item);
		}

		Set<Long> usedIds = new HashSet<>();

		List<InvoiceLineItem> updated = new ArrayList<>();

		int lineNumber = 1;

		for (var line : requested) {

			InvoiceLineItem item = new InvoiceLineItem();

			item.setLineNumber(lineNumber++);
			item.setDescription(line.description());
			item.setQuantity(line.quantity());
			item.setUnitPrice(line.unitPrice());
			item.setAmount(line.amount());

			if (line.id() != null) {

				InvoiceLineItem original = originalById.get(line.id());

				if (original == null || !usedIds.add(line.id())) {

					throw new InvalidInvoiceStateException("Invalid or repeated line-item ID");
				}

				// Preserve the original extracted evidence.

				item.setSourcePage(original.getSourcePage());

				item.setSourceEvidence(original.getSourceEvidence());
			}

			updated.add(item);
		}

		int max = Math.max(previous.size(), updated.size());

		for (int i = 0; i < max; i++) {

			String before = i < previous.size() ? describe(previous.get(i)) : null;

			String after = i < updated.size() ? describe(updated.get(i)) : null;

			auditService.logFieldChange(

					invoice, "lineItems[" + (i + 1) + "]", before, after, reason);
		}

		invoice.getLineItems().clear();

		updated.forEach(invoice::addLineItem);
	}

	private String describe(InvoiceLineItem item) {

		return item.getDescription()

				+ " | Qty: " + item.getQuantity()

				+ " | Unit price: " + item.getUnitPrice()

				+ " | Amount: " + item.getAmount();
	}
}