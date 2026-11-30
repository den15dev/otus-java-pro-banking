package dev.den15.banking.domain.common.enums;

import java.math.BigDecimal;

public enum Currency {

    RUB("₽", false),
    USD("$", true),
    EUR("€", false);

    private final String symbol;
    private final boolean symbolBeforeAmount;

    Currency(String symbol, boolean symbolBeforeAmount) {
        this.symbol = symbol;
        this.symbolBeforeAmount = symbolBeforeAmount;
    }

    public String getSymbol() {
        return symbol;
    }

    public boolean isSymbolBeforeAmount() {
        return symbolBeforeAmount;
    }

    public String format(BigDecimal amount) {
        String value = amount.toPlainString();

        return symbolBeforeAmount
                ? symbol + value
                : value + " " + symbol;
    }
}
