package com.invoiceguard;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import com.invoiceguard.controller.InvoiceController;
import com.invoiceguard.dto.InvoiceUploadResponse;
import com.invoiceguard.enums.InvoiceStatus;
import com.invoiceguard.exceptions.InvalidFileException;
import com.invoiceguard.service.InvoiceUploadService;

@WebMvcTest(InvoiceController.class)
class InvoiceControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private InvoiceUploadService uploadService;

	@Test
	void shouldReturn201ForSuccessfulUpload() throws Exception {

		MockMultipartFile file = new MockMultipartFile("file", "invoice.pdf", "application/pdf", "%PDF-1.7".getBytes());

		InvoiceUploadResponse response = new InvoiceUploadResponse(1L, "invoice.pdf", "application/pdf",
				InvoiceStatus.UPLOADED, false, List.of(), "Invoice uploaded successfully.", Instant.now());

		when(uploadService.uploadInvoice(any())).thenReturn(response);

		mockMvc.perform(multipart("/api/invoices/upload").file(file)).andExpect(status().isCreated())
				.andExpect(header().string("Location", "/api/invoices/1")).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.status").value("UPLOADED")).andExpect(jsonPath("$.duplicate").value(false));

		verify(uploadService).uploadInvoice(any());
	}

	@Test
	void shouldReturn400ForInvalidFile() throws Exception {

		MockMultipartFile file = new MockMultipartFile("file", "invoice.pdf", "application/pdf", new byte[0]);

		when(uploadService.uploadInvoice(any())).thenThrow(new InvalidFileException("Invoice file cannot be empty"));

		mockMvc.perform(multipart("/api/invoices/upload").file(file)).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Invoice file cannot be empty"));
	}
}