package com.kou.wordcrush.game;

import com.kou.wordcrush.game.power.SpecialPower;

/**
 * A single tile on the board: a letter, its score, and an optional SpecialPower.
 *
 * Immutable. To "add a power" to an existing tile we don't mutate it —
 * we construct a new LetterTile with the same letter+score plus the power.
 */
public final class LetterTile {

    private final char letter;
    private final int score;
    private final SpecialPower power;   // null = ordinary tile

    public LetterTile(char letter, int score) {
        this(letter, score, null);
    }

    public LetterTile(char letter, int score, SpecialPower power) {
        this.letter = letter;
        this.score = score;
        this.power = power;
    }

    public char getLetter()         { return letter; }
    public int getScore()           { return score; }
    public SpecialPower getPower()  { return power; }
    public boolean hasPower()       { return power != null; }

    @Override
    public String toString() {
        return letter + "(" + score + ")";   // e.g. "A(1)"
    }

    // ─────────────────────────────────────────────────────────────────
    // Static helper: scoring rule for the Turkish alphabet.
    // Values follow the Turkish Scrabble standard.
    //
    // It's `static` because the score for a letter doesn't depend on
    // any particular tile — give it a char, get back an int. No state.
    // ─────────────────────────────────────────────────────────────────
    public static int scoreFor(char letter) {
        switch (letter) {
            case 'A': case 'E': case 'İ': case 'K':
            case 'L': case 'N': case 'R': case 'T':
                return 1;
            case 'I': case 'M': case 'O': case 'S': case 'U':
                return 2;
            case 'B': case 'D': case 'Ü': case 'Y':
                return 3;
            case 'C': case 'Ç': case 'Ş': case 'Z':
                return 4;
            case 'G': case 'H': case 'P':
                return 5;
            case 'F': case 'Ö': case 'V':
                return 7;
            case 'Ğ':
                return 8;
            case 'J':
                return 10;
            default:
                throw new IllegalArgumentException(
                    "Unknown letter for scoring: " + letter);
        }
    }
}
