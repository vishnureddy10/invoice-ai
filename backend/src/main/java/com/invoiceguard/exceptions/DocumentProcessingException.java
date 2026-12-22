package com.invoiceguard.exceptions;

public class DocumentProcessingException
        extends RuntimeException {

    public DocumentProcessingException(String message) {

        super(message);
    }

    public DocumentProcessingException(
            String message,
            Throwable cause) {

        super(message, cause);
    }
}