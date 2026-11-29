# NXForge MTK Compatibility Diagnostics

A small Java 17 module, intentionally independent of Android framework APIs so it can be unit tested and later wired into an Android front-end.

The detector consumes strings supplied by a device-side probe. It classifies likely vendor/GPU family and formats Vulkan information supplied by that probe. It does **not** query Vulkan by itself.
