package dev.nxforge.mtk;

import java.util.Locale;
import java.util.regex.Pattern;

/** String-based GPU/vendor classifier. Classification is not proof of driver compatibility. */
public final class MtkGpuDetector {
    private static final Pattern MTK_SOC_ID = Pattern.compile("(^|[^a-z0-9])mt[0-9]{4,5}([^a-z0-9]|$)");

    private MtkGpuDetector() {}

    public static GpuProfile classify(String manufacturer, String hardware,
                                     String gpuVendor, String gpuRenderer) {
        String normalizedHardware = normalize(hardware);
        String all = normalize(manufacturer) + " " + normalizedHardware + " " +
                normalize(gpuVendor) + " " + normalize(gpuRenderer);
        boolean mediatek = containsAny(all, "mediatek", "mtk", "dimensity", "helio")
                || MTK_SOC_ID.matcher(normalizedHardware).find();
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
