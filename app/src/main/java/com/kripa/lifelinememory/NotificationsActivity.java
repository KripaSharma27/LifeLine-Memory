package com.kripa.lifelinememory;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public class NotificationsActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "lifeline_alerts";
    private static final int NOTIFICATION_ID = 1001;
    private static final int REQUEST_NOTIFICATION_PERMISSION = 501;

    private TextView notificationMessageText;
    private Button sendTestNotificationButton;
    private Button clearNotificationsButton;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        notificationMessageText = findViewById(R.id.notificationMessageText);
        sendTestNotificationButton = findViewById(R.id.sendTestNotificationButton);
        clearNotificationsButton = findViewById(R.id.clearNotificationsButton);

        preferences = getSharedPreferences("LifeLineSettings", MODE_PRIVATE);

        createNotificationChannel();

        notificationMessageText.setText(
                preferences.getString(
                        "lastNotification",
                        "You're all caught up. Send a test notification to check alerts."
                )
        );

        sendTestNotificationButton.setOnClickListener(v -> requestAndSendNotification());

        clearNotificationsButton.setOnClickListener(v -> {
            NotificationManagerCompat.from(this).cancelAll();
            preferences.edit().remove("lastNotification").apply();
            notificationMessageText.setText(
                    "Notifications cleared. You're all caught up."
            );
            Toast.makeText(this, "Notifications cleared", Toast.LENGTH_SHORT).show();
        });
    }

    private void requestAndSendNotification() {
        if (!preferences.getBoolean("notifications", true)) {
            Toast.makeText(this,
                    "Enable notifications in Settings first.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(
                        this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQUEST_NOTIFICATION_PERMISSION
            );
            return;
        }

        sendTestNotification();
    }

    private void sendTestNotification() {
        String message = "Life Line Memory notifications are working.";

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle("Life Line Memory")
                        .setContentText(message)
                        .setStyle(new NotificationCompat.BigTextStyle()
                                .bigText(message))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(this)
                    .notify(NOTIFICATION_ID, builder.build());

            preferences.edit()
                    .putString("lastNotification", message)
                    .apply();

            notificationMessageText.setText(message);
            Toast.makeText(this,
                    "Test notification sent",
                    Toast.LENGTH_SHORT).show();

        } catch (SecurityException e) {
            Toast.makeText(this,
                    "Allow notifications in your phone settings.",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_NOTIFICATION_PERMISSION) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendTestNotification();
            } else {
                Toast.makeText(this,
                        "Notification permission was not granted.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Life Line Safety Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Safety updates and app notifications");

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
