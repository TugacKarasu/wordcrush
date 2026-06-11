package com.kou.wordcrush.game.joker;

import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.Position;

public abstract class Joker {
    protected String name;
    protected int goldCost;

    public abstract void use(GameBoard board, Position selected);

    public String getName() { return name; }
    public int getGoldCost() { return goldCost; }


    public enum JokerType {
        LOLLIPOP("Lollipop Joker"),
        FISH("Fish Joker"),
        WHEEL("Wheel Joker"),
        SHUFFLE("Shuffle Joker"),
        FREE_SWAP("Free Swap Joker"),
        PARTY_BOOSTER("Party Booster Joker");

        private final String displayName;

        JokerType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
