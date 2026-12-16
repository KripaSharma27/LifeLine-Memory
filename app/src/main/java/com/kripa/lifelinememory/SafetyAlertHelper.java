package com.kripa.lifelinememory;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.media.AudioAttributes;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

import androidx.core.content.ContextCompat;

public final class SafetyAlertHelper {

    private static final long ALERT_TIMEOUT_MS = 120000L; // 2 minutes max
    private static final long FLASH_INTERVAL_MS = 400L;

    private static final Handler handler = new Handler(Looper.getMainLooper());

    private static Ringtone ringtone;
    private static Vibrator vibrator;
    private static CameraManager cameraManager;
    private static String cameraId;
    private static boolean flashOn = false;
    private static boolean alertRunning = false;
    private static Context appContext;

    private SafetyAlertHelper() {
    }

    private static final Runnable flashRunnable = new Runnable() {
        @Override
        public void run() {
            if (!alertRunning) {
                return;
            }
            toggleFlash();
            handler.postDelayed(this, FLASH_INTERVAL_MS);
        }
    };

    private static final Runnable stopRunnable = SafetyAlertHelper::stop;

    public static synchronized void trigger(Context context) {
        startAlert(context);
    }

    public static synchronized void findPhone(Context context) {
        startAlert(context);

        try {
            Intent intent = new Intent(context, FindMyPhoneActivity.class);
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );
            context.startActivity(intent);
        } catch (Exception ignored) {
            // Background activity restrictions handled gracefully
        }
    }

    public static synchronized void startAlert(Context context) {
        if (context == null) {
            return;
        }

        appContext = context.getApplicationContext();

        if (alertRunning) {
            startFlashIfPermitted(appContext);
            return;
        }

        alertRunning = true;

        handler.removeCallbacks(stopRunnable);
        handler.removeCallbacks(flashRunnable);

        startRingtone();
        startVibration();
        startFlashIfPermitted(appContext);

        handler.postDelayed(stopRunnable, ALERT_TIMEOUT_MS);
    }

    public static synchronized void startFlashIfPermitted(Context context) {
        if (context == null) {
            return;
        }

        appContext = context.getApplicationContext();

        if (ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.CAMERA
        ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        try {
            cameraManager = (CameraManager) appContext.getSystemService(Context.CAMERA_SERVICE);
            if (cameraManager == null) {
                return;
            }

            cameraId = findFlashCameraId(cameraManager);
            if (cameraId == null) {
                return;
            }

            if (alertRunning) {
                handler.removeCallbacks(flashRunnable);
                handler.post(flashRunnable);
            }
        } catch (Exception ignored) {
            cameraId = null;
        }
    }

    private static String findFlashCameraId(CameraManager manager) throws CameraAccessException {
        for (String id : manager.getCameraIdList()) {
            CameraCharacteristics characteristics = manager.getCameraCharacteristics(id);
            Boolean hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
            Integer facing = characteristics.get(CameraCharacteristics.LENS_FACING);

            if (Boolean.TRUE.equals(hasFlash)
                    && (facing == null || facing == CameraCharacteristics.LENS_FACING_BACK)) {
                return id;
            }
        }
        return null;
    }

    private static void startRingtone() {
        try {
            if (ringtone != null && ringtone.isPlaying()) {
                return;
            }

            Uri alertUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alertUri == null) {
                alertUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            }
            if (alertUri == null) {
                alertUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }

            if (alertUri == null) {
                return;
            }

            ringtone = RingtoneManager.getRingtone(appContext, alertUri);

            if (ringtone != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ringtone.setLooping(true);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    AudioAttributes attributes = new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build();
                    ringtone.setAudioAttributes(attributes);
                }
                ringtone.play();
            }
        } catch (Exception ignored) {
            ringtone = null;
        }
    }

    private static void startVibration() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager manager = (VibratorManager) appContext.getSystemService(
                        Context.VIBRATOR_MANAGER_SERVICE
                );
                vibrator = manager == null ? null : manager.getDefaultVibrator();
            } else {
                vibrator = (Vibrator) appContext.getSystemService(Context.VIBRATOR_SERVICE);
            }

            if (vibrator == null || !vibrator.hasVibrator()) {
                return;
            }

            long[] pattern = {0, 400, 200, 400, 200};

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0));
            } else {
                //noinspection deprecation
                vibrator.vibrate(pattern, 0);
            }
        } catch (Exception ignored) {
            vibrator = null;
        }
    }

    private static void toggleFlash() {
        if (!alertRunning || cameraManager == null || cameraId == null) {
            return;
        }

        if (ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.CAMERA
        ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        try {
            flashOn = !flashOn;
            cameraManager.setTorchMode(cameraId, flashOn);
        } catch (Exception ignored) {
            flashOn = false;
        }
    }

    public static synchronized void stop(Context context) {
        stop();
    }

    public static synchronized void stop() {
        alertRunning = false;

        handler.removeCallbacks(flashRunnable);
        handler.removeCallbacks(stopRunnable);

        if (ringtone != null) {
            try {
                if (ringtone.isPlaying()) {
                    ringtone.stop();
                }
            } catch (Exception ignored) {
            }
            ringtone = null;
        }

        if (vibrator != null) {
            try {
                vibrator.cancel();
            } catch (Exception ignored) {
            }
            vibrator = null;
        }

        if (cameraManager != null && cameraId != null) {
            try {
                cameraManager.setTorchMode(cameraId, false);
            } catch (Exception ignored) {
            }
        }

        flashOn = false;
        cameraId = null;
        cameraManager = null;
    }

    public static synchronized boolean isAlertRunning() {
        return alertRunning;
    }
}