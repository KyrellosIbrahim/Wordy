package com.example.wordy;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    private LinearLayout[] guessRows;
    private EditText guessInput;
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
        guessRows = new LinearLayout[6];
        guessRows[0] = findViewById(R.id.guessRow1);
        guessRows[1] = findViewById(R.id.guessRow2);
        guessRows[2] = findViewById(R.id.guessRow3);
        guessRows[3] = findViewById(R.id.guessRow4);
        guessRows[4] = findViewById(R.id.guessRow5);
        guessRows[5] = findViewById(R.id.guessRow6);

        // initialize each row with 5 letter boxes
        for (LinearLayout row : guessRows) {
            for (int i = 0; i < 5; i++) {
                TextView letterBox = createLetterBox();
                row.addView(letterBox);
            }
        }

        guessInput = findViewById(R.id.guessInput);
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

    private TextView createLetterBox() {
        TextView letterBox = new TextView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                dpToPx(60), dpToPx(60)
        );
        params.setMargins(dpToPx(2), dpToPx(2), dpToPx(2), dpToPx(2));
        letterBox.setLayoutParams(params);
        letterBox.setGravity(Gravity.CENTER);
        letterBox.setTextSize(24);
        letterBox.setTextColor(Color.BLACK);
        letterBox.setBackgroundColor(Color.WHITE);

        GradientDrawable border = new GradientDrawable();
        border.setColor(Color.WHITE);
        border.setStroke(dpToPx(2), Color.LTGRAY);
        letterBox.setBackground(border);

        return letterBox;
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    private void loadWordsAndStartGame() {
        firebaseManager.loadWords(new FirebaseManager.OnWordsLoadedListener() {
            @Override
            public void onWordsLoaded(List<Word> words) {
                if (words.isEmpty()) {
                    statusText.setText(R.string.no_words_available_please_add_words_first);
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
            statusText.setText(R.string.no_words_available);
            return;
        }
        statusText.setText(R.string.guess_the_5_letter_word);
        statusText.setTextColor(Color.BLACK);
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

        String guess = guessInput.getText().toString().trim().toLowerCase();

        if (guess.length() != 5) {
            Toast.makeText(this, "Please enter exactly 5 letters", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!guess.matches("[a-zA-Z]+")) {
            Toast.makeText(this, "Please enter only letters", Toast.LENGTH_SHORT).show();
            return;
        }

        // Display the guess with proper Wordle coloring
        colorCodeGuess(guess, currentRow);
        guessInput.setText("");

        if (guess.equals(targetWord.getWord())) {
            gameOver = true;
            statusText.setText(R.string.congratulations_you_won);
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
        LinearLayout guessRow = guessRows[row];

        // track which letters in target have been used (for yellow logic)
        boolean[] targetUsed = new boolean[5];
        boolean[] guessProcessed = new boolean[5];

        // first pass: Mark all green (correct position) letters
        for (int i = 0; i < 5; i++) {
            TextView letterBox = (TextView) guessRow.getChildAt(i);
            letterBox.setText(String.valueOf(guess.charAt(i)).toUpperCase());

            if (guess.charAt(i) == target.charAt(i)) {
                setLetterBoxColor(letterBox, Color.parseColor("#6AAA64")); // Green
                targetUsed[i] = true;
                guessProcessed[i] = true;
            }
        }

        // second pass: Mark yellow (wrong position) and gray letters
        for (int i = 0; i < 5; i++) {
            if (guessProcessed[i]) continue; // skip already green letters

            TextView letterBox = (TextView) guessRow.getChildAt(i);
            char guessChar = guess.charAt(i);
            boolean foundInTarget = false;

            // check if this letter exists elsewhere in target (and hasn't been used)
            for (int j = 0; j < 5; j++) {
                if (!targetUsed[j] && target.charAt(j) == guessChar) {
                    setLetterBoxColor(letterBox, Color.parseColor("#C9B458")); // Yellow
                    targetUsed[j] = true;
                    foundInTarget = true;
                    break;
                }
            }

            // if not found anywhere, mark as gray
            if (!foundInTarget) {
                setLetterBoxColor(letterBox, Color.parseColor("#787C7E")); // Gray
                letterBox.setTextColor(Color.WHITE);
            }
        }
    }

    private void setLetterBoxColor(TextView letterBox, int color) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setStroke(dpToPx(2), color);
        letterBox.setBackground(background);

        // Green and yellow have white text
        if (color != Color.parseColor("#787C7E")) {
            letterBox.setTextColor(Color.WHITE);
        }
    }

    private void restartGame() {
        for (LinearLayout row : guessRows) {
            for (int i = 0; i < 5; i++) {
                TextView letterBox = (TextView) row.getChildAt(i);
                letterBox.setText("");
                GradientDrawable border = new GradientDrawable();
                border.setColor(Color.WHITE);
                border.setStroke(dpToPx(2), Color.LTGRAY);
                letterBox.setBackground(border);
                letterBox.setTextColor(Color.BLACK);
            }
        }

        guessInput.setText("");
        currentRow = 0;
        gameOver = false;
        statusText.setTextColor(Color.BLACK);

        startNewGame();
    }

    private void clearCurrentGame() {
        // clear all previous guesses but keep the same target word
        for (LinearLayout row : guessRows) {
            for (int i = 0; i < 5; i++) {
                TextView letterBox = (TextView) row.getChildAt(i);
                letterBox.setText("");
                GradientDrawable border = new GradientDrawable();
                border.setColor(Color.WHITE);
                border.setStroke(dpToPx(2), Color.LTGRAY);
                letterBox.setBackground(border);
                letterBox.setTextColor(Color.BLACK);
            }
        }

        guessInput.setText("");
        currentRow = 0;
        gameOver = false;
        statusText.setText(R.string.guess_the_5_letter_word);
        statusText.setTextColor(Color.BLACK);
        submitButton.setEnabled(true);
    }
}