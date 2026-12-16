package com.kripa.lifelinememory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class SettingsActivity extends AppCompatActivity {

    private Switch notificationsSwitch;
    private Switch voiceSosSwitch;
    private Switch accidentDetectionSwitch;
    private Switch vibrationSwitch;
    private Switch flashSwitch;
    private RadioGroup themeRadioGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        notificationsSwitch = findViewById(R.id.notificationsSwitch);
        voiceSosSwitch = findViewById(R.id.voiceSosSwitch);
        accidentDetectionSwitch = findViewById(R.id.accidentDetectionSwitch);
        vibrationSwitch = findViewById(R.id.vibrationSwitch);
        flashSwitch = findViewById(R.id.flashSwitch);
        themeRadioGroup = findViewById(R.id.themeRadioGroup);

        Button saveSettingsButton = findViewById(R.id.saveSettingsButton);
        Button helpSupportButton = findViewById(R.id.helpSupportButton);
        Button aboutButton = findViewById(R.id.aboutButton);
        Button logoutButton = findViewById(R.id.logoutButton);

        loadSettings();

        // Prompt for overlay permission immediately if toggled on
        voiceSosSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                checkOverlayPermission();
            }
        });

        accidentDetectionSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                checkOverlayPermission();
            }
        });

        saveSettingsButton.setOnClickListener(v -> saveSettings());

        helpSupportButton.setOnClickListener(v ->
                startActivity(new Intent(this, HelpSupportActivity.class))
        );

        aboutButton.setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class))
        );

        logoutButton.setOnClickListener(v -> performLogout());
    }

    private void performLogout() {
        try {
            stopService(new Intent(this, VoiceSosService.class));
            stopService(new Intent(this, AccidentDetectionService.class));
        } catch (Exception ignored) {
        }

        SharedPreferences settings = getSharedPreferences("LifeLineSettings", MODE_PRIVATE);
        settings.edit()
                .putBoolean("voiceSos", false)
                .putBoolean("accidentDetection", false)
                .apply();

        SharedPreferences session = getSharedPreferences("LifeLineSession", MODE_PRIVATE);
        session.edit().clear().apply();

        Toast.makeText(this, "Logged out successfully. All services stopped.", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void checkOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(
                        this,
                        "Please allow 'Display over other apps' so emergency screens can pop up instantly.",
                        Toast.LENGTH_LONG
                ).show();
                try {
                    Intent intent = new Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + getPackageName())
                    );
                    startActivity(intent);
                } catch (Exception ignored) {
                }
            }
        }
    }

    private void loadSettings() {
        SharedPreferences settings = getSharedPreferences("LifeLineSettings", MODE_PRIVATE);

        notificationsSwitch.setChecked(settings.getBoolean("notifications", true));
        voiceSosSwitch.setChecked(settings.getBoolean("voiceSos", false));
        accidentDetectionSwitch.setChecked(settings.getBoolean("accidentDetection", false));
        vibrationSwitch.setChecked(settings.getBoolean("vibration", true));
        flashSwitch.setChecked(settings.getBoolean("flash", true));

        String theme = settings.getString("theme", "light");
        if ("dark".equals(theme)) {
            themeRadioGroup.check(R.id.darkThemeRadio);
        } else {
            themeRadioGroup.check(R.id.lightThemeRadio);
        }
    }

    private void saveSettings() {
        SharedPreferences settings = getSharedPreferences("LifeLineSettings", MODE_PRIVATE);
        SharedPreferences.Editor editor = settings.edit();

        editor.putBoolean("notifications", notificationsSwitch.isChecked());

        boolean voiceEnabled = voiceSosSwitch.isChecked();
        boolean accidentEnabled = accidentDetectionSwitch.isChecked();

        editor.putBoolean("voiceSos", voiceEnabled);
        editor.putBoolean("accidentDetection", accidentEnabled);
        editor.putBoolean("vibration", vibrationSwitch.isChecked());
        editor.putBoolean("flash", flashSwitch.isChecked());

        int selectedId = themeRadioGroup.getCheckedRadioButtonId();
        String theme = "light";
        if (selectedId == R.id.darkThemeRadio) {
            theme = "dark";
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
        editor.putString("theme", theme);
        editor.apply();

        // Manage Voice SOS Service state based on switch
        Intent voiceIntent = new Intent(this, VoiceSosService.class);
        if (voiceEnabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(voiceIntent);
            } else {
                startService(voiceIntent);
            }
        } else {
            stopService(voiceIntent);
        }

        // Manage Accident Detection Service state based on switch
        Intent accidentIntent = new Intent(this, AccidentDetectionService.class);
        if (accidentEnabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(accidentIntent);
            } else {
                startService(accidentIntent);
            }
        } else {
            stopService(accidentIntent);
        }

        Toast.makeText(this, "Settings saved successfully", Toast.LENGTH_SHORT).show();
    }
}