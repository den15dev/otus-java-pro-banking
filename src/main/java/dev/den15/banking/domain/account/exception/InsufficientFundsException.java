package dev.den15.banking.domain.account.exception;

import dev.den15.banking.domain.common.exception.DomainException;

public class InsufficientFundsException extends DomainException {

    public InsufficientFundsException() {
        super(
                "Insufficient funds in the account",
                "INSUFFICIENT_FUNDS"
        );
    }
}