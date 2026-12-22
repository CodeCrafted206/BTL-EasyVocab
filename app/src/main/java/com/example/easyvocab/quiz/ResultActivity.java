package com.example.easyvocab.quiz;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.TextView;
import com.example.easyvocab.BaseActivity;
import com.example.easyvocab.MainActivity;
import com.example.easyvocab.NavigationHelper;
import com.example.easyvocab.R;
import com.example.easyvocab.deck.DeckDetailActivity;
import com.example.easyvocab.deck.DeckListActivity;

import java.util.Locale;

public class ResultActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        showScreen(R.layout.activity_result);
        setupHeader("Hoàn thành bài kiểm tra!", "Bạn đã hoàn thành bài kiểm tra", true);
        NavigationHelper.bind(this, "study");

        int correct = getIntent().getIntExtra(QuizActivity.EXTRA_CORRECT, 0);
        int total = getIntent().getIntExtra(QuizActivity.EXTRA_TOTAL, 0);
        double score = getIntent().getDoubleExtra(QuizActivity.EXTRA_SCORE, 0);
        int wrong = total - correct;

        // Điểm số theo thang điểm 10 trùng khớp với Màn hình Thống kê
        TextView tvScore = findViewById(R.id.tvResultScore);
        if (tvScore != null) {
            tvScore.setText(String.format(Locale.getDefault(), "%.1f đ", score));
        }

        // Đổi màu chip đánh giá động linh hoạt theo điểm phần trăm
        TextView tvRating = findViewById(R.id.tvRatingBadge);
        if (tvRating != null) {
            double percent = total > 0 ? (correct * 100.0 / total) : 0;
            if (percent >= 80) {
                tvRating.setText("Rất tốt! 🎉");
                tvRating.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.green_soft)));
                tvRating.setTextColor(getColor(R.color.green_text));
            } else if (percent >= 50) {
                tvRating.setText("Khá tốt! 👍");
                tvRating.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.lavender_light)));
                tvRating.setTextColor(getColor(R.color.primary_blue));
            } else {
                tvRating.setText("Cố gắng hơn nhé! 💪");
                tvRating.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.favorite_soft)));
                tvRating.setTextColor(getColor(R.color.favorite_text));
            }
        }

        TextView tvResult = findViewById(R.id.tvResult);
        if (tvResult != null) {
            tvResult.setText(String.format(Locale.getDefault(), "Đúng %d/%d câu  ·  %d câu sai", correct, total, wrong));
        }

        TextView tvCorrectCount = findViewById(R.id.tvCorrectCount);
        if (tvCorrectCount != null) {
            tvCorrectCount.setText(correct + " / " + total + " câu");
        }

        TextView tvWrongCount = findViewById(R.id.tvWrongCount);
        if (tvWrongCount != null) {
            tvWrongCount.setText(wrong + " / " + total + " câu");
        }

        findViewById(R.id.btnRetry).setOnClickListener(view -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra(DeckListActivity.EXTRA_DECK_ID, getIntent().getLongExtra(QuizActivity.EXTRA_DECK_ID, -1));
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnDeck).setOnClickListener(view -> {
            Intent intent = new Intent(this, DeckDetailActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra(DeckListActivity.EXTRA_DECK_ID, getIntent().getLongExtra(QuizActivity.EXTRA_DECK_ID, -1));
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnHome).setOnClickListener(view -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}
