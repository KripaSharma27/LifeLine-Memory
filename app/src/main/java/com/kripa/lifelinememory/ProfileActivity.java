package com.kripa.lifelinememory;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private EditText nameInput, emailInput, phoneInput, ageInput, addressInput;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        preferences = getSharedPreferences("LifeLineProfile", MODE_PRIVATE);

        nameInput = findViewById(R.id.profileNameEditText);
        emailInput = findViewById(R.id.profileEmailEditText);
        phoneInput = findViewById(R.id.profilePhoneEditText);
        ageInput = findViewById(R.id.profileAgeEditText);
        addressInput = findViewById(R.id.profileAddressEditText);

        Button saveButton = findViewById(R.id.saveProfileButton);
        loadProfile();

        saveButton.setOnClickListener(v -> saveProfile());
    }

    private void loadProfile() {
        nameInput.setText(preferences.getString("name", ""));
        emailInput.setText(preferences.getString("email", ""));
        phoneInput.setText(preferences.getString("phone", ""));
        ageInput.setText(preferences.getString("age", ""));
        addressInput.setText(preferences.getString("address", ""));
    }

    private void saveProfile() {
        preferences.edit()
                .putString("name", nameInput.getText().toString().trim())
                .putString("email", emailInput.getText().toString().trim())
                .putString("phone", phoneInput.getText().toString().trim())
                .putString("age", ageInput.getText().toString().trim())
                .putString("address", addressInput.getText().toString().trim())
                .apply();

        Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show();
    }
}
