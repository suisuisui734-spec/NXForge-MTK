# Upstream assessment and adaptation plan

Upstream project reference: https://github.com/igawa6/peanuts-native

NXForge-MTK is an independent engineering workspace. No upstream implementation code has been copied into this repository.

## Initial observations

- Upstream is a native Android project with extensive C/C++ code and Android front-end components.
- MediaTek/Mali compatibility cannot be achieved by changing labels or device checks alone.
- Renderer/Vulkan behavior must be verified on actual target devices; device detection is not proof of backend compatibility.

## Plan

1. Build an independent GPU/vendor diagnostic layer.
2. Collect device model, GPU renderer/vendor strings, Vulkan API version and extension inventory from a trusted device-side probe.
3. Compare observed capability data against the upstream renderer's requirements.
4. Add narrowly scoped compatibility work with explicit feature gates, tests and logs.
5. Validate on real MTK devices and maintain a tested-device matrix.

## Current scope

The initial module classifies GPU/vendor strings and formats a diagnostic report. It deliberately does not synthesize Vulkan capability data, override drivers, or launch a game renderer.
