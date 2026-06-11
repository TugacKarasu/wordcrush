package com.kou.wordcrush.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.kou.wordcrush.game.joker.Joker;

/**
 * Persists the player's username and gold across app launches.
 * Updated with explicit keys and commit() to ensure consistency between Market and Game.
 */
public class PlayerStorage {

    private static final String FILE = "wordcrush_prefs";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_GOLD     = "gold";
    private static final int DEFAULT_GOLD    = 1000;

    private final SharedPreferences prefs;

    public PlayerStorage(Context context) {
        // Using getSharedPreferences directly on context
        this.prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);

    }

    public boolean hasUsername() {
        return prefs.contains(KEY_USERNAME);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public void setUsername(String username) {
        prefs.edit().putString(KEY_USERNAME, username).commit();
    }

    public int getGold() {
        return prefs.getInt(KEY_GOLD, DEFAULT_GOLD);
    }

    public void setGold(int gold) {
        prefs.edit().putInt(KEY_GOLD, gold).commit();
    }

    // ─── Owned jokers ──────────────────────────────────────────────
    public int getOwnedCount(Joker.JokerType jokerType) {
        String key = ownedKey(jokerType);
        return prefs.getInt(key, 0);
    }

    public void setOwnedCount(Joker.JokerType jokerType, int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Owned joker count cannot be negative");
        }
        String key = ownedKey(jokerType);
        prefs.edit().putInt(key, count).commit();
    }

    public boolean consumeJoker(Joker.JokerType jokerType) {
        int currentCount = getOwnedCount(jokerType);
        if (currentCount <= 0) {
            return false;
        }
        setOwnedCount(jokerType, currentCount - 1);
        return true;
    }

    private String ownedKey(Joker.JokerType jokerType) {
        // Manual mapping to ensure keys match exactly what might be in storage
        switch (jokerType) {
            case LOLLIPOP:      return "owned_Lollipop";
            case FISH:          return "owned_Fish";
            case FREE_SWAP:     return "owned_FreeSwap";
            case WHEEL:         return "owned_Wheel";
            case SHUFFLE:       return "owned_Shuffle";
            case PARTY_BOOSTER: return "owned_PartyBooster";
            default:            return "owned_unknown";
        }
    }
}
