package com.smsforwarder;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public class PreferencesManager {
    private static final String TAG = "PreferencesManager";
    private static final String PREF_NAME = "SmsForwarderPrefs";
    private static final String KEY_GMAIL_ADDRESS = "gmail_address";
    private static final String KEY_GMAIL_PASSWORD = "gmail_password";
    private static final String KEY_DESTINATION_EMAIL = "destination_email";
    private static final String KEY_SERVICE_ENABLED = "service_enabled";
    private static final String KEY_FILTER_MODE = "filter_mode";
    private static final String KEY_WHITELIST = "whitelist";
    private static final String KEY_BLACKLIST = "blacklist";
    private static final String KEY_KEYWORDS = "keywords";
    private static final String KEY_BATTERY_OPTIMIZATION_REQUESTED = "battery_opt_requested";

    public static final int FILTER_ALL = 0;
    public static final int FILTER_WHITELIST = 1;
    public static final int FILTER_BLACKLIST = 2;

    private final SharedPreferences prefs;

    public PreferencesManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Gmail Settings
    public void setGmailAddress(String email) {
        Log.d(TAG, "Setting Gmail address: " + email);
        prefs.edit().putString(KEY_GMAIL_ADDRESS, email).commit();
        Log.d(TAG, "Gmail address saved: " + prefs.getString(KEY_GMAIL_ADDRESS, "NONE"));
    }

    public String getGmailAddress() {
        return prefs.getString(KEY_GMAIL_ADDRESS, "");
    }

    public void setGmailPassword(String password) {
        // Simple encoding (not encryption, just obfuscation)
        Log.d(TAG, "Setting Gmail password (length: " + password.length() + ")");
        String encoded = Base64.encodeToString(password.getBytes(StandardCharsets.UTF_8), Base64.DEFAULT);
        prefs.edit().putString(KEY_GMAIL_PASSWORD, encoded).commit();
        Log.d(TAG, "Password saved");
    }

    public String getGmailPassword() {
        String encoded = prefs.getString(KEY_GMAIL_PASSWORD, "");
        if (encoded.isEmpty()) return "";
        try {
            return new String(Base64.decode(encoded, Base64.DEFAULT), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }

    // Destination Email
    public void setDestinationEmail(String email) {
        Log.d(TAG, "Setting destination email: " + email);
        prefs.edit().putString(KEY_DESTINATION_EMAIL, email).commit();
        Log.d(TAG, "Destination email saved");
    }

    public String getDestinationEmail() {
        return prefs.getString(KEY_DESTINATION_EMAIL, "");
    }

    // Service Status
    public void setServiceEnabled(boolean enabled) {
        Log.d(TAG, "Setting service enabled: " + enabled);
        prefs.edit().putBoolean(KEY_SERVICE_ENABLED, enabled).commit();
    }

    public boolean isServiceEnabled() {
        return prefs.getBoolean(KEY_SERVICE_ENABLED, true); // Default enabled
    }

    // Filter Settings
    public void setFilterMode(int mode) {
        Log.d(TAG, "Setting filter mode: " + mode);
        prefs.edit().putInt(KEY_FILTER_MODE, mode).commit();
    }

    public int getFilterMode() {
        return prefs.getInt(KEY_FILTER_MODE, FILTER_ALL);
    }

    public void setWhitelist(Set<String> numbers) {
        Log.d(TAG, "Setting whitelist, size: " + numbers.size());
        prefs.edit().putStringSet(KEY_WHITELIST, new HashSet<>(numbers)).commit();
    }

    public Set<String> getWhitelist() {
        return new HashSet<>(prefs.getStringSet(KEY_WHITELIST, new HashSet<String>()));
    }

    public void setBlacklist(Set<String> numbers) {
        Log.d(TAG, "Setting blacklist, size: " + numbers.size());
        prefs.edit().putStringSet(KEY_BLACKLIST, new HashSet<>(numbers)).commit();
    }

    public Set<String> getBlacklist() {
        return new HashSet<>(prefs.getStringSet(KEY_BLACKLIST, new HashSet<String>()));
    }

    public void setKeywords(Set<String> keywords) {
        Log.d(TAG, "Setting keywords, size: " + keywords.size());
        prefs.edit().putStringSet(KEY_KEYWORDS, new HashSet<>(keywords)).commit();
    }

    public Set<String> getKeywords() {
        return new HashSet<>(prefs.getStringSet(KEY_KEYWORDS, new HashSet<String>()));
    }

    // Battery Optimization
    public void setBatteryOptimizationRequested(boolean requested) {
        prefs.edit().putBoolean(KEY_BATTERY_OPTIMIZATION_REQUESTED, requested).commit();
    }

    public boolean isBatteryOptimizationRequested() {
        return prefs.getBoolean(KEY_BATTERY_OPTIMIZATION_REQUESTED, false);
    }

    // Validation
    public boolean isConfigured() {
        return !getGmailAddress().isEmpty()
            && !getGmailPassword().isEmpty()
            && !getDestinationEmail().isEmpty();
    }
}
