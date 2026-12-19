package dev.den15.banking.controller.rest.transaction.v1;

import dev.den15.banking.controller.rest.transaction.v1.dto.DepositRequestDTO;
import dev.den15.banking.controller.rest.transaction.v1.dto.TransactionResponseDTO;
import dev.den15.banking.controller.rest.transaction.v1.dto.TransferRequestDTO;
import dev.den15.banking.controller.rest.transaction.v1.dto.WithdrawalRequestDTO;
import dev.den15.banking.domain.transaction.dto.TransferInputDTO;
import dev.den15.banking.domain.transaction.entity.Transaction;
import dev.den15.banking.domain.transaction.enums.TransactionDeclineReason;
import dev.den15.banking.domain.transaction.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
@Tag(
        name = "Transactions",
        description = "Создание и просмотр транзакций."
)
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(
            TransactionService transactionService
    ) {
        this.transactionService = transactionService;
    }


    @Operation(
            summary = "Пополнение счёта"
    )
    @PostMapping("/deposits")
    public ResponseEntity<TransactionResponseDTO> deposit(
            @AuthenticationPrincipal
            Jwt jwt,
            @RequestHeader("Idempotency-Key")
            UUID idempotencyKey,
            @Valid @RequestBody
            DepositRequestDTO requestDTO
    ) {
        Long customerId = jwt.getClaim("customerId");

        if (customerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer profile required"
            );
        }

        Transaction transaction = transactionService.deposit(
                customerId,
                requestDTO.amount(),
                requestDTO.currency(),
                idempotencyKey
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponseDTO(transaction));
    }



    @Operation(
            summary = "Вывод средств"
    )
    @PostMapping("/withdrawals")
    public ResponseEntity<TransactionResponseDTO> withdraw(
            @AuthenticationPrincipal
            Jwt jwt,
            @RequestHeader("Idempotency-Key")
            UUID idempotencyKey,
            @Valid @RequestBody
            WithdrawalRequestDTO requestDTO
    ) {
        Long customerId = jwt.getClaim("customerId");

        if (customerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer profile required"
            );
        }

        Transaction transaction = transactionService.withdraw(
                customerId,
                requestDTO.amount(),
                requestDTO.currency(),
                idempotencyKey
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponseDTO(transaction));
    }


    @Operation(
            summary = "Перевод другому клиенту"
    )
    @PostMapping("/transfers")
    public ResponseEntity<TransactionResponseDTO> transfer(
            @AuthenticationPrincipal
            Jwt jwt,
            @RequestHeader("Idempotency-Key")
            UUID idempotencyKey,
            @Valid @RequestBody
            TransferRequestDTO requestDTO
    ) {
        Long customerId = jwt.getClaim("customerId");

        if (customerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer profile required"
            );
        }

        TransferInputDTO inputDTO = new TransferInputDTO(
                customerId,
                idempotencyKey,
                requestDTO.method(),
                requestDTO.recipientIdentifier(),
                requestDTO.amount(),
                requestDTO.currency(),
                requestDTO.paymentPurpose()
        );

        Transaction transaction = transactionService.transfer(inputDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponseDTO(transaction));
    }

/*
    @Operation(
            summary = "Просмотр транзакции по её публичному ID"
    )
    @GetMapping("/{publicId}")
    public ResponseEntity<TransactionResponseDTO> show(
            @AuthenticationPrincipal
            Jwt jwt,
            @PathVariable
            Long publicId
    ) {
        Long customerId = jwt.getClaim("customerId");

        if (customerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer profile required"
            );
        }
    }
*/
/*
    @Operation(
            summary = "Просмотр транзакций клиента"
    )
    @GetMapping()
    public List<TransactionResponseDTO> index(
            @AuthenticationPrincipal
            Jwt jwt
    ) {
        // ...
    }
*/


    private TransactionResponseDTO toResponseDTO(Transaction transaction) {
        TransactionDeclineReason declineReason = transaction.getDeclineReason();

        return new TransactionResponseDTO(
                transaction.getPublicId(),
                transaction.getFromAccount() != null
                        ? transaction.getFromAccount().getNumber()
                        : null,
                transaction.getToAccount() != null
                        ? transaction.getToAccount().getNumber()
                        : null,
                transaction.getType(),
                transaction.getMethod(),
                transaction.getRecipientIdentifier(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getStatus(),
                declineReason,
                declineReason != null ? declineReason.getMessage() : null,
                transaction.getCreatedAt()
        );
    }
}
