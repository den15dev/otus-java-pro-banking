package dev.den15.banking.controller.rest.account.v1.dto;

import dev.den15.banking.domain.common.enums.Currency;
import jakarta.validation.constraints.NotNull;

public record AccountCreateRequestDTO(
        @NotNull
        Currency currency
) {}
