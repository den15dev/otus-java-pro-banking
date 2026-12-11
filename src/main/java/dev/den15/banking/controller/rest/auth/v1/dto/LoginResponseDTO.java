package dev.den15.banking.controller.rest.auth.v1.dto;

public record LoginResponseDTO(
        String accessToken,
        long expiresIn
) {}
