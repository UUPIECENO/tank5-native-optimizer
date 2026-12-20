# H37 工作紀錄：遊戲優先與生活技能工具箱

日期：2026-12-20
分支：`tank5/9400e-g720mc12-foundation`

## 使用者決定
遊戲本身是產品主體。XCI／NSP 等實用工具要歸類在遊戲的「生活技能」中；未來可以新增其他實用工具，不得讓 Switch 工具本身搶走遊戲首頁位置。

## 本輪程式修改
- `MainActivity.buildHome()`：將 NEON EDEN 主遊戲入口放在首頁第一順位；新增「生活技能・實用工具」分類，集中 Switch 工具、控制器設定、TANK5 診斷、儲存空間管理；Switch 遊戲庫降至次要工具區。
- `MainActivity.onNewIntent()`：新增 `open_life_tools` 導航，讓遊戲內工具入口能返回並定位在 Switch 工具區。
- `NeonEdenCanvas`：Start／Menu 選單增加二層導覽：生活與城市 → 生活技能 → 24 小時工作委託／Switch 遊戲工具箱／返回上層。
- `NeonEdenCanvas.openPracticalTools()`：透過 singleTask MainActivity 帶入 `open_life_tools`，返回工具箱並關閉遊戲 Activity，觸發既有存檔流程。
- 生活技能工具分類包括 Switch 遊戲庫／匯入／Prepare、控制器與虛擬按鍵、TANK5 設備診斷、儲存空間管理。

## 準確性
目前的 Switch 工具是把支援的使用者 Switch 備份匯入／整理為內部封裝或走 direct path，再由 TANK5 原生執行環境 Prepare／啟動；**不是每個 XCI 轉成獨立 Android APK**。MainActivity 單一 XCI 選檔 UI 尚未完成，README 與 UI 說明都不得宣稱該功能已可用。

## 新文件
- `docs/NEON_EDEN_LIFE_SKILLS_AND_TOOLBOX.md`：產品定位、導覽、工具目錄、實際能力界線與驗收規則。

## 驗證
本輪 source commit：
- MainActivity 首頁與工具區：`dc9758e58d1d6b5248d71f5f9b9013f7ff75f84a`
- Canvas 生活技能選單：`329504c21fcda36a93cc85e38c92799f7eed99f7`
- Canvas 小螢幕選單版面：`e2bfa078de8471149d989387951a3d0027671a17`

雲端 build 尚待本輪最新提交的 Full Native CI／Android validation。沒有宣稱已在 Emulator 或 TANK5 真機完成互動測試。

## 下一步
1. 觸發並檢查完整 Android build／CI。
2. Emulator 驗證首頁和遊戲內工具導航、返回及存檔。
3. 補齊單一 XCI 選檔流程；逐款測試匯入／Prepare／啟動。
4. 先完成符合使用者美術參考的正式角色與完整雨港街區，再延伸更多生活技能及工具。

固定規則：每次聊天結束更新 README 首頁、Progress、Next Chat Prompt、Handover、Screenshot Log 與 Worklog，並回讀確認。


## H37.1 新增 AI 隨行夥伴／跨裝置角色決策

- 使用者指定：日後遊戲內培養的人物可接入 AI，協助管理手機與電腦，並能隨使用者帶到其他裝置。
- 新增 `docs/NEON_EDEN_PORTABLE_AI_COMPANION.md`：規定 Companion ID、角色性格／專長／關係／可攜記憶、遊戲內培養、Android／Windows Companion Endpoint、QR／一次性配對、加密同步、任務接續和裝置撤銷。
- 更新 `docs/NEON_EDEN_LIFE_SKILLS_AND_TOOLBOX.md`：將 AI 隨行夥伴列為生活技能長期核心特色，強調 NEON EDEN 仍是主遊戲，工具箱只是延伸。
- 安全要求：本機優先、最小權限、逐台裝置授權、操作留紀錄、可隨時撤銷；刪除／安裝／付款／外發訊息／系統設定等高風險動作逐次確認；不暗中錄音、鍵盤監控，不接觸密碼／PIN／2FA／助記詞／私鑰。
- Windows 端點將來只用於 AI 夥伴，不等於把 Switch 原生工具移植至 Windows；既有 TANK5 Switch 核心仍以 Android TANK5 為目標。
- 此輪完成的是產品規格，Android AI 實際工具操作、Windows Companion Endpoint 和跨裝置同步尚未實作。
- 已更新首頁、Progress、Next Chat Prompt、Handover、Master Prompt、Screenshot Log、UI Spec 與預設 main README，並讀回核對。


## H37 source integration and CI snapshot

- MainActivity source: `dc9758e58d1d6b5248d71f5f9b9013f7ff75f84a`, with follow-up cleanup `cf1b09139e639b6077bec193205e1f20f8bf11ac`.
- NeonEdenCanvas Life Skills menu: `329504c21fcda36a93cc85e38c92799f7eed99f7`; small landscape layout/hitbox adaptation: `e2bfa078de8471149d989387951a3d0027671a17`.
- Workflow trigger/update: `89d006c1d0cf7622f6e9c6c62b416aa472c893aa`.
- Full Native #116 / ID `50622193324`: at the latest check, checkout/cache/Java/.NET passed; Android SDK/NDK installation in progress; app rules/build/package steps not yet started.
- Android validation #556 / ID `50622193343`: pending at last check.
- New AI Companion spec added: `docs/NEON_EDEN_PORTABLE_AI_COMPANION.md`; no device-control runtime or sync service implemented yet.


## H38 自主學習與共同成長設計

- 使用者要求 AI 夥伴能自主學習、自己提出問題、從共同生活中記住經驗、反省和修正，像養育孩子一樣與主人共同成長。
- 新增 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`，規定五類記憶、來源與可信度、Curiosity Queue、主動提問排程、自主研究／沙盒試做／結果評估、技能卡、成長階段、個性調整、安全界線、ICP 分工與十項驗收。
- 已將該設計納入 `NEON_EDEN_PORTABLE_AI_COMPANION.md`、`NEON_EDEN_LIFE_SKILLS_AND_TOOLBOX.md`、DFINITY 收入計畫、DFINITY 一頁提案、README、Progress、Next Chat Prompt、Handover 與 Master Prompt。
- 此輪完成的是完整產品／技術規格。主動提問、長期記憶、技能學習引擎、Android／Windows AI 端點、ICP Canister 和跨裝置同步均尚未實作。
- 技術原則：先用五類記憶、好奇心佇列、檢索、技能卡和客觀評估改善；不宣稱無限制改寫底層模型。主人可查看／更正／刪除記憶、暫停學習；高風險現實操作逐次確認。
- 下一位 GPT 須先讀 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`，先實作最小可驗證學習循環，不要只做聊天泡泡或虛假的人格面板。


## H38.1 最新驗證與 GPT 交接入口

- 新增 `docs/GPT_START_HERE.md`，作為下一個 GPT 的標準接手入口，包含產品定位、必讀文件、使用者需求、最新真實測試狀態、開發優先順序與每次結束的交接清單。
- 新增 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`：將 AI 夥伴自主學習與共同成長寫成可實作規格。此功能目前尚未實作。
- Full Native #117 / ID `50622441910` 全流程 success；Android validation #568 / ID `50622675249` success。這只證明 Android build 與自動驗證，不是 Emulator 或 TANK5 真機遊戲體驗驗收。
- H36.2 使用者實際截圖依然是視覺驗收不合格的證據；不可用任何 CI 綠燈掩蓋美術／內容缺口。
- DFINITY 提案、收入計畫僅為草案，尚未寄出，沒有資助、採購或收入。


## H38.2 自主學習／共同成長規格擴充

- 使用者確認期待 AI 能自主學習、主動提問、成長，並像一起養育孩子般和主人共同變聰明。
- 更新 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`：新增第 14 節雙向共同學習工作台、第 15 節量化成長儀表板、第 16 節 ICP 模型能力限制／分工、第 17 節研究與安全依據。
- 共同學習流程：主人選主題 → AI 白話解釋 → 生活例子 → 小練習 → 雙向提問 → 檢查理解 → 保存共同學習日誌。可關閉每日／每週回顧，不製造情緒依賴。
- 真正成長要能量測記憶正確率、任務成功率、錯誤復發率、技能遷移和問題品質；沒有測試結果時不得宣稱變聰明。
- ICP 官方 LLM Canister 目前文件列出 Llama 3.1 8B、1000 tokens 輸出上限，免費只限 initial rollout；ICP 主要定位為身份／權限／加密同步，不假設為免費高階 AI 大腦。
- 已同步 README、Progress、Next Chat Prompt、Handover、Master Prompt、Screenshot Log、GPT_START_HERE、DFINITY pitch／revenue plan；本段補齊 Portable AI Companion、Life Skills 與 Worklog。
- 功能狀態仍為「規格已完成，AI runtime 尚未實作」；遊戲美術／首章仍是最高優先交付門檻。
