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
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.example.easyvocab.BaseActivity;
import com.example.easyvocab.NavigationHelper;
import com.example.easyvocab.R;
import com.example.easyvocab.auth.SessionManager;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.model.Deck;

import java.util.List;
import java.util.Locale;

/**
 * Màn hình danh sách bộ từ vựng của tài khoản đang đăng nhập (Xem, tìm, thêm, sửa, xóa).
 */
public class DeckListActivity extends BaseActivity {
    public static final String EXTRA_DECK_ID = "deck_id";

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private LinearLayout deckList;
    private TextView emptyDecks;
    private EditText searchDecks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_deck_list);
        setupHeader("Bộ từ của tôi", "Chọn một bộ từ để xem và học", true);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        deckList = findViewById(R.id.llDeckList);
        emptyDecks = findViewById(R.id.tvEmptyDecks);
        searchDecks = findViewById(R.id.etSearchDecks);

        Button btnAddDeck = findViewById(R.id.btnAddDeck);
        btnAddDeck.setOnClickListener(view -> openDeckEditor(-1));

        searchDecks.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                loadDecks(text.toString());
            }

            @Override
            public void afterTextChanged(Editable text) {
            }
        });

        NavigationHelper.bind(this, "decks");
        loadDecks("");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (searchDecks != null) {
            loadDecks(searchDecks.getText().toString());
        }
    }

    private void loadDecks(String query) {
        deckList.removeAllViews();
        long currentUserId = sessionManager.getCurrentUserId();
        List<Deck> decks = databaseHelper.searchDecks(currentUserId, query);

        if (decks.isEmpty()) {
            emptyDecks.setVisibility(View.VISIBLE);
            emptyDecks.setText(query.trim().isEmpty()
                    ? "Bạn chưa có bộ từ nào.\nHãy bấm \"+ Thêm bộ từ\" để bắt đầu học."
                    : "Không tìm thấy bộ từ phù hợp.");
            return;
        }

        emptyDecks.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (Deck deck : decks) {
            View row = inflater.inflate(R.layout.item_deck, deckList, false);
            TextView emoji = row.findViewById(R.id.tvDeckEmoji);
            TextView name = row.findViewById(R.id.tvDeckName);
            TextView info = row.findViewById(R.id.tvDeckInfo);
            TextView status = row.findViewById(R.id.tvDeckStatus);

            int wordCount = databaseHelper.getFlashcardCountForDeck(deck.getId());
            int learnedCount = databaseHelper.getLearnedFlashcardCountForDeck(deck.getId());

            emoji.setText(getDeckEmoji(deck.getName()));
            name.setText(deck.getName());
            info.setText(wordCount + " từ vựng · " + learnedCount + " đã học");

            if (wordCount == 0) {
                setStatusChip(status, "Mới tạo", R.color.lavender_light, R.color.primary_blue);
            } else if (learnedCount == wordCount) {
                setStatusChip(status, "Đã học", R.color.green_soft, R.color.green_text);
            } else if (learnedCount > 0) {
                setStatusChip(status, "Đang học", R.color.green_soft, R.color.green_text);
            } else {
                setStatusChip(status, "Ôn tập", R.color.orange_soft, R.color.orange_text);
            }

            row.setOnClickListener(view -> openDeckDetail(deck.getId()));
            row.findViewById(R.id.btnEditDeckRow)
                    .setOnClickListener(view -> openDeckEditor(deck.getId()));
            row.findViewById(R.id.btnDeleteDeckRow)
                    .setOnClickListener(view -> confirmDeleteDeck(deck));

            deckList.addView(row);
        }
    }

    private void setStatusChip(TextView view, String text, int backgroundColor, int textColor) {
        view.setText(text);
        view.setBackgroundResource(R.drawable.bg_chip);
        view.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, backgroundColor)));
        view.setTextColor(ContextCompat.getColor(this, textColor));
    }

    private String getDeckEmoji(String name) {
        String lowerName = name.toLowerCase(Locale.ROOT);
        if (lowerName.contains("giao tiếp")) return "🌱";
        if (lowerName.contains("học tập") || lowerName.contains("toeic") || lowerName.contains("ielts")) {
            return "🎓";
        }
        if (lowerName.contains("du lịch") || lowerName.contains("travel")) return "✈️";
        return "📚";
    }

    private void openDeckDetail(long deckId) {
        Intent intent = new Intent(this, DeckDetailActivity.class);
        intent.putExtra(EXTRA_DECK_ID, deckId);
        startActivity(intent);
    }

    private void openDeckEditor(long deckId) {
        Intent intent = new Intent(this, AddEditDeckActivity.class);
        if (deckId >= 0) {
            intent.putExtra(EXTRA_DECK_ID, deckId);
        }
        startActivity(intent);
    }

    private void confirmDeleteDeck(Deck deck) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa bộ từ?")
                .setMessage("Bộ từ \"" + deck.getName() + "\" cùng các từ vựng và lịch sử kiểm tra liên quan sẽ bị xóa.")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    databaseHelper.deleteDeck(deck.getId());
                    Toast.makeText(this, "Đã xóa bộ từ.", Toast.LENGTH_SHORT).show();
                    loadDecks(searchDecks.getText().toString());
                })
                .show();
    }
}
