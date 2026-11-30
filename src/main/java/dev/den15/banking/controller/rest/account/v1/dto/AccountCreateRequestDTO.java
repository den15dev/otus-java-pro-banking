package dev.den15.banking.controller.rest.account.v1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AccountCreateRequestDTO(
        @NotBlank
        @Pattern(regexp = "[A-Z]{3}")
        String currency
) {}
