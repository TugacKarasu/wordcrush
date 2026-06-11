package com.kou.wordcrush.game.joker;

import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.Position;

/**
 * PartyBooster: Shuffles the board AND places 4 new guaranteed words.
 * A high-impact "party" on the board that creates many new word opportunities.
 */
public class PartyBoosterJoker extends Joker {

    public PartyBoosterJoker() {
        this.name = "Party Booster Joker";
        this.goldCost = 400;   // PDF
    }

    @Override
    public void use(GameBoard board, Position selected) {
        // 1. Shuffle everything first
        board.shuffle();
        
        // 2. Clear some space randomly for new words (to ensure we can place them)
        // (Optional, placeWords will try to find spots)
        
        // 3. Inject 4 new words into the mix
        board.placeWords(4);
        
        // 4. Ensure no holes are left
        board.fillEmptyCells();
    }
}
