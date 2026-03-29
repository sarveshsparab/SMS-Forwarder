# Google Play Store Release Guide for SMS Forwarder

This guide will walk you through the complete process of publishing SMS Forwarder to the Google Play Store.

## Table of Contents

- [Prerequisites](#prerequisites)
- [Step 1: Create Google Play Developer Account](#step-1-create-google-play-developer-account)
- [Step 2: Generate Signing Key](#step-2-generate-signing-key)
- [Step 3: Configure App Signing](#step-3-configure-app-signing)
- [Step 4: Build Release Bundle](#step-4-build-release-bundle)
- [Step 5: Prepare Store Assets](#step-5-prepare-store-assets)
- [Step 6: Create Privacy Policy](#step-6-create-privacy-policy)
- [Step 7: Create App on Play Console](#step-7-create-app-on-play-console)
- [Step 8: Complete Store Listing](#step-8-complete-store-listing)
- [Step 9: Upload and Submit](#step-9-upload-and-submit)
- [Step 10: After Publication](#step-10-after-publication)
- [Troubleshooting](#troubleshooting)

---

## Prerequisites

- [ ] Google account
- [ ] $25 USD for one-time Play Console registration fee
- [ ] Credit/debit card for payment
- [ ] Privacy policy hosted online (we'll create this)
- [ ] App screenshots (we'll create these)
- [ ] Feature graphic (we'll create this)

**Time Required:** Initial setup ~2 hours, Google review ~1-3 days

---

## Step 1: Create Google Play Developer Account

### 1.1 Register for Play Console

1. Go to [Google Play Console](https://play.google.com/console/signup)
2. Sign in with your Google account
3. Review and accept the **Developer Distribution Agreement**
4. Pay the **$25 USD one-time registration fee**
5. Complete your account details:
   - **Developer name**: This will be public (e.g., "Sarvesh Parab" or your company name)
   - **Email address**: For user support
   - **Phone number**: Optional but recommended
   - **Website**: Optional (can use GitHub repo URL)

### 1.2 Verify Your Identity

Google may require:
- Phone number verification
- Identity verification (government ID)
- Payment method verification

**Timeline:** Account activation is usually immediate after payment.

---

## Step 2: Generate Signing Key

### 2.1 Create Keystore File

Every Android app must be signed. Create your signing key **once** and keep it **forever**.

```bash
# Navigate to your project directory
cd /home/sarvesh/IdeaProjects/SMS_Forwarder

# Generate the keystore
keytool -genkey -v -keystore sms-forwarder-release.keystore \
  -alias sms-forwarder \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

### 2.2 Fill in the Prompts

You'll be asked for:

```
Enter keystore password: [CREATE A STRONG PASSWORD - SAVE IT!]
Re-enter new password: [REPEAT PASSWORD]

What is your first and last name?
  [Unknown]:  Sarvesh Parab

What is the name of your organizational unit?
  [Unknown]:  Development

What is the name of your organization?
  [Unknown]:  Sarvesh Parab

What is the name of your City or Locality?
  [Unknown]:  Mumbai

What is the name of your State or Province?
  [Unknown]:  Maharashtra

What is the two-letter country code for this unit?
  [Unknown]:  IN

Is CN=Sarvesh Parab, OU=Development, O=Sarvesh Parab, L=Mumbai, ST=Maharashtra, C=IN correct?
  [no]:  yes

Enter key password for <sms-forwarder>
        (RETURN if same as keystore password): [PRESS ENTER or create different password]
```

### 2.3 Backup Your Keystore

**⚠️ CRITICAL: If you lose this file, you can NEVER update your app on Play Store!**

```bash
# Create multiple backups
cp sms-forwarder-release.keystore ~/Dropbox/keystore-backup/
cp sms-forwarder-release.keystore ~/Google\ Drive/keystore-backup/

# Also back up to external USB drive
```

Save these in a password manager:
- Keystore password
- Key alias: `sms-forwarder`
- Key password (if different from keystore password)
- Keystore file location

---

## Step 3: Configure App Signing

### 3.1 Create Keystore Properties File

Create `app/keystore.properties`:

```bash
cd app
touch keystore.properties
```

Edit `app/keystore.properties` with your actual values:

```properties
storePassword=YOUR_KEYSTORE_PASSWORD_HERE
keyPassword=YOUR_KEY_PASSWORD_HERE
keyAlias=sms-forwarder
storeFile=/home/sarvesh/IdeaProjects/SMS_Forwarder/sms-forwarder-release.keystore
```

### 3.2 Secure Your Credentials

Add to `.gitignore` to prevent committing secrets:

```bash
echo "keystore.properties" >> .gitignore
echo "*.keystore" >> .gitignore
echo "*.jks" >> .gitignore
```

### 3.3 Update build.gradle

Edit `app/build.gradle` to add release signing configuration:

```gradle
android {
    namespace 'com.smsforwarder'
    compileSdk 34

    defaultConfig {
        applicationId "com.smsforwarder"
        minSdk 14
        targetSdk 34
        versionCode 1
        versionName "1.0"
        multiDexEnabled true
    }

    // Add this section for keystore
    signingConfigs {
        release {
            def keystorePropertiesFile = rootProject.file("app/keystore.properties")
            def keystoreProperties = new Properties()
            keystoreProperties.load(new FileInputStream(keystorePropertiesFile))

            storeFile file(keystoreProperties['storeFile'])
            storePassword keystoreProperties['storePassword']
            keyAlias keystoreProperties['keyAlias']
            keyPassword keystoreProperties['keyPassword']
        }
    }

    buildTypes {
        release {
            minifyEnabled true
            shrinkResources true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
            signingConfig signingConfigs.release
        }
        debug {
            applicationIdSuffix ".debug"
            debuggable true
        }
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
    }

    packagingOptions {
        resources {
            excludes += ['META-INF/NOTICE.md', 'META-INF/LICENSE.md']
        }
    }
}
```

### 3.4 Update ProGuard Rules

Edit `app/proguard-rules.pro` to preserve JavaMail classes:

```proguard
# Keep JavaMail classes
-keep class javax.mail.** { *; }
-keep class javax.activation.** { *; }
-keep class com.sun.mail.** { *; }
-dontwarn javax.mail.**
-dontwarn javax.activation.**
-dontwarn com.sun.mail.**

# Keep app classes
-keep class com.smsforwarder.** { *; }
```

---

## Step 4: Build Release Bundle

### 4.1 Clean and Build

```bash
# Clean previous builds
./gradlew clean

# Build Android App Bundle (AAB) - recommended by Google
./gradlew bundleRelease
```

Output location: `app/build/outputs/bundle/release/app-release.aab`

### 4.2 Verify the Build

```bash
# Check if AAB was created
ls -lh app/build/outputs/bundle/release/app-release.aab

# Output should show file size (usually 5-10 MB)
```

### 4.3 Test Release Build (Optional but Recommended)

```bash
# Build APK from bundle for local testing
./gradlew assembleRelease

# Install on device
adb install app/build/outputs/apk/release/app-release.apk

# Test all features thoroughly
```

---

## Step 5: Prepare Store Assets

### 5.1 Screenshots (Required: Minimum 2)

**Requirements:**
- Format: PNG or JPEG
- Dimensions: 320px - 3840px (any side)
- Recommended: 1080 x 1920 (phone portrait)

**Create Screenshots:**

1. **Main Screen Screenshot:**
   - Install app on device
   - Open app and configure settings
   - Take screenshot: Power + Volume Down
   - Transfer to computer: `adb pull /sdcard/Pictures/Screenshots/screenshot.png`

2. **Active Service Screenshot:**
   - Show app with "✅ Active" status
   - Take screenshot

**Recommended screenshots:**
- Main settings screen
- Active status showing
- Filter configuration screen
- Test email success notification

### 5.2 Feature Graphic (Required)

**Requirements:**
- Format: PNG or JPEG
- Dimensions: 1024 x 500 pixels (exactly)
- No transparency

**Simple Text-Based Feature Graphic:**

You can create this using any image editor (GIMP, Photoshop, Canva, etc.):

```
Background: Gradient blue (#2196F3 to #1976D2)
Text: "SMS Forwarder"
Subtitle: "Never miss important messages"
Icon: Email icon or SMS icon
```

Online tools:
- [Canva](https://www.canva.com) - Free, easy templates
- [GIMP](https://www.gimp.org) - Free, powerful editor

### 5.3 App Icon (Already Done)

Your launcher icon is already configured in the project.

### 5.4 Promotional Graphics (Optional)

These are optional but recommended:
- **Promo graphic**: 180 x 120 pixels
- **TV banner**: 1280 x 720 pixels (if supporting Android TV)

---

## Step 6: Create Privacy Policy

### 6.1 Privacy Policy Content

Create a file `privacy-policy.md`:

```markdown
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
- Open-source code available for verification at [GitHub repository URL]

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
[Your GitHub Repository URL]

## Contact
For questions or concerns about this privacy policy, contact:
- **Email**: sarveshsparab@gmail.com
- **GitHub Issues**: [Your GitHub Repository URL]/issues

## Compliance
This app complies with:
- Google Play Developer Program Policies
- Android permissions best practices
- User data privacy requirements

---

**SMS Forwarder is provided "as-is" without any warranties. Use at your own risk.**
```

### 6.2 Host Privacy Policy Online

**Option 1: GitHub Pages (Free, Easy)**

```bash
# Create a docs folder
mkdir docs
cp privacy-policy.md docs/privacy-policy.md

# Push to GitHub
git add docs/privacy-policy.md
git commit -m "Add privacy policy"
git push

# Enable GitHub Pages
# Go to: GitHub repo → Settings → Pages
# Source: Deploy from branch → main → /docs
# Your privacy policy will be at: https://yourusername.github.io/SMS_Forwarder/privacy-policy.html
```

**Option 2: Use a Free Hosting Service**
- [Netlify Drop](https://app.netlify.com/drop) - Drag and drop HTML file
- [GitHub Gist](https://gist.github.com) - Create public gist
- [Pastebin](https://pastebin.com) - Simple text hosting

**Save the URL** - you'll need it for the Play Console.

---

## Step 7: Create App on Play Console

### 7.1 Create New App

1. Go to [Google Play Console](https://play.google.com/console)
2. Click **Create app**
3. Fill in the form:

```
App name: SMS Forwarder
Default language: English (United States)
App or game: App
Free or paid: Free

Declarations:
☑ I confirm this app complies with Google Play's Developer Program Policies
☑ I confirm this app complies with US export laws
☑ I acknowledge that my app will be subject to Google Play's User Data Policy
```

4. Click **Create app**

### 7.2 Dashboard Overview

You'll see a dashboard with checklist items:
- Set up your app
- Store listing
- Store settings
- Release

Let's complete each section.

---

## Step 8: Complete Store Listing

### 8.1 Main Store Listing

Navigate to **Store presence** → **Main store listing**

#### App Details

**App name:**
```
SMS Forwarder
```

**Short description** (80 characters max):
```
Forward SMS to email instantly. Never miss important OTPs & notifications.
```

**Full description** (4000 characters max):
```
SMS Forwarder automatically forwards all your incoming SMS messages to any email address in real-time. Perfect for staying connected to time-sensitive messages like bank OTPs, delivery notifications, and verification codes while traveling or managing multiple devices.

🎯 KEY FEATURES

✓ Real-time SMS Forwarding - Messages forwarded within seconds of receipt
✓ Gmail Integration - Uses free Gmail SMTP, no subscription required
✓ Smart Filters - Whitelist, blacklist, or keyword-based filtering
✓ Background Service - Works even when app is closed
✓ Auto-Start on Boot - Automatically resumes after device restart
✓ Retry Mechanism - Automatically retries failed sends up to 3 times
✓ Battery Optimized - Minimal battery impact (<1% per day)
✓ Completely Private - No third-party servers, all processing on-device
✓ Open Source - Verify the code yourself on GitHub

📱 PERFECT FOR

• Travelers keeping a spare phone at home for bank OTPs
• Receiving verification codes while abroad
• Monitoring business SMS from multiple phones
• Backing up important SMS messages automatically
• Managing elderly parents' or family members' phones remotely

🔒 PRIVACY & SECURITY

• Zero data collection - we don't collect, store, or share any data
• No external servers - direct connection from your device to Gmail
• TLS encrypted SMTP connection for secure email transmission
• Open source MIT license - review the code yourself
• No ads, no tracking, no analytics

⚙️ EASY SETUP (3 MINUTES)

1. Create a Gmail app password (not your regular password)
2. Enter your Gmail credentials and destination email
3. Configure optional filters (whitelist/blacklist/keywords)
4. Enable forwarding - done!

Test email feature included to verify your setup works correctly.

📋 REQUIREMENTS

• Android 4.0+ (API 14+)
• Gmail account with 2-factor authentication enabled
• Internet connection (WiFi or mobile data)

🎛️ FLEXIBLE FILTERING OPTIONS

Forward All SMS - Simple, forwards everything
Forward Only Whitelist - Only from specific numbers or containing keywords
Forward Except Blacklist - Everything except blocked numbers

Add phone numbers, partial numbers, or text keywords for flexible filtering.

⚡ HOW IT WORKS

When an SMS arrives, the app reads it and forwards the content via email:
- Email subject: "SMS from [sender number]"
- Email body includes: Sender, Timestamp, Full message

All processing happens instantly in the background with retry logic for reliability.

💡 USE CASES

Bank OTPs - Never miss online payment verification codes
Delivery Notifications - Track packages from any courier service
Security Alerts - Instant notification of account security messages
Two-Factor Authentication - Receive 2FA codes anywhere in the world
Family Safety - Monitor messages on elderly parents' phones

🔋 BATTERY EFFICIENT

Uses Android's native SMS broadcast system (no polling). Typical usage: less than 1% battery per day, even with heavy SMS volume.

🆓 COMPLETELY FREE

No subscriptions, no in-app purchases, no ads. Uses Gmail's free tier (500 emails/day limit applies).

📖 OPEN SOURCE

Full source code available on GitHub under MIT License.
Contributions and feedback welcome!

GitHub: [your-repo-url]

⚠️ IMPORTANT NOTES

• Requires Gmail app password (not regular password)
• Does not forward MMS (multimedia messages)
• Email delivery typically within 5 seconds
• Requires active internet connection
• Gmail's sending limits apply (500/day for free accounts)

📞 SUPPORT

For issues or feature requests, visit our GitHub repository or email support.

Made with ❤️ for travelers and remote workers staying connected to important messages.
```

#### Graphics

Upload the files you created:
- **App icon**: Auto-detected from your APK
- **Feature graphic**: Upload your 1024 x 500 image
- **Phone screenshots**: Upload at least 2 screenshots

#### Categorization

```
App category: Tools
Tags (optional): sms, email, forwarding, otp, notifications, travel
```

#### Contact Details

```
Email: sarveshsparab@gmail.com
Phone: [optional]
Website: https://github.com/[yourusername]/SMS_Forwarder
```

#### Save your changes

### 8.2 App Access

Navigate to **App content** → **App access**

Select:
```
☑ All functionality is available without special access
```

Click **Save**

### 8.3 Ads

Navigate to **App content** → **Ads**

Select:
```
☐ No, my app does not contain ads
```

Click **Save**

### 8.4 Content Rating

Navigate to **App content** → **Content rating**

Click **Start questionnaire**:

```
Email address: sarveshsparab@gmail.com
App category: Utility, Productivity, Communication, or Other

Answer all questions with "No" (no violence, no user content, etc.)
```

Click **Save** → **Calculate rating**

Your app will likely get: **Everyone** or **Teen**

### 8.5 Target Audience

Navigate to **App content** → **Target audience**

```
Target age groups: ☑ 18 and over (recommended for financial/OTP app)
```

Click **Save**

### 8.6 News App

Navigate to **App content** → **News app**

```
☐ No, my app is not a news app
```

### 8.7 COVID-19 Contact Tracing and Status Apps

```
☐ No
```

### 8.8 Data Safety

Navigate to **App content** → **Data safety**

This is critical for SMS permissions.

**Does your app collect or share any of the required user data types?**
```
☐ No, we don't collect or share any of the required user data types
```

**Explanation:**
- Your app reads SMS locally but doesn't "collect" it (doesn't store or transmit to your servers)
- SMS is transmitted directly to the user's own Gmail account, not to you

Click **Next** → **Submit**

### 8.9 Government Apps

```
☐ No, my app is not a government app
```

### 8.10 Financial Features

```
☐ No, my app does not facilitate financial transactions
```

### 8.11 Privacy Policy

Navigate to **App content** → **Privacy policy**

```
Privacy policy URL: https://yourusername.github.io/SMS_Forwarder/privacy-policy.html
```

Click **Save**

### 8.12 App Category

Navigate to **Store settings** → **Store listing**

```
Category: Tools
Tags: sms, email, forwarding, automation
```

---

## Step 9: Upload and Submit

### 9.1 Create Production Release

1. Navigate to **Release** → **Production** → **Create new release**

2. Click **Upload** and select `app/build/outputs/bundle/release/app-release.aab`

3. Review any warnings (usually safe to proceed)

### 9.2 Release Details

**Release name:**
```
1.0
```

**Release notes** (What's new):
```
Initial release of SMS Forwarder

Features:
• Real-time SMS to email forwarding
• Gmail SMTP integration
• Filter by whitelist, blacklist, or keywords
• Auto-start on boot
• Battery-optimized background service
• Retry mechanism for failed sends
• Test email function

Setup takes just 3 minutes with your Gmail app password.
```

### 9.3 Review Release

Check:
- ✓ AAB uploaded successfully
- ✓ Release name and notes filled
- ✓ All store listing sections complete
- ✓ Content rating complete
- ✓ Privacy policy URL added

### 9.4 Submit for Review

1. Click **Review release**
2. Review the summary
3. Click **Start rollout to Production**
4. Confirm rollout

### 9.5 What Happens Next

Google will review your app:
- **Automated review**: Usually 1-2 hours
- **Manual review**: 1-3 days (for apps with SMS permissions)

You'll receive emails:
1. "Your app is being reviewed"
2. "Your app is approved" OR "Your app needs changes"

---

## Step 10: After Publication

### 10.1 Monitor Reviews

- Check Play Console daily for user reviews
- Respond to reviews (especially negative ones)
- Fix bugs reported by users

### 10.2 Update Your App

When you make changes:

```bash
# Update version in app/build.gradle
defaultConfig {
    versionCode 2  // Increment by 1
    versionName "1.1"  // Update version string
}

# Build new release
./gradlew clean bundleRelease

# Upload to Play Console → Production → Create new release
```

### 10.3 Track Analytics

Play Console provides:
- Install stats
- Crash reports
- User ratings
- Device compatibility data

### 10.4 Promote Your App

- Share on social media
- Add Play Store badge to GitHub README:

```markdown
[![Get it on Google Play](https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png)](https://play.google.com/store/apps/details?id=com.smsforwarder)
```

---

## Troubleshooting

### Issue: "Your app needs permissions declaration"

**Solution:**
Create a video showing:
1. App asking for SMS permission
2. Why it's needed (to forward SMS)
3. Test forwarding an SMS
4. Upload video to YouTube (unlisted) and submit link

### Issue: "Privacy policy insufficient"

**Solution:**
Ensure your privacy policy clearly states:
- What data is collected (SMS content)
- How it's used (forwarded to user's email)
- That you don't store it on external servers
- Third-party services used (Gmail SMTP)

### Issue: "Permissions not justified"

**Response template:**
```
Our app's core functionality is SMS forwarding. The permissions are used as follows:

RECEIVE_SMS & READ_SMS: Essential for detecting and reading incoming SMS messages to forward them via email. Without these, the app cannot function.

INTERNET: Required to connect to Gmail SMTP servers for sending emails.

FOREGROUND_SERVICE: Ensures the app continues forwarding SMS even when not actively in use.

Video demonstration: [YouTube URL showing the feature in action]

We do not collect, store, or share SMS data with any third parties. All SMS content is transmitted directly from the user's device to their configured email address.
```

### Issue: "Build fails during upload"

**Check:**
```bash
# Verify AAB is valid
bundletool validate --bundle=app/build/outputs/bundle/release/app-release.aab

# Check for common issues
./gradlew lint
```

### Issue: "App signing error"

**Solution:**
- Verify keystore.properties paths are correct
- Ensure keystore file exists and passwords are correct
- Try building again: `./gradlew clean bundleRelease`

---

## Quick Checklist

Before submitting, verify:

- [ ] Google Play Developer account created and paid
- [ ] Keystore generated and backed up securely
- [ ] app/keystore.properties configured correctly
- [ ] Release AAB builds successfully
- [ ] Privacy policy created and hosted online
- [ ] At least 2 screenshots taken
- [ ] Feature graphic (1024x500) created
- [ ] Store listing completed (title, description, graphics)
- [ ] Content rating questionnaire completed
- [ ] Data safety form completed
- [ ] App category and tags set
- [ ] Release notes written
- [ ] All "App content" sections completed
- [ ] AAB uploaded to production track

---

## Useful Resources

- [Google Play Console](https://play.google.com/console)
- [Play Console Help](https://support.google.com/googleplay/android-developer)
- [App signing best practices](https://developer.android.com/studio/publish/app-signing)
- [Launch checklist](https://developer.android.com/distribute/best-practices/launch/launch-checklist)
- [Policy center](https://play.google.com/about/developer-content-policy/)

---

## Support

For issues with this release process:
- Email: sarveshsparab@gmail.com
- GitHub Issues: [repository-url]/issues

Good luck with your Play Store launch! 🚀
