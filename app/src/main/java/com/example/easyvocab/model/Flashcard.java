package com.example.easyvocab.model;

public class Flashcard {
    private long id;
    private long deckId;
    private String englishWord;
    private String vietnameseMeaning;
    private String pronunciation;
    private String example;
    private boolean learned;
    private boolean favorite;

    public Flashcard(long id, long deckId, String englishWord, String vietnameseMeaning,
                     String pronunciation, String example, boolean learned, boolean favorite) {
        this.id = id;
        this.deckId = deckId;
        this.englishWord = englishWord;
        this.vietnameseMeaning = vietnameseMeaning;
        this.pronunciation = pronunciation;
        this.example = example;
        this.learned = learned;
        this.favorite = favorite;
    }

    public Flashcard(long deckId, String englishWord, String vietnameseMeaning,
                     String pronunciation, String example, boolean learned, boolean favorite) {
        this(0, deckId, englishWord, vietnameseMeaning, pronunciation, example, learned, favorite);
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getDeckId() { return deckId; }
    public void setDeckId(long deckId) { this.deckId = deckId; }
    public String getEnglishWord() { return englishWord; }
    public void setEnglishWord(String englishWord) { this.englishWord = englishWord; }
    public String getVietnameseMeaning() { return vietnameseMeaning; }
    public void setVietnameseMeaning(String vietnameseMeaning) { this.vietnameseMeaning = vietnameseMeaning; }
    public String getPronunciation() { return pronunciation; }
    public void setPronunciation(String pronunciation) { this.pronunciation = pronunciation; }
    public String getExample() { return example; }
    public void setExample(String example) { this.example = example; }
    public boolean isLearned() { return learned; }
    public void setLearned(boolean learned) { this.learned = learned; }
    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
}