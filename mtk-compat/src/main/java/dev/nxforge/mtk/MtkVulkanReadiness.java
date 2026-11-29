package dev.nxforge.mtk;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Evaluates the minimum Vulkan capabilities used by the pinned Peanuts Native Android replay.
 *
 * This is a capability gate, not a promise that a particular game will run. Per-game RAM,
 * shader, texture-format and driver checks still need to be performed by the native host.
 */
public final class MtkVulkanReadiness {
    public static final String EXT_SWAPCHAIN = "VK_KHR_swapchain";
    public static final String EXT_MAP_MEMORY_2 = "VK_KHR_map_memory2";
    public static final String EXT_MAP_MEMORY_PLACED = "VK_EXT_map_memory_placed";

    public enum Verdict {
        READY,
        READY_WITH_LIMITS,
        MEMORY_BACKEND_REQUIRED,
        BLOCKED,
        INCOMPLETE
    }

    private MtkVulkanReadiness() {}

    public static final class Snapshot {
        public final String apiVersion;
        public final Set<String> extensions;
        public final boolean probeSucceeded;
        public final boolean combinedGraphicsComputeQueue;
        public final boolean featuresQueried;
        public final boolean timelineSemaphore;
        public final boolean dynamicRendering;
        public final boolean descriptorBindingSampledImageUpdateAfterBind;
        public final boolean descriptorBindingPartiallyBound;
        public final boolean runtimeDescriptorArray;
        public final Boolean memoryMapPlaced;
        public final boolean textureCompressionBC;

        public Snapshot(String apiVersion, Collection<String> extensions,
                        boolean probeSucceeded, boolean combinedGraphicsComputeQueue,
                        boolean featuresQueried, boolean timelineSemaphore,
                        boolean dynamicRendering,
                        boolean descriptorBindingSampledImageUpdateAfterBind,
                        boolean descriptorBindingPartiallyBound,
                        boolean runtimeDescriptorArray, Boolean memoryMapPlaced,
                        boolean textureCompressionBC) {
            this.apiVersion = apiVersion == null ? "" : apiVersion.trim();
            this.extensions = extensions == null ? Collections.emptySet()
                    : Collections.unmodifiableSet(new LinkedHashSet<>(extensions));
            this.probeSucceeded = probeSucceeded;
            this.combinedGraphicsComputeQueue = combinedGraphicsComputeQueue;
            this.featuresQueried = featuresQueried;
            this.timelineSemaphore = timelineSemaphore;
            this.dynamicRendering = dynamicRendering;
            this.descriptorBindingSampledImageUpdateAfterBind =
                    descriptorBindingSampledImageUpdateAfterBind;
            this.descriptorBindingPartiallyBound = descriptorBindingPartiallyBound;
            this.runtimeDescriptorArray = runtimeDescriptorArray;
            this.memoryMapPlaced = memoryMapPlaced;
            this.textureCompressionBC = textureCompressionBC;
        }
    }

    public static final class Result {
        public final Verdict verdict;
        public final List<String> blockers;
        public final List<String> limitations;
        public final String explanation;

        private Result(Verdict verdict, List<String> blockers,
                       List<String> limitations, String explanation) {
            this.verdict = verdict;
            this.blockers = Collections.unmodifiableList(new ArrayList<>(blockers));
            this.limitations = Collections.unmodifiableList(new ArrayList<>(limitations));
            this.explanation = explanation;
        }

        public String toDisplayText() {
            StringBuilder out = new StringBuilder();
            out.append("Peanuts Native Vulkan readiness: ").append(verdict);
            out.append("\n").append(explanation);
            for (String item : blockers) out.append("\nBLOCKER: ").append(item);
            for (String item : limitations) out.append("\nLIMIT: ").append(item);
            out.append("\nThis is a hardware-capability check, not a game compatibility result.");
            return out.toString();
        }
    }

    public static Result evaluate(Snapshot s) {
        if (s == null || !s.probeSucceeded) {
            return result(Verdict.INCOMPLETE, List.of("Vulkan physical-device probe did not succeed."),
                    List.of(), "The device could not be evaluated.");
        }

        int[] version = parseVersion(s.apiVersion);
        if (version == null) {
            return result(Verdict.INCOMPLETE, List.of("The Vulkan API version is missing or malformed."),
                    List.of(), "The probe did not provide a usable Vulkan version.");
        }
        if (version[0] < 1 || (version[0] == 1 && version[1] < 3)) {
            return result(Verdict.BLOCKED, List.of("Vulkan 1.3 is required by the current replay backend; detected "
                    + s.apiVersion + "."), List.of(),
                    "The current Peanuts Native replay cannot start on this Vulkan version.");
        }

        List<String> missing = new ArrayList<>();
        if (!s.combinedGraphicsComputeQueue) {
            missing.add("A queue family supporting both graphics and compute.");
        }
        requireExtension(s, EXT_SWAPCHAIN, missing);
        if (!s.featuresQueried) {
            return result(Verdict.INCOMPLETE,
                    List.of("Vulkan 1.2/1.3 feature query is unavailable; readiness cannot be confirmed."),
                    List.of(), "The probe found Vulkan 1.3 but did not retrieve the required feature bits.");
        }
        if (!s.timelineSemaphore) missing.add("timelineSemaphore feature.");
        if (!s.dynamicRendering) missing.add("dynamicRendering feature.");
        if (!s.descriptorBindingSampledImageUpdateAfterBind) {
            missing.add("descriptorBindingSampledImageUpdateAfterBind feature.");
        }
        if (!s.descriptorBindingPartiallyBound) missing.add("descriptorBindingPartiallyBound feature.");
        if (!s.runtimeDescriptorArray) missing.add("runtimeDescriptorArray feature.");

        if (!missing.isEmpty()) {
            return result(Verdict.BLOCKED, missing, List.of(),
                    "One or more mandatory Vulkan queue, extension, or feature requirements are missing.");
        }

        List<String> memoryMissing = new ArrayList<>();
        requireExtension(s, EXT_MAP_MEMORY_2, memoryMissing);
        requireExtension(s, EXT_MAP_MEMORY_PLACED, memoryMissing);
        if (!memoryMissing.isEmpty()) {
            memoryMissing.add("The current replay needs a compatible guest-memory mapping backend; an alternative is not implemented in NXForge yet.");
            return result(Verdict.MEMORY_BACKEND_REQUIRED, memoryMissing, List.of(),
                    "The device passes the base Vulkan checks, but the current guest-memory path is not available.");
        }
        if (s.memoryMapPlaced == null) {
            return result(Verdict.INCOMPLETE,
                    List.of("VK_EXT_map_memory_placed is advertised, but its memoryMapPlaced feature bit was not queried."),
                    List.of(), "The extension list alone is not proof that placed mapping can be used.");
        }
        if (!s.memoryMapPlaced) {
            return result(Verdict.MEMORY_BACKEND_REQUIRED,
                    List.of("The driver reports memoryMapPlaced=false."),
                    List.of("The current renderer needs a separate memory backend or a validated external-memory alias path."),
                    "The device passes base Vulkan checks but cannot use the current placed-memory path.");
        }

        List<String> limitations = new ArrayList<>();
        if (!s.textureCompressionBC) {
            limitations.add("textureCompressionBC is unavailable; games that need BC formats require a decode/transcode path.");
        }
        if (!limitations.isEmpty()) {
            return result(Verdict.READY_WITH_LIMITS, List.of(), limitations,
                    "The base backend requirements are present, but game-specific graphics features may still be missing.");
        }
        return result(Verdict.READY, List.of(), List.of(),
                "The reported base requirements match the current backend. Per-game readiness is still required.");
    }

    private static void requireExtension(Snapshot s, String extension, List<String> missing) {
        if (!s.extensions.contains(extension)) missing.add("Extension " + extension + ".");
    }

    private static Result result(Verdict verdict, List<String> blockers,
                                 List<String> limitations, String explanation) {
        return new Result(verdict, blockers, limitations, explanation);
    }

    private static int[] parseVersion(String value) {
        if (value == null) return null;
        String[] parts = value.trim().split("\\.");
        if (parts.length < 2) return null;
        try {
            return new int[]{Integer.parseInt(parts[0]), Integer.parseInt(parts[1])};
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
