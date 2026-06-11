package com.kou.wordcrush.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.kou.wordcrush.R;
import com.kou.wordcrush.data.ScoreDatabase;
import com.kou.wordcrush.data.ScoreRecord;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Displays past games stored by ScoreDatabase. Loads everything in onCreate.
 */
public class ScoreTableActivity extends AppCompatActivity {

    private static final SimpleDateFormat DATE_FMT =
            new SimpleDateFormat("dd MMM yyyy HH:mm", new Locale("tr", "TR"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_score_table);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView summaryText = findViewById(R.id.summaryText);
        LinearLayout container = findViewById(R.id.container);

        List<ScoreRecord> records = new ScoreDatabase(this).getAll();

        // ── Summary line at the top ─────────────────────────────────
        if (records.isEmpty()) {
            summaryText.setText("Henüz oyun yok. Yeni bir oyun başlat!");
        } else {
            int total = records.size();
            int sum = 0;
            int best = 0;
            for (ScoreRecord r : records) {
                sum += r.getScore();
                if (r.getScore() > best) best = r.getScore();
            }
            int avg = sum / total;
            summaryText.setText(
                "Toplam " + total + " oyun  ·  Ortalama " + avg + " puan  ·  En iyi " + best);
        }

        // ── One card per record ─────────────────────────────────────
        for (ScoreRecord r : records) {
            container.addView(buildCard(r));
        }
    }

    /** Builds a TextView styled as a "card" for one record. */
    private TextView buildCard(ScoreRecord r) {
        TextView tv = new TextView(this);

        String text =
                DATE_FMT.format(new Date(r.getTimestamp())) + "\n" +
                "Tahta: " + r.getGridSize() + "x" + r.getGridSize() +
                "  ·  Skor: " + r.getScore() + "\n" +
                "Kelime: " + r.getWordCount() +
                "  ·  En uzun: " + (r.getLongestWord().isEmpty() ? "-" : r.getLongestWord()) + "\n" +
                "Süre: " + formatDuration(r.getDurationSeconds());
        tv.setText(text);

        tv.setTextSize(14);
        tv.setPadding(24, 16, 24, 16);
        tv.setBackgroundColor(Color.parseColor("#FFF9C4"));
        tv.setGravity(Gravity.START);

        // Add 8dp margin between cards.
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(8, 8, 8, 8);
        tv.setLayoutParams(lp);

        return tv;
    }

    /** "125 sec" -> "2:05". */
    private static String formatDuration(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }
}
