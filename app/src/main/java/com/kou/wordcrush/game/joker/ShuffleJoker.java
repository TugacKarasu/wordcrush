package com.kou.wordcrush.game.joker;

import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.Position;

public class ShuffleJoker extends Joker {

    public ShuffleJoker() {
        this.name = "Shuffle Joker";
        this.goldCost = 300;
    }

    @Override
    public void use(GameBoard board, Position selected) {
        board.shuffle();
    }
}
