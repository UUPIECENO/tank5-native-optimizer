# H32 Worklog — 純 2D、生活探索與完整專案盤點

日期：2026-12-20  
分支：tank5/9400e-g720mc12-foundation

## 使用者新要求
- 參考 RO／Tree of Savior 的 2D RPG 角色與場景風格；參考 Fallout 2 的等角 2D 構圖與廢土環境敘事。
- 明確禁止 3D／2.5D。
- HUD 簡潔，不要免洗手遊式滿版卡片與大量提示。
- 玩家可以自由移動探索並有瑪奇式生活感。
- 每次聊天結束前把首頁、提示詞、進度、交接同步上傳。

## 本次完成
- 完整讀取 AGENTS.md、NEON EDEN 設計文件、MainActivity、Manifest、NeonEdenActivity、NeonEdenCanvas、存檔、安全邊界、職業及城主領域模型與 JVM tests。
- 確認原型是單一 Android Canvas 幾何繪製，不是正式 sprite／tilemap。
- 盤點出 18 條職業（每城三條），對齊 CareerMorphologyProgression。
- 新增純 2D 和極簡 HUD 權威規格。
- 新增生活世界系統：採集、釣魚、農園、料理、工藝、演奏、營火社交、寵物、住宅、商隊與 NPC 日程。
- 新增專案完整盤點與交接。
- 更新 README、Progress、Master Prompt、Next Chat Prompt、Handover、Screenshot Log、UI Spec、Gameplay Systems 與舊 RPG 方向的覆蓋說明。

## Commit 記錄
- 88a3f4b1a65661b35be724e280a777b28e168427 — H32 純 2D／生活世界初始規格與首頁。
- 16fbea5224109ffbbcf6243185badeb397624fdd — H32 Next Prompt／Progress／Handover。
- 495ad0e5fd523d9fe999e4724b98be7ca38b48b5 — H32 Master Prompt／舊方向覆蓋／Screenshot Log／完整 audit。
- 此 Worklog 已與 H32 首頁、UI 規格、玩法系統一同提交於 `41777b3f354ec5d955b4aec2ac7dd395d1225dfd`；後續 README 保留原有 TANK5 完整內容並加入 H32 首屏摘要，提交於 `2acfe8d2c61e08d869d668e39cdd12bf02fd3074`。

## 未完成
- 沒有修改 Android RPG runtime 程式碼。
- Canvas HUD 精簡尚未實作。
- 2D sprite／tilemap／動畫資產尚未建立。
- 手動釣魚、採集、料理、園藝、工藝、營火生活尚未實作。
- NPC 日程、關係與記憶尚未實作。
- 沒有 Emulator 真實 PNG、TANK5 真機測試或 Canister。
