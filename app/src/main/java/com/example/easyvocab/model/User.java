package com.example.easyvocab.model;

/**
 * Thông tin tài khoản người dùng lưu trong bảng Users của SQLite.
 */
public class User {
    private long id;
    private String username;
    private int age;
    private String passwordHash;
    private String passwordSalt;
    private String favoriteNumber;
    private int failedRecoveryAttempts;
    private long recoveryLockedUntil;
    private String createdAt;

    public User(long id, String username, int age, String passwordHash, String passwordSalt,
                String favoriteNumber, int failedRecoveryAttempts, long recoveryLockedUntil,
                String createdAt) {
        this.id = id;
        this.username = username;
        this.age = age;
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt;
        this.favoriteNumber = favoriteNumber;
        this.failedRecoveryAttempts = failedRecoveryAttempts;
        this.recoveryLockedUntil = recoveryLockedUntil;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getPasswordSalt() {
        return passwordSalt;
    }

    public void setPasswordSalt(String passwordSalt) {
        this.passwordSalt = passwordSalt;
    }

    public String getFavoriteNumber() {
        return favoriteNumber;
    }

    public void setFavoriteNumber(String favoriteNumber) {
        this.favoriteNumber = favoriteNumber;
    }

    public int getFailedRecoveryAttempts() {
        return failedRecoveryAttempts;
    }

    public void setFailedRecoveryAttempts(int failedRecoveryAttempts) {
        this.failedRecoveryAttempts = failedRecoveryAttempts;
    }

    public long getRecoveryLockedUntil() {
        return recoveryLockedUntil;
    }

    public void setRecoveryLockedUntil(long recoveryLockedUntil) {
        this.recoveryLockedUntil = recoveryLockedUntil;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
