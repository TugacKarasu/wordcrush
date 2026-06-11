package com.kou.wordcrush.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.kou.wordcrush.R;
import com.kou.wordcrush.data.PlayerStorage;
import com.kou.wordcrush.data.ScoreDatabase;
import com.kou.wordcrush.data.ScoreRecord;
import com.kou.wordcrush.game.Dictionary;
import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.GameSession;
import com.kou.wordcrush.game.LetterGenerator;
import com.kou.wordcrush.game.Player;
import com.kou.wordcrush.game.ScoringEngine;
import com.kou.wordcrush.game.SubmitResult;
import com.kou.wordcrush.game.joker.FishJoker;
import com.kou.wordcrush.game.joker.FreeSwapJoker;
import com.kou.wordcrush.game.joker.Joker;
import com.kou.wordcrush.game.joker.LollipopJoker;
import com.kou.wordcrush.game.joker.PartyBoosterJoker;
import com.kou.wordcrush.game.joker.ShuffleJoker;
import com.kou.wordcrush.game.joker.WheelJoker;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class GameActivity extends AppCompatActivity {

    private GameSession session;
    private GameBoardView boardView;
    private TextView scoreText;
    private TextView movesText;
    private TextView wordsText;
    private PlayerStorage storage;

    private Button lolliButton;
    private Button fishButton;
    private Button wheelButton;
    private Button shuffleButton;
    private Button freeSwapButton;
    private Button partyButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        boardView  = findViewById(R.id.boardView);
        scoreText  = findViewById(R.id.scoreText);
        movesText  = findViewById(R.id.movesText);
        wordsText  = findViewById(R.id.wordsText);

        lolliButton = findViewById(R.id.lolliButton);
        fishButton = findViewById(R.id.fishButton);
        wheelButton = findViewById(R.id.wheelButton);
        shuffleButton = findViewById(R.id.shuffleButton);
        freeSwapButton = findViewById(R.id.freeSwapButton);
        partyButton = findViewById(R.id.partyButton);

        storage = new PlayerStorage(this);

        startGame();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateAllJokerButtons();
    }

    private void startGame() {
        loadDictionaryFromAssets();

        int gridSize = getIntent().getIntExtra(NewGameSetupActivity.EXTRA_GRID_SIZE, 6);
        int maxMoves = getIntent().getIntExtra(NewGameSetupActivity.EXTRA_MAX_MOVES, 15);

        LetterGenerator gen = new LetterGenerator();
        GameBoard board = new GameBoard(gridSize, gen);

        Player player = new Player(
                storage.hasUsername() ? storage.getUsername() : "Player1",
                storage.getGold());

        ScoringEngine engine = new ScoringEngine(Dictionary.getInstance());
        session = new GameSession(board, player, engine, maxMoves);

        boardView.setBoard(board);

        bindJokerButton(lolliButton, Joker.JokerType.LOLLIPOP, new LollipopJoker());
        bindJokerButton(fishButton, Joker.JokerType.FISH, new FishJoker());
        bindJokerButton(wheelButton, Joker.JokerType.WHEEL, new WheelJoker());
        bindJokerButton(shuffleButton, Joker.JokerType.SHUFFLE, new ShuffleJoker());
        bindJokerButton(freeSwapButton, Joker.JokerType.FREE_SWAP, new FreeSwapJoker());
        bindJokerButton(partyButton, Joker.JokerType.PARTY_BOOSTER, new PartyBoosterJoker());

        boardView.setOnSubmitListener(path -> {
            if (session.isOver()) return;
            SubmitResult result = session.submit(path);
            String message = (result.isValid() ? "✓ " : "✗ ") + result.toString();
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

            // Cheap UI updates first.
            scoreText.setText("Skor: " + session.getScore());
            movesText.setText("Hamle: " + session.getMovesLeft());

            // The expensive part — count remaining words AND auto-reset if zero —
            // runs entirely in the background to keep the UI responsive.
            recountAndMaybeShuffle();

            if (session.isOver()) {
                showGameOverDialog();
            }
        });

        refreshStatus();
    }

    /**
     * Counts remaining words in the background. If the count is zero,
     * auto-resets the board and shows a Toast. All UI mutations are
     * funnelled through runOnUiThread.
     */
    private void recountAndMaybeShuffle() {
        wordsText.setText("Olası kelimeler: ...");
        new Thread(() -> {
            try {
                int n = session.countRemainingWords();
                final boolean willReset = (n == 0);
                runOnUiThread(() -> {
                    if (willReset) {
                        session.getBoard().resetBoard();
                        Toast.makeText(this,
                                "Yeni kelime kalmadı! Tahta yenilendi.",
                                Toast.LENGTH_LONG).show();
                        boardView.invalidate();
                        // Recount after the reset so the UI shows the new total.
                        recountAndMaybeShuffle();
                    } else {
                        wordsText.setText("Olası kelimeler: " + n);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> wordsText.setText("Olası kelimeler: -"));
            }
        }).start();
    }

    private void updateAllJokerButtons() {
        updateJokerButtonState(lolliButton, Joker.JokerType.LOLLIPOP);
        updateJokerButtonState(fishButton, Joker.JokerType.FISH);
        updateJokerButtonState(wheelButton, Joker.JokerType.WHEEL);
        updateJokerButtonState(shuffleButton, Joker.JokerType.SHUFFLE);
        updateJokerButtonState(freeSwapButton, Joker.JokerType.FREE_SWAP);
        updateJokerButtonState(partyButton, Joker.JokerType.PARTY_BOOSTER);
    }

    private void bindJokerButton(Button button, Joker.JokerType type, Joker joker) {
        updateJokerButtonState(button, type);

        button.setOnClickListener(v -> {
            if (session.isOver()) {
                Toast.makeText(this, "Oyun bitti.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!storage.consumeJoker(type)) {
                Toast.makeText(this, "Bu jokerden kalmadı.", Toast.LENGTH_SHORT).show();
                updateJokerButtonState(button, type);
                return;
            }

            joker.use(session.getBoard(), null);
            boardView.invalidate();
            updateJokerButtonState(button, type);
        });
    }

    private void updateJokerButtonState(Button button, Joker.JokerType type) {
        int count = storage.getOwnedCount(type);
        boolean hasJoker = count > 0;
        
        // Update button text to show count
        String icon = "";
        switch (type) {
            case LOLLIPOP:      icon = "🍭"; break;
            case FISH:          icon = "🐟"; break;
            case WHEEL:         icon = "🎡"; break;
            case SHUFFLE:       icon = "🔀"; break;
            case FREE_SWAP:     icon = "↔️"; break;
            case PARTY_BOOSTER: icon = "🎉"; break;
        }
        button.setText(icon + " (" + count + ")");

        button.setEnabled(hasJoker);
        button.setAlpha(hasJoker ? 1.0f : 0.4f);
    }

    private void refreshStatus() {
        scoreText.setText("Skor: " + session.getScore());
        movesText.setText("Hamle: " + session.getMovesLeft());
        recountAndMaybeShuffle();
    }

    private void showGameOverDialog() {
        ScoreRecord record = new ScoreRecord(System.currentTimeMillis(), session.getGridSize(), session.getScore(),
                session.getWordsFound(), session.getLongestWord(), (int) session.getDurationSeconds());
        new ScoreDatabase(this).add(record);
        int currentGold = storage.getGold();
        storage.setGold(currentGold + 400);
        new AlertDialog.Builder(this)
                .setTitle("Oyun Bitti")
                .setMessage("Final skoru: " + session.getScore())
                .setPositiveButton("Yeniden Başla", (d, w) -> startGame())
                .setNegativeButton("Çıkış", (d, w) -> finish())
                .setCancelable(false)
                .show();
    }

    private void loadDictionaryFromAssets() {
        try (InputStream is = getAssets().open("kelimeler.txt");
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(is, StandardCharsets.UTF_8))) {
            Dictionary.init(reader);
            Toast.makeText(this,
                    "Sözlük yüklendi: " + Dictionary.getInstance().size() + " kelime",
                    Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Sözlük yüklenemedi: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            try {
                Dictionary.init(new BufferedReader(new InputStreamReader(
                        new java.io.ByteArrayInputStream(new byte[0]))));
            } catch (IOException ignored) {}
        }
    }
}
