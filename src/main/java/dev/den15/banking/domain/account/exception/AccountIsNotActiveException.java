package dev.den15.banking.domain.account.exception;

import dev.den15.banking.domain.common.exception.DomainException;

public class AccountIsNotActiveException extends DomainException {

    public AccountIsNotActiveException() {
        super(
                "Account is not active",
                "ACCOUNT_IS_NOT_ACTIVE"
        );
    }
}