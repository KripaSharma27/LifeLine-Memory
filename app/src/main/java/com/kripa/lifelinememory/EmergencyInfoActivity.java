package com.kripa.lifelinememory;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EmergencyInfoActivity extends AppCompatActivity {

    private EditText emergencyNameEditText, emergencyAgeEditText;
    private EditText emergencyBloodGroupEditText, emergencyAllergiesEditText;
    private EditText emergencyConditionsEditText, emergencyPhoneEditText;
    private EditText emergencyMedicationsEditText, emergencyInstructionsEditText;
    private Button saveEmergencyInfoButton;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_info);

        emergencyNameEditText = findViewById(R.id.emergencyNameEditText);
        emergencyAgeEditText = findViewById(R.id.emergencyAgeEditText);
        emergencyBloodGroupEditText =
                findViewById(R.id.emergencyBloodGroupEditText);
        emergencyAllergiesEditText =
                findViewById(R.id.emergencyAllergiesEditText);
        emergencyConditionsEditText =
                findViewById(R.id.emergencyConditionsEditText);
        emergencyPhoneEditText = findViewById(R.id.emergencyPhoneEditText);
        emergencyMedicationsEditText =
                findViewById(R.id.emergencyMedicationsEditText);
        emergencyInstructionsEditText =
                findViewById(R.id.emergencyInstructionsEditText);
        saveEmergencyInfoButton =
                findViewById(R.id.saveEmergencyInfoButton);

        preferences = getSharedPreferences("LifeLineEmergencyInfo", MODE_PRIVATE);

        loadInformation();
        saveEmergencyInfoButton.setOnClickListener(v -> saveInformation());
    }

    private void saveInformation() {
        preferences.edit()
                .putString("name", emergencyNameEditText.getText().toString().trim())
                .putString("age", emergencyAgeEditText.getText().toString().trim())
                .putString("bloodGroup",
                        emergencyBloodGroupEditText.getText().toString().trim())
                .putString("allergies",
                        emergencyAllergiesEditText.getText().toString().trim())
                .putString("conditions",
                        emergencyConditionsEditText.getText().toString().trim())
                .putString("phone",
                        emergencyPhoneEditText.getText().toString().trim())
                .putString("medications",
                        emergencyMedicationsEditText.getText().toString().trim())
                .putString("instructions",
                        emergencyInstructionsEditText.getText().toString().trim())
                .apply();

        Toast.makeText(this, "Emergency information saved",
                Toast.LENGTH_SHORT).show();
    }

    private void loadInformation() {
        emergencyNameEditText.setText(preferences.getString("name", ""));
        emergencyAgeEditText.setText(preferences.getString("age", ""));
        emergencyBloodGroupEditText.setText(
                preferences.getString("bloodGroup", ""));
        emergencyAllergiesEditText.setText(
                preferences.getString("allergies", ""));
        emergencyConditionsEditText.setText(
                preferences.getString("conditions", ""));
        emergencyPhoneEditText.setText(preferences.getString("phone", ""));
        emergencyMedicationsEditText.setText(
                preferences.getString("medications", ""));
        emergencyInstructionsEditText.setText(
                preferences.getString("instructions", ""));
    }
}
