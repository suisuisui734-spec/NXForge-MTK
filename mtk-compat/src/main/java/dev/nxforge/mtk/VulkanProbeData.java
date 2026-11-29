package dev.nxforge.mtk;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** Values from a device-side Vulkan probe; this class does not query Vulkan. */
public final class VulkanProbeData {
    public final String apiVersion;
    public final Set<String> extensions;
    public final boolean probeSucceeded;

    public VulkanProbeData(String apiVersion, Set<String> extensions, boolean probeSucceeded) {
        this.apiVersion = apiVersion == null ? "unknown" : apiVersion;
        this.extensions = extensions == null ? Collections.emptySet() :
                Collections.unmodifiableSet(new LinkedHashSet<>(extensions));
        this.probeSucceeded = probeSucceeded;
    }
}
