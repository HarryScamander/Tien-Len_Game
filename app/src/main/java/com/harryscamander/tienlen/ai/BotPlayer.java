package com.harryscamander.tienlen.ai;

import com.harryscamander.tienlen.game.TienLenRules;
import com.harryscamander.tienlen.model.Card;
import com.harryscamander.tienlen.model.Combination;
import com.harryscamander.tienlen.model.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple greedy bot: when following, it plays the cheapest valid beat
 * (including chops on 2s) and passes otherwise; when leading, it dumps its
 * lowest single, or its whole hand if that is a single valid combination.
 */
public class BotPlayer extends Player {

    public BotPlayer(String name) {
        super(name, false);
    }

    public List<Card> chooseMove(Combination table, boolean isFirstMoveOfRound) {
        List<Card> hand = getHand();
        if (isFirstMoveOfRound) {
            return lowestSingle(hand);
        }
        if (table == null) {
            Combination wholeHand = TienLenRules.classify(hand);
            if (wholeHand != null) {
                return new ArrayList<>(hand);
            }
            List<List<Card>> plays = TienLenRules.findPlays(hand, null);
            return plays.isEmpty() ? null : plays.get(0);
        }
        List<List<Card>> beats = TienLenRules.findPlays(hand, table);
        return beats.isEmpty() ? null : beats.get(0);
    }

    private List<Card> lowestSingle(List<Card> hand) {
        Card lowest = null;
        for (Card c : hand) {
            if (lowest == null || c.compareTo(lowest) < 0) {
                lowest = c;
            }
        }
        List<Card> move = new ArrayList<>();
        move.add(lowest);
        return move;
    }
}
