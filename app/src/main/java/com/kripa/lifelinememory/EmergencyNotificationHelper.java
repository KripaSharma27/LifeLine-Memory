package com.kripa.lifelinememory;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public final class EmergencyNotificationHelper {

    private static final String CHANNEL_ID = "lifeline_emergency_channel";
    private static final String CHANNEL_NAME = "Emergency Alerts";
    private static final String SETTINGS = "LifeLineSettings";

    private EmergencyNotificationHelper() {
    }

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription(
                    "Important emergency and safety notifications"
            );
            channel.enableVibration(true);

            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static void showEmergencyNotification(
            Context context,
            String title,
            String message
    ) {
        if (context == null) {
            return;
        }

        SharedPreferences settings = context.getSharedPreferences(
                SETTINGS,
                Context.MODE_PRIVATE
        );

        if (!settings.getBoolean("notifications", true)) {
            return;
        }

        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        createNotificationChannel(context);

        Intent intent = new Intent(context, DashboardActivity.class);
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
        );

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder notification =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_alert)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(message)
                        )
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setCategory(NotificationCompat.CATEGORY_ALARM)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent);

        try {
            NotificationManagerCompat.from(context)
                    .notify((int) (System.currentTimeMillis() & 0x7fffffff),
                            notification.build());
        } catch (SecurityException ignored) {
            // Notification permission may have been revoked.
        }
    }

    public static void showSosStarted(Context context) {
        showEmergencyNotification(
                context,
                "Emergency SOS",
                "Your emergency SOS process has started."
        );
    }

    public static void showSosSent(Context context) {
        showEmergencyNotification(
                context,
                "SOS Alert",
                "Emergency alert processing has completed."
        );
    }

    public static void showAccidentDetected(Context context) {
        showEmergencyNotification(
                context,
                "Possible Accident Detected",
                "Please check the emergency countdown and cancel if safe."
        );
    }

    public static void showVoiceSosDetected(Context context) {
        showEmergencyNotification(
                context,
                "Voice SOS Detected",
                "An emergency keyword was detected. Check the countdown."
        );
    }
}