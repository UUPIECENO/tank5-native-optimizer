# TANK5 Native Optimizer — Cyberpunk Forge 手機端產品與介面規格

> **產品範圍鎖定：Android 手機 App。** 本專案只打造 8849 TANK 5／Dimensity 9400e 專屬的手機端工具與原生遊戲執行體驗，不開發 Windows 工作台、PC 版 Switch Native Studio 或跨平台桌面產品。

## 1. 產品定位

TANK5 Native Optimizer 是為 8849 TANK 5（Dimensity 9400e、Immortalis-G720）量身調校的 Android 原生 Switch 遊戲執行、管理、診斷與安全最佳化工具。

它不是一般手機清理器，也不應只是一個漂亮的 GPU 儀表板。核心價值是讓使用者在手機上完成以下流程：

1. 了解自己的 TANK 5 硬體與圖形驅動目前狀態。
2. 以清楚的步驟加入自己合法取得的遊戲資料。
3. 由手機內建的原生 Prepare 引擎處理受支援遊戲。
4. 管理遊戲、設定、更新、存檔與建置紀錄。
5. 在每款遊戲中使用經過證據支持的相容設定。
6. 監測真實 FPS、frame time、記憶體、電池與 Android thermal 狀態。
7. 遇到黑屏、閃退或效能下降時，能看懂原因、匯出報告並安全還原。

**成功標準不是介面看起來很強，而是使用者能在 TANK 5 上獨立完成安裝、辨識、準備、啟動、操作、存檔、診斷與回復。**

## 2. 目標硬體與證據規則

- 裝置：8849 TANK 5
- SoC：MediaTek Dimensity 9400e；韌體可能回報 `MT6989T-e`／`MT6989T`
- GPU 家族：Arm Immortalis-G720
- GPU 核心數：MC12 只可在 renderer／driver 明確回報時標記為「裝置實測確認」。不能只靠型號規格或普通 G720 名稱推斷。
- ABI：`arm64-v8a`

所有介面必須明確區分：
- **實際讀取**：Android API、Vulkan、GLES renderer 或遊戲 log 直接回報的值。
- **規格推定**：由已識別 SoC 推定的 GPU 家族等資訊。
- **使用者回報**：使用者提供的遊戲版本、測試感受或外部資料。
- **尚未測試**：目前缺少資料，不能顯示成「通過」。

電池溫度和 Android thermal status 不是 GPU die 溫度。補幀後 FPS 不可冒充原生 FPS。雲端編譯成功不代表真機遊戲相容。

## 3. 視覺方向：Cyberpunk Forge

### 品牌語言

- 核心氛圍：科幻機械、軍規掌上裝置、夜間控制台、精密儀表。
- 主背景：午夜藍黑。
- 主互動色：電光青。
- 輔助能量色：紫光。
- 提醒／效能重點：琥珀橘。
- 錯誤與危險：高對比珊瑚紅。
- 卡片使用細邊框、柔和內陰影與適度光暈；光效只用在焦點與狀態，不要每個元件都發光。
- 字體與數字應易讀，避免把裝飾字體用在溫度、FPS、版本與錯誤訊息。

### 已寫入的 TANK5 專屬色盤

| Token | 色值 | 用途 |
|---|---|---|
| `bn_bg` | `#080B18` | 午夜背景 |
| `bn_card` | `#11172A` | 卡片 |
| `bn_card_stroke` | `#293653` | 卡片邊線 |
| `bn_banana` | `#34E7FF` | 電光青主操作 |
| `bn_leaf` | `#39245F` | 紫色次要層 |
| `bn_accent` | `#FFB45C` | 琥珀提示 |
| `bn_danger` | `#FF6F91` | 危險狀態 |

夜間模式使用更深的背景與相同語意色。觸控回饋色由目前 app palette 動態取得，避免 TANK5 的青色污染其他 variant。

### 設計底線

- 賽博龐克不等於低可讀性：正文保持高對比，禁止大量細小發光字。
- 主要按鈕要有明確動詞，例如「開始 Vulkan 檢查」，不要只寫「GO」。
- 高風險功能需解釋影響與還原方式。
- 不用假數據填滿圖表；沒有測量值時顯示「尚未收集」。
- 動畫要節制，並尊重 Android 減少動態效果設定。
- 支援觸控、橫向畫面與遊戲控制器導覽；可操作項目保留合理點擊面積。
- 首次使用者先看到簡單說明，技術細節可展開，不強迫讀懂 Vulkan 術語。

## 4. 主要手機介面與人性化功能

以下分成「目前程式已有」與「後續規格」。未實作項目不可在 README 或版本說明中宣稱已完成。

### A. 首頁／控制台（Home Command Deck）

**使用者第一眼應該知道：手機是否被正確辨識、目前是否安全、下一步做什麼。**

預期介面：
- 頂部 T5 品牌標記與「TANK5 原生最佳化器」。
- 硬體總覽卡：Dimensity 9400e、GPU renderer、RAM、Android 版本。
- 每個資料附帶來源標記：「裝置回報」「SoC 推定」「尚未收集」。
- 一張清楚的「下一步」卡，例如「完成 Vulkan 相容性檢查」。
- 遊戲庫摘要：已加入、待 Prepare、可啟動、需要注意的遊戲數量。
- 最近一次診斷與最近一次遊戲測試摘要。

目前已有：TANK5 識別 helper、主程式遊戲庫、TANK5 控制中心入口。  
後續：整合真正的首次啟動導引、下一步卡與遊戲庫狀態總覽。

### B. 遊戲庫（Game Library）

**目標：遊戲像遊戲主機首頁一樣清楚，不要讓使用者面對一堆檔案路徑。**

預期功能：
- 大封面卡片與搜尋、排序。
- 每款遊戲顯示名稱、封面、版本、狀態和最近遊玩時間。
- 狀態以人話表達：
  - 尚未加入：選擇遊戲資料。
  - 需要準備：尚未完成手機端 Prepare。
  - 準備中：顯示進度、目前階段、取消入口。
  - 已準備：顯示可啟動。
  - 需要更新：提示更新或 DLC 是否與目前 pack 相符。
  - 不支援：清楚說明缺少哪個 profile／build kit，不要假裝能啟動。
- 匯入前檢查檔案完整性；錯誤時指出是哪個資料缺漏或損壞。
- 不要求使用者理解 NCA、CNMT、RomFS、ExeFS 等格式名稱；技術資訊放在「詳細資訊」。

目前已有：上游 Peanuts Native 遊戲庫、遊戲卡片、Prepare、遊戲頁、存檔管理及 build log 流程。  
後續：完成 TANK5 zh-TW 文案覆蓋、首次匯入教學及更友善的失敗摘要。

### C. TANK5 專用控制中心（Device Control Center）

**目標：把硬體診斷轉成能採取行動的結果。**

目前已有並正在改善：
- 裝置與 SoC 識別。
- GPU renderer 與 MC12 證據分流。
- RAM 總量及可用量。
- 目前 Vulkan driver 與最後一次 Readiness 摘要。
- Android thermal status、電池溫度。
- Vulkan Readiness、Graphics Self-Test。
- 複製／分享完整診斷報告。
- 首次使用者的建議檢查順序。

後續：
- 首次啟動向導，以簡單步驟完成裝置辨識、Vulkan 檢查、儲存權限、遊戲資料夾。
- 一鍵「重新檢查」與逐項結果，不要只有一大段原始文字。
- 每項異常說明「代表什麼」「對遊戲有什麼影響」「建議怎麼做」。
- 可以展開原始 driver ID、Vulkan extension、Build fingerprint 等專業細節。
- 報告分享前提示可能包含裝置型號、韌體版本與檔案路徑，讓使用者知道自己正在分享什麼。

### D. Vulkan 與圖形診斷（Vulkan Lab）

預期介面：
- 以檢查清單呈現 Vulkan instance/device、API version、driver、必要 extensions、queue、format、memory heap 等能力。
- 狀態分為通過、警告、不支援、尚未測試。
- 每個警告附上可讀說明與可能影響。
- Graphics Self-Test 獨立於遊戲 process 執行，避免影響正在跑的遊戲。
- 測試過程顯示目前階段、耗時、可取消狀態；結束後提供報告。
- 不要將「extension 存在」直接等同「遊戲一定正常」，仍需實際 workload。

目前已有：ReadinessActivity、SelftestActivity、GPU facts 收集路徑。  
後續：把原始結果轉為逐項卡片與首次使用者可讀的診斷解釋。

### E. GPU 驅動安全中心（Driver Safety Center）

預期介面：
- 清楚列出 Android System、MaliSX2、PanVK。
- System 為 TANK5 的預設安全選擇。
- MaliSX2 標註「手動測試／需真機驗證」。
- PanVK 標註「實驗性，不建議日常使用」。
- 切換前顯示風險、相容證據、是否需要重啟遊戲，以及「如何回到 System」。
- 提供明確的還原入口與上次使用 driver 記錄。
- 每次變更記錄時間、遊戲、driver 版本與使用者選擇。

目前已有：System 安全預設、阻止 TANK5 遠端 profile 靜默強制替換 driver 的保護、手動 driver 選擇路徑。  
後續：把 driver 狀態、風險解釋與安全還原做成完整人性化畫面。

### F. 每款遊戲專屬最佳化頁（Per-game Tuning）

預期功能：
- 每款遊戲獨立設定解析度比例、FPS 上限、畫面升級、動態解析度、shader cache、記憶體策略及已驗證的 driver profile。
- 提供「穩定」「平衡」「高畫質」三種容易理解的預設，但每個預設必須由真實測試與安全條件支撐。
- 顯示「這個建議為何適合這款遊戲」及適用的遊戲版本／build ID。
- 使用者手動設定永遠優先；Auto Tune 不得覆蓋 `env.txt` 或 GUI 手動設定。
- 每個遊戲可「還原此遊戲預設」，不能只提供全域重設。

目前已有：上游每款遊戲設定頁、SoC AutoTune、remote profile 與手動設定優先順序。  
後續：TANK5 專屬測量資料、遊戲 build ID 關聯與建議解釋。

### G. 真實效能面板（Performance Telemetry）

預期功能：
- 原生 FPS、frame time、1% low、GPU/CPU clock（只有系統真的提供才顯示）、RAM、電池功率及 Android thermal status。
- 圖表清楚標示樣本區間、單位、資料來源及缺值。
- 原生 FPS 與補幀輸出分開顯示。
- 同一遊戲可比較不同 driver／設定的測試記錄，但只有相同遊戲版本、相同場景及相近溫度條件的資料才能做有效比較。
- 不用推估的 GPU 溫度假裝讀到 GPU die temperature。
- 提供 10 分鐘長測報告與匯出。

目前已有：上游 HUD 與部分 frame stats/log 資訊。  
後續：TANK5 真機測試流程、可比較的 benchmark session 與長時間測量報表。

### H. 故障救援與診斷中心（Recovery Desk）

預期功能：
- 黑屏、閃退、無法 Prepare、shader error、Vulkan device lost 等常見問題分類。
- 先用白話說明問題，再提供一個最安全的下一步。
- 一鍵收集必要 log，不收集遊戲本體、金鑰或韌體內容。
- 對 driver／profile 變更提供還原至 System／遊戲預設的捷徑。
- 存檔資料提供備份與還原提醒；高風險刪除要二次確認。
- 不自動刪除未知檔案、不自動清空 shader cache 以外的資料、不自動解除安裝使用者的遊戲資料。

目前已有：上游 logs、save backup/restore、build logs、診斷分享。  
後續：TANK5 情境化問題分類與一鍵安全回復引導。

### I. 更新與版本透明（Update Center）

預期功能：
- 顯示目前版本、最新版本、更新內容與更新風險。
- 測試版、正式版明確標示。
- 更新前檢查簽章與版本；不一致時清楚提醒，避免使用者誤刪資料。
- 保存舊版設定與遊戲資料；提供回退說明。
- 所有 APK 公開 hash，發佈頁列出 CI 結果與已知限制。

目前已有：上游更新檢查機制與 GitHub Actions 完整 APK workflow。  
後續：建立穩定固定簽章、正式 Release、更新／回退驗證流程。

## 5. 新使用者的理想操作路徑

1. 安裝 App，首頁辨識為 TANK5／Dimensity 9400e。
2. 按「開始檢查」，完成 Vulkan Readiness。
3. 完成 Graphics Self-Test。
4. 授予遊戲資料夾存取權限，加入自己的合法遊戲資料。
5. App 檢查支援 profile、遊戲版本、update/DLC 與資料完整性。
6. 使用手機端原生 Prepare engine 建置遊戲。
7. 在遊戲頁採用安全預設啟動。
8. 執行短測與長測，檢視真實 FPS、frame time、Android thermal status。
9. 如有問題，匯出診斷報告並用 Recovery Desk 還原。
10. 只有在有重複測量數據後，才試驗自訂 driver 或高風險調校。

## 6. 品質與同級產品競爭標準

「不能比其他工具差」應轉化為可驗收項目，而不是口號：

- 安裝與首次設定：不需要懂命令列，不讓使用者猜下一步。
- 遊戲管理：清楚顯示遊戲狀態、封面、版本與檔案錯誤。
- 編譯流程：有進度、可取消、錯誤解釋、重試條件與 log。
- 圖形工具：有可理解的 GPU/Vulkan 診斷與實際遊戲測試。
- 效能工具：數據可追溯，不混淆原生 FPS／補幀／估算值。
- 安全：預設保守、操作可回復、手動設定優先、不擅自刪檔。
- UI：繁體中文、賽博龐克一致性、觸控友善、可讀性、控制器操作。
- 維護：版本紀錄、SHA-256、CI、授權聲明、已知問題、交接提示詞。
- 透明度：未實測就標記未實測；不能為了好看而偽造相容率或 benchmark。

## 7. 開發優先順序

### Stage 0 — 基礎可信度與 UI 語言（目前階段）
- 固定 Android-only 範圍。
- 建立 Cyberpunk Forge 色盤與首頁視覺。
- 改善 TANK5 Control Center 新手操作順序。
- 建立 GitHub 產品介紹、UI 規格、階段紀錄與新聊天交接。
- 重跑完整 APK CI。

### Stage 1 — 首次啟動與診斷體驗
- 完成歡迎頁、裝置確認、Vulkan 檢查、Graphics Self-Test 的引導。
- 將診斷結果卡片化，所有術語提供白話解釋。
- 完成 zh-TW 核心流程覆蓋。

### Stage 2 — 遊戲匯入與 Prepare 體驗
- 完成遊戲資料夾授權引導、檔案檢查與 build kit 狀態。
- 加強準備進度、取消、失敗原因與重試。
- 驗證一款有支援 profile 的合法遊戲，完整走完 Prepare。

### Stage 3 — TANK5 真機相容性
- 收集 renderer、Vulkan driver、extension、ABI、build fingerprint。
- 驗證 graphics self-test、遊戲啟動、畫面、輸入、音訊、存檔。
- 進行至少 10 分鐘長測，保存原始 log。

### Stage 4 — TANK5 專屬最佳化
- 只根據相同遊戲版本及裝置 fingerprint 的測量建立 profile。
- 比較 System 與手動 MaliSX2；PanVK 僅在獨立測試分支／可回復條件評估。
- 逐款優化原生 FPS、frame time、1% low、功耗與溫度。

### Stage 5 — 正式發佈
- 固定正式簽章。
- 安裝、升級、回退、資料保留測試。
- 建立 GitHub Release、checksum、使用說明、已知限制與支援報告流程。

## 8. 本次已提交的實作（2026-12-20）

- TANK5 Control Center 首次使用者流程文字與操作排序已改善：
  - 明確提示先完成 Vulkan 檢查，再執行圖形自我測試。
  - 把 TANK5 目標辨識、GPU renderer 證據、MC12 未確認狀態分開呈現。
  - 熱狀態增加白話建議；嚴重以上提醒先停止高負載並降溫。
  - 保留複製／分享診斷報告與 System driver 安全策略。
- 新增 Cyberpunk Forge light/night 色盤。
- 觸控 ripple 改為跟隨目前資源色盤，不破壞其他 variant 的色彩語意。
- 新增 GitHub 首頁用 Cyberpunk Forge 產品總覽 SVG。

本次提交後仍需確認：
- 相關 GitHub Actions 的最終結果。
- Android 真機控制中心視覺與文字排版。
- 夜間模式、橫向畫面及小螢幕呈現。
- 是否需要額外的 UI instrumentation／screenshot tests。

## 9. 下一聊天接手提示詞

你現在接手的是 **TANK5 Native Optimizer — Android-only 專案**。使用者已明確更正：只需要手機端 TANK 5 9400e 專屬工具。不得再開發 Windows 桌面工作台、Switch Native Studio PC 版、跨平台 launcher 或 PC XCI 轉 EXE 工具。

開始前必須：
1. 讀取本文件 `docs/TANK5_CYBERPUNK_UI_SPEC.md`。
2. 讀取 `docs/CHATGPT_HANDOVER.md`。
3. 讀取 GitHub 最新 TANK5 工作分支和最新 commits；不要沿用舊 HEAD。
4. 讀取目前 README 和 Android UI 檔案，確認已提交的實作。
5. 查看 GitHub Actions 最新完整 APK workflow 結果，不能把舊 APK 當成最新。

專案：
- Repository：`https://github.com/UUPIECENO/tank5-native-optimizer`
- 唯一開發分支：`tank5/9400e-g720mc12-foundation`
- 目標：8849 TANK 5／Dimensity 9400e／Immortalis-G720（MC12 必須由 renderer/driver 證據確認）
- Android package：`dev.nxnative.android.tank5`
- 核心：Valhall Native / Peanuts Native 的原生 Android Prepare engine 與遊戲執行流程。

使用者體驗要求：
- 全程繁體中文。
- 賽博龐克 Cyberpunk Forge 風格：午夜藍黑、電光青、紫光、琥珀警示色。
- 圖文並茂；GitHub README 要有產品主視覺、功能介紹與介面規格文件連結。
- App 真實 UI 必須落地，不可只做宣傳圖或 README。
- 使用者不是工程師；你要自己分析、編輯、跑 CI、記錄和提交，不要要求重傳大型 ZIP 或手動改程式。
- 每個有意義階段都必須更新 GitHub README（適當時）、`docs/TANK5_CYBERPUNK_UI_SPEC.md`、`docs/CHATGPT_HANDOVER.md`，並新增階段工作紀錄。
- 每階段必須列出 commit SHA、修改檔、CI run、測試結果、未完成事項、下一階段和下一個完整提示詞。

品質原則：
- 不虛構真機測試、GPU 溫度、FPS、MC12 證據或遊戲相容率。
- Android System Vulkan 為預設；MaliSX2 只手動測試；PanVK 為 experimental，不能自動強制啟用。
- 使用者手動選項優先於 AutoTune。
- 不捆綁遊戲、keys、BIOS 或 firmware。
- 先確保可安裝、可回復、遊戲資料安全，再做效能調校。
- 雲端 build success 不等於真機 playable。

下一步：
1. 先查最新 commit 與目前 b4f2be17 後續提交。
2. 查看最新 Actions 是否成功建置新控制中心與 Cyberpunk palette。
3. 修正可能的編譯／排版問題，產生新完整原生 APK。
4. 進入 Stage 1：完成首次啟動和診斷卡片的人性化 UI。
5. 持續只開發 Android App。

不要向使用者詢問方向；遇到可合理決策的地方自行採取安全、可回復、可驗證的最佳方案。


---

# 10. 掌上主機體驗擴充規格（2026-12-20）

> 本節補充使用者明確要求的 XCI／NSP 手機遊玩、實體搖桿自動隱藏觸控按鍵、多國語言，以及「不想研究技術也能完成遊戲準備」的懶人流程。本節的實作狀態優先於較早章節中較概括的 roadmap。

## 10.1 產品真正要交付什麼

TANK5 Native Optimizer 是 **Android 手機端 Switch 原生遊戲執行與管理平台**，不是把 XCI／NSP 改副檔名的轉檔器。使用者在自己的 TANK 5 上選擇自己合法取得的遊戲備份，由手機端原生匯入器、Prepare engine 與遊戲執行環境處理，最後進入遊戲。

### 已由原始碼確認的遊戲資料路徑

- `dev.peanuts.importer.Native` 的原生匯入介面說明支援 **NSP／XCI／NSZ／XCZ → .nup**，使用者須自行提供金鑰；匯入過程包含 title probing、圖示等 metadata 處理。
- `dev.peanuts.build.Importer` 將原生匯入器接入 Android Prepare 流程，並將處理進度回傳給上層。
- `FirstImport` 明確處理 NSP／XCI 遊戲在 Build 時建立 `.nup` 的情境。
- `NspDirect` 提供未壓縮 NSP／XCI 的直接讀取路徑；壓縮內容或不符合 direct 條件的資料需走適當轉換路徑。
- `GameActivity` 的 direct NSP／XCI 啟動路徑會檢查使用者自己的 `prod.keys`；App 不應內附、下載或分享遊戲金鑰。
- 完整原生 Android Prepare engine 已有 GitHub Actions 成功建置紀錄；這證明雲端可建置，不等於每款遊戲已在 TANK 5 真機可玩。

### 必須清楚顯示給使用者的限制

1. 只處理使用者有權使用的遊戲備份與自行提供的金鑰；不提供遊戲 ROM、韌體、BIOS、金鑰或下載來源。
2. 不能承諾每款 Switch 遊戲均能啟動；相容性依遊戲版本、更新、DLC、profile、driver、Vulkan 實作與裝置實測而定。
3. XCI／NSP 匯入成功、Prepare 成功、進入遊戲、可操作、可存檔、長時間穩定，是不同驗收層級，必須分開顯示。
4. 大型檔案處理前要先檢查可用空間、檔案讀取權限及必要資料；不可以無聲失敗或把原檔刪除。
5. 壓縮格式、遊戲更新與 DLC 需告訴使用者目前選用的是直接讀取還是轉成 `.nup` 的處理方式，不要求新手理解內部格式。

## 10.2 功能現況總表

| 功能 | 原始碼／建置現況 | TANK 5 真機驗證 |
|---|---|---|
| NSP／XCI 匯入與原生處理 | 已有原生程式路徑 | 尚未完成 |
| NSZ／XCZ 壓縮格式處理 | 已有匯入器轉換路徑 | 尚未完成 |
| `.nup` 建立及遊戲 Prepare | 已有 Android 原生 Prepare engine 與 CI | 尚未完成 |
| 未壓縮 NSP／XCI direct path | 已有直接讀取與啟動路徑 | 尚未完成 |
| 實體 USB／Bluetooth 控制器 | 已有 Android InputDevice、按鍵／軸輸入與控制器管理 | 尚未逐款實測 |
| 虛擬控制器 | 已有畫面 Overlay、版面編輯、每款遊戲設定 | 尚未逐款實測 |
| 接入控制器後隱藏虛擬按鍵 | 本階段新增連線分配玩家時立即觸發 Auto 隱藏 | CI 與真機待驗 |
| App 多國語言 | 英文底稿及部分西班牙文資源；未完整在地化 | 未完成 |
| 遊戲內語言 | 已有獨立 GameLanguage 與遊戲支援語言判定 | 依遊戲測試 |
| 完整 zh-TW 首次使用引導 | 尚未完成 | 未完成 |
| 一鍵診斷解釋與救援 | 已有底層診斷／log／存檔工具，尚未完成新手版流程 | 未完成 |

## 10.3 實體控制器與虛擬按鍵：預設要「不擋畫面」

### 本階段已落地的行為調整

原本 Auto 模式是在控制器第一次按鍵或推動搖桿時才隱藏 Overlay。這個時機會讓使用者接上控制器後，虛擬按鍵仍暫時擋住遊戲畫面。

本階段將狀態切換提前到 **Android 偵測到支援的實體控制器，並且將它成功分配給遊戲玩家時**：

1. 控制器接入並被遊戲接受：Auto 立即隱藏虛擬按鍵與顯示／隱藏把手。
2. 遊戲仍可使用實體控制器正常輸入。
3. 最後一支已分配的實體控制器斷線：Auto 重新顯示虛擬按鍵。
4. 使用者可在遊戲設定中自行選擇 Auto／On／Off。
5. 若使用者明確啟用「Touch beside the buttons」等同時使用觸控與實體控制器的特殊方式，原有保留觸控的優先規則仍須受到尊重。

相關程式：
- `android/app/src/main/java/dev/nxnative/android/GameActivity.java`：`padConnected` 在控制器加入玩家時通知觸控 Overlay。
- `android/app/src/main/java/dev/nxnative/android/TouchControls.java`：管理 Auto／On／Off、觸控可用性、Overlay 顯示與復原。
- `android/app/src/main/java/dev/peanuts/touch/AutoHide.java`：純 Java 顯示狀態規則。
- `android/app/src/jvmtest/java/dev/peanuts/touch/AutoHideJvmTest.java`：自動隱藏與閒置喚回測試。

### 完整控制器體驗目標

- 插上 USB-C 或配對 Bluetooth 控制器後，顯示「已連線／未被遊戲識別／已分配玩家」清楚狀態。
- 第一支支援控制器接入時自動隱藏虛擬按鍵；全部控制器離線後恢復。
- 提供 Auto／永遠顯示／永遠隱藏三種模式，並允許每款遊戲獨立設定。
- 虛擬按鍵支援編輯位置、大小、透明度、間距、左右手、左右搖桿類型、震動與安全區域。
- 直向／橫向切換、長螢幕／異形螢幕、外接顯示器都要重新計算版面。
- 實體控制器接入時不得把遊戲觸控誤判為控制器輸入；斷線事件不得讓第二支仍連接的控制器造成 Overlay 重新出現。
- 提供按鍵測試頁：按下 A／B／X／Y、方向鍵、肩鍵與搖桿時，畫面即時亮起對應項目；不支援的軸要有提示。
- 遊戲中面板需能由觸控或實體控制器叫出；返回／Home 快捷鍵不可干擾遊戲原本按鍵。
- 支援放大點擊區、較大字體、降低動畫、震動可關閉與左手模式。

### 驗收條件

- 在 TANK 5 上連接至少一款 USB-C 有線與一款 Bluetooth 實體控制器。
- 遊戲畫面上原本可見的虛擬按鍵，在控制器成功分配後自動消失。
- 控制器按鍵與雙搖桿正常，遊戲觸控不誤觸，畫面不被 Overlay 遮擋。
- 拔除一支控制器但仍有另一支時，Overlay 必須維持隱藏；最後一支拔除才依 Auto 規則恢復。
- 在 Auto／On／Off 三種模式和同時觸控模式下逐一測試。
- 橫向、直向、遊戲返回、遊戲暫停及重新啟動後狀態一致。

## 10.4 多國語言：App 與遊戲語言分開

### 目前真實狀態

目前 Android 資源可確認有英文底稿 `values` 與部分西班牙文 `values-es`。尚未找到完整 `zh-TW` App UI 資源。部分主要畫面仍直接在 Java 程式中寫入英文，因此不能宣稱切換手機系統語言就會自動完整翻譯。

`GameLanguage.java` 處理的是 **Switch 遊戲執行時所收到的遊戲語言**，不是 App 設定、首頁或對話框的介面翻譯。兩者必須分離。

### App 介面語言目標

- 初始依 Android 系統語言選擇；使用者也能在 App 設定中手動鎖定語言。
- 第一優先完整支援：繁體中文（zh-TW）與英文（en）。
- 後續擴展：日文（ja）、韓文（ko）、簡體中文（zh-CN）、西班牙文（es）、法文（fr）、德文（de）、巴西葡萄牙文（pt-BR）。
- 手動選擇 App 語言不得改變遊戲內語言；遊戲語言維持獨立設定。
- App 找不到翻譯時回退英文，不顯示空白、不崩潰、不混用錯誤字串。
- 所有使用者可見文字皆需涵蓋：首頁、首次啟動、遊戲庫、檔案匯入、Prepare 進度、錯誤、權限、控制器、診斷、救援、更新、確認／取消對話框與無障礙描述。
- 日期、數字、檔案大小、溫度與百分比格式需依語言地區處理。
- 技術 log 可保留穩定英文關鍵字，但使用者畫面必須提供對應的白話解釋。

## 10.5 懶人模式與 GPT 式智慧診斷

使用者不應被迫理解 Vulkan、NCA、RomFS、ExeFS、shader cache、driver ID 或 title ID 才能玩遊戲。App 首頁要提供「簡單模式」與「專業資訊」兩層。

### 簡單模式：使用者只看五件事

1. **目前狀態**：手機已辨識、檔案完整、準備中、可遊玩、需要注意或無法執行。
2. **代表什麼**：用一句白話說明對遊戲的影響。
3. **下一步**：主要畫面只提供一個最建議的安全動作。
4. **進度**：準備階段、目前處理內容、完成百分比（只有可計算時）、耗時、取消與重試。
5. **救援**：失敗時保留原檔與存檔，提供「查看原因」「重新嘗試」「還原安全設定」。

### 一鍵遊戲流程

- 選擇「加入遊戲」→ Android 系統檔案選擇器 → 選擇自己的 XCI／NSP／NSZ／XCZ 或既有遊戲資料夾。
- 自動讀取遊戲名稱、Title ID、版本、更新／DLC 關聯；不能辨識時只問真正需要的資訊。
- 檢查金鑰是否存在、是否可讀、儲存空間是否足夠、檔案是否能開啟。
- 讓使用者知道即將「直接讀取」還是「建立手機遊戲封裝」；預設自動選擇安全可用路徑。
- 以單一主按鈕開始 Prepare；準備完成後顯示「開始遊戲」。
- 首次啟動先用安全圖形預設，不自動套用未驗證 driver 或修改使用者手動設定。

### GPT 式診斷流程

採「蒐集目前狀態 → 分類問題 → 白話解釋 → 提供一個安全步驟 → 使用者同意後執行 → 記錄結果」的方式。

- 第一階段以本機規則、已知錯誤碼、log parser 和裝置能力資料為核心，不要求付費 API。
- 未來可加選用式 AI 解釋，但不得預設上傳遊戲本體、金鑰、存檔、私人路徑或完整 log。
- 任何高風險動作（變更 driver、刪除快取、改動遊戲設定、還原存檔）必須先說明影響，並由使用者確認。
- AI 不可以聲稱遊戲相容、FPS、溫度或修復成功，除非有相應的真實量測或操作結果。
- 遇到無法自動判斷的問題，提供可分享的診斷摘要，分享前列出可能包含的個人資訊。

## 10.6 開發階段與優先順序

| 階段 | 交付目標 | 驗收標準 |
|---|---|---|
| P0 — 原生能力與安全底座 | XCI／NSP 匯入、Prepare、遊戲啟動、控制器與診斷路徑存在 | Android full-native APK CI 通過 |
| P1 — 控制器不遮擋 | 連線即 Auto 隱藏、斷線恢復、Auto／On／Off | CI、JVM 測試與 TANK5 USB／BT 真機測試 |
| P2 — 懶人匯入與首次引導 | zh-TW 加入遊戲精靈、金鑰／容量／格式檢查、Prepare 進度與錯誤說明 | 新手可不看技術文件完成合法檔案匯入 |
| P3 — App 多語言 | zh-TW／en 完整字串抽離、系統語言與手動選擇、其他語言逐步加入 | 核心頁面無混語、缺字串有 fallback |
| P4 — 遊戲與控制器真機驗證 | XCI／NSP、遊戲更新／DLC、控制器、觸控、畫面、音訊、存檔與長時間測試 | 每款遊戲有版本、driver、log 與實測結論 |
| P5 — GPT 式智慧診斷 | 本機問題分類、白話處理步驟、結果記錄與私隱控制 | 不上傳敏感內容、不擅自執行高風險修復 |

**現在不能把 P0 的原生程式存在，等同 P4 的真機遊戲已經可玩。** 每個遊戲／控制器測試均需保留版本、測試證據與失敗原因。

## 10.7 本階段程式修改

- `48ecf05e2a13739957c8042bee57522f7ef3dac1`：AutoHide 狀態 API 改為 `padConnected()`，語意明確為控制器接入並分配玩家。
- `1cfa9587995c6aa6e38c38c73b6847e3b4fd0b23`：TouchControls 改用接入事件立即隱藏。
- `8b2adfe92e50b235e6fc9dcdbac476811ee679ea`：GameActivity 在控制器成功分配給玩家時觸發 Auto 隱藏。
- `bca577d2eeceb753e694a479e9664cf83875126c`：更新 AutoHide JVM 測試語意。
- `747b080cc96dcaaf90481a75eedd9b571583ef1f`：新增掌上主機體驗流程 SVG，供 GitHub 首頁查看。

本階段修改後的完整 APK 尚待最新 Actions 結果；實體 TANK5 搖桿測試尚未執行。


## 11. 最新建置與驗收狀態（2026-12-20）

### 11.1 控制器自動隱藏修改版已完成雲端建置

- GitHub Actions： [run #21 / 50593002252](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593002252)
- Source commit：`bca577d2eeceb753e694a479e9664cf83875126c`
- Artifact ID：`17352433479`（`TANK5-Native-Optimizer-Full-APK`）
- Package：`dev.nxnative.android.tank5`；versionName：`0.1.2`
- APK SHA-256：`728afb3cf98462d871ae63d82d69588f4297029d29d38bf22cc6fa95e0135733`
- APK bytes：142,077,466（約 136 MiB）
- CI 已成功完成真實 Android Prepare engine、Gradle ARM64 APK、Prepare assets 檢查、zipalign、APK v2 signature、套件與版本核對、SHA-256 與 artifact upload。
- 16 個 ARM64 shared libraries 的所有 ELF PT_LOAD segment 均為 `0x4000`，即 16 KB 對齊。

### 11.2 驗證邊界

這代表雲端已成功產出包含控制器連線即隱藏修改的完整 debug APK。**不代表已在 8849 TANK 5 真機成功安裝或執行遊戲。** 以下仍待真機驗收：

- USB-C 有線及 Bluetooth 控制器是否都能被 Android 偵測並分配給遊戲玩家。
- Auto 模式是否在分配玩家後立即隱藏虛擬按鍵；最後一支控制器斷線後是否恢復。
- Auto／On／Off 與同時觸控模式是否都符合設定。
- XCI／NSP 匯入、Prepare、遊戲啟動、畫面、音訊、觸控、存檔及至少 10 分鐘穩定性。

### 11.3 下一階段優先工作

1. 在 TANK5 真機驗證 run #21 APK，先保存使用者資料並避免因簽章不相容而要求直接解除安裝。
2. 完成 Home 的「加入遊戲」新手引導：選檔、格式辨識、keys／空間檢查、direct 或 .nup 路徑說明、Prepare 進度、取消與重試。
3. 建立完整 zh-TW／en App UI 字串資源；App 語言與 Switch 遊戲語言分離。
4. 將狀態、下一步、錯誤解釋和救援呈現成 Cyberpunk Forge 資訊卡；不顯示虛構進度或效能數字。



## 12. XCI 單檔匯入的實際 UI 缺口與實作要求

### 12.1 底層能力與使用者入口必須分開

- dev.peanuts.importer.Native 的 JNI 介面註解列出 NSP／XCI／NSZ／XCZ → .nup，並提供 probe、writeNup、extractExefs 等原生入口。
- dev.peanuts.build.NspDirect 的 direct 路徑是建立在已準備好的 dump folder／nsp-direct.tsv manifest 上；不是一個已完成的單檔 Android 選檔頁。
- 目前 MainActivity.addGame() 對使用者呈現的是資料夾、.nup 或 NSP Box .nsp 選項；Nup.extOf() 目前只識別 .nup 與 .nsp。

**結論：** 原生層有 XCI 處理能力，但目前首頁單一 XCI 檔案匯入流程未完成。不得在 UI／README 對外宣稱使用者已可直接選一個 XCI 檔案完成匯入。

### 12.2 XCI 匯入 Wizard 必須完成的工作

1. 在「加入遊戲」新增明確的 XCI 選項，使用 Android Storage Access Framework，不要求新手先授予廣泛檔案權限。
2. 顯示檔案名稱、大小、可讀性、來源位置；檢查可用空間和暫存空間，若資訊不可取得需清楚標示。
3. 檢查使用者自己的 keys 是否可讀；App 不提供或下載 keys。
4. 根據原生能力選擇 .nup 建置或 direct extraction；向新手只顯示「建立手機遊戲資料」或「直接讀取」等白話說明，技術細節可展開。
5. 大型檔案處理需有真實階段、可計算時才顯示百分比、取消、重試與失敗原因。
6. 任何暫存／複製必須先檢查空間，使用 .part 原子完成策略，取消或失敗清除暫存但絕不刪除使用者原始 XCI。
7. 完成後加入遊戲庫，顯示下一步 Prepare／Play 狀態；相容性仍須逐款驗證。
8. 在檔案來源為雲端串流、無法 random access 或 SAF 權限無法持續時，給出具體替代方式，不可靜默失敗。

### 12.3 驗收標準

- 從首頁可直接選擇一個合法 XCI 檔案，不需改副檔名或手動解壓。
- 檢查 keys、空間與讀取權限後才開始處理。
- 能辨識檔案、產生可管理的遊戲項目，且 Prepare／啟動路徑有清楚狀態。
- 使用者取消或處理失敗時原始 XCI 保持完整；暫存資料有清理策略。
- 以 TANK5 真機實測至少一個合法 XCI；另行驗證畫面、音訊、控制器、存檔與長時間穩定性。


## 12. 加入遊戲流程第一批繁體中文實作（2026-12-20）

本階段將產品規格中的「懶人匯入」開始落到既有 Android launcher，而不是建立另一套假流程。

### 已修改的真實 UI
- 首頁沒有遊戲時的卡片：標題、檔案選擇說明、三步驟標籤及 Add game 按鈕支援繁體中文。
- 加入遊戲類型選擇：資料夾（base／updates）、.nup／.nsp 檔案，以及沒有 All files access 時的安全選項均加入繁中。
- 檔案存取權限說明與部分錯誤提示加入繁中詞條。
- I18n 仍依 Android 系統 Hant locale 選擇繁體中文；沒有更改遊戲內 GameLanguage 設定。

### 程式檔案
- android/app/src/main/java/dev/nxnative/android/I18n.java
- android/app/src/main/java/dev/nxnative/android/MainActivity.java

### 驗收界線
- 這是第一批 zh-TW 文案與流程接線，尚非全 App 完整翻譯。
- 保留既有 ACTION_OPEN_DOCUMENT／ACTION_OPEN_DOCUMENT_TREE、PickedNup、GameCopy、gamePicked 等實際流程。
- CI run #22（50593885433）已觸發，等待完整 ARM64 APK build；尚未有這次修改後的 APK。
- 需確認短字串、對話框在窄螢幕及大字體下不截斷；目前尚無真機 screenshot／instrumentation 證據。


---

## 13. NEON EDEN：AFTERLIGHT — RPG 產品規格與完成狀態

> 本節為 G0 設計基線，不代表遊戲程式已完成。實際進度以 \`docs/NEON_EDEN_PROGRESS.md\` 為準。

完整的賽博龐克世界觀、五大區域、主線、支線、NPC、房間、日夜天氣、角色進化、職業、怪物、Boss、裝備、夥伴、手機 UI、ICP 全球互通、收益與下一聊天提示詞，請看 \`docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md\`。

設計研究包含 Steam 高評價作品的多解法任務、選擇後果、探索發現、生活節奏、Boss 讀招和敘事回饋；原創任務及驗收標準見 \`docs/NEON_EDEN_STEAM_DESIGN_RESEARCH.md\`。ICP 身分、Canister、Ledger 付款、cycles 和安全模型見 \`docs/NEON_EDEN_ICP_ARCHITECTURE.md\`。

### RPG G0–G8 里程碑
| 階段 | 內容 | 狀態 |
|---|---|---|
| G0 | 世界觀、設計研究、主支線藍圖、ICP 架構、首頁圖解與提示詞 | 文件已建立 |
| G1 | 本機可玩切片：角色、地圖、怪物、戰鬥、掉落、升級、Boss、存檔 | 尚未實作 |
| G2 | 完整區域、主支線、NPC、秘密和有後果的選擇 | 尚未實作 |
| G3 | 房間、日夜、生活、夥伴、製作和進化 | 尚未實作 |
| G4 | 原創 sprite／動畫／音樂／音效及 TANK5 真機 | 尚未實作／實測 |
| G5–G6 | Internet Identity、角色同步、好友、公會、全球非同步 Boss | 尚未實作 |
| G7–G8 | ICP Ledger 測試網商城、主網安全審查及營運 | 尚未實作 |

新增文件：\`docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md\`、\`docs/NEON_EDEN_STEAM_DESIGN_RESEARCH.md\`、\`docs/NEON_EDEN_ICP_ARCHITECTURE.md\`、\`docs/NEON_EDEN_PROGRESS.md\`、\`assets/neon-eden-icp-architecture.svg\`。


---

## 14. NEON EDEN：AFTERLIGHT — 原創 2D 開放城市 RPG 最新 UI 規格（2026-12-20）

> 此節是最新遊戲介面方向，取代早期單純「角色／遊戲庫／Boss」面板化設計。設計稿 SVG 是概念示意，不是已完成 App 畫面。

### 世界入口與主 HUD
- **World Entry／城市入口：** 今日情報、正在發生的街區狀態、接案終端、人脈訊息、公寓入口、最近一次存檔。
- **City HUD／城市探索：** 生命、護盾、神經熱量、目前武器、彈藥、裝置快捷鍵、小地圖與互動提示。重要敵人預警不被特效遮住。
- **街區地圖：** 連接式地圖，顯示已探索路線、交通、捷徑、危險度、派系控制和玩家自行標記；未知地點不直接全部曝光。
- **環境互動：** 招牌、終端、電梯、門禁、店家、交通站、NPC 都使用一致的互動提示和控制器焦點。

### 委託與情報
- **Job Terminal：** 依委託來源、風險、報酬、派系影響分類；呈現已知資訊與未知風險，不把多解法任務縮成殺怪清單。
- **Evidence Board：** 收集文件、對話、監控片段、聲音線索和人物關係；提供玩家自行整理線索，而不是直接劇透答案。
- **Choice Record：** 顯示玩家過往選擇造成的街區、NPC、派系和商店變化；不公開隱藏分支答案。
- **人物檔案：** 關係、信任、立場、可用服務、已知秘密和最近互動。

### 角色構築
- 五項能力：體能、反射、技術、神經、交涉。
- 義體插槽：眼部、神經、脊椎、手臂、皮層、核心；顯示效果、能源消耗、噪訊、神經熱量和副作用。
- 武器改裝：傷害型態、射程、後座、彈藥、噪音、模組兼容性和外觀。
- 不用固定職業鎖死玩家；可做近戰、槍手、駭客、潛行和混合流派。
- 裝備比較必須顯示改裝前後的真實數值與代價，不用模糊的「戰力 + 大數字」誤導玩家。

### 公寓／工作間
- 睡眠與手動存檔、物品收納、武器／義體改裝、電台、訊息、收藏、夥伴、城市新聞與任務整理。
- 公寓會隨任務進度加入物件與回憶，成為玩家的安全空間；不是只有選單。
- ICP 連線、商城和社群入口與單人遊戲分開，離線時不影響上述功能。

### 視覺、控制與無障礙
- 深色底、青綠資訊、紫紅敘事層次、琥珀警示、紅色危險；內容分層而非滿版發光。
- 橫向大螢幕先行；觸控鍵位置／大小／透明度可調，實體控制器焦點與返回行為完整。
- 玩家接上已分配控制器時沿用 AutoHide；最後一支斷線恢復虛擬控制。
- 可調字幕大小、低閃爍、粒子密度、震動、畫面晃動和各音軌音量。
- 每張概念示意圖必須標註「設計示意，非實機截圖」。實際 UI 截圖只能來自已建置 App 的真實畫面。

### 文件入口
- [完整原創城市 RPG 設計](NEON_EDEN_CITY_RPG_DIRECTION.md)
- [RPG 可驗證進度看板](NEON_EDEN_PROGRESS.md)
- [城市 RPG 架構概念圖](../assets/neon-eden-city-rpg-direction.svg)


---

## 15. NEON EDEN：收益與商城介面規格（2026-12-20）

> 本節只定義未來 UI；尚無商城程式、ICP 付款頁或交易功能。不得用概念圖冒充已上線商店。

### City Exchange／商品展示
- 分類：角色造型、武器造型、義體外觀、公寓主題、劇情章節、原創 OST／美術集。
- 每件商品顯示預覽、完整內容、永久／限期權益（若有限期需寫清楚）、價格、付款渠道和退款政策。
- 不使用「投資」「賺錢」「升值」或「玩遊戲賺 ICP」等宣傳語。
- 付費商品只提供外觀或額外內容，不影響公平戰鬥與基本劇情。

### 商品付款確認
- 確認頁要顯示商品名稱、SKU、完整金額、貨幣／ICP 數量、收款方識別、退款方式及訂單期限。
- 使用者必須明確按下確認並由自身支付服務簽署；App 不接觸私鑰或助記詞。
- 付款渠道依 Play／Direct build 決定，不能在 Play build 內隱藏導向 ICP 外部付款。
- 成功頁只能在後端完成付款核驗及權益發放後顯示，不因前端 callback 就直接解鎖。

### Purchase Library／購買紀錄
- 顯示已購 SKU、購買日期、付款渠道、訂單狀態、交易識別和已交付權益。
- 未確認／過期／少付／退款中的訂單有清楚狀態和客服操作。
- 多裝置同步以後端權益為準；本機遊戲可以離線玩，商城／驗證不能假裝離線已成功。

### 專案營運後台（只給管理者）
- 商品 SKU、內容版本、各渠道價格、上架／下架、退款和權益修復。
- 每日／每月營收、退款、平台費、Ledger fee、cycles、匯兌和客服成本。
- 以角色權限限制營運功能，絕不可把商家私鑰、wallet seed 或助記詞放在 App。
- 每件商品與素材要有原創／授權來源記錄。

文件：
- [完整收益策略與 ICP 商業化報告](NEON_EDEN_MONETIZATION_PLAN.md)
- [收入／付款架構概念圖](../assets/neon-eden-revenue-architecture.svg)


---

## 17. 劇情職業、行商師與市場介面（2026-12-20）

### 職業與轉職
- 顯示目前身份、導師線索、導師關係、已完成的委託證據、職業試煉和下一步線索。
- 不直接跳出一鍵選職／一鍵轉職；玩家先探索找到導師，再接個人任務和試煉。
- 初階職業包含破陣者、訊網師、幽行者、界面客和行商師；之後有分支進階專精。
- 轉職 UI 要呈現招牌技能、適合玩法、限制、可混合副專長和故事後果，不以付費解鎖。

### 行商師攤位
- 依區域顯示城市攤位、郊區商隊、Boss 外圍補給艙和高階商會。
- 商品分類：治療／抗性藥劑、彈藥、工坊零件、裝備、義體耗材、情報、交通票、撤離用品。
- 店鋪 UI 顯示庫存、供應來源、運輸中貨物、地區需求、價格變化、危險費用和補給時間。
- 玩家可手動設攤、補貨、接商隊護送、鑑價、義體校準、改造、寄售；不要自動跑商賺錢。
- 快速旅行用品只前往已探索啟用的站點，Boss 區只能到外圍前哨。

### 怪物刻印卡與裝備插槽
- 每張卡顯示原創怪物圖、名稱、掉落來源、效果、插槽標籤、可交易狀態和歷史版本。
- 裝備詳情顯示插槽相容、已鑲嵌卡、套裝協同、副作用與拆卡成本。
- Boss 卡 UI 顯示公開掉落機制、保底素材進度、來源可驗證和目前是否可交易。
- 已鑲嵌卡與裝備視為一個資產組合，不能重複出售；拆卡後有交易冷卻。

### 玩家市場（第一版 mock）
- 固定價格掛單、物品來源、賣家聲譽、歷史成交、上架期限、escrow 狀態、取消和成交結果。
- 第一版只用不兌現遊戲內信用點；先不提供真實 ICP 玩家間付款。
- 真實市場功能如將來要推出，需另通過法律、平台政策、資安、爭議與稅務檢視。
- 交易前明確確認物品與價格；伺服器完成所有權原子轉移後才顯示交易成功。

### 探索操作
- 不做一鍵自動路徑、自動尋路跑任務或掛機。
- 地圖只顯示已探索路線、交通站與玩家標記；玩家必須自己觀察線索。
- 有提示層級但不直接導航；快速旅行只能去已開通的站點。


---

## 18. 六城領主戰與經濟 UI 規格（2026-12-20）

### 城市總覽
- 六城卡片：每城顯示城市特色、商業服務、公共建設等級、居民信任、治安、稅率、現任城主／剩餘任期和城市 Boss 狀態。
- 城市地圖顯示多層攻城路線、控制節點、補給線、公共交通和已探索通道。
- Boss 頁顯示招式情報、戰鬥階段、專屬刻印效果、公開掉落表版本和角色綁定保底碎片進度。

### 公會攻城控制台
- 攻城日曆、參戰名單、隊伍角色、城防情報、行商後勤、三階段目標進度。
- 戰鬥 UI 顯示核心控制分數、節點狀態、守方／攻方支援和時間；不能只顯示擊殺數。
- 結算頁記錄 match ID、參戰者、規則版本、目標貢獻和獲得的遊戲內榮譽。

### 城主財政面板
- 城主調整 NPC 商店服務稅率時顯示 2%–4% 範圍、公告倒數、影響預估與公會投票結果。
- 分開顯示城市公共基金、公會城庫、城主綁定津貼；清楚區別「稅收轉移」與「支付系統 Sink」。
- 每一筆城主稅收顯示交易類別、基價、稅額、三方分配、時間和退款沖正狀態；不顯示其他玩家隱私。
- 城市建設支出顯示消耗 CRED 及建設成果。

### 裝備與經濟資訊
- 裝備詳情顯示永久擁有、來源、取得日期、使用紀錄、刻印、改造歷史和自訂徽記。
- 不顯示耐久條，不提供修理按鈕，也不因死亡扣裝備。
- 交易前顯示稀有度、掉落來源、掉落表版本、交易狀態和保底碎片；不要宣稱市場價格保證。
- 經濟面板顯示 CRED 來源／Sink、玩家餘額分布、物價與物品生成量；新手基本補給不得被稅負或 Sink 卡死。
