# TANK5 Native Optimizer 0.1.2

## New: TANK5 Control Center

Settings → Help → **TANK5 專用控制中心**

- Shows the detected SoC, GLES renderer evidence, GPU tier and available/total RAM.
- Shows the selected Vulkan driver and the last collected system Vulkan readiness summary.
- Shows Android thermal status and battery-cell temperature, with an explicit warning that this is not GPU-die temperature.
- Provides direct access to the full Vulkan Readiness check and the graphics self-test.
- Copies or shares a complete diagnostic report, including device, driver, Vulkan, thermal, battery and latest game-log facts.

## Safety and compatibility

- The Android system Vulkan driver remains the default for the not-yet-device-validated TANK 5.
- MaliSX2 remains manually testable; it is not automatically forced on TANK 5.
- Experimental PanVK is not automatically selected.
- Renderer-reported GPU values are kept separate from SoC-inferred G720 family information. MC12 is not claimed as a live renderer reading unless the driver reports it.
- No game data, firmware or keys are bundled.

## Build and validation

- Version: 0.1.2
- Package: `dev.nxnative.android.tank5`
- ABI: `arm64-v8a`
- Pack engine: native on-device Prepare engine (not FakeEngine)
- Build signature: debug signing key
- Cloud checks: Prepare engine build, Gradle APK build, required native library/assets presence, APK signature, zipalign and ARM64 16 KiB PT_LOAD alignment.

A successful cloud build is not a substitute for a physical TANK 5 test. The next validation step is to run the readiness check and graphics self-test on the phone, then test individual games and submit the generated diagnostic report.
