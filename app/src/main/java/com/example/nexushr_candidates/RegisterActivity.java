package com.example.nexushr_candidates;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.nexushr_candidates.model.AuthResponse;
import com.example.nexushr_candidates.model.ErrorResponse;
import com.example.nexushr_candidates.model.RegisterRequest;
import com.example.nexushr_candidates.network.ApiClient;
import com.example.nexushr_candidates.utils.TokenManager;
import com.google.gson.Gson;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private ProgressBar progressBar;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tokenManager = new TokenManager(this);

        // Connect Java variables to XML views
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoToLogin = findViewById(R.id.tvGoToLogin);
        progressBar = findViewById(R.id.progressBar);

        // When the user clicks the Register button
        btnRegister.setOnClickListener(v -> performRegistration());

        // When the user clicks "Sign In"
        tvGoToLogin.setOnClickListener(v -> finish());
    }

    private void performRegistration() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // 1. Validate Full Name
        if (fullName.isEmpty()) {
            etFullName.setError("Please enter your full name");
            etFullName.requestFocus();
            return;
        }

        // 2. Validate Email
        if (email.isEmpty()) {
            etEmail.setError("Please enter your email address");
            etEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        // 3. Validate Password
        if (password.isEmpty()) {
            etPassword.setError("Please enter a password");
            etPassword.requestFocus();
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        // 4. Validate Confirm Password
        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError("Please confirm your password");
            etConfirmPassword.requestFocus();
            return;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        showLoading(true);

        RegisterRequest registerRequest = new RegisterRequest(fullName, email, password);
        ApiClient.getApiService(RegisterActivity.this).register(registerRequest).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    AuthResponse authResponse = null;
                    try (ResponseBody successBody = response.body()) {
                        if (successBody != null) {
                            String payload = successBody.string();
                            if (!payload.trim().isEmpty()) {
                                authResponse = new Gson().fromJson(payload, AuthResponse.class);
                            }
                        }
                    } catch (Exception ignored) {
                        // A successful registration endpoint may return an empty or non-JSON body.
                    }
                    String token = authResponse != null ? authResponse.getToken() : null;
                    if (token != null && !token.trim().isEmpty()) {
                        tokenManager.saveAuthToken(token);
                        String responseEmail = authResponse.getEmail() != null ? authResponse.getEmail() : email;
                        String responseName = authResponse.getFullName() != null ? authResponse.getFullName() : fullName;
                        tokenManager.saveUserData(responseEmail, responseName);
                        Toast.makeText(RegisterActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(RegisterActivity.this, DashboardActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    } else {
                        // Registration may create the account without logging the user in.
                        Toast.makeText(RegisterActivity.this,
                                "Account created successfully. Please sign in.", Toast.LENGTH_LONG).show();
                        tokenManager.clear();
                        finish();
                    }
                } else {
                    String errorMsg = "Registration failed (HTTP " + response.code() + "). Please try again.";
                    try (ResponseBody errorBody = response.errorBody()) {
                        if (errorBody != null) {
                            ErrorResponse errorResponse = new Gson().fromJson(
                                    errorBody.string(), ErrorResponse.class);
                            if (errorResponse != null && errorResponse.getMessage() != null) {
                                errorMsg = errorResponse.getMessage();
                            }
                        }
                    } catch (Exception ignored) {
                    }
                    Toast.makeText(RegisterActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                showLoading(false);
                String detail = t.getLocalizedMessage();
                if (detail == null || detail.trim().isEmpty()) detail = t.getClass().getSimpleName();
                Toast.makeText(RegisterActivity.this,
                        "Could not reach the backend. Check that Spring Boot is running and the API URL is correct. " + detail,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showLoading(boolean loading) {
        if (progressBar != null) {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
        if (btnRegister != null) {
            btnRegister.setEnabled(!loading);
        }
    }
}