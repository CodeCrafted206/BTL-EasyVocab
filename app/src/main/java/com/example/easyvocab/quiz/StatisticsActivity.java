package com.example.easyvocab.quiz;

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
import java.util.List;
import java.util.Locale;

public class StatisticsActivity extends BaseActivity {
    private DatabaseHelper db;
    private SessionManager sm;
    private TextView total;
    private TextView completion;
    private TextView quiz;
    private LinearLayout decks;
    private LinearLayout history;
    private TextView emptyDecks;
    private TextView emptyHistory;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        showScreen(R.layout.activity_statistics);
        setupHeader("Thống kê", "Theo dõi tiến độ học tập", true);
        NavigationHelper.bind(this, "stats");
        db = new DatabaseHelper(this);
        sm = new SessionManager(this);
        total = findViewById(R.id.tvStatisticsTotal);
        completion = findViewById(R.id.tvStatisticsCompletion);
        quiz = findViewById(R.id.tvStatisticsQuizSummary);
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
        total.setText(all + " từ");
        completion.setText(percent + "% hoàn thành · " + learned + "/" + all + " đã học");
        ((ProgressBar) findViewById(R.id.progressStatisticsTotal)).setProgress(percent);
        metric(R.id.metricLearned, learned, "Đã học");
        metric(R.id.metricUnlearned, all - learned, "Chưa học");
        metric(R.id.metricFavorite, db.getFavoriteFlashcardCount(user), "Yêu thích");
        loadQuiz(user);
        loadDecks(user);
        loadHistory(user);
    }

    private void metric(int id, int value, String label) {
        View view = findViewById(id);
        ((TextView) view.findViewById(R.id.tvMetricValue)).setText(String.valueOf(value));
        ((TextView) view.findViewById(R.id.tvMetricLabel)).setText(label);
    }

    private void loadQuiz(long user) {
        List<StudySession> sessions = db.getStudySessions(user);
        if (sessions.isEmpty()) {
            quiz.setText("Chưa có bài kiểm tra nào.");
            return;
        }
        double sum = 0;
        double high = 0;
        for (StudySession session : sessions) {
            sum += session.getScore();
            high = Math.max(high, session.getScore());
        }
        quiz.setText(String.format(Locale.getDefault(), "Số bài đã làm: %d\nĐiểm trung bình: %.1f\nĐiểm cao nhất: %.1f", sessions.size(), sum / sessions.size(), high));
    }

    private void loadDecks(long user) {
        decks.removeAllViews();
        List<Deck> items = db.getAllDecks(user);
        emptyDecks.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Deck deck : items) {
            View row = inflater.inflate(R.layout.item_statistics_deck, decks, false);
            int all = db.getFlashcardCountForDeck(deck.getId());
            int learned = db.getLearnedFlashcardCountForDeck(deck.getId());
            int percent = all == 0 ? 0 : learned * 100 / all;
            ((TextView) row.findViewById(R.id.tvStatisticsDeckName)).setText(deck.getName());
            ((TextView) row.findViewById(R.id.tvStatisticsDeckCount)).setText(learned + "/" + all + " đã học");
            ((ProgressBar) row.findViewById(R.id.progressStatisticsDeck)).setProgress(percent);
            decks.addView(row);
        }
    }

    private void loadHistory(long user) {
        history.removeAllViews();
        List<StudySession> items = db.getStudySessions(user);
        emptyHistory.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < Math.min(10, items.size()); i++) {
            StudySession session = items.get(i);
            View row = inflater.inflate(R.layout.item_statistics_history, history, false);
            String name = db.getDeckNameForUser(session.getDeckId(), user);
            if (name == null) name = "Bộ từ không còn tồn tại";
            ((TextView) row.findViewById(R.id.tvStatisticsHistoryDeck)).setText(name);
            ((TextView) row.findViewById(R.id.tvStatisticsHistoryResult)).setText(String.format(Locale.getDefault(), "%d/%d đúng · %.1f điểm · %s", session.getCorrectAnswers(), session.getTotalQuestions(), session.getScore(), session.getCreatedAt()));
            history.addView(row);
        }
    }
}
