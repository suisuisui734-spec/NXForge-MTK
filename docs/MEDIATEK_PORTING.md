# NXForge-MTK: MediaTek Porting Notes

## Upstream baseline

NXForge tracks Peanuts Native as a Git submodule at `upstream/peanuts-native`.
The pinned upstream commit is `c10d5fea0463334ce4016501c7cb69366ce526cc`
(2026-11-28). Upstream repository: https://github.com/igawa6/peanuts-native

The upstream root currently carries an MIT license. Some Android build options and bundled
components have separate licensing terms; check `android/NOTICE.md` and the relevant
component license before redistributing a build. Keep upstream notices and attribution.

Clone with source checkout:

```sh
git clone --recurse-submodules https://github.com/suisuisui734-spec/NXForge-MTK.git
```

## What the upstream Android replay requires

The pinned upstream Android readiness documentation and `dm/gfx/vk_android/vka_dev.c`
state that the current host needs:

- 64-bit ARM and Android 13 / API 33 or newer.
- Vulkan 1.3, a queue family with both graphics and compute support.
- Timeline semaphores and dynamic rendering.
- A swapchain, update-after-bind sampled-image descriptors, partially-bound descriptors,
  and runtime descriptor arrays.
- `VK_KHR_map_memory2`, `VK_EXT_map_memory_placed`, and the
  `memoryMapPlaced` feature for its current guest-memory path.

The upstream notes explicitly say Mali, Xclipse and PowerVR have not been validated.
Without a usable placed-memory mapping or a validated alternative, the current renderer
cannot see guest memory and game draws are disabled. The upstream code has an experimental
external-memory-FD alias path, but its notes only identify an Adreno 830 result; that is
not evidence of Mali support.

A second likely Mali gap is BC texture compression. When
`textureCompressionBC` is unavailable, a general BC1-BC7 GPU decode/transcode path is
needed for games that use those formats. That path is not implemented here.

## NXForge changes in this milestone

- Detects common MediaTek SoC identifiers such as `mt6789`, as well as Helio/Dimensity
  strings, without treating generic ARM CPU strings as Mali.
- The Android Vulkan probe reports the queue, extensions and Vulkan 1.2/1.3 feature bits
  relevant to the current upstream backend, plus the placed-memory feature when exposed.
- `MtkVulkanReadiness` classifies the current backend requirements as READY,
  READY_WITH_LIMITS, MEMORY_BACKEND_REQUIRED, BLOCKED or INCOMPLETE.
- The upstream baseline is pinned as a submodule, rather than copied into the diagnostic
  app's Android build. This keeps upstream history and its license notices intact.

## What is not finished

This milestone does not yet implement the external-memory-FD guest-memory alias path,
a staging/copy guest-memory backend, BC texture decoding, Mali-specific shader workarounds,
or a Vulkan renderer inside the NXForge diagnostics APK. It also does not build every Switch
title. A readiness PASS means only that the queried base Vulkan requirements are present;
game-specific profile, memory, shader, texture and runtime testing still apply.

## Next engineering stages

1. Capture real readiness reports from Helio G99 / Mali-G57 and newer Dimensity / Mali devices.
2. Implement and test a guest-memory backend that does not require placed mappings; compare
   external-memory-FD aliasing with an explicit staging/copy design.
3. Add BC1-BC7 decode/transcode fallback for games and formats that need it.
4. Validate subgroup sizes, shared-memory limits, format support, sparse residency and shader
   feature gaps using per-game readiness profiles.
5. Build selected game profiles, then test boot, rendering, input, audio, save safety,
   frame pacing, memory use and thermal stability on physical devices.

Only advertise a game as supported after its own test evidence is recorded.
