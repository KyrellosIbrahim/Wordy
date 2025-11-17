package com.example.wordy;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CreateWordActivity extends AppCompatActivity {
    private EditText wordInput;
    private TextView wordLabel;
    private Button addButton;
    private Button cancelButton;
    private FirebaseManager firebaseManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_word);

        firebaseManager = FirebaseManager.getInstance();

        wordInput = findViewById(R.id.wordInput);
        wordLabel = findViewById(R.id.wordLabel);
        addButton = findViewById(R.id.addButton);
        cancelButton = findViewById(R.id.cancelButton);

        addButton.setOnClickListener(v -> addWord());
        cancelButton.setOnClickListener(v -> finish());
    }

    private void addWord() {
        // Reset label color before validation
        wordLabel.setTextColor(Color.BLACK);

        String word = wordInput.getText().toString().trim();

        // Validation will be done in FirebaseManager
        firebaseManager.addWord(word, new FirebaseManager.OnWordAddedListener() {
            @Override
            public void onSuccess() {
                Toast.makeText(CreateWordActivity.this,
                        "Word successfully added to database!",
                        Toast.LENGTH_SHORT).show();
                wordInput.setText("");
                wordLabel.setTextColor(Color.BLACK); // Ensure it's back to normal
            }

            @Override
            public void onError(String error) {
                // Change label color to purple on error
                wordLabel.setTextColor(Color.parseColor("#800080")); // Purple
                Toast.makeText(CreateWordActivity.this,
                        "Error: " + error,
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}