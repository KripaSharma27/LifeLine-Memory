package com.kripa.lifelinememory;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MedicalActivity extends AppCompatActivity {

    private EditText medicalFullNameEditText, medicalAgeEditText;
    private EditText bloodGroupEditText, allergiesEditText;
    private EditText medicationsEditText, conditionsEditText;
    private EditText medicalNotesEditText, doctorNameEditText;
    private EditText doctorPhoneEditText, insuranceInfoEditText;
    private Button saveMedicalButton;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medical);

        medicalFullNameEditText = findViewById(R.id.medicalFullNameEditText);
        medicalAgeEditText = findViewById(R.id.medicalAgeEditText);
        bloodGroupEditText = findViewById(R.id.bloodGroupEditText);
        allergiesEditText = findViewById(R.id.allergiesEditText);
        medicationsEditText = findViewById(R.id.medicationsEditText);
        conditionsEditText = findViewById(R.id.conditionsEditText);
        medicalNotesEditText = findViewById(R.id.medicalNotesEditText);
        doctorNameEditText = findViewById(R.id.doctorNameEditText);
        doctorPhoneEditText = findViewById(R.id.doctorPhoneEditText);
        insuranceInfoEditText = findViewById(R.id.insuranceInfoEditText);
        saveMedicalButton = findViewById(R.id.saveMedicalButton);

        preferences = getSharedPreferences("LifeLineMedical", MODE_PRIVATE);

        loadMedicalInformation();
        saveMedicalButton.setOnClickListener(v -> saveMedicalInformation());
    }

    private void saveMedicalInformation() {
        preferences.edit()
                .putString("medicalFullName",
                        medicalFullNameEditText.getText().toString().trim())
                .putString("medicalAge",
                        medicalAgeEditText.getText().toString().trim())
                .putString("bloodGroup",
                        bloodGroupEditText.getText().toString().trim())
                .putString("allergies",
                        allergiesEditText.getText().toString().trim())
                .putString("medications",
                        medicationsEditText.getText().toString().trim())
                .putString("conditions",
                        conditionsEditText.getText().toString().trim())
                .putString("medicalNotes",
                        medicalNotesEditText.getText().toString().trim())
                .putString("doctorName",
                        doctorNameEditText.getText().toString().trim())
                .putString("doctorPhone",
                        doctorPhoneEditText.getText().toString().trim())
                .putString("insuranceInfo",
                        insuranceInfoEditText.getText().toString().trim())
                .apply();

        Toast.makeText(this, "Medical information saved",
                Toast.LENGTH_SHORT).show();
    }

    private void loadMedicalInformation() {
        medicalFullNameEditText.setText(preferences.getString("medicalFullName", ""));
        medicalAgeEditText.setText(preferences.getString("medicalAge", ""));
        bloodGroupEditText.setText(preferences.getString("bloodGroup", ""));
        allergiesEditText.setText(preferences.getString("allergies", ""));
        medicationsEditText.setText(preferences.getString("medications", ""));
        conditionsEditText.setText(preferences.getString("conditions", ""));
        medicalNotesEditText.setText(preferences.getString("medicalNotes", ""));
        doctorNameEditText.setText(preferences.getString("doctorName", ""));
        doctorPhoneEditText.setText(preferences.getString("doctorPhone", ""));
        insuranceInfoEditText.setText(preferences.getString("insuranceInfo", ""));
    }
}
