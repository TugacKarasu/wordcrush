package com.kou.wordcrush.game.power;

import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.Position;

public abstract class SpecialPower {
    public abstract void apply(GameBoard board, Position center);
}
