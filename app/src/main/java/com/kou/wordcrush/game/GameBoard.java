package com.kou.wordcrush.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The 2D grid of LetterTiles for one game.
 *
 * Mutable container, immutable contents — the array of tiles changes
 * over time (tiles get cleared and replaced) but each LetterTile inside
 * never changes.
 */
public class GameBoard {

    private final int size;
    private final LetterTile[][] tiles;
    private final LetterGenerator generator;
    private final Random random = new Random();

    /**
     * Builds a fresh `size x size` board.
     * First places a few dictionary words, then fills remaining cells randomly.
     */
    public GameBoard(int size, LetterGenerator generator) {
        this.size = size;
        this.generator = generator;
        this.tiles = new LetterTile[size][size];
        
        resetBoard();
    }

    /**
     * Wipes the board and populates it with initial words and random tiles.
     */
    public void resetBoard() {
        clear();
        placeInitialWords();
        fillEmptyCells();
    }

    /**
     * Places the initial 6 words with specific diversity:
     * 1 Long (6+ letters), 3 Medium (4-5 letters), 2 Short (3 letters).
     */
    private void placeInitialWords() {
        // 1 Long word (6 to size-1 letters)
        placeWords(1, 6, size - 1);
        
        // 3 Medium words (4 to 5 letters)
        placeWords(3, 4, 5);
        
        // 2 Short words (3 letters)
        placeWords(2, 3, 3);
    }

    /**
     * Wipes the board clean (all nulls).
     */
    public void clear() {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                tiles[row][col] = null;
            }
        }
    }

    /**
     * Places a specific number of random words from the dictionary within a length range.
     */
    public void placeWords(int count, int minLen, int maxLen) {
        Dictionary dict;
        try {
            dict = Dictionary.getInstance();
        } catch (IllegalStateException e) {
            return;
        }

        if (dict.size() == 0) return;

        List<String> suitableWords = dict.getWordsInRange(minLen, Math.min(maxLen, size - 1));
        if (suitableWords.isEmpty()) return;

        Collections.shuffle(suitableWords);

        int placedCount = 0;
        int attempts = 0;
        int maxAttempts = 50; 

        for (String word : suitableWords) {
            if (placedCount >= count || attempts >= maxAttempts) break;

            if (tryPlaceWord(word.toUpperCase())) {
                placedCount++;
            }
            attempts++;
        }
    }

    /**
     * Original signature for compatibility.
     */
    public void placeWords(int count) {
        placeWords(count, 3, 6);
    }

    /**
     * Tries to place a word on the board. Returns true if successful.
     */
    private boolean tryPlaceWord(String word) {
        int len = word.length();
        
        // Try random positions and directions
        for (int attempt = 0; attempt < 20; attempt++) {
            boolean horizontal = random.nextBoolean();
            int row, col;

            if (horizontal) {
                row = random.nextInt(size);
                col = random.nextInt(size - len + 1);
            } else {
                row = random.nextInt(size - len + 1);
                col = random.nextInt(size);
            }

            if (canPlaceWord(word, row, col, horizontal)) {
                placeWord(word, row, col, horizontal);
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if a word can be placed at the given position without conflicts.
     */
    private boolean canPlaceWord(String word, int row, int col, boolean horizontal) {
        for (int i = 0; i < word.length(); i++) {
            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;

            if (r >= size || c >= size) {
                return false;
            }

            LetterTile existing = tiles[r][c];
            if (existing != null && existing.getLetter() != word.charAt(i)) {
                return false; // Conflict with existing letter
            }
        }
        return true;
    }

    /**
     * Places a word on the board at the given position.
     */
    public void placeWord(String word, int row, int col, boolean horizontal) {
        for (int i = 0; i < word.length(); i++) {
            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;

            char letter = word.charAt(i);
            tiles[r][c] = new LetterTile(letter, LetterTile.scoreFor(letter));
        }
    }

    public void shuffle() {
        List<LetterTile> allTiles = new ArrayList<>();

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                allTiles.add(tiles[row][col]);
            }
        }
        Collections.shuffle(allTiles);
        
        int index = 0;
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                tiles[row][col] = allTiles.get(index++);
            }
        }
    }

    /** Replaces every null cell with a fresh random tile. */
    public void fillEmptyCells() {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (tiles[row][col] == null) {
                    tiles[row][col] = generator.nextTile();
                }
            }
        }
    }

    public int getSize() { return size; }

    public LetterTile getTile(Position pos) {
        return tiles[pos.getRow()][pos.getCol()];
    }

    public void setTile(Position pos, LetterTile tile) {
        tiles[pos.getRow()][pos.getCol()] = tile;
    }

    /**
     * Replaces tiles at the given positions.
     * To keep the game playable, we don't just fill with random letters.
     * We attempt to "seed" a new dictionary word whenever tiles are replaced.
     */
    public void replaceTilesAt(List<Position> positions) {
        // 1. Mark target positions as null (empty)
        for (Position p : positions) {
            tiles[p.getRow()][p.getCol()] = null;
        }

        // 2. Try to place 1 new word somewhere in the empty spaces (or board)
        // This ensures the game continues to provide word opportunities.
        placeWords(1);

        // 3. Fill any remaining holes with random letters
        fillEmptyCells();
    }

    public void swap(Position a, Position b) {
        LetterTile temp = tiles[a.getRow()][a.getCol()];
        tiles[a.getRow()][a.getCol()] = tiles[b.getRow()][b.getCol()];
        tiles[b.getRow()][b.getCol()] = temp;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                sb.append(tiles[row][col].getLetter()).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
