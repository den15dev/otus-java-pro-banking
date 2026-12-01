package dev.den15.banking.domain.customer.exception;

import dev.den15.banking.domain.common.exception.DomainException;

public class CustomerNotFoundException extends DomainException {

    public CustomerNotFoundException(Long id) {
        super(
                "Customer with id " + id + " not found.",
                "CUSTOMER_NOT_FOUND"
        );
    }
}