# NEON EDEN：實際遊戲畫面與截圖證據紀錄

> 更新：2026-12-20  
> 這份紀錄只接受由實際 Android App 執行後擷取的畫面。概念 SVG、生成圖片、UI 設計稿不得標成實機遊戲截圖。

## 目前狀態

**目前沒有 NEON EDEN RPG 實機遊戲截圖。** 原因是 G1 Android 原生遊戲 Activity／Renderer、可玩場景和戰鬥尚未實作，現在的圖檔是設計／架構示意，不是玩家正在操作的畫面。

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
- NeonEdenCanvas 有 Canvas 雨港場景、手動移動、兩位 NPC、終端互動、簡易任務線索和巡邏機械攻擊。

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
