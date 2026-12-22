package com.invoiceguard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public final class InvoiceReviewRequest {

	private InvoiceReviewRequest() {
	}

	public record Correction(

			@NotNull Long version,

			@Size(max = 255) String vendorName,

			@Size(max = 255) String invoiceNumber,

			LocalDate invoiceDate,

			LocalDate dueDate,

			@Size(max = 3) String currency,

			@Digits(integer = 15, fraction = 4) BigDecimal subtotal,

			@Digits(integer = 15, fraction = 4) BigDecimal taxAmount,

			@Digits(integer = 15, fraction = 4) BigDecimal discountAmount,

			@Digits(integer = 15, fraction = 4) BigDecimal shippingAmount,

			@Digits(integer = 15, fraction = 4) BigDecimal totalAmount,

			@NotNull @Size(max = 100) List<@NotNull @Valid Line> lineItems,

			@NotBlank @Size(max = 500) String reason

	) {
	}

	public record Line(

			Long id,

			@Size(max = 1000) String description,

			@Digits(integer = 15, fraction = 4) BigDecimal quantity,

			@Digits(integer = 15, fraction = 4) BigDecimal unitPrice,

			@Digits(integer = 15, fraction = 4) BigDecimal amount

	) {
	}

	public record Decision(

			@NotNull Long version,

			@NotBlank @Size(max = 500) String reason,

			@NotNull Boolean confirmed

	) {
	}
}