package com.smsforwarder;

import android.util.Log;

import java.util.Set;

public class SmsFilter {
    private static final String TAG = "SmsFilter";

    private final int filterMode;
    private final Set<String> whitelist;
    private final Set<String> blacklist;
    private final Set<String> keywords;

    public SmsFilter(int filterMode, Set<String> whitelist, Set<String> blacklist, Set<String> keywords) {
        this.filterMode = filterMode;
        this.whitelist = whitelist;
        this.blacklist = blacklist;
        this.keywords = keywords;
    }

    /**
     * Determine if an SMS should be forwarded based on filter settings
     *
     * @param sender Phone number of SMS sender
     * @param message SMS message body
     * @return true if SMS should be forwarded, false otherwise
     */
    public boolean shouldForward(String sender, String message) {
        switch (filterMode) {
            case PreferencesManager.FILTER_ALL:
                // Forward all messages
                Log.d(TAG, "Filter mode: ALL - forwarding message from " + sender);
                return true;

            case PreferencesManager.FILTER_WHITELIST:
                // Only forward if sender is in whitelist OR message contains keyword
                boolean inWhitelist = isNumberInList(sender, whitelist);
                boolean hasKeyword = containsKeyword(message);

                if (inWhitelist || hasKeyword) {
                    Log.d(TAG, "Filter mode: WHITELIST - forwarding message from " + sender +
                        " (in whitelist: " + inWhitelist + ", has keyword: " + hasKeyword + ")");
                    return true;
                } else {
                    Log.d(TAG, "Filter mode: WHITELIST - blocking message from " + sender);
                    return false;
                }

            case PreferencesManager.FILTER_BLACKLIST:
                // Forward unless sender is in blacklist AND message doesn't contain important keyword
                boolean inBlacklist = isNumberInList(sender, blacklist);
                boolean hasImportantKeyword = containsKeyword(message);

                if (inBlacklist && !hasImportantKeyword) {
                    Log.d(TAG, "Filter mode: BLACKLIST - blocking message from " + sender);
                    return false;
                } else {
                    Log.d(TAG, "Filter mode: BLACKLIST - forwarding message from " + sender +
                        " (in blacklist: " + inBlacklist + ", has keyword: " + hasImportantKeyword + ")");
                    return true;
                }

            default:
                return true;
        }
    }

    /**
     * Check if a phone number is in a list (supports partial matching)
     */
    private boolean isNumberInList(String number, Set<String> list) {
        if (list == null || list.isEmpty()) {
            return false;
        }

        // Normalize number (remove spaces, dashes, etc.)
        String normalizedNumber = normalizePhoneNumber(number);

        for (String listNumber : list) {
            String normalizedListNumber = normalizePhoneNumber(listNumber);

            // Check if numbers match (either exact or partial match)
            if (normalizedNumber.contains(normalizedListNumber) ||
                normalizedListNumber.contains(normalizedNumber)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Check if message contains any of the configured keywords (case-insensitive)
     */
    private boolean containsKeyword(String message) {
        if (keywords == null || keywords.isEmpty()) {
            return false;
        }

        String lowerMessage = message.toLowerCase();
        for (String keyword : keywords) {
            if (lowerMessage.contains(keyword.toLowerCase().trim())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Normalize phone number by removing non-digit characters
     */
    private String normalizePhoneNumber(String number) {
        return number.replaceAll("[^0-9+]", "");
    }
}
