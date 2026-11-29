package dev.nxforge.app;

/** JNI entry point for querying the Android Vulkan loader and physical devices. */
final class NativeVulkanProbe {
    static {
        System.loadLibrary("nxforge_vulkan_probe");
    }

    private NativeVulkanProbe() {}

    /**
     * Returns a JSON diagnostic report produced by Vulkan enumeration.
     * The report is observational only; it does not create a logical device,
     * submit workloads, install drivers, or prove application compatibility.
     */
    static native String runProbe();
}
