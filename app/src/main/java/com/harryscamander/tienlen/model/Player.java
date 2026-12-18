package com.harryscamander.tienlen.model;

import java.util.ArrayList;
import java.util.List;

public class Player {
    private final String name;
    private final boolean human;
    private final List<Card> hand = new ArrayList<>();
    private int totalScore;
    private int lastDelta;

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

    public int getTotalScore() {
        return totalScore;
    }

    public void addScore(int delta) {
        lastDelta = delta;
        totalScore += delta;
    }

    public int getLastDelta() {
        return lastDelta;
    }

    public void resetScores() {
        totalScore = 0;
        lastDelta = 0;
    }
}
