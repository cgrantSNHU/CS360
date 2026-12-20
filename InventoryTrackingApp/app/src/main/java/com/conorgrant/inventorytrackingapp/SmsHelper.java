package com.conorgrant.inventorytrackingapp;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.SmsManager;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
public class SmsHelper {
    public static final String PREFS = "settings";
    public static final String KEY_ENABLED = "alerts_enabled";
    public static final String KEY_PHONE = "phone";
    public static final String KEY_THRESHOLD = "threshold";

    public static boolean hasPermission(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static int getThreshold(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getInt(KEY_THRESHOLD, 5);
    }

    public static void sendLowInventoryAlert(Context context, Item item) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        // Three gates. If any fails, do nothing and the rest of the app is unaffected.
        if (!prefs.getBoolean(KEY_ENABLED, false)) return;
        if (!hasPermission(context)) return;
        String phone = prefs.getString(KEY_PHONE, "");
        if (phone.isEmpty()) return;

        String message = "Low inventory: " + item.getName()
                + " has " + item.getQuantity() + " left.";

        try {
            SmsManager sms;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                sms = context.getSystemService(SmsManager.class);
            } else {
                sms = SmsManager.getDefault();
            }
            if (sms == null) return;
            sms.sendTextMessage(phone, null, message, null, null);
            Toast.makeText(context, "Low inventory alert sent", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(context, "Could not send SMS alert", Toast.LENGTH_SHORT).show();
        }
    }
}
