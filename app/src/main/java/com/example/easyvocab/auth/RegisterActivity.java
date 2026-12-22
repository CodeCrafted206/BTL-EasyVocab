package com.example.easyvocab.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.easyvocab.BaseActivity;
import com.example.easyvocab.R;
import com.example.easyvocab.database.DatabaseHelper;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends BaseActivity {
    private TextInputLayout tilUsername, tilPassword, tilConfirmPassword, tilAge, tilFavoriteNumber;
    private EditText etUsername, etPassword, etConfirmPassword, etAge, etFavoriteNumber;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_register);
        databaseHelper = new DatabaseHelper(this);

        tilUsername = findViewById(R.id.tilRegisterUsername);
        tilPassword = findViewById(R.id.tilRegisterPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        tilAge = findViewById(R.id.tilAge);
        tilFavoriteNumber = findViewById(R.id.tilFavoriteNumber);

        etUsername = findViewById(R.id.etRegisterUsername);
        etPassword = findViewById(R.id.etRegisterPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etAge = findViewById(R.id.etAge);
        etFavoriteNumber = findViewById(R.id.etFavoriteNumber);

        findViewById(R.id.btnRegister).setOnClickListener(view -> register());
        TextView tvBackLogin = findViewById(R.id.tvBackLogin);
        if (tvBackLogin != null) {
            tvBackLogin.setOnClickListener(view -> finish());
        }
    }

    private void register() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();
        String ageText = etAge.getText().toString().trim();
        String favoriteNumber = etFavoriteNumber.getText().toString().trim();

        clearErrors();
        if (username.length() < 3) {
            setError(tilUsername, etUsername, "Tên đăng nhập cần ít nhất 3 ký tự");
            return;
        }
        if (password.length() < 6) {
            setError(tilPassword, etPassword, "Mật khẩu cần ít nhất 6 ký tự");
            return;
        }
        if (!password.equals(confirmPassword)) {
            setError(tilConfirmPassword, etConfirmPassword, "Mật khẩu nhập lại chưa khớp");
            return;
        }
        if (ageText.isEmpty()) {
            setError(tilAge, etAge, "Vui lòng nhập tuổi");
            return;
        }
        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException exception) {
            setError(tilAge, etAge, "Tuổi không hợp lệ");
            return;
        }
        if (age < 1 || age > 150) {
            setError(tilAge, etAge, "Tuổi phải từ 1 đến 150");
            return;
        }
        if (favoriteNumber.isEmpty()) {
            setError(tilFavoriteNumber, etFavoriteNumber, "Vui lòng nhập con số yêu thích");
            return;
        }
        if (!favoriteNumber.matches("\\d{4,}")) {
            setError(tilFavoriteNumber, etFavoriteNumber, "Con số yêu thích phải gồm ít nhất 4 chữ số");
            return;
        }
        if (databaseHelper.isUsernameExists(username)) {
            setError(tilUsername, etUsername, "Tên đăng nhập đã tồn tại");
            return;
        }

        String salt = PasswordUtils.generateSalt();
        String hash = PasswordUtils.hashPassword(password, salt);
        long userId = databaseHelper.insertUser(username, age, hash, salt, favoriteNumber);
        if (userId == -1) {
            Toast.makeText(this, "Không thể tạo tài khoản, vui lòng thử lại.", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Đăng ký thành công. Hãy đăng nhập nhé!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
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
        if (tilPassword != null) tilPassword.setError(null);
        if (tilConfirmPassword != null) tilConfirmPassword.setError(null);
        if (tilAge != null) tilAge.setError(null);
        if (tilFavoriteNumber != null) tilFavoriteNumber.setError(null);
        etUsername.setError(null);
        etPassword.setError(null);
        etConfirmPassword.setError(null);
        etAge.setError(null);
        etFavoriteNumber.setError(null);
    }
}
