package com.kou.wordcrush.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.kou.wordcrush.R;

/**
 * Difficulty picker. Each button starts GameActivity with two extras:
 *   EXTRA_GRID_SIZE   — 6, 8, or 10
 *   EXTRA_MAX_MOVES   — 15, 20, or 25
 *
 * GameActivity reads these and configures its GameSession accordingly.
 */
public class NewGameSetupActivity extends AppCompatActivity {

    /** Public constants so GameActivity can use the same names. */
    public static final String EXTRA_GRID_SIZE  = "grid_size";
    public static final String EXTRA_MAX_MOVES  = "max_moves";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_new_game_setup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button easy   = findViewById(R.id.easyButton);
        Button medium = findViewById(R.id.mediumButton);
        Button hard   = findViewById(R.id.hardButton);

        easy.setOnClickListener(v   -> startGame(10, 25));
        medium.setOnClickListener(v -> startGame(8, 20));
        hard.setOnClickListener(v   -> startGame(6, 15));
    }

    private void startGame(int gridSize, int maxMoves) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(EXTRA_GRID_SIZE, gridSize);
        intent.putExtra(EXTRA_MAX_MOVES, maxMoves);
        startActivity(intent);
        finish();   // remove this screen from back stack
    }
}
