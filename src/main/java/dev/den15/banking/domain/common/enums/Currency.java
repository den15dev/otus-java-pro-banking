package dev.den15.banking.domain.common.enums;

import java.math.BigDecimal;

public enum Currency {

    RUB("₽", false, "810"),
    USD("$", true, "840"),
    EUR("€", false, "978");

    private final String symbol;
    private final boolean symbolBeforeAmount;
    private final String accountCode;

    Currency(
            String symbol,
            boolean symbolBeforeAmount,
            String accountCode
    ) {
        this.symbol = symbol;
        this.symbolBeforeAmount = symbolBeforeAmount;
        this.accountCode = accountCode;
    }

    public String getSymbol() {
        return symbol;
    }

    public boolean isSymbolBeforeAmount() {
        return symbolBeforeAmount;
    }

    public String getAccountCode() {
        return accountCode;
    }

    public String format(BigDecimal amount) {
        String value = amount.toPlainString();

        return symbolBeforeAmount
                ? symbol + value
                : value + " " + symbol;
    }
}
