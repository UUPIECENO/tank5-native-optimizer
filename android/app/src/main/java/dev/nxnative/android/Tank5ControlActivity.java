package dev.nxnative.android;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Map;

/**
 * TANK 5 field-test dashboard. This screen deliberately reports observed values separately
 * from SoC-derived values and never changes the selected Vulkan driver automatically.
 */
public final class Tank5ControlActivity extends Activity {
    private TextView identity, gpu, memory, driver, vulkan, thermal, policy;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(Ui.col(this, R.color.bn_bg));
        setContentView(frame);
        LinearLayout page = Ui.page(this, frame, 680);
        Ui.add(page, Ui.header(this, Ui.back(this, v -> finish()),
                "TANK5 專用控制中心", "Dimensity 9400e · Immortalis-G720", null), 0);

        LinearLayout deviceCard = Ui.card(this);
        Ui.add(deviceCard, Ui.heading(this, "裝置與硬體"), 0);
        identity = Ui.body(this, "正在讀取裝置識別…");
        gpu = Ui.small(this, "");
        memory = Ui.small(this, "");
        Ui.add(deviceCard, identity, 10);
        Ui.add(deviceCard, gpu, 6);
        Ui.add(deviceCard, memory, 6);
        Ui.add(page, deviceCard, 12);

        LinearLayout graphicsCard = Ui.card(this);
        Ui.add(graphicsCard, Ui.heading(this, "圖形與驅動"), 0);
        driver = Ui.body(this, "");
        vulkan = Ui.small(this, "");
        policy = Ui.small(this, "");
        Ui.add(graphicsCard, driver, 10);
        Ui.add(graphicsCard, vulkan, 6);
        Ui.add(graphicsCard, policy, 8);
        Ui.add(page, graphicsCard, 12);

        LinearLayout healthCard = Ui.card(this);
        Ui.add(healthCard, Ui.heading(this, "即時系統狀態"), 0);
        thermal = Ui.body(this, "");
        Ui.add(healthCard, thermal, 10);
        Ui.add(healthCard, Ui.small(this,
                "注意：Android 熱狀態與電池溫度不是 GPU 晶片溫度。"), 8);
        Ui.add(page, healthCard, 12);

        LinearLayout actions = Ui.card(this);
        Ui.add(actions, Ui.heading(this, "測試工具"), 0);
        Ui.add(actions, Ui.button(this, "重新整理硬體資訊", Ui.Kind.TONAL, v -> refresh()), 10);
        Ui.add(actions, Ui.button(this, "執行完整 Vulkan 相容性檢查", Ui.Kind.PRIMARY,
                v -> startActivity(new Intent(this, ReadinessActivity.class))), 8);
        Ui.add(actions, Ui.button(this, "執行圖形自我測試", Ui.Kind.TONAL,
                v -> startActivity(new Intent(this, SelftestActivity.class))), 8);
        Ui.add(actions, Ui.pair(this,
                Ui.button(this, "複製診斷報告", Ui.Kind.QUIET, v -> copyReport()),
                Ui.button(this, "分享診斷報告", Ui.Kind.QUIET, v -> shareReport())), 8);
        Ui.add(page, actions, 12);

        LinearLayout note = Ui.card(this);
        Ui.add(note, Ui.heading(this, "目前的安全最佳化策略"), 0);
        Ui.add(note, Ui.body(this,
                "預設使用 Android 系統 Vulkan 驅動。MaliSX2 保留手動測試入口，但在 TANK 5 完成實機遊戲驗證前，不會自動強制切換；PanVK 不會自動啟用。"), 8);
        Ui.add(note, Ui.small(this,
                "本版本包含真正的手機端 Prepare 引擎。遊戲能否成功建置與執行，仍取決於遊戲版本、對應 Build Kit、合法取得的遊戲資料，以及實際 Vulkan 相容性。"), 8);
        Ui.add(page, note, 12);

        GpuGl.probe(this, this::refresh);
        refresh();
    }

    @Override protected void onResume() {
        super.onResume();
        if (identity != null) refresh();
    }

    private void refresh() {
        try {
            SocAutoTune.ChipInfo chip = SocAutoTune.detect(this);
            boolean target = Tank5DeviceProfile.isTank5Device(
                    Build.MANUFACTURER, Build.MODEL, chip.socRaw);
            String summary = Tank5DeviceProfile.diagnosticSummary(
                    Build.MANUFACTURER, Build.MODEL, chip.socRaw, chip.gpuName);
            identity.setText((target ? "已辨識為 TANK 5 目標平台" : "尚未確認為 TANK 5")
                    + "\n" + summary);
            String renderer = chip.gpuName == null || chip.gpuName.isEmpty()
                    ? "尚未取得 GLES renderer；G720 僅由 SoC 規格推定"
                    : "Renderer 回報：" + chip.gpuName;
            gpu.setText(renderer + "\nGPU 分級：" + chip.tier.en
                    + " · ARM GPU：" + (chip.armGpu ? "是" : "未確認"));
            memory.setText("記憶體：" + (chip.ramMb > 0
                    ? chip.availMb + " MiB 可用 / " + chip.ramMb + " MiB 總計"
                    : "系統未提供"));

            GpuDriver.Info selected = GpuDriver.selected(this);
            driver.setText("目前選用驅動：" + (selected == null ? "Android 系統 Vulkan" : selected.label()));
            Map<String, String> facts = Prefs.driverFacts(this, Recommend.SYSTEM);
            vulkan.setText(facts == null || facts.isEmpty()
                    ? "Vulkan 詳細資料：尚未收集。請執行「完整 Vulkan 相容性檢查」。"
                    : "系統 Vulkan：" + Readiness.gpu(facts));
            policy.setText(target
                    ? "TANK5 建議：先保留 System 驅動；完成實測前不自動切換 MaliSX2。"
                    : "建議：先執行硬體與 Vulkan 檢查，再依實際結果選擇驅動。");

            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            String heat = pm == null || Build.VERSION.SDK_INT < 29
                    ? "熱狀態：無法取得"
                    : "Android 熱狀態：" + thermalLabel(pm.getCurrentThermalStatus());
            int batteryTemp = Integer.MIN_VALUE;
            android.content.Intent battery = registerReceiver(null,
                    new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (battery != null) batteryTemp = battery.getIntExtra(
                    BatteryManager.EXTRA_TEMPERATURE, Integer.MIN_VALUE);
            if (batteryTemp != Integer.MIN_VALUE) {
                heat += "\n電池溫度：" + String.format(java.util.Locale.ROOT,
                        "%.1f°C", batteryTemp / 10.0);
            }
            thermal.setText(heat);
        } catch (RuntimeException e) {
            identity.setText("讀取裝置資訊時發生問題：" + e.getClass().getSimpleName());
        }
    }

    private static String thermalLabel(int status) {
        switch (status) {
            case PowerManager.THERMAL_STATUS_NONE: return "正常";
            case PowerManager.THERMAL_STATUS_LIGHT: return "輕微";
            case PowerManager.THERMAL_STATUS_MODERATE: return "中等";
            case PowerManager.THERMAL_STATUS_SEVERE: return "嚴重";
            case PowerManager.THERMAL_STATUS_CRITICAL: return "危急";
            case PowerManager.THERMAL_STATUS_EMERGENCY: return "緊急";
            case PowerManager.THERMAL_STATUS_SHUTDOWN: return "系統即將關機";
            default: return "未知";
        }
    }

    private String report() {
        return MaliDiag.buildReport(this)
                + "\n=== TANK5 測試補充 ===\n"
                + "Selected driver: " + (GpuDriver.selected(this) == null
                    ? "Android System Vulkan" : GpuDriver.selected(this).label()) + "\n"
                + "Policy: keep System Vulkan until TANK5 G720 MC12 gameplay validation is recorded.\n";
    }

    private void copyReport() {
        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (cm == null) {
            Toast.makeText(this, "無法使用剪貼簿", Toast.LENGTH_SHORT).show();
            return;
        }
        cm.setPrimaryClip(ClipData.newPlainText("TANK5 診斷報告", report()));
        Toast.makeText(this, "已複製完整診斷報告", Toast.LENGTH_SHORT).show();
    }

    private void shareReport() {
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, "TANK5 Native Optimizer 診斷報告")
                .putExtra(Intent.EXTRA_TEXT, report());
        startActivity(Intent.createChooser(send, "分享 TANK5 診斷報告"));
    }
}
