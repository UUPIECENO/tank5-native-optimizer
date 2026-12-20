# 開發階段紀錄 — 2026-12-20：XCI／NSP 掌上主機體驗、控制器不遮擋與多語言規格

## 本階段目的

使用者要求把專案明確做成 8849 TANK 5 上可匯入 XCI／NSP、手機端處理並遊玩、實體搖桿不被虛擬按鍵遮擋、多國語言、操作直觀且不要求使用者研究技術的 Android App。亦要求每個階段都要把功能、細節、圖示和最新進度放在 GitHub 專案首頁。

本階段先核對實際原始碼與 CI，再做一個具體控制器體驗修正，並更新產品規格、首頁、流程圖和跨聊天交接。

## 一、核對後確認的既有原生功能

### XCI／NSP 遊戲資料流程

在本分支原始碼核對到：

- `android/app/src/main/java/dev/peanuts/importer/Native.java`：原生匯入介面註明 NSP／XCI／NSZ／XCZ → `.nup`，使用者自行提供 keys。
- `android/app/src/main/java/dev/peanuts/build/Importer.java`：將 native importer 接到 Android Build／Prepare 流程。
- `android/app/src/main/java/dev/peanuts/pack/FirstImport.java`：處理 NSP／XCI 進入 Build，Build 建立 `.nup` 的情境。
- `android/app/src/main/java/dev/peanuts/build/NspDirect.java`：支援未壓縮 NSP／XCI 的 direct path，並判斷壓縮內容是否需改走封裝流程。
- `android/app/src/main/java/dev/nxnative/android/GameActivity.java`：直接啟動 NSP／XCI 時檢查使用者自行提供的 `prod.keys`。

**正確對外說法：** 原生程式已有 XCI／NSP 等遊戲資料匯入／讀取和手機端 Prepare 路徑；不是從零開發。但目前沒有 TANK5 實體裝置上的逐款遊戲驗證，不能宣稱所有遊戲都能玩。

### 實體控制器與虛擬按鍵

核對到既有功能：

- `GameActivity` 使用 Android `InputManager`／`InputDevice` 偵測實體控制器、按鍵與搖桿軸。
- `TouchControls` 在遊戲畫面上繪製虛擬控制器，支援 Auto／On／Off。
- `TouchPage` 有版面編輯、每款遊戲版面、按鍵顯示、大小、透明度、Fit to screen、間距、offset、色彩與震動等設定。
- `AutoHide` 管理實體控制器狀態及閒置隱藏；原行為在控制器第一次實際輸入後才隱藏。

## 二、本階段實際程式修改：實體搖桿接入即隱藏

為符合「接上搖桿後虛擬搖桿不會遮擋遊戲」的直覺，將 Auto 隱藏時機提前到控制器已被 Android 偵測、並成功分配給遊戲玩家時，不必等待使用者先按下按鍵。

程式提交：

| Commit | 檔案 | 內容 |
|---|---|---|
| `48ecf05e2a13739957c8042bee57522f7ef3dac1` | `dev/peanuts/touch/AutoHide.java` | 將狀態語意明確化為 `padConnected()` |
| `1cfa9587995c6aa6e38c38c73b6847e3b4fd0b23` | `dev/nxnative/android/TouchControls.java` | Auto 隱藏規則改成控制器被分配玩家時切換 |
| `8b2adfe92e50b235e6fc9dcdbac476811ee679ea` | `dev/nxnative/android/GameActivity.java` | `padConnected` 事件立即通知觸控 Overlay 隱藏 |
| `bca577d2eeceb753e694a479e9664cf83875126c` | `AutoHideJvmTest.java` | 更新 JVM 測試語意 |

最後一支控制器離線時，原有 `controls.setGamepad(false)` 路徑仍會讓 Auto 恢復觸控按鍵。若使用者明確選擇同時使用觸控與實體控制器的特殊模式，該設定仍保留優先權。

**目前狀態：程式已提交；必須等這次程式修改後的新 Actions 完整成功，再算雲端建置通過；真機 USB-C／Bluetooth 測試仍未完成。**

## 三、多國語言現況核實

檢視 Android resource tree：

- 有 `values/strings.xml` 英文底稿。
- 有 `values-es/strings.xml` 部分西班牙文。
- 沒有完整 `zh-TW` App UI 資源；Java 內仍有大量直接寫入的英文 UI 字串。
- `GameLanguage.java` 是設定遊戲執行時的 Switch 語言，不能當成 App 介面翻譯。

本階段在產品規格明確區分 App 語言與遊戲語言，確立 zh-TW／en 優先，再擴展 ja／ko／zh-CN／es／fr／de／pt-BR。尚未聲稱多國語言完成。

## 四、產品體驗與智慧懶人操作規格

新增至 `docs/TANK5_CYBERPUNK_UI_SPEC.md` 第 10 節：

- 原生 XCI／NSP／NSZ／XCZ 支援證據與使用者金鑰限制。
- XCI／NSP → `.nup` 或 direct read → Prepare → Play 的端到端流程。
- Auto／On／Off 控制器顯示策略與不遮擋驗收條件。
- USB／Bluetooth 實體控制器測試頁和版面可用性要求。
- App 多語言和遊戲內語言分離。
- 懶人加入遊戲流程：選檔、檢查 keys／檔案／容量、進度、取消、重試與一鍵啟動。
- GPT 式智慧診斷採本機優先：收集 → 分類 → 白話解釋 → 安全建議 → 使用者同意後操作 → 記錄結果。
- P0–P5 開發階段與每階段驗收標準。

## 五、GitHub 首頁與圖示

- `747b080cc96dcaaf90481a75eedd9b571583ef1f`
  - 新增 `assets/tank5-console-experience.svg`。
  - 圖中說明 XCI／NSP 匯入、原生 Prepare、遊戲啟動、實體搖桿自動隱藏、斷線恢復、多語言與懶人操作流程。
  - 圖示分開標示程式已有、待 TANK5 真機測試及規劃開發，不把未完成功能畫成已完成。

- `c50ec7e101bee9ad4195edbd7989f4daf308ac92`
  - 更新 `docs/TANK5_CYBERPUNK_UI_SPEC.md`，加入第 10 節完整掌上主機體驗規格。

- `da8ad95b55d4e9b014a696c639b0bbd46a04c41d`
  - 重寫開發分支 `README.md`，增加功能現況總表、XCI／NSP 流程、控制器、多語言、懶人模式、CI 狀態和圖片。

- `14e6c9758814a75c06b4966e343fe25b54c98a00`
  - 更新預設 `main` 分支首頁，讓使用者進入專案就能看見掌上主機功能定位、開發狀態、圖示與文件入口。

## 六、最近一次成功的完整 APK 建置（注意版本界線）

上一輪完整原生建置：

- Workflow run #17：`50591993983`
- 成功來源 commit：`a7fe6a271af411e810de6e61d5397b3eb4bc8a8f`
- Job：`156107774865`
- 完整 ARM64 APK、原生 Prepare engine、APK 內含 Prepare engine 驗證與 artifact upload 均成功。
- Artifact ID：`17352770412`
- Artifact：`TANK5-Native-Optimizer-Full-APK`
- Artifact ZIP SHA-256：`4dd657c8ef13c72c29402b72c1d5bebdbdd41693782baef031c8d51f0d11442e`
- 到期：2027-01-19。

這個 run 是本次「控制器連線立即隱藏」修改以前的成功建置。不能把它稱作包含新 controller connection patch 的 APK。該修改後的新 Actions 必須重新查核。Artifact ZIP digest 不是 APK 本體 hash。

## 七、當前尚未完成

1. 本次 controller connect patch 的新 Actions 完整 APK build。
2. TANK5 真機 XCI／NSP 匯入與遊戲啟動驗證。
3. USB-C 和 Bluetooth 控制器連線、按鍵、雙搖桿、震動、斷線恢復實測。
4. 真正 App zh-TW 核心字串抽離及 UI 翻譯；其後才擴充多語言。
5. 首次啟動與懶人匯入 Wizard UI。
6. per-game 版本／DLC／profile 相容性與 10 分鐘以上長測。
7. GPT 式本機診斷介面，避免把未測項目說成相容。

## 八、下一階段建議順序

1. 查最新 branch HEAD 與最新 full-native Actions，確定包含 bca577d2 後的 code patch。
2. 若 build 成功，核對 APK package、簽章、Prepare assets、16 KB ELF alignment 與 APK hash；若失敗抓 job logs 修正。
3. 在 TANK5 真機測試一個合法取得的 XCI／NSP 檔案，記錄匯入方式、keys、Prepare 進度、首次啟動、畫面、音訊、觸控與存檔。
4. 接上 USB-C 與 Bluetooth 控制器測試 Auto 隱藏、最後一支斷線恢復、Auto／On／Off、觸控模式。
5. 開始 zh-TW UI 字串抽離與首次加入遊戲 Wizard，不要一次性替所有英文 UI 寫表面翻譯。
6. 每完成階段更新預設首頁、開發分支 README、UI spec、worklog 和最末端的 handover prompt。

## 九、下一個 ChatGPT 的完整接手提示詞

你接手的是 **TANK5 Native Optimizer — Android-only 掌上主機產品**。必須先讀 GitHub 最新 `README.md`、`docs/TANK5_CYBERPUNK_UI_SPEC.md`、本工作紀錄及 `docs/CHATGPT_HANDOVER.md`，再讀實際原始碼與最新 Actions。不要要求使用者重新解釋或重傳大型 ZIP。

### 專案
- Repository：`UUPIECENO/tank5-native-optimizer`
- 唯一工作分支：`tank5/9400e-g720mc12-foundation`
- 只開發 Android 手機 App；禁止 Windows／PC／桌面產品。
- 裝置：8849 TANK 5，Dimensity 9400e，Immortalis-G720；MC12 需 renderer／driver 明確證據。
- Package：`dev.nxnative.android.tank5`
- 核心：Valhall Native／Peanuts Native 原生 Android 遊戲執行與 Prepare engine。

### 產品方向
這是讓使用者在 TANK5 上選擇自己合法取得的 XCI／NSP／NSZ／XCZ 遊戲資料，於手機端匯入、Prepare、管理並執行的原生遊戲平台。原始碼已有 NSP／XCI／NSZ／XCZ → `.nup` 原生匯入路徑及未壓縮 NSP／XCI direct path；使用者自己提供 keys。這不是每款遊戲都已在 TANK5 真機可玩的承諾，必須逐款驗證。

### 實體／虛擬控制器
- 已有 Android InputManager、實體按鍵／搖桿軸、虛擬控制器 Overlay、TouchPage、每款遊戲版面及 Auto／On／Off。
- 最新控制器程式修改：
  - `48ecf05e2a13739957c8042bee57522f7ef3dac1`
  - `1cfa9587995c6aa6e38c38c73b6847e3b4fd0b23`
  - `8b2adfe92e50b235e6fc9dcdbac476811ee679ea`
  - `bca577d2eeceb753e694a479e9664cf83875126c`
- 目的：實體控制器被偵測並分配遊戲玩家後立刻隱藏虛擬按鍵；最後一支控制器斷線後恢復。使用者仍可選 On／Off，特殊同時觸控模式需保留。
- 先查這幾個 commit 之後最新 Actions；run #17 是改動前成功版，不能當成新 patch 的 build 證據。

### 多語言
- 現況只有英文底稿及部分西班牙文資源，App 完整 zh-TW 尚未完成。
- `GameLanguage.java` 是遊戲內語言，不是 App UI locale。
- 先完整 zh-TW／en，再擴充 ja／ko／zh-CN／es／fr／de／pt-BR。
- App 介面語言和遊戲語言必須分開。
- 繁中優先，保留技術 log keyword，對新手顯示白話解釋。

### 人性化／GPT 式體驗
- 新手首頁只先顯示：目前狀態、代表什麼、下一步。
- 一鍵加入：選檔 → 檢查檔案／keys／空間 → 選合適的 direct 或 .nup 路徑 → Prepare → Play。
- 顯示真實進度、目前階段、取消、重試和保留原檔。
- 本機診斷優先：收集 → 分類 → 解釋 → 提供安全建議 → 使用者同意才操作 → 記錄結果。
- 不得默默變更 driver、刪檔、清除存檔或上傳使用者資料。
- 不需要強制付費 GPT API；未來 AI 解釋可選、隱私優先。

### 視覺與品質
- Cyberpunk Forge：午夜藍黑、電光青、紫光、琥珀、珊瑚紅。
- 專案首頁已加入掌上主機流程 SVG。
- 每個階段要有詳細功能介紹、真實狀態、圖片、worklog、handover。
- 不得將程式碼存在等同真機成功；不捏造 FPS、GPU 溫度、MC12 或相容率。
- System Vulkan 預設，MaliSX2 手動測試，PanVK 不自動啟用。
- 使用者不懂程式，盡量直接讀寫 GitHub，完整處理後再回報。

### 立即任務
1. 查最新 branch HEAD。
2. 查 controller patch 後最新 full-native Actions run、job logs、artifact。
3. 若成功，下載／驗證最新 APK；若失敗，修正後重跑。
4. 真機驗證 XCI／NSP、Prepare、畫面、音訊、存檔及 USB-C／Bluetooth 控制器。
5. 完成首頁加入遊戲 Wizard 和 zh-TW 核心流程。
6. 每一階段更新預設 main README、開發分支 README、UI spec、WORKLOG 和本 handover 文件；本文件最後一節必須保留最新可直接貼入新聊天的完整提示詞。

不要重問使用者已經確定的產品範圍。自行以安全、可回復、可驗證為原則繼續工作。


## 十、本階段最後一次 CI 與交接文件核對（2026-12-20）

- Controller patch 後完整 native APK workflow #21：run `50593002252`，head SHA `bca577d2eeceb753e694a479e9664cf83875126c`。
- 查核時間：2026-12-20；run 仍為 `in_progress`。Job `156110832441` 已成功完成環境設定、checkout、Java 21、.NET 10、Android SDK/NDK、建置前置工具與 TANK5 hardware identity validation；正在執行 real Android Prepare engine。
- Gradle 完整 APK build、APK 內含真實 Prepare engine 驗證與 artifact upload 尚未完成；尚無 run #21 artifact。
- run #21 只基於 controller code patch commit `bca577d...`；後續規格／README／圖片／交接文件提交不影響已 checkout 的 run source。
- 最新開發分支 HEAD（文件更新前後）：`f2e2630502bb2f86a83b823b006bddb2aa76cf68`。
- 更新 `docs/CHATGPT_HANDOVER.md`：commit `f2e2630502bb2f86a83b823b006bddb2aa76cf68`；最後新增 G 節，包含真實能力、控制器 patch、多語言現況、CI 狀態與完整下一聊天提示詞。
- 預設 main 首頁已更新：commit `14e6c9758814a75c06b4966e343fe25b54c98a00`。
- 分支 README：`da8ad95b55d4e9b014a696c639b0bbd46a04c41d`。
- 流程圖：`747b080cc96dcaaf90481a75eedd9b571583ef1f`。
- 產品規格：`c50ec7e101bee9ad4195edbd7989f4daf308ac92`。
- Worklog 初稿：`8c8c3e2d2a568d2e90aa478d6cafc29d0a25c6bb`。

後續必須先重新查 run #21，不得把「正在建置」寫成成功。若完成 success，核對 artifact 與 APK；若失敗，保存 job logs、找到錯誤、修復並重跑。

### CI 進度再查核

Run #21 `50593002252` 再查時已通過「Build the real Android Prepare engine」；正在執行「Build full TANK 5 APK (native pack engine)」。後面的 APK engine verification 與 artifact upload 尚未執行，仍沒有新 artifact。最新 handover G10 已記錄這個進度。


---

# 追加工作紀錄 — 2026-12-20：控制器修改版完整 APK CI 成功

## CI 結果

- Workflow run #21：`50593002252`，結論 `success`。
- Source commit：`bca577d2eeceb753e694a479e9664cf83875126c`。
- Job：`156110832441`。
- 13 個主要步驟全部成功：包含硬體識別、real Android Prepare engine、Gradle APK、engine assets 驗證、zipalign、apksigner、16 KB ELF segment、package/version、SHA-256、artifact upload。
- Artifact ID：`17352433479`，artifact ZIP digest：`783067b2243d595554b1515d9e9332e95f2c1b519c068d58e7df1eef6549e98a`。

## APK 獨立檢查

- APK：`nxnative-debug.apk`，142,077,466 bytes。
- Package：`dev.nxnative.android.tank5`；versionName：`0.1.2`；ABI：`arm64-v8a`。
- APK SHA-256：`728afb3cf98462d871ae63d82d69588f4297029d29d38bf22cc6fa95e0135733`。
- 16 個 ARM64 native libraries 均存在；每個 ELF PT_LOAD alignment 均為 `0x4000`。
- `libpython3.14.so`、`libnxpack.so`、`libdmsh_xlate.so`、`libSPIRV-Tools-shared.so`、`assets/pack/python.zip`、`assets/pack/tools.zip`、`assets/pack/version.txt` 均存在。
- CI log 明確回報 APK v2 signature verified、zipalign success、package/version correct。

## 交付界線

這是包含 controller AutoHide code patch 的 debug APK。它不是正式 Release，也未完成 TANK5 真機測試。未取得裝置測試證據前，不宣稱 XCI／NSP 遊戲可玩或控制器已在 TANK5 真機成功。

## 下一步

1. 提供此 APK 給使用者安裝測試；若遇簽章錯誤先收集畫面，不要求直接清除 App 資料。
2. 真機驗證 USB-C／Bluetooth controller、Auto／On／Off、最後一支斷線恢復。
3. 測試合法 XCI／NSP 的檔案檢查、Prepare、遊戲啟動、畫面、音訊、輸入及存檔。
4. 進入首次啟動 Wizard 和完整 zh-TW／en UI 開發。


---

# 追加工作紀錄 — 2026-12-20：核實 XCI 單檔匯入 UI 缺口

檢查 MainActivity、Nup、PickedNup、GameCopy、NspDirect 與原生 Native importer 後，確認底層與前端入口存在差距：

- dev.peanuts.importer.Native 的 JNI 介面註明 NSP／XCI／NSZ／XCZ → .nup，並提供 probe、writeNup、extractExefs。
- NspDirect 描述的是 direct NSP／XCI dump folder，透過 nsp-direct.tsv manifest 讓 host 讀取原始內容。
- 目前 MainActivity.addGame() 的使用者選項是 dump folder 或 .nup／NSP Box .nsp；Nup.extOf() 只辨識 .nup／.nsp。
- 因此單一 XCI 檔案從手機首頁選取、檢查、匯入、Prepare 的完整 UI 流程尚未完成。這是產品真實缺口，必須補，不得用「原生 API 已支援」掩蓋。

下一階段要實作 XCI SAF file picker、keys／可用空間／random-access 檢查、原生匯入或 direct extraction、真實進度／取消／重試與暫存回收；任何失敗都保留原始檔。


---

## 新階段：TANK5 加入遊戲流程第一批繁體中文（2026-12-20）

### 程式修改
- Commit 2519b587590cfbd532774355427dc2a60540003b：I18n.java 新增繁體中文詞條，涵蓋新增遊戲、選擇資料夾／.nup／.nsp、檔案權限說明、步驟標籤及錯誤對話框詞條。
- Commit 1a31dcf04648fe9c4e2574aaac2420df4d3ebe5d：MainActivity.java 的首頁空遊戲卡及加入遊戲類型選擇改用 I18n.t()，同時保留原生系統檔案選擇器、GameCopy、gamePicked、Prepare 和既有安全檢查。
- 沒有重寫 launcher，沒有更改匯入核心或檔案存取權限模型。
- 本次屬於第一批流程在地化，不代表整個 App 已完成繁體中文。

### CI
- 完整原生 APK run #22：50593885433。
- 同 commit 的硬體驗證 workflow：50593885415。
- 建立時 run #22 queued、validation pending；尚未產生新版 APK artifact。
- 等待 CI 完成後，需檢查完整 build、APK signature、zipalign、16 KB ELF alignment、Prepare assets 和 hash。

### 尚未完成
- 加入遊戲之後的檔案分析、keys／儲存空間檢查與 Prepare 卡片仍需更完整的繁中引導。
- 其餘 Home、Settings、Game Settings、控制器、Vulkan、Recovery、Update 仍有英文硬編碼字串。
- 完整 zh-TW／en locale 選擇器與全 App 翻譯尚未完成。
- 真機 XCI／NSP 與控制器測試尚未完成。


### CI 狀態修正（2026-12-20，後續查核）

- 原 run #22（50593885433）因連續 push concurrency 被取消，不能視為成功或失敗的程式測試。
- run #23（50593888676）已透過 rerun workflow job 重新啟動。
- 最新查核：TANK5 hardware identity validation success；正在建置真實 Android Prepare engine；完整 APK build、APK 靜態驗證及 Artifact upload 尚未完成。
- 單一 XCI 首頁選檔匯入仍是缺口。JNI 匯入器與 LibraryScanner 有 XCI 原生能力，但 MainActivity Add game UI 尚未整合。
- 現有 .nsp picker 使用 Nup／Nsp reader，主要接受 NSP Box plaintext NSP；不能宣稱任意加密 NSP 都能從該入口直接匯入。
- 最新交接已追加 H9／H10，包含 XCI SAF Wizard 的端到端任務與下一聊天完整提示詞。


---

# NEON EDEN：AFTERLIGHT — RPG／ICP 新產品階段（2026-12-20）

## 本階段已建立文件
- \`docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md\`：完整 RPG 企劃與跨聊天主提示詞。
- \`docs/NEON_EDEN_STEAM_DESIGN_RESEARCH.md\`：Steam 高評價作品設計研究和原創任務藍圖。
- \`docs/NEON_EDEN_ICP_ARCHITECTURE.md\`：ICP 身分、Canister、全球世界、Ledger 付款、cycles 和收益。
- \`docs/NEON_EDEN_PROGRESS.md\`：實際完成／未完成看板與 G1 驗收。
- \`assets/neon-eden-icp-architecture.svg\`：Android App／RPG／ICP／Ledger／cycles 架構圖。
- README、UI spec 和 handover 加入入口與完整交接。

## 設計決策
- 2D 俯視 3/4 角度賽博龐克動作 RPG，橫向手機優先。
- 主線多章節和多結局方向；支線多解法、有 NPC／街區可見後果，拒絕重複殺怪清單。
- 生活系統：房間、NPC 作息／關係、城市日夜／天氣／交通／事件、夥伴和製作。
- 參考 Steam 高評價作品的設計優點，不複製原作素材。
- 先離線可玩，再接 ICP 非同步全球共用世界；不把即時戰鬥每幀送上鏈。
- 收入先做外觀、基地、夥伴、季票和章節；不賣戰力、不抽賭博箱、不承諾空投或收益。
- 收款識別資料不進公開文件或 APK。

## 狀態邊界
- G0 企劃／研究／架構／提示詞／圖解：文件已建立。
- G1 可玩 RPG 角色、地圖、怪物、戰鬥、Boss、存檔：尚未實作。
- 正式 sprite／動畫／音樂／音效成品：尚未實作。
- ICP Canister、Internet Identity、好友／公會／世界 Boss：尚未實作。
- ICP Ledger 商城與收益：尚未實作，沒有 ICP 收入紀錄。
- TANK5 真機 RPG 測試：尚未執行。
- 既有 TANK5 原生 APK run #23（50593888676）成功，artifact ID 17353201880，ZIP digest \`sha256:99bc08ab27bdcd1c9ecc05994805dcfdeecc25748cd06c109fe53d07ca04bce9\`；這不是 RPG／ICP 驗收證據。

## 下一階段 G1
先讀 \`AGENTS.md\`、\`PEANUTS.md\` 和現有 Android 結構；新增獨立 NeonEden 模組，不更動 Switch 核心流程。實作角色移動、tilemap、camera、碰撞、一種怪物 AI、攻擊／閃避／技能、HP、掉落、EXP、升級、一個三招式 Boss、繁中 HUD、本機原子存檔、觸控和實體控制器。加 JVM／instrumentation 測試並執行完整 ARM64 CI；TANK5 真機測試另列。首頁、UI spec、worklog、handover 和圖解同步更新。
