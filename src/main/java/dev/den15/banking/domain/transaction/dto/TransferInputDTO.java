package dev.den15.banking.domain.transaction.dto;

import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.transaction.enums.TransactionMethod;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferInputDTO(
        Long customerId,
        UUID idempotencyKey,
        TransactionMethod method,
        String recipientIdentifier,
        BigDecimal amount,
        Currency currency,
        String paymentPurpose
) {}