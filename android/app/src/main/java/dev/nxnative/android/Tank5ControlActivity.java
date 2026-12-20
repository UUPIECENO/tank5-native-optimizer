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
 * TANK 5 field-test dashboard.
 *
 * The first screen is written for ordinary phone owners: it explains what to do first,
 * keeps raw hardware evidence visible, and never changes the selected Vulkan driver
 * automatically. Advanced diagnostics remain one tap away.
 */
public final class Tank5ControlActivity extends Activity {
    private TextView quickStatus, identity, gpu, memory, driver, vulkan, thermal, healthHint, policy;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(Ui.col(this, R.color.bn_bg));
        setContentView(frame);
        LinearLayout page = Ui.page(this, frame, 680);
        Ui.add(page, Ui.header(this, Ui.back(this, v -> finish()),
                "TANK5 專用控制中心", "Dimensity 9400e · Immortalis-G720", null), 0);

        LinearLayout welcome = Ui.card(this);
        Ui.add(welcome, Ui.heading(this, "先確認手機狀態，再開始遊戲"), 0);
        quickStatus = Ui.body(this, "正在檢查 TANK5 硬體資訊…");
        Ui.add(welcome, quickStatus, 10);
        Ui.add(welcome, Ui.small(this,
                "這個控制中心是給 TANK 5 使用的。第一次使用，建議先完成 Vulkan 檢查，再執行圖形自我測試；確認結果後才加入遊戲。"), 8);
        Ui.add(page, welcome, 12);

        LinearLayout deviceCard = Ui.card(this);
        Ui.add(deviceCard, Ui.heading(this, "手機與晶片"), 0);
        identity = Ui.body(this, "正在讀取裝置識別…");
        gpu = Ui.small(this, "");
        memory = Ui.small(this, "");
        Ui.add(deviceCard, identity, 10);
        Ui.add(deviceCard, gpu, 6);
        Ui.add(deviceCard, memory, 6);
        Ui.add(page, deviceCard, 12);

        LinearLayout graphicsCard = Ui.card(this);
        Ui.add(graphicsCard, Ui.heading(this, "遊戲圖形環境"), 0);
        driver = Ui.body(this, "");
        vulkan = Ui.small(this, "");
        policy = Ui.small(this, "");
        Ui.add(graphicsCard, driver, 10);
        Ui.add(graphicsCard, vulkan, 6);
        Ui.add(graphicsCard, policy, 8);
        Ui.add(page, graphicsCard, 12);

        LinearLayout healthCard = Ui.card(this);
        Ui.add(healthCard, Ui.heading(this, "手機即時狀態"), 0);
        thermal = Ui.body(this, "");
        healthHint = Ui.small(this, "");
        Ui.add(healthCard, thermal, 10);
        Ui.add(healthCard, healthHint, 8);
        Ui.add(healthCard, Ui.small(this,
                "提醒：Android 熱狀態與電池溫度不是 GPU 晶片本身的溫度，不能拿來當作 GPU die 溫度。"), 8);
        Ui.add(page, healthCard, 12);

        LinearLayout actions = Ui.card(this);
        Ui.add(actions, Ui.heading(this, "建議依序完成這兩項檢查"), 0);
        Ui.add(actions, Ui.small(this,
                "① Vulkan 檢查：確認系統圖形驅動、API 與必要功能是否可用。\n② 圖形自我測試：確認基本圖形輸出是否正常。\n完成後可分享報告，方便針對 TANK 5 分析。"), 8);
        Ui.add(actions, Ui.button(this, "① 開始 Vulkan 相容性檢查", Ui.Kind.PRIMARY,
                v -> startActivity(new Intent(this, ReadinessActivity.class))), 10);
        Ui.add(actions, Ui.button(this, "② 執行圖形自我測試", Ui.Kind.TONAL,
                v -> startActivity(new Intent(this, SelftestActivity.class))), 8);
        Ui.add(actions, Ui.button(this, "重新整理手機資訊", Ui.Kind.QUIET, v -> refresh()), 8);
        Ui.add(actions, Ui.pair(this,
                Ui.button(this, "複製診斷報告", Ui.Kind.QUIET, v -> copyReport()),
                Ui.button(this, "分享診斷報告", Ui.Kind.QUIET, v -> shareReport())), 8);
        Ui.add(page, actions, 12);

        LinearLayout note = Ui.card(this);
        Ui.add(note, Ui.heading(this, "安全設定與使用說明"), 0);
        Ui.add(note, Ui.body(this,
                "目前先使用 Android 系統 Vulkan 驅動。MaliSX2 僅保留手動測試；在 TANK 5 完成真機遊戲驗證前，不會自動切換。PanVK 屬於實驗性驅動，不會自動啟用。"), 8);
        Ui.add(note, Ui.small(this,
                "本 App 包含手機端原生 Prepare 引擎，但每款遊戲仍須有相符的支援設定與合法遊戲資料。雲端 APK 建置成功不等於該遊戲已在 TANK 5 通過實測。"), 8);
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
            quickStatus.setText(target
                    ? "已辨識到 TANK 5／Dimensity 9400e 目標平台。建議先完成下方兩項檢查，再開始調整遊戲設定。"
                    : "目前尚未完整確認這台裝置是 TANK 5。仍可執行診斷，但請先核對裝置型號與 SoC 資訊。");
            identity.setText((target ? "目標裝置：已辨識" : "目標裝置：尚未確認")
                    + "\n" + summary);

            String renderer = chip.gpuName == null || chip.gpuName.isEmpty()
                    ? "Renderer：系統尚未提供 GLES 名稱；G720 家族只能由 9400e SoC 資訊推定"
                    : "Renderer 實際回報：" + chip.gpuName;
            String coreEvidence = Tank5DeviceProfile.reportsMc12(chip.gpuName)
                    ? "MC12：Renderer 有明確回報"
                    : "MC12：尚未由 Renderer 明確回報（不以規格推定冒充實測）";
            gpu.setText(renderer + "\n" + coreEvidence
                    + "\nGPU 分級：" + chip.tier.en
                    + " · ARM GPU：" + (chip.armGpu ? "是" : "未確認"));
            memory.setText("記憶體：" + (chip.ramMb > 0
                    ? chip.availMb + " MiB 可用 / " + chip.ramMb + " MiB 總計"
                    : "系統未提供"));

            GpuDriver.Info selected = GpuDriver.selected(this);
            driver.setText("目前選用驅動：" + (selected == null ? "Android 系統 Vulkan" : selected.label()));
            Map<String, String> facts = Prefs.driverFacts(this, Recommend.SYSTEM);
            vulkan.setText(facts == null || facts.isEmpty()
                    ? "Vulkan 詳細資料：尚未收集。請先執行上方 Vulkan 檢查。"
                    : "系統 Vulkan：" + Readiness.gpu(facts));
            policy.setText(target
                    ? "建議：先保留 System 驅動；真機測試完成前，不自動切換 MaliSX2 或 PanVK。"
                    : "建議：先完成硬體與 Vulkan 檢查，再依實際結果選擇驅動。");

            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            int thermalStatus = pm == null || Build.VERSION.SDK_INT < 29
                    ? -1 : pm.getCurrentThermalStatus();
            String heat = thermalStatus < 0
                    ? "Android 熱狀態：系統未提供"
                    : "Android 熱狀態：" + thermalLabel(thermalStatus);
            int batteryTemp = Integer.MIN_VALUE;
            Intent battery = registerReceiver(null,
                    new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (battery != null) batteryTemp = battery.getIntExtra(
                    BatteryManager.EXTRA_TEMPERATURE, Integer.MIN_VALUE);
            if (batteryTemp != Integer.MIN_VALUE) {
                heat += "\n電池溫度：" + String.format(java.util.Locale.ROOT,
                        "%.1f°C", batteryTemp / 10.0);
            }
            thermal.setText(heat);
            healthHint.setText(thermalHint(thermalStatus));
        } catch (RuntimeException e) {
            quickStatus.setText("讀取手機資訊時發生問題，請複製診斷報告以便檢查。");
            identity.setText("讀取裝置資訊時發生問題：" + e.getClass().getSimpleName());
        }
    }

    private static String thermalHint(int status) {
        if (status >= PowerManager.THERMAL_STATUS_SEVERE) {
            return "目前系統回報高熱狀態。建議先停止高負載測試、讓手機降溫，再繼續。";
        }
        if (status >= PowerManager.THERMAL_STATUS_MODERATE) {
            return "手機溫度已有上升。進行長時間遊戲測試前，請留意效能是否下降並適度休息。";
        }
        if (status >= 0) {
            return "目前系統熱狀態未回報中度以上警示；這不代表 GPU 溫度已被直接量測。";
        }
        return "此系統沒有提供 Android 熱狀態資訊；請留意手機實際溫度與系統警示。";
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
