package dev.nxnative.android;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;
import android.os.PowerManager;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 1-click Mali technical diagnostics summary for community troubleshooting (Telegram / GitHub Issues).
 */
public final class MaliDiag {
    private MaliDiag() {}

    public static String buildReport(Context c) {
        SocAutoTune.ChipInfo chip = SocAutoTune.detect(c);
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(AppBrand.title()).append(" Diagnostics ===\\n");
        sb.append("App: ").append(BuildConfig.NX_PEANUTS_ID.isEmpty() ? BuildConfig.VERSION_NAME : BuildConfig.NX_PEANUTS_ID)
                .append(" (").append(BuildConfig.APPLICATION_ID).append(" v").append(BuildConfig.VERSION_CODE).append(")\n");
        sb.append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append(" (Android ").append(Build.VERSION.RELEASE).append(", SDK ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("SoC / GPU: ").append(chip.displayChip()).append(" [").append(chip.tier.en).append("]\n");
        sb.append("TANK 5 target: ").append(Tank5DeviceProfile.diagnosticSummary(
                Build.MANUFACTURER, Build.MODEL, chip.socRaw, chip.gpuName)).append('\n');
        sb.append("Build fingerprint: ").append(Build.FINGERPRINT == null ? "not reported" : Build.FINGERPRINT).append('\n');
        sb.append("Board / hardware: ").append(Build.BOARD).append(" / ").append(Build.HARDWARE).append('\n');
        if (chip.ramMb > 0) sb.append("RAM: ").append(chip.availMb).append(" MiB free / ").append(chip.ramMb).append(" MiB total\n");
        sb.append("Auto-Opt: ").append(Prefs.autoTune(c) ? "ON" : "OFF")
                .append(" | Profiles: ").append(MaliProfiles.statusSummary(c)).append('\n');

        appendVulkanFacts(c, sb);
        appendThermalAndBattery(c, sb);

        File ext = c.getExternalFilesDir(null);
        File logsDir = ext != null ? new File(ext, "logs") : null;
        File newest = newestLog(logsDir);
        if (newest == null) {
            sb.append("Latest log: none found\n");
            return sb.toString();
        }
        sb.append("Latest log: ").append(newest.getName()).append('\n');
        try {
            List<String> lines = Files.readAllLines(newest.toPath(), StandardCharsets.UTF_8);
            String driver = null, bcLine = null, lastPace = null, lastScreen = null;
            List<String> reds = new ArrayList<>();
            for (String line : lines) {
                if (line.contains("[vk] driver:")) driver = line.trim();
                else if (line.contains("BC1-BC7 GPU texture formats")) bcLine = line.trim();
                else if (line.contains("[vk] pace up to")) lastPace = line.trim();
                else if (line.contains("[nvn] on-screen up to")) lastScreen = line.trim();
                else if (line.contains("[RED]") || line.contains("VK_ERROR")) {
                    if (reds.size() >= 5) reds.remove(0);
                    reds.add(line.trim());
                }
            }
            if (driver != null) sb.append(driver).append('\n');
            if (bcLine != null) sb.append(bcLine).append('\n');
            if (lastPace != null) sb.append(lastPace).append('\n');
            if (lastScreen != null) sb.append(lastScreen).append('\n');
            if (!reds.isEmpty()) {
                sb.append("Last errors (" + reds.size() + "):\n");
                for (String r : reds) sb.append("  ").append(r).append('\n');
            } else {
                sb.append("Errors ([RED]/VK_ERROR): none\n");
            }
        } catch (IOException | SecurityException e) {
            sb.append("Could not read log: ").append(e.getMessage()).append('\n');
        }
        return sb.toString();
    }


    /** The system driver's last Vulkan readiness facts; separate from the GLES renderer string. */
    private static void appendVulkanFacts(Context c, StringBuilder sb) {
        try {
            Map<String, String> facts = Prefs.driverFacts(c, Recommend.SYSTEM);
            if (facts == null || facts.isEmpty()) {
                sb.append("Vulkan system driver: readiness data not collected yet\n");
                return;
            }
            sb.append("Vulkan system driver: ").append(Readiness.gpu(facts)).append('\n');
            for (Map.Entry<String, String> entry : new TreeMap<>(facts).entrySet()) {
                sb.append("  vk.").append(entry.getKey()).append('=').append(entry.getValue()).append('\n');
            }
        } catch (RuntimeException e) {
            sb.append("Vulkan system driver: unavailable (").append(e.getClass().getSimpleName()).append(")\n");
        }
    }

    private static String thermalLabel(int status) {
        switch (status) {
            case PowerManager.THERMAL_STATUS_NONE: return "none";
            case PowerManager.THERMAL_STATUS_LIGHT: return "light";
            case PowerManager.THERMAL_STATUS_MODERATE: return "moderate";
            case PowerManager.THERMAL_STATUS_SEVERE: return "severe";
            case PowerManager.THERMAL_STATUS_CRITICAL: return "critical";
            case PowerManager.THERMAL_STATUS_EMERGENCY: return "emergency";
            case PowerManager.THERMAL_STATUS_SHUTDOWN: return "shutdown";
            default: return "unknown(" + status + ")";
        }
    }

    /** Android thermal status and battery-cell telemetry; this is not a direct GPU temperature reading. */
    private static void appendThermalAndBattery(Context c, StringBuilder sb) {
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                PowerManager pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
                if (pm != null) {
                    int status = pm.getCurrentThermalStatus();
                    sb.append("Android thermal status: ").append(thermalLabel(status))
                            .append(" (").append(status).append(")\n");
                } else {
                    sb.append("Android thermal status: unavailable\n");
                }
            } catch (RuntimeException e) {
                sb.append("Android thermal status: unavailable (").append(e.getClass().getSimpleName()).append(")\n");
            }
        } else {
            sb.append("Android thermal status: API 29+ required\n");
        }

        try {
            Intent battery = c.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (battery == null) {
                sb.append("Battery telemetry: unavailable\n");
                return;
            }
            int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            int temp = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Integer.MIN_VALUE);
            int voltage = battery.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1);
            int state = battery.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN);
            String stateLabel;
            switch (state) {
                case BatteryManager.BATTERY_STATUS_CHARGING: stateLabel = "charging"; break;
                case BatteryManager.BATTERY_STATUS_FULL: stateLabel = "full"; break;
                case BatteryManager.BATTERY_STATUS_DISCHARGING: stateLabel = "discharging"; break;
                case BatteryManager.BATTERY_STATUS_NOT_CHARGING: stateLabel = "not charging"; break;
                default: stateLabel = "unknown"; break;
            }
            sb.append("Battery: ").append(level >= 0 && scale > 0 ? (level * 100 / scale) + "%" : "level unavailable")
                    .append(" · ").append(stateLabel);
            if (temp != Integer.MIN_VALUE) sb.append(" · cell ").append(String.format(java.util.Locale.ROOT, "%.1f", temp / 10.0)).append(" C");
            if (voltage > 0) sb.append(" · ").append(voltage).append(" mV");
            sb.append('\n');
        } catch (RuntimeException e) {
            sb.append("Battery telemetry: unavailable (").append(e.getClass().getSimpleName()).append(")\n");
        }
        sb.append("CPU logical cores: ").append(Runtime.getRuntime().availableProcessors()).append('\n');
        sb.append("Supported ABIs: ").append(String.join(", ", Build.SUPPORTED_ABIS)).append('\n');
    }

    private static File newestLog(File dir) {
        if (dir == null || !dir.isDirectory()) return null;
        File[] list = dir.listFiles((d, n) -> n.endsWith(".log"));
        if (list == null || list.length == 0) return null;
        Arrays.sort(list, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        return list[0];
    }

    public static void copyToClipboard(Activity a) {
        if (a == null || a.isFinishing()) return;
        String txt = buildReport(a);
        ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText(AppBrand.title() + " Diagnostics", txt));
        Toast.makeText(a, I18n.t("Mali diagnostics copied to clipboard", "Diagnóstico Mali copiado al portapapeles"), Toast.LENGTH_SHORT).show();
    }
}
