package dev.den15.banking.controller.rest.user.v1;

import dev.den15.banking.controller.rest.user.v1.dto.UserCreateRequestDTO;
import dev.den15.banking.controller.rest.user.v1.dto.UserCreateResponseDTO;
import dev.den15.banking.controller.rest.user.v1.dto.UserShowResponseDTO;
import dev.den15.banking.controller.rest.user.v1.dto.UserUpdateRequestDTO;
import dev.den15.banking.domain.user.dto.UserCreateInputDTO;
import dev.den15.banking.domain.user.dto.UserCreateOutputDTO;
import dev.den15.banking.domain.user.dto.UserUpdateInputDTO;
import dev.den15.banking.domain.user.entity.User;
import dev.den15.banking.domain.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@RestController
@RequestMapping("/api/v1/users")
@Tag(
    name = "Users",
    description = "CRUD пользователей."
)
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
        summary = "Получить пользователя по ID"
    )
    @GetMapping("/{id}")
    public ResponseEntity<UserShowResponseDTO> showUser(
            @PathVariable
            Long id
    ) {
        User user = userService.getUserById(id);

        UserShowResponseDTO responseDTO = new UserShowResponseDTO(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getMiddleName(),
                user.getLastName(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );

        return ResponseEntity.ok(responseDTO);
    }

    @Operation(
        summary = "Создать пользователя"
    )
    @PostMapping()
    public ResponseEntity<UserCreateResponseDTO> createUser(
            @Valid @RequestBody
            UserCreateRequestDTO requestDTO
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

        UserCreateInputDTO inputDTO = new UserCreateInputDTO(
                requestDTO.email(),
                requestDTO.password(),
                requestDTO.firstName(),
                requestDTO.middleName(),
                requestDTO.lastName()
        );

        UserCreateOutputDTO outputDTO = userService.createUser(inputDTO);
        UserCreateResponseDTO responseDTO = new UserCreateResponseDTO(
                outputDTO.id()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseDTO);
    }

    @Operation(
        summary = "Редактировать данные пользователя"
    )
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateUser(
            @PathVariable
            Long id,
            @Valid @RequestBody
            UserUpdateRequestDTO requestDTO
    ) {
        UserUpdateInputDTO inputDTO = new UserUpdateInputDTO(
                requestDTO.email(),
                requestDTO.firstName(),
                requestDTO.middleName(),
                requestDTO.lastName()
        );

        userService.updateUser(id, inputDTO);

        return ResponseEntity.noContent().build();
    }
}
