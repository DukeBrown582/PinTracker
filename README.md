# Univision PIN Tracker (manual only)

Android TV overlay for manually recording four-digit PINs already tested by the user. It never controls another app, submits codes, or detects authorization results.

## Build
1. Install Android Studio with Android SDK 35 and JDK 17.
2. Open the `UnivisionPinTracker` directory as a project.
3. Allow Gradle to sync (internet required for first-time Gradle dependencies).
4. Select Build > Build APK(s).
5. Install the debug APK from `app/build/outputs/apk/debug/app-debug.apk` on your Android TV box using your preferred authorized installation method.
6. Open PIN Tracker, select Allow overlay and enable display over other apps for PIN Tracker, then select Start floating tracker.

## Usage
Enter a four-digit code manually. Check status, Mark manually tested, or Mark found. The app saves the recorded set in private app preferences. Closing the overlay does not erase it. Android TV overlays and focus behavior vary by firmware; this project is not tested on Univision S600.

## Safety
Do not clear the app's storage if you want to retain its tracking history. No network or accessibility permissions are requested.
