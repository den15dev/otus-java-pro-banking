package dev.den15.banking.domain.transaction.service;

import dev.den15.banking.domain.account.entity.Account;
import dev.den15.banking.domain.account.enums.AccountStatus;
import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.customer.entity.Customer;
import dev.den15.banking.domain.transaction.entity.LedgerEntry;
import dev.den15.banking.domain.transaction.entity.Transaction;
import dev.den15.banking.domain.transaction.enums.TransactionDeclineReason;
import dev.den15.banking.domain.transaction.enums.TransactionStatus;
import dev.den15.banking.domain.transaction.enums.TransactionType;
import dev.den15.banking.domain.transaction.exception.IdempotencyKeyUsedException;
import dev.den15.banking.infrastructure.repository.AccountRepository;
import dev.den15.banking.infrastructure.repository.LedgerEntryRepository;
import dev.den15.banking.infrastructure.repository.TransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceWithdrawTest {

    private static final Long CUSTOMER_ID = 1L;
    private static final Currency CURRENCY = Currency.RUB;
    private static final BigDecimal AMOUNT = new BigDecimal("100.00");
    private static final BigDecimal INITIAL_BALANCE = new BigDecimal("1000.00");

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    @InjectMocks
    private TransactionService transactionService;

    private Account account;
    private UUID idempotencyKey;


    @BeforeEach
    void setUp() {
        idempotencyKey = UUID.randomUUID();

        Customer customer = mock(Customer.class);

        account = new Account(
                customer,
                "12345678901234567890",
                CURRENCY
        );

        account.setBalance(INITIAL_BALANCE);

        when(accountRepository.findForUpdateByCustomerIdAndCurrency(
                CUSTOMER_ID, CURRENCY
        )).thenReturn(Optional.of(account));

        when(transactionRepository.findByIdempotencyKey(idempotencyKey))
                .thenReturn(Optional.empty());

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }


    @Test
    void withdraw_shouldCompleteTransaction_whenAccountIsActiveAndFundsAreSufficient() {
        Transaction result = transactionService.withdraw(
                CUSTOMER_ID,
                AMOUNT,
                CURRENCY,
                idempotencyKey
        );

        assertThat(account.getBalance())
                .isEqualByComparingTo("900.00");

        assertThat(result.getStatus())
                .isEqualTo(TransactionStatus.COMPLETED);

        assertThat(result.getDeclineReason()).isNull();

        assertThat(result.getType())
                .isEqualTo(TransactionType.WITHDRAWAL);

        assertThat(result.getAmount())
                .isEqualByComparingTo(AMOUNT);

        assertThat(result.getCurrency()).isEqualTo(CURRENCY);
        assertThat(result.getFromAccount()).isSameAs(account);
        assertThat(result.getToAccount()).isNull();
        assertThat(result.getIdempotencyKey()).isEqualTo(idempotencyKey);

        verify(transactionRepository).save(result);

        ArgumentCaptor<LedgerEntry> entryCaptor =
                ArgumentCaptor.forClass(LedgerEntry.class);

        verify(ledgerEntryRepository).save(entryCaptor.capture());

        LedgerEntry entry = entryCaptor.getValue();

        assertThat(entry.getAmount()).isEqualByComparingTo(AMOUNT.negate());
        assertThat(entry.getCurrency()).isEqualTo(CURRENCY);
        assertThat(entry.getAccount()).isSameAs(account);
        assertThat(entry.getTransaction()).isSameAs(result);
    }


    @Test
    void withdraw_shouldDeclineTransaction_whenInsufficientFunds() {
        BigDecimal balance = new BigDecimal("50.00");
        account.setBalance(balance);

        Transaction result = transactionService.withdraw(
                CUSTOMER_ID,
                AMOUNT,
                CURRENCY,
                idempotencyKey
        );

        assertThat(account.getBalance())
                .isEqualByComparingTo(balance);

        assertThat(result.getStatus())
                .isEqualTo(TransactionStatus.DECLINED);

        assertThat(result.getDeclineReason())
                .isEqualTo(TransactionDeclineReason.INSUFFICIENT_FUNDS);

        verify(transactionRepository).save(result);
        verifyNoInteractions(ledgerEntryRepository);
    }


    @Test
    void withdraw_shouldDeclineTransaction_whenAccountIsBlocked() {
        account.setStatus(AccountStatus.BLOCKED);

        Transaction result = transactionService.withdraw(
                CUSTOMER_ID,
                AMOUNT,
                CURRENCY,
                idempotencyKey
        );

        assertThat(account.getBalance())
                .isEqualByComparingTo(INITIAL_BALANCE);

        assertThat(result.getStatus())
                .isEqualTo(TransactionStatus.DECLINED);

        assertThat(result.getDeclineReason())
                .isEqualTo(TransactionDeclineReason.ACCOUNT_BLOCKED);

        verify(transactionRepository).save(result);
        verifyNoInteractions(ledgerEntryRepository);
    }


    @Test
    void withdraw_shouldReturnExistingTransaction_whenRequestIsIdentical() {
        Transaction existingTransaction = transactionService.withdraw(
                CUSTOMER_ID,
                AMOUNT,
                CURRENCY,
                idempotencyKey
        );

        when(transactionRepository.findByIdempotencyKey(idempotencyKey))
                .thenReturn(Optional.of(existingTransaction));

        Transaction result = transactionService.withdraw(
                CUSTOMER_ID,
                AMOUNT,
                CURRENCY,
                idempotencyKey
        );

        assertThat(result).isSameAs(existingTransaction);

        assertThat(result.getStatus())
                .isEqualTo(TransactionStatus.COMPLETED);

        assertThat(account.getBalance())
                .isEqualByComparingTo("900.00");

        verify(transactionRepository, times(1))
                .save(any(Transaction.class));

        verify(ledgerEntryRepository, times(1))
                .save(any(LedgerEntry.class));
    }


    @Test
    void withdraw_shouldThrowException_whenIdempotencyKeyIsReusedWithDifferentAmount() {
        Transaction existingTransaction = transactionService.withdraw(
                CUSTOMER_ID,
                AMOUNT,
                CURRENCY,
                idempotencyKey
        );

        when(transactionRepository.findByIdempotencyKey(idempotencyKey))
                .thenReturn(Optional.of(existingTransaction));

        BigDecimal differentAmount = new BigDecimal("200.00");

        assertThatThrownBy(() -> transactionService.withdraw(
                CUSTOMER_ID,
                differentAmount,
                CURRENCY,
                idempotencyKey
        )).isInstanceOf(IdempotencyKeyUsedException.class);

        assertThat(account.getBalance())
                .isEqualByComparingTo("900.00");

        verify(transactionRepository, times(1))
                .save(any(Transaction.class));

        verify(ledgerEntryRepository, times(1))
                .save(any(LedgerEntry.class));
    }
}