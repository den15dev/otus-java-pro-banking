package dev.den15.banking.controller.rest.auth.v1;

import dev.den15.banking.controller.rest.auth.v1.dto.RegisterRequestDTO;
import dev.den15.banking.controller.rest.auth.v1.dto.RegisterResponseDTO;
import dev.den15.banking.domain.auth.service.AuthService;
import dev.den15.banking.domain.customer.dto.CustomerCreateInputDTO;
import dev.den15.banking.domain.customer.dto.CustomerCreateOutputDTO;
import dev.den15.banking.domain.user.dto.UserCreateInputDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(
    name = "Authentication",
    description = "Регистрация и аутентификация"
)
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService customerService) {
        this.authService = customerService;
    }

    @Operation(
        summary = "Регистрация - создание пользователя и клиента одновременно"
    )
    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDTO> createCustomer(
            @Valid @RequestBody
            RegisterRequestDTO requestDTO
    ) {
        if (!Objects.equals(
                requestDTO.password(),
                requestDTO.passwordConfirmation()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Passwords do not match"
            );
        }

        UserCreateInputDTO userInputDTO = new UserCreateInputDTO(
                requestDTO.email(),
                requestDTO.password(),
                requestDTO.firstName(),
                requestDTO.middleName(),
                requestDTO.lastName()
        );

        CustomerCreateInputDTO customerInputDTO = new CustomerCreateInputDTO(
                requestDTO.phone(),
                requestDTO.address()
        );

        CustomerCreateOutputDTO outputDTO = authService.createCustomerWithUser(userInputDTO, customerInputDTO);
        RegisterResponseDTO responseDTO = new RegisterResponseDTO(
                outputDTO.id(),
                outputDTO.userId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseDTO);
    }
}
