# H32 本次交付 — 純 2D、生活探索與完整專案盤點（2026-12-20）

<badge>NEON EDEN：AFTERLIGHT</badge>

**這不是只有打怪的 RPG。** 玩家要能在六城世界裡手動走路探索，與 NPC 建立日常關係，採集、釣魚、種植、料理、製作、演奏、照護賽博寵物、擺攤、跑商隊、在營火聚會和布置住宅。

**畫面固定純 2D。** 參考 RO、Tree of Savior 的 2D RPG 角色／場景細節，以及 Fallout 2 的等角構圖和廢土環境敘事。絕不做 3D／2.5D；HUD 極簡，避免免洗手遊式滿版按鈕與提示。

## 本次更新已上傳
- [H32 完整專案盤點與交接](docs/NEON_EDEN_H32_PROJECT_AUDIT_AND_HANDOVER.md)
- [純 2D 美術、極簡 HUD、六城 18 職業](docs/NEON_EDEN_VISUAL_DIRECTION_SIX_CLASSES.md)
- [可移動探索與瑪奇式生活世界](docs/NEON_EDEN_H32_LIVING_WORLD_LIFE.md)
- [下一聊天完整提示詞](docs/NEXT_CHAT_PROMPT.md)
- [最新進度看板](docs/NEON_EDEN_PROGRESS.md)
- [主提示詞](docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md)
- [完整交接](docs/CHATGPT_HANDOVER.md)
- [實機截圖證據紀錄](docs/NEON_EDEN_SCREENSHOT_LOG.md)

## 真正已完成 vs 尚未完成

| 項目 | 狀態 |
|---|---|
| TANK5 Android NEON EDEN 入口、獨立 Activity | 已有 |
| 雨港 G1-a 手動移動、NPC、任務、商店、簡易敵人 | 原始碼已存在；幾何佔位畫面 |
| 24 小時本地派工與加密存檔 | H29 已接 Android 原型 |
| 六城 18 職業、跨城偷渡、神機錯亂規則 | Java 領域模型與 JVM tests |
| 六城城主流亡、中央科技移植、神機錯亂公會反攻與 CRED 均分 | Java 領域模型與 JVM tests |
| 正式純 2D sprite／tilemap／方向動畫 | 尚未完成 |
| 精簡 HUD | 尚未完成 |
| 釣魚、採集、園藝、料理、製作、演奏、營火、NPC 日程等生活玩法 | 已定規格，尚未接入 Android |
| Emulator 實際截圖、8849 TANK5 真機驗收 | 尚未完成 |
| ICP Canister／全球帳號／Nexus 網站 | 尚未建立 |

## 下一步
先精簡目前 Canvas HUD，再做雨港純 2D 場景與玩家／NPC sprite，接著做可實際操作的釣魚、採集、種植、料理、工藝和營火社交。所有功能保留手動探索，不做自動走路；先完成一段可玩的離線垂直切片，再做全球多人功能。

