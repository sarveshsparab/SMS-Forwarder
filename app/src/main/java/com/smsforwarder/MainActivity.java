package com.smsforwarder;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.chip.Chip;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final int PERMISSION_REQUEST_CODE = 1;

    private PreferencesManager prefsManager;

    // UI Components
    private EditText etGmailAddress;
    private EditText etGmailPassword;
    private EditText etDestinationEmail;
    private SwitchMaterial switchServiceEnabled;
    private Spinner spinnerFilterMode;
    private Chip btnWhitelist;
    private Chip btnBlacklist;
    private Chip btnKeywords;
    private Button btnBatteryOptimization;
    private Button btnTestEmail;
    private Button btnSave;
    private TextView tvStatus;
    private Button tvGithubLink;
    private Button tvLinkedinLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefsManager = new PreferencesManager(this);

        initializeViews();
        loadSettings();
        checkPermissions();
        updateServiceStatus();
    }

    private void initializeViews() {
        etGmailAddress = findViewById(R.id.etGmailAddress);
        etGmailPassword = findViewById(R.id.etGmailPassword);
        etDestinationEmail = findViewById(R.id.etDestinationEmail);
        switchServiceEnabled = findViewById(R.id.switchServiceEnabled);
        spinnerFilterMode = findViewById(R.id.spinnerFilterMode);
        btnWhitelist = findViewById(R.id.btnWhitelist);
        btnBlacklist = findViewById(R.id.btnBlacklist);
        btnKeywords = findViewById(R.id.btnKeywords);
        btnBatteryOptimization = findViewById(R.id.btnBatteryOptimization);
        btnTestEmail = findViewById(R.id.btnTestEmail);
        btnSave = findViewById(R.id.btnSave);
        tvStatus = findViewById(R.id.tvStatus);
        tvGithubLink = findViewById(R.id.tvGithubLink);
        tvLinkedinLink = findViewById(R.id.tvLinkedinLink);

        // Set up filter mode spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
            R.array.filter_modes, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilterMode.setAdapter(adapter);

        // Set up button listeners
        btnSave.setOnClickListener(v -> saveSettings());
        btnTestEmail.setOnClickListener(v -> sendTestEmail());
        btnWhitelist.setOnClickListener(v -> showListEditor("Whitelist", prefsManager.getWhitelist(), true));
        btnBlacklist.setOnClickListener(v -> showListEditor("Blacklist", prefsManager.getBlacklist(), true));
        btnKeywords.setOnClickListener(v -> showListEditor("Keywords", prefsManager.getKeywords(), false));
        btnBatteryOptimization.setOnClickListener(v -> requestBatteryOptimization());

        switchServiceEnabled.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsManager.setServiceEnabled(isChecked);
            if (isChecked) {
                startForwardingService();
            } else {
                stopForwardingService();
            }
            updateServiceStatus();
        });

        // Set up credit link listeners
        tvGithubLink.setOnClickListener(v -> openUrl("https://github.com/sarveshsparab"));
        tvLinkedinLink.setOnClickListener(v -> openUrl("https://www.linkedin.com/in/sarveshsparab/"));
    }

    private void loadSettings() {
        Log.d(TAG, "loadSettings called");
        String gmail = prefsManager.getGmailAddress();
        String dest = prefsManager.getDestinationEmail();
        Log.d(TAG, "Loading - Gmail: " + gmail + ", Dest: " + dest);
        
        etGmailAddress.setText(gmail);
        etGmailPassword.setText(prefsManager.getGmailPassword());
        etDestinationEmail.setText(dest);
        switchServiceEnabled.setChecked(prefsManager.isServiceEnabled());
        spinnerFilterMode.setSelection(prefsManager.getFilterMode());
    }

    private void saveSettings() {
        Log.d(TAG, "saveSettings called");
        String gmailAddress = etGmailAddress.getText().toString().trim();
        String gmailPassword = etGmailPassword.getText().toString().trim();
        String destinationEmail = etDestinationEmail.getText().toString().trim();
        Log.d(TAG, "Gmail: " + gmailAddress + ", Dest: " + destinationEmail);

        // Validate inputs
        if (TextUtils.isEmpty(gmailAddress) || !android.util.Patterns.EMAIL_ADDRESS.matcher(gmailAddress).matches()) {
            Toast.makeText(this, "Please enter a valid Gmail address", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(gmailPassword)) {
            Toast.makeText(this, "Please enter your Gmail app password", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(destinationEmail) || !android.util.Patterns.EMAIL_ADDRESS.matcher(destinationEmail).matches()) {
            Toast.makeText(this, "Please enter a valid destination email", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save settings
        prefsManager.setGmailAddress(gmailAddress);
        prefsManager.setGmailPassword(gmailPassword);
        prefsManager.setDestinationEmail(destinationEmail);
        prefsManager.setFilterMode(spinnerFilterMode.getSelectedItemPosition());

        Log.d(TAG, "Settings saved successfully");
        Toast.makeText(this, "Settings saved successfully", Toast.LENGTH_SHORT).show();

        // Start service if enabled
        if (prefsManager.isServiceEnabled()) {
            startForwardingService();
        }

        updateServiceStatus();
    }

    private void sendTestEmail() {
        Log.d(TAG, "sendTestEmail button clicked");

        if (!prefsManager.isConfigured()) {
            Toast.makeText(this, "Please configure and save settings first", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Toast.makeText(this, "Sending test email...", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, ForwardingService.class);
            intent.setAction(ForwardingService.ACTION_TEST_EMAIL);

            Log.d(TAG, "Starting ForwardingService with TEST_EMAIL action");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }

            Log.d(TAG, "ForwardingService started successfully");
        } catch (Exception e) {
            Log.e(TAG, "Exception starting test email service", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showListEditor(String title, Set<String> currentList, boolean isPhoneNumber) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        EditText input = new EditText(this);
        input.setHint(isPhoneNumber ? "Enter phone number or text" : "Enter keyword");
        layout.addView(input);

        TextView tvCurrent = new TextView(this);
        tvCurrent.setPadding(0, 20, 0, 0);
        if (currentList.isEmpty()) {
            tvCurrent.setText("Current list: (empty)");
        } else {
            tvCurrent.setText("Current list:\n" + TextUtils.join("\n", currentList));
        }
        layout.addView(tvCurrent);

        builder.setView(layout);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String item = input.getText().toString().trim();
            if (!TextUtils.isEmpty(item)) {
                Set<String> updatedList = new HashSet<>(currentList);
                updatedList.add(item);

                if (title.equals("Whitelist")) {
                    prefsManager.setWhitelist(updatedList);
                } else if (title.equals("Blacklist")) {
                    prefsManager.setBlacklist(updatedList);
                } else if (title.equals("Keywords")) {
                    prefsManager.setKeywords(updatedList);
                }

                Toast.makeText(this, "Added to " + title, Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNeutralButton("Clear All", (dialog, which) -> {
            if (title.equals("Whitelist")) {
                prefsManager.setWhitelist(new HashSet<>());
            } else if (title.equals("Blacklist")) {
                prefsManager.setBlacklist(new HashSet<>());
            } else if (title.equals("Keywords")) {
                prefsManager.setKeywords(new HashSet<>());
            }
            Toast.makeText(this, title + " cleared", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void requestBatteryOptimization() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            String packageName = getPackageName();

            if (pm != null && !pm.isIgnoringBatteryOptimizations(packageName)) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                intent.setData(Uri.parse("package:" + packageName));
                startActivity(intent);
                prefsManager.setBatteryOptimizationRequested(true);
            } else {
                Toast.makeText(this, "Battery optimization already disabled", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Battery optimization not available on this Android version", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkPermissions() {
        List<String> permissionsNeeded = new ArrayList<>();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
            != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.RECEIVE_SMS);
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
            != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.READ_SMS);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS);
            }
        }

        if (!permissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                permissionsNeeded.toArray(new String[0]),
                PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                          @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                Toast.makeText(this, "All permissions granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Some permissions were denied. App may not work correctly.",
                    Toast.LENGTH_LONG).show();
            }

            updateServiceStatus();
        }
    }

    private void startForwardingService() {
        if (!prefsManager.isConfigured()) {
            Toast.makeText(this, "Please configure settings first", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, ForwardingService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }

    private void stopForwardingService() {
        Intent intent = new Intent(this, ForwardingService.class);
        stopService(intent);
    }

    private void updateServiceStatus() {
        boolean hasPermissions = ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
            == PackageManager.PERMISSION_GRANTED;
        boolean isConfigured = prefsManager.isConfigured();
        boolean isEnabled = prefsManager.isServiceEnabled();

        StringBuilder status = new StringBuilder();
        status.append("Status: ");

        if (!hasPermissions) {
            status.append("❌ Missing permissions");
        } else if (!isConfigured) {
            status.append("⚠️ Not configured");
        } else if (!isEnabled) {
            status.append("⏸️ Disabled");
        } else {
            status.append("✅ Active");
        }

        tvStatus.setText(status.toString());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateServiceStatus();
    }

    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open link", Toast.LENGTH_SHORT).show();
        }
    }
}
