# NXForge-MTK Integration Roadmap

## Implemented foundations

- Pure-Java GPU/vendor classification and diagnostic model.
- Android application shell with device information and a user-triggered native Vulkan probe.
- ARM64 JNI/C++ probe that creates a Vulkan 1.0 instance and enumerates physical devices, queue families, device extensions, and device-local memory heaps.
- GitHub Actions workflow that runs Java unit tests and assembles the ARM64 debug APK.

## Remaining stages

1. **Build verification** — confirm the new GitHub Actions run passes and download the debug APK artifact.
2. **Physical-device validation** — install and run on MediaTek Mali devices, recording Android version, exact SoC, GPU name, driver version, Vulkan API version, extensions, logs, and failures.
3. **Probe hardening** — handle driver-specific enumeration edge cases and add structured automated checks without assuming that every reported extension is usable in every context.
4. **Upstream integration review** — map Peanuts Native build targets, native dependencies, Android ABI support, Vulkan requirements, and licensing before importing source. Preserve required upstream license and attribution notices.
5. **Renderer integration** — only after device validation, design a backend/compatibility layer and add a selectable path with safe fallback. Do not claim driver replacement or game compatibility until demonstrated.

## Acceptance criteria

- Java unit tests and Android ARM64 debug build pass in CI.
- App installs and opens on a physical Android ARM64 device.
- Vulkan enumeration results match independently collected device diagnostics.
- Missing Vulkan support or loader errors are reported without crashing the app.
- Real MediaTek device test evidence is documented.
- No claims of renderer activation or game compatibility without test evidence.
