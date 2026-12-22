package dev.den15.banking.controller.rest.transaction.v1.mapper;

import dev.den15.banking.controller.rest.transaction.v1.dto.TransactionResponseDTO;
import dev.den15.banking.domain.transaction.entity.Transaction;
import dev.den15.banking.domain.transaction.enums.TransactionDeclineReason;

public final class TransactionResponseMapper {

    private TransactionResponseMapper() {
    }

    public static TransactionResponseDTO toResponseDTO(Transaction transaction) {
        TransactionDeclineReason declineReason = transaction.getDeclineReason();

        return new TransactionResponseDTO(
                transaction.getPublicId(),
                transaction.getFromAccount() != null
                        ? transaction.getFromAccount().getNumber()
                        : null,
                transaction.getToAccount() != null
                        ? transaction.getToAccount().getNumber()
                        : null,
                transaction.getType(),
                transaction.getMethod(),
                maskRecipientIdentifier(transaction.getRecipientIdentifier()),
                transaction.getSender() != null
                        ? transaction.getSender().getMaskedName()
                        : null,
                transaction.getRecipient() != null
                        ? transaction.getRecipient().getMaskedName()
                        : null,
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getStatus(),
                declineReason,
                declineReason != null ? declineReason.getMessage() : null,
                transaction.getCreatedAt()
        );
    }


    private static String maskRecipientIdentifier(String identifier) {
        if (identifier == null) {
            return null;
        }

        if (identifier.length() <= 4) {
            return "*";
        }

        return "*" + identifier.substring(identifier.length() - 4);
    }
}