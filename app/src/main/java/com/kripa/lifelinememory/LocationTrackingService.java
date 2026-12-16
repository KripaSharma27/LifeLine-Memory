package com.kripa.lifelinememory;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.location.Location;
import android.os.BatteryManager;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

public class LocationTrackingService extends Service {

    private static final String CHANNEL_ID = "lifeline_location_tracking";
    private static final int NOTIFICATION_ID = 8201;
    private static final String TRACKING_PREFS = "LifeLineLocationTracking";
    private static final String LAST_LOCATION_PREFS = "LifeLineLastLocation";

    private FusedLocationProviderClient fusedClient;
    private LocationCallback locationCallback;
    private boolean batteryReceiverRegistered;

    private final BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null) return;

            int level = intent.getIntExtra(
                    BatteryManager.EXTRA_LEVEL, -1);
            int scale = intent.getIntExtra(
                    BatteryManager.EXTRA_SCALE, -1);

            if (level < 0 || scale <= 0) return;

            int percent = Math.round(level * 100f / scale);

            if (percent <= 2) {
                DeviceAlertHelper.sendLowBatteryAlert(
                        LocationTrackingService.this, percent);
            }
        }
    };

    public static void start(Context context) {
        if (!hasLocationPermission(context)) return;

        context.getSharedPreferences(
                        TRACKING_PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean("enabled", true)
                .apply();

        Intent intent = new Intent(
                context, LocationTrackingService.class);

        try {
            ContextCompat.startForegroundService(context, intent);
        } catch (Exception e) {
            context.getSharedPreferences(
                            TRACKING_PREFS, MODE_PRIVATE)
                    .edit()
                    .putBoolean("enabled", false)
                    .apply();
        }
    }

    public static void stop(Context context) {
        context.getSharedPreferences(
                        TRACKING_PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean("enabled", false)
                .apply();

        context.stopService(
                new Intent(context, LocationTrackingService.class));
    }

    private static boolean hasLocationPermission(Context context) {
        return ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        fusedClient =
                LocationServices.getFusedLocationProviderClient(this);

        createNotificationChannel();
        createLocationCallback();

        try {
            registerReceiver(
                    batteryReceiver,
                    new IntentFilter(Intent.ACTION_BATTERY_CHANGED));

            batteryReceiverRegistered = true;
        } catch (Exception ignored) {
            batteryReceiverRegistered = false;
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        boolean enabled = getSharedPreferences(
                TRACKING_PREFS, MODE_PRIVATE)
                .getBoolean("enabled", false);

        if (!enabled || !hasLocationPermission(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }

        try {
            Notification notification = buildNotification();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
            } else {
                startForeground(NOTIFICATION_ID, notification);
            }

            startLocationUpdates();

        } catch (SecurityException | IllegalStateException e) {
            stopSelf();
            return START_NOT_STICKY;
        }

        return START_STICKY;
    }

    private void createLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult result) {
                if (result == null
                        || result.getLastLocation() == null) {
                    return;
                }

                saveLocation(result.getLastLocation());
            }
        };
    }

    private void saveLocation(Location location) {
        getSharedPreferences(
                LAST_LOCATION_PREFS, MODE_PRIVATE)
                .edit()
                .putString(
                        "latitude",
                        String.valueOf(location.getLatitude()))
                .putString(
                        "longitude",
                        String.valueOf(location.getLongitude()))
                .putLong("timestamp", System.currentTimeMillis())
                .putFloat(
                        "accuracy",
                        location.hasAccuracy()
                                ? location.getAccuracy() : -1f)
                .apply();
    }

    private void startLocationUpdates() {
        if (!hasLocationPermission(this)) return;

        LocationRequest request =
                new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        60_000L)
                        .setMinUpdateIntervalMillis(30_000L)
                        .setMinUpdateDistanceMeters(10f)
                        .build();

        try {
            fusedClient.requestLocationUpdates(
                    request,
                    locationCallback,
                    getMainLooper());
        } catch (SecurityException ignored) {
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Background location tracking",
                            NotificationManager.IMPORTANCE_LOW);

            channel.setDescription(
                    "Shows when Life Line Memory is updating your last known location.");

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification buildNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setContentTitle("Life Line Memory")
                .setContentText(
                        "Background location tracking is active")
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    @Override
    public void onDestroy() {
        if (fusedClient != null && locationCallback != null) {
            fusedClient.removeLocationUpdates(locationCallback);
        }

        if (batteryReceiverRegistered) {
            try {
                unregisterReceiver(batteryReceiver);
            } catch (Exception ignored) {
            }
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}