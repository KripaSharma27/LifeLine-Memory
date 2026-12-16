package com.kripa.lifelinememory;

import android.app.KeyguardManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SosCountdownActivity extends AppCompatActivity {

    private TextView countdownText;
    private TextView sosStatusText;
    private CountDownTimer countDownTimer;
    private boolean sosTriggered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Crucial: Force window over lock screen and wake up display instantly
        Window window = getWindow();
        window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                        | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                        | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                        | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
            KeyguardManager keyguardManager = (KeyguardManager) getSystemService(KEYGUARD_SERVICE);
            if (keyguardManager != null) {
                keyguardManager.requestDismissKeyguard(this, null);
            }
        }

        setContentView(R.layout.activity_sos_countdown);

        countdownText = findViewById(R.id.countdownText);
        sosStatusText = findViewById(R.id.sosStatusText);
        Button cancelEmergencyButton = findViewById(R.id.cancelEmergencyButton);
        Button sendSosNowButton = findViewById(R.id.sendSosNowButton);

        String reason = getIntent().getStringExtra("sos_reason");
        if (reason != null && !reason.isEmpty()) {
            sosStatusText.setText(reason);
        }

        cancelEmergencyButton.setOnClickListener(v -> cancelEmergency());
        sendSosNowButton.setOnClickListener(v -> triggerEmergencyNow());

        startCountdown();
    }

    private void startCountdown() {
        countDownTimer = new CountDownTimer(15000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long secondsLeft = millisUntilFinished / 1000;
                countdownText.setText(String.valueOf(secondsLeft));
            }

            @Override
            public void onFinish() {
                if (!sosTriggered) {
                    triggerEmergencyNow();
                }
            }
        }.start();
    }

    private void triggerEmergencyNow() {
        if (sosTriggered) {
            return;
        }
        sosTriggered = true;

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        Toast.makeText(this, "Emergency Alert Triggered!", Toast.LENGTH_LONG).show();

        // Open main Emergency SOS Activity to dispatch SMS and calls to priority contacts
        Intent intent = new Intent(this, EmergencyScreenActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    private void cancelEmergency() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        Toast.makeText(this, "Emergency Canceled", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}