package com.example.easyvocab;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.example.easyvocab.auth.SessionManager;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.deck.DeckDetailActivity;
import com.example.easyvocab.deck.DeckListActivity;
import com.example.easyvocab.flashcard.FlashcardActivity;
import com.example.easyvocab.model.Deck;
import com.example.easyvocab.quiz.StatisticsActivity;

import java.util.List;

/**
 * Hỗ trợ gắn sự kiện và đổi màu cho thanh điều hướng phía dưới.
 */
public final class NavigationHelper {

    private NavigationHelper() {
    }

    public static void bind(Activity activity, String selectedTab) {
        View navigation = activity.findViewById(R.id.bottomNavigation);
        if (navigation == null) return;

        bindTab(activity, navigation, R.id.navHome, R.id.ivNavHome, R.id.tvNavHome,
                R.drawable.ic_home, "home", "Trang chủ", selectedTab);
        bindTab(activity, navigation, R.id.navDecks, R.id.ivNavDecks, R.id.tvNavDecks,
                R.drawable.ic_deck, "decks", "Bộ từ", selectedTab);
        bindTab(activity, navigation, R.id.navStudy, R.id.ivNavStudy, R.id.tvNavStudy,
                R.drawable.ic_study, "study", "Học", selectedTab);
        bindTab(activity, navigation, R.id.navStats, R.id.ivNavStats, R.id.tvNavStats,
                R.drawable.ic_stats, "stats", "Thống kê", selectedTab);
    }

    private static void bindTab(Activity activity, View navigation, int itemId,
                                int iconViewId, int labelViewId, int iconId,
                                String tabName, String label, String selectedTab) {
        View tab = navigation.findViewById(itemId);
        if (tab == null) return;

        boolean selected = tabName.equals(selectedTab);
        int colorId = selected ? R.color.primary_blue : R.color.text_secondary;
        int color = ContextCompat.getColor(activity, colorId);

        ImageView icon = tab.findViewById(iconViewId);
        TextView text = tab.findViewById(labelViewId);
        icon.setImageResource(iconId);
        icon.setColorFilter(color);
        text.setText(label);
        text.setTextColor(color);

        tab.setOnClickListener(view -> {
            if (selected) return;

            if ("home".equals(tabName)) {
                Intent intent = new Intent(activity, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
            } else if ("decks".equals(tabName)) {
                Intent intent = new Intent(activity, DeckListActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
            } else if ("study".equals(tabName)) {
                DatabaseHelper db = new DatabaseHelper(activity);
                SessionManager sm = new SessionManager(activity);
                long userId = sm.getCurrentUserId();
                List<Deck> decksList = db.getAllDecks(userId);

                if (decksList.isEmpty()) {
                    // Chưa có bộ từ nào -> Thông báo và đưa tới trang danh sách bộ từ để tạo
                    Toast.makeText(activity, "Bạn chưa có bộ từ nào. Hãy tạo bộ từ mới nhé!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(activity, DeckListActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    activity.startActivity(intent);
                } else if (decksList.size() == 1) {
                    long singleDeckId = decksList.get(0).getId();
                    // Kiểm tra xem bộ từ duy nhất có từ vựng chưa trước khi mở FlashcardActivity để tránh bị giật màn hình
                    if (db.getFlashcardCountForDeck(singleDeckId) > 0) {
                        Intent intent = new Intent(activity, FlashcardActivity.class);
                        intent.putExtra(DeckListActivity.EXTRA_DECK_ID, singleDeckId);
                        activity.startActivity(intent);
                    } else {
                        Toast.makeText(activity, "Bộ từ chưa có từ vựng để học. Hãy thêm từ vựng mới nhé!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(activity, DeckDetailActivity.class);
                        intent.putExtra(DeckListActivity.EXTRA_DECK_ID, singleDeckId);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        activity.startActivity(intent);
                    }
                } else {
                    // Có nhiều bộ từ -> Mở màn hình danh sách bộ từ kèm nhắc nhở chọn bộ từ cần học
                    Toast.makeText(activity, "Hãy chọn bộ từ bạn muốn học nhé!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(activity, DeckListActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    activity.startActivity(intent);
                }
            } else {
                Intent intent = new Intent(activity, StatisticsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
            }
        });
    }
}
