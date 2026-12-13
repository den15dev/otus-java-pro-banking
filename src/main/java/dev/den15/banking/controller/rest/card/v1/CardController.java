package dev.den15.banking.controller.rest.card.v1;

import dev.den15.banking.controller.rest.card.v1.dto.AccountSummaryResponseDTO;
import dev.den15.banking.controller.rest.card.v1.dto.CardCreateResponseDTO;
import dev.den15.banking.controller.rest.card.v1.dto.CardIndexAllResponseDTO;
import dev.den15.banking.controller.rest.card.v1.dto.CardIndexResponseDTO;
import dev.den15.banking.domain.account.entity.Account;
import dev.den15.banking.domain.card.dto.CardCreateOutputDTO;
import dev.den15.banking.domain.card.entity.Card;
import dev.den15.banking.domain.card.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(
        name = "Cards",
        description = "Создание и просмотр карт."
)
public class CardController {
    private final CardService cardService;


    public CardController(CardService cardService) {
        this.cardService = cardService;
    }


    @Operation(
            summary = "Получить карты конкретного счёта текущего пользователя"
    )
    @GetMapping("/accounts/{accountId}/cards")
    public List<CardIndexResponseDTO> getAccountCards(
            @AuthenticationPrincipal
            Jwt jwt,
            @PathVariable
            Long accountId
    ) {
        Long customerId = jwt.getClaim("customerId");

        if (customerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer profile required"
            );
        }

        List<Card> accountCards = cardService.findAccountCards(accountId, customerId);

        return accountCards.stream()
                .map(card -> new CardIndexResponseDTO(
                        card.getId(),
                        card.getNumber(),
                        card.getStatus(),
                        card.getCreatedAt(),
                        card.getUpdatedAt()
                ))
                .toList();
    }


    @Operation(
            summary = "Получить все карты текущего пользователя"
    )
    @GetMapping("/cards")
    public List<CardIndexAllResponseDTO> getAllCards(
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

        List<Card> allCards = cardService.findAllCards(customerId);

        return allCards.stream()
                .map(card -> {
                    Account account = card.getAccount();

                    AccountSummaryResponseDTO accountResponseDTO = new AccountSummaryResponseDTO(
                            account.getId(),
                            account.getNumber(),
                            account.getBalance(),
                            account.getCurrency(),
                            account.getStatus()
                    );

                    return new CardIndexAllResponseDTO(
                            card.getId(),
                            accountResponseDTO,
                            card.getNumber(),
                            card.getStatus(),
                            card.getCreatedAt(),
                            card.getUpdatedAt()
                    );
                })
                .toList();
    }


    @Operation(
            summary = "Создать карту для счёта текущего пользователя"
    )
    @PostMapping("/accounts/{accountId}/cards")
    public ResponseEntity<CardCreateResponseDTO> createCard(
            @AuthenticationPrincipal
            Jwt jwt,
            @PathVariable
            Long accountId
    ) {
        Long customerId = jwt.getClaim("customerId");

        if (customerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer profile required"
            );
        }

        CardCreateOutputDTO outputDTO = cardService.createCard(accountId, customerId);
        CardCreateResponseDTO responseDTO = new CardCreateResponseDTO(
                outputDTO.id(),
                outputDTO.number()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseDTO);
    }
}
