package com.example.wordy;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FirebaseManager {
    private static FirebaseManager instance;
    private DatabaseReference databaseReference;
    private List<Word> wordList;

    private FirebaseManager() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference("words");
        wordList = new ArrayList<>();
    }

    public static FirebaseManager getInstance() {
        if (instance == null) {
            instance = new FirebaseManager();
        }
        return instance;
    }

    public void addWord(String wordText, OnWordAddedListener listener) {
        // Validation checks
        if (wordText == null || wordText.trim().isEmpty()) {
            listener.onError("Word cannot be empty");
            return;
        }

        if (wordText.length() != 5) {
            listener.onError("Word must be exactly 5 characters long");
            return;
        }

        if (!wordText.matches("[a-zA-Z]+")) {
            listener.onError("Word must contain only alphabetical characters");
            return;
        }

        // Check for duplicate (case insensitive)
        String lowerWord = wordText.toLowerCase();
        for (Word existingWord : wordList) {
            if (existingWord.getWord().equalsIgnoreCase(lowerWord)) {
                listener.onError("This word already exists in the word bank");
                return;
            }
        }

        // All checks passed, add to Firebase
        String key = databaseReference.push().getKey();
        Word word = new Word(wordText);
        word.setId(key);

        if (key != null) {
            databaseReference.child(key).setValue(word)
                    .addOnSuccessListener(aVoid -> {
                        wordList.add(word);
                        listener.onSuccess();
                    })
                    .addOnFailureListener(e -> listener.onError("Database error: " + e.getMessage()));
        }
    }

    public void loadWords(OnWordsLoadedListener listener) {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                wordList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Word word = snapshot.getValue(Word.class);
                    if (word != null) {
                        word.setId(snapshot.getKey());
                        wordList.add(word);
                    }
                }
                listener.onWordsLoaded(wordList);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                listener.onError(error.getMessage());
            }
        });
    }

    public Word getRandomWord() {
        if (wordList.isEmpty()) {
            return null;
        }
        Random random = new Random();
        return wordList.get(random.nextInt(wordList.size()));
    }

    public List<Word> getWordList() {
        return wordList;
    }

    public interface OnWordAddedListener {
        void onSuccess();
        void onError(String error);
    }

    public interface OnWordsLoadedListener {
        void onWordsLoaded(List<Word> words);
        void onError(String error);
    }
}