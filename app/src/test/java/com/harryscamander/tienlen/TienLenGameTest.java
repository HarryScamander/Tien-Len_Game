package com.harryscamander.tienlen;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.harryscamander.tienlen.ai.BotPlayer;
import com.harryscamander.tienlen.game.TienLenGame;
import com.harryscamander.tienlen.game.TienLenRules;
import com.harryscamander.tienlen.model.Card;
import com.harryscamander.tienlen.model.Player;
import com.harryscamander.tienlen.model.Rank;
import com.harryscamander.tienlen.model.Suit;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TienLenGameTest {

    private Card c(Rank rank, Suit suit) {
        return new Card(rank, suit);
    }

    private List<Player> newPlayers() {
        List<Player> players = new ArrayList<>();
        players.add(new Player("You", true));
        players.add(new BotPlayer("Bot 1"));
        players.add(new BotPlayer("Bot 2"));
        players.add(new BotPlayer("Bot 3"));
        return players;
    }

    private TienLenGame newGame(List<Player> players) {
        return new TienLenGame(players, new TienLenGame.Listener() {
            @Override
            public void onRoundStarted(List<Player> ps, Player starter) {
            }

            @Override
            public void onPlayed(Player player, com.harryscamander.tienlen.model.Combination combination) {
            }

            @Override
            public void onPassed(Player player) {
            }

            @Override
            public void onTurnChanged(Player player, boolean canPass, boolean firstMove) {
            }

            @Override
            public void onRoundEnded(Player winner) {
            }
        }, new Random(1));
    }

    @Test
    public void starterHoldsThreeOfSpades() {
        TienLenGame game = newGame(newPlayers());
        game.startRound();
        assertTrue(game.getCurrentPlayer().getHand().contains(TienLenRules.threeOfSpades()));
        assertEquals(13, game.getCurrentPlayer().getHand().size());
    }

    @Test
    public void firstPlayMustIncludeThreeOfSpades() {
        TienLenGame game = newGame(newPlayers());
        game.startRound();
        Player starter = game.getCurrentPlayer();
        List<Card> withoutThree = new ArrayList<>();
        withoutThree.add(c(Rank.FIVE, Suit.HEARTS));
        withoutThree.add(c(Rank.FIVE, Suit.DIAMONDS));
        starter.getHand().clear();
        starter.getHand().addAll(List.of(TienLenRules.threeOfSpades(),
                c(Rank.FIVE, Suit.HEARTS), c(Rank.FIVE, Suit.DIAMONDS), c(Rank.NINE, Suit.CLUBS)));
        assertFalse(game.play(starter, withoutThree));
        assertTrue(game.play(starter, List.of(TienLenRules.threeOfSpades())));
    }

    @Test
    public void cannotPassWhenLeading() {
        TienLenGame game = newGame(newPlayers());
        game.startRound();
        Player starter = game.getCurrentPlayer();
        assertFalse(game.pass(starter));
    }

    @Test
    public void trickClearsAfterAllOthersPassAndLeaderLeadsAgain() {
        TienLenGame game = newGame(newPlayers());
        game.startRound();
        List<Player> players = game.getPlayers();

        Player starter = game.getCurrentPlayer();
        int starterIndex = players.indexOf(starter);
        Player next = players.get((starterIndex + 1) % 4);
        Player third = players.get((starterIndex + 2) % 4);
        Player last = players.get((starterIndex + 3) % 4);

        starter.getHand().clear();
        starter.getHand().addAll(List.of(TienLenRules.threeOfSpades(), c(Rank.TEN, Suit.HEARTS)));
        next.getHand().clear();
        next.getHand().addAll(List.of(c(Rank.NINE, Suit.DIAMONDS), c(Rank.JACK, Suit.CLUBS),
                c(Rank.FIVE, Suit.SPADES)));
        third.getHand().clear();
        third.getHand().addAll(List.of(c(Rank.THREE, Suit.HEARTS), c(Rank.QUEEN, Suit.CLUBS)));
        last.getHand().clear();
        last.getHand().addAll(List.of(c(Rank.FOUR, Suit.DIAMONDS), c(Rank.KING, Suit.CLUBS)));

        assertTrue(game.play(starter, List.of(TienLenRules.threeOfSpades())));
        assertTrue(game.play(next, List.of(c(Rank.NINE, Suit.DIAMONDS))));
        assertTrue(game.pass(third));
        assertTrue(game.pass(last));
        assertTrue(game.pass(starter));

        assertEquals(next, game.getCurrentPlayer());
        assertEquals(null, game.getTable());
        assertTrue(game.play(next, List.of(c(Rank.JACK, Suit.CLUBS))));
        assertFalse(game.isRoundOver());
        assertEquals(third, game.getCurrentPlayer());
    }

    @Test
    public void playingOutOfTurnFails() {
        TienLenGame game = newGame(newPlayers());
        game.startRound();
        Player starter = game.getCurrentPlayer();
        Player other = game.getPlayers().get((game.getPlayers().indexOf(starter) + 1) % 4);
        assertFalse(game.play(other, List.of(other.getHand().get(0))));
        assertTrue(game.play(starter, List.of(TienLenRules.threeOfSpades())));
    }

    @Test
    public void roundEndsWhenFirstPlayerEmptiesHand() {
        List<Player> players = newPlayers();
        final Player[] winner = new Player[1];
        TienLenGame watched = new TienLenGame(players, new TienLenGame.Listener() {
            @Override
            public void onRoundStarted(List<Player> ps, Player s) {
            }

            @Override
            public void onPlayed(Player p, com.harryscamander.tienlen.model.Combination combination) {
            }

            @Override
            public void onPassed(Player p) {
            }

            @Override
            public void onTurnChanged(Player p, boolean canPass, boolean firstMove) {
            }

            @Override
            public void onRoundEnded(Player w) {
                winner[0] = w;
            }
        }, new Random(1));
        watched.startRound();
        Player starter = watched.getCurrentPlayer();
        starter.getHand().clear();
        starter.getHand().add(TienLenRules.threeOfSpades());
        assertTrue(watched.play(starter, List.of(TienLenRules.threeOfSpades())));
        assertEquals(starter, winner[0]);
        assertTrue(watched.isRoundOver());
    }
}
