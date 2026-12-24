package dev.den15.banking.domain.transaction.service;

import dev.den15.banking.domain.account.entity.Account;
import dev.den15.banking.domain.account.enums.AccountStatus;
import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.customer.entity.Customer;
import dev.den15.banking.domain.transaction.dto.TransferInputDTO;
import dev.den15.banking.domain.transaction.entity.LedgerEntry;
import dev.den15.banking.domain.transaction.entity.Transaction;
import dev.den15.banking.domain.transaction.entity.TransactionParty;
import dev.den15.banking.domain.transaction.enums.TransactionDeclineReason;
import dev.den15.banking.domain.transaction.enums.TransactionMethod;
import dev.den15.banking.domain.transaction.enums.TransactionStatus;
import dev.den15.banking.domain.transaction.enums.TransactionType;
import dev.den15.banking.domain.transaction.exception.IdempotencyKeyUsedException;
import dev.den15.banking.domain.transaction.exception.TransferToSameAccountException;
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
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTransferTest {

    private static final Long CUSTOMER_ID = 1L;
    private static final Long FROM_ACCOUNT_ID = 10L;
    private static final Long TO_ACCOUNT_ID = 20L;

    private static final String FROM_ACCOUNT_NUMBER = "12345678901234567890";
    private static final String TO_ACCOUNT_NUMBER = "12345678901234567891";

    private static final Currency CURRENCY = Currency.RUB;
    private static final BigDecimal AMOUNT = new BigDecimal("100.00");
    private static final BigDecimal FROM_INITIAL_BALANCE = new BigDecimal("1000.00");
    private static final BigDecimal TO_INITIAL_BALANCE = new BigDecimal("500.00");

    private static final String PAYMENT_PURPOSE = "Test transfer";

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    @InjectMocks
    private TransactionService transactionService;

    private Account fromAccount;
    private Account toAccount;

    private TransactionParty sender;
    private TransactionParty recipient;

    private UUID idempotencyKey;
    private TransferInputDTO inputDTO;


    @BeforeEach
    void setUp() {
        idempotencyKey = UUID.randomUUID();

        Customer senderCustomer = mock(Customer.class);
        Customer recipientCustomer = mock(Customer.class);

        fromAccount = new Account(
                senderCustomer,
                FROM_ACCOUNT_NUMBER,
                CURRENCY
        );

        toAccount = new Account(
                recipientCustomer,
                TO_ACCOUNT_NUMBER,
                CURRENCY
        );

        ReflectionTestUtils.setField(fromAccount, "id", FROM_ACCOUNT_ID);
        ReflectionTestUtils.setField(toAccount, "id", TO_ACCOUNT_ID);

        fromAccount.setBalance(FROM_INITIAL_BALANCE);
        toAccount.setBalance(TO_INITIAL_BALANCE);

        sender = new TransactionParty(
                "Иван",
                "Иванович",
                "Иванов"
        );

        recipient = new TransactionParty(
                "Пётр",
                "Петрович",
                "Петров"
        );

        inputDTO = new TransferInputDTO(
                CUSTOMER_ID,
                idempotencyKey,
                TransactionMethod.ACCOUNT,
                TO_ACCOUNT_NUMBER,
                AMOUNT,
                CURRENCY,
                PAYMENT_PURPOSE
        );

        when(accountRepository.findIdByCustomerIdAndCurrency(
                CUSTOMER_ID, CURRENCY
        )).thenReturn(Optional.of(FROM_ACCOUNT_ID));

        when(accountRepository.findIdByNumber(TO_ACCOUNT_NUMBER))
                .thenReturn(Optional.of(TO_ACCOUNT_ID));

        when(accountRepository.findForUpdateById(FROM_ACCOUNT_ID))
                .thenReturn(Optional.of(fromAccount));

        when(accountRepository.findForUpdateById(TO_ACCOUNT_ID))
                .thenReturn(Optional.of(toAccount));

        when(accountRepository.findRecipientByAccountId(FROM_ACCOUNT_ID))
                .thenReturn(sender);

        when(accountRepository.findRecipientByAccountId(TO_ACCOUNT_ID))
                .thenReturn(recipient);

        when(transactionRepository.findByIdempotencyKey(idempotencyKey))
                .thenReturn(Optional.empty());

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }


    @Test
    void transfer_shouldCompleteTransaction_whenTransferIsAllowed() {
        Transaction result = transactionService.transfer(inputDTO);

        assertThat(fromAccount.getBalance())
                .isEqualByComparingTo("900.00");

        assertThat(toAccount.getBalance())
                .isEqualByComparingTo("600.00");

        assertThat(result.getStatus())
                .isEqualTo(TransactionStatus.COMPLETED);

        assertThat(result.getDeclineReason()).isNull();

        assertThat(result.getType())
                .isEqualTo(TransactionType.TRANSFER);

        assertThat(result.getAmount())
                .isEqualByComparingTo(AMOUNT);

        assertThat(result.getCurrency()).isEqualTo(CURRENCY);
        assertThat(result.getFromAccount()).isSameAs(fromAccount);
        assertThat(result.getToAccount()).isSameAs(toAccount);
        assertThat(result.getIdempotencyKey()).isEqualTo(idempotencyKey);

        assertThat(result.getMethod())
                .isEqualTo(TransactionMethod.ACCOUNT);

        assertThat(result.getRecipientIdentifier())
                .isEqualTo(TO_ACCOUNT_NUMBER);

        assertThat(result.getPaymentPurpose())
                .isEqualTo(PAYMENT_PURPOSE);

        assertThat(result.getSender()).isSameAs(sender);
        assertThat(result.getRecipient()).isSameAs(recipient);

        verify(transactionRepository).save(result);

        ArgumentCaptor<LedgerEntry> entryCaptor =
                ArgumentCaptor.forClass(LedgerEntry.class);

        verify(ledgerEntryRepository, times(2))
                .save(entryCaptor.capture());

        List<LedgerEntry> entries = entryCaptor.getAllValues();

        LedgerEntry senderEntry = entries.get(0);
        LedgerEntry recipientEntry = entries.get(1);

        assertThat(senderEntry.getAmount())
                .isEqualByComparingTo(AMOUNT.negate());

        assertThat(senderEntry.getCurrency()).isEqualTo(CURRENCY);
        assertThat(senderEntry.getAccount()).isSameAs(fromAccount);
        assertThat(senderEntry.getTransaction()).isSameAs(result);

        assertThat(recipientEntry.getAmount())
                .isEqualByComparingTo(AMOUNT);

        assertThat(recipientEntry.getCurrency()).isEqualTo(CURRENCY);
        assertThat(recipientEntry.getAccount()).isSameAs(toAccount);
        assertThat(recipientEntry.getTransaction()).isSameAs(result);
    }


    @Test
    void transfer_shouldDeclineTransaction_whenInsufficientFunds() {
        BigDecimal balance = new BigDecimal("50.00");
        fromAccount.setBalance(balance);

        Transaction result = transactionService.transfer(inputDTO);

        assertThat(fromAccount.getBalance())
                .isEqualByComparingTo(balance);

        assertThat(toAccount.getBalance())
                .isEqualByComparingTo(TO_INITIAL_BALANCE);

        assertThat(result.getStatus())
                .isEqualTo(TransactionStatus.DECLINED);

        assertThat(result.getDeclineReason())
                .isEqualTo(TransactionDeclineReason.INSUFFICIENT_FUNDS);

        verify(transactionRepository).save(result);
        verifyNoInteractions(ledgerEntryRepository);
    }


    @Test
    void transfer_shouldDeclineTransaction_whenRecipientBalanceLimitExceeded() {
        BigDecimal balance = new BigDecimal("8999999950.00");
        toAccount.setBalance(balance);

        Transaction result = transactionService.transfer(inputDTO);

        assertThat(fromAccount.getBalance())
                .isEqualByComparingTo(FROM_INITIAL_BALANCE);

        assertThat(toAccount.getBalance())
                .isEqualByComparingTo(balance);

        assertThat(result.getStatus())
                .isEqualTo(TransactionStatus.DECLINED);

        assertThat(result.getDeclineReason())
                .isEqualTo(TransactionDeclineReason.LIMIT_EXCEEDED);

        verify(transactionRepository).save(result);
        verifyNoInteractions(ledgerEntryRepository);
    }


    @Test
    void transfer_shouldDeclineTransaction_whenCurrenciesDoNotMatch() {
        ReflectionTestUtils.setField(toAccount, "currency", Currency.USD);

        Transaction result = transactionService.transfer(inputDTO);

        assertThat(fromAccount.getBalance())
                .isEqualByComparingTo(FROM_INITIAL_BALANCE);

        assertThat(toAccount.getBalance())
                .isEqualByComparingTo(TO_INITIAL_BALANCE);

        assertThat(result.getStatus())
                .isEqualTo(TransactionStatus.DECLINED);

        assertThat(result.getDeclineReason())
                .isEqualTo(TransactionDeclineReason.CURRENCY_MISMATCH);

        verify(transactionRepository).save(result);
        verifyNoInteractions(ledgerEntryRepository);
    }


    @Test
    void transfer_shouldDeclineTransaction_whenSenderAccountIsBlocked() {
        fromAccount.setStatus(AccountStatus.BLOCKED);

        Transaction result = transactionService.transfer(inputDTO);

        assertThat(fromAccount.getBalance())
                .isEqualByComparingTo(FROM_INITIAL_BALANCE);

        assertThat(toAccount.getBalance())
                .isEqualByComparingTo(TO_INITIAL_BALANCE);

        assertThat(result.getStatus())
                .isEqualTo(TransactionStatus.DECLINED);

        assertThat(result.getDeclineReason())
                .isEqualTo(TransactionDeclineReason.ACCOUNT_BLOCKED);

        verify(transactionRepository).save(result);
        verifyNoInteractions(ledgerEntryRepository);
    }


    @Test
    void transfer_shouldDeclineTransaction_whenRecipientAccountIsBlocked() {
        toAccount.setStatus(AccountStatus.BLOCKED);

        Transaction result = transactionService.transfer(inputDTO);

        assertThat(fromAccount.getBalance())
                .isEqualByComparingTo(FROM_INITIAL_BALANCE);

        assertThat(toAccount.getBalance())
                .isEqualByComparingTo(TO_INITIAL_BALANCE);

        assertThat(result.getStatus())
                .isEqualTo(TransactionStatus.DECLINED);

        assertThat(result.getDeclineReason())
                .isEqualTo(TransactionDeclineReason.ACCOUNT_BLOCKED);

        verify(transactionRepository).save(result);
        verifyNoInteractions(ledgerEntryRepository);
    }


    @Test
    void transfer_shouldThrowException_whenTransferToSameAccount() {
        reset(accountRepository, transactionRepository);

        TransferInputDTO sameAccountInputDTO = new TransferInputDTO(
                CUSTOMER_ID,
                idempotencyKey,
                TransactionMethod.ACCOUNT,
                FROM_ACCOUNT_NUMBER,
                AMOUNT,
                CURRENCY,
                PAYMENT_PURPOSE
        );

        when(accountRepository.findIdByCustomerIdAndCurrency(
                CUSTOMER_ID, CURRENCY
        )).thenReturn(Optional.of(FROM_ACCOUNT_ID));

        when(accountRepository.findIdByNumber(FROM_ACCOUNT_NUMBER))
                .thenReturn(Optional.of(FROM_ACCOUNT_ID));

        assertThatThrownBy(() ->
                transactionService.transfer(sameAccountInputDTO)
        ).isInstanceOf(TransferToSameAccountException.class);

        assertThat(fromAccount.getBalance())
                .isEqualByComparingTo(FROM_INITIAL_BALANCE);

        assertThat(toAccount.getBalance())
                .isEqualByComparingTo(TO_INITIAL_BALANCE);

        verify(accountRepository, never())
                .findForUpdateById(anyLong());

        verifyNoInteractions(transactionRepository);
        verifyNoInteractions(ledgerEntryRepository);
    }


    @Test
    void transfer_shouldReturnExistingTransaction_whenRequestIsIdentical() {
        Transaction existingTransaction =
                transactionService.transfer(inputDTO);

        when(transactionRepository.findByIdempotencyKey(idempotencyKey))
                .thenReturn(Optional.of(existingTransaction));

        Transaction result = transactionService.transfer(inputDTO);

        assertThat(result).isSameAs(existingTransaction);

        assertThat(result.getStatus())
                .isEqualTo(TransactionStatus.COMPLETED);

        assertThat(fromAccount.getBalance())
                .isEqualByComparingTo("900.00");

        assertThat(toAccount.getBalance())
                .isEqualByComparingTo("600.00");

        verify(transactionRepository, times(1))
                .save(any(Transaction.class));

        verify(ledgerEntryRepository, times(2))
                .save(any(LedgerEntry.class));
    }


    @Test
    void transfer_shouldThrowException_whenIdempotencyKeyIsReusedWithDifferentAmount() {
        Transaction existingTransaction =
                transactionService.transfer(inputDTO);

        when(transactionRepository.findByIdempotencyKey(idempotencyKey))
                .thenReturn(Optional.of(existingTransaction));

        BigDecimal differentAmount = new BigDecimal("200.00");

        TransferInputDTO differentInputDTO = new TransferInputDTO(
                CUSTOMER_ID,
                idempotencyKey,
                TransactionMethod.ACCOUNT,
                TO_ACCOUNT_NUMBER,
                differentAmount,
                CURRENCY,
                PAYMENT_PURPOSE
        );

        assertThatThrownBy(() ->
                transactionService.transfer(differentInputDTO)
        ).isInstanceOf(IdempotencyKeyUsedException.class);

        assertThat(fromAccount.getBalance())
                .isEqualByComparingTo("900.00");

        assertThat(toAccount.getBalance())
                .isEqualByComparingTo("600.00");

        verify(transactionRepository, times(1))
                .save(any(Transaction.class));

        verify(ledgerEntryRepository, times(2))
                .save(any(LedgerEntry.class));
    }
}