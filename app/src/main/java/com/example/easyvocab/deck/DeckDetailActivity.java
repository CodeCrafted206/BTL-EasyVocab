package com.example.easyvocab.deck;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.example.easyvocab.BaseActivity;
import com.example.easyvocab.R;
import com.example.easyvocab.auth.SessionManager;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.flashcard.AddEditWordActivity;
import com.example.easyvocab.flashcard.FlashcardActivity;
import com.example.easyvocab.model.Deck;
import com.example.easyvocab.model.Flashcard;
import com.example.easyvocab.quiz.QuizActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Màn hình chi tiết bộ từ: xem tiến độ, tìm kiếm và quản lý các từ vựng trong bộ.
 */
public class DeckDetailActivity extends BaseActivity {
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private long deckId;
    private TextView progressText;
    private TextView progressPercent;
    private ProgressBar progressBar;
    private EditText searchWords;
    private LinearLayout flashcardList;
    private TextView emptyFlashcards;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_deck_detail);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        deckId = getIntent().getLongExtra(DeckListActivity.EXTRA_DECK_ID, -1);

        progressText = findViewById(R.id.tvDeckProgress);
        progressPercent = findViewById(R.id.tvDeckProgressPercent);
        progressBar = findViewById(R.id.progressDeck);
        searchWords = findViewById(R.id.etSearchWords);
        flashcardList = findViewById(R.id.llFlashcardList);
        emptyFlashcards = findViewById(R.id.tvEmptyFlashcards);

        Deck deck = databaseHelper.getDeckById(deckId);
        long currentUserId = sessionManager.getCurrentUserId();

        if (deckId < 0 || deck == null || deck.getUserId() != currentUserId) {
            finish();
            return;
        }

        searchWords.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                loadFlashcards(text.toString());
            }

            @Override
            public void afterTextChanged(Editable text) {
            }
        });

        Button btnAddWord = findViewById(R.id.btnAddWord);
        Button btnStudyFlashcard = findViewById(R.id.btnStudyFlashcard);
        Button btnStartQuiz = findViewById(R.id.btnStartQuiz);

        btnAddWord.setOnClickListener(view -> openWordEditor(-1));
        btnStudyFlashcard.setOnClickListener(view -> handleStudyFlashcard());
        btnStartQuiz.setOnClickListener(view -> handleStartQuiz());

        loadDeckInfo();
        loadFlashcards("");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null && searchWords != null) {
            loadDeckInfo();
            loadFlashcards(searchWords.getText().toString());
        }
    }

    private void loadDeckInfo() {
        Deck deck = databaseHelper.getDeckById(deckId);
        long currentUserId = sessionManager != null ? sessionManager.getCurrentUserId() : -1;
        if (deck == null || deck.getUserId() != currentUserId) {
            finish();
            return;
        }

        int total = databaseHelper.getFlashcardCountForDeck(deckId);
        int learned = databaseHelper.getLearnedFlashcardCountForDeck(deckId);
        int percent = total == 0 ? 0 : (learned * 100 / total);

        setupHeader(deck.getName(), total + " từ vựng trong bộ này", true);
        progressText.setText(learned + " / " + total + " từ đã học");
        progressPercent.setText(percent + "% hoàn thành");
        progressBar.setProgress(percent);
    }

    private void loadFlashcards(String query) {
        flashcardList.removeAllViews();
        List<Flashcard> flashcards = databaseHelper.searchFlashcardsInDeck(deckId, query);

        if (flashcards.isEmpty()) {
            emptyFlashcards.setVisibility(View.VISIBLE);
            emptyFlashcards.setText(query.trim().isEmpty()
                    ? "Bộ từ này chưa có từ vựng nào.\nHãy bấm \"+ Thêm từ vựng\" để bắt đầu."
                    : "Không tìm thấy từ vựng phù hợp.");
            return;
        }

        emptyFlashcards.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (Flashcard flashcard : flashcards) {
            View row = inflater.inflate(R.layout.item_flashcard, flashcardList, false);
            TextView english = row.findViewById(R.id.tvWordEnglish);
            TextView meaning = row.findViewById(R.id.tvWordMeaning);
            TextView pronunciation = row.findViewById(R.id.tvWordPronunciation);
            TextView details = row.findViewById(R.id.tvWordDetails);
            TextView learnedChip = row.findViewById(R.id.tvWordLearned);
            TextView favoriteChip = row.findViewById(R.id.tvWordFavorite);

            english.setText(flashcard.getEnglishWord());
            meaning.setText(flashcard.getVietnameseMeaning());

            String pron = flashcard.getPronunciation() == null
                    ? "" : flashcard.getPronunciation().trim();
            pronunciation.setText(pron);
            pronunciation.setVisibility(pron.isEmpty() ? View.GONE : View.VISIBLE);

            String example = flashcard.getExample() == null
                    ? "" : flashcard.getExample().trim();
            details.setText(example);
            details.setVisibility(example.isEmpty() ? View.GONE : View.VISIBLE);

            updateLearnedChip(learnedChip, flashcard.isLearned());
            updateFavoriteChip(favoriteChip, flashcard.isFavorite());

            row.setOnClickListener(view -> openWordEditor(flashcard.getId()));
            row.findViewById(R.id.btnEditWordRow)
                    .setOnClickListener(view -> openWordEditor(flashcard.getId()));
            row.findViewById(R.id.btnDeleteWordRow)
                    .setOnClickListener(view -> confirmDeleteWord(flashcard));

            learnedChip.setOnClickListener(view -> {
                databaseHelper.updateFlashcardLearned(flashcard.getId(), !flashcard.isLearned());
                loadDeckInfo();
                loadFlashcards(searchWords.getText().toString());
            });

            favoriteChip.setOnClickListener(view -> {
                databaseHelper.updateFlashcardFavorite(flashcard.getId(), !flashcard.isFavorite());
                loadFlashcards(searchWords.getText().toString());
            });

            flashcardList.addView(row);
        }
    }

    private void handleStudyFlashcard() {
        int wordCount = databaseHelper.getFlashcardCountForDeck(deckId);
        if (wordCount == 0) {
            Toast.makeText(this, "Bộ từ này chưa có từ vựng nào để học.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, FlashcardActivity.class);
        intent.putExtra(DeckListActivity.EXTRA_DECK_ID, deckId);
        startActivity(intent);
    }

    private void handleStartQuiz() {
        List<Flashcard> flashcards = databaseHelper.getFlashcardsByDeck(deckId);
        List<String> uniqueMeanings = new ArrayList<>();
        if (flashcards != null) {
            for (Flashcard card : flashcards) {
                String norm = card.getVietnameseMeaning() == null ? "" : card.getVietnameseMeaning().trim().toLowerCase(Locale.ROOT);
                if (!norm.isEmpty() && !uniqueMeanings.contains(norm)) {
                    uniqueMeanings.add(norm);
                }
            }
        }

        if (flashcards == null || flashcards.size() < 4 || uniqueMeanings.size() < 4) {
            Toast.makeText(this,
                    "Cần ít nhất 4 từ vựng có nghĩa tiếng Việt khác nhau để tạo bài kiểm tra.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra(DeckListActivity.EXTRA_DECK_ID, deckId);
        startActivity(intent);
    }

    private void updateLearnedChip(TextView chip, boolean learned) {
        chip.setText(learned ? "✓ Đã học" : "○ Chưa học");
        chip.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                learned ? R.color.green_soft : R.color.orange_soft)));
        chip.setTextColor(ContextCompat.getColor(this,
                learned ? R.color.green_text : R.color.orange_text));
    }

    private void updateFavoriteChip(TextView chip, boolean favorite) {
        chip.setText(favorite ? "♥ Yêu thích" : "♡ Yêu thích");
        chip.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                favorite ? R.color.favorite_strong : R.color.favorite_soft)));
        chip.setTextColor(ContextCompat.getColor(this, R.color.favorite_text));
    }

    private void openWordEditor(long flashcardId) {
        Intent intent = new Intent(this, AddEditWordActivity.class);
        intent.putExtra(DeckListActivity.EXTRA_DECK_ID, deckId);
        if (flashcardId >= 0) {
            intent.putExtra(AddEditWordActivity.EXTRA_FLASHCARD_ID, flashcardId);
        }
        startActivity(intent);
    }

    private void confirmDeleteWord(Flashcard flashcard) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa từ vựng?")
                .setMessage("Từ \"" + flashcard.getEnglishWord() + "\" sẽ bị xóa khỏi bộ từ.")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    databaseHelper.deleteFlashcard(flashcard.getId());
                    Toast.makeText(this, "Đã xóa từ vựng.", Toast.LENGTH_SHORT).show();
                    loadDeckInfo();
                    loadFlashcards(searchWords.getText().toString());
                })
                .show();
    }
}
