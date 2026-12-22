package com.example.easyvocab.flashcard;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.easyvocab.BaseActivity;
import com.example.easyvocab.NavigationHelper;
import com.example.easyvocab.R;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.deck.DeckListActivity;
import com.example.easyvocab.model.Flashcard;

import java.util.List;

public class FlashcardActivity extends BaseActivity {
    private DatabaseHelper db;
    private List<Flashcard> cards;
    private int position;
    private boolean back;
    private boolean isFlipping;

    private TextView word;
    private TextView meaning;
    private TextView pronunciation;
    private TextView example;
    private TextView progress;
    private TextView status;
    private TextView sideLabel;
    private View divider;
    private View cardView;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        showScreen(R.layout.activity_flashcard);
        db = new DatabaseHelper(this);

        long id = getIntent().getLongExtra(DeckListActivity.EXTRA_DECK_ID, -1);
        cards = db.getFlashcardsByDeck(id);
        if (id < 0 || cards == null || cards.isEmpty()) {
            Toast.makeText(this, "Bộ từ chưa có từ vựng để học.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        position = state == null ? 0 : state.getInt("position", 0);
        position = Math.max(0, Math.min(position, cards.size() - 1));
        back = state != null && state.getBoolean("back", false);

        word = findViewById(R.id.tvFlashcardWord);
        meaning = findViewById(R.id.tvFlashcardMeaning);
        pronunciation = findViewById(R.id.tvFlashcardPronunciation);
        example = findViewById(R.id.tvFlashcardExample);
        progress = findViewById(R.id.tvFlashcardProgress);
        status = findViewById(R.id.tvFlashcardStatus);
        sideLabel = findViewById(R.id.tvFlashcardSide);
        divider = findViewById(R.id.dividerFlashcard);
        cardView = findViewById(R.id.cardFlashcard);

        setupHeader("Học Flashcard", "Ôn tập từ vựng", true);
        NavigationHelper.bind(this, "study");

        // Chạm thẻ để lật 3D như thật (có cờ khóa chống bấm quá nhanh)
        if (cardView != null) {
            cardView.setOnClickListener(v -> flipCard());
        }

        findViewById(R.id.btnPrevious).setOnClickListener(v -> {
            if (position > 0 && !isFlipping) {
                position--;
                back = false;
                resetCardRotation();
                render();
            }
        });

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            if (position < cards.size() - 1 && !isFlipping) {
                position++;
                back = false;
                resetCardRotation();
                render();
            }
        });

        findViewById(R.id.btnLearned).setOnClickListener(v -> {
            db.updateFlashcardLearned(cards.get(position).getId(), true);
            cards.get(position).setLearned(true);
            render();
        });

        findViewById(R.id.btnNotLearned).setOnClickListener(v -> {
            db.updateFlashcardLearned(cards.get(position).getId(), false);
            cards.get(position).setLearned(false);
            render();
        });

        render();
    }

    private void flipCard() {
        if (cardView == null || isFlipping) return;

        isFlipping = true;
        float scale = getResources().getDisplayMetrics().density;
        cardView.setCameraDistance(8000 * scale);

        cardView.animate()
                .rotationY(90f)
                .setDuration(150)
                .withEndAction(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    back = !back;
                    render();
                    cardView.setRotationY(-90f);
                    cardView.animate()
                            .rotationY(0f)
                            .setDuration(150)
                            .withEndAction(() -> isFlipping = false)
                            .start();
                })
                .start();
    }

    private void resetCardRotation() {
        isFlipping = false;
        if (cardView != null) {
            cardView.animate().cancel();
            cardView.setRotationY(0f);
        }
    }

    private void render() {
        Flashcard c = cards.get(position);
        word.setText(c.getEnglishWord());
        meaning.setText(c.getVietnameseMeaning());
        pronunciation.setText(c.getPronunciation());
        example.setText(c.getExample());

        // Đổi động nhãn đầu thẻ theo mặt: "ENGLISH" (mặt trước) / "TIẾNG VIỆT" (mặt sau)
        if (sideLabel != null) {
            sideLabel.setText(back ? "TIẾNG VIỆT" : "ENGLISH");
        }

        // Mặt trước: CHỈ HIỂN THỊ từ tiếng Anh theo Mục 2.3.
        // Các thông tin Nghĩa, Phiên âm, Ví dụ và vạch kẻ chỉ hiện khi ở MẶT SAU (back == true).
        pronunciation.setVisibility(back && notEmpty(c.getPronunciation()) ? View.VISIBLE : View.GONE);
        meaning.setVisibility(back ? View.VISIBLE : View.GONE);
        example.setVisibility(back && notEmpty(c.getExample()) ? View.VISIBLE : View.GONE);
        if (divider != null) {
            divider.setVisibility(back ? View.VISIBLE : View.GONE);
        }

        // Đổi động cả nội dung lẫn MÀU NỀN + MÀU CHỮ của Chip Trạng thái
        if (status != null) {
            status.setText(c.isLearned() ? "✓  Đã thuộc" : "○  Chưa thuộc");
            status.setTextColor(getColor(c.isLearned() ? R.color.green_text : R.color.orange_text));
            status.setBackgroundTintList(ColorStateList.valueOf(
                    getColor(c.isLearned() ? R.color.green_soft : R.color.orange_soft)
            ));
        }

        // Dòng gợi ý chạm đổi tương ứng theo mặt
        TextView hint = findViewById(R.id.tvFlashcardHint);
        if (hint != null) {
            hint.setText(back ? "Chạm vào thẻ để về mặt trước ↺" : "Chạm vào thẻ để xem mặt sau ↺");
        }

        if (progress != null) {
            progress.setText("Thẻ " + (position + 1) + " / " + cards.size());
        }

        findViewById(R.id.btnPrevious).setEnabled(position > 0);
        findViewById(R.id.btnNext).setEnabled(position < cards.size() - 1);
    }

    private boolean notEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("position", position);
        out.putBoolean("back", back);
    }
}
