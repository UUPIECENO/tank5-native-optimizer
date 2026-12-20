# NEON EDEN：生活技能與實用工具箱

更新日期：2026-12-20

## 1. 產品核心定位

**NEON EDEN：AFTERLIGHT 是整個產品的主體。** 玩家首先看到的是城市、角色、冒險、任務、生活、成長和社交。TANK 5 的 Switch 遊戲匯入／原生 Prepare／啟動、控制器設定、設備診斷、儲存管理等功能是「生活技能」中的實用服務，不是另一個與遊戲競爭首頁位置的主產品。

工具箱必須能持續擴充：未來新增實用工具，只增加一個獨立工具模組與目錄項目，不需要重做遊戲主選單，也不讓工具入口蓋過城市探索。

## 2. 使用者看到的導覽方式

### App 首頁
1. **NEON EDEN：開始冒險**：第一個、最醒目的主要入口。
2. **生活技能・實用工具**：次要區域，放置可選工具。
3. Switch 遊戲庫與匯入／Prepare 工作流程收在生活技能分類下。
4. 工具不可在遊戲外觀上搶過主遊戲；不把 Switch 遊戲庫當成首屏主角。

### 遊戲內選單
- Start／Menu →「生活技能」→「Switch 遊戲工具箱」。
- 生活技能內保留遊戲本身的手動生活玩法與 24 小時委託；工具箱是其中一個可選服務。
- 選擇 Switch 工具箱時，回到 TANK5 原生工具頁並定位到生活技能工具區；使用者可處理遊戲資料，完成後再返回 NEON EDEN。
- B／返回只退回上一層；工具入口不應變成遊戲首頁或強制流程。

## 3. XCI／NSP 工具的正確名稱與能力界線

建議顯示名稱：**Switch 遊戲匯入、原生準備與啟動工具**。

不應稱為「把 XCI 轉成獨立 Android APK」。目前原生架構是將使用者自己合法取得的 Switch 遊戲備份匯入／整理成主機 App 使用的內部遊戲封裝或走 direct path，再由 TANK5 原生執行環境進行 Prepare 與啟動；不是每個遊戲都編譯成一個可獨立安裝、可脫離主程式執行的 Android APK。

已核對的程式現況：
- `android/app/src/main/java/dev/peanuts/importer/Native.java`：原生介面列有 NSP／XCI／NSZ／XCZ 匯入、probe、writeNup、extractExefs 路徑。
- `android/app/src/main/java/dev/peanuts/pack/FirstImport.java`：存在 NSP／XCI Build 產生內部 `.nup` 的路徑。
- `android/app/src/main/java/dev/peanuts/build/NspDirect.java`：有未壓縮 NSP／XCI direct read／launch 路徑。
- `android/app/src/main/java/dev/nxnative/android/MainActivity.java`：首頁既有選檔 UI 可處理遊戲資料夾、`.nup` 與 NSP Box `.nsp`；目前單一 XCI 檔案從首頁直接選取並完成匯入的 UI 流程仍未補齊。
- 因此介面必須說明：單一 XCI 選檔功能仍待補齊；不能宣稱所有 XCI／NSP 都已能匯入或所有遊戲都已經可玩。
- 只處理使用者自己合法取得的遊戲備份與自行提供的必要金鑰。App 不附帶遊戲檔、keys、firmware 或 BIOS。

## 4. 生活技能工具目錄（可延伸）

每個工具以獨立項目登記，並至少包含：
- 名稱、圖示、所屬分類、白話說明。
- 開啟入口與回到遊戲的方式。
- 能力狀態：已實作／部分支援／規劃中／暫停。
- 權限、需要的資料、輸出結果。
- 是否會改動檔案、是否可取消、如何保留原始資料與還原。
- 最近一次 Emulator／TANK5 真機驗證版本和結果。
- 工具不可擅自修改遊戲存檔、Local CRED／World 資產或鏈上資料。

### 現有工具
| 分類 | 工具 | 現況 |
|---|---|---|
| Switch 遊戲服務 | 遊戲庫、已支援格式匯入、Prepare、遊戲管理與啟動 | 原生架構有程式；單一 XCI 選檔 UI 尚缺；逐款遊戲真機驗證未完成 |
| 控制器服務 | 控制器設定、按鍵配置與虛擬控制 | 已有既有 Settings／Controllers 頁面；NEON EDEN 真機 Auto-hide 尚待驗收 |
| 設備診斷 | TANK5 專用控制中心（9400e／G720、Vulkan 等） | 已有既有 Activity；需逐項設備驗收 |
| 檔案管理 | 儲存空間管理、清理工具產生的暫存／舊檔 | 已有既有 StorageUi；必須保護遊戲存檔 |

### 未來可擴充的工具（目前不是已完成功能）
- 裝置健康與溫度／效能觀察。
- 截圖、錄影與遊戲素材整理。
- 存檔備份檢查與安全匯出。
- 控制器配置檔與快速測試。
- 多語言文字／檔案輔助工具。
- 使用者之後指定的其他實用工具。

未完成項目只能標示「規劃中」，不能做成可點擊卻沒有功能的假按鈕。

## 5. 目前已寫入的介面程式

- `MainActivity.buildHome()`：NEON EDEN 主遊戲卡片優先；生活技能／實用工具區放置 Switch 工具庫、控制器、TANK5 診斷與儲存管理；Switch 遊戲庫放在次要工具分類。
- `MainActivity.onNewIntent()`：接收 `open_life_tools`，將使用者帶回首頁並捲動至 Switch 工具區。
- `NeonEdenCanvas`：Start／Menu 開啟「生活與城市」；「生活技能」內列出 24 小時工作委託、Switch 遊戲工具箱與返回上層。
- `NeonEdenCanvas.openPracticalTools()`：把 `open_life_tools` 導回 TANK5 工具區，並結束遊戲 Activity；遊戲本機進度仍由 Activity pause/dispose 儲存。

## 6. 驗收條件

1. 開啟 App 第一眼明顯是 NEON EDEN，而不是 Switch 工具庫。
2. 玩家可在遊戲內用手把 Start／Menu 或觸控選單進入「生活技能 → Switch 遊戲工具箱」。
3. 返回後能定位到生活技能的 Switch 遊戲工具區。
4. 舊有 Add Game、遊戲卡片、Prepare、遊戲設定與啟動路徑不得被破壞。
5. 明確說明內部 `.nup`／direct Prepare 與標準 Android APK 的差別。
6. 單一 XCI UI、實際 XCI／NSP 逐款相容性與 TANK5 真機測試須獨立追蹤，不得以編譯成功代替。
7. 新工具以可擴充目錄加入，主遊戲的操作、存檔與美術不受工具模組影響。

## 7. 下一階段

1. 跑最新 Android Full Native 與 validation CI，修正任何編譯／測試問題。
2. 在 Emulator 檢查首頁主遊戲優先、Start／Menu 生活技能、工具返回與原有遊戲庫流程。
3. 補齊單一 XCI 選檔 UI 與安全檢查；未完成前介面保持清楚標示。
4. 回到首要任務：依使用者提供的高細節 2D 像素城市參考圖，先完成正式玩家角色和一個完整雨港街區。工具箱不能取代遊戲美術與內容工作。
