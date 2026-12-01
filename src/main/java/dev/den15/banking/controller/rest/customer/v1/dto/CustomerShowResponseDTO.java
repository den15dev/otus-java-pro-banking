package dev.den15.banking.controller.rest.customer.v1.dto;

import java.time.Instant;

public record CustomerShowResponseDTO (
        Long id,
        UserSummaryResponseDTO user,
        String phone,
        String address,
        Instant createdAt,
        Instant updatedAt
) {}
