# Privacy Policy for SMS Forwarder

**Last updated:** March 15, 2026

## Overview
SMS Forwarder is an open-source Android application that forwards SMS messages to email addresses. This privacy policy explains how the app handles your data.

## Data Collection
**SMS Forwarder does NOT collect, store, or transmit any user data to external servers operated by the developer.**

## Data Processing
The app processes the following data locally on your device:
- **SMS Messages**: Read to extract sender, message body, and timestamp for forwarding
- **Email Credentials**: Gmail address and app password stored locally in encrypted SharedPreferences
- **Filter Settings**: Phone numbers, keywords, and preferences stored locally

## Data Transmission
- SMS content is transmitted directly from your device to Gmail's SMTP servers using TLS 1.2 encryption
- Your configured destination email receives the forwarded SMS content
- No data is sent to any servers operated by the developer

## Third-Party Services
The app uses:
- **Gmail SMTP Service**: To send emails (governed by [Google's Privacy Policy](https://policies.google.com/privacy))
- Your data is transmitted directly to Gmail servers, not through any intermediate servers

## Data Storage
- All app data is stored locally on your Android device
- Email credentials are stored using Android's SharedPreferences with Base64 encoding
- No cloud storage or external databases are used

## Permissions Required
The app requires the following permissions:
- **RECEIVE_SMS**: To detect incoming SMS messages
- **READ_SMS**: To read SMS content for forwarding
- **INTERNET**: To connect to Gmail SMTP servers
- **FOREGROUND_SERVICE**: To run background service
- **FOREGROUND_SERVICE_DATA_SYNC**: Required for Android 14+ foreground services
- **POST_NOTIFICATIONS**: To display service status notifications
- **RECEIVE_BOOT_COMPLETED**: To auto-start service after device reboot
- **REQUEST_IGNORE_BATTERY_OPTIMIZATIONS**: To ensure reliable background operation
- **WAKE_LOCK**: To process SMS even when device is sleeping
- **ACCESS_NETWORK_STATE**: To verify internet connectivity before sending emails

## Data Security
- Communication with Gmail uses TLS encryption
- No data is shared with third parties
- No analytics or tracking services are used
- Open-source code available for verification at https://github.com/sarveshsparab/SMS-Forwarder

## User Rights
You can:
- Delete all app data by uninstalling the application
- Clear stored credentials from Android Settings → Apps → SMS Forwarder → Storage → Clear Data
- Stop SMS forwarding at any time by disabling the service in the app

## Children's Privacy
This app is not intended for users under 13 years of age. We do not knowingly collect data from children.

## Changes to This Policy
We may update this privacy policy from time to time. Changes will be posted in the app and on this page.

## Open Source
SMS Forwarder is open source under the MIT License. You can review the complete source code at:
https://github.com/sarveshsparab/SMS-Forwarder

## Contact
For questions or concerns about this privacy policy, contact:
- **Email**: sarveshsparab@gmail.com
- **GitHub Issues**: https://github.com/sarveshsparab/SMS-Forwarder/issues

## Compliance
This app complies with:
- Google Play Developer Program Policies
- Android permissions best practices
- User data privacy requirements

---

**SMS Forwarder is provided "as-is" without any warranties. Use at your own risk.**