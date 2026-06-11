package com.kou.wordcrush.game;

/**
 * Result of a single submit() attempt in a GameSession.
 *
 * Immutable value object — once created, never changes. The UI inspects it
 * to decide what to draw: green flash on valid, red shake on invalid, etc.
 */
public final class SubmitResult {

    private final boolean valid;        // was the word accepted?
    private final int pointsEarned;     // 0 if invalid
    private final String word;          // the letters the player tried
    private final int movesLeftAfter;   // moves remaining after this submit

    public SubmitResult(boolean valid, int pointsEarned, String word, int movesLeftAfter) {
        this.valid = valid;
        this.pointsEarned = pointsEarned;
        this.word = word;
        this.movesLeftAfter = movesLeftAfter;
    }

    public boolean isValid()        { return valid; }
    public int getPointsEarned()    { return pointsEarned; }
    public String getWord()         { return word; }
    public int getMovesLeftAfter()  { return movesLeftAfter; }

    @Override
    public String toString() {
        return (valid ? "GEÇERLİ" : "GEÇERSİZ") + " '" + word + "' "
             + "+" + pointsEarned + " puan (kalan hamle: " + movesLeftAfter + ")";
    }
}
