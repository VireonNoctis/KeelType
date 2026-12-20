# Android application

Native Kotlin application with the first Phase 2 direct-input IME slice. It registers a system input method, provides tap-based QWERTY/symbol and editor-aware layouts, and exposes Android-owned enable/select actions in the launcher activity. Prediction, personalisation, encrypted user storage, optional input modes and sync are not implemented.

## Toolchain

- JDK 17
- Android Gradle Plugin 9.5.0
- Gradle 9.9.1 through the committed wrapper
- Minimum SDK 26
- Compile/target SDK defaults: 37

The current CI build passed on API 36 with -Pkeeltype.compileSdk=36 -Pkeeltype.targetSdk=36, including unit tests and debug APK assembly. That does not change the app's API 37 defaults. API 37 build verification remains open until the runner exposes the stable platform package.

## Commands

From the repository root:

- ./android/gradlew -p android :app:testDebugUnitTest :app:assembleDebug
- ./android/gradlew -p android :app:testDebugUnitTest :app:assembleDebug -Pkeeltype.compileSdk=36 -Pkeeltype.targetSdk=36

The API 36 override matches the current CI baseline. CI publishes the resulting debug APK as the `keeltype-debug-apk-api36` Actions artifact for seven days, alongside its size and SHA-256 checksum in the workflow log. This is a debug-signed test build, not a production release. Test enable/select, editor actions, Unicode deletion and password-field behaviour on physical devices before release.

The application ID and namespace are dev.keeltype.app.
