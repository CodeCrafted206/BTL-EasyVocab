package com.example.easyvocab.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.easyvocab.R;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.model.User;

public class ResetPasswordActivity extends AppCompatActivity {
    private static final String KEY_SUBMITTING = "submitting";
    private EditText username;
    private EditText favoriteNumber;
    private EditText password;
    private EditText confirmation;
    private Button saveButton;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_reset_password);
        databaseHelper = new DatabaseHelper(this);
        username = findViewById(R.id.etResetUsername);
        favoriteNumber = findViewById(R.id.etResetFavoriteNumber);
        password = findViewById(R.id.etResetPassword);
        confirmation = findViewById(R.id.etResetConfirmPassword);
        saveButton = findViewById(R.id.btnResetPassword);
        if (state != null) {
            saveButton.setEnabled(!state.getBoolean(KEY_SUBMITTING, false));
        }
        saveButton.setOnClickListener(view -> resetPassword());
        findViewById(R.id.tvBackToLogin).setOnClickListener(view -> finish());
    }

    private void resetPassword() {
        String usernameText = username.getText().toString().trim();
        String favoriteText = favoriteNumber.getText().toString().trim();
        String passwordText = password.getText().toString();
        String confirmationText = confirmation.getText().toString();
        String validationError = ResetPasswordValidator.validate(
                usernameText, favoriteText, passwordText, confirmationText);
        if (validationError != null) {
            password.setError(validationError);
            return;
        }
        saveButton.setEnabled(false);
        User user = databaseHelper.getUserByUsername(usernameText);
        if (user == null || System.currentTimeMillis() < user.getRecoveryLockedUntil()) {
            showRecoveryError(user);
            return;
        }
        if (!favoriteText.equals(user.getFavoriteNumber())) {
            int attempts = databaseHelper.increaseRecoveryFailure(user.getId());
            if (attempts >= DatabaseHelper.MAX_RECOVERY_ATTEMPTS) {
                long minutes = (DatabaseHelper.RECOVERY_LOCK_DURATION_MS / 60000L);
                Toast.makeText(this, "Bạn đã bị khóa khôi phục trong " + minutes + " phút.",
                        Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Thông tin xác minh không đúng", Toast.LENGTH_SHORT).show();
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

    private void showRecoveryError(User user) {
        saveButton.setEnabled(true);
        if (user != null && user.getRecoveryLockedUntil() > System.currentTimeMillis()) {
            long remaining = user.getRecoveryLockedUntil() - System.currentTimeMillis();
            long minutes = Math.max(1, (remaining + 59999L) / 60000L);
            Toast.makeText(this, "Vui lòng thử lại sau " + minutes + " phút.", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Thông tin xác minh không đúng", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putBoolean(KEY_SUBMITTING, !saveButton.isEnabled());
        super.onSaveInstanceState(state);
    }
}
