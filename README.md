<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.webp" width="120" alt="Luma logo" />
</p>

<h1 align="center">Luma — Emergency SOS</h1>

<p align="center">
  <b>Your personal safety companion for Android</b><br/>
  Quickly alert trusted contacts when you're in danger.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white" alt="Android" />
  <img src="https://img.shields.io/badge/Min%20SDK-26-blue" alt="Min SDK 26" />
  <img src="https://img.shields.io/badge/Target%20SDK-35-blue" alt="Target SDK 35" />
  <img src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Compose" />
  <img src="https://img.shields.io/badge/License-All%20Rights%20Reserved-red" alt="License" />
</p>

---

## 📸 Screenshots

<p align="center">
  <img src="screenshots/splash.jpg" width="200" alt="Splash Screen" />
  &nbsp;&nbsp;&nbsp;
  <img src="screenshots/home.jpg" width="200" alt="Home Screen" />
  &nbsp;&nbsp;&nbsp;
  <img src="screenshots/settings.jpg" width="200" alt="Settings" />
</p>

<p align="center">
  <i>Splash Screen</i> &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
  <i>Home Screen</i> &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
  <i>Settings</i>
</p>

---

## ✨ Features

### 🚨 SOS Emergency Flow
- **One-tap SOS activation** from the home screen
- **Sequential contact calling** — automatically dials your emergency contacts one by one
- **20-second countdown timer** between each call with visual progress ring
- **Cancel SOS** at any time with confirmation dialog

### 📇 Smart Contact Management
- **Pick from device contacts** with search and pagination (loads 50 at a time)
- **Multi-contact support** — add up to 5 emergency contacts with priority ordering
- **Drag-to-reorder** contact priority
- **Sync-based saving** — add/remove contacts without losing existing selections

### 📱 SMS Alerts
- **Automatic SMS alerts** to all emergency contacts when SOS is triggered
- **Customizable SOS message** from Settings
- **Optional GPS location sharing** — appends a Google Maps link to your SMS

### 🔐 Permissions & Privacy
- **Guided onboarding** with permission explanations
- **Granular permissions** — Phone, SMS, Contacts, Location (all optional and explained)
- **Built-in Privacy Policy** screen
- **No data leaves your device** — all contacts and preferences stored locally

### ⚙️ Settings
- **Dark theme** by default with Material You dynamic colors
- **Toggle SMS alerts** on/off
- **Toggle location sharing** on/off
- **Edit SOS message** template
- **Backup emergency numbers** (112 & 100) always accessible

---

## 🏗 Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 2.0 |
| **UI** | Jetpack Compose + Material 3 |
| **Architecture** | MVVM (ViewModel + StateFlow) |
| **DI** | Hilt (Dagger) |
| **Database** | Room |
| **Preferences** | DataStore |
| **Navigation** | Compose Navigation |
| **Location** | Google Play Services (FusedLocationProvider) |
| **Async** | Kotlin Coroutines + Flow |
| **Permissions** | Accompanist Permissions |
| **Build** | Gradle KTS with Version Catalog |
| **Min SDK** | 26 (Android 8.0 Oreo) |
| **Target SDK** | 35 (Android 15) |

---

## 🚀 Build & Run

### Prerequisites

- **Android Studio** Ladybug or newer
- **JDK 17** or higher
- An Android device or emulator running **API 26+**

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/luma.git
   cd luma
   ```

2. **Open in Android Studio**
   - File → Open → select the project root folder

3. **Sync Gradle**
   - Android Studio will automatically sync. If not, click **File → Sync Project with Gradle Files**

4. **Run the app**
   - Select your device/emulator
   - Click ▶️ **Run** (or `Shift + F10`)

### Build APK

```bash
./gradlew assembleDebug
```

The APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

---

## 📂 Project Structure

```
app/src/main/java/com/yourname/luma/
├── data/
│   ├── local/
│   │   ├── dao/              # Room DAOs
│   │   └── database/         # Room entities & database
│   └── repository/           # Repository implementations
├── di/                       # Hilt DI modules
├── domain/
│   ├── model/                # Domain models (DeviceContact)
│   └── repository/           # Repository interfaces
├── service/                  # SOS timer foreground service
├── ui/
│   ├── navigation/           # Navigation graph & screen routes
│   ├── screens/              # Compose UI screens
│   ├── theme/                # Material 3 theme & colors
│   └── viewmodel/            # ViewModels
└── util/                     # Utilities (ContactsReader)
```

---

## 🔒 Privacy Policy

Luma takes your privacy seriously.

- **All data stays on your device.** Emergency contacts, preferences, and settings are stored locally using Room and DataStore. No data is transmitted to any server.
- **Contacts are read-only.** Luma reads your device contacts solely to let you pick emergency contacts. It never modifies, uploads, or shares your contact list.
- **Location is optional.** If enabled, your GPS coordinates are included only in the SOS SMS sent to your chosen emergency contacts. Location data is never stored or shared beyond that single SMS.
- **No analytics or tracking.** Luma does not include any analytics SDKs, ad networks, or third-party tracking services.

---

## ⚠️ Disclaimer

> **Luma is a personal safety tool and does NOT replace official emergency services.**
>
> - Always call **112** (India national emergency) or **100** (Police) when in immediate danger.
> - Luma relies on your device's phone, SMS, and network connectivity to function. It cannot guarantee message delivery or call completion.
> - The developers of Luma are not liable for any failure to reach emergency contacts or services. Use this app as a **supplement** to — not a substitute for — official emergency channels.
> - By using Luma, you acknowledge that it is provided **"as is"** without warranty of any kind.

---

## 📄 License

All rights reserved. This project is not open-source. Unauthorized copying, modification, or distribution is prohibited.

---

<p align="center">
  Made with ❤️ for personal safety
</p>
