package dev.den15.banking.domain.transaction.exception;

import dev.den15.banking.domain.common.exception.DomainException;

public class TransferToSameAccountException extends DomainException {

    public TransferToSameAccountException() {
        super(
                "Transfers to the same account are not allowed.",
                "TRANSFER_TO_SAME_ACCOUNT"
        );
    }
}