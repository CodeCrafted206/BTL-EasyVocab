package com.example.easyvocab.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.example.easyvocab.BaseActivity;
import com.example.easyvocab.MainActivity;
import com.example.easyvocab.R;
import com.example.easyvocab.database.DatabaseHelper;
import com.example.easyvocab.model.User;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends BaseActivity {
    private TextInputLayout tilUsername;
    private TextInputLayout tilPassword;
    private EditText etUsername;
    private EditText etPassword;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_login);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);

        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        TextView tvRegister = findViewById(R.id.tvRegister);

        if (btnLogin != null) {
            btnLogin.setOnClickListener(view -> login());
        }
        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(view ->
                    startActivity(new Intent(this, ResetPasswordActivity.class)));
        }
        if (tvRegister != null) {
            tvRegister.setOnClickListener(view ->
                    startActivity(new Intent(this, RegisterActivity.class)));
        }
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        clearErrors();

        if (username.isEmpty()) {
            if (tilUsername != null) {
                tilUsername.setError("Vui lòng nhập tên đăng nhập");
            } else {
                etUsername.setError("Vui lòng nhập tên đăng nhập");
            }
            etUsername.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            if (tilPassword != null) {
                tilPassword.setError("Vui lòng nhập mật khẩu");
            } else {
                etPassword.setError("Vui lòng nhập mật khẩu");
            }
            etPassword.requestFocus();
            return;
        }

        User user = databaseHelper.checkLogin(username, password);
        if (user == null) {
            if (tilPassword != null) {
                tilPassword.setError("Tên đăng nhập hoặc mật khẩu không đúng");
            } else {
                etPassword.setError("Tên đăng nhập hoặc mật khẩu không đúng");
            }
            etPassword.requestFocus();
            return;
        }

        sessionManager.saveLoginSession(user.getId(), user.getUsername());
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void clearErrors() {
        if (tilUsername != null) tilUsername.setError(null);
        if (tilPassword != null) tilPassword.setError(null);
        etUsername.setError(null);
        etPassword.setError(null);
    }
}
