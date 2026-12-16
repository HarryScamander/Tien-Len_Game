package com.harryscamander.tienlen.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Combination {
    public enum Type { SINGLE, PAIR, TRIPLE, QUAD, RUN, DOUBLE_RUN }

    private final Type type;
    private final List<Card> cards;
    private final int highRank;
    private final int highSuit;

    public Combination(Type type, List<Card> cards) {
        this.type = type;
        this.cards = new ArrayList<>(cards);
        Collections.sort(this.cards);
        Card high = this.cards.get(this.cards.size() - 1);
        this.highRank = high.getRank().getValue();
        this.highSuit = high.getSuit().getOrder();
    }

    public Type getType() {
        return type;
    }

    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public int getHighRank() {
        return highRank;
    }

    public int getHighSuit() {
        return highSuit;
    }

    public int size() {
        return cards.size();
    }

    public int totalValue() {
        int total = 0;
        for (Card c : cards) {
            total += c.getRank().getValue();
        }
        return total;
    }

    public boolean containsTwo() {
        for (Card c : cards) {
            if (c.getRank() == Rank.TWO) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(cards.get(i).shortName());
        }
        return sb.toString();
    }
}
