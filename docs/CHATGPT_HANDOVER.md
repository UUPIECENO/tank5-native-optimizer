# TANK5 Native Optimizer — 持續開發交接紀錄

> 本文件是跨聊天接續工作的唯一交接入口。每完成一個有意義的開發階段，必須更新本文件的「目前狀態、變更紀錄、驗證結果、下一步」及最下方的「新聊天接手提示詞」。不要只留下摘要而漏掉實際分支、提交 SHA、建置編號或測試證據。

## 0. 本次檢查基準（2026-12-20）

- GitHub 專案：`UUPIECENO/tank5-native-optimizer`
- TANK5 工作分支：`tank5/9400e-g720mc12-foundation`
- 本文件上一輪交接基準 HEAD：`d6ff6be67e0d289f6ffaaec7a9e329a56e6ee994`
- 本階段最新已知工作分支 HEAD：`21242c699424f0ee147c11e1a7d3be7c0dbf4e6b`（Android-only README／產品頁提交；交接文件本次更新會再產生新 SHA）
- GitHub `main` HEAD：`e827062e0da0302b025b3bb550698fc9d829057d`（2026-12-19 15:38:52 UTC）
- 在 `d6ff6be` 時，工作分支比 main 領先 32 個提交、落後 0 個提交。該數字是歷史比較基準，不是目前差異數。**所有 TANK5 程式與最新功能以工作分支為準。**
- 使用者上傳的 `tank5-native-optimizer-main.zip` 是 main 線來源；本次已直接從 GitHub 讀取工作分支，不需要再次上傳 208 MB 原始碼 ZIP。
- 原始專案本質：Valhall Native / Peanuts Native 原生 Android Switch 執行環境的 TANK5 裝置專用分支，不是一般 Android 清理器，也不是只做介面的測試殼。
- **最新明確範圍修正：只做 Android 手機端 TANK5 9400e 專屬 App。** 不開發 Windows 工作台、PC 版 Switch Native Studio、桌面 XCI 轉 EXE 或其他跨平台產品。

## 1. 專案目標與裝置

目標裝置：
- 裝置：8849 TANK 5
- SoC：MediaTek Dimensity 9400e；部分韌體回報識別字為 `MT6989T-e` / `MT6989T`
- GPU 家族：Arm Immortalis-G720
- MC12（12 核）只有在實際 renderer／driver 明確回報時才能標示為已確認；不能只憑通用 G720 字樣推斷。
- ABI：`arm64-v8a`

核心目標：
- 保留完整 Valhall Native / Peanuts Native 原生引擎及上游修正，不可為了方便改成只有 UI 的假引擎版本。
- 在 TANK5 裝置層加入精確 SoC/GPU 辨識、繁體中文介面、專屬識別、Vulkan readiness、溫度／電池資訊及診斷報告。
- 安全優先：未完成真機測試之前，Android 系統 Vulkan driver 為預設；MaliSX2 僅允許使用者手動測試；PanVK 為實驗性 driver，不得自動強制啟用。
- 不內含遊戲資料、韌體、BIOS 或金鑰。使用者須自行提供合法取得的檔案。

## 2. 已有實作（以工作分支程式碼為準）

- TANK5 專用 application ID：`dev.nxnative.android.tank5`
- 版本：`0.1.2`
- ABI：`arm64-v8a`
- TANK5 Control Center：Settings → Help → TANK5 專用控制中心。
- 控制中心顯示 SoC、GPU renderer 證據、GPU tier、RAM、目前 Vulkan driver、最近一次 Vulkan readiness 摘要、Android thermal status、電池溫度等。
- 可開啟完整 Vulkan Readiness 檢查與 graphics self-test。
- 可複製／分享診斷報告，報告涵蓋裝置、driver、Vulkan readiness、thermal、battery、ABI、build fingerprint 與最近遊戲 log 資訊。
- SoC fallback 與 renderer 證據分開呈現；MT6989T-e / MT6989T 不與 MT6989（Dimensity 9300）或 MT6991（Dimensity 9400）混淆。
- 不可把電池溫度或 Android thermal status 說成 GPU die 溫度。
- TANK5 專屬啟動器識別、T5 emblem、色彩配置與 zh-TW / Hant 字典已加入；翻譯字典以外的上游字串仍可能顯示英文。
- 工作分支另有 CI、繁體中文品牌、診斷與完整 APK 工作流程：
  - `.github/workflows/tank5-android.yml`：快速 launcher/UI smoke test，使用 fake pack engine，**不是可玩正式包**。
  - `.github/workflows/tank5-native-apk.yml`：完整 ARM64 原生 Prepare engine 建置流程，應以此流程產生完整 APK。

相關文件：
- `docs/TANK5_9400E_G720_MC12.md`
- `docs/RELEASE_NOTES_TANK5_0.1.2.md`
- `docs/TANK5_FULL_APK_BUILD.md`

## 3. 0.1.2 完整 APK 建置證據（已成功）

GitHub Actions：
- Workflow：TANK 5 Native APK (full Prepare engine)
- Run ID：`50589406224`
- Run 編號：`12`
- 狀態：completed / success
- Head branch：`tank5/9400e-g720mc12-foundation`
- Head SHA：`d6ff6be67e0d289f6ffaaec7a9e329a56e6ee994`
- Artifact ID：`17351690502`
- Artifact 名稱：`TANK5-Native-Optimizer-Full-APK`
- Artifact 建立時間：2026-12-20 06:12:48 UTC
- Artifact 到期時間：2027-01-19 06:12:44 UTC
- Artifact ZIP 大小：118,985,411 bytes（GitHub 回報）
- Artifact ZIP SHA-256：`e155a9492513e57e906abcfbbacc78cf62a16092e37e116aa07f0a5fb891aa9b`

本次已經下載並解開該 GitHub Actions artifact，得到 APK：
- APK 內部檔名：`nxnative-debug.apk`
- APK 大小：142,077,382 bytes
- APK SHA-256：`da23a706cff97b76180a08cb56dfb188269793d66849c4669a28ff61a425fd3c`
- Workflow 驗證 package：`dev.nxnative.android.tank5`
- Workflow 驗證 versionName：`0.1.2`
- Workflow 成功完成下列步驟：
  1. TANK5 hardware identity JVM tests
  2. `peanuts/scripts/ondevice-stage.sh` 真正建置 on-device Prepare engine
  3. Gradle 完整 ARM64 APK build（非 fake pack engine）
  4. 檢查必要的 native libraries 與 pack assets
  5. `zipalign -c -P 16`
  6. `apksigner verify --verbose`
  7. 檢查所有 ARM64 ELF PT_LOAD segment 的 16 KiB alignment
  8. 檢查 package ID 與 versionName
  9. 產生 APK SHA-256 並上傳 artifact

本次又對實際下載的 APK 做獨立檢查：
- APK 中找到 16 個 `lib/arm64-v8a/*.so`。
- 使用 `readelf -lW` 逐一檢查，16 個 shared libraries 的每個 LOAD segment alignment 均為 `0x4000`（16 KiB）。
- APK 中可確認包含：
  - `libpython3.14.so`
  - `libnxpack.so`
  - `libdmsh_xlate.so`
  - `libSPIRV-Tools-shared.so`
  - `libzbicdec.so`
  - `libdmsh_spvn.so`
  - `libdmsh_rwspin.so`
  - `libunoodle.so`
  - `assets/pack/python.zip`
  - `assets/pack/tools.zip`
  - `assets/pack/version.txt`

重要區分：
- **完整原生 APK 已在雲端成功建置並通過 workflow 所列的包裝驗證。**
- **尚未完成 8849 TANK 5 真機安裝、實際啟動、Vulkan 渲染、遊戲相容性、效能、溫度與長時間穩定性驗證。**
- 成功的 GitHub Actions artifact 不是 GitHub Release，也不代表已發布到 Google Play 或已安裝到使用者手機。
- 不得將快速 UI smoke-test artifact 稱為完整可玩包；此處已取得的是 full Prepare engine workflow 的 artifact。

## 4. 真機測試前的安全規則

1. 初次安裝與測試先維持 Android system Vulkan driver。
2. 不要自動安裝或強制選擇 MaliSX2；要由使用者手動切換並保留回復 system driver 的路徑。
3. PanVK 是 experimental，不能預設啟用。
4. 不要把 G720 MC7 / MC8 社群數據當成 MC12 測試。
5. 不要聲稱已達特定 FPS、溫度、功耗或可玩性，除非有 TANK5 真機記錄。
6. 未經記錄 title ID、game build ID、裝置 fingerprint、GPU renderer、Vulkan driver/version 的遊戲，不應加入特定遊戲效能 patch。
7. 遊戲檔、韌體、BIOS、金鑰不屬於 APK 內容。

## 5. 下一個工作階段：優先順序

### P0 — 讓使用者取得並安裝已建置 APK
- 提供目前已下載的完整 APK 檔案，不要求使用者再下載 208 MB 原始碼 ZIP。
- 指導使用者在 TANK5 安裝。若覆蓋安裝因 debug signing key 不同或 versionCode 問題失敗，先讀取錯誤訊息，不要直接要求清除資料；先確認是否有重要設定。
- 安裝完成後確認 App 名稱、版本 0.1.2、啟動成功及權限狀態。

### P1 — 真機硬體診斷
- 在控制中心產生完整診斷報告。
- 保存並檢查 SoC property、Build fingerprint、GLES renderer、Vulkan physical device、vendor/device ID、Vulkan API、driver ID/version/info、extensions、supported ABIs、Android thermal status、battery temperature/voltage/state。
- 診斷結果應區分「renderer/driver 明確觀測」與「由 SoC 推論」。

### P2 — 基礎穩定性
- 檢查冷啟動、背景/前景切換、旋轉/視窗尺寸、控制器輸入、儲存權限、遊戲匯入流程、Prepare 流程及錯誤訊息。
- 執行 Vulkan readiness 與 graphics self-test，保存原始 log 和報告。
- 每一項問題都要記錄重現步驟、實際輸出、裝置 fingerprint 和對應 commit。

### P3 — 遊戲與效能測試
- 每款遊戲記錄 title ID、game build ID、設定、driver、Vulkan facts。
- 至少記錄 native FPS、frame-time percentiles、1% low、電池功耗/溫度與 Android thermal status。
- 進行短測與至少 10 分鐘長測；如遇異常溫度、GPU hang、crash 或資料損壞，立即回復安全設定並保留 log。
- 完成可重複的 TANK5 MC12 證據後，才評估 MaliSX2 與各遊戲專用 profile。

### P4 — 正式發佈前
- 重新跑 full native APK workflow。
- 更新版本號、release notes、checksum、安裝/升級/回退說明。
- 先標示為 TANK5 0.1.2 test build；只有真機驗證完成後才能考慮正式 GitHub Release。

## 6. 每個聊天階段都必須更新的交接規則

每完成一個有意義的工作階段，ChatGPT 必須：
1. 將最新狀態寫入本文件（或更新此文件），包括日期、branch、commit SHA。
2. 清楚區分已完成、雲端通過、真機未測、推測與待辦。
3. 列出實際改動檔案、測試命令、測試結果與失敗項目。
4. 更新「下一個工作階段」。
5. 更新最下方完整的新聊天接手提示詞，使新聊天不用重問已知資訊。
6. 不可只說「已完成」；沒有真機或 CI 證據就必須標示未驗證。
7. 優先直接使用 GitHub 連線讀取與提交程式碼；使用者不懂程式，不應要求使用者手動修改原始碼或上傳大型 ZIP，除非確實無法透過現有連線完成。

## 7. 可直接貼到新聊天的完整接手提示詞

你現在接手的是 **TANK5 Native Optimizer** 專案。請先完整讀取 GitHub 檔案 `docs/CHATGPT_HANDOVER.md`，再檢查 GitHub repository 與工作分支，然後直接延續開發，不要要求使用者重新描述。

**專案來源**
- Repository：`https://github.com/UUPIECENO/tank5-native-optimizer`
- 工作分支：`tank5/9400e-g720mc12-foundation`
- 本交接文件基準 HEAD：`d6ff6be67e0d289f6ffaaec7a9e329a56e6ee994`
- 不要把 `main` 誤當成 TANK5 最新分支；本次基準時工作分支比 main ahead 32 commits。
- 核心是 Valhall Native / Peanuts Native 原生 Android Switch 執行環境，不是一般清理 App，也不是 fake UI demo。

**使用者需求與工作方式**
- 使用繁體中文。
- 使用者不是程式設計師，請自行讀取 GitHub、分析程式碼、執行可用的 CI/檢查並完成可安全完成的修改。
- 不要要求使用者重複提供已知資料，也不要要求重新上傳整個大型 ZIP；優先使用 GitHub connector 和既有 CI artifact。
- 每個有意義的聊天階段結束前，更新 `docs/CHATGPT_HANDOVER.md`，並提供一段完整、可直接貼進新聊天的交接提示詞。
- 不要承諾背景工作或未來才交付；所有工作都要在當前聊天可完成的範圍內執行。
- 不要捏造 build 成功、裝置測試、FPS、溫度、相容性或已發布狀態。

**硬體目標**
- 8849 TANK 5
- MediaTek Dimensity 9400e；韌體識別可能是 MT6989T-e / MT6989T
- GPU 家族 Immortalis-G720
- MC12 只有在 renderer / driver 明確報告時才可確認，不能由一般 G720 字串推斷。
- ARM64

**目前程式與功能**
- TANK5 package ID：`dev.nxnative.android.tank5`
- 版本：0.1.2
- TANK5 Control Center 位於 Settings → Help。
- 有硬體辨識、繁體中文部分在地化、Vulkan readiness、graphics self-test、thermal/battery diagnostics、分享完整報告。
- Android system Vulkan 是安全預設；MaliSX2 可由使用者手動測試；PanVK 為實驗性，不可自動選擇。
- 電池溫度不是 GPU die 溫度。
- 沒有遊戲資料、BIOS、firmware、keys。

**已驗證的雲端建置**
- Full native workflow run：`50589406224`（run #12，success）
- Artifact ID：`17351690502`
- Artifact 名稱：`TANK5-Native-Optimizer-Full-APK`
- Artifact expiry：2027-01-19 06:12:44 UTC
- APK SHA-256：`da23a706cff97b76180a08cb56dfb188269793d66849c4669a28ff61a425fd3c`
- package ID / versionName 已由 CI 檢查為 `dev.nxnative.android.tank5` / `0.1.2`
- 完整 Prepare engine、Gradle APK、APK signature、zipalign、16 KiB ELF segment alignment 都通過。
- 實際 APK 內含 16 個 ARM64 shared libraries；本次另以 readelf 獨立檢查，所有 LOAD alignment 都是 0x4000。
- 這是 debug-signed CI artifact，不是正式 GitHub Release。
- 尚未在使用者實體 TANK5 測試，因此不得稱為已完成真機驗證或正式可玩發佈。

**立即任務**
1. 先確認目前工作分支 HEAD 是否已變更，檢查本交接文件與相關 workflow。
2. 使用者已需要一份容易取得的 APK；優先提供既有 full-native artifact 的 APK，不要讓使用者下載大型原始碼 ZIP。
3. 接著帶使用者在 TANK5 安裝並取得診斷報告；安裝問題要先依錯誤精準處理，不要讓使用者冒然清資料。
4. 根據真機診斷修復問題；修改後更新文件、commit 到 TANK5 工作分支、執行 CI。
5. 真機測試前保持 system Vulkan 為預設，不要自動強制 MaliSX2/PanVK。
6. 每完成一階段，更新本文件及最下方的新聊天接手提示詞。

**安全與品質原則**
- 保留現有原生引擎與既有功能，避免重寫或刪除無關程式。
- 修改前先讀原始碼、測試與 upstream/license 約束。
- 不要引入沒有來源的二進位檔、封閉 driver、遊戲資料或金鑰。
- CI success 只代表雲端建置與自動檢查成功；真機結果必須有真機 log 證明。
- 先完成可重複、可回退的穩定性工作，再做高風險效能調校。
