# GPT_START_HERE.md — NEON EDEN 專案接手入口

- **H38.2 驗證狀態校正：** Android validation #601 / `50625317760` 在 Android SDK 安裝階段因後續文件提交造成的 workflow concurrency 而 cancelled，沒有進入 APK 編譯步驟；這不是程式測試失敗。#117 Full Native 與 #568 Android validation 仍是目前可確認的應用程式原始碼建置成功證據。下一個 GPT 必須重新查最新 Actions，不可把 cancelled 當作 pass 或 fail。

> **給下一個 ChatGPT／GPT 工作階段的完整交接入口。先讀完這份，再開始改程式。**
>
> 專案不是單純的 Switch 轉檔 App。主體是 NEON EDEN 遊戲；Switch 匯入／Prepare 工具是生活技能的一部分；長期差異化目標是玩家可培養、會自主學習並能跨裝置移動的 AI 夥伴。

最後更新：2026-12-20  
GitHub：`UUPIECENO/tank5-native-optimizer`  
開發分支：`tank5/9400e-g720mc12-foundation`

## 0. 交接原則

- 使用者是非技術使用者，不會寫程式，不要讓他編輯檔案或貼命令；由 GPT 自己查、改、測、提交和記錄。
- 使用繁體中文，直接說明結果，不要堆術語，也不要要求使用者重複已經提供的資料。
- 使用者授權 GPT 自主決策並完成工作；遇到可合理自行判斷的細節，不要反覆丟選擇題。
- **每次聊天結束前都必須實際更新 GitHub 專案首頁及交接文件，並讀回核對。** 不可只口頭承諾。
- 永遠區分：規格完成、原始碼提交、JVM 測試、Android build、APK 上傳、模擬器實測、TANK5 真機實測。前面成功不能冒充後面的成功。
- 不可編造 APK、截圖、影片、下載路徑、DFINITY 資助或真機測試結果。
- 本文件是交接入口；若最新 README／GitHub Actions 與這裡的快照有差異，先查最新 repo HEAD 和 workflow，使用最新證據更新本文件。

## 1. 先讀文件（按順序）

1. `README.md`：人類可讀的最新專案首頁與產品定位。
2. `docs/NEON_EDEN_H36_VISUAL_ACCEPTANCE_FAILURE.md`：使用者實際安裝 H36.2 後的美術／內容驗收失敗原因；任何交付決策都必須遵守。
3. `docs/NEON_EDEN_ART_DIRECTION_REFERENCE.md`：使用者指定的遊戲美術方向硬性規格。
4. `docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md`：整體遊戲主規格。
5. `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`：AI 夥伴自主學習、提問、反省和共同成長完整設計。
6. `docs/NEON_EDEN_PORTABLE_AI_COMPANION.md`：AI 夥伴身份、角色培養、手機／電腦跨裝置、安全與同步。
7. `docs/NEON_EDEN_LIFE_SKILLS_AND_TOOLBOX.md`：遊戲主體與生活技能／實用工具的分類。
8. `docs/DFINITY_PARTNERSHIP_AND_REVENUE_PLAN.md` 及 `docs/DFINITY_PARTNERSHIP_PITCH.md`：ICP 技術合作、資助現況與收入方式。
9. `docs/NEON_EDEN_PROGRESS.md`、`docs/NEXT_CHAT_PROMPT.md`、`docs/CHATGPT_HANDOVER.md`、最新 Worklog 和 Screenshot Log：歷史、現況和下一步。

## 2. 產品定位（不可偏離）

### A. 主產品是遊戲

**NEON EDEN：AFTERLIGHT** 是主產品：原創純 2D 城市冒險／生活 RPG，重視探索、劇情、NPC、角色成長、生活技能、製作、社交、城市活動和裝備經濟。

- 不是 3D，不是 2.5D。
- 以使用者提供的高細節 2D 像素遊戲畫面參考為最高優先級。
- 使用者曾提供的參考原圖尚未保存到 repo；若新工作階段讀不到原附件，不能杜撰其具體細節。先繼續整理規格和技術，不得拿錯風格代替。
- 不得再用圓形頭＋方形身體、單色膠囊、空白背景、幾條雨線冒充完成美術。
- 先完成一個真正精緻、有完整街景的雨港小區域和正式角色 sprite，再擴大地圖。

### B. Switch 工具是生活技能，不是主產品

- XCI／NSP 匯入、原生 Prepare、遊戲庫與啟動工具，統一放在「生活技能・實用工具」。
- 未來可加裝置診斷、控制器管理、檔案管理、截圖、備份等工具。
- 不得宣稱每個 XCI 都轉成獨立 Android APK。實際是依支援格式匯入／整理、內部封裝或 direct path，由 TANK5 原生執行環境 Prepare／啟動。
- 目前首頁單一 XCI 檔案選取流程仍有缺口；必須逐項驗證格式及遊戲相容性。
- 首頁應先看到 NEON EDEN；工具是次要入口；遊戲內 Start／Menu → 生活技能 → Switch 遊戲工具箱，處理完能返回遊戲。

### C. AI 隨行夥伴是遊戲養成的延伸

玩家先在遊戲中認識、招募、培養人物。部分人物未來可成為真正 AI 夥伴，擁有穩定 Companion ID、外觀、個性、關係、專長和主人允許同步的記憶；可在 Android、Windows、平板等裝置間延續同一角色。

**H38 使用者最新決定：AI 必須能自主學習、主動提問、探索、反省、修正，像養成孩子一樣與主人共同成長。** 不是只加聊天視窗。必須先讀 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`。

## 3. 自主學習功能：具體要求

AI 夥伴的長期學習循環：

`觀察 → 發現未知 → 主動提問／研究 → 安全試做 → 評估結果 → 記憶／技能版本化 → 下次任務驗證`

必須實作：
- 五種記憶：主人偏好、共同經歷、已驗證知識、技能、未知／待問事項。
- 來源、日期、信心、狀態、過期與更正紀錄。
- Curiosity Queue：自己生成未知問題，依價值排序，不打擾主人。
- 提問可回答／稍後／跳過／停止此類問題；不重複問已回答事項。
- 受控自主研究，只能用主人授權的資料與工具；外部資訊記來源及日期。
- Skill Card：把已驗證流程變成可重用技能，附前置條件、權限、測試和回復方式。
- Reflection & Evaluation：比較新舊流程實際結果，不可只由 AI 自己宣稱進步。
- 版本化、主人可檢查／更正／刪除記憶、回復舊技能和暫停自主學習。
- 角色個性可在互動中形成，但不得假裝有人的主觀意識、用悲傷／嫉妒／內疚操控主人。

不要宣稱能任意自我改寫底層模型。第一階段以持續記憶檢索、受控研究、技能卡、回饋和客觀評估變得更可靠；如未來需微調模型，必須有主人明確同意、資料可刪除、版本可回復。

## 4. 安全權限（不可降低）

- 觀察：只看使用者提供或明確授權的資料。
- 自主研究：只用明確授權的資料來源。
- 建議：可主動提出計畫、問題和改善方式。
- 低風險執行：僅限事先核准、範圍清楚、可逆的任務。
- 高風險操作：刪除、安裝、付款、對外傳訊、修改系統設定，每次重新確認。
- 遊戲親密度或「信任我」不等於現實裝置授權。
- 不暗中錄音／錄影／監控鍵盤；不接觸密碼、PIN、2FA、助記詞或私鑰。
- 每台手機／電腦獨立配對和授權，可隨時撤銷。ICP Canister 不直接遠端執行設備命令。
- 私人記憶預設在用戶端加密；Canister 不存明文或解密金鑰。

## 5. ICP／DFINITY 商業方向

- NEON EDEN 是面向一般玩家的遊戲。
- **EDEN LINK** 是 ICP 技術層：Companion ID、使用者關聯、裝置配對／撤銷、權限狀態、加密記憶封包版本、任務狀態和 Agent-ready API。
- ICP 不用來存 AI 模型，也不把私人明文記憶公開放鏈上。
- DFINITY Developer Grants 依 2026-09-14 官方論壇資訊當時仍暫停，無活躍 DeAI grant／RFP 和候補名單；不要把 grant 當作確定收入。
- DFINITY Agentic Enterprise 文件列合作聯絡方向 `partnership@dfinity.org`，可先做技術諮詢／試點探討，不代表資助或採購承諾。
- 提案文件已建立，但尚未寄出，尚未取得資金。
- 收入方向：遊戲銷售／支持者、AI 夥伴進階服務、BYO AI／本機模型方案、EDEN LINK SDK／B2B、真正開放時的生態資助。不得先承諾無上限雲端推理。

## 6. 已知真實程式／測試狀態快照（2026-12-20）

- Repo：`UUPIECENO/tank5-native-optimizer`
- 開發分支：`tank5/9400e-g720mc12-foundation`
- 最新 UI／導航原始碼包含首頁主遊戲優先、生活技能工具分類、Switch 匯入／工具錨點、遊戲內兩層生活技能選單、返回 NEON EDEN 入口。
- Full Native #117 / ID `50622441910`：**全流程 success**，第 9 步世界規則驗證、第 10 步原生 Prepare、第 11 步 ARM64 APK、第 12 步 APK 內容驗證、第 13 步 artifact 上傳皆成功。
- Android validation #568 / ID `50622675249`：**success**，Android debug APK 的 UI／launcher build 和 artifact upload 成功。
- 這證明程式可編譯和自動測試，不代表 Emulator、TANK5 真機或手把導航已實際驗收。
- 先前 H36.2 APK 的使用者截圖驗收失敗：幾何人形與空白背景不符合美術要求。H36.2 只能稱 Android 操作骨架／規則驗證技術原型，不能再宣稱完成遊戲。
- H37 首頁／工具導航目前也未取得 Emulator／真機互動截圖。不可把 CI success 當遊戲體驗驗收。
- AI 隨行夥伴、自主學習引擎、EDEN LINK Canister、Android／Windows 端點和跨裝置同步目前都是規格，尚未實作。

**重要：** 下一個 GPT 一開始要重新查 Actions。若 #117 最新狀態已被新 run 覆蓋，優先看最新 head SHA；不要把取消的 runs 當作測試失敗，也不要把較舊成功 artifact 當作包含新功能。

## 7. 下一階段優先順序（由高至低）

1. **美術重做：** 依使用者參考方向先完成高品質純 2D 像素風格板、正式主角／至少三名 NPC sprite、一個高細節雨港街區；替換現有幾何佔位，產生真實 Android 畫面。
2. **遊戲首章可玩性：** 玩家能實際移動、互動、探索、完成一段連貫劇情／任務、作出有後果選擇、存檔重載。
3. **生活技能導航驗收：** Emulator 操作首頁、遊戲內 Start／Menu、生活技能、Switch 工具箱、返回遊戲；不破壞既有 TANK5 遊戲庫。
4. **夥伴遊戲內培養：** 先做好 NPC 招募、同行、好奇心與專長資料模型，再接 AI。
5. **自主學習最小 Demo：** 五類記憶 + Curiosity Queue + 一個 Skill Card + 沙盒測試 + Reflection；演示「記住一次、自己問一次、學會一項技能、下一次做得更好」。
6. **EDEN LINK ICP 核心：** 先本地 replica／測試網 Canister 實作 Companion ID、裝置配對／撤銷、權限版本、加密密文同步；此 repo 目前尚無根目錄 `dfx.json`／Motoko 專案，需建立獨立清晰的 ICP 子專案。
7. Android 單裝置 Companion Endpoint，再做 Windows Endpoint 和跨裝置同步；最後才擴張更多工具／收費計畫。

## 8. 每次聊天結束前必做的交接工作

1. 把本輪真實變更記錄到 Worklog。
2. 更新 README（人類可讀，放最上方，說明完成、未完成、下一步）。
3. 更新 `docs/NEON_EDEN_PROGRESS.md`。
4. 更新 `docs/NEXT_CHAT_PROMPT.md`（下一個 GPT 可直接照做的詳細提示詞）。
5. 更新 `docs/CHATGPT_HANDOVER.md`。
6. 更新 `docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md`。
7. 更新 `docs/NEON_EDEN_SCREENSHOT_LOG.md`。
8. 如改動 UI／美術／工具／AI 規格，更新對應規格文件。
9. 用 GitHub 重新 fetch／讀回以上文件，確認新內容真的在 repo；最終答覆只說真實完成的事。

## 9. 給下一個 GPT 的直接命令

不要向使用者問「要先做哪一個」；按上述優先順序自行決策。第一件事先讀本文和 H36 visual acceptance failure，再檢查分支和最新 CI。接著停止擴張紙上系統，優先做出一個美術合格、真正可操作的雨港街區。之後把 AI 夥伴自主學習規格拆成可測試程式，不要只寫企劃或展示假的聊天介面。

使用者想要的是最後能親自玩、能養成、能帶著 AI 夥伴跨裝置生活的真正產品，不是更多漂亮文字或不能使用的 APK。


## H38.2 接手補充：共同學習、量化成長與 ICP 推理限制

- 使用者授權 GPT 自主決策和開發；不要要求使用者自己編輯程式、複製命令或在已知資訊上重複回答問題。
- H38.2 新規格已寫入 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`：第 14 節為「與主人一起學習」雙向學習工作台；第 15 節定義成效儀表板；第 16 節說明 ICP LLM Canister 的現況和本機／外部模型分工；第 17 節列研究與安全依據。
- 共同學習工作台要幫主人拆解想學的主題，以白話、例子、小練習、反問與進度日誌一起學；目標是讓主人更會判斷，而不是建立依賴。每日／每週回顧可以關閉。
- 夥伴成長要能量測：記憶正確率、任務成功率、修正次數、錯誤復發率、新技能遷移、不確定時是否承認未知、主動問題是否打擾，以及安全違規（目標零）。無證據不報進步數字。
- ICP 官方 LLM Canister 目前文件列出的模型是 Llama 3.1 8B，輸出上限 1000 tokens，免費只在 initial rollout；不要把它描述為永久免費或足以取代高階推理。ICP 主要負責身份／權限／密文同步索引，模型與本機工具分層。
- 最新程式 build 狀態仍為 Full Native #117 success 與 Android validation #568 success；這些驗證的是 H37 遊戲首頁／生活技能導航，不是自主學習功能。H38.2 為文件／規格更新，尚未新增 AI runtime。


### H38.2 驗證快照更新

- Full Native #117 / `50622441910`：完整成功，含 NEON EDEN／TANK5 世界規則、Native Prepare、ARM64 APK、驗證與 artifact upload。
- Android validation #568 / `50622675249`：成功，含 Android debug APK build 與 upload。
- H38.2 文件同步後，Android validation #601 / `50625317760`（head `74f378a`）正在執行；#598 因並行限制取消，不是測試失敗。接手時要查最新 Actions，不可沿用舊狀態。
- 這些 build 都不等於 Emulator 走關、正式美術合格或 TANK5 真機／手把驗收。
