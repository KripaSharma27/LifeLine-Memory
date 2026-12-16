package com.kripa.lifelinememory;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    private boolean countdownOpen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard2);

        findViewById(R.id.profileButton).setOnClickListener(v ->
                openActivity(ProfileActivity.class));

        findViewById(R.id.medicalButton).setOnClickListener(v ->
                openActivity(MedicalActivity.class));

        findViewById(R.id.emergencyInfoButton).setOnClickListener(v ->
                openActivity(EmergencyInfoActivity.class));

        findViewById(R.id.emergencyContactsButton).setOnClickListener(v ->
                openActivity(EmergencyContactsActivity.class));

        findViewById(R.id.liveLocationButton).setOnClickListener(v ->
                openActivity(LiveLocationActivity.class));

        findViewById(R.id.voiceSosButton).setOnClickListener(v ->
                openActivity(VoiceSosActivity.class));

        findViewById(R.id.accidentDetectionButton).setOnClickListener(v ->
                openActivity(AccidentDetectionActivity.class));

        findViewById(R.id.settingsButton).setOnClickListener(v ->
                openActivity(SettingsActivity.class));

        findViewById(R.id.sosButton).setOnClickListener(v ->
                startSOS());
    }

    private void openActivity(Class<?> activityClass) {
        startActivity(new Intent(this, activityClass));
    }

    private void startSOS() {
        if (countdownOpen) {
            Toast.makeText(
                    this,
                    "SOS countdown is already open.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        countdownOpen = true;

        Intent intent = new Intent(this, SosCountdownActivity.class);
        intent.putExtra("sos_reason", "Emergency SOS from dashboard");
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        countdownOpen = false;
    }
}
