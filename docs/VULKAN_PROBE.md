# Native Vulkan Probe

## What it does

The Android app calls NativeVulkanProbe.runProbe() through JNI. The C++ library links against
Android's Vulkan loader and performs these read-only diagnostic operations:

1. Queries the loader's supported Vulkan API version and requests up to Vulkan 1.3.
2. Enumerates physical Vulkan devices and reads their reported properties and API versions.
3. Enumerates queue-family flags, including whether one family supports both graphics and compute.
4. Enumerates device extensions, including `VK_KHR_swapchain`,
   `VK_KHR_map_memory2`, and `VK_EXT_map_memory_placed`.
5. Queries Vulkan 1.2/1.3 feature bits used by the current Peanuts Native replay:
   timeline semaphores, dynamic rendering, update-after-bind sampled-image descriptors,
   partially-bound descriptors and runtime descriptor arrays.
6. When `VK_EXT_map_memory_placed` is advertised, queries its `memoryMapPlaced` feature bit.
7. Reports BC texture-compression support and device-local heap size.

The feature query uses the extension structure type from the Vulkan
`VK_EXT_map_memory_placed` specification because the Android NDK version used for this
project predates that extension's public header definition. If the extension is not
advertised, or its feature query cannot be made, the feature is reported as unknown rather
than being assumed true.

## Readiness interpretation

`MtkVulkanReadiness` compares the report against the minimum requirements documented by the
pinned Peanuts Native Android replay:

- Vulkan 1.3.
- One queue family with both graphics and compute capability.
- `VK_KHR_swapchain`.
- Timeline semaphores and dynamic rendering.
- Update-after-bind sampled-image descriptors, partially-bound descriptors and runtime
  descriptor arrays.
- `VK_KHR_map_memory2`, `VK_EXT_map_memory_placed` and the `memoryMapPlaced` feature.

The result is one of:

- `READY`: reported base backend requirements are present.
- `READY_WITH_LIMITS`: base requirements are present, but BC texture compression is missing.
- `MEMORY_BACKEND_REQUIRED`: the current guest-memory mapping path is not available.
- `BLOCKED`: a mandatory Vulkan version, queue, extension or feature is missing.
- `INCOMPLETE`: the probe could not confirm the required data.

Even `READY` is not a game compatibility guarantee. Per-game RAM, shader, texture format,
sparse residency, driver behavior and runtime stability must still be tested.

## What it does not do

- It does not create a Vulkan logical device, swapchain or command queue.
- It does not submit commands, render a frame or benchmark performance.
- It does not install, replace, patch or activate a GPU driver.
- It does not implement the alternative guest-memory backend needed by devices without
  placed mappings.
- It does not decode/transcode BC textures when the GPU lacks native BC support.
- It does not certify that a particular game or emulator will work.

An extension being listed by a driver is only an enumeration result. It is not proof that a
complete rendering path is functional.

## ABI and Android version

The current diagnostic APK is restricted to `arm64-v8a` and sets Android API 24 as its
minimum SDK. This is only the minimum for the diagnostic application. The pinned Peanuts
Native game runtime has stricter requirements, including Android API 33 or newer.

Vulkan availability depends on the Android system image and the device's installed Vulkan
implementation; a compatible CPU ABI alone is not sufficient.

## Interpreting failures

The JSON report includes the failing Vulkan stage and numeric VkResult where applicable.
A successful instance creation with zero physical devices is reported as unavailable.
A native library loading error is shown separately by the Android UI.

## Validation still required

The implementation must be exercised on physical devices, especially Helio G99 / Mali-G57
and newer MediaTek Dimensity devices. Compare the driver-reported GPU, API version, feature
bits, extension list and memory properties with a trusted device-side diagnostic. A real
readiness report from a Mali device is required before selecting or implementing a memory
fallback.
