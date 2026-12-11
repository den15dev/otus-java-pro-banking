package dev.den15.banking.controller.rest.auth.v1;

import dev.den15.banking.config.JwtProperties;
import dev.den15.banking.controller.rest.auth.v1.dto.LoginRequestDTO;
import dev.den15.banking.controller.rest.auth.v1.dto.LoginResponseDTO;
import dev.den15.banking.controller.rest.auth.v1.dto.RegisterRequestDTO;
import dev.den15.banking.controller.rest.auth.v1.dto.RegisterResponseDTO;
import dev.den15.banking.domain.auth.dto.RegisterOutputDTO;
import dev.den15.banking.domain.auth.service.AuthService;
import dev.den15.banking.domain.customer.dto.CustomerCreateInputDTO;
import dev.den15.banking.domain.user.dto.UserCreateInputDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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
    private final JwtProperties jwtProperties;

    public AuthController(
            AuthService customerService,
            JwtProperties jwtProperties
    ) {
        this.authService = customerService;
        this.jwtProperties = jwtProperties;
    }


    @Operation(
        summary = "Регистрация - создание пользователя и клиента одновременно"
    )
    @PostMapping("/register")
    @SecurityRequirements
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

        RegisterOutputDTO outputDTO = authService.register(userInputDTO, customerInputDTO);
        RegisterResponseDTO responseDTO = new RegisterResponseDTO(
                outputDTO.id(),
                outputDTO.userId(),
                outputDTO.accessToken(),
                outputDTO.expiresIn()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseDTO);
    }


    @Operation(
        summary = "Вход в систему"
    )
    @PostMapping("/login")
    @SecurityRequirements
    public LoginResponseDTO login(
            @Valid @RequestBody
            LoginRequestDTO request
    ) {

        String token = authService.login(
                request.email(),
                request.password()
        );

        return new LoginResponseDTO(
                token,
                jwtProperties.expiration().toSeconds()
        );
    }


    @Operation(
            summary = "Выход из системы"
    )
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout() {}
}
