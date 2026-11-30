package dev.den15.banking.domain.user.exception;

import dev.den15.banking.domain.common.exception.DomainException;

public class EmailAlreadyExistsException extends DomainException {

    public EmailAlreadyExistsException() {
        super(
                "Email already registered",
                "EMAIL_ALREADY_EXISTS"
        );
    }
}