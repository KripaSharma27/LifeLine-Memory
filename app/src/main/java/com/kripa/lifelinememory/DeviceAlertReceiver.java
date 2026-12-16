package com.kripa.lifelinememory;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import androidx.core.content.ContextCompat;

public class DeviceAlertReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }

        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {

            SharedPreferences settings = context.getSharedPreferences(
                    "LifeLineSettings", Context.MODE_PRIVATE
            );

            boolean voiceSosEnabled = settings.getBoolean("voiceSos", false);
            boolean accidentEnabled = settings.getBoolean("accidentDetection", false);

            if (voiceSosEnabled) {
                try {
                    Intent voiceIntent = new Intent(context, VoiceSosService.class);
                    voiceIntent.setAction(VoiceSosService.ACTION_START);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        ContextCompat.startForegroundService(context, voiceIntent);
                    } else {
                        context.startService(voiceIntent);
                    }
                } catch (Exception ignored) {
                }
            }

            if (accidentEnabled) {
                try {
                    Intent accidentIntent = new Intent(context, AccidentDetectionService.class);
                    accidentIntent.setAction(AccidentDetectionService.ACTION_START);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        ContextCompat.startForegroundService(context, accidentIntent);
                    } else {
                        context.startService(accidentIntent);
                    }
                } catch (Exception ignored) {
                }
            }
        }
    }
}