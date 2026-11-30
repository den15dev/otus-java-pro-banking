package dev.den15.banking.controller.rest.customer.v1.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerCreateRequestDTO(
        @NotBlank
        @Email
        @Size(max = 254)
        String email,

        @NotBlank
        @Size(min = 8)
        String password,

        @NotBlank
        String passwordConfirmation,

        @NotBlank
        @Size(max = 100)
        String firstName,

        @Size(max = 100)
        String middleName,

        @NotBlank
        @Size(max = 100)
        String lastName,

        @NotBlank
        @Size(max = 20)
        @Pattern(regexp = "^\\+[1-9]\\d{1,14}$",
                message = "Phone must be in international format")
        String phone,

        @NotBlank
        String address
) {}
