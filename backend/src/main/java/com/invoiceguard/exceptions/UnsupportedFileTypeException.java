package com.invoiceguard.exceptions;

public class UnsupportedFileTypeException
        extends RuntimeException {

    public UnsupportedFileTypeException(String message) {
        super(message);
    }
}