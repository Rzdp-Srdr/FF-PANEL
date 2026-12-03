# FF Panel — Android Gaming Utility Dashboard

**Developer:** RX Hackers  
**Instagram:** [@onlybout.raj](https://www.instagram.com/onlybout.raj/)  
**Minimum Android:** Android 10 (API 29)  
**Technology:** Kotlin + Jetpack Compose + Material 3 + Shizuku API

---

## Overview

FF Panel is a modular esports gaming utility dashboard built with Kotlin and Jetpack Compose, keeping the Main APK clean while isolating all visual and aim-training controls inside the standalone Floating Overlay:

1. **Launch Screen — Enter Your Key:** Launches directly into salted SHA-256 4-digit key verification (default `0608`) with **Remember Me** auto-advance until Sign Out, followed by Android `SYSTEM_ALERT_WINDOW` permission verification, animated initialization, **"What would we call you?"** display-name setup (with **Skip** to Guest Mode), and a smooth upward slide into the Main APK dashboard (**User Profile** with Saved Name & Edit Name, **Floating Overlay** launcher, **Streamer Mode** `FLAG_SECURE`, **Open Free Fire / Free Fire MAX / Free Fire India**, **What We Provide** overview, and **RX Hackers** developer link).
2. **Floating Overlay (`OverlayService`):** Foreground service hosting a draggable `WindowManager` Jetpack Compose overlay (`TYPE_APPLICATION_OVERLAY`) with a pinned **Created by RZHACKERS** header, minimize-to-logo bubble mode, **Aim Control** (`AIMBOT` switch, `HEAD` / `NECK` / `BODY` visual target-zone preview, `0–100%` Accuracy slider defaulting to `50%`, `Anti-Ban!` / `WARNING: YOUR ACCOUNT CAN BE BANNED!` status indicator, and **Training Simulation Status**), clean **Visual Settings** toggles (ESP, White Box, HP Display, Gun Information, Position Information, Player Information), Streamer Mode `FLAG_SECURE`, and overlay transparency/size adjustments.
3. **Settings:** Starts at the top with **Change / Reset Password** (set a custom 4-digit numeric passcode or reset back to `0608`), followed by overlay transparency/size, animation & battery-friendly toggles, Shizuku summary, permission management, app info, and full settings reset.
4. **Shizuku Information:** Official `dev.rikka.shizuku` binder & permission diagnostics, reconnect button, and setup instructions.

---

## APK Build Instructions

### Option A — Android Studio
1. Open the project root directory in **Android Studio** (Meerkat / Ladybug or newer with JDK 17+).
2. Allow Gradle sync to complete.
3. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Locate the generated APK at:
   `app/build/outputs/apk/debug/app-debug.apk`

### Option B — Command Line (Gradle)
```bash
# Debug APK
gradle :app:assembleDebug

# Release APK (requires signing env vars KEYSTORE_PATH, STORE_PASSWORD, KEY_PASSWORD)
gradle :app:assembleRelease
```

---

## Installation Instructions

1. Enable **Install unknown apps** (or **USB Debugging** for ADB) on an Android 10+ device.
2. Install the APK via file manager or ADB:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
3. Launch **FF Panel** on the **Enter Your Key** screen, enter `0608` (optionally check **Remember Me**), and tap **UNLOCK PANEL**.
4. Grant **Display Over Other Apps** when prompted, then enter what we should call you (or tap **SKIP**) to reveal the dashboard.
5. *(Optional)* Install **Shizuku** (`moe.shizuku.privileged.api`), start it via Wireless Debugging or ADB, and authorize FF Panel in **Shizuku Information**.
