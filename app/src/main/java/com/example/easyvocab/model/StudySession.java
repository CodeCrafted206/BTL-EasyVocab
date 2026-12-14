package com.example.easyvocab.model;

public class StudySession {
    private long id;
    private long deckId;
    private int totalQuestions;
    private int correctAnswers;
    private double score;
    private String createdAt;

    public StudySession(long id, long deckId, int totalQuestions, int correctAnswers,
                        double score, String createdAt) {
        this.id = id;
        this.deckId = deckId;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.score = score;
        this.createdAt = createdAt;
    }

    public StudySession(long deckId, int totalQuestions, int correctAnswers, double score) {
        this(0, deckId, totalQuestions, correctAnswers, score, "");
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getDeckId() { return deckId; }
    public int getTotalQuestions() { return totalQuestions; }
    public int getCorrectAnswers() { return correctAnswers; }
    public double getScore() { return score; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}