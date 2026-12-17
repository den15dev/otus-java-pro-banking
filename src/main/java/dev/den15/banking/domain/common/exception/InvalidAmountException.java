package dev.den15.banking.domain.common.exception;

public class InvalidAmountException extends DomainException {

    public InvalidAmountException() {
        super(
                "Amount must be positive",
                "INVALID_AMOUNT"
        );
    }

    public InvalidAmountException(String message) {
        super(
                message,
                "INVALID_AMOUNT"
        );
    }
}