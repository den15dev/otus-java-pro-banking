package dev.den15.banking.domain.common.validation;

import dev.den15.banking.domain.common.exception.InvalidAmountException;

import java.math.BigDecimal;

public final class AmountValidator {

    private AmountValidator() {
    }

    public static void validate(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidAmountException();
        }
    }
}