package dev.den15.banking.domain.account.entity;

import dev.den15.banking.domain.account.enums.AccountStatus;
import dev.den15.banking.domain.account.exception.BalanceLimitExceededException;
import dev.den15.banking.domain.account.exception.InsufficientFundsException;
import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.common.validation.AmountValidator;
import dev.den15.banking.domain.customer.entity.Customer;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "number", nullable = false, unique = true, length = 20)
    private String number;

    @Column(name = "balance", nullable = false, precision = 12, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", nullable = false, length = 3)
    private Currency currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    private static final BigDecimal MAX_BALANCE = new BigDecimal("9000000000.00");

    protected Account() {
    }

    public Account(
            Customer customer,
            String number,
            Currency currency
    ) {
        this.customer = customer;
        this.number = number;
        this.currency = currency;
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getNumber() {
        return number;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Currency getCurrency() {
        return currency;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }


    public boolean canDebit(BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }


    public boolean canCredit(BigDecimal amount) {
        return balance.add(amount).compareTo(MAX_BALANCE) <= 0;
    }


    public void debit(BigDecimal amount) {
        AmountValidator.validate(amount);

        if (!canDebit(amount)) {
            throw new InsufficientFundsException();
        }

        this.balance = this.balance.subtract(amount);
    }


    public void credit(BigDecimal amount) {
        AmountValidator.validate(amount);

        if (!canCredit(amount)) {
            throw new BalanceLimitExceededException();
        }

        this.balance = this.balance.add(amount);
    }
}

