package dev.nxnative.android;

import java.util.Locale;

/**
 * Exact, conservative hardware identity helpers for the 8849 TANK 5.
 *
 * The target is MediaTek Dimensity 9400e (MT6989T-e) with
 * ARM Immortalis-G720 MC12. Android firmware may expose a shortened
 * SoC property or only the GPU renderer string; callers must not infer
 * MC12 from a generic G720 string.
 */
final class Tank5DeviceProfile {
    static final String SOC_CANONICAL = "MT6989T-E";
    static final String SOC_DISPLAY = "Dimensity 9400e";
    static final String GPU_FAMILY = "IMMORTALIS-G720";
    static final String GPU_VARIANT = "MC12";
    static final String DEVICE_NAME = "8849 TANK 5";

    private Tank5DeviceProfile() {}

    static String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT)
                .replace('_', '-').replace(' ', '-');
    }

    static boolean isDimensity9400e(String socRaw) {
        String s = normalize(socRaw);
        return s.equals("MT6989T-E") || s.equals("MT6989TE") || s.equals("MT6989T")
                || s.equals("DIMENSITY-9400E");
    }

    static String friendlySoc(String socRaw) {
        return isDimensity9400e(socRaw) ? SOC_DISPLAY : "";
    }

    static boolean isG720(String gpuName) {
        String g = normalize(gpuName);
        return g.contains("G720") || g.contains("IMMORTALIS-G720");
    }

    /** Exact device-model check; avoid classifying other G720 phones as a TANK 5. */
    static boolean isTank5Model(String manufacturer, String model) {
        String m = normalize(model);
        String f = normalize(manufacturer);
        return m.contains("TANK-5") || (f.contains("8849") && m.contains("TANK5"));
    }

    /** Human-readable, evidence-aware summary for a diagnostic report. */
    static String diagnosticSummary(String manufacturer, String model, String socRaw, String gpuName) {
        if (!isTank5Model(manufacturer, model)) return "not identified as 8849 TANK 5";
        boolean socOk = isDimensity9400e(socRaw);
        boolean gpuOk = isG720(gpuName);
        StringBuilder out = new StringBuilder("8849 TANK 5 model");
        out.append(" · SoC ").append(socOk ? "Dimensity 9400e confirmed" : "not confirmed (" + (socRaw == null || socRaw.isEmpty() ? "not reported" : socRaw) + ")");
        if (gpuOk) {
            out.append(" · GPU Immortalis-G720 family reported by renderer");
            if (!reportsMc12(gpuName)) out.append(" · MC12 core count not exposed by renderer");
            else out.append(" · MC12 explicitly reported");
        } else if ((gpuName == null || gpuName.isEmpty()) && socOk) {
            out.append(" · GPU Immortalis-G720 family inferred from the 9400e SoC; renderer not reported");
            out.append(" · MC12 specification is not an on-device renderer reading");
        } else {
            out.append(" · GPU ").append(gpuName == null || gpuName.isEmpty() ? "not reported" : gpuName);
        }
        return out.toString();
    }

    /**
     * Exact target identity when the OS exposes the SoC. A blank renderer is acceptable:
     * Dimensity 9400e integrates G720, but a conflicting renderer is never ignored.
     */
    static boolean isTank5Target(String socRaw, String gpuName) {
        if (!isDimensity9400e(socRaw)) return false;
        return gpuName == null || gpuName.trim().isEmpty() || isG720(gpuName);
    }

    /** MC12 is reported only when the renderer itself contains an explicit MC12 token. */
    static boolean reportsMc12(String gpuName) {
        String g = normalize(gpuName);
        return isG720(g) && (g.contains("MC12") || g.contains("12-CORE") || g.contains("12CORE"));
    }

    static boolean isTank5Device(String manufacturer, String model, String socRaw) {
        return isTank5Model(manufacturer, model) || isDimensity9400e(socRaw);
    }

    /**
     * Automatic custom-driver installation stays disabled on the TANK 5 until this exact
     * device has passed real Vulkan/gameplay validation. Manual driver selection remains available.
     */
    static boolean allowAutomaticMaliSx2(String manufacturer, String model, String socRaw, String gpuName) {
        // The exact 9400e SoC alone is sufficient to keep this device out of the auto-driver path,
        // even if a firmware build exposes a stale or conflicting renderer string.
        return !isTank5Device(manufacturer, model, socRaw);
    }

    /** Human-readable identity without inventing an unreported core count. */
    static String describe(String socRaw, String gpuName) {
        String soc = friendlySoc(socRaw);
        String gpu = gpuName == null ? "" : gpuName.trim();
        if (soc.isEmpty()) soc = socRaw == null ? "" : socRaw.trim();
        if (gpu.isEmpty()) gpu = "ARM Mali GPU (renderer unavailable)";
        return (soc.isEmpty() ? "MediaTek SoC (unidentified)" : soc) + " · " + gpu;
    }
}
