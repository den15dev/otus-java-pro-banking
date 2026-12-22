package dev.den15.banking.controller.rest.operation.v1;

import dev.den15.banking.controller.rest.operation.v1.dto.OperationResponseDTO;
import dev.den15.banking.controller.rest.operation.v1.dto.OperationsRequestDTO;
import dev.den15.banking.domain.operation.dto.OperationFilter;
import dev.den15.banking.domain.operation.dto.OperationsOutputDTO;
import dev.den15.banking.domain.operation.service.OperationService;
import dev.den15.banking.domain.transaction.entity.LedgerEntry;
import dev.den15.banking.domain.transaction.entity.Transaction;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1")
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
    @GetMapping("/accounts/{accountId}/operations")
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


    @Operation(
            summary = "Детали операции"
    )
    @GetMapping("/operations/{id}")
    public ResponseEntity<OperationResponseDTO> showOperation(
            @AuthenticationPrincipal
            Jwt jwt,

            @PathVariable
            Long id
    ) {
        Long customerId = jwt.getClaim("customerId");

        if (customerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer profile required"
            );
        }

        LedgerEntry operation = operationService.findOperationById(id, customerId);
        Transaction transaction = operation.getTransaction();

        OperationResponseDTO responseDTO = new OperationResponseDTO(
                operation.getId(),
                transaction.getPublicId(),
                transaction.getType(),
                transaction.getMethod(),
                transaction.getMaskedRecipientIdentifier(),
                operation.getAmount(),
                operation.getCurrency(),
                transaction.getSender() != null
                        ? transaction.getSender().getMaskedName()
                        : null,
                transaction.getRecipient() != null
                        ? transaction.getRecipient().getMaskedName()
                        : null,
                transaction.getPaymentPurpose(),
                operation.getCreatedAt()
        );

        return ResponseEntity.ok(responseDTO);
    }
}
