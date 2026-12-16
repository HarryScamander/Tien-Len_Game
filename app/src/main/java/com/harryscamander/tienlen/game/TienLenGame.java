package com.harryscamander.tienlen.game;

import com.harryscamander.tienlen.model.Card;
import com.harryscamander.tienlen.model.Combination;
import com.harryscamander.tienlen.model.Player;
import com.harryscamander.tienlen.model.Rank;
import com.harryscamander.tienlen.model.Suit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Game state machine for a single round of Tiến Lên.
 * The holder of the 3♠ plays first and that first play must include the 3♠.
 * When every other player passes, the last player to play leads a new trick.
 * The round ends as soon as the first player runs out of cards.
 */
public class TienLenGame {

    public interface Listener {
        void onRoundStarted(List<Player> players, Player starter);

        void onPlayed(Player player, Combination combination);

        void onPassed(Player player);

        void onTurnChanged(Player player, boolean canPass, boolean isFirstMoveOfRound);

        void onRoundEnded(Player winner);
    }

    private final List<Player> players;
    private final Listener listener;
    private final Random rng;

    private Combination table;
    private int current;
    private int lastPlayer = -1;
    private int passesInRow;
    private boolean firstMoveOfRound;
    private boolean roundOver;

    public TienLenGame(List<Player> players, Listener listener) {
        this(players, listener, new Random());
    }

    public TienLenGame(List<Player> players, Listener listener, Random rng) {
        this.players = new ArrayList<>(players);
        this.listener = listener;
        this.rng = rng;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Player getCurrentPlayer() {
        return roundOver ? null : players.get(current);
    }

    public Combination getTable() {
        return table;
    }

    public boolean isRoundOver() {
        return roundOver;
    }

    public boolean isFirstMoveOfRound() {
        return firstMoveOfRound;
    }

    public void startRound() {
        List<Card> deck = new ArrayList<>();
        for (Rank rank : Rank.values()) {
            for (Suit suit : Suit.values()) {
                deck.add(new Card(rank, suit));
            }
        }
        Collections.shuffle(deck, rng);

        for (Player p : players) {
            p.getHand().clear();
        }
        for (int i = 0; i < deck.size(); i++) {
            players.get(i % players.size()).getHand().add(deck.get(i));
        }
        for (Player p : players) {
            Collections.sort(p.getHand());
        }

        table = null;
        lastPlayer = -1;
        passesInRow = 0;
        roundOver = false;
        firstMoveOfRound = true;
        current = 0;
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getHand().contains(TienLenRules.threeOfSpades())) {
                current = i;
                break;
            }
        }

        listener.onRoundStarted(players, players.get(current));
        announceTurn();
    }

    public boolean play(Player player, List<Card> cards) {
        if (roundOver || players.get(current) != player) {
            return false;
        }
        Combination move = TienLenRules.classify(cards);
        if (move == null) {
            return false;
        }
        if (firstMoveOfRound && !cards.contains(TienLenRules.threeOfSpades())) {
            return false;
        }
        if (table != null && !TienLenRules.canBeat(move, table)) {
            return false;
        }
        if (!player.getHand().containsAll(cards)) {
            return false;
        }

        player.getHand().removeAll(cards);
        table = move;
        lastPlayer = players.indexOf(player);
        passesInRow = 0;
        firstMoveOfRound = false;

        listener.onPlayed(player, move);

        if (player.getHand().isEmpty()) {
            roundOver = true;
            listener.onRoundEnded(player);
            return true;
        }
        current = (current + 1) % players.size();
        announceTurn();
        return true;
    }

    public boolean pass(Player player) {
        if (roundOver || players.get(current) != player) {
            return false;
        }
        if (firstMoveOfRound || lastPlayer == -1) {
            return false;
        }

        passesInRow++;
        listener.onPassed(player);

        if (passesInRow >= players.size() - 1) {
            table = null;
            passesInRow = 0;
            current = lastPlayer;
        } else {
            current = (current + 1) % players.size();
        }
        announceTurn();
        return true;
    }

    private void announceTurn() {
        boolean canPass = !firstMoveOfRound && lastPlayer != -1 && lastPlayer != current;
        listener.onTurnChanged(players.get(current), canPass, firstMoveOfRound);
    }
}
