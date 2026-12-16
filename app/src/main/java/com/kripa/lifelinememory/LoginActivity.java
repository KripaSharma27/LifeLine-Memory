package com.kripa.lifelinememory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText emailInput;
    private EditText passwordInput;

    private SharedPreferences accountPreferences;
    private SharedPreferences sessionPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionPreferences = getSharedPreferences(
                "LifeLineSession", MODE_PRIVATE);

        if (sessionPreferences.getBoolean("isLoggedIn", false)) {
            openDashboard();
            return;
        }

        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.emailEditText);
        passwordInput = findViewById(R.id.passwordEditText);

        Button loginButton = findViewById(R.id.loginButton);
        TextView signupText = findViewById(R.id.signupText);
        TextView forgotText = findViewById(R.id.forgotPasswordText);

        accountPreferences = getSharedPreferences(
                "LifeLineAccount", MODE_PRIVATE);

        loginButton.setOnClickListener(v -> login());

        signupText.setOnClickListener(v ->
                startActivity(new Intent(
                        this, RegisterActivity.class)));

        forgotText.setOnClickListener(v ->
                startActivity(new Intent(
                        this, ForgotPasswordActivity.class)));
    }

    private void login() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "Enter your email and password",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String savedEmail = accountPreferences.getString("email", "");
        String savedPassword = accountPreferences.getString("password", "");

        if (!email.equalsIgnoreCase(savedEmail)
                || !password.equals(savedPassword)
                || savedEmail.isEmpty()) {

            Toast.makeText(this,
                    "Account not found or password is incorrect",
                    Toast.LENGTH_LONG).show();
            return;
        }

        sessionPreferences.edit()
                .putBoolean("isLoggedIn", true)
                .apply();

        openDashboard();
    }

    private void openDashboard() {
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}