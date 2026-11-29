# NXForge-MTK Integration Roadmap

## Current scope

The repository currently contains a standalone Java diagnostic/classification module. It does not yet include the Peanuts Native upstream engine, Android app integration, native Vulkan probing, rendering backend, or a built APK.

## Next stages

1. **CI verification** — run the existing Java 17 unit tests on GitHub Actions for pushes and pull requests.
2. **Android app shell** — create a minimal Android application module that exposes device/GPU diagnostics in-app; keep this separate from upstream native code.
3. **Runtime probe** — implement a real Vulkan instance/device enumeration using Android NDK and JNI. Report available devices, API level, extensions and supported features; do not infer that support means a game will run.
4. **Upstream integration review** — map Peanuts Native build targets, native dependencies, Android ABI support, Vulkan requirements, and licensing before importing any source. Keep upstream attribution/license notices.
5. **MediaTek validation matrix** — test on actual MTK devices and record GPU, Android version, driver version, probe result, logs and known limitations.
6. **Renderer integration** — only after the above: design a backend/compatibility layer and add a selectable path with safe fallback. Avoid claiming a driver replacement or game compatibility until verified.

## Acceptance criteria

- CI test job is green.
- Android app builds for arm64-v8a at minimum.
- Runtime Vulkan probe is device-derived and gracefully handles missing Vulkan or permission/API failures.
- No false claims of renderer/driver activation.
- Test evidence from real MediaTek devices is documented.
