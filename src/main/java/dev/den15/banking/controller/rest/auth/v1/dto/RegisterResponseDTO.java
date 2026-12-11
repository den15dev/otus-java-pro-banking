package dev.den15.banking.controller.rest.auth.v1.dto;

public record RegisterResponseDTO(
        Long id,
        Long userId,
        String accessToken,
        long expiresIn
) {}
