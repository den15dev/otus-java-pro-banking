package dev.den15.banking.domain.operation.exception;

import dev.den15.banking.domain.common.exception.DomainException;

public class InvalidDateRangeException extends DomainException {

    public InvalidDateRangeException() {
        super(
                "Start date must not be after end date",
                "INVALID_DATE_RANGE"
        );
    }
}