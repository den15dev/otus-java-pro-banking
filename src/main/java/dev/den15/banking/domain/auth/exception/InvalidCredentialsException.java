package dev.den15.banking.domain.auth.exception;

import dev.den15.banking.domain.common.exception.DomainException;

public class InvalidCredentialsException extends DomainException {

    public InvalidCredentialsException() {
        super(
                "Invalid email or password",
                "INVALID_CREDENTIALS"
        );
    }
}