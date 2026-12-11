package dev.den15.banking.controller.rest.account.v1;

import dev.den15.banking.controller.rest.account.v1.dto.AccountCreateRequestDTO;
import dev.den15.banking.controller.rest.account.v1.dto.AccountCreateResponseDTO;
import dev.den15.banking.controller.rest.account.v1.dto.AccountIndexResponseDTO;
import dev.den15.banking.domain.account.dto.AccountCreateInputDTO;
import dev.den15.banking.domain.account.dto.AccountCreateOutputDTO;
import dev.den15.banking.domain.account.entity.Account;
import dev.den15.banking.domain.account.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@Tag(
        name = "Accounts",
        description = "Создание и просмотр счётов."
)
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }


    @Operation(
            summary = "Получить счета текущего пользователя"
    )
    @GetMapping()
    public List<AccountIndexResponseDTO> getAccounts(
            @AuthenticationPrincipal
            Jwt jwt
    ) {

        Long customerId = jwt.getClaim("customerId");

        if (customerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer profile required"
            );
        }

        List<Account> accounts = accountService.findAccounts(customerId);

        return accounts.stream()
                .map(account -> new AccountIndexResponseDTO(
                        account.getId(),
                        account.getNumber(),
                        account.getBalance(),
                        account.getCurrency(),
                        account.getStatus(),
                        account.getCreatedAt(),
                        account.getUpdatedAt()
                ))
                .toList();
    }


    @Operation(
            summary = "Создать счёт текущему пользователю"
    )
    @PostMapping()
    public ResponseEntity<AccountCreateResponseDTO> createAccount(
            @AuthenticationPrincipal
            Jwt jwt,
            @Valid @RequestBody
            AccountCreateRequestDTO requestDTO
    ) {
        Long customerId = jwt.getClaim("customerId");

        if (customerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer profile required"
            );
        }

        AccountCreateInputDTO inputDTO = new AccountCreateInputDTO(
                customerId,
                requestDTO.currency()
        );

        AccountCreateOutputDTO outputDTO = accountService.createAccount(inputDTO);
        AccountCreateResponseDTO responseDTO = new AccountCreateResponseDTO(
                outputDTO.id(),
                outputDTO.number()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseDTO);
    }
}
