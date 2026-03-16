package com.smsforwarder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public class BootReceiver extends BroadcastReceiver {
    private static final String TAG = "BootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) {
            return;
        }

        String action = intent.getAction();
        Log.d(TAG, "Received action: " + action);

        if (Intent.ACTION_BOOT_COMPLETED.equals(action) ||
            "android.intent.action.QUICKBOOT_POWERON".equals(action)) {

            // Check if service is enabled in preferences
            PreferencesManager prefs = new PreferencesManager(context);
            if (!prefs.isServiceEnabled()) {
                Log.d(TAG, "Service is disabled, not starting");
                return;
            }

            if (!prefs.isConfigured()) {
                Log.d(TAG, "Service not configured, not starting");
                return;
            }

            // Start the forwarding service
            Intent serviceIntent = new Intent(context, ForwardingService.class);
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent);
                } else {
                    context.startService(serviceIntent);
                }
                Log.i(TAG, "ForwardingService started after boot");
            } catch (Exception e) {
                Log.e(TAG, "Failed to start service after boot", e);
            }
        }
    }
}
