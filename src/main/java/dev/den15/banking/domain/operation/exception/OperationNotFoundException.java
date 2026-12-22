package dev.den15.banking.domain.operation.exception;

import dev.den15.banking.domain.common.exception.DomainException;

public class OperationNotFoundException extends DomainException {

    public OperationNotFoundException(Long id) {
        super(
                "Operation with id " + id + " not found.",
                "OPERATION_NOT_FOUND"
        );
    }
}