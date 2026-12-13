package dev.den15.banking.domain.transaction.service;

import com.github.f4b6a3.ulid.UlidCreator;
import dev.den15.banking.domain.account.entity.Account;
import dev.den15.banking.domain.account.enums.AccountStatus;
import dev.den15.banking.domain.account.exception.AccountIsNotActiveException;
import dev.den15.banking.domain.account.exception.AccountNotFoundException;
import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.transaction.entity.LedgerEntry;
import dev.den15.banking.domain.transaction.entity.Transaction;
import dev.den15.banking.domain.transaction.enums.TransactionStatus;
import dev.den15.banking.domain.transaction.enums.TransactionType;
import dev.den15.banking.domain.transaction.exception.IdempotencyKeyUsedException;
import dev.den15.banking.infrastructure.repository.AccountRepository;
import dev.den15.banking.infrastructure.repository.LedgerEntryRepository;
import dev.den15.banking.infrastructure.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final LedgerEntryRepository ledgerEntryRepository;


    public TransactionService(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository,
            LedgerEntryRepository ledgerEntryRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }


    @Transactional
    public Transaction deposit(
            Long customerId,
            BigDecimal amount,
            Currency currency,
            UUID idempotencyKey
    ) {
        // Находим и блокируем счёт клиента
        Account toAccount = accountRepository
                .findForUpdateByCustomerIdAndCurrency(customerId, currency)
                .orElseThrow(() -> new AccountNotFoundException(currency));

        Transaction existingTransaction = transactionRepository
                .findByIdempotencyKey(idempotencyKey)
                .orElse(null);

        String requestHash = calculateRequestHash(
                customerId, amount, currency
        );

        if (existingTransaction != null) {
            if (!existingTransaction.getRequestHash().equals(requestHash)) {
                throw new IdempotencyKeyUsedException();
            }

            return existingTransaction;
        }

        if (toAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountIsNotActiveException();
        }

        BigDecimal newBalance = toAccount.getBalance().add(amount);
        toAccount.setBalance(newBalance);

        String publicId = UlidCreator.getUlid().toString();

        Transaction savedTransaction = new Transaction(
                publicId,
                requestHash,
                idempotencyKey,
                null,
                toAccount,
                TransactionType.DEPOSIT,
                null,
                null,
                amount,
                currency,
                TransactionStatus.COMPLETED,
                null,
                null
        );

        savedTransaction = transactionRepository.save(savedTransaction);

        LedgerEntry entry = new LedgerEntry(
                savedTransaction,
                toAccount,
                amount,
                currency
        );

        ledgerEntryRepository.save(entry);

        return savedTransaction;
    }


    private String calculateRequestHash(
            Long customerId,
            BigDecimal amount,
            Currency currency
    ) {
        String data = "DEPOSIT:"
                + customerId + ":"
                + amount.setScale(2, RoundingMode.UNNECESSARY).toPlainString() + ":"
                + currency.name();

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    data.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 is not available", e
            );
        }
    }
}
