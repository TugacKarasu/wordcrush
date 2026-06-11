package com.kou.wordcrush.game.power;

import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.Position;

/**
 * Spawned on a valid 5-letter word. Clears a 3x3 region centered on
 * `center` (or whatever fits inside the board) and refills.
 */
public class AreaBombPower extends SpecialPower {
    @Override
    public void apply(GameBoard board, Position center) {
        int size = board.getSize();
        int cr = center.getRow();
        int cc = center.getCol();
        for (int row = cr - 1; row <= cr + 1; row++) {
            for (int col = cc - 1; col <= cc + 1; col++) {
                if (row >= 0 && row < size && col >= 0 && col < size) {
                    board.setTile(new Position(row, col), null);
                }
            }
        }
        board.fillEmptyCells();
    }
}
