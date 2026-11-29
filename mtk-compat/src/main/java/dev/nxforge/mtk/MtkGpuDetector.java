package dev.nxforge.mtk;

import java.util.Locale;

/** String-based GPU/vendor classifier. Inputs should come from device diagnostics. */
public final class MtkGpuDetector {
    private MtkGpuDetector() {}

    public static GpuProfile classify(String manufacturer, String hardware,
                                     String gpuVendor, String gpuRenderer) {
        String all = normalize(manufacturer) + " " + normalize(hardware) + " " +
                normalize(gpuVendor) + " " + normalize(gpuRenderer);
        boolean mediatek = containsAny(all, "mediatek", "mtk", "dimensity", "helio");
        // Do not treat generic ARM vendor/CPU strings as proof of a Mali GPU.
        boolean mali = containsAny(all, "mali");
        boolean adreno = containsAny(all, "adreno", "qualcomm");

        if (mediatek && mali) return GpuProfile.MEDIATEK_MALI;
        if (mediatek) return GpuProfile.MEDIATEK_OTHER_GPU;
        if (mali) return GpuProfile.MALI_NON_MEDIATEK;
        if (adreno) return GpuProfile.QUALCOMM_ADRENO;
        return GpuProfile.OTHER_OR_UNKNOWN;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).trim();
    }

    private static boolean containsAny(String text, String... tokens) {
        for (String token : tokens) if (text.contains(token)) return true;
        return false;
    }
}
