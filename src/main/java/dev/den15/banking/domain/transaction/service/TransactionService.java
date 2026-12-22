package dev.den15.banking.domain.transaction.service;

import com.github.f4b6a3.ulid.UlidCreator;
import dev.den15.banking.domain.account.entity.Account;
import dev.den15.banking.domain.account.enums.AccountStatus;
import dev.den15.banking.domain.account.exception.AccountNotFoundException;
import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.common.validation.AmountValidator;
import dev.den15.banking.domain.transaction.dto.TransferInputDTO;
import dev.den15.banking.domain.transaction.entity.LedgerEntry;
import dev.den15.banking.domain.transaction.entity.TransactionParty;
import dev.den15.banking.domain.transaction.entity.Transaction;
import dev.den15.banking.domain.transaction.enums.TransactionDeclineReason;
import dev.den15.banking.domain.transaction.enums.TransactionMethod;
import dev.den15.banking.domain.transaction.enums.TransactionStatus;
import dev.den15.banking.domain.transaction.enums.TransactionType;
import dev.den15.banking.domain.transaction.exception.IdempotencyKeyUsedException;
import dev.den15.banking.domain.transaction.exception.TransferToSameAccountException;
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


    @Transactional
    public Transaction transfer(TransferInputDTO inputDTO) {
        AmountValidator.validate(inputDTO.amount());
        BigDecimal amount = inputDTO.amount().setScale(2, RoundingMode.UNNECESSARY);

        // Находим ID счёта отправителя
        Long fromAccountId = accountRepository
                .findIdByCustomerIdAndCurrency(
                        inputDTO.customerId(),
                        inputDTO.currency()
                )
                .orElseThrow(() -> new AccountNotFoundException(inputDTO.currency()));

        // Находим ID счёта получателя
        Long toAccountId = findRecipientAccountId(
                inputDTO.method(),
                inputDTO.recipientIdentifier(),
                inputDTO.currency()
        );

        // Проверяем, что счета разные
        if (fromAccountId.equals(toAccountId)) {
            throw new TransferToSameAccountException();
        }

        // Определяем порядок блокировки
        Long firstId = Math.min(fromAccountId, toAccountId);
        Long secondId = Math.max(fromAccountId, toAccountId);

        // Блокируем счета строго по возрастанию ID,
        // чтобы избежать взаимную блокировку
        Account firstAccount = accountRepository
                .findForUpdateById(firstId)
                .orElseThrow(() -> new AccountNotFoundException(firstId));

        Account secondAccount = accountRepository
                .findForUpdateById(secondId)
                .orElseThrow(() -> new AccountNotFoundException(secondId));

        // Определяем, какой счёт является отправителем,
        // а какой — получателем
        Account fromAccount = firstAccount.getId().equals(fromAccountId)
                ? firstAccount
                : secondAccount;

        Account toAccount = firstAccount.getId().equals(toAccountId)
                ? firstAccount
                : secondAccount;

        // Проверяем, не является ли эта транзакция повторной
        Transaction existingTransaction = transactionRepository
                .findByIdempotencyKey(inputDTO.idempotencyKey())
                .orElse(null);

        String requestData = TransactionType.TRANSFER + ":"
                + inputDTO.customerId() + ":"
                + inputDTO.method() + ":"
                + inputDTO.recipientIdentifier() + ":"
                + amount.toPlainString() + ":"
                + inputDTO.currency().name() + ":"
                + inputDTO.paymentPurpose();

        String requestHash = calculateRequestHash(requestData);

        if (existingTransaction != null) {
            if (!existingTransaction.getRequestHash().equals(requestHash)) {
                throw new IdempotencyKeyUsedException();
            }

            return existingTransaction;
        }

        // Создаём транзакцию
        TransactionParty sender = accountRepository
                .findRecipientByAccountId(fromAccount.getId());

        TransactionParty recipient = accountRepository
                .findRecipientByAccountId(toAccount.getId());

        String publicId = UlidCreator.getUlid().toString();

        Transaction transaction = new Transaction(
                publicId,
                requestHash,
                inputDTO.idempotencyKey(),
                fromAccount,
                toAccount,
                TransactionType.TRANSFER,
                inputDTO.method(),
                inputDTO.recipientIdentifier(),
                sender,
                recipient,
                amount,
                inputDTO.currency(),
                TransactionStatus.COMPLETED,
                null,
                inputDTO.paymentPurpose()
        );

        // Проверка, что валюта счетов совпадает
        if (fromAccount.getCurrency() != toAccount.getCurrency()) {
            transaction.decline(TransactionDeclineReason.CURRENCY_MISMATCH);

            return transactionRepository.save(transaction);
        }

        // Проверка, что счёт отправителя активен
        if (fromAccount.getStatus() != AccountStatus.ACTIVE) {
            TransactionDeclineReason declineReason = resolveDeclineReason(fromAccount.getStatus());

            transaction.decline(declineReason);

            return transactionRepository.save(transaction);
        }

        // Проверка, что на счёте отправителя достаточно средств
        if (!fromAccount.canDebit(amount)) {
            transaction.decline(TransactionDeclineReason.INSUFFICIENT_FUNDS);

            return transactionRepository.save(transaction);
        }

        // Проверка, что счёт получателя активен
        if (toAccount.getStatus() != AccountStatus.ACTIVE) {
            TransactionDeclineReason declineReason = resolveDeclineReason(toAccount.getStatus());

            transaction.decline(declineReason);

            return transactionRepository.save(transaction);
        }

        // Проверка, что на счёте получателя
        // не будет превышен лимит средств
        if (!toAccount.canCredit(amount)) {
            transaction.decline(TransactionDeclineReason.LIMIT_EXCEEDED);

            return transactionRepository.save(transaction);
        }

        // Выполняем списывание и зачисление
        fromAccount.debit(amount);
        toAccount.credit(amount);

        Transaction savedTransaction = transactionRepository.save(transaction);

        LedgerEntry senderEntry = new LedgerEntry(
                savedTransaction,
                fromAccount,
                amount.negate(),
                inputDTO.currency()
        );

        LedgerEntry recipientEntry = new LedgerEntry(
                savedTransaction,
                toAccount,
                amount,
                inputDTO.currency()
        );

        ledgerEntryRepository.save(senderEntry);
        ledgerEntryRepository.save(recipientEntry);

        return savedTransaction;
    }


    private Long findRecipientAccountId(
            TransactionMethod method,
            String recipientIdentifier,
            Currency currency
    ) {
        return switch(method) {
            case ACCOUNT -> accountRepository
                    .findIdByNumber(recipientIdentifier)
                    .orElseThrow(() ->
                            new AccountNotFoundException(
                                    method,
                                    recipientIdentifier,
                                    currency
                            )
                    );

            case CARD -> accountRepository
                    .findIdByCardNumber(recipientIdentifier)
                    .orElseThrow(() ->
                            new AccountNotFoundException(
                                    method,
                                    recipientIdentifier,
                                    currency
                            )
                    );

            case PHONE -> accountRepository
                    .findIdByPhoneAndCurrency(
                            recipientIdentifier,
                            currency
                    )
                    .orElseThrow(() ->
                            new AccountNotFoundException(
                                    method,
                                    recipientIdentifier,
                                    currency
                            )
                    );
        };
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
