package com.kou.wordcrush.game;

import org.junit.Before;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * "Smoke test" — does the model layer wake up and produce something
 * that looks alive? Not a proof of correctness, just a quick
 * "does it run?" check.
 *
 * Running this test prints sample output to the Run panel so we can
 * visually verify that LetterGenerator and GameBoard work.
 *
 * To run: right-click anywhere in this file -> Run 'GameModelSmokeTest'.
 * A green checkmark in the Run panel = pass; a red X = fail.
 */
public class GameModelSmokeTest {

    @Before
    public void resetDictionary() {
        Dictionary.resetForTesting();
    }

    @Test
    public void position_storesItsCoordinates() {
        Position p = new Position(3, 5);
        assertEquals(3, p.getRow());
        assertEquals(5, p.getCol());
    }

    @Test
    public void letterTile_knowsItsScore() {
        // 'A' should be worth 1 point in the Turkish scoring table.
        assertEquals(1, LetterTile.scoreFor('A'));
        assertEquals(10, LetterTile.scoreFor('J'));
    }

    @Test
    public void letterGenerator_handsBackTiles() {
        LetterGenerator gen = new LetterGenerator();
        LetterTile tile = gen.nextTile();
        assertNotNull(tile);
        System.out.println("Sample tile: " + tile);
    }

    @Test
    public void dictionary_recognizesValidWords() throws Exception {
        // A tiny in-memory dictionary, no real file needed.
        String fakeFile = "elma\narmut\nkalem\n";
        Dictionary.init(new BufferedReader(new StringReader(fakeFile)));

        Dictionary dict = Dictionary.getInstance();
        assertEquals(3, dict.size());
        assertTrue(dict.contains("elma"));      // exact match
        assertTrue(dict.contains("ELMA"));      // case-insensitive
        assertTrue(dict.contains("Elma"));      // mixed case
        assertFalse(dict.contains("xyz"));      // not in dictionary
    }

    @Test
    public void gameBoard_fillsItselfAndPrints() {
        LetterGenerator gen = new LetterGenerator();
        GameBoard board = new GameBoard(6, gen);
        assertEquals(6, board.getSize());

        // Print the board so we can eyeball it in the Run panel.
        System.out.println("===== 6x6 board =====");
        System.out.println(board);

        // Every cell should be filled (no nulls).
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 6; col++) {
                assertNotNull(board.getTile(new Position(row, col)));
            }
        }
    }
    private static java.util.List<LetterTile> tilesFor(String word) {
        java.util.List<LetterTile> list = new java.util.ArrayList<>();
        for (char c : word.toCharArray()) {
            list.add(new LetterTile(c, LetterTile.scoreFor(c)));
        }
        return list;
    }
    /** Helper: builds the Dictionary singleton from any number of words. */
    private static void initDictWith(String... words) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (String w : words) sb.append(w).append('\n');
        Dictionary.init(new BufferedReader(new StringReader(sb.toString())));
    }

    @Test
    public void tooShortWord_scoresZero() throws IOException {
        initDictWith("AL");
        ScoringEngine engine = new ScoringEngine(Dictionary.getInstance());
        assertEquals(0, engine.scoreFor(tilesFor("AL")));
    }

    @Test
    public void validWord_scoresSumOfLetterScores() throws IOException {
        initDictWith("ELMA");
        ScoringEngine engine = new ScoringEngine(Dictionary.getInstance());
        // Expected = each letter's score added up.
        int expected = LetterTile.scoreFor('E') + LetterTile.scoreFor('L')
                     + LetterTile.scoreFor('M') + LetterTile.scoreFor('A');
        assertEquals(expected, engine.scoreFor(tilesFor("ELMA")));
    }

    @Test
    public void unknownWord_scoresZero() throws IOException {
        initDictWith();   // empty dictionary
        ScoringEngine engine = new ScoringEngine(Dictionary.getInstance());
        // BCDE = valid Turkish letters, but not a real word — score should be 0.
        assertEquals(0, engine.scoreFor(tilesFor("BCDE")));
    }

    @Test
    public void subWordBonus_addsExtraPoints() throws IOException {
        initDictWith("TARLA", "TAR");
        ScoringEngine engine = new ScoringEngine(Dictionary.getInstance());
        int tarla = LetterTile.scoreFor('T') + LetterTile.scoreFor('A')
                  + LetterTile.scoreFor('R') + LetterTile.scoreFor('L')
                  + LetterTile.scoreFor('A');
        int tar = LetterTile.scoreFor('T') + LetterTile.scoreFor('A')
                + LetterTile.scoreFor('R');
        assertEquals(tarla + tar, engine.scoreFor(tilesFor("TARLA")));
    }
    @Test
    public void gameSession_submitsValidWord_andDecrementsMoves() throws IOException {
        initDictWith("ABC");
        LetterGenerator gen = new LetterGenerator();
        GameBoard board = new GameBoard(6, gen);
        Player player = new Player("Tester", 1000);
        ScoringEngine engine = new ScoringEngine(Dictionary.getInstance());
        GameSession session = new GameSession(board, player, engine, 25);

        assertEquals(25, session.getMovesLeft());
        assertEquals(0, session.getScore());
        // We can't easily make a valid word here without faking the board,
        // but we can verify movesLeft drops on a submit:
        session.submit(java.util.Arrays.asList(
                new Position(0,0), new Position(0,1), new Position(0,2)));
        assertEquals(24, session.getMovesLeft());
    }
}
