package dev.den15.banking.domain.auth.dto;

public record RegisterOutputDTO(
        Long id,
        Long userId,
        String accessToken,
        long expiresIn
) {}
