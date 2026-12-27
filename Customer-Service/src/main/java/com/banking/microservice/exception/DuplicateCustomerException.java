package com.banking.microservice.exception;

public class DuplicateCustomerException
        extends RuntimeException {

    public DuplicateCustomerException(String message) {
        super(message);
    }
}
