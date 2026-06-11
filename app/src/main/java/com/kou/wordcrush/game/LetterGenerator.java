package com.kou.wordcrush.game;

import java.util.Random;

/**
 * Hands out random LetterTiles, weighted by Turkish letter frequency.
 *
 * Why a class? Because it owns state (the frequency pool, the scores,
 * the Random instance) that we want to set up once and reuse.
 */
public class LetterGenerator {

    /**
     * The "letter pool". Each letter appears here as many times as
     * it should occur in the average Turkish text. Common letters (A, E)
     * appear many times; rare letters (J, Ğ) appear once or twice.
     *
     * To pick a letter we just grab a random character from this string.
     * It's the "tickets in a hat" trick — no math, no lookup tables.
     */
    private final String pool;

    /** Java's pseudo-random number generator. */
    private final Random random;

    public LetterGenerator() {
        this.pool = buildPool();
        this.random = new Random();
    }

    /**
     * Hands back one randomly-chosen LetterTile, weighted by Turkish frequency.
     *
     * This is the only public method anyone outside this class will call.
     * Everything else is internal plumbing.
     */
    public LetterTile nextTile() {
        int index = random.nextInt(pool.length());   // 0 .. pool.length()-1
        char letter = pool.charAt(index);
        int score = LetterTile.scoreFor(letter);
        return new LetterTile(letter, score);
    }

    /**
     * Builds the weighted letter pool, called once from the constructor.
     *
     * Repeats each letter a number of times proportional to how often
     * it appears in Turkish. The exact numbers don't have to match the
     * Turkish dictionary perfectly — just the right *ratios*.
     */
    private String buildPool() {
        StringBuilder sb = new StringBuilder();
        // High frequency — 12 copies each
        repeat(sb, "AEİLRN", 12);
        // Medium frequency — 6 copies each
        repeat(sb, "KMTSYD", 6);
        // Low frequency — 1 copy each
        repeat(sb, "JĞFV", 1);
        // The rest — 3 copies each (a sensible default for everything not listed)
        repeat(sb, "BCÇGHIOÖPŞUÜZ", 3);
        return sb.toString();
    }

    /** Helper: appends `letters` to `sb`, `count` times each. */
    private void repeat(StringBuilder sb, String letters, int count) {
        for (int i = 0; i < count; i++) {
            sb.append(letters);
        }
    }

    public static void main(String[] args) {
        LetterGenerator gen = new LetterGenerator();
        LetterTile tile = gen.nextTile();
        System.out.println(tile);
        GameBoard board = new GameBoard(6, gen);
        System.out.println(board);
    }
}
