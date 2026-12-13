package dev.den15.banking.domain.transaction.enums;

public enum TransactionDeclineReason {
    INSUFFICIENT_FUNDS("Insufficient funds to complete the transaction."),
    ACCOUNT_BLOCKED("The account is blocked."),
    ACCOUNT_CLOSED("The account is closed."),
    CURRENCY_MISMATCH("The transaction currency does not match the account currency."),
    LIMIT_EXCEEDED("The transaction limit has been exceeded.");

    private final String message;

    TransactionDeclineReason(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
