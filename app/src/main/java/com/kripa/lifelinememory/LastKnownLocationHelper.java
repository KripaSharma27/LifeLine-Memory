package com.kripa.lifelinememory;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.Looper;

import androidx.core.content.ContextCompat;

import com.google.android.gms.location.CurrentLocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class LastKnownLocationHelper {

    private static final String PREFS = "LifeLineLastLocation";
    private static final String KEY_LATITUDE = "latitude";
    private static final String KEY_LONGITUDE = "longitude";
    private static final String KEY_TIME = "timestamp";
    private static final String KEY_ACCURACY = "accuracy";

    private LastKnownLocationHelper() {
    }

    public static boolean hasLocationPermission(Context context) {
        return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    public static void saveCurrentLocation(Context context) {
        if (context == null || !hasLocationPermission(context)) {
            return;
        }

        Context appContext = context.getApplicationContext();

        try {
            android.location.LocationManager systemLocationManager =
                    (LocationManager) appContext.getSystemService(
                            Context.LOCATION_SERVICE);

            if (systemLocationManager == null
                    || !systemLocationManager.isProviderEnabled(
                    LocationManager.GPS_PROVIDER)
                    && !systemLocationManager.isProviderEnabled(
                    LocationManager.NETWORK_PROVIDER)) {
                saveFromLastKnownLocation(appContext);
                return;
            }

            CurrentLocationRequest request =
                    new CurrentLocationRequest.Builder()
                            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                            .setMaxUpdateAgeMillis(120_000)
                            .setDurationMillis(10_000)
                            .build();

            LocationServices.getFusedLocationProviderClient(appContext)
                    .getCurrentLocation(request, null)
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            saveLocation(appContext, location);
                        } else {
                            saveFromLastKnownLocation(appContext);
                        }
                    })
                    .addOnFailureListener(error ->
                            saveFromLastKnownLocation(appContext));

        } catch (SecurityException | IllegalArgumentException ignored) {
            // Keep the previously saved location if location access fails.
        }
    }

    @SuppressLint("MissingPermission")
    private static void saveFromLastKnownLocation(Context context) {
        if (!hasLocationPermission(context)) {
            return;
        }

        try {
            LocationServices.getFusedLocationProviderClient(context)
                    .getLastLocation()
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            saveLocation(context, location);
                        }
                    });
        } catch (SecurityException ignored) {
            // Keep the previous saved location.
        }
    }

    private static void saveLocation(Context context, Location location) {
        if (location == null) {
            return;
        }

        SharedPreferences preferences =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        preferences.edit()
                .putString(KEY_LATITUDE,
                        String.valueOf(location.getLatitude()))
                .putString(KEY_LONGITUDE,
                        String.valueOf(location.getLongitude()))
                .putLong(KEY_TIME, location.getTime())
                .putFloat(KEY_ACCURACY, location.hasAccuracy()
                        ? location.getAccuracy() : -1f)
                .apply();
    }

    public static boolean hasSavedLocation(Context context) {
        SharedPreferences preferences =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        return preferences.contains(KEY_LATITUDE)
                && preferences.contains(KEY_LONGITUDE)
                && preferences.getLong(KEY_TIME, 0L) > 0L;
    }

    public static String getLastKnownLocationMessage(Context context) {
        SharedPreferences preferences =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        String latitude = preferences.getString(KEY_LATITUDE, null);
        String longitude = preferences.getString(KEY_LONGITUDE, null);
        long timestamp = preferences.getLong(KEY_TIME, 0L);
        float accuracy = preferences.getFloat(KEY_ACCURACY, -1f);

        if (latitude == null || longitude == null || timestamp <= 0L) {
            return "Last known location is unavailable.";
        }

        String formattedTime = new SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
        ).format(new Date(timestamp));

        StringBuilder message = new StringBuilder();
        message.append("Last known location (not necessarily current):\n");
        message.append("https://maps.google.com/?q=")
                .append(latitude)
                .append(",")
                .append(longitude)
                .append("\nSaved at: ")
                .append(formattedTime);

        if (accuracy >= 0f) {
            message.append("\nAccuracy when saved: approximately ")
                    .append(Math.round(accuracy))
                    .append(" metres");
        }

        return message.toString();
    }

    public static long getLocationAgeMillis(Context context) {
        SharedPreferences preferences =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        long timestamp = preferences.getLong(KEY_TIME, 0L);

        if (timestamp <= 0L) {
            return -1L;
        }

        return Math.max(0L, System.currentTimeMillis() - timestamp);
    }

    public static void clearSavedLocation(Context context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
    }
}