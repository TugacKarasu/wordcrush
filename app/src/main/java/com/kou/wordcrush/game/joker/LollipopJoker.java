package com.kou.wordcrush.game.joker;

import com.kou.wordcrush.game.Dictionary;
import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.LetterTile;
import com.kou.wordcrush.game.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Lollipop: replaces a single tile with a "smart" letter.
 * It looks at the surrounding letters and picks a letter that
 * helps form a word in the dictionary.
 */
public class LollipopJoker extends Joker {

    public LollipopJoker() {
        this.name = "Lollipop Joker";
        this.goldCost = 75;
    }

    @Override
    public void use(GameBoard board, Position selected) {
        Position target = selected;
        if (target == null) {
            // If no selection, pick a random position instead of always the center
            int r = new Random().nextInt(board.getSize());
            int c = new Random().nextInt(board.getSize());
            target = new Position(r, c);
        }

        char bestLetter = findSmartLetter(board, target);
        board.setTile(target, new LetterTile(bestLetter, LetterTile.scoreFor(bestLetter)));
    }

    /**
     * Tries to find a letter that forms a word with neighbors.
     */
    private char findSmartLetter(GameBoard board, Position pos) {
        String alphabet = "ABCÇDEFGĞHIİJKLMNOÖPRSŞTUÜVYZ";
        Dictionary dict = Dictionary.getInstance();
        
        // 1. Try to find a letter that forms a 3+ letter word horizontally or vertically
        List<Character> candidates = new ArrayList<>();
        
        for (char c : alphabet.toCharArray()) {
            if (formsAnyWord(board, pos, c, dict)) {
                candidates.add(c);
            }
        }

        if (!candidates.isEmpty()) {
            // Return a random successful candidate
            return candidates.get(new Random().nextInt(candidates.size()));
        }

        // 2. Fallback: just return a random common letter (vowel usually helps)
        String vowels = "AEIİOÖUÜ";
        return vowels.charAt(new Random().nextInt(vowels.length()));
    }

    private boolean formsAnyWord(GameBoard board, Position pos, char c, Dictionary dict) {
        // Check Horizontal
        String hPart = getFragment(board, pos, c, true);
        if (hPart.length() >= 3 && !dict.findWordsContaining(hPart).isEmpty()) return true;

        // Check Vertical
        String vPart = getFragment(board, pos, c, false);
        if (vPart.length() >= 3 && !dict.findWordsContaining(vPart).isEmpty()) return true;

        return false;
    }

    private String getFragment(GameBoard board, Position pos, char c, boolean horizontal) {
        StringBuilder sb = new StringBuilder();
        int r = pos.getRow();
        int col = pos.getCol();

        if (horizontal) {
            // Check left
            if (col > 0) sb.append(board.getTile(new Position(r, col - 1)).getLetter());
            sb.append(c);
            // Check right
            if (col < board.getSize() - 1) sb.append(board.getTile(new Position(r, col + 1)).getLetter());
        } else {
            // Check top
            if (r > 0) sb.append(board.getTile(new Position(r - 1, col)).getLetter());
            sb.append(c);
            // Check bottom
            if (r < board.getSize() - 1) sb.append(board.getTile(new Position(r + 1, col)).getLetter());
        }
        return sb.toString();
    }
}
