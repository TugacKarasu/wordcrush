package com.kou.wordcrush.data;

/**
 * One game's worth of results. Immutable value object — built when a game
 * ends, stored, never modified.
 */
public final class ScoreRecord {

    private final long timestamp;       // when the game ended (ms since epoch)
    private final int gridSize;         // 6, 8, or 10
    private final int score;            // total points earned
    private final int wordCount;        // valid words submitted
    private final String longestWord;   // longest valid word
    private final int durationSeconds;  // how long the game lasted

    public ScoreRecord(long timestamp, int gridSize, int score,
                       int wordCount, String longestWord, int durationSeconds) {
        this.timestamp = timestamp;
        this.gridSize = gridSize;
        this.score = score;
        this.wordCount = wordCount;
        this.longestWord = longestWord;
        this.durationSeconds = durationSeconds;
    }

    public long getTimestamp()       { return timestamp; }
    public int getGridSize()         { return gridSize; }
    public int getScore()            { return score; }
    public int getWordCount()        { return wordCount; }
    public String getLongestWord()   { return longestWord; }
    public int getDurationSeconds()  { return durationSeconds; }

    // ─────────────────────────────────────────────────────────────────
    // Serialization — record <-> single string for SharedPreferences.
    // We use '|' as the field separator (Turkish words don't contain it).
    // ─────────────────────────────────────────────────────────────────

    private static final String SEP = "|";

    /** Serialize to "timestamp|gridSize|score|wordCount|longestWord|duration". */
    public String serialize() {
        return timestamp + SEP + gridSize + SEP + score + SEP
             + wordCount + SEP + longestWord + SEP + durationSeconds;
    }

    /** Parse a serialized line back into a ScoreRecord. */
    public static ScoreRecord deserialize(String line) {
        String[] parts = line.split("\\|");   // \\| because | is regex special
        if (parts.length != 6) {
            throw new IllegalArgumentException("Bad ScoreRecord line: " + line);
        }
        return new ScoreRecord(
                Long.parseLong(parts[0]),
                Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2]),
                Integer.parseInt(parts[3]),
                parts[4],
                Integer.parseInt(parts[5]));
    }
}
