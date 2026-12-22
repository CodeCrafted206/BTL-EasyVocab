package com.example.easyvocab.quiz;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.example.easyvocab.BaseActivity;
import com.example.easyvocab.NavigationHelper;
import com.example.easyvocab.R;
import com.example.easyvocab.auth.SessionManager;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.model.Deck;
import com.example.easyvocab.model.StudySession;
import com.google.android.material.card.MaterialCardView;
import java.util.List;
import java.util.Locale;

public class StatisticsActivity extends BaseActivity {
    private DatabaseHelper db;
    private SessionManager sm;
    private TextView total;
    private TextView completion;
    private TextView quiz;
    private TextView tvQuizCount;
    private TextView tvQuizHigh;
    private TextView tvQuizAverage;
    private LinearLayout decks;
    private LinearLayout history;
    private TextView emptyDecks;
    private TextView emptyHistory;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        showScreen(R.layout.activity_statistics);
        setupHeader("Thống kê học tập", "Theo dõi quá trình học tập", true);
        NavigationHelper.bind(this, "stats");

        db = new DatabaseHelper(this);
        sm = new SessionManager(this);

        total = findViewById(R.id.tvStatisticsTotal);
        completion = findViewById(R.id.tvStatisticsCompletion);
        quiz = findViewById(R.id.tvStatisticsQuizSummary);
        tvQuizCount = findViewById(R.id.tvQuizCount);
        tvQuizHigh = findViewById(R.id.tvQuizHigh);
        tvQuizAverage = findViewById(R.id.tvQuizAverage);

        decks = findViewById(R.id.llStatisticsDecks);
        history = findViewById(R.id.llStatisticsHistory);
        emptyDecks = findViewById(R.id.tvStatisticsDecksEmpty);
        emptyHistory = findViewById(R.id.tvStatisticsHistoryEmpty);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) load();
    }

    private void load() {
        long user = sm.getCurrentUserId();
        int all = db.getFlashcardCount(user);
        int learned = db.getLearnedFlashcardCount(user);
        int percent = all == 0 ? 0 : learned * 100 / all;

        if (total != null) total.setText(all + " từ");
        if (completion != null) completion.setText(percent + "% hoàn thành");

        ProgressBar progressTotal = findViewById(R.id.progressStatisticsTotal);
        if (progressTotal != null) progressTotal.setProgress(percent);

        metric(R.id.metricLearned, learned, "✓ Đã học", R.color.green_soft, R.color.green_text);
        metric(R.id.metricUnlearned, all - learned, "○ Chưa học", R.color.orange_soft, R.color.orange_text);
        metric(R.id.metricFavorite, db.getFavoriteFlashcardCount(user), "♥ Yêu thích", R.color.favorite_soft, R.color.favorite_text);

        loadQuiz(user);
        loadDecks(user);
        loadHistory(user);
    }

    private void metric(int id, int value, String label, int bgRes, int textRes) {
        View view = findViewById(id);
        if (view == null) return;

        if (view instanceof MaterialCardView) {
            ((MaterialCardView) view).setCardBackgroundColor(getColor(bgRes));
        }

        TextView tvValue = view.findViewById(R.id.tvMetricValue);
        TextView tvLabel = view.findViewById(R.id.tvMetricLabel);

        if (tvValue != null) {
            tvValue.setText(String.valueOf(value));
            tvValue.setTextColor(getColor(textRes));
        }
        if (tvLabel != null) {
            tvLabel.setText(label);
            tvLabel.setTextColor(getColor(textRes));
        }
    }

    private void loadQuiz(long user) {
        List<StudySession> sessions = db.getStudySessions(user);
        if (sessions.isEmpty()) {
            if (tvQuizCount != null) tvQuizCount.setText("0");
            if (tvQuizHigh != null) tvQuizHigh.setText("0.0");
            if (tvQuizAverage != null) tvQuizAverage.setText("0.0");
            if (quiz != null) quiz.setText("Chưa có bài kiểm tra nào.");
            return;
        }

        double sum = 0;
        double high = 0;
        for (StudySession session : sessions) {
            sum += session.getScore();
            high = Math.max(high, session.getScore());
        }
        double avg = sum / sessions.size();

        if (tvQuizCount != null) tvQuizCount.setText(String.valueOf(sessions.size()));
        if (tvQuizHigh != null) tvQuizHigh.setText(String.format(Locale.US, "%.1f", high));
        if (tvQuizAverage != null) tvQuizAverage.setText(String.format(Locale.US, "%.1f", avg));

        if (quiz != null) {
            quiz.setText(String.format(Locale.US, "Số bài đã làm: %d | Điểm TB: %.1f | Cao nhất: %.1f", sessions.size(), avg, high));
        }
    }

    private void loadDecks(long user) {
        if (decks == null) return;
        decks.removeAllViews();
        List<Deck> items = db.getAllDecks(user);

        if (emptyDecks != null) {
            emptyDecks.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Deck deck : items) {
            View row = inflater.inflate(R.layout.item_statistics_deck, decks, false);
            int all = db.getFlashcardCountForDeck(deck.getId());
            int learned = db.getLearnedFlashcardCountForDeck(deck.getId());
            int percent = all == 0 ? 0 : learned * 100 / all;

            TextView tvName = row.findViewById(R.id.tvStatisticsDeckName);
            TextView tvCount = row.findViewById(R.id.tvStatisticsDeckCount);
            ProgressBar progress = row.findViewById(R.id.progressStatisticsDeck);

            if (tvName != null) tvName.setText(deck.getName());
            if (tvCount != null) tvCount.setText(learned + "/" + all + " (" + percent + "%)");
            if (progress != null) progress.setProgress(percent);

            decks.addView(row);
        }
    }

    private void loadHistory(long user) {
        if (history == null) return;
        history.removeAllViews();
        List<StudySession> items = db.getStudySessions(user);

        if (emptyHistory != null) {
            emptyHistory.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < Math.min(10, items.size()); i++) {
            StudySession session = items.get(i);
            View row = inflater.inflate(R.layout.item_statistics_history, history, false);

            String name = db.getDeckNameForUser(session.getDeckId(), user);
            if (name == null) name = "Bộ từ không còn tồn tại";

            TextView tvDeck = row.findViewById(R.id.tvStatisticsHistoryDeck);
            TextView tvResult = row.findViewById(R.id.tvStatisticsHistoryResult);
            TextView tvBadge = row.findViewById(R.id.tvStatisticsHistoryBadge);

            if (tvDeck != null) tvDeck.setText(name);
            if (tvResult != null) {
                String date = session.getCreatedAt() != null ? session.getCreatedAt() : "";
                tvResult.setText(String.format(Locale.US, "%d/%d đúng  ·  %s", session.getCorrectAnswers(), session.getTotalQuestions(), date));
            }

            if (tvBadge != null) {
                double score = session.getScore();
                tvBadge.setText(String.format(Locale.US, "%.1f đ", score));

                // Đổi màu chip linh hoạt sinh động dựa trên điểm số
                if (score >= 8.0) {
                    tvBadge.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.green_soft)));
                    tvBadge.setTextColor(getColor(R.color.green_text));
                } else if (score >= 5.0) {
                    tvBadge.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.lavender_light)));
                    tvBadge.setTextColor(getColor(R.color.primary_blue));
                } else {
                    tvBadge.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.favorite_soft)));
                    tvBadge.setTextColor(getColor(R.color.favorite_text));
                }
            }

            history.addView(row);
        }
    }
}
