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

public class RegisterActivity extends AppCompatActivity {
    private EditText etUsername, etPassword, etConfirmPassword, etAge, etFavoriteNumber;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        databaseHelper = new DatabaseHelper(this);

        etUsername = findViewById(R.id.etRegisterUsername);
        etPassword = findViewById(R.id.etRegisterPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etAge = findViewById(R.id.etAge);
        etFavoriteNumber = findViewById(R.id.etFavoriteNumber);

        findViewById(R.id.btnRegister).setOnClickListener(view -> register());
        TextView tvBackLogin = findViewById(R.id.tvBackLogin);
        tvBackLogin.setOnClickListener(view -> finish());
    }

    private void register() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();
        String ageText = etAge.getText().toString().trim();
        String favoriteNumber = etFavoriteNumber.getText().toString().trim();

        clearErrors();
        if (username.length() < 3) {
            etUsername.setError("Tên đăng nhập cần ít nhất 3 ký tự");
            etUsername.requestFocus();
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Mật khẩu cần ít nhất 6 ký tự");
            etPassword.requestFocus();
            return;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Mật khẩu nhập lại chưa khớp");
            etConfirmPassword.requestFocus();
            return;
        }
        if (ageText.isEmpty()) {
            etAge.setError("Vui lòng nhập tuổi");
            etAge.requestFocus();
            return;
        }
        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException exception) {
            etAge.setError("Tuổi không hợp lệ");
            etAge.requestFocus();
            return;
        }
        if (age < 1 || age > 150) {
            etAge.setError("Tuổi phải từ 1 đến 150");
            etAge.requestFocus();
            return;
        }
        if (favoriteNumber.isEmpty()) {
            etFavoriteNumber.setError("Vui lòng nhập con số yêu thích");
            etFavoriteNumber.requestFocus();
            return;
        }
        if (databaseHelper.isUsernameExists(username)) {
            etUsername.setError("Tên đăng nhập đã tồn tại");
            etUsername.requestFocus();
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

    private void clearErrors() {
        etUsername.setError(null);
        etPassword.setError(null);
        etConfirmPassword.setError(null);
        etAge.setError(null);
        etFavoriteNumber.setError(null);
    }
}
