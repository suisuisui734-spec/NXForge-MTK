package dev.nxforge.mtk;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MtkGpuDetectorTest {
    @Test void detectsMtkMaliFromCommonStrings() {
        assertEquals(GpuProfile.MEDIATEK_MALI,
                MtkGpuDetector.classify("Infinix", "MTK Helio G99", "ARM", "Mali-G57 MC2"));
    }

    @Test void detectsMediaTekFromNumericSocHardwareId() {
        assertEquals(GpuProfile.MEDIATEK_MALI,
                MtkGpuDetector.classify("Infinix", "mt6789", "ARM", "Mali-G57 MC2"));
    }

    @Test void detectsAdreno() {
        assertEquals(GpuProfile.QUALCOMM_ADRENO,
                MtkGpuDetector.classify("Xiaomi", "Qualcomm", "Qualcomm", "Adreno 740"));
    }

    @Test void unknownWhenNoHints() {
        assertEquals(GpuProfile.OTHER_OR_UNKNOWN,
                MtkGpuDetector.classify("", "", "", ""));
    }

    @Test void handlesNullInputs() {
        assertEquals(GpuProfile.OTHER_OR_UNKNOWN,
                MtkGpuDetector.classify(null, null, null, null));
    }

    @Test void genericArmCpuIsNotProofOfMali() {
        assertEquals(GpuProfile.OTHER_OR_UNKNOWN,
                MtkGpuDetector.classify("Unknown", "arm64", "ARM", "Generic GPU"));
    }
}
