package com.kou.wordcrush.game;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Finds every distinct valid word currently formable on a GameBoard.
 *
 * Algorithm: depth-first search starting at each cell, walking 8-direction
 * neighbours, with a `visited` matrix so the same cell isn't reused in
 * one path. At each step, if the accumulated prefix is a valid word
 * (length ≥ 3 and in the dictionary) it's added to the result set.
 *
 * Depth is capped at MAX_DEPTH because words longer than ~7 letters are
 * vanishingly rare on a small grid AND each extra depth multiplies cost
 * by ~8.
 */
public class WordSearcher {

    private static final int MAX_DEPTH = 7;
    private static final Locale TR = Locale.forLanguageTag("tr");

    private final GameBoard board;
    private final Dictionary dictionary;

    public WordSearcher(GameBoard board, Dictionary dictionary) {
        this.board = board;
        this.dictionary = dictionary;
    }

    /** Returns the set of distinct valid words discovered on the board. */
    public Set<String> findAllValidWords() {
        Set<String> found = new HashSet<>();
        int size = board.getSize();
        boolean[][] visited = new boolean[size][size];
        char[] buffer = new char[MAX_DEPTH];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                dfs(row, col, buffer, 0, visited, found);
            }
        }
        return found;
    }

    private void dfs(int row, int col, char[] buffer, int depth,
                     boolean[][] visited, Set<String> found) {
        int size = board.getSize();
        if (row < 0 || row >= size || col < 0 || col >= size) return;
        if (visited[row][col]) return;
        if (depth >= MAX_DEPTH) return;

        LetterTile tile = board.getTile(new Position(row, col));
        if (tile == null) return;

        buffer[depth] = tile.getLetter();
        int len = depth + 1;
        String prefix = new String(buffer, 0, len).toUpperCase(TR);

        // Prefix pruning: if no dictionary word starts with this prefix,
        // every deeper extension is hopeless — bail out immediately.
        if (!dictionary.hasPrefix(prefix)) return;

        if (len >= 3 && dictionary.contains(prefix)) {
            found.add(prefix);
        }

        visited[row][col] = true;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                dfs(row + dr, col + dc, buffer, len, visited, found);
            }
        }
        visited[row][col] = false;
    }
}
