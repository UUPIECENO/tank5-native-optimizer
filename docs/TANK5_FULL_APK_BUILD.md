# TANK 5 full native APK build

This repository has two Android build lanes:

- `tank5-android.yml`: fast launcher/UI smoke test. It uses `-PnxPackEngine=fake` and is **not a playable or game-preparation release**.
- `tank5-native-apk.yml`: full ARM64 package. It builds the Android on-device Prepare engine with `peanuts/scripts/ondevice-stage.sh`, then packages the native Python, Capstone, LZ4, ZBIC, NativeAOT shader translator, SPIR-V validator and tool bundle into the APK. The Gradle build uses the default native pack engine, not the fake engine.

## What a successful full build proves

The CI verifies that:
- The TANK 5 hardware-identity helper passes its JVM tests.
- The on-device packer stage contains the native libraries and Python modules required by Gradle.
- Gradle produces a signed debug APK.
- The APK contains the real on-device Prepare engine assets and ARM64 libraries.
- The APK signature verifies and a SHA-256 checksum is emitted.

## What it does not prove

A cloud build cannot prove that the APK launches on a physical TANK 5, that the vendor Vulkan driver renders a given game correctly, or that thermals and frame pacing are stable. Those require on-device checks and game-specific logs. Do not describe an APK as TANK 5 hardware-validated until that testing is done.

The APK is a debug-signed, arm64-v8a test build. It does not bundle Nintendo game data, firmware or keys. Users must provide their own legally obtained files.
