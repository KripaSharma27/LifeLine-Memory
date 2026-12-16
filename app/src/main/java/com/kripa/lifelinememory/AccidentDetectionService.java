package com.kripa.lifelinememory;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

import androidx.core.app.NotificationCompat;

public class AccidentDetectionService extends Service implements SensorEventListener {

    public static final String ACTION_START =
            "com.kripa.lifelinememory.ACCIDENT_START";
    public static final String ACTION_STOP =
            "com.kripa.lifelinememory.ACCIDENT_STOP";

    private static final String CHANNEL_ID = "lifeline_accident_persistent";
    private static final int NOTIFICATION_ID = 3207;

    private static final float IMPACT_THRESHOLD_MS2 = 32.0f;
    private static final long COOLDOWN_MS = 10000L;

    private static volatile boolean running = false;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private PowerManager.WakeLock wakeLock;

    private long lastTriggerTime = 0L;

    public static boolean isRunning() {
        return running;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        acquireWakeLock();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_START : intent.getAction();

        if (ACTION_STOP.equals(action)) {
            stopAccidentService();
            return START_NOT_STICKY;
        }

        startForeground(NOTIFICATION_ID, buildForegroundNotification());
        running = true;

        registerSensors();

        return START_STICKY;
    }

    private void acquireWakeLock() {
        try {
            PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
            if (powerManager != null) {
                wakeLock = powerManager.newWakeLock(
                        PowerManager.PARTIAL_WAKE_LOCK,
                        "LifeLineMemory:AccidentWakeLock"
                );
                wakeLock.acquire(24 * 60 * 60 * 1000L);
            }
        } catch (Exception ignored) {
        }
    }

    private void registerSensors() {
        try {
            if (sensorManager == null) {
                sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
            }

            if (sensorManager != null) {
                accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
                if (accelerometer != null) {
                    sensorManager.registerListener(
                            this,
                            accelerometer,
                            SensorManager.SENSOR_DELAY_GAME
                    );
                }
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (!running || event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) {
            return;
        }

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        float gForce = (float) Math.sqrt(x * x + y * y + z * z);

        if (gForce >= IMPACT_THRESHOLD_MS2) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastTriggerTime > COOLDOWN_MS) {
                lastTriggerTime = currentTime;
                triggerAccidentEmergency();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    private void triggerAccidentEmergency() {
        Intent countdownIntent = new Intent(this, SosCountdownActivity.class);
        countdownIntent.putExtra("sos_reason", "Severe accident impact detected");
        countdownIntent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(
                this,
                3208,
                countdownIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("ACCIDENT IMPACT DETECTED!")
                .setContentText("Emergency countdown started. Tap to cancel.")
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setFullScreenIntent(fullScreenPendingIntent, true) // Force wake and pop up over lock screen
                .setAutoCancel(true)
                .setContentIntent(fullScreenPendingIntent)
                .build();

        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID + 1, notification);
        }

        try {
            startActivity(countdownIntent);
        } catch (Exception ignored) {
        }
    }

    private Notification buildForegroundNotification() {
        Intent openIntent = new Intent(this, AccidentDetectionActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                3209,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .setContentTitle("Life Line Accident Monitoring Active")
                .setContentText("Monitoring sensors in background")
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .setOngoing(true)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Accident Detection Service",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Monitors device sensors for sudden impacts.");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void stopAccidentService() {
        running = false;

        if (sensorManager != null) {
            try {
                sensorManager.unregisterListener(this);
            } catch (Exception ignored) {
            }
            sensorManager = null;
        }

        if (wakeLock != null && wakeLock.isHeld()) {
            try {
                wakeLock.release();
            } catch (Exception ignored) {
            }
            wakeLock = null;
        }

        stopForeground(true);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        stopAccidentService();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}