package dev.den15.banking.domain.operation.dto;

import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.transaction.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record OperationSummaryDTO(
        Long id,
        TransactionType type,
        BigDecimal amount,
        Currency currency,
        String sender,
        String recipient,
        String paymentPurpose,
        Instant createdAt
) {}