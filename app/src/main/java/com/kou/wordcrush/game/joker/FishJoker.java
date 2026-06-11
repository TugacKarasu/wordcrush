package com.kou.wordcrush.game.joker;

import com.kou.wordcrush.game.Dictionary;
import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.Position;

import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Fish: "fishes out" a whole row.
 * Guarantees that at least one dictionary word is placed in the new row.
 */
public class FishJoker extends Joker {

    public FishJoker() {
        this.name = "Fish Joker";
        this.goldCost = 100;
    }

    @Override
    public void use(GameBoard board, Position selected) {
        int size = board.getSize();
        int row = (selected != null) ? selected.getRow() : new Random().nextInt(size);

        // 1. Clear the row
        for (int col = 0; col < size; col++) {
            board.setTile(new Position(row, col), null);
        }

        // 2. Pick a word to place in this row
        Dictionary dict = Dictionary.getInstance();
        List<String> words = dict.getWordsInRange(3, Math.min(6, size));
        if (!words.isEmpty()) {
            Collections.shuffle(words);
            String word = words.get(0).toUpperCase();
            // Place it at col 0 (or random start if we want to be fancy)
            board.placeWord(word, row, 0, true);
        }

        // 3. Fill the gaps in the row (and the rest of the board if any)
        board.fillEmptyCells();
    }
}
