package dev.nxforge.mtk;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MtkVulkanReadinessTest {
    private MtkVulkanReadiness.Snapshot capableDevice(boolean bc) {
        return new MtkVulkanReadiness.Snapshot(
                "1.3.280",
                Set.of(
                        MtkVulkanReadiness.EXT_SWAPCHAIN,
                        MtkVulkanReadiness.EXT_MAP_MEMORY_2,
                        MtkVulkanReadiness.EXT_MAP_MEMORY_PLACED),
                true, true, true, true, true, true, true, true, true, bc);
    }

    @Test void acceptsAllCurrentBackendMinimumsButDoesNotClaimGameCompatibility() {
        MtkVulkanReadiness.Result result = MtkVulkanReadiness.evaluate(capableDevice(true));
        assertEquals(MtkVulkanReadiness.Verdict.READY, result.verdict);
        assertTrue(result.explanation.contains("Per-game readiness"));
    }

    @Test void flagsMissingPlacedMemoryAsBackendWorkInsteadOfPretendingItWorks() {
        MtkVulkanReadiness.Snapshot snapshot = new MtkVulkanReadiness.Snapshot(
                "1.3.280",
                Set.of(MtkVulkanReadiness.EXT_SWAPCHAIN),
                true, true, true, true, true, true, true, true, false, false);
        MtkVulkanReadiness.Result result = MtkVulkanReadiness.evaluate(snapshot);
        assertEquals(MtkVulkanReadiness.Verdict.MEMORY_BACKEND_REQUIRED, result.verdict);
    }

    @Test void reportsUnknownPlacedFeatureAsIncompleteWhenOnlyExtensionWasSeen() {
        MtkVulkanReadiness.Snapshot snapshot = new MtkVulkanReadiness.Snapshot(
                "1.3.280",
                Set.of(MtkVulkanReadiness.EXT_SWAPCHAIN,
                        MtkVulkanReadiness.EXT_MAP_MEMORY_2,
                        MtkVulkanReadiness.EXT_MAP_MEMORY_PLACED),
                true, true, true, true, true, true, true, true, null, true);
        assertEquals(MtkVulkanReadiness.Verdict.INCOMPLETE,
                MtkVulkanReadiness.evaluate(snapshot).verdict);
    }

    @Test void reportsBcTextureCompressionAsGameSpecificLimit() {
        MtkVulkanReadiness.Result result =
                MtkVulkanReadiness.evaluate(capableDevice(false));
        assertEquals(MtkVulkanReadiness.Verdict.READY_WITH_LIMITS, result.verdict);
        assertTrue(result.limitations.get(0).contains("textureCompressionBC"));
    }

    @Test void blocksHelioG99ClassVulkan11DeviceForCurrentBackend() {
        MtkVulkanReadiness.Snapshot snapshot = new MtkVulkanReadiness.Snapshot(
                "1.1.128", Set.of(), true, true, false, false,
                false, false, false, false, null, false);
        assertEquals(MtkVulkanReadiness.Verdict.BLOCKED,
                MtkVulkanReadiness.evaluate(snapshot).verdict);
    }

    @Test void rejectsIncompleteProbe() {
        assertEquals(MtkVulkanReadiness.Verdict.INCOMPLETE,
                MtkVulkanReadiness.evaluate(null).verdict);
    }
}
