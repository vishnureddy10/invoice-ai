package com.invoiceguard.exceptions;

import java.time.Instant;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import com.invoiceguard.dto.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

	@ExceptionHandler(InvalidFileException.class)
	public ResponseEntity<ErrorResponse> handleInvalidFile(InvalidFileException e) {

		return buildResponse(HttpStatus.BAD_REQUEST, e.getMessage());
	}

	@ExceptionHandler(UnsupportedFileTypeException.class)
	public ResponseEntity<ErrorResponse> handleUnsupportedFile(UnsupportedFileTypeException e) {

		return buildResponse(HttpStatus.UNSUPPORTED_MEDIA_TYPE, e.getMessage());
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<ErrorResponse> handleFileSize(MaxUploadSizeExceededException e) {

		return buildResponse(HttpStatus.PAYLOAD_TOO_LARGE, "File size exceeds the allowed limit");
	}

	@ExceptionHandler(MissingServletRequestPartException.class)
	public ResponseEntity<ErrorResponse> handleMissingFile(MissingServletRequestPartException e) {

		return buildResponse(HttpStatus.BAD_REQUEST, "Invoice file is required");
	}

	@ExceptionHandler(FileStorageException.class)
	public ResponseEntity<ErrorResponse> handleStorageFailure(FileStorageException e) {

		log.error("Invoice storage operation failed", e);

		return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to process the invoice file");
	}

	private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String message) {

		ErrorResponse response = new ErrorResponse(status.value(), status.getReasonPhrase(), message, Instant.now());

		return ResponseEntity.status(status).body(response);
	}

	@ExceptionHandler(InvoiceNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleInvoiceNotFound(InvoiceNotFoundException e) {

		return buildResponse(HttpStatus.NOT_FOUND, e.getMessage());
	}

	@ExceptionHandler(InvalidInvoiceStateException.class)
	public ResponseEntity<ErrorResponse> handleInvalidState(InvalidInvoiceStateException e) {

		return buildResponse(HttpStatus.CONFLICT, e.getMessage());
	}

	@ExceptionHandler(DocumentProcessingException.class)
	public ResponseEntity<ErrorResponse> handleProcessingFailure(DocumentProcessingException e) {

		return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
	}

	@ExceptionHandler(OptimisticLockingFailureException.class)
	public ResponseEntity<ErrorResponse> handleConcurrentUpdate(Exception e) {

		return buildResponse(HttpStatus.CONFLICT, "Invoice was modified by another request");
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErrorResponse> handleDataConflict(Exception e) {

		return buildResponse(HttpStatus.CONFLICT,"The invoice could not be saved due to a data " + "constraint conflict. Refresh and investigate.");
	}

}