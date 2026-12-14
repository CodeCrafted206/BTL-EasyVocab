package com.example.easyvocab.deck;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.easyvocab.BaseActivity;
import com.example.easyvocab.R;
import com.example.easyvocab.auth.SessionManager;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.model.Deck;

/**
 * Màn hình Tạo bộ từ mới hoặc Chỉnh sửa bộ từ đã có.
 */
public class AddEditDeckActivity extends BaseActivity {
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private long deckId;
    private EditText nameInput;
    private EditText descriptionInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_add_edit_deck);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        deckId = getIntent().getLongExtra(DeckListActivity.EXTRA_DECK_ID, -1);

        nameInput = findViewById(R.id.edtDeckName);
        descriptionInput = findViewById(R.id.edtDeckDescription);
        Button saveButton = findViewById(R.id.btnSaveDeck);
        Button cancelButton = findViewById(R.id.btnCancel);

        if (deckId >= 0) {
            setupHeader("Sửa bộ từ", "Cập nhật thông tin cho bộ từ của bạn", true);
            fillDeckFields();
            saveButton.setText("Lưu thay đổi");
        } else {
            setupHeader("Tạo bộ từ mới", "Điền thông tin cho bộ từ của bạn", true);
        }

        saveButton.setOnClickListener(view -> saveDeck());
        cancelButton.setOnClickListener(view -> finish());
    }

    private void fillDeckFields() {
        Deck deck = databaseHelper.getDeckById(deckId);
        if (deck == null) {
            finish();
            return;
        }
        nameInput.setText(deck.getName());
        descriptionInput.setText(deck.getDescription());
    }

    private void saveDeck() {
        String name = nameInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();

        if (name.isEmpty()) {
            nameInput.setError("Vui lòng nhập tên bộ từ.");
            nameInput.requestFocus();
            return;
        }

        long currentUserId = sessionManager.getCurrentUserId();
        Deck deck = new Deck(currentUserId, name, description);
        if (deckId >= 0) {
            deck.setId(deckId);
            databaseHelper.updateDeck(deck);
            Toast.makeText(this, "Đã cập nhật bộ từ.", Toast.LENGTH_SHORT).show();
        } else {
            long newId = databaseHelper.insertDeck(deck);
            if (newId < 0) {
                Toast.makeText(this, "Chưa lưu được bộ từ. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Đã tạo bộ từ mới.", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
