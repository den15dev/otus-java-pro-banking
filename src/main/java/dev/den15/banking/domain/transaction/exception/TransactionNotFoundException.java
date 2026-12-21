package dev.den15.banking.domain.transaction.exception;

import dev.den15.banking.domain.common.exception.DomainException;

public class TransactionNotFoundException extends DomainException {

    public TransactionNotFoundException(String publicId) {
        super(
                "Transaction " + publicId + " not found.",
                "TRANSACTION_NOT_FOUND"
        );
    }
}