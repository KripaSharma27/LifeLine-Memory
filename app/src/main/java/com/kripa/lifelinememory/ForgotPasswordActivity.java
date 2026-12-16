package com.kripa.lifelinememory;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        EditText emailInput = findViewById(R.id.forgotEmailEditText);
        Button resetButton = findViewById(R.id.resetPasswordButton);

        resetButton.setOnClickListener(v -> {
            String email = emailInput.getText().toString().trim();

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailInput.setError("Enter a valid email address");
                return;
            }

            String savedEmail = getSharedPreferences(
                    "LifeLineAccount", MODE_PRIVATE)
                    .getString("email", "");

            if (email.equalsIgnoreCase(savedEmail)) {
                Toast.makeText(this,
                        "Demo account found. Password reset requires a secure authentication service.",
                        Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this,
                        "No matching demo account was found",
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
