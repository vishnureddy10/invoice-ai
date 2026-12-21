package com.invoiceguard.controller;

import java.net.URI;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.invoiceguard.dto.InvoiceUploadResponse;
import com.invoiceguard.service.InvoiceUploadService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/invoices")

public class InvoiceController {

	private final InvoiceUploadService uploadService;

	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<InvoiceUploadResponse> uploadInvoice(

			@RequestParam("file") MultipartFile file) {

		InvoiceUploadResponse response = uploadService.uploadInvoice(file);

		return ResponseEntity.created(URI.create("/api/invoices/" + response.id())).body(response);
	}

	public InvoiceController(InvoiceUploadService uploadService) {
		super();
		this.uploadService = uploadService;
	}
}