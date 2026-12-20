# NEON EDEN: AFTERLIGHT — Steam / PC 專案

這是 NEON EDEN 的獨立 Godot 專案，不會取代既有 Android/TANK5 原生版本。

## 技術決策

- 引擎：Godot **4.8 stable**，GDScript，純 2D。
- 目前目標：Windows PC（Steam），之後再擴展 Linux／Steam Deck 與 Android。
- 主流程：離線優先；核心劇情不依賴雲端 AI、訂閱或 NFT。
- Steam 版本先以一次性買斷遊戲為主；免費 Demo、正式版內容和後續擴充分開規劃。
- XCI／NSP 工具仍屬既有 TANK5 Android 專案的「生活技能／實用工具」範圍，不會把 Switch ROM 工具塞進 Steam RPG。

## 目前已實作

- `scripts/game_rules.gd`：純邏輯規則，包括蒐集證據、兩條結局、升級、夜釣、打撈、修理與熱湯。
- `scripts/game_state.gd`：遊戲狀態、NPC 關係、遊戲內時間、版本化本機存檔。
- `data/rainport_case_01.json`：雨港第一案的劇情資料、三項線索、三位主要角色與兩種結局。
- `tests/smoke_test.gd`：驗證主線、分支、經濟、活動和存檔讀寫。
- `.github/workflows/neon-eden-godot-ci.yml`：使用官方 Godot 4.8 穩定版執行 headless 匯入與核心測試。

## 尚未完成／不可宣稱完成

- 正式角色 sprite、場景 tile、建築、前後景、動畫、音效和 UI 美術尚未整合。
- 尚未完成可自由探索的遊戲場景；目前啟動畫面是明確標示的開發狀態工作台，不是假裝遊戲完成。
- 尚無 Windows／Linux 匯出檔、Steam build、Steam 商店頁、Demo 或實際銷售。
- 尚未完成手把、Steam Deck、長時間遊玩與存檔相容性實測。
- AI 隨行夥伴、自主學習與跨裝置能力目前只有上層規格和預留資料結構；本專案尚未接入任何可用 AI runtime。

## 本地開啟

安裝 Godot 4.8 stable 後，在 Godot Project Manager 選擇此資料夾開啟：

`games/neon_eden_steam/project.godot`

或使用命令列：

```bash
godot --headless --path games/neon_eden_steam --editor --quit
godot --headless --path games/neon_eden_steam --script res://tests/smoke_test.gd
```

專案不要求使用者手動執行上述命令；CI 會自動執行。此處僅供開發者參考。
