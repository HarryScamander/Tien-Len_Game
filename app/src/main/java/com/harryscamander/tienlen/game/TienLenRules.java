package com.harryscamander.tienlen.game;

import com.harryscamander.tienlen.model.Card;
import com.harryscamander.tienlen.model.Combination;
import com.harryscamander.tienlen.model.Rank;
import com.harryscamander.tienlen.model.Suit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Rules for the classic Vietnamese Tiến Lên (Southern rules, simplified):
 * - Cards rank 3 (low) to 2 (high); suits break ties ♠ < ♣ < ♦ < ♥.
 * - Valid combinations: single, pair, triple, quad, run of 3+ consecutive
 *   ranks (no 2s), double run of 3+ consecutive pairs (no 2s).
 * - A play beats the table only with the same type (runs must match length),
 *   except chops:
 *     * a quad beats a single 2 or a pair of 2s,
 *     * 3 consecutive pairs beat a single 2 or a pair of 2s,
 *     * 4 consecutive pairs beat a single 2, a pair of 2s, a triple of 2s,
 *       a quad, and 3 consecutive pairs.
 * - A triple of 2s cannot be chopped (simplification).
 */
public final class TienLenRules {

    private TienLenRules() {
    }

    public static Card threeOfSpades() {
        return new Card(Rank.THREE, Suit.SPADES);
    }

    public static Combination classify(List<Card> cards) {
        int n = cards.size();
        if (n == 0) {
            return null;
        }
        List<Card> sorted = new ArrayList<>(cards);
        Collections.sort(sorted);

        if (n == 1) {
            return new Combination(Combination.Type.SINGLE, sorted);
        }
        if (n <= 4 && allSameRank(sorted)) {
            Combination.Type type = n == 2 ? Combination.Type.PAIR
                    : n == 3 ? Combination.Type.TRIPLE : Combination.Type.QUAD;
            return new Combination(type, sorted);
        }
        if (n >= 3 && isRun(sorted)) {
            return new Combination(Combination.Type.RUN, sorted);
        }
        if (n % 2 == 0 && isConsecutivePairs(sorted)) {
            return new Combination(Combination.Type.DOUBLE_RUN, sorted);
        }
        return null;
    }

    private static boolean allSameRank(List<Card> sorted) {
        Rank first = sorted.get(0).getRank();
        for (Card c : sorted) {
            if (c.getRank() != first) {
                return false;
            }
        }
        return true;
    }

    private static boolean isRun(List<Card> sorted) {
        if (sorted.get(sorted.size() - 1).getRank() == Rank.TWO) {
            return false;
        }
        for (int i = 1; i < sorted.size(); i++) {
            if (sorted.get(i).getRank().getValue() != sorted.get(i - 1).getRank().getValue() + 1) {
                return false;
            }
        }
        return true;
    }

    private static boolean isConsecutivePairs(List<Card> sorted) {
        if (sorted.size() < 6 || sorted.get(sorted.size() - 1).getRank() == Rank.TWO) {
            return false;
        }
        for (int i = 0; i < sorted.size(); i += 2) {
            if (i + 1 >= sorted.size()
                    || sorted.get(i).getRank() != sorted.get(i + 1).getRank()) {
                return false;
            }
            if (i > 0 && sorted.get(i).getRank().getValue() != sorted.get(i - 2).getRank().getValue() + 1) {
                return false;
            }
        }
        return true;
    }

    public static boolean canBeat(Combination move, Combination table) {
        if (move == null) {
            return false;
        }
        if (table == null) {
            return true;
        }
        Combination.Type mt = move.getType();
        Combination.Type tt = table.getType();

        if (mt == tt) {
            if (mt == Combination.Type.RUN && move.size() != table.size()) {
                return false;
            }
            if (mt == Combination.Type.DOUBLE_RUN) {
                if (move.size() == 8 && table.size() == 6) {
                    return true;
                }
                if (move.size() == 6 && table.size() == 8) {
                    return false;
                }
            }
            if (mt == Combination.Type.SINGLE) {
                if (move.getHighRank() != table.getHighRank()) {
                    return move.getHighRank() > table.getHighRank();
                }
                return move.getHighSuit() > table.getHighSuit();
            }
            return move.getHighRank() > table.getHighRank();
        }

        if (mt == Combination.Type.QUAD) {
            return (tt == Combination.Type.SINGLE || tt == Combination.Type.PAIR)
                    && table.getHighRank() == Rank.TWO.getValue();
        }
        if (mt == Combination.Type.DOUBLE_RUN) {
            if (move.size() == 8) {
                return tt == Combination.Type.SINGLE || tt == Combination.Type.PAIR
                        || tt == Combination.Type.TRIPLE || tt == Combination.Type.QUAD;
            }
            return (tt == Combination.Type.SINGLE || tt == Combination.Type.PAIR)
                    && table.getHighRank() == Rank.TWO.getValue();
        }
        return false;
    }

    public static int totalValue(List<Card> cards) {
        int total = 0;
        for (Card c : cards) {
            total += c.getRank().getValue();
        }
        return total;
    }

    /**
     * Enumerates every valid play from the hand that beats {@code table}
     * (or every valid play at all when {@code table} is null, i.e. when
     * leading). Results are sorted cheapest-first.
     */
    public static List<List<Card>> findPlays(List<Card> hand, Combination table) {
        Map<Integer, List<Card>> byRank = new TreeMap<>();
        for (Card c : hand) {
            byRank.computeIfAbsent(c.getRank().getValue(), k -> new ArrayList<>()).add(c);
        }

        List<List<Card>> candidates = new ArrayList<>();
        for (List<Card> group : byRank.values()) {
            candidates.add(new ArrayList<>(group.subList(0, 1)));
            if (group.size() >= 2) {
                candidates.add(new ArrayList<>(group.subList(0, 2)));
            }
            if (group.size() >= 3) {
                candidates.add(new ArrayList<>(group.subList(0, 3)));
            }
            if (group.size() == 4) {
                candidates.add(new ArrayList<>(group));
            }
        }

        List<Integer> values = new ArrayList<>(byRank.keySet());
        for (int len = 3; len <= values.size(); len++) {
            for (int i = 0; i + len <= values.size(); i++) {
                if (values.get(i + len - 1) >= Rank.TWO.getValue()) {
                    continue;
                }
                if (!consecutive(values, i, len)) {
                    continue;
                }
                List<Card> run = new ArrayList<>();
                for (int j = 0; j < len; j++) {
                    run.add(byRank.get(values.get(i + j)).get(0));
                }
                candidates.add(run);
            }
        }

        List<Integer> paired = new ArrayList<>();
        for (int v : values) {
            if (byRank.get(v).size() >= 2) {
                paired.add(v);
            }
        }
        for (int len = 3; len <= paired.size(); len++) {
            for (int i = 0; i + len <= paired.size(); i++) {
                if (paired.get(i + len - 1) >= Rank.TWO.getValue()) {
                    continue;
                }
                if (!consecutive(paired, i, len)) {
                    continue;
                }
                List<Card> doubleRun = new ArrayList<>();
                for (int j = 0; j < len; j++) {
                    List<Card> group = byRank.get(paired.get(i + j));
                    doubleRun.add(group.get(0));
                    doubleRun.add(group.get(1));
                }
                candidates.add(doubleRun);
            }
        }

        List<List<Card>> valid = new ArrayList<>();
        for (List<Card> candidate : candidates) {
            Combination combination = classify(candidate);
            if (combination != null && canBeat(combination, table)) {
                valid.add(candidate);
            }
        }
        valid.sort(Comparator.comparingInt(TienLenRules::totalValue));
        return valid;
    }

    private static boolean consecutive(List<Integer> values, int start, int len) {
        for (int j = 1; j < len; j++) {
            if (values.get(start + j) != values.get(start + j - 1) + 1) {
                return false;
            }
        }
        return true;
    }
}
