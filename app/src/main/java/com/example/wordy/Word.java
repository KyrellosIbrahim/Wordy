package com.example.wordy;

public class Word {
    private String id;
    private String word;

    public Word() {
        // empty constructor for Firebase
    }

    public Word(String word) {
        this.word = word;
    }

    public String getId() {
        return id;
    }

    public String getWord() {
        return word;
    }

    public void setId(String id) {
        this.id = id;
    }
}
