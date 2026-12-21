package com.invoiceguard.exceptions;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support
        .MissingServletRequestPartException;

import com.invoiceguard.dto.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidFileException.class)
    public ResponseEntity<ErrorResponse> handleInvalidFile(
            InvalidFileException e) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                e.getMessage()
        );
    }

    @ExceptionHandler(UnsupportedFileTypeException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedFile(
            UnsupportedFileTypeException e) {

        return buildResponse(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                e.getMessage()
        );
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleFileSize(
            MaxUploadSizeExceededException e) {

        return buildResponse(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "File size exceeds the allowed limit"
        );
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ErrorResponse> handleMissingFile(
            MissingServletRequestPartException e) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invoice file is required"
        );
    }

    @ExceptionHandler(FileStorageException.class)
    public ResponseEntity<ErrorResponse> handleStorageFailure(
            FileStorageException e) {

        log.error("Invoice storage operation failed", e);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Unable to process the invoice file"
        );
    }

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message) {

        ErrorResponse response = new ErrorResponse(

                status.value(),
                status.getReasonPhrase(),
                message,
                Instant.now()
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }
}