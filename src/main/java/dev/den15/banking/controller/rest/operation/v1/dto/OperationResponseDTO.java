package dev.den15.banking.controller.rest.operation.v1.dto;

import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.transaction.enums.TransactionMethod;
import dev.den15.banking.domain.transaction.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record OperationResponseDTO(
        Long id,
        String transactionPublicId,
        TransactionType type,
        TransactionMethod method,
        String recipientIdentifier,
        BigDecimal amount,
        Currency currency,
        String sender,
        String recipient,
        String paymentPurpose,
        Instant createdAt
) {}