package com.invoiceguard.exceptions;

public class InvalidInvoiceStateException
        extends RuntimeException {

    public InvalidInvoiceStateException(String message) {

        super(message);
    }
}