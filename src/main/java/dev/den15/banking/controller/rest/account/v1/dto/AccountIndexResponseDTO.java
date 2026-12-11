package dev.den15.banking.controller.rest.account.v1.dto;

import dev.den15.banking.domain.account.enums.AccountStatus;
import dev.den15.banking.domain.common.enums.Currency;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountIndexResponseDTO(
        Long id,
        String number,
        BigDecimal balance,
        Currency currency,
        AccountStatus status,
        Instant createdAt,
        Instant updatedAt
) {}
