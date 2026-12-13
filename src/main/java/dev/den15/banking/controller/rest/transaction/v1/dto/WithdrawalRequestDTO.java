package dev.den15.banking.controller.rest.transaction.v1.dto;

import dev.den15.banking.domain.common.enums.Currency;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record WithdrawalRequestDTO(
        @NotNull
        @Positive
        @Digits(integer = 10, fraction = 2)
        BigDecimal amount,

        @NotNull
        Currency currency
) {}