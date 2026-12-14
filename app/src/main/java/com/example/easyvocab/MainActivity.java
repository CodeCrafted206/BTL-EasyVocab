package com.example.easyvocab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.easyvocab.auth.SessionManager;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.deck.DeckListActivity;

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
        showScreen(R.layout.activity_main);
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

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
        btnStartFlashcards.setOnClickListener(view -> openDeckList());
        btnLogout.setOnClickListener(view -> handleLogout());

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

    private void handleLogout() {
        sessionManager.logout();
        refreshDashboard();
        Toast.makeText(this,
                "Đã đăng xuất. Khi ghép LoginActivity của Thành viên 2 sẽ quay về màn Đăng nhập.",
                Toast.LENGTH_SHORT).show();
        // TODO: Khi Thành viên 2 hoàn thành LoginActivity, bỏ comment 3 dòng dưới:
        // Intent intent = new Intent(this, com.example.easyvocab.auth.LoginActivity.class);
        // startActivity(intent);
        // finish();
    }

    private void openDeckList() {
        startActivity(new Intent(this, DeckListActivity.class));
    }
}
