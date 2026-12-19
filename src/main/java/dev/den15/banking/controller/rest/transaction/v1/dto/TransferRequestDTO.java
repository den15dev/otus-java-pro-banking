package dev.den15.banking.controller.rest.transaction.v1.dto;

import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.transaction.enums.TransactionMethod;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TransferRequestDTO(
        @NotNull
        TransactionMethod method,

        @NotBlank
        @Size(max = 100)
        String recipientIdentifier,

        @NotNull
        @Positive
        @Digits(integer = 10, fraction = 2)
        BigDecimal amount,

        @NotNull
        Currency currency,

        @Size(max = 140)
        String paymentPurpose
) {}