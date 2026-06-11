package com.kou.wordcrush.game.power;

import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.Position;

/**
 * Spawned on a valid 4-letter word. Clears the entire row of `center`
 * and refills with random letters.
 */
public class RowClearPower extends SpecialPower {
    @Override
    public void apply(GameBoard board, Position center) {
        int row = center.getRow();
        int size = board.getSize();
        for (int col = 0; col < size; col++) {
            board.setTile(new Position(row, col), null);
        }
        board.fillEmptyCells();
    }
}
