// NotificationsActivity.java
/* SMS alert settings. Requests permission and saves the user's alert preferences. */
package com.conorgrant.inventorytrackingapp;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;


public class NotificationsActivity extends AppCompatActivity{
    private TextView statusText;
    private Button requestButton;
    private Switch alertsSwitch;
    private EditText phoneInput, thresholdInput;
    private boolean permanentlyDenied = false;

    private ActivityResultLauncher<String> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        statusText = findViewById(R.id.smsPermissionStatus);
        requestButton = findViewById(R.id.buttonRequestPermission);
        alertsSwitch = findViewById(R.id.switchLowInventoryAlerts);
        phoneInput = findViewById(R.id.phoneNumber);
        thresholdInput = findViewById(R.id.lowInventoryThreshold);

        // Registered once; the callback runs when the user answers the system dialog
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), granted -> {
                    if (!granted) {
                        permanentlyDenied = !shouldShowRequestPermissionRationale(
                                Manifest.permission.SEND_SMS);
                        Toast.makeText(this,
                                "SMS alerts are off. The rest of the app works normally.",
                                Toast.LENGTH_LONG).show();
                    }
                    updatePermissionUi();
                });

        // Load saved settings
        SharedPreferences prefs = getSharedPreferences(SmsHelper.PREFS, MODE_PRIVATE);
        phoneInput.setText(prefs.getString(SmsHelper.KEY_PHONE, ""));
        thresholdInput.setText(String.valueOf(prefs.getInt(SmsHelper.KEY_THRESHOLD, 5)));
        alertsSwitch.setChecked(prefs.getBoolean(SmsHelper.KEY_ENABLED, false));

        requestButton.setOnClickListener(v -> {
            if (permanentlyDenied) {
                openAppSettings();
            } else {
                permissionLauncher.launch(Manifest.permission.SEND_SMS);
            }
        });

        findViewById(R.id.buttonSaveSettings).setOnClickListener(v -> saveSettings());

        updatePermissionUi();
    }

    // The user may have changed the permission in system settings while we were away
    @Override
    protected void onResume() {
        super.onResume();
        updatePermissionUi();
    }

    private void updatePermissionUi() {
        if (SmsHelper.hasPermission(this)) {
            permanentlyDenied = false;
            statusText.setText("SMS Permission: Granted");
            requestButton.setEnabled(false);
            alertsSwitch.setEnabled(true);
        } else {
            statusText.setText("SMS Permission: Not Granted (alerts unavailable)");
            requestButton.setEnabled(true);
            requestButton.setText(permanentlyDenied
                    ? "Open App Settings" : "Request SMS Permission");
            alertsSwitch.setChecked(false);
            alertsSwitch.setEnabled(false);
        }
    }

    private void saveSettings() {
        String phone = phoneInput.getText().toString().trim();
        int threshold;
        try {
            threshold = Integer.parseInt(thresholdInput.getText().toString().trim());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid threshold", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean enabled = alertsSwitch.isChecked();
        if (enabled && phone.isEmpty()) {
            Toast.makeText(this, "Enter a phone number to receive alerts",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        getSharedPreferences(SmsHelper.PREFS, MODE_PRIVATE).edit()
                .putBoolean(SmsHelper.KEY_ENABLED, enabled)
                .putString(SmsHelper.KEY_PHONE, phone)
                .putInt(SmsHelper.KEY_THRESHOLD, threshold)
                .apply();

        Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.fromParts("package", getPackageName(), null));
        startActivity(intent);
    }
}
