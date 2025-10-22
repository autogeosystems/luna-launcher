# Luna Launcher

A simple and secure Android kiosk launcher designed for creating a kid-safe smartphone environment. Luna Launcher restricts device access to parent-approved apps while providing a temporary unlock mechanism for parental supervision.

## Overview

Luna Launcher transforms any Android device into a restricted kiosk mode phone, perfect for:
- Giving children limited smartphone access
- Creating focused single-app devices
- Parental control scenarios
- Emergency contact-only phones

## Features

### Kiosk Mode
- **Full-screen immersive mode** - Hides system UI and navigation
- **Home screen replacement** - Acts as the default launcher
- **Back button disabled** - Prevents escaping kiosk mode
- **Single app access** - Currently configured for WhatsApp only

### Parent Controls
- **PIN-protected unlock** - Secure 4-digit PIN access
- **Temporary unlock** - 15-minute window to access full device
- **Persistent notification** - Shows unlock status with countdown
- **Manual re-lock** - Tap notification to lock immediately before timer expires
- **Automatic re-lock** - Device automatically returns to kiosk mode after timeout

### User Interface
- Clean, kid-friendly design
- Large, easy-to-tap buttons
- Clear visual feedback
- Simple navigation

## Installation

### Prerequisites
- Android device (API level varies - check `app/build.gradle.kts`)
- Android Studio (for building from source)
- USB debugging enabled (for installation)

### Build from Source

1. Clone the repository:
```bash
git clone https://github.com/yourusername/luna-launcher.git
cd luna-launcher
```

2. Open the project in Android Studio

3. Build and run:
```bash
./gradlew assembleDebug
```

4. Install the APK:
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Setting as Default Launcher

1. After installation, press the Home button
2. Select "Luna Launcher" from the launcher chooser
3. Tap "Always" to set as default

## Configuration

### Changing the Parent PIN

Edit `MainActivity.kt` line 31:

```kotlin
private const val PARENT_PIN = "1234" // Change this to your secure PIN!
```

**Important**: Change this before deploying to a production device!

### Changing Allowed App

Edit `MainActivity.kt` line 30 to allow a different app:

```kotlin
private const val WHATSAPP_PACKAGE = "com.whatsapp" // Change to any package name
```

To find an app's package name:
```bash
adb shell pm list packages | grep appname
```

### Adjusting Unlock Duration

Edit `MainActivity.kt` line 32:

```kotlin
private const val UNLOCK_DURATION_MINUTES = 15 // Set your desired duration
```

## Permissions

Luna Launcher requires the following permissions:

- **SYSTEM_ALERT_WINDOW** - Display overlay windows
- **REORDER_TASKS** - Manage task stack for kiosk functionality
- **POST_NOTIFICATIONS** - Show unlock status notification

## Technical Details

### Architecture
- **Language**: Kotlin
- **UI Framework**: Android View System
- **Build System**: Gradle with Kotlin DSL
- **Minimum SDK**: Check `app/build.gradle.kts`

### Key Components

- **MainActivity** - Core launcher and kiosk logic
- **Kiosk state management** - SharedPreferences-based persistence
- **Timer system** - Handler-based auto-relock mechanism
- **Notification system** - Persistent unlock status indicator

### Kiosk Mechanism

The app registers as a HOME category launcher with high priority:

```xml
<intent-filter android:priority="1000">
    <action android:name="android.intent.action.MAIN" />
    <category android:name="android.intent.category.LAUNCHER" />
    <category android:name="android.intent.category.HOME" />
    <category android:name="android.intent.category.DEFAULT" />
</intent-filter>
```

## Security Considerations

### Current Limitations

- PIN is hardcoded in source (should be user-configurable)
- No PIN recovery mechanism
- No encryption of stored preferences
- Accessible via USB debugging if enabled
- Can be uninstalled from Settings if accessible

### Recommended Security Enhancements

1. **Encrypt the PIN** - Store hashed PIN in encrypted SharedPreferences
2. **Disable Settings access** - Prevent uninstallation
3. **Add recovery mechanism** - Email/SMS-based PIN reset
4. **Multi-app support** - Allow parents to configure allowed apps
5. **Usage tracking** - Log app usage and time spent
6. **Remote management** - Cloud-based configuration updates

## Future Enhancements

- [ ] Configurable PIN via settings screen
- [ ] Multiple allowed apps with selection UI
- [ ] Time-based restrictions (screen time limits)
- [ ] Usage statistics and reports
- [ ] Emergency contact quick-dial
- [ ] SOS/panic button
- [ ] Geofencing and location tracking
- [ ] Web content filtering
- [ ] Remote management portal
- [ ] Multi-profile support (multiple kids)

## Development

### Project Structure

```
luna-launcher/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/lunalauncher/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   └── ui/theme/
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   ├── drawable/
│   │   │   │   └── values/
│   │   │   └── AndroidManifest.xml
│   │   ├── test/
│   │   └── androidTest/
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

### Building for Release

1. Generate a signing key:
```bash
keytool -genkey -v -keystore luna-launcher.jks -keyalg RSA -keysize 2048 -validity 10000 -alias luna
```

2. Configure signing in `app/build.gradle.kts`

3. Build release APK:
```bash
./gradlew assembleRelease
```

## Troubleshooting

### Cannot exit kiosk mode
- Use parent unlock PIN
- Or connect via ADB: `adb shell am start -a android.settings.SETTINGS`

### WhatsApp button doesn't work
- Ensure WhatsApp is installed
- Check package name matches: `com.whatsapp`

### Notification doesn't appear
- Grant notification permission when prompted
- Check notification settings for Luna Launcher

### Device boots to different launcher
- Re-select Luna Launcher as default home app
- Check launcher priority in manifest

## Contributing

Contributions are welcome! Please feel free to submit issues or pull requests.

### Guidelines
- Follow Kotlin coding conventions
- Add comments for complex logic
- Test on multiple Android versions
- Update README for new features

## License

[Add your chosen license here - MIT, Apache 2.0, GPL, etc.]

## Disclaimer

This software is provided for educational and parental control purposes. Users are responsible for:
- Complying with local laws regarding device monitoring
- Ensuring appropriate use with consent where required
- Regular security updates and monitoring
- Maintaining emergency access mechanisms

## Support

For questions, issues, or feature requests, please open an issue on GitHub.

## Acknowledgments

Built with:
- Kotlin
- Android SDK
- Gradle build system
