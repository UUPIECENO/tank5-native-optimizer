# NEON EDEN：實際遊戲畫面與截圖證據紀錄

> 更新：2026-12-20  
> 這份紀錄只接受由實際 Android App 執行後擷取的畫面。概念 SVG、生成圖片、UI 設計稿不得標成實機遊戲截圖。

## 目前狀態

**目前沒有 NEON EDEN RPG 的實際 App 執行截圖（PNG）或 TANK5 真機截圖。** 但原始碼已存在 G1-a 獨立 NeonEdenActivity／NeonEdenCanvas 雨港互動原型，並包含三位 NPC、有限庫存補給商店、診所補給支線；對應 Full Native APK run #30 已成功建置。缺的是實際啟動 App 後的 screenshot capture artifact 和 TANK5 真機驗收，不是 Activity／Renderer 尚未實作。

| 內容 | 圖片狀態 | 說明 |
|---|---|---|
| 世界入口／城市 HUD | 尚無實機圖 | 需要 G1 入口與 HUD 完成後擷取 |
| 雨港下層地圖 | 尚無實機圖 | 需要可移動、碰撞、鏡頭和場景互動 |
| NPC 對話／任務選擇 | 尚無實機圖 | 需要 NPC 與任務系統 |
| 轉職試煉／職業 UI | 尚無實機圖 | 需要導師任務與轉職實作 |
| 行商師攤位／補給艙 | 尚無實機圖 | 需要商品庫存、商店和區域互動 |
| 怪物刻印卡／裝備插槽 | 尚無實機圖 | 需要物品資料與裝備 UI |
| Boss 戰／技能特效 | 尚無實機圖 | 需要戰鬥與敵人 AI |
| 玩家市場／交易紀錄 | 尚無實機圖 | 先有 mock market，再做 UI |
| ICP 自願支持資訊頁 | 尚無實機圖 | 收款地址驗證前不可公開真正地址 |

## 每張實機截圖的標準

每張圖至少記錄：
- Git commit SHA 和 APK version。
- Android 裝置型號；標明真機或 emulator。
- 測試日期、螢幕方向和解析度。
- 測試路徑（例如：啟動 → 雨港下層 → 與 NPC 對話）。
- 畫面對應功能與已知問題。
- 原始 PNG／影片位置及 SHA-256。
- 若為 emulator 截圖，不能寫成 TANK5 真機截圖。

## 自動化截圖流程要求

G1 加入可重現的 Android UI／instrumentation 測試，讓 CI 可啟動 App 並將 screenshot PNG 作為 Actions artifact。真機測試另由 TANK5 裝置擷取，不能拿 emulator 圖代替。

建議 CI artifact：
- `neon-eden-ui-screenshots`
- `neon-eden-instrumentation-results`
- `tank5-device-screenshots`（只接受真機測試）

首頁畫面區塊必須逐張標明「實機」或「模擬器」以及對應 commit。未完成時顯示「目前尚無實機截圖」，不放假畫面。

## 概念圖索引

概念圖可以用於規劃與視覺方向，但一定標明非遊戲畫面：
- `assets/neon-eden-city-rpg-direction.svg`：玩法架構示意圖。
- `assets/neon-eden-revenue-architecture.svg`：自願支持／付款渠道示意圖。
- `assets/neon-eden-progress-dashboard.svg`：目前進度資訊圖。


---

## 六城與經濟系統的畫面證據（2026-12-20）

以下均尚無實機圖，因為相關 UI／功能尚未實作：
- 六城總覽、城市 Boss、攻城地圖與三階段攻城 HUD。
- 城主財政面板、NPC 商店稅率調整、城市基金／公會城庫／城主津貼。
- CRED 來源／消耗圖表、稀有物品供給、掉落表版本和 Boss 保底進度。
- 裝備永久擁有的紀錄頁（來源、徽記、改造歷史、刻印），且 UI 不應出現耐久條或修理按鈕。
- 城主與公會稅收相關畫面均為遊戲內不可兌現 CRED，不應顯示 ICP 錢包連結。


## 六城攻城與經濟設計圖

- `assets/neon-eden-six-city-siege-economy.svg`：六座城市、Boss、攻城、城主稅收與經濟平衡示意圖。
- 圖片性質：**設計資訊圖，不是遊戲截圖，不代表相關系統已上線。**
- 城市地圖、Boss 畫面、攻城 HUD、城主稅收 UI、經濟儀表板的實機截圖仍待 G1 之後逐步實作。


---

## G1-a 原型程式已存在，但截圖證據仍空白（2026-12-20）

重新盤點已確認：
- MainActivity 有 NEON EDEN 入口。
- NeonEdenActivity 會建立 NeonEdenCanvas。
- NeonEdenCanvas 目前最新 source 有 Canvas 雨港場景、手動移動、三位 NPC（霧雀／季衡／黎醫師）、終端互動、季衡有限庫存補給攤、黎醫師診所補給支線、簡易巡邏機械攻擊和本機 CRED／庫存保存。

**但尚無實際 App 執行後保存的 NEON EDEN screenshot PNG。** 現有進度 SVG 是資訊圖，不是遊戲畫面；Canvas 程式畫出的佔位背景也不應被截圖規範當成最終遊戲美術。

下一步：
1. 完成 latest source 的成功 Android ARM64 APK build。
2. 加 instrumentation/UI test 啟動 NEON EDEN 並等待首幀穩定。
3. 使用 emulator 擷取至少一張真實 PNG；Actions artifact 保存 PNG、logcat、test result。
4. 記錄 commit、APK version、emulator 型號／Android API、解析度、測試流程、SHA-256。
5. TANK5 真機另行擷取和驗收，不把 emulator 影像標成真機。

目前狀態：**source prototype exists / new APK artifact pending / emulator screenshot pending / TANK5 screenshot pending**。


---

## 六城轉蛋／衣櫃／臨界強化畫面證據（2026-12-20）

尚未有實機畫面。下一階段應截取：
- 雨港「潮汐衣櫃」轉蛋機入口、完整獎品池與機率明細。
- 單抽結果、城市織影券、保底計數與抽獎收據。
- 裝備「登錄外觀」流程；需證明登錄前後原始裝備仍留在背包。
- 衣櫃套用外觀後角色外形改變，但原裝備數值不變。
- +1–+5 安全強化、+6–+8 風險強化、+9 臨界強化警告與二次確認。
- 臨界成功後的薄型發光膜，以及爆裂後已登錄外觀仍在衣櫃的驗收。

**目前以上均未實作、沒有 screenshot artifact，不能使用概念圖宣稱已完成。**


---


## 城市轉蛋的貨幣來源更正（2026-12-20）：純遊戲幣，不是付費項目

六城轉蛋只消耗玩家透過正常遊戲取得的 CRED。CRED 不出售、不用 ICP／現金購買，也不可以透過付費會員、付費通行證、付費禮包、商品贈券或任何間接付費方式取得。不得出售單抽、十連抽、轉蛋券或提高抽率的付費服務。轉蛋只抽外觀，不給戰力；城主分成是不可兌現的遊戲內 CRED。

本專案仍自願公開獎池、機率、保底、重複品兌換和抽取紀錄，作為公平承諾。數位發展部官方處理注意事項明列非付費取得的機會型商品得不揭露該項機率；本專案選擇自願揭露。參考：
- https://law.moda.gov.tw/LawContent.aspx?id=GL000018
- https://www.gamerating.org.tw/Message/MessageView?GroupName=%E6%94%BF%E4%BB%A4%E5%AE%A3%E5%B0%8E&itemid=2530&mid=6&page=0

若未來新增任何直接／間接付費取得 CRED、抽數或抽券的路徑，必須先重新進行法規與平台政策審查。


---

## 最新成功建置與截圖狀態（2026-12-20）

- Full-native APK run #30 成功：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048
- Source commit：`e4be15319f1fb57324ef553c017efd9380914de2`
- Artifact ID：`17355757397`
- APK SHA-256：`ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da`
- Package／version：`dev.nxnative.android.tank5`／`0.1.2`
- APK v2 signature、16 KB zipalign、16 個 ARM64 ELF PT_LOAD alignment 和真實 Prepare assets 驗證全部通過。
- 商店與診所支線程式包含在該 source commit。
- **沒有 emulator screenshot artifact，沒有 TANK5 真機截圖**；目前僅證明 APK build／靜態 package validation 成功。
- 六城轉蛋、外觀衣櫃、強化與發光薄膜未在這個 APK 實作。


---

## 最新源碼／APK 狀態（2026-12-20）

G1-a source 已新增三位 NPC、季衡有限庫存補給攤、黎醫師診所補給支線和 CRED／物資存檔。對應 full-native APK workflow run #30 成功（source commit e4be15319f1fb57324ef553c017efd9380914de2），但目前**尚無真正 App 執行 screenshot PNG artifact**，也沒有 TANK5 真機截圖。下一步用 run #30 Debug APK 在 emulator instrumentation 和 TANK5 真機擷取畫面，並清楚區分兩種裝置。


---

## H19 當前截圖證據狀態（2026-12-20）

- 最新 prototype source：e4be15319f1fb57324ef553c017efd9380914de2。
- 最新完整 native APK run #30：50600319048，成功；artifact 17355757397。
- APK 已完成 CI 封裝與靜態驗證；但尚無 Android emulator 執行截圖 PNG，也沒有 TANK5 真機 screenshot。
- G1-a 畫面內容已有三 NPC、補給商店、診所支線、CRED／物品 HUD；下一步用真實 APK 由 UI/instrumentation test 擷取。
- 本檔早期兩位 NPC 描述為 source 早期快照；最新以 H19／Engineering Audit 為準。


## 經濟內容截圖的界線

目前六城轉蛋和裝備強化仍是規格，尚無實機畫面。未來畫面必須顯示只使用正常遊玩取得的 CRED，不得出現購買 CRED／抽數／強化／保護符、現金或 ICP 充值入口。城主分成畫面只能顯示不可兌現的遊戲內 CRED。
