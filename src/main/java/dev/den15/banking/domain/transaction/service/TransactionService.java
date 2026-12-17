package dev.den15.banking.domain.transaction.service;

import com.github.f4b6a3.ulid.UlidCreator;
import dev.den15.banking.domain.account.entity.Account;
import dev.den15.banking.domain.account.enums.AccountStatus;
import dev.den15.banking.domain.account.exception.AccountNotFoundException;
import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.common.validation.AmountValidator;
import dev.den15.banking.domain.transaction.entity.LedgerEntry;
import dev.den15.banking.domain.transaction.entity.Transaction;
import dev.den15.banking.domain.transaction.enums.TransactionDeclineReason;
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
        AmountValidator.validate(amount);
        amount = amount.setScale(2, RoundingMode.UNNECESSARY);

        // Находим и блокируем счёт клиента
        Account toAccount = accountRepository
                .findForUpdateByCustomerIdAndCurrency(customerId, currency)
                .orElseThrow(() -> new AccountNotFoundException(currency));

        Transaction existingTransaction = transactionRepository
                .findByIdempotencyKey(idempotencyKey)
                .orElse(null);

        String requestData = TransactionType.DEPOSIT + ":"
                + customerId + ":"
                + amount.toPlainString() + ":"
                + currency.name();

        String requestHash = calculateRequestHash(requestData);

        if (existingTransaction != null) {
            if (!existingTransaction.getRequestHash().equals(requestHash)) {
                throw new IdempotencyKeyUsedException();
            }

            return existingTransaction;
        }

        String publicId = UlidCreator.getUlid().toString();

        Transaction transaction = new Transaction(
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

        if (toAccount.getStatus() != AccountStatus.ACTIVE) {
            TransactionDeclineReason declineReason = resolveDeclineReason(toAccount.getStatus());

            transaction.decline(declineReason);

            return transactionRepository.save(transaction);
        }

        if (!toAccount.canCredit(amount)) {
            transaction.decline(TransactionDeclineReason.LIMIT_EXCEEDED);

            return transactionRepository.save(transaction);
        }

        toAccount.credit(amount);

        Transaction savedTransaction = transactionRepository.save(transaction);

        LedgerEntry entry = new LedgerEntry(
                savedTransaction,
                toAccount,
                amount,
                currency
        );

        ledgerEntryRepository.save(entry);

        return savedTransaction;
    }


    @Transactional
    public Transaction withdraw(
            Long customerId,
            BigDecimal amount,
            Currency currency,
            UUID idempotencyKey
    ) {
        AmountValidator.validate(amount);
        amount = amount.setScale(2, RoundingMode.UNNECESSARY);

        // Находим и блокируем счёт клиента
        Account fromAccount = accountRepository
                .findForUpdateByCustomerIdAndCurrency(customerId, currency)
                .orElseThrow(() -> new AccountNotFoundException(currency));

        Transaction existingTransaction = transactionRepository
                .findByIdempotencyKey(idempotencyKey)
                .orElse(null);

        String requestData = TransactionType.WITHDRAWAL + ":"
                + customerId + ":"
                + amount.toPlainString() + ":"
                + currency.name();

        String requestHash = calculateRequestHash(requestData);

        if (existingTransaction != null) {
            if (!existingTransaction.getRequestHash().equals(requestHash)) {
                throw new IdempotencyKeyUsedException();
            }

            return existingTransaction;
        }

        String publicId = UlidCreator.getUlid().toString();

        Transaction transaction = new Transaction(
                publicId,
                requestHash,
                idempotencyKey,
                fromAccount,
                null,
                TransactionType.WITHDRAWAL,
                null,
                null,
                amount,
                currency,
                TransactionStatus.COMPLETED,
                null,
                null
        );

        if (fromAccount.getStatus() != AccountStatus.ACTIVE) {
            TransactionDeclineReason declineReason = resolveDeclineReason(fromAccount.getStatus());

            transaction.decline(declineReason);

            return transactionRepository.save(transaction);
        }

        if (!fromAccount.canDebit(amount)) {
            transaction.decline(TransactionDeclineReason.INSUFFICIENT_FUNDS);

            return transactionRepository.save(transaction);
        }

        fromAccount.debit(amount);

        Transaction savedTransaction = transactionRepository.save(transaction);

        LedgerEntry entry = new LedgerEntry(
                savedTransaction,
                fromAccount,
                amount.negate(),
                currency
        );

        ledgerEntryRepository.save(entry);

        return savedTransaction;
    }


    private TransactionDeclineReason resolveDeclineReason(AccountStatus status) {
        return switch (status) {
            case BLOCKED -> TransactionDeclineReason.ACCOUNT_BLOCKED;
            case CLOSED -> TransactionDeclineReason.ACCOUNT_CLOSED;
            case ACTIVE -> throw new IllegalArgumentException(
                    "Active account has no decline reason"
            );
        };
    }


    private String calculateRequestHash(String data) {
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
