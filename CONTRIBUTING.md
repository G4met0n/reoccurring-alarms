# Contributing to reoccurring alarms

Thank you for your interest in contributing to **reoccurring alarms** (`RAllarms`)!

## Prerequisites
- Android Studio (or Android SDK with API 35 installed)
- JDK 17+

## Building & Running Tests

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build a minified release APK
./gradlew assembleRelease
```

## Guidelines
- **Offline & lightweight:** Keep the app strictly local with no network permissions, analytics, or external trackers.
- **No personal data or secrets:** Never commit signing keystores (`*.jks`, `*.keystore`), `local.properties`, or local paths.
- **Pull requests:** Fork the repository, create a feature branch, add or update unit tests for your changes, verify `./gradlew testDebugUnitTest` passes, and open a pull request describing what changed and why.
