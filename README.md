# Clash Coach Pro — Android project

## What this version contains
- Native Android app (Kotlin).
- User-configurable deck (up to 8 cards).
- Manual enemy-threat selector and elixir slider.
- Rule-based placement suggestions based on the selected deck and threat.
- Android MediaProjection foreground service for user-authorized screen capture.
- On-device ML Kit OCR sampled about once per second; recognized text is shown in a floating panel when overlay permission is granted.
- Floating overlay permission flow and notification for capture session.

## Important honesty / current limitations
This is a functional starter coach, not a fully automatic computer-vision coach. The OCR reads text but does **not** reliably recognize Clash Royale troop sprites, card art, exact elixir, lane pressure, or arena coordinates. The tactical engine uses the threat and elixir you select manually. The floating panel is a status/OCR prototype, not an automatic arrow/placement marker. Do not rely on its generic advice as guaranteed winning moves.
It does not tap or control Clash Royale. Use only in ways allowed by Supercell's current terms.

## Build APK using GitHub Actions (free)
1. On GitHub, create a new public repository named `clash-coach-pro`.
2. Upload all contents of this folder, including the hidden `.github` folder.
3. Open the repository's Actions tab and enable Actions if prompted.
4. Select `Build Clash Coach APK` and click `Run workflow`.
5. When the workflow finishes with a green check, open that run.
6. Under Artifacts, download `ClashCoach-debug-apk`.
7. Extract the downloaded ZIP on Android and tap `app-debug.apk`.
8. If Android blocks it, open Settings when prompted and allow installation from the Files/browser app. Then install.

## Build locally (optional)
Open this folder in Android Studio with JDK 17 and Android SDK 35, sync Gradle, then run `assembleDebug`.

## Privacy
Screen capture requires explicit Android permission each session. OCR runs on-device using ML Kit; this project does not upload screen images.
