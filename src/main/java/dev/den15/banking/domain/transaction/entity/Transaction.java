package dev.den15.banking.domain.transaction.entity;

import dev.den15.banking.domain.account.entity.Account;
import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.transaction.enums.TransactionDeclineReason;
import dev.den15.banking.domain.transaction.enums.TransactionType;
import dev.den15.banking.domain.transaction.enums.TransactionMethod;
import dev.den15.banking.domain.transaction.enums.TransactionStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.EmbeddedColumnNaming;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, length = 26)
    private String publicId;

    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    @Column(name = "idempotency_key", nullable = false, unique = true)
    private UUID idempotencyKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id")
    private Account toAccount;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", length = 20)
    private TransactionMethod method;

    @Column(name = "recipient_identifier", length = 100)
    private String recipientIdentifier;

    @Embedded
    @EmbeddedColumnNaming("sender_%s")
    private TransactionParty sender;

    @Embedded
    @EmbeddedColumnNaming("recipient_%s")
    private TransactionParty recipient;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", nullable = false, length = 3)
    private Currency currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TransactionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "decline_reason", length = 50)
    private TransactionDeclineReason declineReason;

    @Column(name = "payment_purpose", length = 140)
    private String paymentPurpose;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Transaction() {
    }

    public Transaction(
            String publicId,
            String requestHash,
            UUID idempotencyKey,
            Account fromAccount,
            Account toAccount,
            TransactionType type,
            TransactionMethod method,
            String recipientIdentifier,
            TransactionParty sender,
            TransactionParty recipient,
            BigDecimal amount,
            Currency currency,
            TransactionStatus status,
            TransactionDeclineReason declineReason,
            String paymentPurpose
    ) {
        this.publicId = publicId;
        this.requestHash = requestHash;
        this.idempotencyKey = idempotencyKey;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.type = type;
        this.method = method;
        this.recipientIdentifier = recipientIdentifier;
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.declineReason = declineReason;
        this.paymentPurpose = paymentPurpose;
    }

    public Long getId() {
        return id;
    }

    public String getPublicId() {
        return publicId;
    }

    public String getRequestHash() {
        return requestHash;
    }

    public UUID getIdempotencyKey() {
        return idempotencyKey;
    }

    public Account getFromAccount() {
        return fromAccount;
    }

    public Account getToAccount() {
        return toAccount;
    }

    public TransactionType getType() {
        return type;
    }

    public TransactionMethod getMethod() {
        return method;
    }

    public String getRecipientIdentifier() {
        return recipientIdentifier;
    }

    public TransactionParty getSender() {
        return sender;
    }

    public TransactionParty getRecipient() {
        return recipient;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public TransactionDeclineReason getDeclineReason() {
        return declineReason;
    }

    public String getPaymentPurpose() {
        return paymentPurpose;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }


    public void decline(TransactionDeclineReason reason) {
        this.status = TransactionStatus.DECLINED;
        this.declineReason = Objects.requireNonNull(reason);
    }


    public String getMaskedRecipientIdentifier() {
        if (recipientIdentifier == null) {
            return null;
        }

        int length = recipientIdentifier.length();

        if (length <= 4) {
            return "*";
        }

        return "*" + recipientIdentifier.substring(length - 4);
    }
}
