package dev.den15.banking.domain.account.dto;

import dev.den15.banking.domain.common.enums.Currency;

public record AccountCreateOutputDTO(
        Long id,
        String number,
        Currency currency
) {}
