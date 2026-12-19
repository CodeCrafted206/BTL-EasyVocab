package com.example.easyvocab.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.easyvocab.MainActivity;
import com.example.easyvocab.R;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.model.User;

public class LoginActivity extends AppCompatActivity {
    private EditText etUsername;
    private EditText etPassword;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        TextView tvRegister = findViewById(R.id.tvRegister);

        btnLogin.setOnClickListener(view -> login());
        tvForgotPassword.setOnClickListener(view -> Toast.makeText(this,
                "Tính năng khôi phục mật khẩu sẽ sớm được cập nhật.", Toast.LENGTH_SHORT).show());
        tvRegister.setOnClickListener(view ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        etUsername.setError(null);
        etPassword.setError(null);

        if (username.isEmpty()) {
            etUsername.setError("Vui lòng nhập tên đăng nhập");
            etUsername.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Vui lòng nhập mật khẩu");
            etPassword.requestFocus();
            return;
        }

        User user = databaseHelper.checkLogin(username, password);
        if (user == null) {
            etPassword.setError("Tên đăng nhập hoặc mật khẩu không đúng");
            etPassword.requestFocus();
            return;
        }

        sessionManager.saveLoginSession(user.getId(), user.getUsername());
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}

