# AI context inventory and executable policy audit

日期：2026-12-23  
稽核分支：`audit/agent-context-contract-2026-12-23`  
原始基準：`d9bcb2c4d5a35e7bf01a7adc79a3273efcf27884`  
本階段驗證 HEAD：`dc00eaef4ec9990f2ab0f8be8e8228ab7531c74d`  
成功 CI：Actions #7 / Run ID `51197009276`  

## 全庫盤點

CI 稽核器掃描到 472 份 Markdown／MDX，內容合計 12,027,049 bytes，並逐檔記錄路徑、大小與載入層級。完整清單以 JSON 附件上傳，Artifact ID `17605427731`，名稱 `ai-context-inventory`。這是逐檔盤點，不是只抽查文件名稱。

倉庫目前只有兩個專用啟動指令檔：`AGENTS.md` 和 `CLAUDE.md`；後者是前者的相容別名，不是第二份獨立規則。掃描器亦涵蓋 Cursor、Windsurf、Cline、Roo、Continue、Amazon Q、Kiro、Junie、Copilot 指令位置及 Skills。此次盤點沒有找到這些額外指令檔。

## 上下文窗口實證

| 載入方式 | bytes | 約略 token（4 bytes/token） |
|---|---:|---:|
| 全部 Markdown／MDX | 12,027,049 | 3,006,762 |
| 唯一啟動規則 `AGENTS.md` | 10,151 | 2,538 |
| Peanuts 任務路由 | 1,667 | 417 |
| 一份任務指南 | 3,705 至 39,584 | 926 至 9,896 |
| 啟動規則＋路由＋一份指南 | 15,523 至 51,402 | 3,881 至 12,851 |

bytes／4 是粗略估算，不是模型 tokenizer 的實際 token 數。與「把全部 472 份文件都載入」這個極端上限相比，只載入唯一啟動規則少 99.916% 的文字量。實際任務再加入一份對應指南及真正用到的程式碼／測試即可。

## 重要發現與修正

- 原 `peanuts-docs/development/development.md` 指向不存在的 `peanuts-docs/agents/README.md`。已新增 Peanuts Android／Vulkan 任務路由，導向 01–08 任務指南；舊 `docs/agents/` 保留為 nxnative／Apple／Metal 歷史參考。
- `PEANUTS.md`、`CONTRIBUTING.md`、兩份 rolling handover、產生式大索引、技術參考及每款遊戲的 README 均改為按任務／按標題查閱，不應每次全部載入。
- 原 `docs/TANK5_CYBERPUNK_UI_SPEC.md` 混入 NEON EDEN H32–H37 歷史及 RPG／經濟規格。現已拆成 576 行純 TANK5 規格；原本跨產品內容 537 行另存於 `docs/NEON_EDEN_CONTEXT_ARCHIVE_FROM_TANK5_SPEC.md`，完整保留而不再污染 TANK5 需求。TANK5 文件目前不含 `NEON EDEN`、`NEON_EDEN`、`AFTERLIGHT`、`GODOT` 標記，CI 會持續攔截回流。
- `peanuts-docs/project/ARCHITECTURE.md` 曾引用不存在的 `peanuts/tests/test_game_ids.py`。已新增 5 個合成資料測試，覆蓋共享決策程式掃描範圍、C／Python 註解排除、profile Build ID 對應、指定路徑掃描。
- 找到 4 組 Markdown 內容完全相同的路徑群組，其中一組為 AGENTS／CLAUDE 別名，另有跨目錄重複參考文件。未盲目刪除，避免破壞來源歸屬和既有連結。

## 已連接程式與測試的規則

1. AI 作者／署名與私密資料發布限制：`check-publish.sh`。
2. 遊戲資料／建置二進位及 engine／profile PR 分離：`pr_ready.py`。
3. Profile schema、產生式文件與文件樣式：既有 profile、`docs_patches.py`、`docs_symptoms.py`、`docs_style.py` 檢查。
4. 共享程式不得硬編碼遊戲／Build ID：`check_game_ids.py`，新增 `test_game_ids.py`。
5. Observation gate 編號一致、Pack 向後相容、Profile patch API、Rewriter output equivalence：既有對應測試。
6. Agent 指令檔清點、CLAUDE alias、上下文大小預算、壞連結、規則登錄缺漏、跨產品規格污染：新增 `agent_context_audit.py`、registry、9 個回歸測試及 GitHub Actions。

## 必須保留為人類判斷

真機是否成功啟動、使用哪版 driver、跨遊戲 A/B 有無退化、某個 workaround 是否真的可退休、畫面品質、遊戲樂趣、使用者同意、安全風險與產品取捨不能由靜態文字檢查偽裝成已證明。`game_levels.py` 目前能計算 core-gap repair 數量，但 target-zero 尚不是強制 CI gate；必須有真正根因修復與真機證據後才能逐項退休。

## CI 實證

- GitHub Actions #7：`51197009276`，結論 `success`。
- Context audit：472 Markdown／MDX、12,027,049 bytes、4 組完全重複內容，結果 `clean`。
- Context audit regression：9 tests passed。
- Shared Game ID architecture regression：5 tests passed。
- JSON inventory artifact：`ai-context-inventory`，ID `17605427731`，8,419 bytes。

下一階段應逐章檢查架構／需求文件，把確定性約束持續轉成程式、Lint 和屬性測試；不要刪除產品意圖、設計取捨或真機驗收要求。
