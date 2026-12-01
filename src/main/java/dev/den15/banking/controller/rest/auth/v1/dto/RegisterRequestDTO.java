package dev.den15.banking.controller.rest.auth.v1.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequestDTO(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 254, message = "Email must not exceed {max} characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least {min} characters long")
        String password,

        @NotBlank(message = "Password confirmation is required")
        String passwordConfirmation,

        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must not exceed {max} characters")
        String firstName,

        @Size(max = 100, message = "Middle name must not exceed {max} characters")
        String middleName,

        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name must not exceed {max} characters")
        String lastName,

        @NotBlank(message = "Phone number is required")
        @Size(max = 20, message = "Phone number must not exceed {max} characters")
        @Pattern(regexp = "^\\+[1-9]\\d{1,14}$", message = "Phone number must be in international format")
        String phone,

        @NotBlank(message = "Address is required")
        String address
) {}
