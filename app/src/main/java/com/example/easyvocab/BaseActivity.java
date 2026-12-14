package com.example.easyvocab;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Lớp cha dùng chung cho các màn hình để xử lý khoảng cách thanh trạng thái
 * và cài đặt tiêu đề trang gọn gàng.
 */
public class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
    }

    protected void showScreen(int layoutId) {
        setContentView(layoutId);

        View root = findViewById(R.id.screenRoot);
        if (root == null) return;

        View bottomNav = findViewById(R.id.bottomNavigation);

        int rootStart = root.getPaddingStart();
        int rootTop = root.getPaddingTop();
        int rootEnd = root.getPaddingEnd();
        int rootBottom = root.getPaddingBottom();

        int navStart = bottomNav != null ? bottomNav.getPaddingStart() : 0;
        int navTop = bottomNav != null ? bottomNav.getPaddingTop() : 0;
        int navEnd = bottomNav != null ? bottomNav.getPaddingEnd() : 0;
        int navBottom = bottomNav != null ? bottomNav.getPaddingBottom() : 0;

        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            if (bottomNav != null) {
                view.setPaddingRelative(
                        rootStart + systemBars.left,
                        rootTop + systemBars.top,
                        rootEnd + systemBars.right,
                        rootBottom);
                bottomNav.setPaddingRelative(
                        navStart,
                        navTop,
                        navEnd,
                        navBottom + systemBars.bottom);
            } else {
                view.setPaddingRelative(
                        rootStart + systemBars.left,
                        rootTop + systemBars.top,
                        rootEnd + systemBars.right,
                        rootBottom + systemBars.bottom);
            }
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    protected void setupHeader(String titleText, String subtitleText, boolean showBackButton) {
        TextView tvTitle = findViewById(R.id.tvPageTitle);
        TextView tvSubtitle = findViewById(R.id.tvPageSubtitle);
        ImageButton btnBack = findViewById(R.id.btnBack);

        if (tvTitle != null) {
            tvTitle.setText(titleText);
        }
        if (tvSubtitle != null) {
            tvSubtitle.setText(subtitleText);
        }
        if (btnBack != null) {
            btnBack.setVisibility(showBackButton ? View.VISIBLE : View.GONE);
            if (showBackButton) {
                btnBack.setOnClickListener(view -> finish());
            }
        }
    }
}
