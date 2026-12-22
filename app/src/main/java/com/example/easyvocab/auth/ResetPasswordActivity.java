package com.example.easyvocab.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.easyvocab.BaseActivity;
import com.example.easyvocab.R;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.model.User;
import com.google.android.material.textfield.TextInputLayout;

public class ResetPasswordActivity extends BaseActivity {
    private static final String KEY_SUBMITTING = "submitting";
    private TextInputLayout tilUsername, tilFavoriteNumber, tilPassword, tilConfirmPassword;
    private EditText username, favoriteNumber, password, confirmation;
    private Button saveButton;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        showScreen(R.layout.activity_reset_password);
        databaseHelper = new DatabaseHelper(this);

        tilUsername = findViewById(R.id.tilResetUsername);
        tilFavoriteNumber = findViewById(R.id.tilResetFavoriteNumber);
        tilPassword = findViewById(R.id.tilResetPassword);
        tilConfirmPassword = findViewById(R.id.tilResetConfirmPassword);

        username = findViewById(R.id.etResetUsername);
        favoriteNumber = findViewById(R.id.etResetFavoriteNumber);
        password = findViewById(R.id.etResetPassword);
        confirmation = findViewById(R.id.etResetConfirmPassword);
        saveButton = findViewById(R.id.btnResetPassword);

        if (state != null && saveButton != null) {
            saveButton.setEnabled(!state.getBoolean(KEY_SUBMITTING, false));
        }
        if (saveButton != null) {
            saveButton.setOnClickListener(view -> resetPassword());
        }
        if (findViewById(R.id.tvBackToLogin) != null) {
            findViewById(R.id.tvBackToLogin).setOnClickListener(view -> finish());
        }
    }

    private void resetPassword() {
        String usernameText = username.getText().toString().trim();
        String favoriteText = favoriteNumber.getText().toString().trim();
        String passwordText = password.getText().toString();
        String confirmationText = confirmation.getText().toString();

        clearErrors();

        // Sử dụng ResetPasswordValidator để kiểm tra tính hợp lệ của dữ liệu đầu vào
        String validationError = ResetPasswordValidator.validate(usernameText, favoriteText, passwordText, confirmationText);
        if (validationError != null) {
            if (usernameText.isEmpty()) {
                setError(tilUsername, username, validationError);
            } else if (favoriteText.isEmpty() || !favoriteText.matches("\\d{4,}")) {
                setError(tilFavoriteNumber, favoriteNumber, validationError);
            } else if (passwordText.trim().isEmpty() || passwordText.length() < 6) {
                setError(tilPassword, password, validationError);
            } else {
                setError(tilConfirmPassword, confirmation, validationError);
            }
            return;
        }

        saveButton.setEnabled(false);
        User user = databaseHelper.getUserByUsername(usernameText);
        if (user == null) {
            saveButton.setEnabled(true);
            Toast.makeText(this, "Thông tin xác minh không đúng", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tự động mở khóa nếu đã hết 15 phút khóa khôi phục
        if (user.getRecoveryLockedUntil() > 0) {
            if (System.currentTimeMillis() >= user.getRecoveryLockedUntil()) {
                databaseHelper.resetRecoveryAttempts(user.getId());
                user.setFailedRecoveryAttempts(0);
                user.setRecoveryLockedUntil(0);
            } else {
                showRecoveryError(user);
                return;
            }
        }

        if (!favoriteText.equals(user.getFavoriteNumber())) {
            int attempts = databaseHelper.increaseRecoveryFailure(user.getId());
            if (attempts >= DatabaseHelper.MAX_RECOVERY_ATTEMPTS) {
                long minutes = (DatabaseHelper.RECOVERY_LOCK_DURATION_MS / 60000L);
                Toast.makeText(this, "Bạn đã bị khóa khôi phục trong " + minutes + " phút do nhập sai 5 lần.",
                        Toast.LENGTH_LONG).show();
            } else {
                int remaining = DatabaseHelper.MAX_RECOVERY_ATTEMPTS - attempts;
                Toast.makeText(this, "Con số yêu thích không đúng. Bạn còn " + remaining + "/5 lần thử.",
                        Toast.LENGTH_SHORT).show();
            }
            saveButton.setEnabled(true);
            return;
        }

        String salt = PasswordUtils.generateSalt();
        String hash = PasswordUtils.hashPassword(passwordText, salt);
        if (databaseHelper.updatePasswordAndResetRecovery(user.getId(), hash, salt)) {
            Toast.makeText(this, "Đặt lại mật khẩu thành công.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        } else {
            saveButton.setEnabled(true);
            Toast.makeText(this, "Không thể lưu mật khẩu, vui lòng thử lại.", Toast.LENGTH_SHORT).show();
        }
    }

    private void setError(TextInputLayout til, EditText et, String message) {
        if (til != null) {
            til.setError(message);
        } else if (et != null) {
            et.setError(message);
        }
        if (et != null) {
            et.requestFocus();
        }
    }

    private void clearErrors() {
        if (tilUsername != null) tilUsername.setError(null);
        if (tilFavoriteNumber != null) tilFavoriteNumber.setError(null);
        if (tilPassword != null) tilPassword.setError(null);
        if (tilConfirmPassword != null) tilConfirmPassword.setError(null);
        username.setError(null);
        favoriteNumber.setError(null);
        password.setError(null);
        confirmation.setError(null);
    }

    private void showRecoveryError(User user) {
        saveButton.setEnabled(true);
        if (user != null && user.getRecoveryLockedUntil() > System.currentTimeMillis()) {
            long remaining = user.getRecoveryLockedUntil() - System.currentTimeMillis();
            long minutes = Math.max(1, (remaining + 59999L) / 60000L);
            Toast.makeText(this, "Tài khoản đang bị khóa khôi phục. Vui lòng thử lại sau " + minutes + " phút.", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Thông tin xác minh không đúng", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        if (saveButton != null) {
            state.putBoolean(KEY_SUBMITTING, !saveButton.isEnabled());
        }
        super.onSaveInstanceState(state);
    }
}
