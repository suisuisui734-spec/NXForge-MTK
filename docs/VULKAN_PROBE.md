# Native Vulkan Probe

## What it does

The Android app calls NativeVulkanProbe.runProbe() through JNI. The C++ library links against Android's Vulkan loader and performs these read-only diagnostic operations:

1. Calls vkCreateInstance requesting Vulkan 1.0.
2. Enumerates physical Vulkan devices.
3. Reads each device's reported properties and Vulkan API version.
4. Enumerates queue-family flags and reports whether graphics and compute queues are present.
5. Enumerates device extension names and checks for VK_KHR_swapchain.
6. Sums heaps marked as device-local by the Vulkan driver.

## What it does not do

- It does not create a Vulkan logical device or queue.
- It does not create an Android surface or swapchain.
- It does not submit commands, render a frame, or benchmark performance.
- It does not enable, replace, patch, or install a GPU driver.
- It does not certify that a particular game or emulator will work.

An extension being listed by a driver is only an enumeration result. It is not proof that a complete rendering path is functional.

## ABI and Android version

The current APK build is restricted to arm64-v8a and sets Android API 24 as its minimum SDK. Vulkan availability depends on the Android system image and the device's installed Vulkan implementation; a compatible CPU ABI alone is not sufficient.

## Interpreting failures

The JSON report includes the failing Vulkan stage and numeric VkResult where applicable. A successful instance creation with zero physical devices is reported as unavailable. A native library loading error is shown separately by the Android UI.

## Validation still required

The implementation must be built by CI and exercised on physical devices, including the intended MediaTek/Mali targets. The driver-reported name, API version, extension list, and device properties should be compared with a trusted device-side diagnostic before further renderer integration.
