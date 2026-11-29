package dev.nxforge.mtk;

import java.util.StringJoiner;

/** Creates transparent diagnostics without asserting that a renderer is compatible. */
public final class DeviceDiagnostic {
    private DeviceDiagnostic() {}

    public static String build(String manufacturer, String model, String hardware,
                               String gpuVendor, String gpuRenderer, VulkanProbeData vulkan) {
        GpuProfile profile = MtkGpuDetector.classify(manufacturer, hardware, gpuVendor, gpuRenderer);
        StringJoiner out = new StringJoiner("\\n");
        out.add("NXForge-MTK device diagnostic");
        out.add("Manufacturer: " + safe(manufacturer));
        out.add("Model: " + safe(model));
        out.add("Hardware: " + safe(hardware));
        out.add("GPU vendor: " + safe(gpuVendor));
        out.add("GPU renderer: " + safe(gpuRenderer));
        out.add("Heuristic profile: " + profile);
        if (vulkan == null || !vulkan.probeSucceeded) {
            out.add("Vulkan probe: unavailable or failed");
        } else {
            out.add("Vulkan API: " + safe(vulkan.apiVersion));
            out.add("Vulkan extensions: " + vulkan.extensions.size());
            for (String extension : vulkan.extensions) out.add("  - " + extension);
        }
        out.add("Compatibility: not inferred from this diagnostic");
        return out.toString();
    }

    private static String safe(String value) {
        return value == null || value.isBlank() ? "unknown" : value.trim();
    }
}
