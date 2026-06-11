package com.kou.wordcrush.game.joker;

import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.Position;

/**
 * Wheel: "spins the wheel" — completely wipes the board and
 * restarts it with 6+ new words from the dictionary.
 * Effectively a "helpful reset" button.
 */
public class WheelJoker extends Joker {

    public WheelJoker() {
        this.name = "Wheel Joker";
        this.goldCost = 200;   // PDF
    }

    @Override
    public void use(GameBoard board, Position selected) {
        // Just call the reset logic on the board
        board.resetBoard();
    }
}
