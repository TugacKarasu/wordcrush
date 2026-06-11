package com.kou.wordcrush.game;

import java.util.List;

/**
 * Computes points for a submitted word, including combo bonuses.
 *
 * Per the PDF:
 *   - Main word must be 3+ letters AND in the dictionary, else 0 points.
 *   - Base score = sum of the tile letter scores.
 *   - Combo bonus: every contiguous sub-word of length 3+ that is ALSO
 *     a valid Turkish word adds its own letter sum on top.
 *
 * Dictionary is injected so this class stays testable with a fake dict.
 */
public class ScoringEngine {

    private final Dictionary dictionary;

    public ScoringEngine(Dictionary dictionary) {
        this.dictionary = dictionary;
    }

    /**
     * Returns the total score for the given tile sequence, or 0 if the
     * main word is too short or not in the dictionary.
     */
    public int scoreFor(List<LetterTile> tiles) {
        if (tiles.size() < 3) return 0;

        String mainWord = lettersOf(tiles);
        if (!dictionary.contains(mainWord)) return 0;

        int total = sumLetterScores(tiles);
        total += subWordBonus(tiles);
        return total;
    }

    /**
     * Sums the bonuses for every valid sub-word of length 3 or more,
     * not counting the full word itself.
     */
    private int subWordBonus(List<LetterTile> tiles) {
        int bonus = 0;
        int n = tiles.size();
        // Outer loop: substring length, from 3 up to n-1 (skip the full word).
        for (int len = 3; len < n; len++) {
            // Inner loop: starting index for that length.
            for (int start = 0; start + len <= n; start++) {
                List<LetterTile> sub = tiles.subList(start, start + len);
                if (dictionary.contains(lettersOf(sub))) {
                    bonus += sumLetterScores(sub);
                }
            }
        }
        return bonus;
    }

    /** Joins the tile letters into a String. e.g. [T,A,R] -> "TAR". */
    public String lettersOf(List<LetterTile> tiles) {
        StringBuilder sb = new StringBuilder();
        for (LetterTile t : tiles) {
            sb.append(t.getLetter());
        }
        return sb.toString();
    }

    /** Adds up the score values of every tile in the list. */
    private int sumLetterScores(List<LetterTile> tiles) {
        int sum = 0;
        for (LetterTile t : tiles) {
            sum += t.getScore();
        }
        return sum;
    }
}
