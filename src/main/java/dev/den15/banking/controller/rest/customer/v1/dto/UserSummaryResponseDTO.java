package dev.den15.banking.controller.rest.customer.v1.dto;

import java.time.Instant;

public record UserSummaryResponseDTO(
        Long id,
        String email,
        String firstName,
        String middleName,
        String lastName,
        Instant createdAt,
        Instant updatedAt
) {}
