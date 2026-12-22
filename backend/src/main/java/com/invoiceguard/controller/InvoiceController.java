package com.invoiceguard.controller;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.invoiceguard.dto.InvoiceWorkflowResponse;
import com.invoiceguard.dto.InvoiceSummaryResponse;
import com.invoiceguard.dto.InvoiceDetailResponse;
import com.invoiceguard.dto.InvoiceReviewRequest;
import com.invoiceguard.service.InvoiceWorkflowService;
import com.invoiceguard.service.InvoiceDecisionService;
import com.invoiceguard.service.InvoiceReviewService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

	private final InvoiceWorkflowService workflowService;

	private final InvoiceReviewService reviewService;
	private final InvoiceDecisionService decisionService;

	public InvoiceController(InvoiceWorkflowService workflowService, InvoiceReviewService reviewService,
			InvoiceDecisionService decisionService) {
		super();
		this.workflowService = workflowService;
		this.reviewService = reviewService;
		this.decisionService = decisionService;
	}

	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<InvoiceWorkflowResponse> uploadInvoice(@RequestParam("file") MultipartFile file) {

		var response = workflowService.execute(file);
		return ResponseEntity.created(URI.create("/api/invoices/" + response.invoiceId())).body(response);
	}

	// GET: All invoices

	@GetMapping
	public ResponseEntity<List<InvoiceSummaryResponse>> getAllInvoices() {

		return ResponseEntity.ok(reviewService.getAllInvoices());
	}

	// GET: Complete invoice details

	@GetMapping("/{id}")
	public ResponseEntity<InvoiceDetailResponse> getInvoiceDetails(@PathVariable Long id) {
		return ResponseEntity.ok(reviewService.getInvoiceDetails(id));
	}

	// GET: Original PDF or image

	@GetMapping("/{id}/file")
	public ResponseEntity<Resource> getInvoiceFile(@PathVariable Long id) {

		var file = reviewService.getInvoiceFile(id);

		Resource resource = new FileSystemResource(file.path());

		ContentDisposition disposition = ContentDisposition.inline()
				.filename(file.originalFileName(), StandardCharsets.UTF_8).build();
		return ResponseEntity.ok()

				.contentType(MediaType.parseMediaType(file.contentType()))

				.cacheControl(CacheControl.noStore())

				.header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())

				.body(resource);
	}

	// PATCH: Resolve or reopen validation issue

	@PatchMapping("/{id}/issues/{issueId}")
	public ResponseEntity<Void> updateIssue(@PathVariable Long id, @PathVariable Long issueId,
			@Valid @RequestBody IssueResolutionRequest request) {
		reviewService.updateIssue(id, issueId, request.resolved());
		return ResponseEntity.noContent().build();
	}

	@PutMapping("/{id}/correction")
	public ResponseEntity<InvoiceDetailResponse> correctInvoice(@PathVariable Long id,
			@Valid @RequestBody InvoiceReviewRequest.Correction request) {
		return ResponseEntity.ok(decisionService.correctInvoice(id, request));
	}

	@PostMapping("/{id}/approve")
	public ResponseEntity<InvoiceDetailResponse> approveInvoice(

			@PathVariable Long id,

			@Valid @RequestBody InvoiceReviewRequest.Decision request) {

		return ResponseEntity.ok(

				decisionService.approveInvoice(id, request));
	}

	@PostMapping("/{id}/reject")
	public ResponseEntity<InvoiceDetailResponse> rejectInvoice(

			@PathVariable Long id,

			@Valid @RequestBody InvoiceReviewRequest.Decision request) {

		return ResponseEntity.ok(

				decisionService.rejectInvoice(id, request));
	}

	public record IssueResolutionRequest(@NotNull Boolean resolved) {
	}

}