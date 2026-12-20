# H39 開發進度｜NEON EDEN Steam／PC 遊戲正式開工（2026-12-20）

**最新遊戲開發在獨立分支進行，尚未合併 main：** `tank5/9400e-g720mc12-foundation`。

- **遊戲方向：** NEON EDEN 是主產品，新增 Godot 4.8 Steam／PC 純 2D RPG 專案，先做一次性買斷本體與免費 Demo；遊戲第一版不依賴雲端 AI 訂閱。
- **不消耗圖像額度：** 美術改採程式化像素繪製，使用 GDScript 像素矩陣、調色盤、建築模組、雨、招牌光與積水反射。
- **雨港第一案：** 已提交可操作場景原始碼：移動、對話／調查、三項線索、兩種結局、夜釣／打撈、修理、熱湯、遊戲幣、NPC 關係和本機存檔。
- **重要狀態：** Godot Core CI #3 / run `50627501898` success，場景腳本可載入、核心 smoke test PASS；尚無實際視窗截圖／完整走關／手把驗收，不可宣稱完整遊戲已完成。
- **分支首頁：** [NEON EDEN 最新開發首頁](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/README.md)
- **下一 GPT 交接：** [GPT_START_HERE.md](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/GPT_START_HERE.md)
- **Steam 發行／收入計畫：** [STEAM_RELEASE_AND_REVENUE_ROADMAP.md](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/STEAM_RELEASE_AND_REVENUE_ROADMAP.md)

---

# H38.2 最新決策｜會自主學習、主動提問並與主人共同成長的 AI 夥伴

NEON EDEN 是主遊戲。玩家未來可以培養角色成為 AI 隨行夥伴；它能累積經驗、主動發現未知、向主人提出有價值的問題、研究授權資料、在沙盒練習技能、反省錯誤，並幫主人一起學習新知。夥伴的身份、已授權記憶和任務未來會在手機／電腦之間延續。

- 已完成自主學習與共同成長的技術規格：[EDEN LINK 自主學習與共同成長引擎](docs/EDEN_LINK_AUTONOMOUS_LEARNING.md)。
- 這是規格階段，AI 自主學習、主動提問、手機／電腦工具操作和跨裝置同步尚未實作。
- 持續成長先靠記憶、技能卡、受控研究與客觀評測；不宣稱底層模型因聊天自動更新，也不假裝 AI 已有人的意識。
- 最近 H37 生活技能導航程式驗證：Full Native #117 與 Android validation #568 均成功；這只證明該版本建置／自動測試通過，不代表遊戲美術、模擬器或 TANK5 真機品質已驗收。
- H36.2 實際畫面仍被使用者判定不合格；主線下一步仍是完成正式純 2D 美術與可玩的雨港首章。
- 完整 GPT 接手提示詞：[GPT_START_HERE.md](docs/GPT_START_HERE.md)。

- **H38.2 驗證狀態：** Android validation #601 / `50625317760` 在 Android SDK 階段因後續文件提交造成的 workflow concurrency 而 cancelled，非程式測試失敗；目前應用程式程式碼的可確認成功證據仍是 Full Native #117 與 Android validation #568。最新分支 Actions 必須由接手 GPT 重新查詢。

- **本輪最新文件驗證：** Android validation #614 / `50625553594`（最新 H38.2 branch HEAD `531f056`）目前 `in_progress`，正在安裝 Android SDK／NDK；尚未進入 APK build。這是文件更新後的驗證流程，結果待確認。

---

# H38.1 專案交接入口與自主學習方向

**NEON EDEN 是主遊戲。** 玩家未來可培養會自主提問、研究、記住經驗、反省修正並跨手機／電腦移動的 AI 隨行夥伴。完整 GPT 接手說明請先看 [GPT_START_HERE.md](docs/GPT_START_HERE.md)；自主學習技術規格見 [EDEN LINK 自主學習與共同成長引擎](docs/EDEN_LINK_AUTONOMOUS_LEARNING.md)。這些 AI 功能目前是規格，尚未實作。

最近 Full Native #117 與 Android validation #568 均已通過程式／建置驗證；**不代表遊戲美術已合格或 Emulator／TANK5 真機已驗收**。H36.2 實際畫面仍是不合格技術原型。

---

# H38 最新核心方向｜會自主學習、提問與共同成長的 AI 隨行夥伴

NEON EDEN 要培養的角色，未來應能主動發現自己不懂的地方、在合適時機問主人、研究授權資料、記住經驗、反省錯誤、測試更好的方法，並把經驗帶到手機與電腦。它不是只有聊天功能的 AI 皮膚。

完整人類／GPT 交接規格：[EDEN LINK 自主學習與共同成長引擎](docs/EDEN_LINK_AUTONOMOUS_LEARNING.md)。目前是已完成規格、尚未實作的長期目標；現有遊戲仍未通過美術驗收，不可宣稱這套 AI 已可用。

---

# H37.1 新增長期核心特色｜可培養、可跨裝置移動的 AI 隨行夥伴（2026-12-20）

- **使用者新決定：** 遊戲內培養的人物，未來可以接入 AI，協助管理手機和電腦；同一位角色能跟著使用者移動到其他裝置。
- **產品定位：** NEON EDEN 仍是主遊戲。AI 隨行夥伴是生活技能與角色養成的延伸，不是把遊戲變成工具 App，也不是單純加一個聊天視窗。
- **角色連續性：** 可培養人物有穩定 Companion ID、外觀、名字、性格、遊戲內專長、關係與使用者允許同步的記憶；換手機／電腦後仍是同一位夥伴，任務能在裝置間接續。
- **培養方式：** 透過同行、任務、對話、生活技能、信任與專長訓練，逐步解鎖規劃、檔案整理、資料搜尋、文書、技術診斷等角色專長。
- **跨裝置架構：** 之後分別提供 Android／Windows 等 Companion Endpoint；以 QR／一次性配對碼連結，安全同步角色身份、任務狀態和允許保存的記憶。Windows 端點只服務 AI 夥伴，不代表把 TANK5 Switch 原生模擬工具移植至 PC。
- **現實裝置能力：** 可在使用者分別授權後協助行事曆、提醒、使用者選定檔案、文件和工作流程；不宣稱無限制控制所有手機／電腦，遵守各作業系統的正式權限。
- **安全底線：** 本機優先、最小權限、逐台裝置配對、記錄每次操作、隨時撤銷；刪檔、安裝、付款、發送外部訊息或系統設定更動等高風險動作逐次確認；不暗中錄音／監控鍵盤，不接觸密碼、PIN、2FA、助記詞或私鑰。遊戲親密度或角色指令不會自動變成裝置授權。
- **實作狀態：** 目前完成產品規格與安全架構文件，Android AI 工具操作、Windows 端點、加密跨裝置同步都尚未實作。不能把文件規格說成已可使用功能。
- **正式規格：** [AI 隨行夥伴與跨裝置角色系統](docs/NEON_EDEN_PORTABLE_AI_COMPANION.md)；[生活技能與實用工具箱](docs/NEON_EDEN_LIFE_SKILLS_AND_TOOLBOX.md)。
- **開發優先順序：** 先把遊戲美術與核心冒險／生活系統做好，再建立遊戲內可培養夥伴，接著做單一裝置的唯讀／建議 AI，最後才做手機／電腦端點和跨裝置連續體驗。

固定交接規則：每次聊天結束更新本首頁、Progress、NEXT_CHAT_PROMPT、CHATGPT_HANDOVER、Master Prompt、工作紀錄與截圖紀錄，並回讀確認。

---

## H37 程式驗證快照（2026-12-20）

- **Full Native #116 / ID `50622193324`：** `in_progress`；Checkout、cache、Java 21、.NET 10 已成功，正在安裝 Android SDK／NDK；規則測試、Android Prepare、APK 編譯及上傳尚未開始。
- **Android validation #556 / ID `50622193343`：** 已觸發，當前仍在 pending，尚無測試結果。
- **涉及的 Android 導航原始碼：** MainActivity 首頁／生活技能工具區 commit `dc9758e`，NEON EDEN 生活技能二層選單 `329504c`，短橫向螢幕選單適配 `e2bfa07`，移除未確認圖示依賴 `cf1b091`。Full Native #116 將驗證目前分支內容。
- **AI 隨行夥伴：** 本輪完成產品規格、安全邊界及跨裝置外觀呈現設計；Android／Windows AI 執行端、工具權限橋接與加密同步尚未實作。
- Full Native #116 完成前不得把新首頁或選單標示為 build success；也沒有宣稱 Emulator／TANK5 真機 UI 已驗收。

---

# H36.3 實際畫面驗收不合格｜交付名稱與品質方向修正（2026-12-20）

- **使用者已實際安裝並提供 H36.2 畫面截圖；結論：不合格。** 畫面中的玩家／NPC 是圓形與長方形幾何佔位，背景只有深色底、雨線與水平色線，缺少完整街區、店面、建築、招牌、道具、角色細節和場景層次。
- **修正產品標示：** H36.2 只可稱「Android 操作骨架／規則驗證技術原型（Debug Prototype）」，不是完整遊戲、不是符合使用者美術方向的可玩產品。之前將它稱作完整可玩遊戲是錯誤交付判斷。
- **CI 成功的範圍：** Full Native #111 / `50619130863` 確實通過 JVM 規則測試、Prepare 引擎、ARM64 APK 編譯、APK 內容／簽章／16 KB ELF 對齊檢查和 artifact 上傳；這些只證明可編譯與自動測試成功，不證明美術品質、實際遊戲內容或真機遊玩品質。
- **美術方向重新鎖定：** 使用者提供的參考圖為唯一高優先級視覺基準；要求原創、高細節、統一風格的純 2D 像素城市美術。角色需完整 sprite，街景需有細節密度、建築／店面／街道物件、前後景遮擋、光影與雨夜材質，不能用幾何人形或空白背景冒充。
- **下一階段先完成一個高品質雨港街區**：先完成正式玩家、霧雀、季衡、黎醫師 sprite 和完整主街場景，再整合實際互動與任務流程；暫停以擴張資料模型／增加更多謎題作為主要進度的做法。
- **交付門檻：** 必須有實際 APK 擷取畫面、正式角色與場景素材、可連貫遊玩的第一章流程、存檔重載、Android Emulator 完整走關證據；TANK 5 真機／USB-C／Bluetooth 手把驗收另列。門檻未通過前一律只能稱技術原型。
- **驗收紀錄：** [H36.2 實際畫面美術與內容驗收失敗紀錄](docs/NEON_EDEN_H36_VISUAL_ACCEPTANCE_FAILURE.md)；[最新純 2D 美術規範](docs/NEON_EDEN_ART_DIRECTION_REFERENCE.md)。
- **APK 工件仍存在：** Full Native #111 debug APK artifact `17362949876`，但它只供開發者測試，不再作為已完成遊戲交付或品質通過證據。

固定交接規則：每次聊天結束都更新本首頁、進度、NEXT_CHAT_PROMPT、CHATGPT_HANDOVER、工作紀錄與截圖紀錄，並回讀確認。

---

# H36.2 最新交付｜第 09 號月台關卡與 APK 已完成（2026-12-20）

- Full Native #111 / `50619130863`：13 個工作步驟完整成功。
- [下載 H36.2 APK 工件](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50619130863/artifacts/17362949876)；Package `dev.nxnative.android.tank5`，versionName `0.1.2`，ARM64。
- APK SHA-256：`f2b9001e24270cf7e9f6c5bea109209056558495b68f162c76244f147dd3b255`；ZIP SHA-256：`718502c7bc4590e743e5b322215b5f72c550effa423a6bacbadeecb6a7777fb6`。
- `Platform09InteriorPuzzleJvmTest: PASS`；APK v2 signature verified；16 個 ARM64 函式庫符合 16 KB 對齊檢查。
- 最新操作修正：月台出生點不再落在出口互動範圍；觸控 Y 可使用醫療包。月台室內、解謎、車廂行走與四種結局都已包含在這版。
- 使用者指定的參考圖是 NEON EDEN 主美術最高優先級，規格見[美術方向基準](docs/NEON_EDEN_ART_DIRECTION_REFERENCE.md)。正式 2D 美術仍未整合。
- Android validation #506 因 concurrency 取消，不是測試失敗；沒有 Emulator／8849 TANK 5 真機截圖與完整走關驗收。

---
# H36.2 最新狀態｜月台操作修正與新 APK 驗證中（2026-12-20）

- Full Native #110 / `50618158235` 已完整成功，H36.1 artifact #17362907938 已可下載，但不含本輪最新小修正。
- 最新程式 commit `723ddd7a38087bc75d7f37ae053c3ca26d2b38b6`：月台出生點移出出口互動半徑；觸控 Y 醫療包按鈕補上。
- Full Native #111 / `50619130863`：規則驗證與原生 Prepare 引擎已通過，第 11 步 APK 編譯進行中；Android validation #506 / `50619130842` 因 concurrency 取消。新 artifact 尚未產生。
- 美術方向：使用者 2026-12-20 提供的參考圖為主視覺最高優先級；規格在 `docs/NEON_EDEN_ART_DIRECTION_REFERENCE.md`。原圖尚未存 repo；正式 2D 美術仍未整合。
- 尚無 Emulator／8849 TANK 5 實機走關與手把測試證據。

---
# H36.1 最新交付｜第 09 號月台關卡與美術方向鎖定（2026-12-20）

- Full Native #110 / `50618158235`：完整成功，13 個步驟全數通過。
- [下載 H36 APK 工件](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50618158235/artifacts/17362907938)；Artifact ID `17362907938`；App `0.1.2`，package `dev.nxnative.android.tank5`，ARM64。
- APK SHA-256：`9ad58808c6eb0e667c83d43a08aa0093899bc77021f09301599e115198914560`；Artifact ZIP SHA-256：`eb883824ea2e75c3b17d55f67fc873b09a3b2e5d09d6f3aa68fdd2bd69e244ed`。
- `Platform09InteriorPuzzleJvmTest: PASS`；APK v2 signature verified；16 個 ARM64 函式庫全部通過 16 KB 對齊檢查。尚未有 Emulator 或 TANK 5 真機運行證據。
- 使用者 2026-12-20 提供的畫面參考圖已成為 NEON EDEN 主美術方向最高優先級；規格見[NEON EDEN 美術方向基準](docs/NEON_EDEN_ART_DIRECTION_REFERENCE.md)。第 09 號月台玩法見[關卡說明](docs/NEON_EDEN_PLATFORM09_INTERIOR.md)。正式美術尚未整合，幾何佔位仍待替換。
- 第 09 號月台新增獨立室內、三組解謎、車廂碰撞與可行走列車，v5 加密存檔兼容 v3／v4。
- Android validation #476 因併行取消而非測試失敗或通過。下一步是 Emulator／8849 TANK 5 實機完整走關、控制器測試及正式 2D 美術資產。

---
# H36 最新進度｜第 09 號月台室內與列車關卡（2026-12-20）

- **最新完整建置：** Full Native #110 / ID `50618158235`：第 9 步「遊戲規則與 NEON EDEN 世界驗證」已 **success**；第 10 步「原生 Prepare 引擎」已 **success**；第 11 步完整 ARM64 APK 編譯仍在 `in_progress`，內容驗證及 artifact 上傳尚未完成。
- **最新 Android validation：** #476 / ID `50618158142` 在 Android SDK 安裝階段被取消（concurrency cancel-in-progress），不是測試失敗，但也不算通過；目前以 Full Native #110 第 9 步成功作為規則驗證證據。前面的 #104／#108 與 #470／#474 同樣是併行工作流程取消。
- **上一個成功 APK：** Full Native #97 / artifact `17362606013`（App version 0.1.2）。它早於 H36 月台更新，不能當成包含本輪新內容的 APK。
- **第 09 號月台新增：** 入口後可進入獨立室內；A/C 電源接通、B 電源斷開；時鐘校準至 00:07；取回三段記憶片段；三項完成才可打開車門，並實際步行穿過列車車廂，到深處記憶核心選擇四種結局。入口不會直接跳出結局面板。
- **防繞關卡：** 車廂未解鎖前使用完整車體碰撞，阻擋側面、垂直或斜向繞過封鎖。
- **存檔：** 加密存檔升級 v5；保留 v3／v4 讀取與遷移，保存解謎狀態、月台所在區域及離開時的雨港位置。
- **控制器：** A 互動／確認；B 返回／取消（在月台內返回雨港）；X／肩鍵攻擊；Y 使用醫療包；Start／Menu 開啟主選單。觸控 B 返回、X 攻擊。
- **新增驗證：** `Platform09InteriorPuzzleJvmTest` 測試門檻、開關邏輯、時鐘循環、記憶片段去重、存檔往返及損毀資料拒絕。本機 JVM 測試已輸出 PASS；#110 仍需完成雲端完整建置。
- **玩家導覽：** [雨港第一章](docs/NEON_EDEN_H35_RAINPORT_PLAYABLE_CHAPTER.md)；[第 09 號月台完整玩法與限制](docs/NEON_EDEN_PLATFORM09_INTERIOR.md)。
- **本輪程式提交：** 月台／車廂與解謎模型提交分別見 `7540963`、`477b5fd`、`004c23c`、`28d0a38`、`d8e823a`、`e2f3720`、控制器修正 `8b76c2f`；CI workflow 更新 `a80ce2c`。
- **尚未完成的證據／品質：** 尚無 Android Emulator 實際走關 PNG／影片、尚無 8849 TANK 5 USB-C／Bluetooth 手把真機驗收；人物、NPC、建築與月台仍使用 Canvas 幾何佔位，正式高精度純 2D sprite／tilemap／分層遮擋／逐方向動畫仍待完成。

固定交接規則：每次聊天結束都更新本首頁、NEON_EDEN_PROGRESS、NEXT_CHAT_PROMPT、CHATGPT_HANDOVER、工作紀錄與截圖證據紀錄，並回讀確認。

---

# H35.3 最新建置進度（2026-12-20）

- Full Native run **#97 / ID `50616177424`**：規則驗證 step 9 **success**；Native Prepare engine step 10 **success**；完整 TANK5 APK 打包 step 11 **in_progress**；APK 內容驗證 step 12、上傳 step 13 尚未開始。
- CityLord／CareerMorphology／HybridEconomy／EclipseJunction／RainportMissingSeven 等規則與 JVM 測試已在 step 9 一起通過。
- 新版 APK 尚未產生或上傳；只有 step 13 完成並查到 artifact 後才能交付下載。
- Android validation run #440 cancelled，並行取消；不覆蓋 Full Native #97 已成功的 step 9 測試證據。
- 最新功能修正 commit `68818fe08349738a4848cf16c59af51c14c4a558`；最新文件分支 HEAD 請新聊天重新查詢。
- Emulator 走關截圖／錄影、TANK5 USB-C／Bluetooth 實機測試、高精度 2D sprite／tilemap 仍未完成。
- 第 09 號月台目前只有外部入口與四結局面板；室內探索／車廂／環境謎題仍待製作。

[雨港第一章玩家版介紹](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_H35_RAINPORT_PLAYABLE_CHAPTER.md) · [下一聊天提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md) · [工程交接](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)

---

# H35.2 最新驗證更新（2026-12-20）

- 最新遊戲程式修正提交：`68818fe08349738a4848cf16c59af51c14c4a558`；本次文件更新後的 branch HEAD 會再往前推進，接手時請重新查。
- Full Native run **#97 / 50616177424**：硬體身分與 NEON EDEN 世界規則驗證 step 9 **success**；包括 CareerMorphology、CityLordExile、HybridEconomy、EclipseJunction 與 RainportMissingSeven 任務 JVM 測試。現在正在執行 **Build the real Android Prepare engine**（step 10）；APK build／verify／upload 尚未開始。
- Android validation run #440 / 50616177538：因並行工作流程取消（cancelled），不是測試失敗；目前可用的規則驗證證據以 Full Native #97 的 step 9 success 為準。
- **目前還沒有新版 APK artifact**；必須等 #97 後續 APK 打包、內容驗證及上傳完成，才能提供下載。
- 尚無 Emulator 實際遊戲截圖／錄影及 8849 TANK5 真機驗收。
- 第 09 號月台僅外部入口和四種結局選擇面板；獨立室內探索場景／車廂／環境謎題未完成。
- Canvas 人物、NPC、建築尚有幾何佔位；正式高精細純 2D sprite／tilemap／動畫未完成。

[雨港第一章玩家版介紹](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_H35_RAINPORT_PLAYABLE_CHAPTER.md) · [下一聊天提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md) · [交接紀錄](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)

---

# H35.1 驗證修正與最新交接補充（2026-12-20）

- 前一輪 Full Native #95（ID `50615919199`）實際失敗於 `CareerMorphologyProgressionJvmTest`：測試錯把前往 Ashenwake 神經治療診所當成「跨城職業走私路線」，與隱藏職業不得轉成一般城市職業的規則衝突。
- 已新增 `CareerMorphologyProgression.travelToCity(...)`，把一般城市旅行與職業走私路線分開；一般旅行只變更所在城市，不授予職業、不替代四階段走私，也不會繞過跨城職業試煉限制。
- 已將治療測試改為一般驗證旅行，並新增回歸測試：只有一般旅行不能解鎖跨城職業試煉。
- 修正提交：`c6dbbe4500387021750ce7e0b82014d8ff66f470`（模型）及 `68818fe08349738a4848cf16c59af51c14c4a558`（測試；本次修正後 HEAD）。
- 新版 Full Native #97（ID `50616177424`）與 Android validation #440（ID `50616177538`）最後查詢皆為 `in_progress`；Full Native 當時在 Android SDK 安裝，validation 當時也在 Android SDK 安裝。必須接手時重新查 Actions。
- **第 09 號月台的實作範圍：** 已完成外部入口的線索解鎖與四種結局選擇面板；尚未做可自由探索的月台內部場景、車廂和三個實體環境謎題。不可宣稱整個月台關卡已完成。
- **畫面美術限制：** 玩家／NPC／建築仍有 Canvas 幾何佔位；正式高精度 2D sprite／tilemap／動畫和 Emulator 實際畫面仍未完成。

[玩家版雨港第一章介紹](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_H35_RAINPORT_PLAYABLE_CHAPTER.md) · [下一聊天提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md) · [完整交接](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)

---

# NEON EDEN 最新進度 H35｜雨港第一章進入可操作原型（2026-12-20）

> **新聊天接手規則：先讀本段，再讀「下一聊天提示詞」與「完整交接」。不得要求使用者重述需求。每次聊天結束，必須把本次實際變更、進度、CI 結果、未完成事項與下一步同步更新到本專案首頁 README。**

## 給玩家看的進度

**作品方向：** 原創純 2D 賽博龐克生活冒險 RPG。人物走成熟、精緻、接近《Cyberpunk 2077》氣質的 2D 角色設計；城市以等角／斜俯視 2D 呈現。絕不使用 3D 或 2.5D。畫面採極簡 HUD，優先支援實體搖桿。

**本次新增的雨港內容：**
- 探索畫面移除常駐任務卡、資源數字清單、標題橫幅與派工大按鈕；主畫面只留小型生命值。
- 實體遊戲控制器連線時隱藏虛擬觸控控制；觸控模式使用低干擾移動盤與 A／B／X 圖示。
- Start／Menu 開啟簡潔選單；生活派工收進選單，不再佔據探索畫面。
- 雨港主線「第七分鐘失蹤」加入證據狀態、事件去重與四種結局；加密本機存檔升級到 v4，舊 v3 可讀取並在下次保存時遷移。
- 現有資料終端可取得技術證據；完成診所補給後可取得病患監測證據；向季衡購買轉運票可取得貨運帳本證據。
- 港邊新增手動釣魚流程：拋竿、等候魚訊、在時限內收竿；成功可取得額外身份牌線索。
- 取得至少一條核心證據後，舊地鐵的第 09 號月台入口才會顯現；玩家要自己走到入口，不用任務箭頭。可選擇公開廣播、交給診所、交給地下檔案商或自行封存，選擇會寫入本機任務存檔並影響後續 NPC 對話。

## 真實工程狀態

- 開發分支：`tank5/9400e-g720mc12-foundation`
- 本次目前可見分支 HEAD：`5b2efd19fa1d389fda04ccdb9cdd1b074037be1b`
- 主要遊戲程式：`android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java`
- 任務狀態模型：`android/app/src/main/java/dev/nxnative/android/RainportMissingSevenMission.java`
- 任務 JVM 測試：`android/app/src/jvmtest/java/dev/nxnative/android/RainportMissingSevenMissionJvmTest.java`
- CI 已加入任務 JVM 測試；城主反攻測試期待與神機錯亂負荷規則也有針對性修正。

## 驗證狀態（最後查詢快照）

- Full Native ARM64 APK run **#95 / 50615919199：in_progress**，當時仍在 .NET SDK 安裝階段；尚未進入規則測試、Android APK 編譯與 APK 上傳。
- Android ARM64 validation run **#429 / 50615919169：in_progress**，當時仍在 Checkout 階段；尚未完成硬體驗證、Gradle build 或 APK 上傳。
- 上述是最後一次查詢快照；新聊天必須重新查 Actions，不能沿用狀態。
- 尚無本次版本的 Emulator 實際截圖／錄影，也沒有 8849 TANK5 真機搖桿測試證據。
- Canvas 中的人物與建築仍含幾何佔位圖形。高精度 2D 角色、正式 sprite atlas、tilemap、方向動畫仍待製作。先前生成圖只屬概念稿，不是實際遊戲畫面。

## 玩家可查看的文件

- [雨港第一章：第七分鐘失蹤（人類可讀玩法介紹）](docs/NEON_EDEN_H35_RAINPORT_PLAYABLE_CHAPTER.md)
- [完整下一聊天提示詞](docs/NEXT_CHAT_PROMPT.md)
- [完整工程交接](docs/CHATGPT_HANDOVER.md)
- [UI／2D 美術規格](docs/TANK5_CYBERPUNK_UI_SPEC.md)
- [截圖與實機證據紀錄](docs/NEON_EDEN_SCREENSHOT_LOG.md)
- [本次工作紀錄](docs/WORKLOG/2026-12-20-neon-eden-h35-first-playable-chapter.md)

## 下一階段

1. 重新查 run #95／#429；修正所有測試或編譯問題，拿到真實 APK。
2. 以 Android Emulator 實際啟動雨港，測主線三條證據、釣魚、第 09 號月台、四種結局、存檔重載與極簡 HUD。
3. 驗證 USB-C／Bluetooth 控制器連線、選單導覽、隱藏觸控按鈕和斷線恢復；模擬器與 TANK5 真機分開記錄。
4. 製作高精細、成人比例、成熟賽博龐克氣質的原創純 2D 角色與場景資產，逐步替換幾何佔位畫法。
5. 擴展雨港生活技能：釣魚深化、採集／打撈、種植、料理、工坊製作、NPC 日常作息與更多章節分支。
6. 不破壞 TANK5 Native Switch 工具、既有 G1-a 內容、加密本機存檔與 Local CRED／World 資產隔離。


[雨港第一章玩法介紹](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_H35_RAINPORT_PLAYABLE_CHAPTER.md) · [下一聊天提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md) · [工程交接](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)

---

# H34.2 CI 失敗根因與修正（2026-12-20）

- Full Native run #83（ID `50614475295`）最終 `failure`；失敗發生在 `Validate TANK 5 hardware and NEON EDEN world rules` 的 `CityLordExileProgressionJvmTest`，沒有進入原生 Prepare／Gradle APK build。
- 失敗原因：測試在「沒有進行中的 counter-siege 時嘗試奪回城市」的情境使用 `expectIllegalArgument`，但領域模型正確拋出 `IllegalStateException`（目前流程狀態不允許），所以測試的例外類型期待錯誤。
- 已修正測試：`android/app/src/jvmtest/java/dev/nxnative/android/CityLordExileProgressionJvmTest.java`，只把該斷言改成 `expectIllegalState`；沒有修改或放寬 CityLordExileProgression 遊戲規則，也沒有刪除測試。
- 修正提交：`a2454dd5619af603a81d60a169c3cee946471f3a`。目前尚未取得這個修正提交的新 CI 執行結果；必須在接手時確認 Actions 是否已觸發並讀取結果。
- Validation run #389（ID `50614475380`）已 `completed / cancelled`，未完成測試；不得當成通過。
- HUD 程式修改仍是 source commit `d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`，尚未通過這次完整 APK 流程。
- 雨港 G1-b 關卡設計：[第七分鐘失蹤](NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md)，目前是設計文件，尚未實作。

[最新交接與下一步](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md) · [UI／美術規格](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/TANK5_CYBERPUNK_UI_SPEC.md) · [雨港 G1-b 關卡設計](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md)

# H34.1 最新 CI 狀態校正（2026-12-20）

- Full Native APK run #83（ID `50614475295`）：最新查詢仍為 `in_progress`；Job 正在安裝 native build prerequisites，尚未進入 NEON EDEN／APK 編譯步驟，不能宣稱通過。
- TANK5 validation run #389（ID `50614475380`）：已變為 `completed / cancelled`；驗證 job 在 Android SDK 安裝步驟遭取消，沒有完成 NEON EDEN 規則測試。不可把它寫成 pending 或 success。
- 這兩個狀態是本次最新查詢快照；接手時要重新查 GitHub Actions，不得假設仍是同一狀態。
- 新增雨港 G1-b 第一章關卡設計：[第七分鐘失蹤](NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md)。文件定義三種調查路徑、四種處理結局、NPC／生活系統後果及驗收條件；目前只是設計，遊戲程式尚未實作。

最新工作文件（開發分支）：[下一聊天提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md) · [極簡 HUD／美術規格](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/TANK5_CYBERPUNK_UI_SPEC.md) · [雨港 G1-b 關卡設計](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md) · [工作交接](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)

# H34 最新進度（2026-12-20）— 極簡 HUD 已進 Android 原始碼

- **已提交 Android 程式修改**：`NeonEdenCanvas.java` 的探索 HUD 已縮到小型生命值；移除常駐任務卡、資源清單、標題橫幅、派工按鈕、說明文字。
- **觸控模式**：透明圓盤＋A／B／X 圖示；選單小圖示開啟本地派工面板；觸控 hitbox 已同步更新。
- **實體控制器**：程式新增 Android InputDevice 檢查，識別非 virtual 的 SOURCE_GAMEPAD／SOURCE_JOYSTICK，偵測到時隱藏虛擬控制；原有按鍵／搖桿軸路徑保留。
- Source commit：`d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`。
- **CI 尚未完成**：完整 ARM64 APK run #83（ID `50614475295`）in_progress；規則驗證 #389（ID `50614475380`）pending。
- **尚未完成**：Emulator 實際 PNG／錄影、TANK5 USB-C／Bluetooth 真機驗收、主選單改造、正式 2D sprite／tilemap／角色動畫。
- **美術升級**：規格更新為成熟賽博龐克氣質、高精細手繪／數位繪製純 2D 人物，不用粗糙像素小人或幾何色塊充當最終美術。場景需有分層、遮擋、雨光反射、冷暖光和生活細節。
- 下一步：先確認 Actions #83／#389，取得 emulator 實際畫面證據，驗證搖桿自動隱藏／斷線恢復，再開始正式 2D 美術資產管線。

[最新接手提示詞](docs/NEXT_CHAT_PROMPT.md) · [UI／美術規格](docs/TANK5_CYBERPUNK_UI_SPEC.md) · [實際畫面證據紀錄](docs/NEON_EDEN_SCREENSHOT_LOG.md) · [交接紀錄](docs/CHATGPT_HANDOVER.md)

# H33 最新進度覆蓋：純 2D 人物方向與控制器優先極簡 HUD（2026-12-20）

- 最新需求：人物要有《Cyberpunk 2077》成熟賽博龐克人物氣質，但改為原創純 2D；UI 再減少、操作簡單直觀、支援實體搖桿、不要常駐大量提示。
- 已完成：本聊天產生一張 2D 霓虹城市概念圖，確認視覺方向可往成熟賽博龐克人物、等角 2D 城市推進。這是概念稿，不是遊戲實機畫面或程式資產。
- 新增規格：探索畫面至少 90% 留給世界；地圖預設收起；技能列僅戰鬥／主動呼叫時顯示；取消常駐任務卡、距離數字、資源列表、按鍵圖例、派工入口、漂浮提示；互動最多一個短提示。
- 控制器：USB-C／Bluetooth；左搖桿移動、A 互動／確認、B 返回、Start／Menu 選單；控制器連線後預設隱藏虛擬控制，斷線恢復；選單支援搖桿焦點；攻擊與技能可自訂。
- 尚未完成：上述 HUD 改造尚未進入 Android 原始碼；尚未完成控制器切換的 Emulator／TANK5 真機驗收；純 2D 正式 sprite、tilemap、動畫尚未完成。
- 工程下一步：先盤點並實作 Canvas HUD 減法與 controller-first 切換，再建立 2D sprite／tilemap pipeline；保留原生 Switch 工具、G1-a 任務與 H29 派工。

[最新完整交接與實作順序](docs/NEXT_CHAT_PROMPT.md) · [極簡 HUD 規格](docs/TANK5_CYBERPUNK_UI_SPEC.md) · [概念圖／實機截圖證據界線](docs/NEON_EDEN_SCREENSHOT_LOG.md)

# TANK5 Native Optimizer — NEON EDEN H32 最新交接（2026-12-20）

## 本次聊天完成

NEON EDEN 的畫面方向已明確改為 **純 2D**，不做 3D／2.5D。參考 RO、Tree of Savior 的 2D RPG 角色／場景美術質感，以及 Fallout 2 的等角構圖和廢土環境敘事。HUD 要簡潔，避免免洗手遊式大量常駐按鈕、資源面板與提示。

遊戲核心也加入瑪奇式生活沉浸：玩家可手動移動探索，採集、釣魚、種植、料理、製作、演奏、營火分享料理、照護賽博寵物、攝影、住宅布置、擺攤和跑商隊；NPC 有日常行程、關係與記憶。24 小時派工只是補充，不取代手動生活玩法。

## H32 專案文件

- [完整專案實際盤點與交接](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_H32_PROJECT_AUDIT_AND_HANDOVER.md)
- [純 2D 美術、極簡 HUD、六城 18 職業](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_VISUAL_DIRECTION_SIX_CLASSES.md)
- [可移動探索與生活世界系統](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_H32_LIVING_WORLD_LIFE.md)
- [最新進度看板](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_PROGRESS.md)
- [下一聊天完整提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md)
- [完整聊天交接](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)
- [H32 工作紀錄](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/WORKLOG/2026-12-20-neon-eden-h32-2d-living-life.md)

## 目前真實狀態

| 項目 | 狀態 |
|---|---|
| Android RPG 入口與雨港 Canvas 原型 | 已有；Canvas 畫面仍為幾何佔位 |
| H29 24 小時本地派工與加密存檔 | 已有原始碼 |
| 六城 18 職業、神機錯亂、城主反攻規則 | Java 領域模型與 JVM 測試 |
| 純 2D 正式 sprite／tilemap／動畫 | 尚未完成 |
| 精簡 HUD | 尚未完成 |
| 釣魚、採集、園藝、料理、演奏、營火、商隊等生活實際玩法 | 規格完成，尚未接入 Android |
| Android Emulator 截圖／TANK5 真機驗收 | 尚未完成 |
| ICP Canister／Nexus 網站／全球帳號 | 尚未建立 |

## 下一步

先精簡現有 Canvas HUD，再做雨港純 2D tilemap 和角色／NPC sprite，接著實作釣魚、採集、種植、料理、工藝和營火社交，完成可玩的生活街區垂直切片。之後才擴展六城與鏈上多人世界。

---

# 最新開發交接 H29｜本地 24 小時派工已接入 Android 原型

目前唯一工作分支：`tank5/9400e-g720mc12-foundation`。Android 程式與最新 NEON EDEN 進度以開發分支為準，不要把 main 當成最新程式碼分支。

- [H29 唯一下一聊天提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md)
- [H29 交接紀錄](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)
- [H29 可驗證進度看板](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_PROGRESS.md)
- [H29 本地派工實作](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_LOCAL_DISPATCH_IMPLEMENTATION.md)
- [Debug 簽章與存檔安全提醒](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/TANK5_DEBUG_SIGNING_AND_SAVE_SAFETY.md)
- [H29 工作紀錄](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/WORKLOG/2026-12-20-neon-eden-h29-local-dispatch.md)

H29 已把 24H 派工 UI 接入 NeonEdenCanvas，新增 LocalDispatchLedger 與獨立加密存檔 slot；目前 Starter-only。**Full Native run #63 已 completed / success**，真正 Prepare engine、完整 ARM64 APK、16 KiB ELF alignment、zipalign、apksigner 與 artifact upload 全部通過。 [下載 APK artifact](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206/artifacts/17358637987)；APK SHA-256：`8dcc376d73bef25de100ed7fc216eaa6d32103fef073d727b47d8e46ed479b4d`。仍無 Android Emulator PNG 或 TANK5 真機驗收。

![本地派工 UI 設計示意（非遊戲實機截圖）](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/neon-eden-local-dispatch-panel.svg)

---

<div align="center">

![TANK5 Cyberpunk Forge](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/tank5-cyberpunk-overview.svg)

![掌上主機體驗流程](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/tank5-console-experience.svg)

# TANK5 原生最佳化器
### TANK5 Native Optimizer · Cyberpunk Forge

**8849 TANK 5／Dimensity 9400e 專屬 Android 手機端 Switch 原生遊戲平台**

[掌上主機體驗流程圖](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/assets/tank5-console-experience.svg) · [完整產品規格](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/TANK5_CYBERPUNK_UI_SPEC.md) · [開發交接與最新提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)

</div>

---

# 歷史交接快照 H21｜2026-12-20

**新聊天請先從以下文件接手（所有連結明確指向唯一開發分支）：**

- [唯一完整下一聊天提示詞 H21](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md)
- [最新交接紀錄 H21](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)
- [可驗證進度看板 H21](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_PROGRESS.md)
- [H21 工作紀錄](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/WORKLOG/2026-12-20-neon-eden-h21-handover-verification.md)
- [遊戲實際畫面證據紀錄](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_SCREENSHOT_LOG.md)

## NEON EDEN：AFTERLIGHT 最新真實狀態

- **方向：**以《Cyberpunk 2077》的開放城市沉浸感、角色自由構築和任務自由度作為高層次標竿，重新創作成原創 2D 斜俯視／等角 2.5D Android RPG；不移植、不拆包、不複製原作受版權保護內容。
- **已存在原始碼：**G1-a 獨立 NeonEdenActivity／Canvas、雨港手動移動、三位 NPC、資料終端、補給商店、診所支線、簡易巡邏機械與本機存檔。
- **目前限制：**Canvas 美術仍是幾何佔位；完整 15–25 分鐘 G1-b 章節、正式 sprite／動畫、敵人 AI／Boss、正式物品系統都未完成。
- **APK CI：**[Full Native run #30 成功](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048)，source commit e4be15319f1fb57324ef553c017efd9380914de2，artifact 17355757397，0.1.2 ARM64 Debug。CI 成功不代表 TANK5 真機驗收。
- **真實遊戲畫面：**目前沒有 Android 執行 screenshot PNG，也沒有 TANK5 真機截圖；首頁 SVG 是資訊圖，不是遊戲截圖。

## 使用者已確認的玩法硬規則

玩家手動探索、不做自動走路或掛機；劇情導師與試煉解鎖職業，包含行商師；怪物有特色刻印卡、Boss 卡極稀有；六城各有特色 Boss、公會攻城與城主制度；裝備沒有耐久、修理、折舊或死亡掉落；城市轉蛋與 +1～+12 強化只用遊玩取得的 CRED，絕不直接或間接付費；+9 以上可能爆裂單件裝備，已登錄衣櫃的外觀保留，成功後出現薄型發光膜。

**收益目前優先採 X 推廣＋玩家自願直接 ICP 支持**，不經遊戲代收、不抽佣、不提供遊戲權益回饋。尚無已核驗收款資料或實際 ICP 收入。






---

# 最新大型玩法：六城領主戰、公會攻城與反通膨經濟

![NEON EDEN 六城領主戰、六座城市 Boss、城主稅收與經濟平衡設計示意圖（非實機截圖）](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/neon-eden-six-city-siege-economy.svg)

**最新規格已整理：** 六座城市各有獨特商業、Boss、Boss 刻印與攻城地形；公會以三階段攻城爭奪 7 天城市治理權，城主可從 NPC 商店服務稅取得遊戲內稅收分配。城主所得不是 ICP，不可兌現。

**經濟規則：**
- 裝備沒有耐久、修理費、折舊或死亡掉落，玩家可以長期珍藏自己的裝備。
- 稀有／傳奇／神話物品與 Boss 卡低供給、掉落規則公開、有綁定碎片保底；不賣掉率。
- CRED 由有限任務／事件產生，以製作、鑲嵌、義體校準、消耗品、交通、商隊、城市建設和攻城後勤等真正 Sink 控制通膨。
- 稅收分配只是轉移，不能冒充貨幣消耗；基金支出到系統服務才是 Sink。

完整規格：[六城攻城與反通膨經濟](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md)。

## 本階段真實進度

- G0：六城、Boss、公會攻城、城主稅收、稀有供給與經濟平衡已完成文件化。
- G1-a：TANK5 首頁入口、獨立 NeonEdenActivity／Canvas、三位 NPC、季衡有限庫存補給攤、黎醫師診所支線、CRED／藥包／彈藥／轉運票與本機保存已存在原始碼；完整 G1-b 垂直切片仍未完成。
- 實機圖片：目前仍沒有 NEON EDEN RPG 實機截圖；本圖是設計資訊圖，不能當成遊戲畫面。


## 第一階段收入模式｜X 推廣＋ICP 自願直接支持

**目前優先不是玩家市場抽佣，而是開發者在 X 分享真實遊戲進度，喜歡作品的玩家自願用自己的 ICP 錢包直接支持開發者自有錢包。** 不由遊戲代收、不託管、不代轉、不抽佣、不提供遊戲內商品／徽章／裝備回饋。收款地址需先核驗主網、格式和控制權，並完成小額測試才可公開；目前尚未有已驗證收款地址或入帳數據。

玩家裝備交易、怪物卡與 Boss 卡市場仍是長期遊戲玩法；第一版先用不兌現 CRED mock market，真實 ICP 交易及平台佣金暫緩。


## 城市轉蛋規則｜純遊戲幣，不是付費項目

每座城市的轉蛋機只消耗玩家透過正常遊戲賺取的 CRED。**不出售 CRED、抽數或轉蛋券，不可用 ICP／現金／付費會員／付費通行證／付費禮包間接取得抽數。**轉蛋只提供外觀；城主分成也是不可兌現的遊戲內 CRED。即使是非付費玩法，仍會主動公開獎池、機率與保底，作為公平承諾。

完整規格：[六城轉蛋、外觀衣櫃與臨界強化](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md)。



## 最新原生原型與 CRED 玩法邊界（2026-12-20）

![NEON EDEN G1 原生原型進度資訊圖（不是遊戲畫面）](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/neon-eden-progress-dashboard.svg)

G1-a 原始碼已有三位 NPC、季衡補給商店（有限庫存醫療包／彈藥／轉運票）、黎醫師診所補給支線、CRED 扣款／任務報酬和本機保存。**完整 ARM64 原生 APK run #30 已成功**，包含真實 Prepare engine；artifact ID 17355757397。尚未 TANK5 真機驗收，亦尚無實際遊戲 screenshot PNG。

**六城轉蛋與裝備強化不是付費項目：** 只使用玩家正常遊玩取得的 CRED；不出售 CRED／抽數／強化次數／保護符，不接受台幣、信用卡、Google Play、ICP 或其他代幣，也不允許付費禮包／通行證間接贈送。城主分成只是玩家已消耗 CRED 的遊戲內重新分配。詳細規格見 [六城轉蛋／衣櫃／強化](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md)。

- [G1 工程盤點](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_ENGINEERING_AUDIT.md)
- [run #30 完整原生 APK CI](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048)
- [下一聊天完整交接提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md)
- [H20 最新交接](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)

## 最新交接入口｜新聊天請先讀這裡

![NEON EDEN 開放城市 RPG 設計示意圖（非實機截圖）](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/neon-eden-city-rpg-direction.svg)

**下一個 ChatGPT 聊天請先讀獨立完整提示詞：** [NEXT_CHAT_PROMPT.md](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md)。裡面包含固定產品範圍、最新 RPG 方向、已完成／未完成、CI 證據、下一階段 G1 任務和每階段強制交接清單，避免新聊天只讀到過期歷史資訊。

- [最新交接提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md)
- [完整遊戲系統規格（職業、行商、刻印、六城）](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md)
- [六城領主戰、城主稅收與反通膨經濟](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md)
- [X＋ICP 自願支持模式](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_CREATOR_SUPPORT_MODEL.md)
- [真實遊戲圖片／截圖證據](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_SCREENSHOT_LOG.md)
[收益策略與 ICP 商業化報告](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_MONETIZATION_PLAN.md)
- [最新 H20 交接紀錄](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)
- [原創 2D 開放城市 RPG 詳細設計](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_CITY_RPG_DIRECTION.md)
- [可驗證進度看板](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_PROGRESS.md)

- [完整玩法系統：職業、行商、怪物卡、六城攻城](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md)
- [六城領主戰、城主稅收與反通膨規格](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md)
- [真實遊戲圖片／截圖證據紀錄](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_SCREENSHOT_LOG.md)
- [最新六城經濟階段工作紀錄](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/WORKLOG/2026-12-20-neon-eden-six-city-siege-economy.md)

---


---

## 這是一個什麼工具？

這是讓 8849 TANK 5 在 Android 手機上匯入、準備、管理並執行使用者自己合法取得之 Nintendo Switch 遊戲備份的原生遊戲平台。

它不是一般手機清理器，也不是單純的檔案副檔名轉換器。以 Valhall Native／Peanuts Native 原生 Android 遊戲執行環境為核心，搭配手機端原生匯入器、Prepare engine、Vulkan 診斷、遊戲管理與控制器支援。

## XCI／NSP 手機遊玩路徑

原生程式層已有以下能力，但手機首頁的操作入口仍有缺口：

- 原生 JNI 匯入器註解列出 NSP／XCI／NSZ／XCZ → .nup，並有 probe、writeNup、extractExefs。
- 未壓縮 NSP／XCI 有 direct dump-folder／nsp-direct.tsv 路徑。
- **目前單一 XCI 檔案尚未完成首頁選檔匯入 UI**；現有 Add game 入口主要是資料夾、.nup 或 .nsp。這列為下一個 P2 開發任務。
- Android 手機端原生 Prepare engine。
- 實體控制器、虛擬控制器、每款遊戲控制配置。
- 以使用者自己的遊戲資料與 `prod.keys` 運作；App 不內附遊戲、金鑰、韌體或 BIOS。

原生程式存在與雲端 APK 建置成功，不代表每款遊戲都已在 TANK 5 真機測試成功。啟動、畫面、聲音、搖桿、存檔與長時間穩定性都要逐款驗證。

## 重要功能進度

| 功能 | 目前狀態 |
|---|---|
| NSP／NSZ／XCZ 原生資料路徑 | 程式已有，待 TANK5 真機驗證 |
| XCI 原生處理能力 | JNI 層已有；單一 XCI 選檔 UI 尚未完成 |
| 手機端 Prepare／遊戲管理 | 原生流程已有，待真機驗證 |
| USB-C／Bluetooth 實體控制器 | 程式已有，待真機驗證 |
| 實體搖桿接入後自動隱藏虛擬按鍵 | 控制器修改版完整 APK CI 已成功；待 TANK5 真機驗收 |
| 虛擬控制器編輯與每款遊戲版面 | 上游功能已有，待 TANK5 介面整合與驗收 |
| App 多國語言 | 尚未完成；目前英文底稿與部分西班牙文 |
| App 繁體中文 | 已提交首頁新增遊戲卡與檔案類型選擇第一批 zh-TW；全 App 尚未完成 |
| 遊戲內語言 | 已有獨立遊戲語言處理，不等同 App 翻譯 |
| 懶人匯入與 GPT 式本機診斷 | 正在規劃／分階段開發 |

### 搖桿不遮擋畫面

Auto 模式目前已調整為：支援的實體控制器成功分配給遊戲玩家時，就自動隱藏虛擬按鍵；最後一支控制器離線後恢復。使用者仍可選擇 Auto／On／Off。最新程式修改尚待新一輪 APK CI 與 TANK5 真機驗收。

### 多國語言

App 介面語言和遊戲內語言分開。繁體中文與英文優先，後續擴展日文、韓文、簡體中文、西班牙文、法文、德文及巴西葡萄牙文。

### 懶人模式

目標操作：辨識 TANK5 → 選自己的遊戲檔 → 自動檢查資料／金鑰／容量 → 一鍵 Prepare → 開始遊戲 → 監測與安全救援。新手先看到「目前狀態、代表什麼、下一步」，專業技術細節可展開。

## TANK5 硬體目標

| 項目 | 規格 |
|---|---|
| 裝置 | 8849 TANK 5 |
| SoC | MediaTek Dimensity 9400e |
| GPU 家族 | Arm Immortalis-G720 |
| 核心數 | MC12 僅在 renderer／driver 明確回報時確認 |
| ABI | arm64-v8a |
| Package | `dev.nxnative.android.tank5` |

只顯示真實讀值；規格推定與未實測資訊分開標記。不捏造 FPS、GPU 溫度或遊戲相容率。

## 最近一次成功的完整原生 APK CI

<badge color="success">控制器修改版 CI 成功</badge>

- [GitHub Actions run #21](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593002252)（2026-12-20，控制器連線自動隱藏修改後完整建置成功）
- Artifact ID：`17352433479`；ZIP digest：`783067b2243d595554b1515d9e9332e95f2c1b519c068d58e7df1eef6549e98a`
- APK：`dev.nxnative.android.tank5`／`0.1.2`，142,077,466 bytes（約 136 MiB）
- APK SHA-256：`728afb3cf98462d871ae63d82d69588f4297029d29d38bf22cc6fa95e0135733`
- 驗證：真實 Prepare engine assets 存在、APK v2 簽章成功、zipalign 成功、16 個 ARM64 原生函式庫的 ELF LOAD segments 均為 `0x4000`（16 KB）。
- [開啟 run #21 並下載 APK artifact](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593002252)

這是 debug APK，不是正式 GitHub Release；尚未完成 TANK5 真機安裝、遊戲及 USB-C／Bluetooth 控制器測試。

## Cyberpunk Forge 視覺

午夜藍黑、電光青、紫光、琥珀提示、珊瑚紅危險狀態。圖形和霓虹只用來建立層級，操作文字及診斷資料以可讀性為優先。

## 開發入口

- [掌上主機體驗圖與各功能狀態](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/assets/tank5-console-experience.svg)
- [TANK5 開發分支 README（完整進度總表）](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/README.md)
- [Cyberpunk Forge 手機 UI 規格](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/TANK5_CYBERPUNK_UI_SPEC.md)
- [最新工作紀錄](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/WORKLOG/2026-12-20-console-experience-xci-controls-localization.md)
- [完整交接紀錄與新聊天提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)
- [完整原生 APK GitHub Actions](https://github.com/UUPIECENO/tank5-native-optimizer/actions/workflows/tank5-native-apk.yml)

## 安全政策

Android System Vulkan 為預設；MaliSX2 僅手動測試；PanVK 為實驗性，不自動啟用。使用者手動設定優先於 AutoTune。診斷資料以本機處理為優先，不自動上傳遊戲檔、金鑰或存檔。

---

**範圍固定：只開發 8849 TANK 5 Android 手機 App，不開發 Windows／PC 桌面版本。**

最新進度：控制器自動隱藏修改版完整 APK 已於 run #21 建置成功。首頁新增遊戲流程第一批繁中程式修改已提交；run #23 完整 APK 已成功建置（Artifact ID `17353201880`）。單一 XCI 選檔匯入 UI 尚未完成，已列為下一個重要 P2 任務。


### XCI 單檔匯入缺口

原生匯入器有 XCI API，但 MainActivity 的 Add game UI 目前沒有完整的單一 XCI 選檔與匯入流程。這是已確認的實作缺口，不應宣稱「XCI 已可從首頁直接匯入」。下一階段需完成 SAF 選檔、keys／容量／讀取檢查、原生處理、真實進度／取消／重試，並保留原始檔。


### 最新程式階段（run #23 已成功建置）

- I18n.java：已加入首頁新增遊戲流程第一批繁體中文詞條。
- MainActivity.java：首頁空遊戲卡與新增遊戲檔案類型選擇接入繁中；原有系統檔案選擇器與 Prepare 流程保留。
- [run #23 — zh-TW 第一階段完整 APK](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593888676)：已成功；Artifact ID `17353201880`；ZIP digest `sha256:99bc08ab27bdcd1c9ecc05994805dcfdeecc25748cd06c109fe53d07ca04bce9`。
- 單一 XCI 檔案尚未有完整首頁選檔匯入流程；下一步需完成 SAF 選檔、keys／容量／讀取檢查、原生處理與可取消進度。


---

# NEON EDEN：AFTERLIGHT｜賽博龐克 RPG × ICP 全球世界

![NEON EDEN 系統架構圖](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/neon-eden-icp-architecture.svg)

![NEON EDEN 遊戲探索與成長循環](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/neon-eden-game-loop.svg)

本專案新增一款規劃內建於同一支 TANK5 Android App 的原創 **2D 賽博龐克動作 RPG：NEON EDEN：AFTERLIGHT（霓虹伊甸：殘光）**。玩家會探索雨夜下城、玻璃花園、赤紅列車、記憶教堂和虛空核心；在有生活感的城市中與 NPC 建立關係、佈置房間、製作裝備、帶著夥伴冒險、解謎與挑戰多階段 Boss。

## 遊戲體驗
- **探索冒險：** 主線多章節、多結局方向，支線包含懸疑調查、人物故事、街區治理、機械寵物與秘密廣播。
- **生活感：** 個人房間、家具、收藏、夥伴、NPC 日常與關係、城市日夜／天氣／交通、夜食街、改裝店、黑市與街區事件。
- **角色成長：** 等級、職業、外觀進化、技能、夥伴、武器、裝備詞綴、套裝、製作與怪物圖鑑。
- **戰鬥：** 2D 即時動作、閃避反擊、技能、精英敵人、多階段 Boss、弱點和專屬掉落。
- **原創影音：** 高細節像素＋手繪光影、多層視差、霓虹雨城、原創 Synthwave／電子管弦樂、角色／武器／怪物／Boss 音效。

## 高評價作品研究
研究 Baldur's Gate 3、Disco Elysium、Stardew Valley、Outer Wilds、Hollow Knight、Hades、Cyberpunk 2077 的設計長處：多解法任務、NPC 關係、生活節奏、好奇心探索、互通地圖、Boss 讀招和故事回饋。只借鑑設計原則，不複製原作角色、地圖、劇情或音樂。

## ICP／DFINITY 全球共用世界與收益
先完成離線本機 RPG，再以 Internet Identity 和 ICP Canister 加入角色同步、好友、公會、全球非同步 Boss、排行榜與賽季。免費本體，收入以明碼標價外觀、基地裝飾、夥伴、賽季和劇情章節為主；玩家自持錢包自願付款，後端核驗 Ledger 後才交付。

**第一階段 ICP 收益模式是 X 推廣後玩家自願直接轉帳至開發者自有錢包，沒有遊戲內回饋。** 城市轉蛋和裝備強化只用遊戲內賺取的 CRED，不出售 CRED／抽數／強化／保護符，也不接受現金或 ICP 充值。目標是逐步支應 GPT 訂閱及必要營運費用，不保證盈利。私密錢包資料不放入公開 repo、APK 或前端。

## 目前實際進度（2026-12-20）
| 項目 | 狀態 |
|---|---|
| G0 世界觀、主線／支線藍圖、生活系統、UI、Steam 研究、ICP 架構、圖解與接手提示詞 | 文件已建立 |
| G1-a 雨港原生 Canvas 原型（三位 NPC／商店／診所支線／CRED） | Source 已存在；Full Native APK run #30 成功；真機待驗 |
| G1-b 完整任務、敵人 AI、背包、Boss、正式聲畫與 screenshot tests | 尚未完成 |
| G2 NPC、主支線、秘密探索與區域後果 | 尚未實作 |
| G3 生活、房間、夥伴、製作、進化 | 尚未實作 |
| G4 正式原創美術、動畫、音樂與音效／TANK5 真機 | 尚未實作／實測 |
| G5–G6 ICP 身分、同步、好友、公會、全球 Boss | 尚未實作 |
| G7–G8 ICP 測試網商城、主網營運與收入 | 尚未實作；目前沒有 ICP 收入 |

既有 TANK5 原生 App 完整 APK run #23 已成功（Artifact ID \`17353201880\`），但這不是 RPG 或 ICP 功能驗收，也不代表 TANK5 真機遊戲已測試。

完整內容請看 [TANK5 開發分支首頁與交接文件](https://github.com/UUPIECENO/tank5-native-optimizer/tree/tank5/9400e-g720mc12-foundation)，其中有完整主提示詞、Steam 研究、ICP 架構、進度看板與下一聊天 G1 指令。


---

## NEON EDEN 最新遊戲方向（2026-12-20）

NEON EDEN：AFTERLIGHT 已由一般刷怪型 RPG 規劃升級為**開放城市沉浸感的原創 Android 2D 賽博龐克 RPG**，原創城市 Vesper 霧環城。不是 Cyberpunk 2077 移植版，不拆包、不複製原作程式、角色、城市、任務、台詞、音樂、美術或 UI。

玩法包含城市自由探索、任務多解法、槍械／近戰、潛行、駭入、義體自由構築、派系／警戒、NPC 日常與記憶、公寓生活和選擇後果。離線本機主線先完成，ICP／DFINITY 全球同步、好友、公會、全球事件和自願付費內容後續加入。

詳細設計、進度和交接入口請看 [唯一 Android 開發分支](https://github.com/UUPIECENO/tank5-native-optimizer/tree/tank5/9400e-g720mc12-foundation)，尤其是 `docs/NEON_EDEN_CITY_RPG_DIRECTION.md`、`docs/NEON_EDEN_PROGRESS.md`、`docs/CHATGPT_HANDOVER.md`。

**每個階段必須詳細更新首頁、進度、Master Prompt、UI spec、Worklog、Handover、圖解與下一聊天完整提示詞。** G1-a 已有可建置原型，對應完整 ARM64 APK run #30 成功；但完整 G1-b 垂直切片與 TANK5 真機驗收未完成。設計文件不等於功能已完成。


---


## NEON EDEN 如何產生收益

![NEON EDEN 收益與 ICP 付款架構（設計示意，非已部署系統）](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/neon-eden-revenue-architecture.svg)

**第一階段真實 ICP 收益策略：X 推廣原創遊戲，喜歡作品的玩家自願直接轉 ICP 到開發者自有錢包，完全不換取遊戲內回饋。** 城市轉蛋／裝備強化另屬遊戲內玩法，只用正常遊玩取得的 CRED；不賣 CRED／抽數、不接受現金／ICP 充值、不兌現或上鏈。

### 付款分流
- Google Play 版本：依 Google Play 規定，數位商品原則上使用 Play Billing。
- Direct APK 版本：完成法規與安全審查後，才評估玩家自持 ICP 錢包付款。
- 兩種版本共用商品權益資料，但付款驗證器分開；不能在 Play 版內暗中導流外部 ICP 付款。

### 真實進度
收益策略、價格假設、付款架構與成本報告已完成文件化；商品目錄、商城 UI、Canister、錢包、Ledger 付款、退款、主網和實際收入均尚未實作。目標是逐步支應 GPT 與營運成本，不保證獲利。


- [收益策略與 ICP 商業化完整報告](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_MONETIZATION_PLAN.md)
- [收入／付款架構圖（設計示意，非已部署系統）](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/neon-eden-revenue-architecture.svg)
- [收益階段與進度](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_PROGRESS.md)



---

# 最新開發交接 H24｜2026-12-20

**最新規格與交接全部位於唯一開發分支：**
- [下一聊天完整提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md)
- [H24 完整交接紀錄](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)
- [H24 進度看板](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_PROGRESS.md)
- [六城住宅與 ICP 功能規格](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_HOUSING_DISTRICTS_ICP.md)
- [NEON EDEN Nexus 官網與 ICP 付款](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_CHARACTER_LIFECYCLE_REVIVAL.md)
- [六城敵對陣營、PvP 與零界單件噴裝](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_SIX_FACTIONS_PVP_HIDDEN_CLASS.md)
- [ICP 資產帳本防複製](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_ASSET_LEDGER_SECURITY.md)

![六城住宅與 ICP 功能解鎖設計圖（非遊戲實機截圖）](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/neon-eden-housing-districts.svg)

六城各有永久私人住宅，玩家在 NEON EDEN Nexus 登入後可用 ICP 一次購買，解鎖城市生活、收藏與社交功能；不賣戰力、不給 Boss 掉率或 PvP 優勢。首版採逐筆錢包付款、Ledger block 核驗；網站、Canister、房屋 UI 和真實收款目前都尚未實作。


---

# 最新開發交接 H25｜交界廢都、Contract Zero 與合規 ICP 收益

**最新文件位於唯一開發分支：**
- [H25 下一聊天完整提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md)
- [H25 完整交接紀錄](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)
- [H25 進度看板](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_PROGRESS.md)
- [交界廢都／Boss 動態安全區／第七份無主委託](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_ECLIPSE_JUNCTION_NEUTRAL_CITY.md)
- [ICP 合規營收方案](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_ICP_REVENUE_COMPLIANCE_PLAN.md)
- [六城 PvP 與神機錯亂者](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_SIX_FACTIONS_PVP_HIDDEN_CLASS.md)
- [中央城與六城住宅規格](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_HOUSING_DISTRICTS_ICP.md)
- [ICP 防裝備複製架構](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_ASSET_LEDGER_SECURITY.md)

![交界廢都世界結構示意（非實機截圖）](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/neon-eden-eclipse-junction-state.svg)

六城之間新增中央中立城交界廢都。主線大 Boss 重組／重生期間，回火廢場是中央城唯一安全區；Boss 被六城擊殺後安全解除，整座中央城全面 PvP。神機錯亂者的失序居留帶設於中央城，不是安全區。隱藏職業需新角色未轉職直闖 Boss 核心，尋找第七份無主委託 Contract Zero。

**ICP 收益採合規設計，不規避監管：**早期以合規法幣支付販售服務，再由營運者透過合規渠道購買 ICP；玩家直接 ICP 商品付款須律師書面確認後才啟用。官網、Canister 與真實收款目前尚未實作。


---

# 最新 H28 交接｜Global 成長反哺 Local 生活

開發分支詳細文件：
- [H28 下一聊天完整提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md)
- [H28 進度看板](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_PROGRESS.md)
- [雙世界跨進度架構](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_LOCAL_ONLINE_HYBRID_ARCHITECTURE.md)
- [本地存檔安全](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_LOCAL_SAVE_SECURITY.md)
- [完整聊天交接](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/CHATGPT_HANDOVER.md)

![Global to Local progression（非遊戲實機截圖）](https://raw.githubusercontent.com/UUPIECENO/tank5-native-optimizer/tank5/9400e-g720mc12-foundation/assets/neon-eden-global-local-progression.svg)

全球職業、等級、裝備精通和 Boss 勝利會解鎖更多本地工作、研究和工坊圖樣；本地每日收益最高 28 Local CRED，每 24 小時一次。Local CRED、裝備和進度不可轉成 World CRED、ICP 或鏈上資產。H28 已新增 Java 規則模型與 JVM tests；global profile 驗證和實際 UI 尚未完成。


---

## NEON EDEN H31 最新開發方向

目前唯一開發分支已新增六城視覺方向、六城特色職業、三技能樹、生活技能、跨城偷渡轉職與神機錯亂者肉身接取規則。

- [H31 視覺與六城職業規格](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_VISUAL_DIRECTION_SIX_CLASSES.md)
- [H31 下一聊天完整提示詞](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEXT_CHAT_PROMPT.md)
- [H31 進度看板](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/NEON_EDEN_PROGRESS.md)

注意：H31 是視覺與玩法規格階段，概念圖不代表遊戲實機畫面；目前仍需完成雨港 G1-b 可玩垂直切片。
