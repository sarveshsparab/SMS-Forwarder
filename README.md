# SMS Forwarder for Android

An Android application that automatically forwards all incoming SMS messages to a configured email address in real-time. Perfect for keeping a spare phone at home while staying connected to time-sensitive messages like bank OTPs and service notifications.

## Features

- ✅ **Real-time SMS forwarding** - Messages are forwarded immediately upon receipt
- ✅ **Gmail SMTP integration** - Uses your Gmail account to send emails (completely free)
- ✅ **Configurable filters** - Choose to forward all SMS or filter by whitelist/blacklist/keywords
- ✅ **Persistent background service** - Keeps running even when the app is closed
- ✅ **Auto-start on boot** - Automatically starts forwarding after device restart
- ✅ **Retry mechanism** - Automatically retries failed email sends (up to 3 attempts)
- ✅ **Battery optimized** - Designed to minimize battery drain
- ✅ **Simple UI** - Easy-to-use settings interface

## Architecture

### Core Components

```
┌─────────────────────────────────────────────────────────────┐
│                      SMS Forwarder App                       │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌─────────────┐      ┌──────────────┐     ┌─────────────┐ │
│  │             │      │              │     │             │ │
│  │  SmsReceiver├─────>│ SmsFilter    ├────>│ Forwarding  │ │
│  │ (Broadcast) │      │              │     │  Service    │ │
│  │             │      │              │     │ (Foreground)│ │
│  └─────────────┘      └──────────────┘     └──────┬──────┘ │
│         ▲                                          │        │
│         │                                          ▼        │
│  ┌──────┴──────┐                          ┌────────────┐   │
│  │             │                          │            │   │
│  │BootReceiver │                          │EmailSender │   │
│  │ (Auto-start)│                          │ (SMTP)     │   │
│  │             │                          │            │   │
│  └─────────────┘                          └──────┬─────┘   │
│                                                   │         │
│  ┌──────────────────────────────────────────────┐│         │
│  │         PreferencesManager                   ││         │
│  │  (Settings Storage & Configuration)          ││         │
│  └──────────────────────────────────────────────┘│         │
│                                                   ▼         │
└───────────────────────────────────────────────────────────┘
                                                    │
                                                    ▼
                                            Gmail SMTP Server
                                                    │
                                                    ▼
                                            Destination Email
```

### Component Descriptions

1. **SmsReceiver** - BroadcastReceiver that intercepts incoming SMS messages with highest priority
2. **SmsFilter** - Applies filtering rules (all/whitelist/blacklist/keywords) to determine if SMS should be forwarded
3. **ForwardingService** - ForegroundService that manages the SMS queue and sends emails in the background
4. **EmailSender** - Handles SMTP connection to Gmail and sends formatted emails
5. **PreferencesManager** - Manages all app settings using SharedPreferences
6. **BootReceiver** - Auto-starts the service when device boots
7. **MainActivity** - User interface for configuration

### How It Works

1. When an SMS arrives, Android broadcasts `SMS_RECEIVED` intent
2. **SmsReceiver** intercepts it and extracts sender, message, and timestamp
3. **SmsFilter** checks if the message should be forwarded based on filter settings
4. If yes, **SmsReceiver** starts **ForwardingService** with SMS data
5. **ForwardingService** queues the SMS and processes it in a background thread
6. **EmailSender** connects to Gmail SMTP and sends the email
7. If sending fails, it retries up to 3 times with exponential backoff
8. The notification shows the current status and queue size

## Setup Guide

### Prerequisites

- Android device running Android 14 (SDK 34) or higher
- Gmail account for sending emails
- Destination email address (can be any email)

### Step 1: Create Gmail App Password

**IMPORTANT:** You cannot use your regular Gmail password. You must create an "App Password".

1. Go to your Google Account: https://myaccount.google.com/
2. Navigate to **Security** → **2-Step Verification** (you must enable this first if not already enabled)
3. Scroll down to **App passwords**
4. Click **App passwords** (you may need to sign in again)
5. In the "Select app" dropdown, choose **Mail**
6. In the "Select device" dropdown, choose **Other (Custom name)**
7. Enter "SMS Forwarder" as the name
8. Click **Generate**
9. Google will display a 16-character password (e.g., `abcd efgh ijkl mnop`)
10. **Copy this password** - you'll need it in the app

> **Note:** This app password is specifically for the SMS Forwarder app and can be revoked anytime from your Google Account settings.

### Step 2: Install the App

1. Build the APK:
   ```bash
   ./gradlew assembleDebug
   ```

2. Install on your Android device:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

   Or transfer the APK file to your phone and install manually.

### Step 3: Configure the App

1. **Launch the app** - Open "SMS Forwarder" on your device

2. **Grant permissions** - The app will request:
   - 📱 **Receive SMS** - To intercept incoming messages
   - 📱 **Read SMS** - To read message content
   - 🔔 **Notifications** - To show foreground service notification (Android 13+)

   Tap **Allow** for all permissions.

3. **Enter Gmail credentials:**
   - **Gmail Address**: Your Gmail address (e.g., `yourname@gmail.com`)
   - **Gmail App Password**: The 16-character password you generated (paste without spaces)
   - **Destination Email**: Where SMS should be forwarded (can be the same Gmail or any other email)

4. **Configure filters** (optional):
   - **Filter Mode**: Choose from:
     - `Forward All SMS` - Forwards every SMS (default)
     - `Forward Only Whitelist` - Only forwards SMS from numbers/keywords in whitelist
     - `Forward All Except Blacklist` - Forwards all except blacklisted numbers

   - **Manage Whitelist/Blacklist**: Add phone numbers or partial numbers
   - **Manage Keywords**: Add keywords to filter messages (e.g., "OTP", "bank", "verification")

5. **Disable battery optimization:**
   - Tap **Disable Battery Optimization** button
   - When prompted, select **Allow** to let the app run unrestricted in the background
   - This ensures SMS are forwarded even when the phone is idle

6. **Enable the service:**
   - Toggle **Enable SMS Forwarding** to ON (it's ON by default)

7. **Save settings:**
   - Tap **Save Settings** button
   - You should see status change to "✅ Active"

8. **Test the configuration:**
   - Tap **Send Test Email** button
   - Check your destination email inbox
   - You should receive a test email within a few seconds

### Step 4: Verify Auto-Start on Boot

1. Restart your Android device
2. After boot, the SMS Forwarder service should start automatically
3. You should see a persistent notification: "SMS Forwarder is running"
4. Open the app to verify status is "✅ Active"

## Usage

Once configured, the app works completely automatically:

1. **Keep the phone connected to WiFi** (or mobile data)
2. When an SMS arrives, you'll receive an email with:
   - **Subject**: "SMS from [phone number]"
   - **Body**:
     ```
     You received a new SMS:

     From: +1234567890
     Time: 2026-03-15 14:30:45
     Message:
     Your bank OTP is 123456. Valid for 5 minutes.
     ```

3. **Monitor the notification** to see:
   - Current status (e.g., "Email sent successfully")
   - Queue size (if multiple SMS are being processed)

## Filter Configuration Examples

### Example 1: Forward All Messages
- **Filter Mode**: Forward All SMS
- No need to configure whitelist/blacklist/keywords

### Example 2: Only Bank & Service Messages
- **Filter Mode**: Forward Only Whitelist
- **Keywords**: Add: `OTP`, `bank`, `verification`, `code`, `password`
- This will forward any SMS containing these keywords

### Example 3: Block Promotional Messages
- **Filter Mode**: Forward All Except Blacklist
- **Blacklist**: Add promotional sender numbers like `DM-PROMO`, `VM-OFFER`
- All messages except from these senders will be forwarded

### Example 4: Specific Bank Only
- **Filter Mode**: Forward Only Whitelist
- **Whitelist**: Add your bank's SMS sender (e.g., `HDFC`, `ICICI`, `SBIINB`)
- Only messages from these senders will be forwarded

## Troubleshooting

### Emails not being sent

1. **Check credentials:**
   - Verify Gmail address is correct
   - Ensure you're using App Password (not regular password)
   - App password should be 16 characters

2. **Check internet connection:**
   - Ensure device has WiFi or mobile data
   - Try sending a test email

3. **Check Gmail SMTP access:**
   - Make sure "Less secure app access" is NOT needed (App Passwords work with secure apps)
   - Verify 2-Step Verification is enabled on your Google Account

4. **Check app logs:**
   - Connect device via USB
   - Run: `adb logcat -s EmailSender ForwardingService`

### SMS not being intercepted

1. **Check permissions:**
   - Go to Android Settings → Apps → SMS Forwarder → Permissions
   - Ensure SMS and Notifications are allowed

2. **Check if service is running:**
   - Open the app and verify status is "✅ Active"
   - Check if notification is visible

3. **Check filter settings:**
   - If using whitelist/blacklist, verify sender is not being filtered out

### Service stops after some time

1. **Disable battery optimization:**
   - Open the app and tap "Disable Battery Optimization"
   - Or manually: Settings → Apps → SMS Forwarder → Battery → Unrestricted

2. **Check auto-start settings** (varies by manufacturer):
   - **Xiaomi/MIUI**: Security → Permissions → Autostart → Enable for SMS Forwarder
   - **Huawei/EMUI**: Phone Manager → Protected Apps → Enable SMS Forwarder
   - **OnePlus/OxygenOS**: Battery → Battery Optimization → SMS Forwarder → Don't optimize
   - **Samsung**: Device Care → Battery → Background usage limits → Never sleeping apps → Add SMS Forwarder

### Test email works but real SMS don't forward

1. **Check SmsReceiver:**
   - Run: `adb logcat -s SmsReceiver`
   - Send yourself a test SMS
   - Verify logs show "SMS received, processing..."

2. **Check filters:**
   - Temporarily set Filter Mode to "Forward All SMS"
   - Test if SMS gets forwarded

## Security & Privacy

- **Credentials storage**: Gmail password is Base64 encoded (obfuscated) in SharedPreferences. For better security, consider using Android Keystore in production.
- **Permissions**: App only requests essential permissions (SMS, Internet, Notifications)
- **Data transmission**: Emails are sent via TLS-encrypted SMTP connection
- **No external servers**: All processing happens on-device; no third-party services involved

## Limitations

- Requires constant internet connection (WiFi or mobile data)
- Email delivery may have slight delay (usually < 5 seconds)
- Gmail has sending limits (500 emails/day for free accounts)
- Does not forward MMS (multimedia messages)

## Battery Usage

The app is designed to be battery-efficient:
- Uses Android's native SMS broadcast (no polling)
- ForegroundService only processes when SMS arrives
- Background thread handles email sending asynchronously
- Minimal wake locks

Typical battery usage: **< 1% per day** (may vary based on SMS volume)

## Building from Source

```bash
# Clone the repository
git clone <repository-url>
cd SMS_Forwarder

# Build debug APK
./gradlew assembleDebug

# Build release APK (requires signing configuration)
./gradlew assembleRelease
```

## Technology Stack

- **Language**: Java
- **Min SDK**: Android 14 (API level 34)
- **Target SDK**: Android 14 (API level 34)
- **Email Library**: JavaMail API for Android (com.sun.mail:android-mail:1.6.7)
- **UI Framework**: AndroidX (Material Components)

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

Copyright (c) 2026 Sarvesh Parab

## Author

**Sarvesh Parab**
- Email: sarveshsparab@gmail.com
- GitHub: [@sarveshsparab](https://github.com/sarveshsparab) *(update with your actual GitHub username)*

## Acknowledgments

- Built with [JavaMail API for Android](https://github.com/javaee/javamail) for SMTP email functionality
- Uses AndroidX and Material Design components
- Inspired by the need to stay connected to important SMS while traveling abroad

## Contributing

Contributions, issues, and feature requests are welcome! Feel free to check the [issues page](../../issues).

## FAQ

**Q: Will this work with dual SIM phones?**
A: Yes, the app intercepts SMS from all SIM cards.

**Q: Can I use a different email provider instead of Gmail?**
A: Yes, but you'll need to modify the SMTP settings in `EmailSender.java` to match your provider's SMTP server.

**Q: Does this delete SMS from my phone?**
A: No, SMS remain in your phone's inbox. This app only reads and forwards them.

**Q: Can I forward to multiple email addresses?**
A: Currently, only one destination email is supported. You could modify the code to support multiple recipients.

**Q: Will this work on Android versions below 14?**
A: The app is configured for Android 14+, but you can modify `minSdk` in `build.gradle` to support lower versions (minimum recommended: Android 7.0 / API 24).

**Q: What if my internet is down when SMS arrives?**
A: The email will fail after 3 retry attempts. You'll need to manually forward important messages. Future versions could implement persistent queue storage.

## Support

For issues, questions, or feature requests, please open an issue on the GitHub repository.

---

**Made for managing Indian bank OTPs and service messages while abroad** 🇮🇳 ✈️
