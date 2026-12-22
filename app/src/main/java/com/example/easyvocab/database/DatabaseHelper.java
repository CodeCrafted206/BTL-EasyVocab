package com.example.easyvocab.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.easyvocab.auth.PasswordUtils;
import com.example.easyvocab.model.Deck;
import com.example.easyvocab.model.Flashcard;
import com.example.easyvocab.model.StudySession;
import com.example.easyvocab.model.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Cơ sở dữ liệu SQLite dùng chung cho cả 2 thành viên (Users, Decks, Flashcards, StudySessions).
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    public static final int MAX_RECOVERY_ATTEMPTS = 5;
    public static final long RECOVERY_LOCK_DURATION_MS = 15L * 60L * 1000L;

    private static final String DATABASE_NAME = "easyvocab.db";
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createUsersTable(db);

        db.execSQL("CREATE TABLE Decks ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER NOT NULL DEFAULT 0, "
                + "name TEXT NOT NULL, "
                + "description TEXT, "
                + "created_at TEXT NOT NULL)");

        db.execSQL("CREATE TABLE Flashcards ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "deck_id INTEGER NOT NULL, "
                + "english_word TEXT NOT NULL, "
                + "vietnamese_meaning TEXT NOT NULL, "
                + "pronunciation TEXT, "
                + "example TEXT, "
                + "is_learned INTEGER NOT NULL DEFAULT 0, "
                + "is_favorite INTEGER NOT NULL DEFAULT 0, "
                + "FOREIGN KEY(deck_id) REFERENCES Decks(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE StudySessions ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "deck_id INTEGER NOT NULL, "
                + "total_questions INTEGER NOT NULL, "
                + "correct_answers INTEGER NOT NULL, "
                + "score REAL NOT NULL, "
                + "created_at TEXT NOT NULL, "
                + "FOREIGN KEY(deck_id) REFERENCES Decks(id) ON DELETE CASCADE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createUsersTable(db);
            if (!hasColumn(db, "Decks", "user_id")) {
                db.execSQL("ALTER TABLE Decks ADD COLUMN user_id INTEGER NOT NULL DEFAULT 0");
            }
        }
    }

    private void createUsersTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS Users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL COLLATE NOCASE UNIQUE, "
                + "age INTEGER NOT NULL, "
                + "password_hash TEXT NOT NULL, "
                + "password_salt TEXT NOT NULL, "
                + "favorite_number TEXT NOT NULL, "
                + "failed_recovery_attempts INTEGER NOT NULL DEFAULT 0, "
                + "recovery_locked_until INTEGER NOT NULL DEFAULT 0, "
                + "created_at TEXT)");
    }

    private boolean hasColumn(SQLiteDatabase db, String tableName, String columnName) {
        try (Cursor cursor = db.rawQuery("PRAGMA table_info(" + tableName + ")", null)) {
            int nameIndex = cursor.getColumnIndex("name");
            while (cursor.moveToNext()) {
                if (nameIndex >= 0 && columnName.equalsIgnoreCase(cursor.getString(nameIndex))) {
                    return true;
                }
            }
        }
        return false;
    }

    // --- Các hàm Tài khoản (Users) cho Thành viên 2 sử dụng ---

    public boolean isUsernameExists(String username) {
        if (username == null) return false;
        String cleanUsername = username.trim();
        if (cleanUsername.isEmpty()) return false;
        try (Cursor cursor = getReadableDatabase().query(
                "Users", new String[]{"id"}, "username = ? COLLATE NOCASE",
                new String[]{cleanUsername}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    public long insertUser(String username, int age, String passwordHash, String passwordSalt,
                           String favoriteNumber) {
        if (username == null || passwordHash == null || passwordSalt == null || favoriteNumber == null) {
            return -1;
        }
        String cleanUsername = username.trim();
        if (cleanUsername.isEmpty() || isUsernameExists(cleanUsername)) {
            return -1;
        }
        ContentValues values = new ContentValues();
        values.put("username", cleanUsername);
        values.put("age", age);
        values.put("password_hash", passwordHash);
        values.put("password_salt", passwordSalt);
        values.put("favorite_number", favoriteNumber.trim());
        values.put("failed_recovery_attempts", 0);
        values.put("recovery_locked_until", 0);
        values.put("created_at", nowText());
        return getWritableDatabase().insert("Users", null, values);
    }

    public User getUserByUsername(String username) {
        if (username == null) return null;
        String cleanUsername = username.trim();
        if (cleanUsername.isEmpty()) return null;
        try (Cursor cursor = getReadableDatabase().query(
                "Users", null, "username = ? COLLATE NOCASE",
                new String[]{cleanUsername}, null, null, null)) {
            return cursor.moveToFirst() ? readUser(cursor) : null;
        }
    }

    public User getUserById(long userId) {
        try (Cursor cursor = getReadableDatabase().query(
                "Users", null, "id = ?", new String[]{String.valueOf(userId)},
                null, null, null)) {
            return cursor.moveToFirst() ? readUser(cursor) : null;
        }
    }

    public User checkLogin(String username, String plainPassword) {
        if (username == null || plainPassword == null) return null;
        User user = getUserByUsername(username);
        if (user == null) return null;
        boolean matched = PasswordUtils.verifyPassword(
                plainPassword, user.getPasswordSalt(), user.getPasswordHash());
        return matched ? user : null;
    }

    /**
     * Tăng bộ đếm nhập sai con số yêu thích. Nếu đủ 5 lần sẽ khóa khôi phục 15 phút.
     * Tự động reset bộ đếm nếu thời gian khóa cũ đã hết hạn.
     */
    public int increaseRecoveryFailure(long userId) {
        User user = getUserById(userId);
        if (user == null) return 0;

        int currentAttempts = user.getFailedRecoveryAttempts();
        if (user.getRecoveryLockedUntil() > 0 && System.currentTimeMillis() >= user.getRecoveryLockedUntil()) {
            currentAttempts = 0;
        }

        int nextAttempts = currentAttempts + 1;
        ContentValues values = new ContentValues();
        values.put("failed_recovery_attempts", nextAttempts);
        if (nextAttempts >= MAX_RECOVERY_ATTEMPTS) {
            values.put("recovery_locked_until", System.currentTimeMillis() + RECOVERY_LOCK_DURATION_MS);
        } else {
            values.put("recovery_locked_until", 0);
        }
        getWritableDatabase().update("Users", values, "id = ?",
                new String[]{String.valueOf(userId)});
        return nextAttempts;
    }

    public void resetRecoveryAttempts(long userId) {
        ContentValues values = new ContentValues();
        values.put("failed_recovery_attempts", 0);
        values.put("recovery_locked_until", 0);
        getWritableDatabase().update("Users", values, "id = ?",
                new String[]{String.valueOf(userId)});
    }

    public boolean updatePasswordAndResetRecovery(long userId, String passwordHash, String passwordSalt) {
        ContentValues values = new ContentValues();
        values.put("password_hash", passwordHash);
        values.put("password_salt", passwordSalt);
        values.put("failed_recovery_attempts", 0);
        values.put("recovery_locked_until", 0);
        return getWritableDatabase().update("Users", values, "id = ?",
                new String[]{String.valueOf(userId)}) > 0;
    }

    // --- Các hàm quản lý Bộ từ (Decks) tách riêng theo từng userId ---

    public long insertDeck(Deck deck) {
        ContentValues values = new ContentValues();
        values.put("user_id", deck.getUserId());
        values.put("name", deck.getName());
        values.put("description", deck.getDescription());
        values.put("created_at", nowText());
        long id = getWritableDatabase().insert("Decks", null, values);
        if (id != -1) {
            deck.setId(id);
        }
        return id;
    }

    public boolean updateDeck(Deck deck) {
        ContentValues values = new ContentValues();
        values.put("name", deck.getName());
        values.put("description", deck.getDescription());
        return getWritableDatabase().update("Decks", values, "id = ?",
                new String[]{String.valueOf(deck.getId())}) > 0;
    }

    public boolean deleteDeck(long deckId) {
        return getWritableDatabase().delete("Decks", "id = ?",
                new String[]{String.valueOf(deckId)}) > 0;
    }

    public Deck getDeckById(long deckId) {
        try (Cursor cursor = getReadableDatabase().query(
                "Decks", null, "id = ?", new String[]{String.valueOf(deckId)},
                null, null, null)) {
            return cursor.moveToFirst() ? readDeck(cursor) : null;
        }
    }

    public List<Deck> getAllDecks() {
        return searchDecks("");
    }

    public List<Deck> getAllDecks(long userId) {
        return searchDecks(userId, "");
    }

    public List<Deck> searchDecks(String searchText) {
        return searchDecks(0, searchText);
    }

    public List<Deck> searchDecks(long userId, String searchText) {
        List<Deck> decks = new ArrayList<>();
        String text = searchText == null ? "" : searchText.trim();
        String selection = "user_id = ?";
        List<String> arguments = new ArrayList<>();
        arguments.add(String.valueOf(userId));

        if (!text.isEmpty()) {
            selection += " AND (name LIKE ? COLLATE NOCASE OR description LIKE ? COLLATE NOCASE)";
            arguments.add("%" + text + "%");
            arguments.add("%" + text + "%");
        }

        try (Cursor cursor = getReadableDatabase().query(
                "Decks", null, selection, arguments.toArray(new String[0]),
                null, null, "id DESC")) {
            while (cursor.moveToNext()) {
                decks.add(readDeck(cursor));
            }
        }
        return decks;
    }

    // --- Các hàm quản lý Từ vựng (Flashcards) ---

    public long insertFlashcard(Flashcard flashcard) {
        long id = getWritableDatabase().insert("Flashcards", null, flashcardValues(flashcard));
        if (id != -1) {
            flashcard.setId(id);
        }
        return id;
    }

    public boolean updateFlashcard(Flashcard flashcard) {
        return getWritableDatabase().update("Flashcards", flashcardValues(flashcard), "id = ?",
                new String[]{String.valueOf(flashcard.getId())}) > 0;
    }

    public boolean deleteFlashcard(long flashcardId) {
        return getWritableDatabase().delete("Flashcards", "id = ?",
                new String[]{String.valueOf(flashcardId)}) > 0;
    }

    public Flashcard getFlashcardById(long flashcardId) {
        try (Cursor cursor = getReadableDatabase().query(
                "Flashcards", null, "id = ?", new String[]{String.valueOf(flashcardId)},
                null, null, null)) {
            return cursor.moveToFirst() ? readFlashcard(cursor) : null;
        }
    }

    public List<Flashcard> getFlashcardsByDeck(long deckId) {
        return searchFlashcardsInDeck(deckId, "");
    }

    public List<Flashcard> searchFlashcardsInDeck(long deckId, String searchText) {
        List<Flashcard> flashcards = new ArrayList<>();
        String text = searchText == null ? "" : searchText.trim();
        String selection = "deck_id = ?";
        List<String> arguments = new ArrayList<>();
        arguments.add(String.valueOf(deckId));

        if (!text.isEmpty()) {
            selection += " AND (english_word LIKE ? COLLATE NOCASE "
                    + "OR vietnamese_meaning LIKE ? COLLATE NOCASE)";
            arguments.add("%" + text + "%");
            arguments.add("%" + text + "%");
        }

        try (Cursor cursor = getReadableDatabase().query(
                "Flashcards", null, selection, arguments.toArray(new String[0]),
                null, null, "english_word COLLATE NOCASE ASC")) {
            while (cursor.moveToNext()) {
                flashcards.add(readFlashcard(cursor));
            }
        }
        return flashcards;
    }

    public boolean updateFlashcardLearned(long flashcardId, boolean learned) {
        ContentValues values = new ContentValues();
        values.put("is_learned", learned ? 1 : 0);
        return getWritableDatabase().update("Flashcards", values, "id = ?",
                new String[]{String.valueOf(flashcardId)}) > 0;
    }

    public boolean updateFlashcardFavorite(long flashcardId, boolean favorite) {
        ContentValues values = new ContentValues();
        values.put("is_favorite", favorite ? 1 : 0);
        return getWritableDatabase().update("Flashcards", values, "id = ?",
                new String[]{String.valueOf(flashcardId)}) > 0;
    }

    // --- Các hàm thống kê dùng chung (có bản tách theo userId và bản mặc định) ---

    public int getDeckCount() {
        return getDeckCount(0);
    }

    public int getDeckCount(long userId) {
        return count("SELECT COUNT(*) FROM Decks WHERE user_id = ?",
                new String[]{String.valueOf(userId)});
    }

    public int getFlashcardCount() {
        return getFlashcardCount(0);
    }

    public int getFlashcardCount(long userId) {
        return count("SELECT COUNT(*) FROM Flashcards f "
                        + "INNER JOIN Decks d ON f.deck_id = d.id WHERE d.user_id = ?",
                new String[]{String.valueOf(userId)});
    }

    public int getLearnedFlashcardCount() {
        return getLearnedFlashcardCount(0);
    }

    public int getLearnedFlashcardCount(long userId) {
        return count("SELECT COUNT(*) FROM Flashcards f "
                        + "INNER JOIN Decks d ON f.deck_id = d.id "
                        + "WHERE d.user_id = ? AND f.is_learned = 1",
                new String[]{String.valueOf(userId)});
    }

    public int getFavoriteFlashcardCount() {
        return getFavoriteFlashcardCount(0);
    }

    public int getFavoriteFlashcardCount(long userId) {
        return count("SELECT COUNT(*) FROM Flashcards f "
                        + "INNER JOIN Decks d ON f.deck_id = d.id "
                        + "WHERE d.user_id = ? AND f.is_favorite = 1",
                new String[]{String.valueOf(userId)});
    }

    public int getFlashcardCountForDeck(long deckId) {
        return count("SELECT COUNT(*) FROM Flashcards WHERE deck_id = ?",
                new String[]{String.valueOf(deckId)});
    }

    public int getLearnedFlashcardCountForDeck(long deckId) {
        return count("SELECT COUNT(*) FROM Flashcards WHERE deck_id = ? AND is_learned = 1",
                new String[]{String.valueOf(deckId)});
    }

    // --- Các hàm Lịch sử kiểm tra (StudySessions) ---

    public long insertStudySession(StudySession session) {
        ContentValues values = new ContentValues();
        values.put("deck_id", session.getDeckId());
        values.put("total_questions", session.getTotalQuestions());
        values.put("correct_answers", session.getCorrectAnswers());
        values.put("score", session.getScore());
        values.put("created_at", nowText());
        long id = getWritableDatabase().insert("StudySessions", null, values);
        if (id != -1) {
            session.setId(id);
        }
        return id;
    }

    public List<StudySession> getStudySessionsByDeck(long deckId) {
        List<StudySession> sessions = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(
                "StudySessions", null, "deck_id = ?", new String[]{String.valueOf(deckId)},
                null, null, "id DESC")) {
            while (cursor.moveToNext()) {
                sessions.add(readStudySession(cursor));
            }
        }
        return sessions;
    }

    /** Lấy lịch sử kiểm tra của riêng tài khoản hiện tại, mới nhất trước. */
    public List<StudySession> getStudySessions(long userId) {
        List<StudySession> sessions = new ArrayList<>();
        String sql = "SELECT s.* FROM StudySessions s INNER JOIN Decks d ON s.deck_id = d.id "
                + "WHERE d.user_id = ? ORDER BY s.id DESC";
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(userId)})) {
            while (cursor.moveToNext()) sessions.add(readStudySession(cursor));
        }
        return sessions;
    }

    /** Trả tên bộ từ cho lịch sử của tài khoản; null nếu không còn bộ tương ứng. */
    public String getDeckNameForUser(long deckId, long userId) {
        try (Cursor cursor = getReadableDatabase().query("Decks", new String[]{"name"},
                "id = ? AND user_id = ?", new String[]{String.valueOf(deckId), String.valueOf(userId)},
                null, null, null)) {
            return cursor.moveToFirst() ? cursor.getString(0) : null;
        }
    }

    public int getStudySessionCount() {
        return getStudySessionCount(0);
    }

    public int getStudySessionCount(long userId) {
        return count("SELECT COUNT(*) FROM StudySessions s "
                        + "INNER JOIN Decks d ON s.deck_id = d.id WHERE d.user_id = ?",
                new String[]{String.valueOf(userId)});
    }

    public StudySession getLatestStudySession() {
        return getLatestStudySession(0);
    }

    public StudySession getLatestStudySession(long userId) {
        String sql = "SELECT s.* FROM StudySessions s "
                + "INNER JOIN Decks d ON s.deck_id = d.id "
                + "WHERE d.user_id = ? ORDER BY s.id DESC LIMIT 1";
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(userId)})) {
            return cursor.moveToFirst() ? readStudySession(cursor) : null;
        }
    }

    private ContentValues flashcardValues(Flashcard flashcard) {
        ContentValues values = new ContentValues();
        values.put("deck_id", flashcard.getDeckId());
        values.put("english_word", flashcard.getEnglishWord());
        values.put("vietnamese_meaning", flashcard.getVietnameseMeaning());
        values.put("pronunciation", flashcard.getPronunciation());
        values.put("example", flashcard.getExample());
        values.put("is_learned", flashcard.isLearned() ? 1 : 0);
        values.put("is_favorite", flashcard.isFavorite() ? 1 : 0);
        return values;
    }

    private User readUser(Cursor cursor) {
        return new User(
                cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("username")),
                cursor.getInt(cursor.getColumnIndexOrThrow("age")),
                cursor.getString(cursor.getColumnIndexOrThrow("password_hash")),
                cursor.getString(cursor.getColumnIndexOrThrow("password_salt")),
                cursor.getString(cursor.getColumnIndexOrThrow("favorite_number")),
                cursor.getInt(cursor.getColumnIndexOrThrow("failed_recovery_attempts")),
                cursor.getLong(cursor.getColumnIndexOrThrow("recovery_locked_until")),
                cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
    }

    private Deck readDeck(Cursor cursor) {
        int userIdIdx = cursor.getColumnIndex("user_id");
        long userId = userIdIdx >= 0 ? cursor.getLong(userIdIdx) : 0;
        return new Deck(
                cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                userId,
                cursor.getString(cursor.getColumnIndexOrThrow("name")),
                cursor.getString(cursor.getColumnIndexOrThrow("description")),
                cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
    }

    private Flashcard readFlashcard(Cursor cursor) {
        return new Flashcard(
                cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                cursor.getLong(cursor.getColumnIndexOrThrow("deck_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("english_word")),
                cursor.getString(cursor.getColumnIndexOrThrow("vietnamese_meaning")),
                cursor.getString(cursor.getColumnIndexOrThrow("pronunciation")),
                cursor.getString(cursor.getColumnIndexOrThrow("example")),
                cursor.getInt(cursor.getColumnIndexOrThrow("is_learned")) == 1,
                cursor.getInt(cursor.getColumnIndexOrThrow("is_favorite")) == 1);
    }

    private StudySession readStudySession(Cursor cursor) {
        return new StudySession(
                cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                cursor.getLong(cursor.getColumnIndexOrThrow("deck_id")),
                cursor.getInt(cursor.getColumnIndexOrThrow("total_questions")),
                cursor.getInt(cursor.getColumnIndexOrThrow("correct_answers")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("score")),
                cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
    }

    private int count(String sql, String[] arguments) {
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, arguments)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private String nowText() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());
    }
}
