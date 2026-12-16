package com.kripa.lifelinememory;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class VoiceSosActivity extends AppCompatActivity {

    private TextView voiceSosStatusText;
    private Button startVoiceSosButton;
    private Button stopVoiceSosButton;

    private final ActivityResultLauncher<String> microphonePermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) {
                            startVoiceServiceIfEnabled();
                        } else {
                            voiceSosStatusText.setText("Microphone permission is required.");
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voice_sos);

        voiceSosStatusText = findViewById(R.id.voiceSosStatusText);
        startVoiceSosButton = findViewById(R.id.startVoiceSosButton);
        stopVoiceSosButton = findViewById(R.id.stopVoiceSosButton);

        startVoiceSosButton.setOnClickListener(v -> {
            // Automatically set preference to true so service starts without blocking
            getSharedPreferences("LifeLineSettings", MODE_PRIVATE)
                    .edit().putBoolean("voiceSos", true).apply();

            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {
                startVoiceServiceIfEnabled();
            } else {
                microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
            }
        });

        stopVoiceSosButton.setOnClickListener(v -> {
            getSharedPreferences("LifeLineSettings", MODE_PRIVATE)
                    .edit().putBoolean("voiceSos", false).apply();

            Intent intent = new Intent(this, VoiceSosService.class);
            intent.setAction(VoiceSosService.ACTION_STOP);
            try {
                startService(intent);
            } catch (Exception ignored) {
                stopService(new Intent(this, VoiceSosService.class));
            }

            voiceSosStatusText.setText("Voice SOS is stopped.");
            Toast.makeText(this, "Voice SOS stopped", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    private void startVoiceServiceIfEnabled() {
        SharedPreferences settings = getSharedPreferences("LifeLineSettings", MODE_PRIVATE);

        if (!settings.getBoolean("voiceSos", false)) {
            voiceSosStatusText.setText("Enable Voice SOS in Settings before starting.");
            return;
        }

        Intent intent = new Intent(this, VoiceSosService.class);
        intent.setAction(VoiceSosService.ACTION_START);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(this, intent);
            } else {
                startService(intent);
            }

            voiceSosStatusText.setText(
                    "Voice SOS is active.\n"
                            + "Say “Hey LifeLine help”, “emergency”, or “SOS”.\n"
                            + "Say “find my phone” to ring your phone.");
        } catch (Exception e) {
            voiceSosStatusText.setText("Could not start Voice SOS. Check permissions.");
        }
    }

    private void updateStatus() {
        if (voiceSosStatusText == null) {
            return;
        }

        SharedPreferences settings = getSharedPreferences("LifeLineSettings", MODE_PRIVATE);

        if (!settings.getBoolean("voiceSos", false)) {
            voiceSosStatusText.setText("Voice SOS is off. Tap Activate to start.");
        } else if (VoiceSosService.isRunning()) {
            voiceSosStatusText.setText(
                    "Voice SOS is active.\n"
                            + "Say “Hey LifeLine help”, “emergency”, or “SOS”.\n"
                            + "Say “find my phone” to locate phone.");
        } else {
            voiceSosStatusText.setText("Voice SOS is enabled in Settings but is not currently running.");
        }
    }
}