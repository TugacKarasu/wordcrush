package com.kou.wordcrush.game.joker;

import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.Position;

import java.util.Random;

/**
 * FreeSwap: swaps two random adjacent tiles.
 * (A "real" version would let the player pick two tiles via UI;
 * we simplify to an automatic random swap to keep the joker's
 * use(board, position) signature.)
 */
public class FreeSwapJoker extends Joker {

    public FreeSwapJoker() {
        this.name = "Free Swap Joker";
        this.goldCost = 125;
    }

    @Override
    public void use(GameBoard board, Position selected) {
        int size = board.getSize();
        Random random = new Random();
        // Pick a random row; pick a random column with at least one neighbor to the right.
        int row = random.nextInt(size);
        int col = random.nextInt(size - 1);
        Position a = new Position(row, col);
        Position b = new Position(row, col + 1);
        board.swap(a, b);
    }
}
