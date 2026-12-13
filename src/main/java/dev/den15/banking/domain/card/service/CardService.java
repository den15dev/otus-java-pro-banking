package dev.den15.banking.domain.card.service;

import dev.den15.banking.domain.account.entity.Account;
import dev.den15.banking.domain.account.exception.AccountNotFoundException;
import dev.den15.banking.domain.card.dto.CardCreateOutputDTO;
import dev.den15.banking.domain.card.entity.Card;
import dev.den15.banking.domain.customer.exception.CustomerNotFoundException;
import dev.den15.banking.infrastructure.repository.AccountRepository;
import dev.den15.banking.infrastructure.repository.CardRepository;
import dev.den15.banking.infrastructure.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class CardService {
    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private static final String CARD_PREFIX = "987654";


    public CardService(
            CardRepository cardRepository,
            AccountRepository accountRepository,
            CustomerRepository customerRepository
    ) {
        this.cardRepository = cardRepository;
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }


    public List<Card> findAccountCards(Long accountId, Long customerId) {
        accountRepository.findByIdAndCustomerId(accountId, customerId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        return cardRepository.findByAccountId(accountId);
    }


    public List<Card> findAllCards(Long customerId) {
        customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));

        return cardRepository.findByAccountCustomerId(customerId);
    }


    public CardCreateOutputDTO createCard(Long accountId, Long customerId) {
        Account account = accountRepository
                .findByIdAndCustomerId(accountId, customerId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        String cardNumber = generateCardNumber();

        Card card = new Card(
                account,
                cardNumber
        );

        Card createdCard = cardRepository.save(card);

        return new CardCreateOutputDTO(
                createdCard.getId(),
                createdCard.getNumber()
        );
    }


    private String generateCardNumber() {
        long sequence = cardRepository.getNextCardNumber();

        return CARD_PREFIX + String.format(Locale.ROOT, "%010d", sequence);
    }
}
