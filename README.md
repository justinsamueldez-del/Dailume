# Dailume for Android

Dailume is a local-first personal attendance tracker and industrial-training logbook. The Android app is written in Kotlin with Jetpack Compose.

<a href="https://github.com/justinsamueldez-del/Dailume/releases/latest/download/Dailume.apk">
  <img src="https://img.shields.io/badge/Download-Latest%20APK-2ea44f?style=for-the-badge&logo=android&logoColor=white" alt="Download Latest APK">
</a>

The download is created automatically by GitHub Actions on each push to `main`.

## Product features

- One-tap Present and Absent actions for today.
- A calendar that opens an entry editor for any past date, including dates from previous months.
- Editable attendance entries and daily training notes (up to 600 characters per entry).
- A logbook with attendance status and the last-edited time.
- Overall and current-month attendance summaries. Unmarked dates are excluded from the percentage.
- Home-screen widget with a Mark Present action that saves today's entry without opening the app.
- Printable multi-page PDF logbook with wrapped training notes.
- Excel-compatible CSV export with date, status, last-updated time and notes. This is CSV, not a native XLSX workbook.
- Dark, light and system themes; seven accent presets; a custom hex accent field.
- A floating morphing dock whose active capsule slides and reshapes according to the selected section; morph, fluid and compact styles; floating or low placement; adjustable indicator width. The dock remains visible on Appearance so changes can be previewed immediately.
- Live glass controls for refraction, blur and tint; adjustable panel opacity and corner radius.
- Spring, smooth and reduced-motion settings; optional haptic feedback; animated screen changes, calendar month transitions, press feedback, and staggered logbook row movement. Attendance editing opens in a spring-animated bottom sheet.
- Local private storage. No account or cloud service is required.

## Technology and compatibility

- Kotlin 2.2.20 and the Compose compiler Gradle plugin.
- Android Gradle Plugin 8.11.1.
- Gradle 8.13.
- JDK 17.
- Android SDK Platform 36.
- Minimum Android API 24.
- Java time APIs are enabled for API 24–25 using core library desugaring.

The floating navigation dock uses [BuildItCode/LiquidGlass](https://github.com/BuildItCode/LiquidGlass) `0.2.5`. It samples the live content behind the dock. Android 13+ uses the GPU/AGSL glass path; Android 7.0–12L uses the library's bitmap/CPU fallback. The full glass effect and frame-time performance must be verified on the target device.

## Open and build

1. Install Android Studio, JDK 17 and Android SDK Platform 36.
2. Extract the archive.
3. Generate the standard Gradle wrapper before opening the project. On macOS/Linux run `./setup-gradle.sh`; on Windows open PowerShell in the extracted folder and run `powershell -ExecutionPolicy Bypass -File .\setup-gradle.ps1`. These helper scripts download the official Gradle 8.13 distribution, verify its published SHA-256 checksum, and generate `gradlew`, `gradlew.bat` and `gradle/wrapper/gradle-wrapper.jar` in the project. A working internet connection is required for this one-time setup.
4. Open the `Dailume-Android` directory in Android Studio and sync the project so Gradle can download AndroidX, Compose and LiquidGlass from their configured repositories.
5. Build and run the `app` configuration on an Android emulator or device. From a terminal use `./gradlew :app:assembleDebug` (Windows: `gradlew.bat :app:assembleDebug`).
6. To add the widget, long-press an empty area on the launcher home screen, open Widgets, and add **Dailume Attendance**.

The project keeps the previous Android application ID (`com.daymark.app`) and the previous local preferences file name so an existing Daymark installation can be upgraded without changing the app identity. The visible launcher name is Dailume. An Android update still requires the same signing certificate as the installed build.

## Data and privacy

Attendance entries are stored in the app's private SharedPreferences file on the device. The app does not request network access for attendance data or create an account. `allowBackup` is disabled; use the CSV or PDF export to make a separate copy of your logbook.

Attendance rate is calculated as:

`Present days ÷ (Present days + Absent days) × 100`

Unmarked dates are not included. Editing an entry updates its saved timestamp. The widget stores the current date as Present and keeps any note already saved for that date.

## Verification status and known limits

The source has received a static syntax pass and the Android XML resources have been parsed. The Gradle bootstrap helper scripts have been included, but this environment does not include Gradle or an Android SDK. Therefore the project has **not** been compiled, installed or device-tested here, and no APK is included. The first Gradle sync/build is required to verify dependency resolution and catch any Android-toolchain or device-specific issues.

The live-glass library is an external JitPack dependency. Its GPU appearance, capture performance and battery impact need testing on the actual phone. CSV is the spreadsheet export format; native `.xlsx` export is not implemented in this version.

The name Dailume is a working product name, not a trademark clearance or guarantee of store-name availability.


## Build an APK using GitHub from a phone

This repository includes `.github/workflows/android-build.yml`.

1. Extract this ZIP on your phone (use a file manager that can extract ZIP files).
2. In GitHub, create a new repository, for example `dailume-android`.
3. Upload the **contents inside** the `Dailume-Android` folder to the repository root. Make sure `.github/workflows/android-build.yml` is included. Do not upload only the ZIP file.
4. Open the repository's **Actions** tab. If GitHub asks, enable Actions.
5. Select **Build Dailume APK** and tap **Run workflow**, or push/commit to the `main` branch.
6. Wait for the workflow to finish. Open the completed run and download the `Dailume-debug-apk` artifact.
7. Extract the downloaded artifact ZIP to get the APK.

GitHub Actions builds the APK on a cloud runner; you do not need Android Studio or a local Android SDK on your phone. The first build may reveal dependency or source errors; check the Actions log if it fails.
