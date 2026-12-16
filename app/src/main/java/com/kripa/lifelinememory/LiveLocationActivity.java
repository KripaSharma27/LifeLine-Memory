package com.kripa.lifelinememory;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.CurrentLocationRequest;
import com.google.android.gms.location.Priority;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LiveLocationActivity extends AppCompatActivity {

    private TextView locationStatusText;
    private Button getLocationButton;
    private Button shareLocationButton;

    private FusedLocationProviderClient locationClient;
    private Location lastLocation;
    private CancellationTokenSource cancellationTokenSource;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        boolean granted =
                                Boolean.TRUE.equals(result.get(
                                        Manifest.permission.ACCESS_FINE_LOCATION))
                                        || Boolean.TRUE.equals(result.get(
                                        Manifest.permission.ACCESS_COARSE_LOCATION));

                        if (granted) {
                            fetchLocation();
                        } else {
                            locationStatusText.setText(
                                    "Location permission denied. Please allow location access.");
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_location);

        locationStatusText = findViewById(R.id.locationStatusText);
        getLocationButton = findViewById(R.id.getLocationButton);
        shareLocationButton = findViewById(R.id.shareLocationButton);

        locationClient = LocationServices.getFusedLocationProviderClient(this);

        getLocationButton.setOnClickListener(v -> requestLocation());
        shareLocationButton.setOnClickListener(v -> shareLocation());
    }

    private void requestLocation() {
        boolean fineGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (fineGranted || coarseGranted) {
            fetchLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void fetchLocation() {
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        locationStatusText.setText("Getting your current location...");
        getLocationButton.setEnabled(false);

        if (cancellationTokenSource != null) {
            cancellationTokenSource.cancel();
        }

        cancellationTokenSource = new CancellationTokenSource();

        CurrentLocationRequest request =
                new CurrentLocationRequest.Builder()
                        .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                        .setMaxUpdateAgeMillis(0)
                        .setDurationMillis(20000)
                        .build();

        try {
            locationClient.getCurrentLocation(
                            request, cancellationTokenSource.getToken())
                    .addOnSuccessListener(this, location -> {
                        getLocationButton.setEnabled(true);

                        if (location == null) {
                            lastLocation = null;
                            locationStatusText.setText(
                                    "Could not get a fresh location.\n\n"
                                            + "Check that your phone's Location setting is on "
                                            + "and try again.");
                            return;
                        }

                        lastLocation = location;

                        String time = new SimpleDateFormat(
                                "dd MMM yyyy, hh:mm:ss a",
                                Locale.getDefault())
                                .format(new Date(location.getTime()));

                        locationStatusText.setText(
                                "CURRENT LOCATION\n\n"
                                        + "Latitude: " + location.getLatitude()
                                        + "\nLongitude: " + location.getLongitude()
                                        + "\nAccuracy: approximately "
                                        + location.getAccuracy() + " metres"
                                        + "\nTime: " + time);
                    })
                    .addOnFailureListener(this, error -> {
                        getLocationButton.setEnabled(true);
                        lastLocation = null;
                        locationStatusText.setText(
                                "Unable to get location. Please try again.");
                    });
        } catch (SecurityException e) {
            getLocationButton.setEnabled(true);
            locationStatusText.setText(
                    "Location permission is required.");
        }
    }

    private void shareLocation() {
        if (lastLocation == null) {
            Toast.makeText(this,
                    "Get your current location first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String mapUrl = "https://maps.google.com/?q="
                + lastLocation.getLatitude() + ","
                + lastLocation.getLongitude();

        String message = "My current location:\n" + mapUrl
                + "\nAccuracy: approximately "
                + lastLocation.getAccuracy() + " metres.";

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, message);

        startActivity(Intent.createChooser(
                shareIntent, "Share my location"));
    }

    @Override
    protected void onDestroy() {
        if (cancellationTokenSource != null) {
            cancellationTokenSource.cancel();
        }
        super.onDestroy();
    }
}
