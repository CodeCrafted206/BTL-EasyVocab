package com.example.easyvocab.flashcard;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.example.easyvocab.BaseActivity;
import com.example.easyvocab.R;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.deck.DeckListActivity;
import com.example.easyvocab.model.Flashcard;

/**
 * Màn hình Thêm từ vựng mới hoặc Sửa thông tin từ vựng.
 */
public class AddEditWordActivity extends BaseActivity {
    public static final String EXTRA_FLASHCARD_ID = "flashcard_id";

    private DatabaseHelper databaseHelper;
    private long deckId;
    private long flashcardId;
    private EditText englishInput;
    private EditText meaningInput;
    private EditText pronunciationInput;
    private EditText exampleInput;
    private Button favoriteButton;
    private Button learnedButton;
    private boolean favorite;
    private boolean learned;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_add_edit_word);

        databaseHelper = new DatabaseHelper(this);
        deckId = getIntent().getLongExtra(DeckListActivity.EXTRA_DECK_ID, -1);
        flashcardId = getIntent().getLongExtra(EXTRA_FLASHCARD_ID, -1);

        englishInput = findViewById(R.id.edtEnglishWord);
        meaningInput = findViewById(R.id.edtVietnameseMeaning);
        pronunciationInput = findViewById(R.id.edtPronunciation);
        exampleInput = findViewById(R.id.edtExample);
        favoriteButton = findViewById(R.id.btnFavoriteToggle);
        learnedButton = findViewById(R.id.btnLearnedToggle);
        Button saveButton = findViewById(R.id.btnSaveWord);
        Button cancelButton = findViewById(R.id.btnCancel);

        if (deckId < 0) {
            finish();
            return;
        }

        if (flashcardId >= 0) {
            setupHeader("Sửa từ vựng", "Cập nhật thông tin từ của bạn", true);
            saveButton.setText("Lưu thay đổi");
            fillWordFields();
        } else {
            setupHeader("Thêm từ vựng", "Bổ sung từ mới vào bộ từ", true);
        }

        favoriteButton.setOnClickListener(view -> {
            favorite = !favorite;
            updateToggleButtons();
        });
        learnedButton.setOnClickListener(view -> {
            learned = !learned;
            updateToggleButtons();
        });
        saveButton.setOnClickListener(view -> saveWord());
        cancelButton.setOnClickListener(view -> finish());

        updateToggleButtons();
    }

    private void fillWordFields() {
        Flashcard flashcard = databaseHelper.getFlashcardById(flashcardId);
        if (flashcard == null) {
            finish();
            return;
        }
        englishInput.setText(flashcard.getEnglishWord());
        meaningInput.setText(flashcard.getVietnameseMeaning());
        pronunciationInput.setText(flashcard.getPronunciation());
        exampleInput.setText(flashcard.getExample());
        favorite = flashcard.isFavorite();
        learned = flashcard.isLearned();
    }

    private void updateToggleButtons() {
        favoriteButton.setText(favorite ? "♥ Yêu thích" : "♡ Yêu thích");
        favoriteButton.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                favorite ? R.color.favorite_strong : R.color.favorite_soft)));
        favoriteButton.setTextColor(ContextCompat.getColor(this, R.color.favorite_text));

        learnedButton.setText(learned ? "✓ Đã học" : "○ Chưa học");
        learnedButton.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                learned ? R.color.green_soft : R.color.orange_soft)));
        learnedButton.setTextColor(ContextCompat.getColor(this,
                learned ? R.color.green_text : R.color.orange_text));
    }

    private void saveWord() {
        String english = englishInput.getText().toString().trim();
        String meaning = meaningInput.getText().toString().trim();
        String pronunciation = pronunciationInput.getText().toString().trim();
        String example = exampleInput.getText().toString().trim();

        if (english.isEmpty()) {
            englishInput.setError("Vui lòng nhập từ tiếng Anh.");
            englishInput.requestFocus();
            return;
        }
        if (meaning.isEmpty()) {
            meaningInput.setError("Vui lòng nhập nghĩa tiếng Việt.");
            meaningInput.requestFocus();
            return;
        }

        Flashcard flashcard = new Flashcard(deckId, english, meaning,
                pronunciation, example, learned, favorite);
        if (flashcardId >= 0) {
            flashcard.setId(flashcardId);
            databaseHelper.updateFlashcard(flashcard);
            Toast.makeText(this, "Đã cập nhật từ vựng.", Toast.LENGTH_SHORT).show();
        } else {
            long newId = databaseHelper.insertFlashcard(flashcard);
            if (newId < 0) {
                Toast.makeText(this, "Chưa lưu được từ vựng. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Đã thêm từ vựng.", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
