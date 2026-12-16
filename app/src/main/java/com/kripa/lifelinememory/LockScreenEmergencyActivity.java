package com.kripa.lifelinememory;

import android.app.KeyguardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LockScreenEmergencyActivity extends AppCompatActivity {

    private TextView contactNameText;
    private TextView contactPhoneText;
    private TextView bloodGroupText;
    private TextView allergiesText;
    private TextView conditionsText;
    private TextView medicationsText;
    private TextView addressText;
    private android.widget.ScrollView emergencyScrollView;
    private android.view.View contactSection;
    private android.view.View medicalSection;
    private android.view.View addressSection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        configureLockScreenWindow();
        setContentView(R.layout.activity_lock_screen_emergency);

        emergencyScrollView = findViewById(R.id.emergencyScrollView);
        contactSection = findViewById(R.id.lockScreenContactSection);
        medicalSection = findViewById(R.id.lockScreenMedicalSection);
        addressSection = findViewById(R.id.lockScreenAddressSection);

        contactNameText = findViewById(R.id.lockScreenContactName);
        contactPhoneText = findViewById(R.id.lockScreenContactPhone);
        bloodGroupText = findViewById(R.id.lockScreenBloodGroup);
        allergiesText = findViewById(R.id.lockScreenAllergies);
        conditionsText = findViewById(R.id.lockScreenConditions);
        medicationsText = findViewById(R.id.lockScreenMedications);
        addressText = findViewById(R.id.lockScreenAddress);

        Button sosButton = findViewById(R.id.lockScreenSosButton);
        Button contactsButton = findViewById(R.id.lockScreenContactsButton);
        Button medicalButton = findViewById(R.id.lockScreenMedicalButton);

        loadEmergencyDetails();

        sosButton.setOnClickListener(view -> {
            // Directly trigger the SosCountdownActivity over the lock screen
            Intent intent = new Intent(
                    LockScreenEmergencyActivity.this,
                    SosCountdownActivity.class
            );
            intent.putExtra(
                    "sos_reason",
                    "Emergency SOS from lock-screen card"
            );
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );
            startActivity(intent);
        });

        contactsButton.setOnClickListener(view ->
                scrollToSection(contactSection));

        medicalButton.setOnClickListener(view ->
                scrollToSection(medicalSection));
    }

    private void configureLockScreenWindow() {
        Window window = getWindow();

        window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                        | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                        | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);

            KeyguardManager keyguardManager = (KeyguardManager) getSystemService(KEYGUARD_SERVICE);
            if (keyguardManager != null) {
                // Allows dismissing keyguard if user interacts securely when permitted,
                // while keeping critical info visible immediately.
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            setInheritShowWhenLocked(true);
        }

        window.setStatusBarColor(Color.rgb(3, 30, 73));
        window.setNavigationBarColor(Color.rgb(3, 30, 73));
    }

    private void loadEmergencyDetails() {
        SharedPreferences contacts = getSharedPreferences(
                "LifeLineContacts", MODE_PRIVATE);

        SharedPreferences medical = getSharedPreferences(
                "LifeLineMedical", MODE_PRIVATE);

        SharedPreferences profile = getSharedPreferences(
                "LifeLineProfile", MODE_PRIVATE);

        contactNameText.setText(
                valueOrDefault(
                        contacts.getString("contact1Name", ""),
                        "Priority contact not added"
                )
        );

        contactPhoneText.setText(
                valueOrDefault(
                        contacts.getString("contact1Phone", ""),
                        "Phone number not added"
                )
        );

        bloodGroupText.setText(
                valueOrDefault(
                        medical.getString("bloodGroup", ""),
                        "Not added"
                )
        );

        allergiesText.setText(
                valueOrDefault(
                        medical.getString("allergies", ""),
                        "Not added"
                )
        );

        conditionsText.setText(
                valueOrDefault(
                        medical.getString("conditions", ""),
                        "Not added"
                )
        );

        medicationsText.setText(
                valueOrDefault(
                        medical.getString("medications", ""),
                        "Not added"
                )
        );

        addressText.setText(
                valueOrDefault(
                        profile.getString("address", ""),
                        "Emergency address not added"
                )
        );
    }

    private String valueOrDefault(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    private void scrollToSection(android.view.View section) {
        if (section == null || emergencyScrollView == null) {
            return;
        }

        emergencyScrollView.post(() ->
                emergencyScrollView.smoothScrollTo(
                        0,
                        Math.max(0, section.getTop()
                                - emergencyScrollView.getPaddingTop())
                )
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEmergencyDetails();
    }
}