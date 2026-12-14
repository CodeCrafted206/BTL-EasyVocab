package com.example.easyvocab.auth;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Lưu trạng thái tài khoản đang đăng nhập bằng SharedPreferences (không lưu mật khẩu).
 */
public class SessionManager {
    private static final String PREF_NAME = "easyvocab_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveLoginSession(long userId, String username) {
        preferences.edit()
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_USERNAME, username == null ? "" : username.trim())
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .apply();
    }

    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false) && getCurrentUserId() > 0;
    }

    public long getCurrentUserId() {
        return preferences.getLong(KEY_USER_ID, 0);
    }

    public String getCurrentUsername() {
        return preferences.getString(KEY_USERNAME, "");
    }

    public void logout() {
        preferences.edit().clear().apply();
    }
}
