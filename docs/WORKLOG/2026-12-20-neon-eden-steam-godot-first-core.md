# 2026-12-20 — NEON EDEN Steam Godot 專案與程式化美術起步

## 本輪交付
- 新增獨立 Godot 4.8 Steam 專案：`games/neon_eden_steam/`。
- 新增雨港首案資料、角色關係、兩條分支結局、釣魚／打撈／修理／熱湯、經驗升級和版本化本機存檔。
- 新增 GDScript 純 2D 程式化繪圖方向：場景模組、像素人物矩陣、材質、反射、雨與 HUD；不需要 ImageGen。
- 新增 Godot headless CI 和 smoke test。
- 新增 Steam 發行／收入路線與程式化像素美術管線文件。

## 可核對的 GitHub 驗證
- 專案首個 commit：`96001583affe9aeff5d5db37a59a7d7c0570a1e2`。
- Godot Core CI #1 / run ID `50626518629`：success。官方 Godot 4.8 stable 下載成功、專案匯入與解析成功、核心 smoke test 成功。
- 同一 commit 的 TANK 5 validation #615：success。
- **範圍界線：** 上述 #1 是初始遊戲邏輯／存檔測試，並不等於新可操作場景已由 CI 驗證；新場景提交後必須查下一個 Godot CI。

## 尚未完成
- 沒有完整遊玩截圖／影片或真機驗收。
- 沒有正式的角色動畫、所有四方向、室內探索、完整碼頭與多街區地圖。
- 沒有 Steamworks App、商店頁、demo build、定價、銷售或收益。
- AI 夥伴的實際 AI runtime 仍未接入。

## 發行決策
採買斷遊戲＋免費 Demo；先做離線完整核心遊戲。Steam Direct Fee 為 US$100／App，至少 US$1,000 Adjusted Gross Revenue 才可回收；首款上架有 21 天等待期，Coming Soon 至少兩週。遊戲品質達可公開 Demo 後才進入帳戶與付款程序，現在不需要付款。


## CI 日誌深入檢查與修正
- Godot Core CI #2 / `50627338915` 雖然 job 顯示 success，但讀取完整 logs 後發現 RainportWorld 在第 119 行因測試模式下 Autoload 不可見而報 `Identifier not found: GameState`。當時 smoke test 仍打印 PASS，代表測試設計不足。
- 已將場景改為先取得 `/root/GameState`，若不存在則建立獨立 runtime state node；新增 GDScript `can_instantiate()` fail-fast 檢查與 scene attached script 檢查。
- 修正後的 CI 尚未完成；不得回報為通過，需以新 run 的實際日誌為準。
