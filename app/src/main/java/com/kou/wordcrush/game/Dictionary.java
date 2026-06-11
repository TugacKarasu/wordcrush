package com.kou.wordcrush.game;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The Turkish word dictionary.
 *
 * Loads ~80,000 words once at startup, then answers "is this a real
 * Turkish word?" in constant time using a HashSet.
 *
 * Uses the Singleton Pattern: there is exactly ONE Dictionary in the
 * whole app. Calling code does NOT use `new Dictionary(...)` — it calls
 * `Dictionary.init(reader)` once at startup, then `Dictionary.getInstance()`
 * everywhere it needs to query.
 */
public class Dictionary {

    /** The single instance, lazily initialized. */
    private static Dictionary instance;

    /** Turkish locale, for proper uppercase conversion (İ vs I matters). */
    private static final Locale TR = Locale.forLanguageTag("tr");

    /** The actual storage — fast lookup. Final = never reassigned. */
    private final Set<String> words;

    /** Set of every prefix of every word — for fast WordSearcher pruning. */
    private final Set<String> prefixes;

    /**
     * Private constructor — nobody outside this class can call `new Dictionary`.
     * This is what enforces "only one instance ever exists."
     */
    private Dictionary(Set<String> words) {
        this.words = words;
        // Pre-compute every prefix (length 1 to word.length()) so
        // WordSearcher can ask "is this prefix on track for any word?" in O(1).
        this.prefixes = new HashSet<>();
        for (String w : words) {
            for (int i = 1; i <= w.length(); i++) {
                prefixes.add(w.substring(0, i));
            }
        }
    }

    /**
     * Initializes the singleton from a Reader (the caller provides the stream
     * — we don't care if it comes from a file, Android assets, or a test).
     *
     * Reads one word per line. Stores everything UPPERCASE so lookups can be
     * case-insensitive without re-converting on every check.
     *
     * Call this exactly once at app startup.
     */
    public static synchronized void init(BufferedReader reader) throws IOException {
        if (instance != null) {
            return;   // already initialized — no-op
        }
        Set<String> words = new HashSet<>();
        String line;
        while ((line = reader.readLine()) != null) {
            String word = line.trim();
            if (!word.isEmpty()) {
                words.add(word.toUpperCase(TR));
            }
        }
        instance = new Dictionary(words);
    }

    /**
     * Returns the one Dictionary instance. Throws if init() wasn't called yet
     * — that's defensive programming: better to crash here with a clear
     * message than to silently return null and crash mysteriously later.
     */
    public static Dictionary getInstance() {
        if (instance == null) {
            throw new IllegalStateException(
                "Dictionary.init() must be called before getInstance()");
        }
        return instance;
    }

    /** Is `word` a valid Turkish word? Case-insensitive. */
    public boolean contains(String word) {
        if (word == null) return false;
        return words.contains(word.toUpperCase(TR));
    }

    /** How many words are loaded — handy for the smoke test. */
    public int size() {
        return words.size();
    }

    /**
     * Returns a list of words with length between minLen and maxLen (inclusive).
     * Used by GameBoard to place initial words.
     */
    public List<String> getWordsInRange(int minLen, int maxLen) {
        List<String> result = new ArrayList<>();
        for (String word : words) {
            int len = word.length();
            if (len >= minLen && len <= maxLen) {
                result.add(word);
            }
        }
        return result;
    }

    /**
     * Checks if any word in the dictionary starts with the given prefix.
     * O(1) thanks to the prefix index built at construction.
     */
    public boolean hasPrefix(String prefix) {
        if (prefix == null || prefix.isEmpty()) return true;
        return prefixes.contains(prefix.toUpperCase(TR));
    }

    /**
     * Returns a list of words that contain the given fragment.
     */
    public List<String> findWordsContaining(String fragment) {
        List<String> result = new ArrayList<>();
        String upper = fragment.toUpperCase(TR);
        for (String word : words) {
            if (word.contains(upper)) {
                result.add(word);
            }
        }
        return result;
    }

    /**
     * Wipes the singleton so a fresh init() will take effect.
     * Test-only — production code must never call this.
     */
    static void resetForTesting() {
        instance = null;
    }
}
