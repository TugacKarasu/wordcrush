package com.kou.wordcrush.game.power;

import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.Position;

/**
 * Spawned on a valid 6-letter word. Clears the entire column of `center`
 * and refills with random letters.
 */
public class ColumnClearPower extends SpecialPower {
    @Override
    public void apply(GameBoard board, Position center) {
        int col = center.getCol();
        int size = board.getSize();
        for (int row = 0; row < size; row++) {
            board.setTile(new Position(row, col), null);
        }
        board.fillEmptyCells();
    }
}
