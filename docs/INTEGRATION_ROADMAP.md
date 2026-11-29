# NXForge-MTK Integration Roadmap

## Implemented foundations

- Pure-Java MediaTek/GPU classification, including numeric MTK hardware IDs such as mt6789.
- Android app shell and ARM64 JNI/C++ Vulkan physical-device probe.
- Vulkan 1.2/1.3 feature, extension and queue reporting for the current Peanuts Native backend.
- Java readiness evaluator with explicit READY, READY_WITH_LIMITS, MEMORY_BACKEND_REQUIRED,
  BLOCKED and INCOMPLETE outcomes.
- Peanuts Native pinned as a Git submodule at `upstream/peanuts-native`:
  `c10d5fea0463334ce4016501c7cb69366ce526cc`.
- GitHub Actions workflow for Java tests and ARM64 debug APK assembly.

## Remaining stages

1. Collect probe/readiness reports from physical MediaTek devices (Helio G99 / Mali-G57,
   then newer Dimensity devices).
2. Implement a validated guest-memory path for devices without
   `VK_EXT_map_memory_placed`; the external-memory-FD alias experiment and staging/copy
   backend must be evaluated before selection.
3. Implement BC1-BC7 decode/transcode fallback where `textureCompressionBC` is unavailable.
4. Validate Mali subgroup behavior, shader feature gaps, format support, sparse residency,
   memory limits and driver-specific behavior.
5. Integrate the tested native host into the Android app build, with license notices preserved.
6. Build and test individual game profiles. No universal all-games guarantee without
   per-title validation.

## Acceptance criteria

- Java unit tests and Android ARM64 debug APK build pass in CI.
- Probe output matches a physical device's Vulkan properties/features.
- No compatibility PASS when required feature bits are unknown.
- No game is marked supported without boot and rendering test evidence on a named GPU/driver.
