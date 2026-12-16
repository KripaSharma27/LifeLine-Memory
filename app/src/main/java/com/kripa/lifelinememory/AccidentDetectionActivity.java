package com.kripa.lifelinememory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class AccidentDetectionActivity extends AppCompatActivity {

    private TextView accidentStatusText;
    private Button startAccidentDetectionButton;
    private Button stopAccidentDetectionButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accident_detection);

        accidentStatusText = findViewById(R.id.accidentStatusText);
        startAccidentDetectionButton =
                findViewById(R.id.startAccidentDetectionButton);
        stopAccidentDetectionButton =
                findViewById(R.id.stopAccidentDetectionButton);

        startAccidentDetectionButton.setOnClickListener(v -> {
            SharedPreferences settings = getSharedPreferences(
                    "LifeLineSettings", MODE_PRIVATE);

            if (!settings.getBoolean("accidentDetection", false)) {
                accidentStatusText.setText(
                        "Enable accident detection in Settings first.");
                Toast.makeText(this,
                        "Enable accident detection in Settings first.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            startDetectionService();
        });

        stopAccidentDetectionButton.setOnClickListener(v -> {
            getSharedPreferences("LifeLineSettings", MODE_PRIVATE)
                    .edit().putBoolean("accidentDetection", false).apply();

            Intent intent = new Intent(
                    this, AccidentDetectionService.class);
            intent.setAction(AccidentDetectionService.ACTION_STOP);

            try {
                startService(intent);
            } catch (Exception ignored) {
                stopService(new Intent(
                        this, AccidentDetectionService.class));
            }

            accidentStatusText.setText("Accident detection is stopped.");
            Toast.makeText(this, "Accident detection stopped",
                    Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    private void startDetectionService() {
        Intent intent = new Intent(
                this, AccidentDetectionService.class);
        intent.setAction(AccidentDetectionService.ACTION_START);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(this, intent);
            } else {
                startService(intent);
            }

            accidentStatusText.setText(
                    "Automatic accident detection is active.");
        } catch (Exception e) {
            accidentStatusText.setText(
                    "Could not start accident detection.");
            Toast.makeText(this,
                    "Could not start accident detection.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void updateStatus() {
        if (accidentStatusText == null) {
            return;
        }

        SharedPreferences settings = getSharedPreferences(
                "LifeLineSettings", MODE_PRIVATE);

        if (!settings.getBoolean("accidentDetection", false)) {
            accidentStatusText.setText(
                    "Accident detection is off. Enable it in Settings.");
        } else {
            accidentStatusText.setText(
                    "Accident detection is enabled in Settings. "
                            + "The background service monitors for strong impacts.");
        }
    }
}
