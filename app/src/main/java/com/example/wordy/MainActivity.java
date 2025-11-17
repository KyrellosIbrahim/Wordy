package com.example.wordy;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    private EditText[] guessInputs;
    private Button addWordButton, submitButton, restartButton, clearButton;
    private TextView statusText;
    private FirebaseManager firebaseManager;
    private Word targetWord;
    private int currentRow = 0;
    private boolean gameOver = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        firebaseManager = FirebaseManager.getInstance();
        initializeViews();
        loadWordsAndStartGame();
    }

    private void initializeViews() {
        guessInputs = new EditText[6];
        guessInputs[0] = findViewById(R.id.guessRow1);
        guessInputs[1] = findViewById(R.id.guessRow2);
        guessInputs[2] = findViewById(R.id.guessRow3);
        guessInputs[3] = findViewById(R.id.guessRow4);
        guessInputs[4] = findViewById(R.id.guessRow5);
        guessInputs[5] = findViewById(R.id.guessRow6);

        addWordButton = findViewById(R.id.addWordButton);
        submitButton = findViewById(R.id.submitButton);
        restartButton = findViewById(R.id.restartButton);
        clearButton = findViewById(R.id.clearButton);
        statusText = findViewById(R.id.statusText);

        addWordButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CreateWordActivity.class);
            startActivity(intent);
        });

        submitButton.setOnClickListener(v -> submitGuess());
        restartButton.setOnClickListener(v -> restartGame());
        clearButton.setOnClickListener(v -> clearCurrentGame());
    }

    private void loadWordsAndStartGame() {
        firebaseManager.loadWords(new FirebaseManager.OnWordsLoadedListener() {
            @Override
            public void onWordsLoaded(List<Word> words) {
                if (words.isEmpty()) {
                    statusText.setText("No words available. Please add words first.");
                    submitButton.setEnabled(false);
                } else {
                    startNewGame();
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(MainActivity.this, "Error loading words: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startNewGame() {
        targetWord = firebaseManager.getRandomWord();
        if (targetWord == null) {
            statusText.setText("No words available!");
            return;
        }
        statusText.setText("Guess the 5-letter word!");
        submitButton.setEnabled(true);
    }

    private void submitGuess() {
        if (gameOver) {
            Toast.makeText(this, "Game is over! Press Restart to play again.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentRow >= 6) {
            Toast.makeText(this, "No more guesses left!", Toast.LENGTH_SHORT).show();
            return;
        }

        String guess = guessInputs[currentRow].getText().toString().trim().toLowerCase();

        if (guess.length() != 5) {
            Toast.makeText(this, "Please enter exactly 5 letters", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!guess.matches("[a-zA-Z]+")) {
            Toast.makeText(this, "Please enter only letters", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lock the current row
        guessInputs[currentRow].setEnabled(false);
        colorCodeGuess(guess, currentRow);

        if (guess.equals(targetWord.getWord())) {
            gameOver = true;
            statusText.setText("🎉 Congratulations! You won!");
            statusText.setTextColor(Color.GREEN);
            submitButton.setEnabled(false);
        } else {
            currentRow++;
            if (currentRow >= 6) {
                gameOver = true;
                statusText.setText("Game Over! The word was: " + targetWord.getWord().toUpperCase());
                statusText.setTextColor(Color.RED);
                submitButton.setEnabled(false);
            }
        }
    }

    private void colorCodeGuess(String guess, int row) {
        String target = targetWord.getWord();
        EditText input = guessInputs[row];

        // Simple color coding:
        // Green background if correct word
        // Yellow background if letters are in target
        // Red background if wrong
        if (guess.equals(target)) {
            input.setBackgroundColor(Color.GREEN);
        } else {
            boolean hasCommonLetters = false;
            for (char c : guess.toCharArray()) {
                if (target.indexOf(c) != -1) {
                    hasCommonLetters = true;
                    break;
                }
            }
            input.setBackgroundColor(hasCommonLetters ? Color.YELLOW : Color.RED);
        }
    }

    private void restartGame() {
        // Reset all rows
        for (int i = 0; i < 6; i++) {
            guessInputs[i].setText("");
            guessInputs[i].setEnabled(true);
            guessInputs[i].setBackgroundColor(Color.WHITE);
        }

        currentRow = 0;
        gameOver = false;
        statusText.setTextColor(Color.BLACK);

        // Get a new random word
        startNewGame();
    }

    private void clearCurrentGame() {
        // Clear all previous guesses but keep the same target word
        for (int i = 0; i < 6; i++) {
            guessInputs[i].setText("");
            guessInputs[i].setEnabled(true);
            guessInputs[i].setBackgroundColor(Color.WHITE);
        }

        currentRow = 0;
        gameOver = false;
        statusText.setText("Guess the 5-letter word!");
        statusText.setTextColor(Color.BLACK);
        submitButton.setEnabled(true);
    }
}