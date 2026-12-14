package com.example.easyvocab.model;

/**
 * Thông tin một bộ từ vựng trong bảng Decks (gắn với từng tài khoản qua userId).
 */
public class Deck {
    private long id;
    private long userId;
    private String name;
    private String description;
    private String createdAt;

    public Deck(long id, long userId, String name, String description, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Deck(long id, String name, String description, String createdAt) {
        this(id, 0, name, description, createdAt);
    }

    public Deck(long userId, String name, String description) {
        this(0, userId, name, description, "");
    }

    public Deck(String name, String description) {
        this(0, 0, name, description, "");
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
