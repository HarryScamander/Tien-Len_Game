package com.harryscamander.tienlen.model;

import java.util.Objects;

public class Card implements Comparable<Card> {
    private final Rank rank;
    private final Suit suit;

    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public Rank getRank() {
        return rank;
    }

    public Suit getSuit() {
        return suit;
    }

    public String shortName() {
        return rank.getLabel() + suit.getSymbol();
    }

    @Override
    public int compareTo(Card other) {
        int byRank = Integer.compare(rank.getValue(), other.rank.getValue());
        if (byRank != 0) {
            return byRank;
        }
        return Integer.compare(suit.getOrder(), other.suit.getOrder());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Card)) return false;
        Card card = (Card) o;
        return rank == card.rank && suit == card.suit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rank, suit);
    }

    @Override
    public String toString() {
        return shortName();
    }
}
