# NXForge-MTK

Experimental MediaTek-oriented Android diagnostics and compatibility engineering project.

## Current implementation

- Android application module (app) targeting Android API 24+.
- ARM64 (arm64-v8a) native library built with the Android NDK and CMake.
- JNI Vulkan probe that creates a Vulkan 1.0 instance and enumerates physical devices.
- Reports Vulkan device name/type, vendor and device IDs, Vulkan API version, raw driver version, queue-family capabilities, selected extension availability, and device-local heap size.
- Pure-Java GPU/vendor classifier and diagnostic module (mtk-compat).
- GitHub Actions workflow for Java tests and ARM64 debug APK assembly.

## Build locally

Requirements: JDK 17, Android SDK platform 35, Android NDK 27.2.12479018, CMake 3.22.1, and Gradle 8.9.

From the repository root, run:

    gradle test assembleDebug --no-daemon

The debug APK is generated under:

    app/build/outputs/apk/debug/

The APK is ARM64-only by design. CI publishes the generated debug APK as a workflow artifact after a successful build.

## Important limitations

This is **not yet a Peanuts Native port, emulator fork, graphics driver, or renderer integration**. The Vulkan probe only enumerates the system Vulkan loader and physical devices. It does not create a logical device, render frames, run game workloads, replace/enable drivers, or prove game compatibility.

The app has not yet been validated on physical MediaTek hardware. Successful APK compilation is not the same as runtime validation on a Helio or Dimensity device.

See [upstream assessment](docs/UPSTREAM_ASSESSMENT.md), [integration roadmap](docs/INTEGRATION_ROADMAP.md), and [Vulkan probe notes](docs/VULKAN_PROBE.md).
