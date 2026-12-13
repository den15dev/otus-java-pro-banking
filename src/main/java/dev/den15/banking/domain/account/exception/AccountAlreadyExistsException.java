package dev.den15.banking.domain.account.exception;

import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.common.exception.DomainException;

public class AccountAlreadyExistsException extends DomainException {

    public AccountAlreadyExistsException(Currency currency) {
        super(
                "Customer already has an account in " + currency,
                "ACCOUNT_ALREADY_EXISTS"
        );
    }
}