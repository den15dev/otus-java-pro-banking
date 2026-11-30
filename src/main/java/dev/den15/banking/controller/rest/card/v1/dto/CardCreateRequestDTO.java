package dev.den15.banking.controller.rest.card.v1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CardCreateRequestDTO(
        @NotBlank
        @Pattern(regexp = "^\\d{20}$")
        String accountNumber
) {}
