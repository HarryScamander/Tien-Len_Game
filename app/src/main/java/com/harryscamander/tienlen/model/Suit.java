package com.harryscamander.tienlen.model;

public enum Suit {
    SPADES("\u2660", 1),
    CLUBS("\u2663", 2),
    DIAMONDS("\u2666", 3),
    HEARTS("\u2665", 4);

    private final String symbol;
    private final int order;

    Suit(String symbol, int order) {
        this.symbol = symbol;
        this.order = order;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getOrder() {
        return order;
    }

    public boolean isRed() {
        return this == DIAMONDS || this == HEARTS;
    }
}
