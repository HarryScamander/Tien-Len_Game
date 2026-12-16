package com.harryscamander.tienlen.model;

import java.util.ArrayList;
import java.util.List;

public class Player {
    private final String name;
    private final boolean human;
    private final List<Card> hand = new ArrayList<>();

    public Player(String name, boolean human) {
        this.name = name;
        this.human = human;
    }

    public String getName() {
        return name;
    }

    public boolean isHuman() {
        return human;
    }

    public List<Card> getHand() {
        return hand;
    }
}
