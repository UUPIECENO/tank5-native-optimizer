# 開發階段紀錄 — 2026-12-20：Android-only 範圍與 Cyberpunk Forge

## 本階段目標

把產品範圍鎖定為一個手機端產品：**8849 TANK 5／Dimensity 9400e 專屬 Android 工具**。使用者已明確排除 Windows 工作台、PC 版 Switch Native Studio 和桌面 XCI 轉 EXE 工具。

同時讓「賽博龐克、圖文並茂、人性化」落在實際 App 和 GitHub 專案首頁，而不是只寫在願景中。

## 已提交的變更

### Android 程式與視覺
- `b4f2be17c42a0bcd4d7c07fddfeb3e7c59395555`
  - 更新 `Tank5ControlActivity.java`。
  - 控制中心改成第一次使用者可理解的操作順序：先做 Vulkan 檢查，再做 Graphics Self-Test。
  - 把 TANK5 裝置辨識、GPU renderer 證據、MC12 是否明確回報分開呈現。
  - 增加白話熱狀態提醒；嚴重以上建議停止高負載並讓手機降溫。
  - 保留診斷報告複製／分享和 System Vulkan 安全預設。
- `4284591525e50856d1be423d1f8a6cabd8e22eb2`
  - 新增 TANK5 午夜藍黑、電光青、紫光、琥珀及危險紅色盤。
- `45c9c197e9152f014ab03d3c051cdaf95c1a41a7`
  - 完成夜間色盤。
- `dac0cfbff66269f7f5ccfd9311ef8ce434c64ecf`、`a7fe6a271af411e810de6e61d5397b3eb4bc8a8f`
  - 讓觸控 ripple 使用目前 app 資源主色，避免把 TANK5 的青色硬編碼到其他 variant。

### GitHub 產品頁與圖文
- `585d7581b49896b6c007e14674156456dd416719`
  - 新增 `assets/tank5-cyberpunk-overview.svg`，作為 GitHub 專案首頁的賽博龐克產品總覽圖。
- `350400cf45731dea69b43e96f253fc8487e560cd`
  - 新增 `docs/TANK5_CYBERPUNK_UI_SPEC.md`，定義手機端產品、主要頁面、功能、使用者旅程、UI 色盤、無障礙要求、開發階段與新聊天提示詞。
- `21242c699424f0ee147c11e1a7d3be7c0dbf4e6b`
  - 更新 TANK5 開發分支 README，改成繁體中文產品介紹。
- `95fca7011f87ca06c9924f42de09930b08e128b9`
  - 更新預設 main 分支 README，讓使用者開啟 GitHub 專案首頁時就看到 Android-only TANK5 產品方向，並連到 TANK5 開發分支的產品規格與交接文件。
- `8acdbccfb89ee5edcce9365782c25f2182babe6a`
  - 本階段之前已新增 `docs/CHATGPT_HANDOVER.md`，本階段必須接續更新它。

## 視覺規格

TANK5 Cyberpunk Forge：
- 午夜藍黑：背景與系統底層。
- 電光青：主要操作與活躍狀態。
- 紫光：輔助資訊與次要層級。
- 琥珀：提醒、效能重點。
- 珊瑚紅：錯誤及高風險。
- 文字可讀性優先，避免把整頁做成刺眼霓虹。
- 主要按鈕用明確繁體中文動詞。
- 先讓新手看懂下一步，詳細 Vulkan 資訊再展開。
- 圖表沒有資料時顯示尚未收集，不可填入假值。

## 已核實的產品範圍

- 只有 Android 手機 App。
- 目標是 8849 TANK 5／Dimensity 9400e／Immortalis-G720。
- 只使用 Valhall Native／Peanuts Native 原生 Android 引擎及經檢查可移植的技術。
- Windows、PC 版工具與 Switch Native Studio 不在本專案交付範圍。

## CI 狀態（本階段寫入時）

以下 workflow 因連續提交而被 GitHub Actions concurrency 取消舊 run，必須以最新完整 run 的最終結果為準：
- 完整原生 APK workflow：run `50591993983`，head SHA `a7fe6a271af411e810de6e61d5397b3eb4bc8a8f`，當時仍在執行中。
- 最新 Android validation workflow：run `50592138853`，head SHA `21242c699424f0ee147c11e1a7d3be7c0dbf4e6b`，當時仍在執行中。
- 舊的被取消 run 不能算成功。
- 0.1.2 先前完整原生建置已成功，但不包含本階段後續 UI／色彩變更。

## 尚未完成

- 新一輪完整 APK 的最終 CI 結果尚待查核。
- 尚未在真正 TANK5 手機上確認新版視覺、觸控、橫向版面與夜間模式。
- 尚未取得真正遊戲的 TANK5 G720 MC12 長時間相容性測試。
- Cyberpunk Forge 目前落地在 TANK5 資源色盤與控制中心文案；遊戲庫、Vulkan Lab、Driver Safety Center、Performance Telemetry、Recovery Desk 的完整 UI 仍按產品規格逐階段落實，不能宣稱全部完成。

## 下一階段

1. 查核 run `50591993983`、`50592138853` 最終狀態。
2. 若建置成功，取得最新 APK artifact 並核對 hash、package、version、16 KB alignment。
3. 完成首頁與首次啟動流程，不要只優化單一控制中心。
4. 把 Vulkan Readiness 結果由原始資訊整理成「通過／注意／不支援／未收集」卡片。
5. 完整覆蓋 zh-TW 核心流程。
6. 每階段更新 README、產品規格、交接檔與下一段提示詞。

## 下一聊天提示詞

你接手 **TANK5 Native Optimizer — Android-only**。使用者已明確指定只做 TANK 5 手機端工具，禁止擴張到 Windows／PC 工具。

Repository：`UUPIECENO/tank5-native-optimizer`  
工作分支：`tank5/9400e-g720mc12-foundation`

先閱讀：
1. `README.md`
2. `docs/TANK5_CYBERPUNK_UI_SPEC.md`
3. `docs/CHATGPT_HANDOVER.md`
4. 本工作紀錄：`docs/WORKLOG/2026-12-20-android-only-cyberpunk-forge.md`

專案目標：8849 TANK 5／Dimensity 9400e／Immortalis-G720 的 Android 原生遊戲執行、管理、Prepare、Vulkan 診斷、驅動安全、效能分析與故障回復工具。

UI 要求：
- Cyberpunk Forge 賽博龐克風格：午夜藍黑、電光青、紫光、琥珀。
- 圖文並茂，README 有主視覺和詳細功能介紹。
- App 裡的真實畫面也要一致，不可只寫宣傳文案。
- 所有文案繁體中文、白話易用，讓不懂程式的人能看懂每一步。
- 狀態必須可信：不捏造 FPS、不推斷 MC12、不把電池溫度說成 GPU die 溫度。

安全要求：
- System Vulkan 是 TANK5 預設。
- MaliSX2 只手動測試。
- PanVK 實驗性，不能自動啟用。
- 手動設定優先於 AutoTune。
- 不包含遊戲、金鑰、BIOS 或韌體。

工作方式：
- 使用 GitHub 直接讀寫原始碼和文件，不要求使用者重傳大型 ZIP。
- 每個階段要實際提交 GitHub，並更新 README、UI 規格、交接紀錄與 worklog。
- 必須記錄 commit SHA、workflow run、CI 結果、APK hash、未驗證項目及下一階段提示詞。
- 不要宣稱雲端建置成功等於真機遊戲已驗證。

立即任務：
- 查核 run 50591993983 與 50592138853 是否成功。
- 取得最新完整原生 APK artifact（若成功），獨立核對 APK。
- 繼續完善 Android 首頁與首次啟動流程、Vulkan 診斷卡片及繁體中文使用體驗。
- 不要再詢問使用者已經明確決定的產品方向；自行作安全、可回復、可驗證的決策。
