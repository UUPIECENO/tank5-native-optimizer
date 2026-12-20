<div align="center">

![TANK5 Cyberpunk Forge](assets/tank5-cyberpunk-overview.svg)

# TANK5 原生最佳化器
### TANK5 Native Optimizer · Cyberpunk Forge

**專為 8849 TANK 5／Dimensity 9400e／Immortalis-G720 打造的 Android 手機端原生遊戲平台**

[產品規格](docs/TANK5_CYBERPUNK_UI_SPEC.md) · [開發交接](docs/CHATGPT_HANDOVER.md) · [完整 APK 建置](https://github.com/UUPIECENO/tank5-native-optimizer/actions/workflows/tank5-native-apk.yml)

</div>

---

## 這是一個什麼工具？

這不是一般手機清理器，也不是只有漂亮外殼的控制面板。

TANK5 Native Optimizer 以 **Valhall Native／Peanuts Native 原生 Android 引擎**為基礎，為 8849 TANK 5 加入專屬硬體識別、Vulkan 診斷、遊戲 Prepare、遊戲管理、GPU 驅動安全策略與真實效能分析。

我們的目標是讓使用者只拿起手機，就能完成：

**辨識手機 → 檢查圖形環境 → 加入遊戲 → 手機端原生 Prepare → 啟動 → 監測 → 診斷 → 安全回復。**

專案只開發 **Android 手機 App**。不開發 Windows 工作台、PC 版 Switch Native Studio 或桌面端 XCI 轉 EXE 工具。

## 專為 TANK 5 設計

| 硬體項目 | 目標 |
|---|---|
| 裝置 | 8849 TANK 5 |
| SoC | MediaTek Dimensity 9400e |
| SoC 識別 | MT6989T-e／MT6989T |
| GPU 家族 | Arm Immortalis-G720 |
| 核心數 | MC12 僅在 renderer／driver 明確回報時確認 |
| Android ABI | arm64-v8a |

程式會把「系統實際回報」和「由 SoC 規格推定」分開顯示。若驅動沒有回報 MC12，介面就會說明「核心數尚未由 renderer 確認」，不會把規格推測冒充真機讀值。

## Cyberpunk Forge 介面

設計方向採午夜藍黑底、電光青主操作、紫光輔助層與琥珀警示色。視覺有科技感，但診斷文字、溫度、FPS、版本與錯誤訊息仍以清楚易讀為先。

- **首頁控制台**：手機辨識、硬體摘要、目前狀態與下一步指引。
- **遊戲庫**：封面、搜尋、遊戲狀態、Prepare 進度與遊戲專屬設定。
- **TANK5 控制中心**：SoC／GPU／RAM、目前 driver、Vulkan readiness、Android thermal 狀態與電池資訊。
- **Vulkan Lab**：逐項檢查圖形 API、driver 與功能可用性。
- **Driver Safety Center**：System、MaliSX2、PanVK 的風險說明與回復策略。
- **效能面板**：原生 FPS、frame time、1% low、RAM、電池功率及熱狀態；只顯示實際取得的資料。
- **Recovery Desk**：診斷報告、錯誤分類、log 與安全還原入口。

完整介面流程、卡片內容、按鈕文案、使用者旅程與未來規劃，請看 [Cyberpunk Forge 手機介面規格](docs/TANK5_CYBERPUNK_UI_SPEC.md)。

## 已實作與開發中

### 已有程式與流程
- TANK5 專屬 package：`dev.nxnative.android.tank5`
- MT6989T-e／MT6989T 識別，避免與 MT6989（Dimensity 9300）及 MT6991（Dimensity 9400）混淆。
- GPU renderer 證據與 SoC 推論分開。
- TANK5 Control Center。
- Vulkan Readiness 與 Graphics Self-Test。
- 完整診斷報告複製／分享。
- 手機端原生 Prepare engine 建置流程。
- TANK5 System Vulkan 安全預設。
- Cyberpunk Forge TANK5 色盤與新手友善控制中心文案已提交；新一輪完整 APK CI 正在驗證。

### 尚待 TANK5 真機測試
- 實際安裝與首次啟動。
- Vulkan renderer、driver、extension 與 MC12 證據。
- 遊戲 Prepare、畫面輸出、音訊、觸控／搖桿與存檔。
- 至少 10 分鐘長時間效能、熱狀態與穩定性。
- 依照同一遊戲版本與裝置 fingerprint 建立 TANK5 專屬 profile。

## 安全策略

- **Android System Vulkan：** TANK 5 的預設安全選擇。
- **MaliSX2：** 只提供手動測試；完成 TANK5 真機驗證前不自動強制選用。
- **PanVK：** 實驗性驅動，不會自動啟用。
- 使用者手動設定優先於自動調校。
- 不以補幀數字冒充原生 FPS。
- Android thermal status／電池溫度不會被稱為 GPU die 溫度。
- App 不包含遊戲本體、韌體、BIOS 或金鑰；使用者必須自行提供合法取得的檔案。

## 目前版本與下載狀態

**0.1.2 完整原生 ARM64 APK** 已於 2026-12-20 通過 GitHub Actions 完整建置，包括 Prepare engine、APK 簽章、zipalign、必要原生函式庫與 ARM64 ELF 16 KB LOAD 對齊檢查。

- 已成功的完整 APK workflow：[#12 — Full Prepare engine](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50589406224)
- 基準 APK SHA-256：`da23a706cff97b76180a08cb56dfb188269793d66849c4669a28ff61a425fd3c`
- 注意：這是先前 0.1.2 建置的基準 APK。後續 Cyberpunk UI 與控制中心修改正在新一輪 CI 驗證，尚未被宣稱為已發布的新 APK。
- 目前沒有把未經 TANK5 真機驗證的版本標記成正式 Release。

查看 [完整原生 APK 建置工作流程](https://github.com/UUPIECENO/tank5-native-optimizer/actions/workflows/tank5-native-apk.yml)。

## 開發方向

1. 完成 Cyberpunk Forge 新手引導與診斷介面。
2. 完成 zh-TW 核心遊戲流程。
3. 驗證遊戲匯入與原生 Prepare。
4. 在實體 TANK 5 進行 Vulkan／遊戲／存檔／長時間測試。
5. 建立可追溯的每款遊戲效能設定。
6. 完成固定正式簽章、升級與回退測試，再考慮正式發佈。

每一個有意義的開發階段都會在 GitHub 記錄修改檔案、commit、CI 結果、未完成事項與下一個聊天可直接使用的完整提示詞。

## 開發文件

- [Cyberpunk Forge 手機產品與 UI 規格](docs/TANK5_CYBERPUNK_UI_SPEC.md)
- [跨聊天持續開發交接紀錄與完整提示詞](docs/CHATGPT_HANDOVER.md)
- [TANK5 Dimensity 9400e／G720 工程驗證說明](docs/TANK5_9400E_G720_MC12.md)
- [0.1.2 版本說明](docs/RELEASE_NOTES_TANK5_0.1.2.md)
- [完整原生 APK 建置規格](docs/TANK5_FULL_APK_BUILD.md)

## 授權與上游

本專案基於 Valhall Native／Peanuts Native 上游，主體採 GPL-3.0；第三方元件授權依各元件原始授權與 `android/NOTICE.md`、`dm/third_party/README.md` 為準。請保留上游作者與第三方授權聲明。
