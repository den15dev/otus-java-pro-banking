package dev.den15.banking.domain.account.exception;

import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.common.exception.DomainException;

public class AccountNotFoundException extends DomainException {

    public AccountNotFoundException(Long id) {
        super(
                "Account with id " + id + " not found.",
                "ACCOUNT_NOT_FOUND"
        );
    }

    public AccountNotFoundException(String accountNumber) {
        super(
                "Account " + accountNumber + " not found.",
                "ACCOUNT_NOT_FOUND"
        );
    }

    public AccountNotFoundException(Currency currency) {
        super(
                "Account with currency " + currency + " not found.",
                "ACCOUNT_NOT_FOUND"
        );
    }
}