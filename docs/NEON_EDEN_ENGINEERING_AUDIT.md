# NEON EDEN G1 原生原型工程盤點

> 查核日期：2026-12-20  
> Git 分支：tank5/9400e-g720mc12-foundation  
> 查核基準 HEAD：29ff3d6a886df7c3f042031ef7ae9a145dd61d94  
> 本文件是原始碼盤點，不是裝置驗收報告。未經 CI／真機驗證的項目不得標成通過。

## 1. 重要結論

**G1-a 的第一版原生互動原型已存在於 Android 原始碼。** 之前一些舊交接把 RPG 寫成「只有企劃、完全沒有 Activity／Renderer」，這個描述已過時，必須由本文件與 H16 取代。

已查到以下實際程式：
- MainActivity.buildHome() 內有 NEON EDEN 入口卡片。
- AndroidManifest.xml 已註冊獨立 NeonEdenActivity，橫向、獨立生命週期。
- NeonEdenActivity.java 以獨立 NeonEdenCanvas 作為遊戲畫面；不重用 Switch GameActivity。
- NeonEdenCanvas.java 已有雨港下層 Canvas 場景、角色手動移動、簡易碰撞、兩位固定 NPC、資料終端、巡邏機械、互動、攻擊和本機 SharedPreferences 存檔。
- 已有觸控虛擬搖桿、右側互動／攻擊按鈕、D-pad／鍵盤和 joystick axis 的基本輸入路徑。
- 原型美術仍是 Android Canvas 畫出的向量佔位形狀；不是正式 sprite／骨架動畫／最終美術。

## 2. 程式檔案與已實作範圍

| 檔案 | 實際存在的功能 | 限制 |
|---|---|---|
| MainActivity.java | TANK5 Home 有「進入 NEON EDEN」入口，由 AppBrand.isTank5() 控制顯示 | 入口不是遊戲完成證明 |
| AndroidManifest.xml | 註冊 NeonEdenActivity，exported=false、landscape | 尚未用 UI test 驗證全部生命週期 |
| NeonEdenActivity.java | 全螢幕 Activity、保持螢幕喚醒、pause/resume/dispose、按鍵派送 | 尚無完整返回選單／遊戲設定頁 |
| NeonEdenCanvas.java | Canvas renderer、雨港場景、鏡頭跟隨、移動、碰撞邊界、NPC／終端互動、簡易攻擊、HUD、本機存檔 | 佔位美術、簡化碰撞、無完整任務／背包／敵人 AI／正式音訊 |

### 2.1 場景與操控

- 世界虛擬尺寸：4200 × 1800。
- 玩家初始位置約 (260, 1050)，以畫面左下手動虛擬搖桿移動。
- 角色速度目前固定 285 world units/s。
- 相機跟隨玩家，雨景在畫面空間移動，遠景有視差位移。
- 目前只使用簡單可走街帶和三個矩形建築碰撞／阻擋區，不是完整 tile map 或導航網格。
- 支援 D-pad／WASD、A／Enter 互動、B／Space 攻擊，以及 SOURCE_JOYSTICK 的 X/Y axis。
- 觸控提供互動與攻擊按鈕；沒有自動尋路。這符合玩家自己探索的方向。

### 2.2 NPC 與主線線索

- 「霧雀」：玩家靠近後可對話；將 questStage 從 0 推進到 1。
- 「季衡」：目前以對話文字介紹補給攤、藥劑、彈藥、交通票和商隊委託；商店庫存／買賣尚未接入。
- 資料終端：取得線索後能將 questStage 推進到 2。
- HUD 會顯示「尋找街角的情報跑者／調查資料終端／追查失訊訊號源」三個階段提示。

仍缺少：第三位完整 NPC、NPC 日程、對話樹、任務目標物、選擇分支、多結局、街區後果和真正可完成的 15–25 分鐘任務。

### 2.3 戰鬥與存檔

- 場上目前是一台「巡邏機械」原型敵人。
- 玩家在 240 world units 內按攻擊，敵方結構值每次下降 34；三次左右命中可擊敗。
- 目前敵人不會主動追擊、攻擊、躲避、召喚或進入 Boss 階段；因此它不是 Boss 戰。
- 擊敗時顯示「損壞的感測模組」原型掉落文字；目前沒有真正物品資料、背包庫存、唯一 asset ID 或市場權益。
- SharedPreferences 儲存 save version、玩家 X/Y、questStage、droneHealth；不是完整角色／背包／任務／世界狀態存檔。

## 3. 程式來源提交證據

以下是 GitHub 路徑歷史中查到的相關 source commits：
- 482167e4447f7f7012e8cb856584b1230cf30f65 — 新增獨立 NEON EDEN Android Activity 入口。
- a516493ecc52c6536b90bfb28a3b04753fd8da58 — Activity 恢復螢幕常亮旗標。
- 9dd5fd112ec28f2269d21bf7a2355bd01e83a0d0 — 新增第一版互動 2D Rainport Canvas 原型。
- f2eb0f9a9046a3e003038906b16cf8efbae30917 — 修正多點觸控 pointer 座標。

本次最新盤點基準 branch HEAD：29ff3d6a886df7c3f042031ef7ae9a145dd61d94。

## 4. 已完成與未完成分界

### 已有程式碼（尚未等於通過測試）
- TANK5 Home 入口。
- 獨立 Android Activity／Canvas view。
- 基礎 2D 霓虹雨港畫面與相機移動。
- 手動觸控移動、D-pad／鍵盤／搖桿軸輸入。
- 兩位 NPC、資料終端的近距離互動。
- 單一簡化敵人的攻擊與血量。
- 玩家位置、簡化任務階段和敵方血量本機保存。

### 尚未實作
- 完整 15–25 分鐘任務／第三位 NPC／主線／支線／多解法。
- 角色動畫、sprite sheet、骨架動畫、正式背景圖和特效。
- 武器切換、射擊、彈藥、掩體、潛行、駭入和真正敵方 AI。
- 機制型 Boss、Boss 專屬刻印卡、掉落表與保底。
- 背包、裝備、永久裝備收藏、怪物卡鑲嵌／拆卡。
- 劇情職業導師與轉職試煉、行商師商店／商隊／區域補給。
- 六座城市、公會、攻城、城主治理、CRED 經濟與 mock 市場。
- 原創音樂、環境音、攻擊／互動／UI 音效。
- 完整本機存檔／匯入匯出／多版本 migration。
- ICP 身份、全球同步、X 創作者支持頁面和收款地址驗證。
- Instrumentation screenshot test、CI screenshot artifact、TANK5 真機驗收。

## 5. CI 狀態（本次查核時間）

- 舊 run #23（50593888676）成功 artifact 17353201880，但 source commit 早於這批 NeonEdenCanvas 原型，不能拿來證明原型已被建置。
- 最新與原型相關的完整 APK workflow run #25（50599797851）被取消，沒有新 artifact。
- 最新硬體／UI validation run #159（50599893340）查核時仍在 Build Android debug APK (UI and launcher integration) 步驟執行；需以後續 Actions 結果為準。
- 沒有本次原型的成功 APK artifact 證據；沒有 TANK5 真機啟動證據；沒有真正遊戲截圖。

## 6. G1 下一個實際工程任務

1. 先讓目前原型在最新完整 ARM64 APK workflow 成功建置，保存 APK hash、package、version、16 KB 驗證結果。
2. 加入 Android instrumentation／UI test，能啟動 NEON EDEN、操作至少一次移動／互動、保存畫面 screenshot PNG，並把 PNG 以 Actions artifact 上傳。Emulator 截圖只能標模擬器。
3. 修正主線第三階段目前沒有完成互動的問題；加入第三位 NPC、任務狀態模型和明確完成條件。
4. 將地圖／碰撞從硬編碼矩形提升成資料化區塊；加正式碰撞半徑、障礙回退、室內外入口。
5. 增加玩家狀態、背包、真正的素材掉落、任務收據和可測試存檔 schema；離線掉落不得直接變成可交易全球物品。
6. 加至少一個會有預警／追擊／攻擊／反制的敵人 AI，再設計真正 Boss，而不是把 HP 多的敵人叫 Boss。
7. 之後才擴展正式 sprite／動畫／音訊、美術、職業、行商、怪物卡、六城戰爭與 ICP。

## 7. 下一聊天提示

先讀本文件、docs/NEXT_CHAT_PROMPT.md 和 H16 最新交接。不要重寫已存在的 NeonEdenActivity／NeonEdenCanvas 入口；沿用並改善現有 prototype。第一優先是成功建置目前 source、加 emulator screenshot test 和把雨港下層第一個任務做完整。不要拿 run #23 的舊 artifact 當成包含原型的 build；要用新 source 成功 run 的 artifact。不要宣稱真機測試，除非有 TANK5 的實際測試證據。


---

## 8. 2026-12-20 新增設計決策：六城轉蛋、衣櫃與臨界強化

完整設計見 `docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md`。

此為設計層新增，並非目前 NeonEdenCanvas 已具備的功能。現有 G1 原型只有季衡補給商店、CRED、有限存貨、醫療支線、彈藥和本機保存；尚沒有轉蛋、衣櫃、強化或城主分成。

新規格：
- 六城各自有主題轉蛋機，只抽外觀；公布獎池、機率、保底、重複品兌換券。
- 城主初始分成模型為城市基金 40%、公會城庫 25%、城主綁定津貼 20%、系統移除 15%；不可兌現。
- 取得的裝備可登錄永久衣櫃，不消耗原裝備。
- +9 以上高階強化可能爆裂單件裝備；已登錄外觀保留；+9 成功有薄型發光膜。
- 不設日常耐久、修理費、自然折舊；高階強化是玩家自願承擔風險，不是強迫消耗。
- 目前無遊戲內抽獎或強化測試數據，正式機率待模擬。

下一個原型任務：先在雨港做一台「潮汐衣櫃」可互動轉蛋機、公開獎品／機率、CRED 扣除、重複券和保底；再做衣櫃登錄與套用；最後做強化 UI 和爆裂規則。
