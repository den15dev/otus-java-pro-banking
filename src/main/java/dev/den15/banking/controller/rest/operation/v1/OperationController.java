package dev.den15.banking.controller.rest.operation.v1;

import dev.den15.banking.controller.rest.operation.v1.dto.OperationsRequestDTO;
import dev.den15.banking.domain.operation.dto.OperationFilter;
import dev.den15.banking.domain.operation.dto.OperationsOutputDTO;
import dev.den15.banking.domain.operation.service.OperationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/accounts/{accountId}/operations")
@Tag(
        name = "Accounts",
        description = "Создание и просмотр счётов."
)
public class OperationController {
    private final OperationService operationService;

    public OperationController(OperationService operationService) {
        this.operationService = operationService;
    }


    @Operation(
            summary = "История операций по счёту пользователя"
    )
    @GetMapping("")
    public OperationsOutputDTO getOperations(
            @AuthenticationPrincipal
            Jwt jwt,

            @PathVariable
            Long accountId,

            @Valid
            @ModelAttribute
            OperationsRequestDTO requestDTO
    ) {
        Long customerId = jwt.getClaim("customerId");

        if (customerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer profile required"
            );
        }

        OperationFilter filter =
                new OperationFilter(
                        requestDTO.direction(),
                        requestDTO.from(),
                        requestDTO.to(),
                        requestDTO.page(),
                        requestDTO.size()
                );

        return operationService.getOperations(
                customerId,
                accountId,
                filter
        );
    }
}
