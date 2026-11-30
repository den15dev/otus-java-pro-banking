package dev.den15.banking.controller.rest.user.v1.dto;

import java.time.Instant;

public record UserShowResponseDTO(
        Long id,
        String email,
        String firstName,
        String middleName,
        String lastName,
        Instant createdAt,
        Instant updatedAt
) {}
