<div align="center">

![TANK5 Cyberpunk Forge](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/tank5-cyberpunk-overview.svg)

# TANK5 原生最佳化器
### TANK5 Native Optimizer · Cyberpunk Forge

**專為 8849 TANK 5／Dimensity 9400e／Immortalis-G720 打造的 Android 手機端原生遊戲平台**

[查看產品規格](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/TANK5_CYBERPUNK_UI_SPEC.md) · [查看開發交接與完整提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md) · [完整 APK 建置](https://github.com/UUPIECENO/tank5-native-optimizer/actions/workflows/tank5-native-apk.yml)

</div>

---

## 專案方向

本專案只開發 **Android 手機端 TANK 5 專屬工具**，不開發 Windows 工作台、PC 版 Switch Native Studio 或桌面端 XCI 轉 EXE 產品。

它以 **Valhall Native／Peanuts Native 原生 Android 引擎**為基礎，針對 8849 TANK 5 加入裝置識別、Vulkan 診斷、遊戲 Prepare、遊戲管理、驅動安全策略與真實效能分析。

目標操作流程：

**辨識手機 → 檢查圖形環境 → 加入遊戲 → 手機端原生 Prepare → 啟動 → 監測 → 診斷 → 安全回復。**

## 專屬硬體

| 項目 | 目標 |
|---|---|
| 裝置 | 8849 TANK 5 |
| SoC | MediaTek Dimensity 9400e |
| 識別字 | MT6989T-e／MT6989T |
| GPU 家族 | Arm Immortalis-G720 |
| GPU 核心數 | MC12 僅在 renderer／driver 明確回報時確認 |
| ABI | arm64-v8a |

所有診斷都必須分開標示「實際讀取」「規格推定」和「尚未測試」。不能只靠 G720 型號推斷 MC12，也不能把電池溫度稱作 GPU die 溫度。

## 手機 App 功能方向

- **首頁控制台**：硬體摘要、裝置狀態與清楚的下一步操作。
- **遊戲庫**：封面、搜尋、遊戲狀態、Prepare 進度與每款遊戲設定。
- **TANK5 控制中心**：SoC／GPU／RAM、Vulkan driver、Android thermal 狀態與診斷分享。
- **Vulkan Lab**：逐項檢查 Vulkan API、driver 與功能。
- **Driver Safety Center**：System、MaliSX2、PanVK 的風險說明及安全還原。
- **效能面板**：原生 FPS、frame time、1% low、RAM、電池功率與熱狀態。
- **Recovery Desk**：錯誤解釋、log 與故障回復。

視覺採 Cyberpunk Forge：午夜藍黑、電光青、紫光和琥珀警示色。介面追求科技感，但優先保留可讀性、繁體中文、觸控友善與控制器操作。

## 已有實作與真機驗證界線

目前程式已有 TANK5 硬體識別、控制中心、Vulkan Readiness、Graphics Self-Test、診斷報告、手機端原生 Prepare engine，以及 System Vulkan 安全預設。

0.1.2 完整原生 ARM64 APK 已於 2026-12-20 通過雲端建置與封裝檢查：
- [完整 Prepare engine workflow #12](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50589406224)
- 基準 APK SHA-256：`da23a706cff97b76180a08cb56dfb188269793d66849c4669a28ff61a425fd3c`

後續 Cyberpunk Forge UI 及新手友善控制中心修改正在新一輪 CI 驗證。雲端建置成功不代表已通過實體 TANK 5 的遊戲、效能或長時間穩定性測試；目前不宣稱已完成真機驗證或正式發佈。

## 驅動安全政策

- Android System Vulkan 為預設安全選擇。
- MaliSX2 僅提供手動測試，真機驗證前不自動強制選用。
- PanVK 為實驗性驅動，不會自動啟用。
- 使用者手動設定優先於自動調校。
- 不以補幀數字冒充原生 FPS。
- 不捆綁遊戲、韌體、BIOS 或金鑰。

## 正在使用的開發分支

`tank5/9400e-g720mc12-foundation`

本分支是 TANK5 專用 Android 開發線。預設 `main` 保留專案原始基底；TANK5 最新功能、介面規格、工作階段記錄與交接提示詞以這條開發分支為準。

## 開發文件

- [Cyberpunk Forge 手機產品與 UI 規格](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/TANK5_CYBERPUNK_UI_SPEC.md)
- [持續開發交接紀錄與新聊天完整提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)
- [TANK5 Dimensity 9400e／G720 工程驗證說明](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/TANK5_9400E_G720_MC12.md)
- [完整原生 APK 建置工作流程](https://github.com/UUPIECENO/tank5-native-optimizer/actions/workflows/tank5-native-apk.yml)

每一個有意義的開發階段都會記錄 commit、修改檔案、CI 結果、未完成事項與下一個新聊天可直接使用的完整提示詞。
