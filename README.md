# Progress Android App

This is an Android WebView wrapper around the supplied `progress.html` app.

## Build a free debug APK with GitHub Actions
1. Create a GitHub repository and upload the contents of this folder.
2. Open the repository's **Actions** tab.
3. Run **Build Progress APK** (or push to `main` to trigger it).
4. Open the successful workflow run, download the `Progress-debug-apk` artifact, and extract `app-debug.apk`.
5. Transfer the APK to your Android phone and install it. Android may ask you to allow installs from that source.

## Build locally with Android Studio
Open this folder as a project in Android Studio, let Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Saving and privacy
The app enables WebView DOM storage so the existing localStorage-based login and app data persist between launches on this device. Data is local to this app installation; it does not sync between devices or create secure online accounts. Uninstalling the app or clearing its app data can erase the saved information. The existing username/password system is local-only and should not be used for sensitive information.

The app can work offline; Google Fonts in the HTML need an internet connection to load, and fallback system fonts are used offline.
