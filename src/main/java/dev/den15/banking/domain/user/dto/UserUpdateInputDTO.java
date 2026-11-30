package dev.den15.banking.domain.user.dto;

public record UserUpdateInputDTO(
        String email,
        String firstName,
        String middleName,
        String lastName
) {}
