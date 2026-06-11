package com.kou.wordcrush.game;


import com.kou.wordcrush.game.ScoringEngine;
import com.kou.wordcrush.game.power.AreaBombPower;
import com.kou.wordcrush.game.power.ColumnClearPower;
import com.kou.wordcrush.game.power.MegaBombPower;
import com.kou.wordcrush.game.power.RowClearPower;
import com.kou.wordcrush.game.power.SpecialPower;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class GameSession {
    private final GameBoard board;
    private final Player player;
    private final ScoringEngine engine;
    private final int maxMoves;
    private int movesLeft;
    private int score;

    /** PDF stat-tracking fields. */
    private int wordsFound = 0;
    private String longestWord = "";
    private final long startTimeMillis = System.currentTimeMillis();

    public GameSession(GameBoard board, Player player, ScoringEngine engine, int maxMoves) {
        this.board = board;
        this.player = player;
        this.engine = engine;
        this.maxMoves = maxMoves;
        this.movesLeft = maxMoves;
        this.score = 0;
    }
    public SubmitResult submit(List<Position> path) {
        if (isOver()) {
            return new SubmitResult(false, 0, "", movesLeft);
        }

        List<LetterTile> tiles = new ArrayList<>();
        for (Position pos : path) {
            tiles.add(board.getTile(pos));
        }

        int points = engine.scoreFor(tiles);
        String word = engine.lettersOf(tiles);
        movesLeft--;
        if (points > 0) {
            score += points;
            wordsFound++;
            if (word.length() > longestWord.length()) longestWord = word;

            // ── Special tiles: collect any powers in the submitted path ──
            List<SpecialPower> triggered = new ArrayList<>();
            List<Position> centers = new ArrayList<>();
            for (int i = 0; i < tiles.size(); i++) {
                LetterTile t = tiles.get(i);
                if (t.hasPower()) {
                    triggered.add(t.getPower());
                    centers.add(path.get(i));
                }
            }

            // Replace the submitted tiles with fresh letters.
            board.replaceTilesAt(path);

            // Trigger any collected powers AFTER replacement so the
            // post-replacement neighbours get cleared too.
            for (int i = 0; i < triggered.size(); i++) {
                triggered.get(i).apply(board, centers.get(i));
            }

            // ── Spawn a new special tile based on the word length ──
            SpecialPower spawned = pickPowerForLength(word.length());
            if (spawned != null && !path.isEmpty()) {
                Position spawnPos = path.get(0);
                LetterTile current = board.getTile(spawnPos);
                if (current != null) {
                    board.setTile(spawnPos, new LetterTile(
                            current.getLetter(), current.getScore(), spawned));
                }
            }

            return new SubmitResult(true, points, word, movesLeft);
        } else {
            return new SubmitResult(false, 0, word, movesLeft);
        }
    }

    /** Returns the SpecialPower to spawn for a word of the given length, or null. */
    private SpecialPower pickPowerForLength(int len) {
        if (len == 4) return new RowClearPower();
        if (len == 5) return new AreaBombPower();
        if (len == 6) return new ColumnClearPower();
        if (len >= 7) return new MegaBombPower();
        return null;
    }

    public int getWordsFound()          { return wordsFound; }
    public String getLongestWord()      { return longestWord; }
    public int getGridSize()            { return board.getSize(); }
    public long getDurationSeconds() {
        return (System.currentTimeMillis() - startTimeMillis) / 1000L;
    }
    public int getScore() {
        return score;
    }

    public int getMovesLeft() {
        return movesLeft;
    }

    public GameBoard getBoard() {
        return board;
    }

    public Player getPlayer() {
        return player;
    }

    public boolean isOver() {
        return movesLeft <= 0;
    }

    /**
     * Scans the current board for every distinct valid word that can still
     * be formed (3+ letters, 8-direction adjacency, no cell reuse).
     */
    public Set<String> findRemainingWords() {
        return new WordSearcher(board, Dictionary.getInstance()).findAllValidWords();
    }

    /** Convenience: how many distinct words are still findable. */
    public int countRemainingWords() {
        return findRemainingWords().size();
    }

    /**
     * If the board has zero formable words, fully reset it (clear + re-seed
     * dictionary words + refill).  Returns true if a reset happened.
     */
    public boolean shuffleIfNoWordsLeft() {
        if (findRemainingWords().isEmpty()) {
            board.resetBoard();
            return true;
        }
        return false;
    }
}
