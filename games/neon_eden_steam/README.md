- 完整戰鬥規格見 `../../docs/NEON_EDEN_COMBAT_DESIGN.md`；目前等角偽 3D 戰鬥仍為獨立測試場景。

## H42.1｜最新戰鬥原型（純 2D 偽 3D）
- 另增獨立測試場景 `prototypes/2d_pseudo3d_combat/iso_combat_lab.tscn`；不是 3D 專案，也沒有使用 Node3D。
- 用等角菱形地板、斜面建物、PixelCharacterAtlas 角色、手工像素敵人、StackedPixelSprite 厚度切片、腳底排序、程序積水與雨線製造立體視覺。
- 操作：WASD／方向鍵移動；Space/J 三段連擊；Q/K 閃避；1 範圍斬；2 電磁脈衝；F 神經超頻；R 重置。
- 超頻讓角色攻擊／移動強化並累積失控值；達 100% 觸發神機錯亂，控制反轉、暴力自動攻擊，結束後受反噬。
- 目前是隔離測試原型；未經 runtime 截圖和使用者驗收，不可替換正式 Rainport 主場景。
- CI 截圖和測試目前等待最新執行結果。


---

# NEON EDEN: AFTERLIGHT — Steam / PC 專案

## H42.3｜已通過的純 2D 偽 3D 戰鬥展示
- 最新 Godot Core CI #69 / run `50634746543`：success，含 smoke tests 和戰鬥 runtime 截圖。
- 戰鬥 artifact #17369468160；原圖 640×360，2×預覽 1280×720。
- HUD 已整理成左上狀態卡、右上戰況卡、底部操作列；R 重置後的敵人站位與初始預告也已同步。
- 完整設計依據：`../../docs/NEON_EDEN_COMBAT_DESIGN.md`。
- 注意：仍為可操作開發原型；方向動畫、Boss、多武器／晶片平衡和正式整合尚未完成。


## H42.2｜真實執行的等角偽 3D 戰鬥原型
- CI #67 已成功：Godot 專案解析、smoke tests、Rainport 截圖、純 2D 戰鬥截圖與 artifacts 上傳均通過。
- 戰鬥截圖 artifact #17368773720；640×360 原圖和 1280×720 nearest 2× 預覽。
- HUD 已移至左上狀態卡、右上戰況卡與底部操作列，中央戰場保留給角色／敵人。
- 兩種敵人分開站位，初始有紅色攻擊預告。R 重置站位同步更新，CI #68 尚待確認。
- 使用純 Node2D 和 2D 繪製；正式 Rainport 主場景保持不變。
- 使用方式和控制鍵見上方原型介紹；完整戰鬥設計見 `../../docs/NEON_EDEN_COMBAT_DESIGN.md`。


這是 NEON EDEN 的獨立 Godot 專案，不會取代既有 Android/TANK5 原生版本。

## 技術決策

- 引擎：Godot **4.8 stable**，GDScript，純 2D。
- 目前目標：Windows PC（Steam），之後再擴展 Linux／Steam Deck 與 Android。
- 主流程：離線優先；核心劇情不依賴雲端 AI、訂閱或 NFT。
- Steam 版本先以一次性買斷遊戲為主；免費 Demo、正式版內容和後續擴充分開規劃。
- XCI／NSP 工具仍屬既有 TANK5 Android 專案的「生活技能／實用工具」範圍。

## 已實作

- 雨港場景已改為可操作 2D 世界：WASD／方向鍵移動；E 與 NPC 對話或調查線索；F 夜釣；R 修理；T 買熱湯；V 賣魚；1／2 選擇結局；F5／F9 存檔讀檔。
- 確定性程式化場景繪圖：港灣遠景、修理舖、夜市、診所、貨櫃、街道、積水反光、雨絲、像素人物與 HUD。
- `scripts/game_rules.gd`：蒐集證據、兩條結局、升級、夜釣、打撈、修理與熱湯。
- `scripts/game_state.gd`：遊戲狀態、NPC 關係、時間、版本化本機存檔。
- `data/rainport_case_01.json`：雨港第一案劇情資料、三項線索、三位主要角色與兩種結局。
- `tests/smoke_test.gd`：驗證規則、分支、經濟、存檔與場景載入。

## 尚未完成／不可宣稱完成

- 目前是第一個可操作的開發垂直切片，不是完整遊戲，也尚未通過畫面品質驗收。
- 人物目前是程式化逐像素 sprite 基礎矩陣；方向動畫、更多動作影格、表情、頭髮／服裝變化和更豐富的細節仍需加強。
- 場景已有程式繪圖的主要模組，但室內、樓層、完整碼頭、多街區探索、NPC 日程與正式關卡尚未完成。
- 尚無 Windows／Linux 匯出檔、Steam build、Steam 商店頁、Demo 或實際銷售。
- 尚未完成手把、Steam Deck、長時間遊玩與存檔相容性實測。
- AI 隨行夥伴、自主學習與跨裝置能力尚未接入可用 AI runtime。

## 本地開啟

在 Godot 4.8 stable 的 Project Manager 選擇：

`games/neon_eden_steam/project.godot`

自動測試由 GitHub Actions 執行；不要求使用者手動操作開發命令。


## H39.1 更新（2026-12-20）
- 已新增 `scripts/pixel_character_atlas.gd`，四名主要角色有獨立像素輪廓、色盤與兩影格動態。
- `rainport_world.gd` 已整合圖集；Godot Core CI #50627954757 的專案解析與核心測試成功。
- 尚待四方向／多動作動畫、碰撞與探索空間、實際視窗截圖及使用者美術驗收。
