package com.kou.wordcrush.data;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Persists the player's game history using SharedPreferences.
 *
 * Records are stored as a single newline-separated string. Each line
 * is one ScoreRecord serialized via its serialize() method.
 *
 * For ~tens to ~hundreds of records this is plenty. If we ever needed
 * more (or queries), we'd switch to SQLite.
 */
public class ScoreDatabase {

    private static final String FILE = "wordcrush_prefs";   // same file as PlayerStorage
    private static final String KEY_HISTORY = "score_history";

    private final SharedPreferences prefs;

    public ScoreDatabase(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    /** Adds a record to the front of the history (newest first). */
    public void add(ScoreRecord record) {
        String existing = prefs.getString(KEY_HISTORY, "");
        String updated  = existing.isEmpty()
                ? record.serialize()
                : record.serialize() + "\n" + existing;
        prefs.edit().putString(KEY_HISTORY, updated).apply();
    }

    /** Loads all records, newest first. */
    public List<ScoreRecord> getAll() {
        String raw = prefs.getString(KEY_HISTORY, "");
        if (raw.isEmpty()) return Collections.emptyList();
        List<ScoreRecord> records = new ArrayList<>();
        for (String line : raw.split("\n")) {
            try {
                records.add(ScoreRecord.deserialize(line));
            } catch (IllegalArgumentException ignored) {
                // skip corrupt lines rather than crash
            }
        }
        return records;
    }

    /** Wipes the history. Useful for testing or a "reset" feature. */
    public void clear() {
        prefs.edit().remove(KEY_HISTORY).apply();
    }
}
