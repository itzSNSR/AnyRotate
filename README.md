<div align="center">

<a href="./README.html">
  <img src="./docs/hero.svg" alt="AnyRotate — Lightweight Android Screen Rotation Controller" width="100%" />
</a>

<br />

<p>
  <a href="https://github.com/itzSNSR/AnyRotate/releases">
    <img src="https://img.shields.io/badge/Version-1.0-2AD170?style=for-the-badge&labelColor=131815&logo=android&logoColor=2AD170" alt="Version 1.0" />
  </a>
  <img src="https://img.shields.io/badge/Kotlin-2.4.21-168A47?style=for-the-badge&labelColor=131815&logo=kotlin&logoColor=white" alt="Kotlin 2.4.21" />
  <img src="https://img.shields.io/badge/Jetpack_Compose-M3-2AD170?style=for-the-badge&labelColor=131815&logo=jetpackcompose&logoColor=2AD170" alt="Jetpack Compose Material 3" />
  <img src="https://img.shields.io/badge/Min_SDK-24_(Android_7.0)-1C231F?style=for-the-badge&labelColor=131815" alt="Min SDK 24" />
  <img src="https://img.shields.io/badge/Target_SDK-37-1C231F?style=for-the-badge&labelColor=131815" alt="Target SDK 37" />
</p>

<h3>Force true <strong>Reverse Portrait (180°)</strong> and <strong>AnyAuto (4-way)</strong> across supported Android apps — with zero root, zero Accessibility Service, and zero ADB.</h3>

<p>
  <a href="./README.html"><strong>✨ Open Interactive HTML README</strong></a>
  &nbsp;·&nbsp;
  <a href="#-orientation-modes"><strong>Orientation Modes</strong></a>
  &nbsp;·&nbsp;
  <a href="#-architecture"><strong>Architecture</strong></a>
  &nbsp;·&nbsp;
  <a href="#-permissions--privacy"><strong>Permissions</strong></a>
  &nbsp;·&nbsp;
  <a href="#-build-locally"><strong>Build Locally</strong></a>
</p>

</div>

---

## ✨ Highlights

<table>
  <tr>
    <td width="50%" valign="top">
      <h4>🔄 True 180° &amp; 4-Way Overlay</h4>
      Enforces <b>Reverse Portrait (180°)</b> and <b>AnyAuto (<code>FULL_SENSOR</code>)</b> across apps using a non-interactive <code>1×1</code> <code>TYPE_APPLICATION_OVERLAY</code> WindowManager window — built purely on public Android APIs.
    </td>
    <td width="50%" valign="top">
      <h4>🛡️ Background Reliability (Android 12–16 / Vivo)</h4>
      Uses a display-bound <code>WindowContext</code> (API 30+), non-zero <code>alpha = 0.01f</code>, <code>stopWithTask="false"</code>, <code>onTaskRemoved()</code> protection, and throttled Z-order re-attachment so rotation stays locked after leaving the app.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h4>🔔 Pinned Active-Only Notification</h4>
      Single fixed notification (ID <code>1001</code>) with <b>all 5 rotation controls</b> + a red square <b>Stop</b> button. Uses <code>FLAG_ONGOING_EVENT | FLAG_NO_CLEAR</code> and swipe-restore protection while active, then vanishes immediately on deactivation.
    </td>
    <td width="50%" valign="top">
      <h4>🎨 Minimalist M3 Design &amp; Logo Intro</h4>
      Deep charcoal dark theme (plus crisp light &amp; system modes), clean emerald active states, custom adaptive launcher icons, and a snappy tap-to-skip <b>180° compass-dial intro animation</b> on cold launch.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h4>🔍 Real GitHub Update Checker</h4>
      Manual in-app update check in <b>Settings</b> queries the latest release from <code>itzSNSR/AnyRotate</code> with proper semantic version comparison — no background tracking or ads.
    </td>
    <td width="50%" valign="top">
      <h4>🔋 Boot Restore &amp; Safety Reset</h4>
      Optional restore after device reboot via <code>BOOT_COMPLETED</code>, plus a one-tap <b>Restore system auto-rotation</b> action in Settings.
    </td>
  </tr>
</table>

---

## 🧭 Orientation Modes

<div align="center">
  <img src="./docs/modes-strip.svg" alt="AnyRotate Five Orientation Modes" width="100%" />
</div>

<br />

| Mode | Angle | Android Constant | Description |
| :--- | :---: | :--- | :--- |
| **AnyAuto** | `4-WAY` | `SCREEN_ORIENTATION_FULL_SENSOR` | Keeps the overlay active across apps so all 4 orientations (0° / 90° / 180° / 270°) follow the sensor. |
| **Portrait** | `0°` | `SCREEN_ORIENTATION_PORTRAIT` | Locks supported apps upright in standard portrait orientation. |
| **Reverse Portrait** | `180°` | `SCREEN_ORIENTATION_REVERSE_PORTRAIT` | Flips and locks supported apps upside down — ideal for charging cables or mounted stands. |
| **Landscape** | `90°` | `SCREEN_ORIENTATION_LANDSCAPE` | Locks supported apps sideways to standard landscape. |
| **Reverse Landscape** | `270°` | `SCREEN_ORIENTATION_REVERSE_LANDSCAPE` | Locks supported apps to inverted horizontal landscape. |

> **Tip:** Open [`README.html`](./README.html) in a browser to try the **interactive phone + notification bar simulator** for all 5 modes!

---

## 🏗️ Architecture

```text
app/src/main/java/com/example/
├── AnyRotateApplication.kt          # App entry & manual DI container bootstrap
├── AppContainer.kt                  # Shared repository, managers & state wiring
├── MainActivity.kt                  # Edge-to-edge Compose host & resume reconciliation
├── data/
│   └── AppPreferencesRepository.kt  # DataStore Preferences (theme, mode, boot restore)
├── model/
│   └── RotationModels.kt            # RotationMode enum, ThemeMode, UiState models
├── service/
│   ├── RotationForegroundService.kt # specialUse foreground service, Z-order re-attach
│   ├── AnyRotateNotificationHelper.kt # Pinned single-ID RemoteViews notification + Stop
│   ├── RotationActionReceiver.kt    # Handles notification mode switches & re-post guard
│   ├── BootReceiver.kt              # Optional restore on BOOT_COMPLETED / update
│   └── AppStateManager.kt           # Live reactive service/mode state holder
├── system/
│   ├── ReversePortraitOverlay.kt    # 1×1 WindowContext overlay (alpha=0.01f)
│   ├── RotationManager.kt           # Optional system rotation lock/restore helper
│   ├── PermissionManager.kt         # Overlay, notifications, battery & OEM detection
│   └── UpdateChecker.kt             # GitHub Releases API semantic version checker
└── ui/
    ├── AnyRotateApp.kt              # Navigation host + cold-launch IntroSplashOverlay
    ├── AnyRotateViewModel.kt        # Unidirectional StateFlow & UiEvent handling
    ├── components/
    │   ├── CommonComponents.kt      # Framed logo, IconBadge, StatusRow, dividers
    │   └── IntroSplashOverlay.kt    # Animated 180° compass dial intro (tap to skip)
    ├── screens/
    │   ├── DashboardScreen.kt       # Status card, static Active/Stop controls, 5 modes
    │   └── SettingsScreen.kt        # Appearance, Startup, Notification, Permissions, About
    └── theme/
        ├── Color.kt                 # Charcoal dark & neutral light emerald palettes
        ├── Theme.kt                 # Material 3 color schemes & system bar styling
        └── Type.kt                  # Local Inter font family typography scale
```

<details>
<summary><strong>⚙️ How the background overlay stays alive without Accessibility or Root</strong></summary>

<br />

1. `MainActivity` asks `RotationForegroundService` to start with `FOREGROUND_SERVICE_TYPE_SPECIAL_USE`.
2. Immediately after `startForeground()`, the service synchronously attaches a `1×1` non-focusable, non-touchable `View` via `ReversePortraitOverlay`.
3. On Android 11+ (API 30+), the view is created from a display-bound `createWindowContext(display, TYPE_APPLICATION_OVERLAY, null)` context.
4. `LayoutParams.alpha` is kept at `0.01f` (non-zero so strict OEM window managers like Vivo Funtouch OS keep honoring `screenOrientation`, while well below Android 12's `0.8f` untrusted-touch threshold).
5. `FLAG_LAYOUT_NO_LIMITS` is intentionally omitted so WindowManagerService never strips or ignores the overlay's orientation request.
6. The overlay stays attached across **all 5 modes** — including **AnyAuto** — so apps that normally block 180° rotation still respect full 4-way sensor control.

</details>

---

## 🔒 Permissions & Privacy

AnyRotate requests only the minimum public Android permissions needed for its core rotation functionality:

| Permission | Purpose | Required? |
| :--- | :--- | :---: |
| `SYSTEM_ALERT_WINDOW` | Displays the invisible `1×1` WindowManager overlay that applies orientation across apps. | **Yes** |
| `POST_NOTIFICATIONS` | Shows the pinned active-only notification bar with quick mode buttons and Stop. | **Yes** (API 33+) |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | Keeps rotation control running reliably while you switch apps or press Back. | **Yes** |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Helps prevent aggressive OEM battery savers from stopping the active service. | Recommended |
| `RECEIVE_BOOT_COMPLETED` | Restores your last active rotation after a reboot if enabled in Settings. | Optional |
| `WRITE_SETTINGS` | Optional helper to sync and cleanly restore Android's system auto-rotation setting. | Optional |
| `INTERNET` | Used **only** when you manually tap **Check for update** in Settings. | Manual only |

> **What AnyRotate NEVER uses:** No Accessibility Service · No Usage Access · No Root · No ADB commands · No analytics · No ads · No cloud storage.

---

## 🛠️ Build Locally

**Requirements:** Android Studio (latest), JDK 11+, Android SDK 37.

```bash
# Clone the repository
git clone https://github.com/itzSNSR/AnyRotate.git
cd AnyRotate

# Run unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Build the debug APK
./gradlew :app:assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

---

## 🧪 Testing

Local JVM unit tests live in `app/src/test/java/com/example/AnyRotateUnitTest.kt` and run via **Robolectric** covering:
- All 5 orientation mode mappings (including `AnyAuto` → `SCREEN_ORIENTATION_FULL_SENSOR`)
- Overlay `LayoutParams` safety (`0f < alpha <= 0.8f`, no `FLAG_LAYOUT_NO_LIMITS`)
- Manufacturer detection for background reliability guidance
- Pinned single-ID notification flags (`FLAG_NO_CLEAR` + `deleteIntent`) & clean removal
- `UpdateChecker.isNewerVersion()` semantic version comparisons

---

## 📄 Repository Links

<div align="center">

<table>
  <tr>
    <td align="center">
      <a href="./README.html">
        <img src="./app/src/main/res/drawable/anyrotate_logo_clean.png" width="54" alt="AnyRotate Logo" />
        <br />
        <strong>Interactive HTML README</strong>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/itzSNSR/AnyRotate">
        <br />
        <strong>GitHub · itzSNSR/AnyRotate</strong>
        <br />
        <sub>Source, issues &amp; releases</sub>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/itzSNSR/AnyRotate/releases">
        <br />
        <strong>Latest Releases</strong>
        <br />
        <sub>Check for updates</sub>
      </a>
    </td>
  </tr>
</table>

<br />

<sub>Built with Kotlin, Jetpack Compose &amp; Material 3 · Designed for zero clutter.</sub>

</div>
