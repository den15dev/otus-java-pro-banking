package dev.den15.banking.controller.rest.card.v1.dto;

import dev.den15.banking.domain.card.enums.CardStatus;

import java.time.Instant;

public record CardIndexResponseDTO(
        Long id,
        String number,
        CardStatus status,
        Instant createdAt,
        Instant updatedAt
) {}
