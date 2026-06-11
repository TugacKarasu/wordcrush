package com.kou.wordcrush.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.kou.wordcrush.R;
import com.kou.wordcrush.data.PlayerStorage;

/**
 * Home screen. Routes the user to:
 *   - UsernameActivity   (first launch / edit username via tap)
 *   - NewGameSetupActivity ("Yeni Oyun")
 *   - ScoreTableActivity ("Skor Tablosu")
 *   - MarketActivity     ("Market")
 *
 * On first launch (no username saved), it immediately redirects to
 * UsernameActivity and finish()es itself.
 */
public class MainMenuActivity extends AppCompatActivity {

    private PlayerStorage storage;
    private TextView usernameLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_menu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        storage = new PlayerStorage(this);

        // First launch? Send the user to set a username, then come back.
        if (!storage.hasUsername()) {
            startActivity(new Intent(this, UsernameActivity.class));
            finish();
            return;
        }

        usernameLabel = findViewById(R.id.usernameLabel);
        Button newGame = findViewById(R.id.newGameButton);
        Button scores  = findViewById(R.id.scoresButton);
        Button market  = findViewById(R.id.marketButton);
        Button cikisbutton = findViewById(R.id.cikisbutton);

        // Tap username to edit it.
        usernameLabel.setOnClickListener(v ->
                startActivity(new Intent(this, UsernameActivity.class)));

        newGame.setOnClickListener(v ->
                startActivity(new Intent(this, NewGameSetupActivity.class)));
        scores.setOnClickListener(v ->
                startActivity(new Intent(this, ScoreTableActivity.class)));
        market.setOnClickListener(v ->
                startActivity(new Intent(this, MarketActivity.class)));
        cikisbutton.setOnClickListener(v ->
                finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the username display every time we come back to this screen.
        if (storage.hasUsername() && usernameLabel != null) {
            usernameLabel.setText(storage.getUsername());
        }
    }
}
