package com.example.invoicesystem.exception;

public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}
