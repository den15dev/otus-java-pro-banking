package dev.den15.banking.domain.customer.exception;

import dev.den15.banking.domain.common.exception.DomainException;

public class PhoneAlreadyExistsException extends DomainException {

    public PhoneAlreadyExistsException() {
        super(
                "Phone number already registered",
                "PHONE_ALREADY_EXISTS"
        );
    }
}