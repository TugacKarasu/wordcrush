package com.kou.wordcrush.game.power;

import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.Position;

/**
 * Spawned on a valid 7+-letter word. Clears a 5x5 region centered on
 * `center` (or whatever fits) and refills.
 */
public class MegaBombPower extends SpecialPower {
    @Override
    public void apply(GameBoard board, Position center) {
        int size = board.getSize();
        int cr = center.getRow();
        int cc = center.getCol();
        for (int row = cr - 2; row <= cr + 2; row++) {
            for (int col = cc - 2; col <= cc + 2; col++) {
                if (row >= 0 && row < size && col >= 0 && col < size) {
                    board.setTile(new Position(row, col), null);
                }
            }
        }
        board.fillEmptyCells();
    }
}
