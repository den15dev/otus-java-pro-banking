package dev.den15.banking.controller.rest.transaction.v1.dto;

import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.transaction.enums.TransactionDeclineReason;
import dev.den15.banking.domain.transaction.enums.TransactionMethod;
import dev.den15.banking.domain.transaction.enums.TransactionStatus;
import dev.den15.banking.domain.transaction.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponseDTO(
        String publicId,
        String fromAccountNumber,
        String toAccountNumber,
        TransactionType type,
        TransactionMethod method,
        String recipientIdentifier,
        String sender,
        String recipient,
        BigDecimal amount,
        Currency currency,
        TransactionStatus status,
        TransactionDeclineReason declineReason,
        String declineMessage,
        Instant createdAt
) {}