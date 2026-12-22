package com.invoiceguard.exceptions;

public class InvoiceNotFoundException
        extends RuntimeException {

    public InvoiceNotFoundException(Long id) {

        super("Invoice not found with ID: " + id);
    }
}