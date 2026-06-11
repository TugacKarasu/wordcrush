package com.kou.wordcrush.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.kou.wordcrush.R;
import com.kou.wordcrush.data.PlayerStorage;

/**
 * First-launch screen: prompts for the player's username.
 * Also reachable from MainMenu when the user wants to change their name.
 */
public class UsernameActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_username);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        PlayerStorage storage = new PlayerStorage(this);
        EditText input = findViewById(R.id.usernameInput);
        Button saveButton = findViewById(R.id.saveButton);

        // Pre-fill if a name is already saved (edit flow).
        if (storage.hasUsername()) {
            input.setText(storage.getUsername());
            input.setSelection(input.getText().length());
        }

        saveButton.setOnClickListener(v -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Lütfen bir isim gir", Toast.LENGTH_SHORT).show();
                return;
            }
            storage.setUsername(name);
            Intent intent = new Intent(this, MainMenuActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
