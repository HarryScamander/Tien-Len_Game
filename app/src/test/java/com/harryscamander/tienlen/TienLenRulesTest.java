package com.harryscamander.tienlen;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.harryscamander.tienlen.game.TienLenRules;
import com.harryscamander.tienlen.model.Card;
import com.harryscamander.tienlen.model.Combination;
import com.harryscamander.tienlen.model.Rank;
import com.harryscamander.tienlen.model.Suit;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class TienLenRulesTest {

    private Card c(Rank rank, Suit suit) {
        return new Card(rank, suit);
    }

    @Test
    public void classifiesBasicCombinations() {
        assertEquals(Combination.Type.SINGLE,
                TienLenRules.classify(List.of(c(Rank.FIVE, Suit.HEARTS))).getType());
        assertEquals(Combination.Type.PAIR, TienLenRules.classify(
                List.of(c(Rank.FIVE, Suit.HEARTS), c(Rank.FIVE, Suit.SPADES))).getType());
        assertEquals(Combination.Type.TRIPLE, TienLenRules.classify(
                List.of(c(Rank.KING, Suit.HEARTS), c(Rank.KING, Suit.SPADES),
                        c(Rank.KING, Suit.CLUBS))).getType());
        assertEquals(Combination.Type.QUAD, TienLenRules.classify(
                List.of(c(Rank.SEVEN, Suit.HEARTS), c(Rank.SEVEN, Suit.SPADES),
                        c(Rank.SEVEN, Suit.CLUBS), c(Rank.SEVEN, Suit.DIAMONDS))).getType());
    }

    @Test
    public void rejectsInvalidSets() {
        assertNull(TienLenRules.classify(
                List.of(c(Rank.FIVE, Suit.HEARTS), c(Rank.SIX, Suit.SPADES))));
        assertNull(TienLenRules.classify(
                List.of(c(Rank.FIVE, Suit.HEARTS), c(Rank.FIVE, Suit.SPADES),
                        c(Rank.SIX, Suit.CLUBS))));
        assertNull(TienLenRules.classify(List.of()));
    }

    @Test
    public void classifiesRunsAndDoubleRuns() {
        assertEquals(Combination.Type.RUN, TienLenRules.classify(
                List.of(c(Rank.FOUR, Suit.HEARTS), c(Rank.FIVE, Suit.SPADES),
                        c(Rank.SIX, Suit.CLUBS))).getType());
        assertEquals(Combination.Type.RUN, TienLenRules.classify(
                List.of(c(Rank.NINE, Suit.HEARTS), c(Rank.TEN, Suit.SPADES),
                        c(Rank.JACK, Suit.CLUBS), c(Rank.QUEEN, Suit.DIAMONDS))).getType());
        assertEquals(Combination.Type.DOUBLE_RUN, TienLenRules.classify(
                List.of(c(Rank.FIVE, Suit.HEARTS), c(Rank.FIVE, Suit.SPADES),
                        c(Rank.SIX, Suit.CLUBS), c(Rank.SIX, Suit.DIAMONDS),
                        c(Rank.SEVEN, Suit.HEARTS), c(Rank.SEVEN, Suit.SPADES))).getType());
    }

    @Test
    public void runsCannotContainTwosOrRepeatRanks() {
        assertNull(TienLenRules.classify(
                List.of(c(Rank.KING, Suit.HEARTS), c(Rank.ACE, Suit.SPADES),
                        c(Rank.TWO, Suit.CLUBS))));
        assertNull(TienLenRules.classify(
                List.of(c(Rank.FOUR, Suit.HEARTS), c(Rank.FOUR, Suit.SPADES),
                        c(Rank.FIVE, Suit.CLUBS))));
    }

    @Test
    public void higherCombinationsBeatLowerOnes() {
        Combination pairKings = TienLenRules.classify(
                List.of(c(Rank.KING, Suit.HEARTS), c(Rank.KING, Suit.SPADES)));
        Combination pairThrees = TienLenRules.classify(
                List.of(c(Rank.THREE, Suit.HEARTS), c(Rank.THREE, Suit.SPADES)));
        assertTrue(TienLenRules.canBeat(pairKings, pairThrees));
        assertFalse(TienLenRules.canBeat(pairThrees, pairKings));
    }

    @Test
    public void equalSingleRanksCompareBySuit() {
        Combination twoHearts = TienLenRules.classify(List.of(c(Rank.TWO, Suit.HEARTS)));
        Combination twoSpades = TienLenRules.classify(List.of(c(Rank.TWO, Suit.SPADES)));
        Combination twoClubs = TienLenRules.classify(List.of(c(Rank.TWO, Suit.CLUBS)));
        assertTrue(TienLenRules.canBeat(twoHearts, twoSpades));
        assertFalse(TienLenRules.canBeat(twoClubs, twoHearts));
        assertTrue(TienLenRules.canBeat(twoClubs, twoSpades));
    }

    @Test
    public void runsMustMatchLength() {
        Combination run456 = TienLenRules.classify(
                List.of(c(Rank.FOUR, Suit.HEARTS), c(Rank.FIVE, Suit.SPADES),
                        c(Rank.SIX, Suit.CLUBS)));
        Combination run567 = TienLenRules.classify(
                List.of(c(Rank.FIVE, Suit.HEARTS), c(Rank.SIX, Suit.SPADES),
                        c(Rank.SEVEN, Suit.CLUBS)));
        Combination run4567 = TienLenRules.classify(
                List.of(c(Rank.FOUR, Suit.HEARTS), c(Rank.FIVE, Suit.SPADES),
                        c(Rank.SIX, Suit.CLUBS), c(Rank.SEVEN, Suit.DIAMONDS)));
        assertTrue(TienLenRules.canBeat(run567, run456));
        assertFalse(TienLenRules.canBeat(run456, run567));
        assertFalse(TienLenRules.canBeat(run4567, run567));
    }

    @Test
    public void quadChopsSingleAndPairOfTwos() {
        Combination quad = TienLenRules.classify(
                List.of(c(Rank.THREE, Suit.HEARTS), c(Rank.THREE, Suit.SPADES),
                        c(Rank.THREE, Suit.CLUBS), c(Rank.THREE, Suit.DIAMONDS)));
        Combination singleTwo = TienLenRules.classify(List.of(c(Rank.TWO, Suit.HEARTS)));
        Combination pairTwos = TienLenRules.classify(
                List.of(c(Rank.TWO, Suit.HEARTS), c(Rank.TWO, Suit.SPADES)));
        assertTrue(TienLenRules.canBeat(quad, singleTwo));
        assertTrue(TienLenRules.canBeat(quad, pairTwos));
        assertFalse(TienLenRules.canBeat(quad, TienLenRules.classify(
                List.of(c(Rank.TWO, Suit.HEARTS), c(Rank.TWO, Suit.SPADES),
                        c(Rank.TWO, Suit.CLUBS)))));
        assertFalse(TienLenRules.canBeat(quad, TienLenRules.classify(
                List.of(c(Rank.KING, Suit.HEARTS)))));
    }

    @Test
    public void doubleRunsChopTwos() {
        List<Card> sixCards = Arrays.asList(
                c(Rank.FIVE, Suit.HEARTS), c(Rank.FIVE, Suit.SPADES),
                c(Rank.SIX, Suit.CLUBS), c(Rank.SIX, Suit.DIAMONDS),
                c(Rank.SEVEN, Suit.HEARTS), c(Rank.SEVEN, Suit.SPADES));
        List<Card> eightCards = Arrays.asList(
                c(Rank.FOUR, Suit.HEARTS), c(Rank.FOUR, Suit.SPADES),
                c(Rank.FIVE, Suit.CLUBS), c(Rank.FIVE, Suit.DIAMONDS),
                c(Rank.SIX, Suit.HEARTS), c(Rank.SIX, Suit.SPADES),
                c(Rank.SEVEN, Suit.CLUBS), c(Rank.SEVEN, Suit.DIAMONDS));
        Combination doubleRun3 = TienLenRules.classify(sixCards);
        Combination doubleRun4 = TienLenRules.classify(eightCards);
        Combination singleTwo = TienLenRules.classify(List.of(c(Rank.TWO, Suit.HEARTS)));
        Combination pairTwos = TienLenRules.classify(
                List.of(c(Rank.TWO, Suit.HEARTS), c(Rank.TWO, Suit.SPADES)));
        Combination tripleTwos = TienLenRules.classify(
                List.of(c(Rank.TWO, Suit.HEARTS), c(Rank.TWO, Suit.SPADES),
                        c(Rank.TWO, Suit.CLUBS)));
        Combination quadTwos = TienLenRules.classify(
                List.of(c(Rank.TWO, Suit.HEARTS), c(Rank.TWO, Suit.SPADES),
                        c(Rank.TWO, Suit.CLUBS), c(Rank.TWO, Suit.DIAMONDS)));

        assertTrue(TienLenRules.canBeat(doubleRun3, singleTwo));
        assertTrue(TienLenRules.canBeat(doubleRun3, pairTwos));
        assertFalse(TienLenRules.canBeat(doubleRun3, tripleTwos));
        assertTrue(TienLenRules.canBeat(doubleRun4, tripleTwos));
        assertTrue(TienLenRules.canBeat(doubleRun4, quadTwos));
        assertTrue(TienLenRules.canBeat(doubleRun4, doubleRun3));
        assertFalse(TienLenRules.canBeat(doubleRun3, doubleRun4));
    }

    @Test
    public void findPlaysOnlyReturnsValidBeats() {
        List<Card> hand = Arrays.asList(
                c(Rank.THREE, Suit.SPADES), c(Rank.THREE, Suit.HEARTS),
                c(Rank.FOUR, Suit.CLUBS), c(Rank.EIGHT, Suit.DIAMONDS),
                c(Rank.TWO, Suit.HEARTS));
        Combination table = TienLenRules.classify(List.of(c(Rank.FIVE, Suit.CLUBS)));
        List<List<Card>> plays = TienLenRules.findPlays(hand, table);
        for (List<Card> play : plays) {
            Combination combination = TienLenRules.classify(play);
            assertTrue(combination != null && TienLenRules.canBeat(combination, table));
        }
        assertFalse(plays.isEmpty());
    }
}
