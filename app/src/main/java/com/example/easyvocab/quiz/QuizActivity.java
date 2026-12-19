package com.example.easyvocab.quiz;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.example.easyvocab.BaseActivity;
import com.example.easyvocab.NavigationHelper;
import com.example.easyvocab.R;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.deck.DeckListActivity;
import com.example.easyvocab.model.Flashcard;
import com.example.easyvocab.model.StudySession;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizActivity extends BaseActivity {
    public static final String EXTRA_DECK_ID = "deckId";
    public static final String EXTRA_CORRECT = "correct";
    public static final String EXTRA_TOTAL = "total";
    public static final String EXTRA_SCORE = "score";
    private static final String ORDER = "question_order", CHOICES = "question_choices";
    private static final String POSITION = "position", CORRECT = "correct_count", SELECTED = "selected_choice";
    private DatabaseHelper db; private List<Flashcard> cards; private ArrayList<Integer> order; private ArrayList<String> choices;
    private Button[] buttons; private Button next; private TextView question, progress, feedback; private long deckId;
    private int position, correct, selected = -1; private boolean saved;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); showScreen(R.layout.activity_quiz); db = new DatabaseHelper(this);
        deckId = getIntent().getLongExtra(DeckListActivity.EXTRA_DECK_ID, -1); cards = db.getFlashcardsByDeck(deckId);
        if (deckId < 0 || cards.size() < 4) { Toast.makeText(this, "Cần ít nhất 4 từ để làm bài kiểm tra.", Toast.LENGTH_SHORT).show(); finish(); return; }
        question = findViewById(R.id.tvQuizQuestion); progress = findViewById(R.id.tvQuizProgress); feedback = findViewById(R.id.tvQuizFeedback); next = findViewById(R.id.btnNextQuestion);
        buttons = new Button[]{findViewById(R.id.btnAnswer1), findViewById(R.id.btnAnswer2), findViewById(R.id.btnAnswer3), findViewById(R.id.btnAnswer4)};
        setupHeader("Kiểm tra", "Chọn nghĩa đúng", true); NavigationHelper.bind(this, "study");
        if (state == null) createQuiz(); else restore(state);
        for (Button button : buttons) button.setOnClickListener(view -> answer((Button) view));
        next.setOnClickListener(view -> nextQuestion()); render();
    }
    private void createQuiz() { order = new ArrayList<>(); for (int i = 0; i < cards.size(); i++) order.add(i); Collections.shuffle(order); position = 0; correct = 0; selected = -1; buildChoices(); }
    private void restore(Bundle state) { order = state.getIntegerArrayList(ORDER); choices = state.getStringArrayList(CHOICES); position = state.getInt(POSITION); correct = state.getInt(CORRECT); selected = state.getInt(SELECTED, -1); if (order == null || choices == null) createQuiz(); }
    private void buildChoices() { Flashcard current = cards.get(order.get(position)); ArrayList<String> values = new ArrayList<>(); values.add(current.getVietnameseMeaning()); ArrayList<String> wrong = new ArrayList<>(); for (Flashcard card : cards) { String meaning = card.getVietnameseMeaning(); if (card != current && !meaning.equals(current.getVietnameseMeaning()) && !wrong.contains(meaning)) wrong.add(meaning); } Collections.shuffle(wrong); for (String value : wrong) { if (values.size() == 4) break; values.add(value); } Collections.shuffle(values); choices = values; }
    private void render() { Flashcard current = cards.get(order.get(position)); question.setText(current.getEnglishWord()); progress.setText("Câu " + (position + 1) + " / " + cards.size()); for (int i = 0; i < buttons.length; i++) { buttons[i].setBackgroundResource(R.drawable.bg_quiz_answer); buttons[i].setBackgroundTintList(null); buttons[i].setTextColor(getColor(R.color.text_primary)); buttons[i].setText(i < choices.size() ? choices.get(i) : ""); buttons[i].setEnabled(selected < 0 && i < choices.size()); buttons[i].setVisibility(i < choices.size() ? View.VISIBLE : View.GONE); } if (selected >= 0) colorAnswers(current); feedback.setText(selected < 0 ? "" : correctChoice(selected, current) ? "Chính xác!" : "Chưa đúng."); next.setText(position == cards.size() - 1 ? "Xem kết quả" : "Câu tiếp theo"); next.setEnabled(selected >= 0); }
    private void answer(Button button) { if (selected >= 0) return; selected = indexOf(button); if (correctChoice(selected, cards.get(order.get(position)))) correct++; render(); }
    private void colorAnswers(Flashcard current) { int right = choices.indexOf(current.getVietnameseMeaning()); for (int i = 0; i < choices.size(); i++) { if (i == right) tint(buttons[i], R.color.green_soft, R.color.green_text); else if (i == selected) tint(buttons[i], R.color.favorite_soft, R.color.favorite_text); } }
    private void tint(Button button, int background, int text) { button.setBackgroundTintList(ColorStateList.valueOf(getColor(background))); button.setTextColor(getColor(text)); }
    private boolean correctChoice(int index, Flashcard card) { return index >= 0 && index < choices.size() && choices.get(index).equals(card.getVietnameseMeaning()); }
    private int indexOf(Button button) { for (int i = 0; i < buttons.length; i++) if (buttons[i] == button) return i; return -1; }
    private void nextQuestion() { if (selected < 0) return; if (position == cards.size() - 1) { finishQuiz(); return; } position++; selected = -1; buildChoices(); render(); }
    private void finishQuiz() { if (saved) return; saved = true; double score = Math.round(correct * 10.0 / cards.size() * 10) / 10.0; db.insertStudySession(new StudySession(deckId, cards.size(), correct, score)); Intent intent = new Intent(this, ResultActivity.class); intent.putExtra(EXTRA_DECK_ID, deckId); intent.putExtra(EXTRA_CORRECT, correct); intent.putExtra(EXTRA_TOTAL, cards.size()); intent.putExtra(EXTRA_SCORE, score); startActivity(intent); finish(); }
    @Override protected void onSaveInstanceState(Bundle state) { super.onSaveInstanceState(state); state.putIntegerArrayList(ORDER, order); state.putStringArrayList(CHOICES, choices); state.putInt(POSITION, position); state.putInt(CORRECT, correct); state.putInt(SELECTED, selected); }
}
