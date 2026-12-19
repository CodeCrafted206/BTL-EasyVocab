package com.example.easyvocab.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import com.example.easyvocab.BaseActivity;
import com.example.easyvocab.MainActivity;
import com.example.easyvocab.NavigationHelper;
import com.example.easyvocab.R;
import com.example.easyvocab.deck.DeckDetailActivity;
import com.example.easyvocab.deck.DeckListActivity;

public class ResultActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); showScreen(R.layout.activity_result);
        setupHeader("Kết quả", "Hoàn thành bài kiểm tra", true); NavigationHelper.bind(this, "study");
        int correct = getIntent().getIntExtra(QuizActivity.EXTRA_CORRECT, 0);
        int total = getIntent().getIntExtra(QuizActivity.EXTRA_TOTAL, 0);
        double score = getIntent().getDoubleExtra(QuizActivity.EXTRA_SCORE, 0);
        ((TextView) findViewById(R.id.tvResult)).setText("Đúng: " + correct + "\nSai: " + (total - correct) + "\nĐiểm: " + score);
        findViewById(R.id.btnRetry).setOnClickListener(view -> { Intent intent = new Intent(this, QuizActivity.class); intent.putExtra(DeckListActivity.EXTRA_DECK_ID, getIntent().getLongExtra(QuizActivity.EXTRA_DECK_ID, -1)); startActivity(intent); finish(); });
        findViewById(R.id.btnDeck).setOnClickListener(view -> { Intent intent = new Intent(this, DeckDetailActivity.class); intent.putExtra(DeckListActivity.EXTRA_DECK_ID, getIntent().getLongExtra(QuizActivity.EXTRA_DECK_ID, -1)); startActivity(intent); finish(); });
        findViewById(R.id.btnHome).setOnClickListener(view -> { startActivity(new Intent(this, MainActivity.class)); finish(); });
    }
}
