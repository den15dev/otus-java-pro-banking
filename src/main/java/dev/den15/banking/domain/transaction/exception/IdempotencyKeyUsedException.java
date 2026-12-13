package dev.den15.banking.domain.transaction.exception;

import dev.den15.banking.domain.common.exception.DomainException;

public class IdempotencyKeyUsedException extends DomainException {

    public IdempotencyKeyUsedException() {
        super(
                "Idempotency key already used for another request.",
                "IDEMPOTENCY_KEY_USED"
        );
    }
}