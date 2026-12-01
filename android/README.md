# Android application

Native Kotlin application shell. Phase 1 provides the settings foundation and generated design resources. The InputMethodService, editor adapter and actual keyboard preferences are Phase 2 work.

## Toolchain

- JDK 17
- Android Gradle Plugin 9.5.0
- Gradle 9.9.1 through the committed wrapper
- Minimum SDK 26
- Compile/target SDK defaults: 37

The current CI build uses API 36 as its available stable SDK baseline and passes -Pkeeltype.compileSdk=36 -Pkeeltype.targetSdk=36. That does not change the app's API 37 defaults. API 37 build verification remains open until the runner exposes the stable platform package.

## Commands

From the repository root:

- ./android/gradlew -p android :app:assembleDebug
- ./android/gradlew -p android :app:assembleDebug -Pkeeltype.compileSdk=36 -Pkeeltype.targetSdk=36

The application ID and namespace are dev.keeltype.app.
