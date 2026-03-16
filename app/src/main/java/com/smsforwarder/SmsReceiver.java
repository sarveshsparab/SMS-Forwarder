package com.smsforwarder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SmsReceiver extends BroadcastReceiver {
    private static final String TAG = "SmsReceiver";
    private static final String SMS_RECEIVED_ACTION = "android.provider.Telephony.SMS_RECEIVED";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !SMS_RECEIVED_ACTION.equals(intent.getAction())) {
            return;
        }

        Log.d(TAG, "SMS received, processing...");

        try {
            // Check if service is enabled
            PreferencesManager prefs = new PreferencesManager(context);
            if (!prefs.isServiceEnabled()) {
                Log.d(TAG, "Service is disabled, ignoring SMS");
                return;
            }

            // Extract SMS messages from intent
            Bundle bundle = intent.getExtras();
            if (bundle == null) {
                Log.e(TAG, "Bundle is null");
                return;
            }

            Object[] pdus = (Object[]) bundle.get("pdus");
            if (pdus == null || pdus.length == 0) {
                Log.e(TAG, "No PDUs found");
                return;
            }

            // Process each SMS message
            for (Object pdu : pdus) {
                SmsMessage smsMessage = getSmsMessage(pdu, bundle);
                if (smsMessage == null) {
                    continue;
                }

                String sender = smsMessage.getDisplayOriginatingAddress();
                String messageBody = smsMessage.getMessageBody();
                long timestamp = smsMessage.getTimestampMillis();

                Log.i(TAG, "SMS from " + sender + ": " + messageBody.substring(0, Math.min(50, messageBody.length())));

                // Apply filters
                SmsFilter filter = new SmsFilter(
                    prefs.getFilterMode(),
                    prefs.getWhitelist(),
                    prefs.getBlacklist(),
                    prefs.getKeywords()
                );

                if (!filter.shouldForward(sender, messageBody)) {
                    Log.d(TAG, "SMS filtered out, not forwarding");
                    continue;
                }

                // Format timestamp
                String formattedTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    .format(new Date(timestamp));

                // Start forwarding service to send email
                Intent serviceIntent = new Intent(context, ForwardingService.class);
                serviceIntent.setAction(ForwardingService.ACTION_FORWARD_SMS);
                serviceIntent.putExtra(ForwardingService.EXTRA_SENDER, sender);
                serviceIntent.putExtra(ForwardingService.EXTRA_MESSAGE, messageBody);
                serviceIntent.putExtra(ForwardingService.EXTRA_TIMESTAMP, formattedTime);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent);
                } else {
                    context.startService(serviceIntent);
                }

                Log.d(TAG, "Forwarding service started for SMS from " + sender);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error processing SMS", e);
        }
    }

    /**
     * Get SmsMessage from PDU (handles API level differences)
     */
    private SmsMessage getSmsMessage(Object pdu, Bundle bundle) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                String format = bundle.getString("format");
                return SmsMessage.createFromPdu((byte[]) pdu, format);
            } else {
                return SmsMessage.createFromPdu((byte[]) pdu);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error creating SmsMessage", e);
            return null;
        }
    }
}
