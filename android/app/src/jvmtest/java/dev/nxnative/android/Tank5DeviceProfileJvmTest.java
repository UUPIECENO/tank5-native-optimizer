package dev.nxnative.android;

/** Exact hardware identity tests for the 8849 TANK 5 / Dimensity 9400e target. */
public final class Tank5DeviceProfileJvmTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        check(Tank5DeviceProfile.isDimensity9400e("MT6989T-e"), "canonical firmware SoC");
        check(Tank5DeviceProfile.isDimensity9400e("mt6989te"), "compact firmware SoC");
        check(Tank5DeviceProfile.isDimensity9400e("MT6989T"), "shortened MediaTek platform property");
        check(Tank5DeviceProfile.isDimensity9400e("Dimensity 9400e"), "marketing name");
        check(!Tank5DeviceProfile.isDimensity9400e("MT6989"), "do not alias Dimensity 9300");
        check(!Tank5DeviceProfile.isDimensity9400e("MT6991"), "do not alias Dimensity 9400");
        check(Tank5DeviceProfile.friendlySoc("MT6989T-e").equals("Dimensity 9400e"), "friendly display");
        check(Tank5DeviceProfile.isG720("Immortalis-G720 MC12"), "G720 MC12 renderer");
        check(Tank5DeviceProfile.isTank5Target("MT6989T-e", "Immortalis-G720 MC12"), "exact TANK 5 target");
        check(Tank5DeviceProfile.isTank5Target("MT6989T-e", ""), "exact SoC fallback when renderer is unavailable");
        check(!Tank5DeviceProfile.isTank5Target("MT6989", "Immortalis-G720 MC12"), "different SoC");
        check(!Tank5DeviceProfile.isTank5Target("MT6989T-e", "Mali-G925"), "conflicting renderer is not ignored");
        check(Tank5DeviceProfile.reportsMc12("Immortalis-G720 MC12"), "explicit MC12");
        check(!Tank5DeviceProfile.reportsMc12("Mali-G720"), "never infer MC12 from family alone");
        check(Tank5DeviceProfile.describe("MT6989T-e", "").contains("Dimensity 9400e"), "safe partial description");
        check(Tank5DeviceProfile.isTank5Model("8849", "TANK 5"), "TANK 5 model recognition");
        check(Tank5DeviceProfile.isTank5Model("8849", "8849 TANK 5"), "TANK 5 full model recognition");
        check(!Tank5DeviceProfile.isTank5Model("Samsung", "Galaxy S24"), "do not identify other devices as TANK 5");
        check(Tank5DeviceProfile.isTank5Device("8849", "TANK 5", ""), "identify TANK5 by model when SoC is hidden");
        check(Tank5DeviceProfile.isTank5Device("Other", "Unknown", "MT6989T-e"), "identify TANK5 SoC even if model string is hidden");
        check(!Tank5DeviceProfile.isTank5Device("Xiaomi", "15T Pro", "MT6989"), "do not classify non-TANK5 Dimensity 9300 as TANK5");
        check(!Tank5DeviceProfile.allowAutomaticMaliSx2("8849", "TANK 5", "MT6989T-e", "Immortalis-G720 MC12"),
                "do not auto-install an unvalidated driver on TANK5");
        check(!Tank5DeviceProfile.allowAutomaticMaliSx2("8849", "TANK 5", "", "Immortalis-G720 MC12"),
                "model-based driver safety when SoC is hidden");
        check(!Tank5DeviceProfile.allowAutomaticMaliSx2("Other", "Unknown", "MT6989T-e", ""),
                "exact 9400e SoC still blocks unvalidated auto-driver selection");
        check(!Tank5DeviceProfile.allowAutomaticMaliSx2("Other", "Unknown", "MT6989T-e", "Mali-G925"),
                "exact 9400e SoC blocks auto-driver even if renderer conflicts");
        check(Tank5DeviceProfile.allowAutomaticMaliSx2("Xiaomi", "15T Pro", "MT6989", "Immortalis-G720"),
                "non-TANK5 G720 devices keep existing auto-selection eligibility");
        check(Tank5DeviceProfile.diagnosticSummary("8849", "TANK 5", "MT6989T-e", "Immortalis-G720")
                .contains("MC12 core count not exposed"), "do not infer renderer core count");
        check(Tank5DeviceProfile.diagnosticSummary("8849", "TANK 5", "MT6989T-e", "Immortalis-G720 MC12")
                .contains("MC12 explicitly reported"), "explicit MC12 renderer report");
        String inferred = Tank5DeviceProfile.diagnosticSummary("8849", "TANK 5", "MT6989T-e", "");
        check(inferred.contains("Immortalis-G720 family inferred from the 9400e SoC"), "report SoC-inferred GPU family");
        check(inferred.contains("MC12 specification is not an on-device renderer reading"), "do not misreport MC12 as renderer evidence");
        System.out.println("ok");
    }
}
