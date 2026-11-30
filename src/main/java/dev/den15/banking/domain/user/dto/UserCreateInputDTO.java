package dev.den15.banking.domain.user.dto;

public record UserCreateInputDTO(
        String email,
        String password,
        String firstName,
        String middleName,
        String lastName
) {}
