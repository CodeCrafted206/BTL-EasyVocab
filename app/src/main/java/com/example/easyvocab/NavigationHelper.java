package com.example.easyvocab;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.example.easyvocab.deck.DeckListActivity;
import com.example.easyvocab.quiz.StatisticsActivity;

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
                Intent intent = new Intent(activity, DeckListActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
            } else {
                Intent intent = new Intent(activity, StatisticsActivity.class);
                activity.startActivity(intent);
            }
        });
    }
}
