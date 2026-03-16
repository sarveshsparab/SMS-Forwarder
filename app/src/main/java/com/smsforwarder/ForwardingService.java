package com.smsforwarder;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import java.util.concurrent.LinkedBlockingQueue;

public class ForwardingService extends Service {
    private static final String TAG = "ForwardingService";
    private static final String CHANNEL_ID = "SmsForwarderChannel";
    private static final int NOTIFICATION_ID = 1;

    public static final String ACTION_FORWARD_SMS = "com.smsforwarder.FORWARD_SMS";
    public static final String ACTION_TEST_EMAIL = "com.smsforwarder.TEST_EMAIL";
    public static final String EXTRA_SENDER = "sender";
    public static final String EXTRA_MESSAGE = "message";
    public static final String EXTRA_TIMESTAMP = "timestamp";

    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final int RETRY_DELAY_MS = 2000; // 2 seconds

    private PreferencesManager prefsManager;
    private ServiceHandler serviceHandler;
    private HandlerThread handlerThread;
    private LinkedBlockingQueue<SmsData> smsQueue;
    private volatile boolean isRunning = false;

    private static class SmsData {
        String sender;
        String message;
        String timestamp;

        SmsData(String sender, String message, String timestamp) {
            this.sender = sender;
            this.message = message;
            this.timestamp = timestamp;
        }
    }

    private final class ServiceHandler extends Handler {
        public ServiceHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(Message msg) {
            processSmsQueue();
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Service created");

        prefsManager = new PreferencesManager(this);
        smsQueue = new LinkedBlockingQueue<>();

        // Create background thread for email sending
        handlerThread = new HandlerThread("SmsForwardingThread");
        handlerThread.start();
        serviceHandler = new ServiceHandler(handlerThread.getLooper());

        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createNotification("SMS Forwarder is running", 0));

        isRunning = true;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            return START_STICKY;
        }

        String action = intent.getAction();
        Log.d(TAG, "onStartCommand with action: " + action);

        if (ACTION_FORWARD_SMS.equals(action)) {
            String sender = intent.getStringExtra(EXTRA_SENDER);
            String message = intent.getStringExtra(EXTRA_MESSAGE);
            String timestamp = intent.getStringExtra(EXTRA_TIMESTAMP);

            if (sender != null && message != null && timestamp != null) {
                smsQueue.offer(new SmsData(sender, message, timestamp));
                serviceHandler.sendEmptyMessage(0);
                Log.d(TAG, "SMS queued for forwarding from " + sender);
            }
        } else if (ACTION_TEST_EMAIL.equals(action)) {
            // Send test email in background
            new Thread(() -> sendTestEmail()).start();
        }

        return START_STICKY;
    }

    private void processSmsQueue() {
        while (!smsQueue.isEmpty() && isRunning) {
            SmsData sms = smsQueue.poll();
            if (sms != null) {
                sendEmailWithRetry(sms);
            }
        }
    }

    private void sendEmailWithRetry(SmsData sms) {
        if (!prefsManager.isConfigured()) {
            Log.e(TAG, "Service not configured, cannot send email");
            updateNotification("Error: Service not configured", 0);
            return;
        }

        String gmailAddress = prefsManager.getGmailAddress();
        String gmailPassword = prefsManager.getGmailPassword();
        String destinationEmail = prefsManager.getDestinationEmail();

        EmailSender sender = new EmailSender(gmailAddress, gmailPassword);

        for (int attempt = 1; attempt <= MAX_RETRY_ATTEMPTS; attempt++) {
            Log.d(TAG, "Attempting to send email (attempt " + attempt + "/" + MAX_RETRY_ATTEMPTS + ")");
            updateNotification("Sending email... (attempt " + attempt + ")", smsQueue.size());

            boolean success = sender.sendEmail(destinationEmail, sms.sender, sms.message, sms.timestamp);

            if (success) {
                Log.i(TAG, "Email sent successfully for SMS from " + sms.sender);
                updateNotification("Email sent successfully", smsQueue.size());
                return;
            } else {
                Log.w(TAG, "Failed to send email (attempt " + attempt + "/" + MAX_RETRY_ATTEMPTS + ")");

                if (attempt < MAX_RETRY_ATTEMPTS) {
                    // Wait before retry with exponential backoff
                    try {
                        Thread.sleep(RETRY_DELAY_MS * attempt);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        Log.e(TAG, "Failed to send email after " + MAX_RETRY_ATTEMPTS + " attempts");
        updateNotification("Failed to send email for SMS from " + sms.sender, smsQueue.size());
    }

    private void sendTestEmail() {
        Log.d(TAG, "sendTestEmail called");

        if (!prefsManager.isConfigured()) {
            Log.e(TAG, "Service not configured, cannot send test email");
            updateNotification("Error: Not configured", 0);
            return;
        }

        try {
            updateNotification("Sending test email...", 0);

            String gmailAddress = prefsManager.getGmailAddress();
            String gmailPassword = prefsManager.getGmailPassword();
            String destinationEmail = prefsManager.getDestinationEmail();

            Log.d(TAG, "Sending test email from " + gmailAddress + " to " + destinationEmail);

            EmailSender sender = new EmailSender(gmailAddress, gmailPassword);
            boolean success = sender.sendTestEmail(destinationEmail);

            if (success) {
                Log.i(TAG, "Test email sent successfully");
                updateNotification("Test email sent successfully", 0);
            } else {
                Log.e(TAG, "Failed to send test email");
                updateNotification("Failed to send test email", 0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception in sendTestEmail", e);
            updateNotification("Error: " + e.getMessage(), 0);
        }

        // Reset notification after 5 seconds
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            updateNotification("SMS Forwarder is running", 0);
        }, 5000);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "SMS Forwarder Service",
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Keeps SMS forwarding service running");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification createNotification(String text, int queueSize) {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ?
                PendingIntent.FLAG_IMMUTABLE : 0
        );

        String contentText = text;
        if (queueSize > 0) {
            contentText += " (" + queueSize + " in queue)";
        }

        return new NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("SMS Forwarder")
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build();
    }

    private void updateNotification(String text, int queueSize) {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, createNotification(text, queueSize));
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "Service destroyed");
        isRunning = false;

        if (handlerThread != null) {
            handlerThread.quitSafely();
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
