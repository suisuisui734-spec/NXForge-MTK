# Upstream assessment notes

**Reference:** Peanuts Native — https://github.com/igawa6/peanuts-native

This is an assessment pointer, not a copied source-code mirror.

## Transfer status

A complete mirror has not been performed. The upstream repository contains a large source tree and binary assets; this connected GitHub workflow cannot perform a faithful full Git clone/mirror. No upstream implementation files are reproduced here.

## MediaTek adaptation work

MediaTek support must be treated as an engineering effort rather than a label change. Before implementation, examine the upstream backend and build assumptions, verify the relevant Vulkan capabilities on target devices, and isolate vendor-specific behavior behind a compatibility interface. The project should clearly distinguish experimental, tested, and unsupported configurations.

## License and attribution

Review the upstream repository's license and notices directly at the upstream URL before incorporating any upstream material. This repository currently contains only original project notes and links.
