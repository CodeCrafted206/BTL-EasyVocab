package com.example.easyvocab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.easyvocab.auth.LoginActivity;
import com.example.easyvocab.auth.SessionManager;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.deck.DeckDetailActivity;
import com.example.easyvocab.deck.DeckListActivity;
import com.example.easyvocab.flashcard.FlashcardActivity;
import com.example.easyvocab.model.Deck;

import java.util.List;

/**
 * Màn hình Trang chủ của ứng dụng EasyVocab.
 */
public class MainActivity extends BaseActivity {
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private TextView tvGreeting;
    private TextView tvHomeProgress;
    private TextView tvHomeGoalHint;
    private TextView tvSummaryDecksAndWords;
    private TextView tvLearnedWords;
    private ProgressBar progressHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        showScreen(R.layout.activity_main);
        databaseHelper = new DatabaseHelper(this);

        tvGreeting = findViewById(R.id.tvGreeting);
        tvHomeProgress = findViewById(R.id.tvHomeProgress);
        tvHomeGoalHint = findViewById(R.id.tvHomeGoalHint);
        tvSummaryDecksAndWords = findViewById(R.id.tvSummaryDecksAndWords);
        tvLearnedWords = findViewById(R.id.tvLearnedWords);
        progressHome = findViewById(R.id.progressHome);

        Button btnOpenDecks = findViewById(R.id.btnOpenDecks);
        Button btnStartFlashcards = findViewById(R.id.btnStartFlashcards);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnOpenDecks.setOnClickListener(view -> openDeckList());
        btnStartFlashcards.setOnClickListener(view -> openSmartStudy());
        if (btnLogout != null) {
            btnLogout.setOnClickListener(view -> confirmLogout());
        }

        NavigationHelper.bind(this, "home");
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        if (databaseHelper == null || sessionManager == null) return;

        long currentUserId = sessionManager.getCurrentUserId();
        String username = sessionManager.getCurrentUsername();
        if (username != null && !username.trim().isEmpty()) {
            tvGreeting.setText("Xin chào, " + username + "! 👋");
        } else {
            tvGreeting.setText("Xin chào! 👋");
        }

        int totalDecks = databaseHelper.getDeckCount(currentUserId);
        int totalWords = databaseHelper.getFlashcardCount(currentUserId);
        int learnedWords = databaseHelper.getLearnedFlashcardCount(currentUserId);
        int remainingWords = Math.max(0, totalWords - learnedWords);
        int percent = totalWords == 0 ? 0 : (learnedWords * 100 / totalWords);

        progressHome.setProgress(percent);
        tvHomeProgress.setText(learnedWords + " / " + totalWords + " từ đã học");

        if (totalWords == 0) {
            tvHomeGoalHint.setText("Tạo bộ từ đầu tiên để bắt đầu nhé!");
        } else if (remainingWords == 0) {
            tvHomeGoalHint.setText("Tuyệt vời! Bạn đã học xong tất cả từ!");
        } else {
            tvHomeGoalHint.setText("Còn " + remainingWords + " từ nữa là hoàn thành");
        }

        tvSummaryDecksAndWords.setText("📖  " + totalDecks + " bộ từ  ·  " + totalWords + " từ");
        tvLearnedWords.setText("✓  " + learnedWords + " đã thuộc");
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất khỏi ứng dụng không?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> handleLogout())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void handleLogout() {
        sessionManager.logout();
        refreshDashboard();
        Toast.makeText(this, "Đã đăng xuất thành công.", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void openDeckList() {
        startActivity(new Intent(this, DeckListActivity.class));
    }

    private void openSmartStudy() {
        long currentUserId = sessionManager.getCurrentUserId();
        List<Deck> decksList = databaseHelper.getAllDecks(currentUserId);

        if (decksList.isEmpty()) {
            Toast.makeText(this, "Bạn chưa có bộ từ nào. Hãy tạo bộ từ mới nhé!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, DeckListActivity.class));
        } else if (decksList.size() == 1) {
            long singleDeckId = decksList.get(0).getId();
            if (databaseHelper.getFlashcardCountForDeck(singleDeckId) > 0) {
                Intent intent = new Intent(this, FlashcardActivity.class);
                intent.putExtra(DeckListActivity.EXTRA_DECK_ID, singleDeckId);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Bộ từ chưa có từ vựng để học. Hãy thêm từ vựng mới nhé!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, DeckDetailActivity.class);
                intent.putExtra(DeckListActivity.EXTRA_DECK_ID, singleDeckId);
                startActivity(intent);
            }
        } else {
            Toast.makeText(this, "Hãy chọn bộ từ bạn muốn học nhé!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, DeckListActivity.class));
        }
    }
}
