package dev.den15.banking.domain.account.exception;

import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.common.exception.DomainException;
import dev.den15.banking.domain.transaction.enums.TransactionMethod;

public class AccountNotFoundException extends DomainException {

    public AccountNotFoundException(Long id) {
        super(
                "Account with id " + id + " not found.",
                "ACCOUNT_NOT_FOUND"
        );
    }


    public AccountNotFoundException(String accountNumber) {
        super(
                "Account " + accountNumber + " not found.",
                "ACCOUNT_NOT_FOUND"
        );
    }


    public AccountNotFoundException(
            TransactionMethod transactionMethod,
            String recipientIdentifier,
            Currency currency
    ) {
        super(
                buildMessage(transactionMethod, recipientIdentifier, currency),
                "RECIPIENT_ACCOUNT_NOT_FOUND"
        );
    }


    public AccountNotFoundException(Currency currency) {
        super(
                "Account with currency " + currency + " not found.",
                "ACCOUNT_NOT_FOUND"
        );
    }


    private static String buildMessage(
            TransactionMethod transactionMethod,
            String recipientIdentifier,
            Currency currency
    ) {
        return switch (transactionMethod) {
            case ACCOUNT -> "Account " + recipientIdentifier + " not found.";
            case CARD -> "Account with card " + recipientIdentifier + " not found or the card is not active.";
            case PHONE -> "Account for " + recipientIdentifier
                    + " with currency " + currency + " not found.";
        };
    }
}