# NXForge-MTK

Experimental MediaTek-oriented Android compatibility engineering workspace.

## Current implementation

- Android diagnostic application (API 24+).
- ARM64 native Vulkan probe built with the Android NDK and CMake.
- MediaTek detection for Helio, Dimensity, MTK and common numeric SoC hardware identifiers.
- Reports physical Vulkan devices, extensions, queue capabilities, device-local memory, and
  Vulkan 1.2/1.3 feature bits used by the current Peanuts Native Android replay.
- `MtkVulkanReadiness` evaluates whether the queried device meets the upstream backend's
  base Vulkan requirements, and explains missing memory-backend or texture capabilities.
- Peanuts Native source is pinned as a Git submodule at `upstream/peanuts-native`.

## Build locally

Requirements: JDK 17, Android SDK platform 35, Android NDK 27.2.12479018, CMake 3.22.1,
and Gradle 8.9.

From the repository root:

    gradle test assembleDebug --no-daemon

For a checkout including the upstream source:

    git clone --recurse-submodules https://github.com/suisuisui734-spec/NXForge-MTK.git

The debug APK is generated under `app/build/outputs/apk/debug/`. CI publishes the
ARM64 debug APK as a workflow artifact after a successful build.

## Important limitations

This is **not yet a working Switch game runtime or a full Peanuts Native integration**.
The upstream submodule is pinned for source tracking and porting work; it is not currently
compiled into the NXForge APK.

The upstream Android replay requires Vulkan 1.3 and specific features, including placed
guest-memory mappings. Mali support is explicitly unvalidated upstream. NXForge now reports
those requirements, but does not yet implement the alternative guest-memory mapping or BC
texture-decode paths needed on devices missing those capabilities.

A readiness PASS is not a guarantee that any particular game runs. Per-game memory,
shader, texture, profile, and physical-device testing remain necessary.

See [MediaTek porting notes](docs/MEDIATEK_PORTING.md), [upstream assessment](docs/UPSTREAM_ASSESSMENT.md),
[integration roadmap](docs/INTEGRATION_ROADMAP.md), and [Vulkan probe notes](docs/VULKAN_PROBE.md).
