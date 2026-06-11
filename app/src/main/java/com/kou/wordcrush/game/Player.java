package com.kou.wordcrush.game;

import com.kou.wordcrush.game.joker.Joker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the human player and the data that follows them across games:
 * their username, current gold balance, and any jokers they've bought.
 *
 * username is final (one per Player object).
 * gold and jokers can change as the player spends/earns.
 */
public class Player {

    private final String username;
    private int gold;
    private final List<Joker> jokers = new ArrayList<>();

    public Player(String username, int startingGold) {
        this.username = username;
        this.gold = startingGold;
    }

    public String getUsername() { return username; }
    public int getGold()         { return gold; }

    /** Read-only view — callers can't add/remove jokers via this getter. */
    public List<Joker> getJokers() {
        return Collections.unmodifiableList(jokers);
    }

    /**
     * Spend `amount` gold. Throws if the player doesn't have enough — better
     * to fail loudly than let gold go negative and break invariants.
     */
    public void spendGold(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Cannot spend a negative amount");
        }
        if (amount > gold) {
            throw new IllegalStateException("Not enough gold");
        }
        gold -= amount;
    }

    /** Awards `amount` gold (e.g. end-of-game reward). */
    public void earnGold(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Cannot earn a negative amount");
        }
        gold += amount;
    }

    /** Adds a joker to the player's inventory. */
    public void addJoker(Joker joker) {
        jokers.add(joker);
    }
}
