package com.kou.wordcrush.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.kou.wordcrush.R;
import com.kou.wordcrush.data.PlayerStorage;
import com.kou.wordcrush.game.joker.Joker;

/**
 * Joker shop. Lists every joker, its price, the count the player owns,
 * and a Satın Al button. Buying deducts gold via PlayerStorage.
 */
public class MarketActivity extends AppCompatActivity {

    private static class JokerEntry {
        final Joker.JokerType type;
        final int cost;

        JokerEntry(Joker.JokerType type, int cost) {
            this.type = type;
            this.cost = cost;
        }
    }

    /** Static catalogue of jokers — type + cost (PDF prices). */
    private static final JokerEntry[] JOKERS = {
        new JokerEntry(Joker.JokerType.LOLLIPOP,      75),
        new JokerEntry(Joker.JokerType.FISH,          100),
        new JokerEntry(Joker.JokerType.FREE_SWAP,     125),
        new JokerEntry(Joker.JokerType.WHEEL,         200),
        new JokerEntry(Joker.JokerType.SHUFFLE,       300),
        new JokerEntry(Joker.JokerType.PARTY_BOOSTER, 400),
    };

    private PlayerStorage storage;
    private TextView goldText;
    private LinearLayout jokerContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_market);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        storage = new PlayerStorage(this);
        goldText = findViewById(R.id.goldText);
        jokerContainer = findViewById(R.id.jokerContainer);

        rebuild();
    }

    /** Wipes and re-renders the list. Called after every purchase. */
    private void rebuild() {
        goldText.setText("💰 Altın: " + storage.getGold());
        jokerContainer.removeAllViews();
        for (JokerEntry entry : JOKERS) {
            jokerContainer.addView(buildRow(entry));
        }
    }

    /** One row per joker. */
    private LinearLayout buildRow(JokerEntry entry) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(16, 16, 16, 16);
        row.setBackgroundColor(Color.parseColor("#FFF9C4"));
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rowLp.setMargins(8, 8, 8, 8);
        row.setLayoutParams(rowLp);

        TextView label = new TextView(this);
        int owned = storage.getOwnedCount(entry.type);
        label.setText(entry.type.getDisplayName() + "\n" + entry.cost + " altın  ·  Sahip: " + owned);
        label.setTextSize(14);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));   // weight=1 -> takes leftover
        row.addView(label);

        Button buyButton = new Button(this);
        buyButton.setText("Satın Al");
        buyButton.setOnClickListener(v -> buy(entry));
        row.addView(buyButton);

        return row;
    }

    /** Try to buy: deduct gold, increment owned count. */
    private void buy(JokerEntry entry) {
        int gold = storage.getGold();
        if (gold < entry.cost) {
            Toast.makeText(this, "Yetersiz altın", Toast.LENGTH_SHORT).show();
            return;
        }
        storage.setGold(gold - entry.cost);
        storage.setOwnedCount(entry.type, storage.getOwnedCount(entry.type) + 1);
        Toast.makeText(this, entry.type.getDisplayName() + " satın alındı!", Toast.LENGTH_SHORT).show();
        rebuild();
    }
}
