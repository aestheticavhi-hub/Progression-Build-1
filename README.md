# Progress Tracker Android project

This project packages the HTML tracker in a native Android WebView and adds Android's Storage Access Framework folder picker.

## Build on GitHub
1. Upload the **contents** of this folder to your GitHub repository (keep `.github/workflows/build-apk.yml`).
2. Open the repository's **Actions** tab and run **Build Progress Tracker APK** (or push to main/master).
3. Download the `ProgressTracker-APK` artifact and extract `app-debug.apk`.

## Backup behavior
- In the app, open Settings → Backup & restore → Choose backup folder.
- Pick a folder in Android's folder picker and allow access.
- The app writes `progress-backup.json` to that folder after changes and when you tap Save backup now.
- Restore reads that JSON file; Delete removes only that backup file.
- After reinstalling, choose the same folder again, then tap Restore from backup. The backup remains there unless you delete it or the folder itself.

The app's normal local data is stored in app-private WebView storage. The selected-folder JSON backup is the portable copy.
