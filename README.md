# reoccurring alarms (`RAllarms`)

Lightweight native Android app (**Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **AlarmManager**) for scheduling exact recurring alarms and notifications.

- **Package ID**: `com.meatproxy.reoccurringalarms`
- **Home Screen Label**: `RAllarms`
- **Version**: `1.0`
- **Min SDK**: Android 8.0 (API 26) · **Target SDK**: Android 15 (API 35)

## Features
- **Custom Frequency & Minute Offset**: Set any interval in hours or minutes anchored to a minute offset (`:00`–`:59`, defaults to `xx:00`).
- **Ring Modes**: Choose **Alarm** (looping alarm audio + lock-screen dismiss screen), **Notification** (standard notification chime), or **Not at all** (silent, optional vibration pulse).
- **Per-Alarm Vibration**: Independent On/Off vibration switch.
- **Active Days & Active Hours**: Filter by days of the week and active hours via **All Day**, a **Start–End Time Window** (including overnight windows), or an individual **00–23 Hour Grid**.
- **Turn Off During DND / Silent**: Suppress triggers while Do Not Disturb or Silent/Vibrate mode is active without breaking future schedules.
- **Themes & Settings**: **White**, **Black** (default), and pure `#000000` **AMOLED** themes, plus direct shortcuts to Android permissions and battery optimization settings.

## Download APK

Grab the latest prebuilt APK from the [Releases](../../releases) page or directly from [`releases/reoccurring-alarms-v1.0.apk`](releases/reoccurring-alarms-v1.0.apk).

## Building from Source

```bash
./gradlew testDebugUnitTest assembleRelease
```

The R8-minified release APK is output to `app/build/outputs/apk/release/app-release.apk`.

## Contributing

Contributions, bug reports, and feature requests are welcome! See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines on building locally, running tests, and submitting pull requests.

## License

Licensed under the [MIT License](LICENSE).
