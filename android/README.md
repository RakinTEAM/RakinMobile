# RAKINMOBILE — Native Android App (Made by RAKIN)

A complete, native Kotlin + Jetpack Compose Android Studio project (`com.rakin.rakinmobile`) optimized for modern Android and OPPO ColorOS devices (Android 7.0 – Android 15 / API 24–35).

## Project Identity

- **App Name:** RAKINMOBILE
- **Package Name:** `com.rakin.rakinmobile`
- **Developer:** RAKIN
- **UI Toolkit:** Jetpack Compose + Material 3 (Compose BOM `2024.12.01`)
- **Language:** Kotlin `2.0.21`
- **AGP / Gradle:** `8.7.3` / `8.11.1`
- **Min / Target / Compile SDK:** `24` / `35` / `35`

## Features Included

1. **Home Dashboard** — Real-time clock & date (12h/24h & optional seconds), live search across installed apps and RAKINMOBILE tools, pinned customizable app shortcuts dock, quick section tiles, and full installed-app launcher drawer.
2. **Navigation Menu** — Material 3 Navigation Drawer plus clean bottom navigation bar.
3. **Settings** — Display settings, Light/Dark/System theme mode, theme color palettes, Dynamic Color (Material You on Android 12+), wallpaper controls, language switcher (English, বাংলা, हिन्दी), notification controls, app info deep link, clear cache, reset defaults, and dynamic version info.
4. **Profile** — Local editable RAKIN user profile with auto-detected device manufacturer/model.
5. **Notifications** — Real Android 13+ notification permission flow, local test notification publisher via `NotificationCompat`, and persistent in-app notification center.
6. **Themes** — 5 curated Material 3 color schemes (Emerald, Cobalt, Amber, Graphite, Rose) with full Light and Dark surface scales.
7. **Wallpapers** — 6 custom built-in procedural wallpapers, scrim/dim slider, and system gallery photo picker via `PickVisualMedia`.
8. **File Information** — Live device storage (`StatFs`), RAM (`ActivityManager.MemoryInfo`), installed APK size, cache usage, Android/ColorOS build metadata, and one-tap cache clearing.
9. **About RAKINMOBILE** — Branding, version info from `BuildConfig`, OPPO ColorOS optimization notes, and diagnostic share sheet.
10. **Adaptive Launcher Icon & Splash Screen** — AndroidX `installSplashScreen()` + adaptive vector icon + monochrome themed icon + density PNG mipmaps (`mdpi` through `xxxhdpi`).

## Note on Gradle Wrapper

This archive includes `gradle/wrapper/gradle-wrapper.properties` targeting Gradle `8.11.1`. It intentionally omits the binary `gradle-wrapper.jar` so the project stays clean and verifiable:
- **Android Studio** automatically uses the configured Gradle version when you open the project and click Sync.
- **GitHub Actions** (`.github/workflows/build-apk.yml`) automatically installs Gradle `8.11.1` and builds the APK.
- If using the command line locally, either run `gradle wrapper` once or run `gradle assembleDebug` directly with Gradle 8.11.1 installed.

## How to Build the APK

### Option 1: Android Studio (Recommended)
1. Install [Android Studio](https://developer.android.com/studio) (Ladybug or newer).
2. Extract this project zip and open the folder in Android Studio.
3. Let Gradle sync finish (installs SDK 35 automatically if prompted).
4. **Debug APK:** Menu → `Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`.
   Output: `app/build/outputs/apk/debug/app-debug.apk`
5. **Signed Release APK:** Menu → `Build` → `Generate Signed Bundle / APK...` → Choose `APK` → Create or select your `.jks` keystore → Choose `release` → Finish.
   Output: `app/build/outputs/apk/release/app-release.apk`

### Option 2: Command Line
```bash
# Using system Gradle 8.11.1 (or ./gradlew after running `gradle wrapper`)
gradle assembleDebug
gradle assembleRelease
```

### Option 3: GitHub Actions (No PC / No Android Studio)
1. Create a GitHub repository and upload all files from this extracted folder (including `.github/workflows/build-apk.yml`).
2. Open the **Actions** tab on GitHub and run **Build RAKINMOBILE APK**.
3. When finished, download **RAKINMOBILE-debug-apk** from Artifacts and unzip to get `app-debug.apk`.

## How to Install the APK on OPPO (ColorOS)

1. Copy `app-debug.apk` (or `app-release.apk`) to your OPPO phone (USB cable, Google Drive, or download directly on the phone).
2. Open the **My Files** / **File Manager** app on your OPPO phone and tap the APK file.
3. If blocked for security, tap **Settings** → enable **Allow from this source** (for My Files or your browser).
4. Tap **Install**. (If Google Play Protect displays a warning because it is a personally built APK, tap **More details** → **Install anyway**.)
5. Tap **Open** to launch **RAKINMOBILE**!

### Optional OPPO ColorOS Performance Tip
- **120Hz Smooth Display:** Settings → Display & brightness → Screen refresh rate → High / 120Hz (RAKINMOBILE supports full 120Hz Compose rendering).
- **Edge-to-Edge Cutout:** Fully handled via `WindowInsets.safeDrawing` so nothing hides behind the punch-hole camera or gesture pill.
