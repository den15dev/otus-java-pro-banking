package dev.den15.banking.domain.account.exception;

import dev.den15.banking.domain.common.exception.DomainException;

public class BalanceLimitExceededException extends DomainException {

    public BalanceLimitExceededException() {
        super(
                "Account balance limit exceeded",
                "BALANCE_LIMIT_EXCEEDED"
        );
    }
}