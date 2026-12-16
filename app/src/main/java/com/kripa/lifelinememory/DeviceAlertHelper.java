package com.kripa.lifelinememory;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;

import androidx.core.content.ContextCompat;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;

public final class DeviceAlertHelper {

    private static final String ALERT_PREFS = "LifeLineDeviceAlerts";

    private DeviceAlertHelper() {
    }

    public static synchronized void sendLowBatteryAlert(
            Context context, int percent) {

        if (percent < 0 || percent > 2) {
            return;
        }

        SharedPreferences prefs = context.getSharedPreferences(
                ALERT_PREFS, Context.MODE_PRIVATE);

        int lastAlert = prefs.getInt("lastBatteryAlert", 100);

        if (percent == 2 && lastAlert <= 2) return;
        if (percent == 1 && lastAlert <= 1) return;

        String message =
                "LIFE LINE MEMORY - LOW BATTERY ALERT\n"
                        + "My phone battery is at " + percent
                        + "% and may switch off soon.\n"
                        + buildLastLocation(context);

        if (sendToAllContacts(context, message)) {
            prefs.edit()
                    .putInt("lastBatteryAlert", percent)
                    .apply();
        }
    }

    public static void sendShutdownAttemptAlert(Context context) {
        String message =
                "LIFE LINE MEMORY - PHONE SWITCHING OFF\n"
                        + "My phone is switching off. I may be "
                        + "unreachable for some time.\n"
                        + buildLastLocation(context);

        sendToAllContacts(context, message);
    }

    public static void sendPhoneOnAlert(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(
                ALERT_PREFS, Context.MODE_PRIVATE);

        long now = System.currentTimeMillis();
        long previous = prefs.getLong("lastPhoneOnAlert", 0L);

        if (now - previous < 5 * 60 * 1000L) {
            return;
        }

        String message =
                "LIFE LINE MEMORY - PHONE SWITCHED ON\n"
                        + "My phone has switched on again.\n"
                        + buildLastLocation(context);

        if (sendToAllContacts(context, message)) {
            prefs.edit()
                    .putLong("lastPhoneOnAlert", now)
                    .apply();
        }
    }

    private static String buildLastLocation(Context context) {
        SharedPreferences location = context.getSharedPreferences(
                "LifeLineLastLocation", Context.MODE_PRIVATE);

        String lat = location.getString("latitude", "");
        String lon = location.getString("longitude", "");
        long timestamp = location.getLong("timestamp", 0L);

        if (lat == null || lon == null
                || lat.isEmpty() || lon.isEmpty()) {
            return "Last known location: unavailable.";
        }

        String age = timestamp > 0
                ? DateFormat.getDateTimeInstance()
                .format(new Date(timestamp))
                : "time unavailable";

        return "Last known location: "
                + "https://maps.google.com/?q="
                + lat + "," + lon
                + "\nLast location updated: " + age;
    }

    private static boolean sendToAllContacts(
            Context context, String message) {

        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }

        SharedPreferences contacts = context.getSharedPreferences(
                "LifeLineContacts", Context.MODE_PRIVATE);

        Set<String> numbers = new LinkedHashSet<>();

        for (int i = 1; i <= 5; i++) {
            String number = contacts.getString(
                    "contact" + i + "Phone", "");

            if (number != null && !number.trim().isEmpty()) {
                numbers.add(number.trim());
            }
        }

        if (numbers.isEmpty()) {
            return false;
        }

        boolean attempted = false;

        try {
            SmsManager sms = context.getSystemService(SmsManager.class);

            if (sms == null) {
                return false;
            }

            for (String number : numbers) {
                try {
                    ArrayList<String> parts = sms.divideMessage(message);

                    sms.sendMultipartTextMessage(
                            number, null, parts, null, null);

                    attempted = true;
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }

        return attempted;
    }
}