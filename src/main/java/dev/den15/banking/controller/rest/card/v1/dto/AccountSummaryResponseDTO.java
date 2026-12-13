package dev.den15.banking.controller.rest.card.v1.dto;

import dev.den15.banking.domain.account.enums.AccountStatus;
import dev.den15.banking.domain.common.enums.Currency;

import java.math.BigDecimal;

public record AccountSummaryResponseDTO(
        Long id,
        String number,
        BigDecimal balance,
        Currency currency,
        AccountStatus status
) {}
