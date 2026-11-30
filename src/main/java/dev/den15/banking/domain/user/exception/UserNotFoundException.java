package dev.den15.banking.domain.user.exception;

import dev.den15.banking.domain.common.exception.DomainException;

public class UserNotFoundException extends DomainException {

    public UserNotFoundException(Long id) {
        super(
                "User with id " + id + " not found.",
                "USER_NOT_FOUND"
        );
    }
}