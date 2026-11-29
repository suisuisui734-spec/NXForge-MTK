# NXForge-MTK

Android-focused MediaTek compatibility and performance project.

## Upstream research reference

Peanuts Native upstream: https://github.com/igawa6/peanuts-native

This repository is **not a source mirror** of Peanuts Native. It is a separate project intended for investigation of MediaTek compatibility. No upstream source files have been copied in this initial commit.

## Current status

- Repository scaffold and upstream reference recorded.
- No emulator/runtime code imported.
- MediaTek compatibility is not implemented or verified.
- Any future integration must respect upstream licensing, attribution, and technical compatibility requirements.

## Next engineering steps

1. Inspect the upstream build and native backend requirements.
2. Identify GPU/API assumptions and areas that are vendor-specific.
3. Design a MediaTek compatibility layer without claiming unsupported Vulkan capabilities.
4. Implement incremental, original changes and test on supported devices.
5. Document build, testing, and known limitations.
