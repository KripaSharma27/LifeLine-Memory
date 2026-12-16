package com.kripa.lifelinememory;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class EmergencyScreenActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 101;
    private TextView emergencyMessageText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_screen);

        emergencyMessageText = findViewById(R.id.emergencyMessageText);
        Button callEmergencyButton = findViewById(R.id.callEmergencyButton);
        Button shareEmergencyLocationButton = findViewById(R.id.shareEmergencyLocationButton);
        Button cancelEmergencyButton = findViewById(R.id.cancelEmergencyButton);

        if (emergencyMessageText != null) {
            emergencyMessageText.setText("EMERGENCY ALERT ACTIVATED\nProcessing automatic SMS & Calls...");
        }

        if (callEmergencyButton != null) {
            callEmergencyButton.setOnClickListener(v -> callPriorityOneContact());
        }

        if (shareEmergencyLocationButton != null) {
            shareEmergencyLocationButton.setOnClickListener(v -> checkAndExecuteEmergencyActions());
        }

        if (cancelEmergencyButton != null) {
            cancelEmergencyButton.setOnClickListener(v -> {
                Intent intent = new Intent(this, DashboardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }

        checkAndExecuteEmergencyActions();
    }

    private void checkAndExecuteEmergencyActions() {
        String[] permissions = {
                Manifest.permission.SEND_SMS,
                Manifest.permission.CALL_PHONE,
                Manifest.permission.ACCESS_FINE_LOCATION
        };

        boolean allGranted = true;
        for (String perm : permissions) {
            if (ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }

        if (allGranted) {
            executeEmergencyBroadcastAndCall();
        } else {
            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            executeEmergencyBroadcastAndCall();
        }
    }

    private void executeEmergencyBroadcastAndCall() {
        String locationUrl = getLastKnownLocationUrl();
        String message = "EMERGENCY! I need immediate help. My life or safety is in danger. Track my live location here: " + locationUrl;

        SharedPreferences contacts = getSharedPreferences("LifeLineContacts", MODE_PRIVATE);

        String phone1 = contacts.getString("contact1Phone", "");
        String phone2 = contacts.getString("contact2Phone", "");
        String phone3 = contacts.getString("contact3Phone", "");

        int smsSentCount = 0;

        try {
            SmsManager smsManager;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                smsManager = getSystemService(SmsManager.class);
            } else {
                smsManager = SmsManager.getDefault();
            }

            if (smsManager != null) {
                if (phone1 != null && !phone1.trim().isEmpty()) {
                    smsManager.sendTextMessage(phone1.trim(), null, message, null, null);
                    smsSentCount++;
                }
                if (phone2 != null && !phone2.trim().isEmpty()) {
                    smsManager.sendTextMessage(phone2.trim(), null, message, null, null);
                    smsSentCount++;
                }
                if (phone3 != null && !phone3.trim().isEmpty()) {
                    smsManager.sendTextMessage(phone3.trim(), null, message, null, null);
                    smsSentCount++;
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error sending automated SMS", Toast.LENGTH_SHORT).show();
        }

        if (emergencyMessageText != null) {
            emergencyMessageText.setText("Emergency SMS sent to " + smsSentCount + " contacts.\nCalling Priority 1 Contact...");
        }

        callPriorityOneContact();
    }

    private void callPriorityOneContact() {
        SharedPreferences contacts = getSharedPreferences("LifeLineContacts", MODE_PRIVATE);
        String phone1 = contacts.getString("contact1Phone", "");

        if (phone1 != null && !phone1.trim().isEmpty()) {
            try {
                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:" + phone1.trim()));
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                    startActivity(callIntent);
                }
            } catch (Exception e) {
                try {
                    Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                    dialIntent.setData(Uri.parse("tel:" + phone1.trim()));
                    startActivity(dialIntent);
                } catch (Exception ignored) {
                }
            }
        } else {
            Toast.makeText(this, "No Priority 1 contact phone number configured!", Toast.LENGTH_LONG).show();
        }
    }

    private String getLastKnownLocationUrl() {
        try {
            LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
            if (locationManager != null) {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                    if (location == null) {
                        location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                    }
                    if (location != null) {
                        return "https://maps.google.com/?q=" + location.getLatitude() + "," + location.getLongitude();
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return "Location unavailable";
    }
}