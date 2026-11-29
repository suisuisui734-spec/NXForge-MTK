# NXForge-MTK

Experimental MediaTek-oriented compatibility engineering project.

## Implemented

- Pure-Java GPU/vendor classifier for MediaTek/MTK and Mali strings.
- Diagnostic report builder that records observed device/GPU strings and externally observed Vulkan version/extensions.
- Unit tests for classification and report formatting.

## Important limitations

This is **not a Peanuts Native source mirror, emulator fork, graphics driver, or renderer integration**. It does not create Vulkan capabilities, install drivers, or claim games are compatible. Classification is heuristic and is only a starting point for device-specific engineering.

## Run tests

From `mtk-compat` with JDK 17 and Gradle installed:

```sh
gradle test
```

See [upstream assessment](docs/UPSTREAM_ASSESSMENT.md) and [compatibility module](mtk-compat/README.md).
