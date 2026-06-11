package com.example.cinetrack.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cinetrack.databinding.ActivityLoginBinding;
import com.example.cinetrack.utils.AuthPreferences;
import com.example.cinetrack.utils.ThemeUtils;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthPreferences authPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authPreferences = new AuthPreferences(this);

        // Check if already logged in
        if (authPreferences.isLoggedIn()) {
            // Load user's saved theme preference
            int themeMode = authPreferences.getUserThemeMode();
            ThemeUtils.setThemeMode(this, themeMode);
            
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setupListeners();
    }

    private void setupListeners() {
        binding.btnLogin.setOnClickListener(v -> performLogin());

        binding.tvRegisterLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void performLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(email)) {
            showError("Email cannot be empty");
            return;
        }

        if (!isValidEmail(email)) {
            showError("Invalid email format");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            showError("Password cannot be empty");
            return;
        }

        if (password.length() < 6) {
            showError("Password must be at least 6 characters");
            return;
        }

        // Authenticate user
        if (authPreferences.authenticateUser(email, password)) {
            String username = authPreferences.getUsernameByEmail(email);
            authPreferences.loginUser(email, username);
            
            // Load user's saved theme preference
            int themeMode = authPreferences.getUserThemeMode();
            ThemeUtils.setThemeMode(this, themeMode);
            
            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        } else {
            showError("Invalid email or password");
        }
    }

    private void showError(String message) {
        binding.tvError.setText(message);
        binding.tvError.setVisibility(View.VISIBLE);
    }

    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
}

