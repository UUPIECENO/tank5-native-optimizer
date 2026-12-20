# H42.4｜戰鬥原型與美術規格強制更新（2026-12-20）

NEON EDEN 必須維持純 2D GDScript／CanvasItem 技術，但允許使用 2:1 等角投影、Sprite Stacking、腳底深度排序、2D 法線／光影、程序霧氣與雨水，達成 2D 偽 3D 空間效果。絕不加入真正 3D 節點或模型。

- 使用者指定八色 Palette Lock：`#0B0E17`、`#151B2B`、`#232D42`、`#0D3B4C`、`#2A153D`、`#00F0FF`、`#FF0055`、`#FFB800`；只允許規定的約 15% 明暗階調。
- 角色像素矩陣 24×48，成人修長比例；建築以 64×32 等角 tile 和分層模組建構。
- H42.4 已將角色矩陣改為 24×48（ImageTexture 48×96），角色圖集開始採 Palette Lock。
- H42.4 Godot CI #79 / run `50635445182` success；artifact #`17369758097` 含 640×360 戰鬥原圖及 1280×720 預覽。PNG SHA-256：`e33ad327b8115df70f2c862d35ac61951be5a0fb831e9a12b73efc4e37b28f82`、`c15f35cd24df0f56cd293796deff683fe0b51167d54e5a04b91763092cb1683a`。
- 戰鬥邏輯已修正神機錯亂反轉、精準閃避、擊退方向和 reset 冷卻；Smoke test 不再允許失敗後繼續。
- 尚未完成：全場景 palette lock、64×32 建築模組、八方向完整動作、武器晶片、Boss、手把與商業美術驗收。

每個工作階段必須更新 README、GPT handover 和真實 screenshot log；不得把企劃或 CI 成功冒充完成遊戲。

---

# H39 Steam／程式化像素美術執行更新（2026-12-20）

NEON EDEN 是純 2D 原創像素 RPG。Steam PC 版採 Godot 4.8，獨立專案在 `games/neon_eden_steam/`。所有美術可由程式確定性生成，不依賴 AI 生圖額度：手工角色像素矩陣、獨立 palette、像素材質、建築 tile、雨、霓虹光、濕地反射、遮擋與逐格動畫。

已建立第一個雨港可操作主場景，包含主角移動、三項線索調查、季衡／余姨／黎醫師對話、公開證據／保護診所兩結局、夜釣打撈、修理發電機、買熱湯、賣魚、體力／遊戲幣／經驗／關係和存讀檔。操作與真實完成狀態以 `games/neon_eden_steam/README.md` 為準。

Steam 決策：一次性買斷本體＋免費 Demo；首發核心離線，不依賴 AI 訂閱；遊戲商城抽獎只消耗遊玩賺取的遊戲幣，不賣付費抽卡或戰力。詳見 `docs/STEAM_RELEASE_AND_REVENUE_ROADMAP.md`。

本更新不降低美術門檻：若畫面只是圓形頭、矩形身體、空白背景或幾條雨線，仍屬不合格。新的程序化像素圖案必須有角色特徵、建築材質、城市密度、光影、互動和動畫，並以遊戲實際截圖驗收。原始視覺參考仍為最高優先級。

---

# H38.2 新增決策｜AI 會主動學習、提問，並與主人一起成長（2026-12-20）

**給人類看的進度：** 這個 AI 夥伴將像一起成長的學習搭檔。它會累積經驗、了解主人已確認的偏好、主動發現未知、提出有價值的問題、研究授權資料、在安全環境練習技能，並用下一次任務證明是否進步。它也會幫主人學新知，保留雙方共同學習的進度。這不是只有聊天記錄同步，也不是假裝 AI 已有人的意識。

- **技術可行性：** 現階段先以長期記憶、技能卡、受控研究、反思與客觀評測達成持續成長；不需要每次對話都重訓大型模型。底層模型權重若要改變，必須另做資料治理、訓練、評測與回復，不是初期方案。
- **本輪新增規格：** 自主學習文件已補上「與主人一起學習」工作台、學習成效指標、ICP 模型能力限制和研究／安全依據。完整文件：[EDEN LINK 自主學習與共同成長引擎](docs/EDEN_LINK_AUTONOMOUS_LEARNING.md)。
- **目前完成狀態：** 產品與技術規格完成；自主學習引擎本身仍未進入可使用的 App 功能。現在沒有已完成的 AI 角色自我學習、主動提問或跨裝置實際同步服務。
- **安全規則：** 可以主動研究及提出建議，但新技能須在沙盒測試、評估和版本化後才啟用；不能自行修改安全政策或擴大手機／電腦權限。高風險操作仍要逐次確認，主人可暫停、撤銷和刪除。
- **ICP 的分工：** ICP／EDEN LINK 優先負責角色身份、裝置配對／撤銷、權限版本及用戶端加密後的記憶同步；AI 推理可選本機或外部模型。ICP 官方 LLM Canister 目前文件列出 Llama 3.1 8B、輸出上限 1000 tokens，免費僅限 initial rollout，不能假設免費永久或能取代高階模型。
- **最近程式驗證：** Full Native #117 / `50622441910` success；Android validation #568 / `50622675249` success。這是 H37 生活技能首頁／選單導航版本的建置驗證，不代表 H38.2 AI 功能已實作。
- **仍然未通過的項目：** H36.2 實際安裝畫面已被使用者判定美術／內容不合格；目前沒有 Emulator 完整走關證據，也沒有 TANK5 真機／手把驗收。不可用 CI success 冒充遊戲品質通過。
- **下一步順序：** 先完成真正符合參考圖的純 2D 像素美術與可玩的雨港首章；再做遊戲內夥伴培養；接著做本機五類記憶＋主動提問 MVP；然後做沙盒技能學習／測試；最後才接 EDEN LINK Canister、Android／Windows 端點和跨裝置同步。
- **完整 GPT 接手入口：** [GPT_START_HERE.md](docs/GPT_START_HERE.md)。新聊天必須讀取該檔及自主學習規格，不得要求使用者編輯程式或重述已知決策。

---

# H38.1 GPT 交接與最新驗證狀態（2026-12-20）

- **下一位 GPT 必讀：** `docs/GPT_START_HERE.md`，內容包含產品定位、使用者限制、文件閱讀順序、當前真實狀態、技術／品質界線、優先順序與每次聊天結束必做的 GitHub 交接清單。
- **自主學習：** 完整規格 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md` 已建立；AI 主動提問、五類記憶、受控研究、技能卡、反思評估、跨裝置連續成長尚未實作。
- **Full Native #117 / ID `50622441910`：success。** 世界規則、原生 Prepare、完整 ARM64 APK、APK 內容驗證、artifact 上傳全部成功。
- **Android validation #568 / ID `50622675249`：success。** Android UI／launcher build 和 debug APK artifact upload 成功。
- **真實限制：** build success 不代表 Emulator／TANK5 真機遊玩驗收；H36.2 實機截圖已被美術／內容驗收判定不合格。當前仍是技術原型，需先重做正式 2D 角色和街區場景。
- **ICP／DFINITY：** 提案／商業計畫文件已建立，未寄出、未取得合作或資助；本 repo 尚未建立 EDEN LINK 的 dfx／Motoko Canister 子專案。
- 下方較舊 CI 快照是歷史紀錄，不能覆蓋本節狀態；工作開始時仍要查最新 Actions。

---

## 新增核心規格：AI 夥伴必須主動學習與共同成長

每位可培養 AI 夥伴需具備 Curiosity Queue、五類長期記憶、受控自主研究、技能卡、反思與結果評估。不能只是等待使用者提問的聊天視窗。需能在合適時機自主提出有價值問題、經主人確認偏好後保存、在授權資料內自行研究、於沙盒測試新流程並在未來任務驗證改進。不得宣稱能無限制自我改寫底層模型；預設透過檢索記憶、工具技能、反饋與評估逐步變得可靠。詳細規格見 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`。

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

# H34.2 CI 失敗根因與修正（2026-12-20）

- Full Native run #83（ID `50614475295`）最終 `failure`；失敗發生在 `Validate TANK 5 hardware and NEON EDEN world rules` 的 `CityLordExileProgressionJvmTest`，沒有進入原生 Prepare／Gradle APK build。
- 失敗原因：測試在「沒有進行中的 counter-siege 時嘗試奪回城市」的情境使用 `expectIllegalArgument`，但領域模型正確拋出 `IllegalStateException`（目前流程狀態不允許），所以測試的例外類型期待錯誤。
- 已修正測試：`android/app/src/jvmtest/java/dev/nxnative/android/CityLordExileProgressionJvmTest.java`，只把該斷言改成 `expectIllegalState`；沒有修改或放寬 CityLordExileProgression 遊戲規則，也沒有刪除測試。
- 修正提交：`a2454dd5619af603a81d60a169c3cee946471f3a`。目前尚未取得這個修正提交的新 CI 執行結果；必須在接手時確認 Actions 是否已觸發並讀取結果。
- Validation run #389（ID `50614475380`）已 `completed / cancelled`，未完成測試；不得當成通過。
- HUD 程式修改仍是 source commit `d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`，尚未通過這次完整 APK 流程。
- 雨港 G1-b 關卡設計：[第七分鐘失蹤](NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md)，目前是設計文件，尚未實作。

## H34.2 修正與下一步
- Run #83 的失敗是測試例外型別期待錯誤：缺少 active counter-siege 時，領域模型拋出 `IllegalStateException`，測試原本錯用 `expectIllegalArgument`。
- 已以 commit `a2454dd5619af603a81d60a169c3cee946471f3a` 修正測試期待為 `expectIllegalState`，沒有修改業務規則或刪除測試。
- 修正提交目前尚未有可核實的新 workflow 結果；先查 Actions，再決定是否需要修正 workflow／重新執行。
- 下一個遊戲內容工作以 `docs/NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md` 為準；三條調查路徑和四種結局尚未實作。

# H34.1 最新 CI 狀態校正（2026-12-20）

- Full Native APK run #83（ID `50614475295`）：最新查詢仍為 `in_progress`；Job 正在安裝 native build prerequisites，尚未進入 NEON EDEN／APK 編譯步驟，不能宣稱通過。
- TANK5 validation run #389（ID `50614475380`）：已變為 `completed / cancelled`；驗證 job 在 Android SDK 安裝步驟遭取消，沒有完成 NEON EDEN 規則測試。不可把它寫成 pending 或 success。
- 這兩個狀態是本次最新查詢快照；接手時要重新查 GitHub Actions，不得假設仍是同一狀態。
- 新增雨港 G1-b 第一章關卡設計：[第七分鐘失蹤](NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md)。文件定義三種調查路徑、四種處理結局、NPC／生活系統後果及驗收條件；目前只是設計，遊戲程式尚未實作。

## H34.1 新增 G1-b 主線關卡設計
- 新增文件：`docs/NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md`。
- 第一章「第七分鐘失蹤」以環境調查為核心；玩家可走技術修復、商業交涉、診所生活支線三種證據路徑。
- 三路線可組合，至少一條完成即可推進；第 09 號月台揭露核心事件。
- 結尾可公開廣播、交給診所、交給地下檔案商或自行封存，各自改變雨港 NPC／商店／後續任務。
- 釣魚打撈、園藝採集、料理、簡單製作都會提供額外線索，但不做強制打卡。
- 此文件是可實作的任務設計，不代表任務狀態機或生活操作已經進入程式碼。

# H34 最新工程交接：極簡 HUD 已改入 Android 原始碼（2026-12-20）

**這一節優先於本檔更早的 H33／H32 方向與狀態。** 使用者要求：持續完成遊戲、純 2D、人物要有成熟《Cyberpunk 2077》氣質但必須重畫、UI 少而直覺，能用實體搖桿，畫面不要堆滿提示。

## 最新已提交程式
- 分支：`tank5/9400e-g720mc12-foundation`
- NEON EDEN HUD／控制器程式提交：`d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`
- 主要檔案：`android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java`
- 探索 UI 已縮成小型生命值；常駐任務卡、資源數字列、標題橫幅、派工按鈕和操作說明已移除。
- 無實體控制器時顯示低干擾虛擬搖桿與 A／B／X 圖示；右上小型選單開啟本地派工；有實體 SOURCE_GAMEPAD／SOURCE_JOYSTICK 裝置時隱藏虛擬控制。
- 控制器按鍵及搖桿軸輸入沿用現有 KeyEvent／MotionEvent 路徑；Shop／派工面板仍保留觸控／控制器操作。
- 這是 Android source 修改；還未代表成功編譯、模擬器執行或 TANK5 真機測試。

## CI 最新狀態
- Full Native APK run #83 / ID `50614475295`：目前 in_progress。
- NEON EDEN validation #389 / ID `50614475380`：目前 pending。
- 必須讀最新 Actions 結果與 logs，先修正 build／規則問題；不要沿用舊 APK。
- 尚無 Emulator 遊戲 PNG／錄影或 8849 TANK5 真機截圖。

## 美術品質新規格
- 不用粗糙低解析像素小人或幾何色塊當正式美術。方向是成熟賽博龐克 2D 數位繪製／手繪 sprite，成人比例、精細臉部、髮絲、衣料層次、義體結構、材質反光與明確輪廓。
- 場景是高完成度等角／斜俯視 2D 背景與分層 sprite；雨水反射、霓虹冷暖光、建築前後遮擋和街區生活細節要有設計，不用隨機招牌填滿畫面。
- 肖像立繪與遊戲內小尺寸 sprite 使用同一角色設計稿；手機縮小後也要看得清人物輪廓和動作。
- 先完成玩家與四個核心 NPC／敵人，再擴大素材數量。保留來源檔、透明 atlas、manifest、授權紀錄。
- 純 2D 是硬限制：不使用 3D 模型、3D 場景或 2.5D。

## 下一階段必做
1. 查 run #83 和 #389 的最終狀態；若失敗，讀失敗 job log 並修復。Run 成功只代表其實際包含的 CI 檢查，不能當作真機驗收。
2. 以 emulator 真實執行 NEON EDEN，截取目前 HUD 畫面；檢查不同解析度／橫向螢幕／小螢幕比例與 hitbox。
3. 測試 USB-C／Bluetooth 控制器連線、隱藏觸控、斷線恢復； emulator 結果與 TANK5 真機結果分開記錄。
4. 將 Start／Menu 由目前直接打開 24H 派工，整理為極簡主選單；生活派工只藏在「生活」頁，不可成為主入口。
5. 開始正式純 2D sprite／tilemap pipeline，替換 Canvas 幾何人物；不破壞 Switch Native 核心、G1-a 任務、存檔和本地帳本。
6. 每個聊天結束更新 README、Progress、Next Chat Prompt、Handover、Master Prompt、UI Spec、Screenshot Log、Worklog 並回讀驗證。

# H33 最新接手覆蓋：2077 氣質純 2D 人物 × 搖桿優先極簡 UI（2026-12-20）

**本節優先於所有舊畫面方向。** 使用者最新補充：UI 要更少、更直觀、可用實體搖桿，不要一堆提示常駐畫面。

1. 人物美術改為《Cyberpunk 2077》成熟賽博龐克人物氣質的**原創純 2D 版**：成人比例、精細五官、髮型、服裝、義體與材質細節；不是 Q 版、不是 RO 像素小人，也不是 3D／2.5D。
2. HUD 探索時至少 90% 畫面留給世界。只保留極少必要狀態；地圖預設收起；任務、背包、角色、生活、技能、設定放在需要時打開的選單。
3. 移除常駐任務卡、任務距離、資源數字清單、技能列、按鍵圖例、每日派工按鈕、商城入口、操作說明及漂浮提示。技能列只在戰鬥或玩家呼叫時出現。
4. 靠近可互動目標時最多顯示一個短提示；對話框只在玩家主動開始對話時出現；熟悉後可關閉互動提示。
5. 實體控制器優先：USB-C／Bluetooth、左搖桿移動、A 互動／確認、B 返回、Start／Menu 開啟選單；攻擊與技能按鍵可自訂。選單必須支援搖桿焦點。
6. 偵測控制器已連線並分配玩家後，預設隱藏虛擬搖桿與觸控按鈕；斷線恢復觸控。無控制器時才出現精簡觸控操作，不堆疊文字。
7. 這次生成的城市圖只作概念稿；概念圖的 UI 仍可進一步刪減，不能當成已完成畫面、遊戲素材或實機測試證據。

## 本階段接手任務
- 先檢查 NeonEdenCanvas 現有繪製、觸控 hitbox、實體控制器事件、焦點導覽與 SharedPreferences 存檔，不破壞 G1-a、H29 派工或 TANK5 Native 原有控制器功能。
- 先實作探索 HUD 減法與控制器狀態切換，再製作純 2D sprite／tilemap pipeline。
- 驗收：無控制器觸控操作正常；USB-C／Bluetooth 控制器連線後虛擬控制隱藏；斷線恢復；地圖／選單可由控制器進入返回；探索畫面沒有常駐任務卡或多重提示。
- 每個結論分清設計、Java 程式碼、JVM tests、Android build、Emulator、TANK5 真機。不得把概念圖或 APK 編譯成功稱為遊戲畫面已驗收。

# H32 最新產品硬規格（2026-12-20）

> 本段覆蓋本文件內與新決定衝突的舊規格。完整盤點見 `docs/NEON_EDEN_H32_PROJECT_AUDIT_AND_HANDOVER.md`。

## 使用者最新畫面與遊戲體驗
- **純 2D**：以 RO、Tree of Savior 的 2D RPG 角色、怪物與場景質感作參考；可以研究 Fallout 2 的等角構圖與環境敘事。全部重創，絕不使用 3D 模型／3D 場景／3D UI，不稱 2.5D。
- **精簡 HUD**：探索畫面至少 80% 留給世界；只常駐必要生命狀態、小型可收合地圖及少量操作。互動提示只在靠近目標時顯示。不要把標題、資源、所有任務、派工、活動、商城塞滿常駐 UI。
- **手動探索**：玩家必須親自移動、走入建築、尋找線索、發現資源、找 NPC。不要自動走路、任務自動導航或點一下瞬移完成探索。
- **瑪奇式生活感**：採集、釣魚、園藝、料理、鍛造、縫製、木作、電子製作、原創音樂、營火分享料理、寵物照護、攝影、住宅布置、玩家擺攤和商隊都要成為可玩的生活系統。NPC 有日程、關係和記憶。參考玩法層次而非複製 Mabinogi 的內容。
- 24 小時派工是可選輕量補充，不能取代玩家手動生活玩法；一天最多操作一次，Local CRED／素材不進全球帳本。
- 每次聊天結束前，必須更新 GitHub README 首頁、Progress、Master Prompt、Next Chat Prompt、Handover、Worklog、Screenshot Log，並清楚標示本次完成／未完成／下一步。

## 真實程式狀態
現有 NEON EDEN 是獨立 Android Activity 加 Canvas 原型；Canvas 目前繪製幾何佔位畫面，尚無正式 sprite／tilemap／方向動畫。G1-a 已有基本移動、三 NPC、終端、商店、支線、簡易巡邏機械與存檔；H29 有 24 小時本地派工。CareerMorphologyProgression／CityLordExileProgression 是 Java 領域規則模型和 JVM tests，沒有全球多人服務或 Canister。
詳見 `docs/NEON_EDEN_H32_PROJECT_AUDIT_AND_HANDOVER.md` 與 `docs/NEON_EDEN_H32_LIVING_WORLD_LIFE.md`。

## 職業清單正確性
六城每城三條特色職業，共 18 條；以 `CareerMorphologyProgression.java` enum 為準。創角是純肉身人類；第一次轉職才安裝職業義肢；別城職業需四段偷渡和目標城特殊試煉。神機錯亂者僅能由未轉職、從未裝一般義肢的肉身人類在 ZEROHEART 核心接取。
> **H29 最終 CI 狀態（2026-12-20）：** Full Native [run #63](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206) completed / success，source `0ea848ace13dd740631040017ac58488535cdc69`。完整 ARM64 APK、Prepare assets、zipalign、apksigner、16 KiB ELF alignment 均通過；artifact ID 17358637987。ZIP SHA-256 `b77ac7ec357efb0a1642d045d1319e41bd96ecbe1b5495501845fdd3680c7878`；APK SHA-256 `8dcc376d73bef25de100ed7fc216eaa6d32103fef073d727b47d8e46ed479b4d`。仍待 Emulator screenshot 與 TANK5 真機驗收。

使用者固定決策：以 Cyberpunk 2077 的開放城市體驗作為高層次標竿，原創重做成 2D 斜俯視／等角 2.5D，嚴禁複製任何受版權保護內容；玩家手動探索、不做自動尋路／掛機；職業由劇情導師與試煉解鎖，含行商師；普通怪物卡與稀有 Boss 卡可構築；六城、公會攻城、城市 Boss、城主遊戲幣稅收；裝備永久保留、沒有耐久／修理／折舊／死亡掉落；城市轉蛋與 +1～+12 強化只消耗正常遊玩取得的 CRED，絕不直接或間接付費，+9 以上可爆裂單件、已登錄外觀保留、成功出現薄型發光膜。CRED 不是 ICP，不能兌現。開發者目前優先收入模型是 X 推廣後玩家自願直接轉 ICP 到開發者自有錢包，無遊戲權益回饋；尚無已驗證收款資料或實際收入。

**隱私狀態：** GitHub repository 目前為 Public。不得聲稱只有 ChatGPT 能讀取，也不可未經使用者明確授權自行改變 repo visibility。所有祕密、私鑰、助記詞、token、keystore 和未核驗錢包資料都不得進入公開 repo。

本文件其他內容為較早期的設計細節，勿視為已實作。每個階段須同步更新首頁、Progress、Master Prompt、NEXT_CHAT_PROMPT、Handover、Worklog、UI spec、Screenshot Log 和圖解，並回讀驗證。

> **最新權威方向：2026-12-20 起採用「原創 2D 開放城市 RPG」，詳細設計以 `docs/NEON_EDEN_CITY_RPG_DIRECTION.md` 為準；本文件後段會覆蓋早期企劃。**

# NEON EDEN：AFTERLIGHT × TANK5 × ICP
## 完整產品企劃與跨聊天主提示詞

> 本文件是新增 RPG／ICP 世界的產品基線與跨聊天接手提示詞。文件完成不代表遊戲程式、Canister、商城或主網付款已完成。

## 0. 固定專案條件
- Repository：\`UUPIECENO/tank5-native-optimizer\`
- 唯一開發分支：\`tank5/9400e-g720mc12-foundation\`
- Android package：\`dev.nxnative.android.tank5\`
- 裝置：8849 TANK 5、Dimensity 9400e、Immortalis-G720；MC12 必須有 renderer／driver 證據才能確認。
- 只開發 Android 手機 App，不開發 Windows／PC／桌面版。
- 保留 Valhall Native／Peanuts Native 的 Switch 原生匯入、Prepare、GameActivity、控制器、Vulkan、存檔、診斷及復原功能。新 RPG 必須是獨立模組，不可破壞原功能。
- 使用繁體中文，zh-TW／en 優先；使用者不是工程師，不要求手動改碼、跑命令列或重傳大型 ZIP。
- 每個有意義階段更新首頁、UI spec、worklog、handover 和圖解，附 commit、CI、artifact、測試邊界及下階段提示詞。
- 不捏造真機測試、FPS、玩家數、ICP 交易、收益或完成狀態。
- 私鑰、助記詞、錢包恢復資料和未驗證收款資料絕不放入公開 repo、APK 或前端。

## 1. 產品願景
在同一支 TANK5 Android App 中，保留 Switch 原生遊戲平台，再加入一款原創、完整、有深度、有生活感的 **2D 賽博龐克動作 RPG：NEON EDEN：AFTERLIGHT（霓虹伊甸：殘光）**。玩家離線即可玩完整本機主線；自願連接 ICP／DFINITY 後，加入全球角色同步、好友、公會、世界事件與自願付費內容。

優先順序：**好玩 → 穩定 → 有玩家 → 有社群 → 有收入**。營收目標是實際逐步支應 GPT 訂閱與必要服務成本，不是保證收益。

## 2. 原創世界觀
「大靜默」後，垂直巨城分裂成不同高度的封閉街區。城市 AI「伊甸核心」停止運作，機械生命開始擁有記憶，人類則逐漸失去過去。玩家是「殘光行者」，從地下記憶站醒來，擁有城市無法辨識的身份，逐步揭開自己與伊甸核心的關係，並決定城市未來是重新連結、分散自治或建立新秩序。

### 五大區域
| 區域 | 氣氛／探索 | 敵人方向 |
|---|---|---|
| Neon Undercity 霓虹下城 | 雨夜街巷、夜食攤、地下黑市、失聯電台 | 義體幫派、偵察無人機 |
| Glass Garden 玻璃花園 | 生化溫室、全息昆蟲、不可能的第二個太陽 | 植物機械、孢子感染體 |
| Crimson Rail 赤紅列車 | 廢棄月台、移動列車、被刪除的記憶 | 軌道獵犬、重裝守衛 |
| Memory Cathedral 記憶教堂 | 破碎記憶、巨大光環、人格檔案 | 記憶殘像、資料吞噬者 |
| Void Core 虛空核心 | 空間扭曲、黑色日蝕、城市真相 | 相位怪物、終局守門者 |

## 3. 生活感與世界反應
- **房間／基地：** 家具、燈光、音樂、收藏櫃、夥伴棲位、窗外天氣；房間能展示玩家經歷。
- **NPC：** 有個性、日常作息、目標、關係、秘密和記憶；玩家選擇會改變對話、任務、商店或街區。
- **城市節奏：** 日夜、雨勢、停電、列車班次、街頭演出、巡邏、節慶與區域事件。
- **日常生活：** 夜食攤、改裝店、改造師、音樂酒吧、地下黑市、記憶典當所、空中花園、住宅區、街頭廣播。
- **夥伴：** 機械寵物、無人機、記憶精靈會在基地停留、跟隨探索、提供線索和獨立小故事。
- **選擇留痕：** NPC 搬家、街區通電、商店變化、捷徑開啟或後續事件變更。
- 不強迫每日登入，不用錯過懲罰或過期事件製造 FOMO。

## 4. 美術、動畫、聲音
- 2D 俯視 3/4 角度動作 RPG，橫向手機優先。
- 高細節像素角色＋手繪光影；多層視差城市、霓虹招牌、雨水反射、列車光帶、全息廣告、霧、粒子與故障訊號。
- 角色動畫：待機、行走、衝刺、翻滾、普攻、重擊、格擋、施法、受擊、互動、休息、勝利。
- 怪物有巡邏、警戒、追擊、攻擊前搖、硬直和弱點；Boss 有入場鏡頭、階段切換、招式預告、弱點窗口與擊破演出。
- 原創 Synthwave／Dark Electronic／Cyber-orchestral，依場景和 Boss 階段切換；武器、技能、怪物、裝備、環境和 UI 有辨識度音效。
- 音樂、環境、戰鬥、UI、語音、震動分軌調整；低閃光、減少粒子、減少畫面晃動、字幕及色盲友善模式。
- 只用原創或授權素材，不複製其他作品的角色、地圖、台詞、音樂或音效。

## 5. 高評價遊戲設計研究的轉化
完整 Steam 評價快照與設計研究見 \`docs/NEON_EDEN_STEAM_DESIGN_RESEARCH.md\`。參考 Baldur's Gate 3、Disco Elysium、Stardew Valley、Outer Wilds、Hollow Knight、Hades、Cyberpunk 2077，只借鑑方法，不複製內容。

必須落地八原則：
1. 探索不是清問號：用地標、環境、聲音、燈號、終端、NPC 對話引導。
2. 重要任務至少有兩種可行處理法：調查、談判、潛入、交易、救援或戰鬥。
3. 選擇留下可見後果：NPC、店家、街區、捷徑、事件至少改變一項。
4. Boss 要公平：有前搖、攻擊區、弱點窗口和反制，不只堆血量。
5. 每次出擊都有收穫：線索、材料、關係、收藏、圖鑑、新對話或地圖變化。
6. 成長有取捨：職業、技能、裝備和夥伴構築不同；技能可合理重置。
7. 生活與冒險互相影響：修復街區改變道路、商店、交通或事件。
8. 尊重時間：不強迫每日打卡，不用付費抽卡與 FOMO 留存。

## 6. 主線與支線藍圖
### 主線
- 序章「雨中的無名者」：地下記憶站醒來，一台故障販賣機竟記得玩家聲音；教學融入探索和第一場戰鬥。
- 第一章「下城失聯頻道」：列車訊號失蹤；救乘客、追訊號或和地下勢力交易，影響夜食街及 NPC。
- 第二章「玻璃花園的第二個太陽」：保留研究、公開資料或摧毀核心，影響生態、醫療資源與夥伴。
- 第三章「赤紅列車不載活人」：列車載走被刪除的記憶；破解時刻表並決定是否歸還乘客記憶。
- 第四章「記憶教堂的空座位」：從 NPC 關係、環境謎題與線索揭露玩家身分。
- 終章「虛空核心與三種黎明」：重連城市、分散自治或建立新秩序；結局由前期選擇共同形成。

### 原創支線範例
- 夜班列車員失去一段聲音記憶：尋回錄音、說服記憶販子或協助他接受失去。
- 夜食街停電：電力分給攤商、診所或道路照明，改變街區和夜間遭遇。
- 永遠亮著的 09 號房間：從電梯紀錄、住戶口供和燈號拼出地圖不存在的房間。
- 沒有主人的機械寵物：玩家決定失蹤者記憶資料歸屬，改變 NPC 關係。
- 屋頂花園的舊廣播：跟隨無來源訊號找到城市地圖不存在的花園。
- 改造師的夜間工坊：材料來自探索、交易與 Boss，完成後開啟製作服務。
- 5–15 分鐘短篇街頭故事：有起承轉合和值得記住的細節。

每條重要支線包含引子、調查／探索、選擇、完成後回訪、持續後果。首個可玩區域至少 1 條主線、3 條不同類型支線、2 個隱藏事件、3 位有日常的 NPC、1 種精英敵人和 1 個 Boss。

## 7. 角色、戰鬥、成長
- 三職業：Neon Runner（高速近戰）、Rift Engineer（機械裝置／無人機）、Echo Warden（能量防禦／遠程支援）；技能可重置轉修。
- 進化階段：初醒 → 脈衝共鳴 → 超載覺醒 → 殘光化身；外觀、待機、核心、技能特效和勝利姿勢都變化。
- 夥伴有個性、待機互動和探索小故事；付費只賣外觀。
- 即時戰鬥：普攻、重擊、閃避、格擋／完美反擊、技能、終結技、弱點破防、狀態異常和場景互動。
- 裝備：主武器、副裝置、頭身手鞋、核心、飾品、夥伴模組；稀有度、詞綴、套裝、強化、製作、分解、圖鑑。
- Boss 至少三種辨識招式、一個可學習弱點窗口／場景機制、階段切換與專屬獎勵。
- RPG 經驗主要來自任務、探索、戰鬥、製作和圖鑑。
- 可選 TANK5 共鳴經驗只在原生遊戲程序前景且有有效輸入時累計；有限、不可提款；重複安裝或掃描不重複給獎。
- 本機活動預設留在裝置；若同步，只送有限彙總，不傳遊戲名稱、Title ID、ROM、keys、存檔或私人路徑。

## 8. 完整遊戲 UI
World Portal、Character Nexus、Neon District、World Map、Combat HUD、Quest Matrix、Inventory、Forge Lab、Bestiary、Guild／Social、World Events、Eden Market、Identity／Wallet、Native Console、TANK5 Forge、Settings。各頁要繁中、直覺操作、控制器焦點、清楚返回與無障礙支援。首頁分開「進入 NEON EDEN」和「原生 Switch 遊戲庫」。

## 9. ICP 全球互通架構
- 同一 App 分 Native Console、NEON EDEN Local、ICP Identity、NEON EDEN Online。
- ICP Canister 第一階段負責角色同步、好友、公會、非同步世界 Boss、排行榜、商品權益；本機跑即時戰鬥，不把每一幀走位上鏈。
- Internet Identity 自願登入；訪客／離線模式可玩主線。
- 同步使用 revision／版本號和衝突提示；付費權益以後端為準。
- 初期社群用邀請碼、預設短語和表情；有封鎖、檢舉和速率限制。
- cycles 不足時只降級線上功能，不影響離線遊玩。

## 10. ICP 收入與付款安全
免費本體先建立玩家社群。可售明碼標價的角色／夥伴／武器外觀、房間裝飾、賽季通行證、完整劇情章節、區域、Boss 和原聲帶支持者包。不賣付費戰力、不賭博抽卡、不賣可提款遊戲幣、不承諾空投、投資報酬或遊玩提款。

玩家查看商品與總額 → 自持錢包主動簽署 → Ledger 交易核驗 → 核對收款方、金額、memo／order reference、唯一 block index → 冪等發放權益。先測試網，驗證錯帳戶、少付、重放、重複 callback、取消及退款後才考慮主網。

Canister 的運算、儲存和網路由開發者用 cycles 支付，不是玩家每走一步都付 gas。每月統計 ICP 實收、退款、Ledger fee、cycles、GPT 訂閱和營運費用。目標逐步支應 GPT 和服務成本，不保證盈利。

使用者曾提供的 64 位十六進位值不能因格式外觀就認定為 Principal 或已驗證收款帳戶；不要寫入公開文件，須從錢包／Ledger 唯讀驗證格式和控制權，再做小額測試。絕不要求助記詞或私鑰。

## 11. 里程碑和當前狀態
| 階段 | 工作 | 狀態 |
|---|---|---|
| G0 | 世界觀、主支線、Steam 研究、ICP 架構、UI、首頁圖解、提示詞 | 文件基線 |
| G1 | 可玩切片：移動、地圖、怪物、戰鬥、掉落、升級、Boss、存檔 | 尚未實作 |
| G2 | 完整區域、主支線、NPC、秘密、劇情後果 | 尚未實作 |
| G3 | 生活、房間、夥伴、製作、職業、進化 | 尚未實作 |
| G4 | 原創美術、動畫、音樂、音效、TANK5 真機 | 尚未實作／實測 |
| G5 | Internet Identity 和角色同步 | 尚未實作 |
| G6 | 好友、公會、全球 Boss、排行榜 | 尚未實作 |
| G7 | ICP Ledger 測試網商城 | 尚未實作 |
| G8 | 主網安全審查、cycles、收入和客服營運 | 尚未實作 |

**只有 G0 文件基線完成。G1–G8 不可宣稱已完成。**

## 12. 下一聊天完整執行提示詞
先讀 \`AGENTS.md\`、\`PEANUTS.md\`、\`README.md\`、本文件、\`docs/NEON_EDEN_STEAM_DESIGN_RESEARCH.md\`、\`docs/NEON_EDEN_ICP_ARCHITECTURE.md\`、\`docs/NEON_EDEN_PROGRESS.md\` 和 \`docs/TANK5_CYBERPUNK_UI_SPEC.md\`。固定只在 \`tank5/9400e-g720mc12-foundation\` 分支開發 Android package \`dev.nxnative.android.tank5\`，目標 8849 TANK 5；不可開發 PC 版，不可破壞 Switch 原生功能。

不要再停留在企劃，下一步直接完成 G1 本機垂直切片。先檢查 Activity lifecycle、theme、Gradle、renderer、assets、儲存和控制器 input；新增獨立 NeonEden 模組與首頁入口。實作真正可玩的 2D 場景：角色移動、camera、tilemap、碰撞、一種怪物 AI、普攻／閃避／技能、HP、掉落、EXP 升級、一個三招式 Boss、繁中 HUD、本機原子存檔、觸控搖桿和 Android 實體控制器。先做完整可玩短流程，再擴大城市、生活、主線、支線、美術和音效。

設計吸收高評價作品的多解法任務、選擇後果、好奇心探索、互通地圖、Boss 讀招、生活節奏與每次遊玩有進展；只借鑑方法，不複製素材。ICP 先 local replica／測試環境，再做身分、同步、好友、公會、非同步世界 Boss；測試網付款驗證、block index 去重、防重放、冪等交付後才考慮主網。每階段更新 README、UI spec、worklog、handover、圖解和測試。不得捏造完成狀態。不要重問已知產品範圍。


---

# 最新方向覆蓋（2026-12-20）— 原創 2D 開放城市 RPG

> **此節與 `docs/NEON_EDEN_CITY_RPG_DIRECTION.md` 優先於本文件早期的刷怪導向、固定三職業或單純短流程描述。** 舊文件保留作歷史企劃，不代表最新遊戲方向。

使用者明確要求：遊戲的沉浸感、城市生命力、任務自由度、角色構築、戰鬥／駭入深度應以《Cyberpunk 2077》級成熟開放城市 RPG 作為品質標竿，改編成真正適合 TANK5 的 Android 原生 2D 遊戲，而不是把 Cyberpunk 2077 原作檔案直接轉換、拆包或移植。

最新方向：
- 原創名稱：**NEON EDEN：AFTERLIGHT**；原創主城 **Vesper 霧環城**。
- 2D 斜俯視／等角 2.5D 連接式開放街區，橫向手機優先。
- 城市生活、NPC 日程與記憶、派系、人脈、聲望、警戒、可探索室內和交通。
- 任務有情報、潛行、駭入、交涉／交易、正面戰鬥等多種解法，選擇要改變城市與人物。
- 玩家無固定職業，以體能／反射／技術／神經／交涉、義體、武器和裝備自由構築。
- 即時槍械／近戰、掩體、視線、彈藥、駭入、潛行、警戒和可反制 Boss。
- 公寓／工作間、休息、收納、改裝義體、電台、收藏、夥伴和訊息。
- 離線主線先完整可玩，ICP／DFINITY 作為自願的身份、同步、好友、公會、全球事件及自願付費服務。
- 所有角色、城市、派系、任務、台詞、美術、音樂、UI 和程式均須原創或取得授權；不得將其宣傳為 Cyberpunk 2077 移植版。

詳細規格與 G1 驗收：`docs/NEON_EDEN_CITY_RPG_DIRECTION.md`。
設計示意圖（不是遊戲截圖）：`assets/neon-eden-city-rpg-direction.svg`。

## 每階段必須交接的工作制度

每個階段完成或暫停時，必須在同一開發分支更新：
1. 首頁 README：玩家可以直接看懂新增內容、實際介面、狀態與下一步。
2. `docs/NEON_EDEN_PROGRESS.md`：逐項標示規格、程式、測試、CI、真機驗收五種狀態。
3. 本 Master Prompt：更新最新決策與下一階段完整指令。
4. `docs/CHATGPT_HANDOVER.md`：新增階段編號、時間、branch、commit、檔案、證據、限制、未完成項目和下一聊天完整提示詞。
5. `docs/WORKLOG/`：建立本階段紀錄。
6. `docs/TANK5_CYBERPUNK_UI_SPEC.md` 和必要 SVG：更新實際畫面與互動；概念圖必須標「設計示意，非實機截圖」。
7. APK 階段記錄 Actions run、artifact、hash、package/version、簽章、16 KB 驗證；真機測試另外記錄裝置、測試流程和結果。

不可以只更新程式卻不更新交接，也不可只寫企劃就稱為已實作。下一聊天提示詞必須包含 repo、branch、package、目標、限制、目前狀態、直接下一步和驗收條件，讓使用者無須重講。

## 最新下一階段完整提示詞（可直接複製到新聊天）

接手 `UUPIECENO/tank5-native-optimizer`，唯一開發分支 `tank5/9400e-g720mc12-foundation`，Android package `dev.nxnative.android.tank5`，目標 8849 TANK 5／Dimensity 9400e。只開發 Android，不做 Windows／PC 版。保留 Valhall Native／Peanuts Native 的 Switch 匯入、Prepare、執行、Vulkan、控制器和復原功能，不重寫或破壞原功能。

先讀 README、AGENTS.md、PEANUTS.md、docs/CHATGPT_HANDOVER.md、docs/NEON_EDEN_CITY_RPG_DIRECTION.md、docs/NEON_EDEN_PROGRESS.md、docs/TANK5_CYBERPUNK_UI_SPEC.md 及最新 WORKLOG。最新決策是：打造具有成熟開放城市 RPG 沉浸感的**原創 2D 賽博龐克 RPG**，不是直接轉換或移植 Cyberpunk 2077。全部美術、角色、城市、派系、任務、音樂、音效和程式需原創或授權。

不要再停在企劃。先檢查 Android Activity、Gradle、renderer、input、assets、storage 與 lifecycle，確認最適合的原生 2D 實作路徑，再新增獨立 NEON EDEN 模組。G1 交付雨港下層 15–25 分鐘可玩任務：連接街道、夜食攤、診所、住宅、屋頂和能源站；至少 3 位有日程／立場的 NPC；主線「第七分鐘失蹤」與至少 2 條支線；同一委託有潛行／駭入／交涉／戰鬥等不同解法和可見後果；近戰／槍械／駭入初始構築、至少兩種義體、敵人 AI、機制型 Boss、報酬、街區變化、公寓存檔與改裝。支援觸控及實體控制器，離線可玩。

先驗證設計和技術方案，再實作真正內容。加測試，跑完整 ARM64 APK CI；真機 TANK5 驗收另外標記。ICP 先在本機玩法穩定後加 Internet Identity、角色同步、好友、公會、全球事件，最後才做 Ledger 測試網商城與主網安全審查。收入目標是逐步支應 GPT 訂閱與營運成本，不承諾收益。每個階段都必須詳細更新首頁、進度、Master Prompt、UI spec、worklog、handover、示意圖和下一聊天提示詞。不詢問已知需求、不捏造完成或測試結果。


### 單一權威接手文件

下一個聊天必須先讀 [`docs/NEXT_CHAT_PROMPT.md`](NEXT_CHAT_PROMPT.md)。它是完整獨立提示詞，包含 repo、branch、package、產品範圍、版權、安全、最新進度、G1 任務和每階段交接規則。


---

## 最新收益策略與商業化要求（2026-12-20）

完整報告見 [docs/NEON_EDEN_MONETIZATION_PLAN.md](NEON_EDEN_MONETIZATION_PLAN.md)。設計採用免費序章／Demo + 一次性支持者包 + 角色／武器純外觀 + 公寓裝飾 + 完成後的劇情章節與原聲帶。優先讓玩家願意為高品質原創內容付費，不靠代幣投機。

**付款渠道規則：**
- Google Play 版本：數位商品原則上使用 Google Play Billing；未符合特定地區及方案例外前，不可導向外部 ICP 付款。
- Direct APK 版本：法規、錢包整合和安全審查完成後，才可採玩家自持錢包 ICP 結帳。
- 商品 SKU／權益共用，付款驗證器分離。
- 先做商品與權益模型、mock ledger、本機測試，再測試網，最後才評估主網。
- 收款後端核驗 ledger、金額、memo、時間、block index，並冪等發放；不保管私鑰／助記詞。
- 第一版不發行遊戲代幣、不做 Play-to-Earn、不賭博抽卡、不賣戰力、不做遊玩提款。

**商業現實：**
- 任何收入都取決於可玩品質、玩家數、付費轉換、退款、平台費、稅務、製作成本與 cycles；不得保證收入。
- DFINITY grants 截至 2026-09-14 的論壇回覆仍顯示一般計畫暫停；不把資助列入預算。
- 目標是以實際淨收入逐步支應 GPT 訂閱和營運成本。

每階段要記錄付費商品、渠道、法律檢查、營收、退款、cycles 和成本；沒有真實交易就標「無收入」。


---

## 最新第一階段收益方向：X 推廣與自願直轉 ICP

第一階段不經營 ICP 交易市場、不替玩家收款、不保管或轉移第三方 ICP。開發者在 X 推廣原創遊戲內容，玩家喜歡後自願將 ICP 直接轉入開發者本人控制的主網錢包。這種支持不換取遊戲內道具、裝備、徽章、服務或數位內容，100% 支持款直接給創作者；不向玩家抽支持費，不透過遊戲資金池。

收款地址必須先驗證主網、帳戶格式、由使用者控制並做小額測試；候選字串未確認前不得放進公開 repo。支持款保存區塊／交易、時間、ICP 數量與 TWD 估值紀錄；不可宣稱免稅。

Google Play 官方 P2P tip 規則：https://support.google.com/googleplay/android-developer/answer/10281818 。只有 100% 交給創作者且無數位內容／服務回饋時可適用 P2P 例外；若給任何商品或徽章就要重新分類。

完整細節見 [NEON_EDEN_CREATOR_SUPPORT_MODEL.md](NEON_EDEN_CREATOR_SUPPORT_MODEL.md)。怪物卡和裝備交易仍是遊戲玩法，但先做不兌現遊戲內交易；真實 ICP 市場和 5% 佣金暫緩。


---

## 最新完整玩法範圍（2026-12-20）

權威細節見 [docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md](NEON_EDEN_GAMEPLAY_SYSTEMS.md)。不得漏掉：
- 玩家手動探索、自己找線索，不做一鍵自動走路、自動尋路跑任務或掛機刷裝。
- 劇情職業轉職：無籍者起步，找導師、做個人委託、收集證據、完成職業試煉，才取得專精。
- 初階職業：破陣者、訊網師、幽行者、界面客、行商師。行商師是正式職業，能在城市、郊區、Boss 危險區外圍和高階區域賣藥水、彈藥、裝備、情報、鑑價、義體校準、寄售、交通票和撤離用品；管理商隊、庫存、供需和危險商路。
- 每種敵人有原創生態刻印卡，可鑲嵌武器／護甲／義體；Boss 卡稀有且有不同 Build 效果，設公開掉落表和保底素材，不承諾投資升值。
- 長期玩家市場可交易伺服器驗證掉落的刻印卡和合格裝備；物品需唯一 asset ID、掉落收據、owner 和 escrow；離線物品不能直接進全球市場。第一版先做不可兌現遊戲幣 mock market，真實 ICP 市場佣金暫緩。

## 最新收益優先順序

目前使用者的第一階段收益目標是 X 推廣自己的遊戲，喜歡的人自願直接轉 ICP 到開發者自有錢包；不由遊戲代收、不託管、不轉移、不抽支持款、不提供任何遊戲內回饋。詳見 [NEON_EDEN_CREATOR_SUPPORT_MODEL.md](NEON_EDEN_CREATOR_SUPPORT_MODEL.md)。市場交易佣金屬長期選項，不是現在的第一收入來源。

## 實機截圖的誠實規則

G1 可玩功能未完成前，沒有 NEON EDEN 實機遊戲截圖。不得把設計示意圖／生成美術叫作實機畫面。每次真正功能更新後，要以 Android App instrumentation 或 TANK5 真機擷取圖片，記錄 commit、APK version、裝置、日期、解析度和測試流程；模擬器／真機清楚分開。截圖規範見 [NEON_EDEN_SCREENSHOT_LOG.md](NEON_EDEN_SCREENSHOT_LOG.md)。


---

## 最新大型多人玩法與經濟硬規則（2026-12-20）

完整規格見 [NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md](NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md)。

- 六城各有獨特商業特色、城市 Boss、Boss 刻印、城防場景和攻城目標。
- 公會可進行三階段攻城，奪城後由城主治理 7 天；NPC 商店服務稅在 2%–4% 可調，初始假設 3%，稅池 50% 城市基金、30% 公會城庫、20% 城主綁定遊戲津貼。
- 城主所得只限不可兌現遊戲內資源和治理權，絕不轉換 ICP／現金。
- **裝備不設耐久、不修理、不折舊、不死亡掉落。** 裝備歸屬感以取得紀錄、改造歷史、刻印、徽記和收藏展示建立。
- CRED 要有有限 Faucet 和真正 Sink；稅收移轉不算 Sink。用製作、義體校準、刻印服務、消耗品、交通、商隊、城市建設、攻城後勤、mock 市場成交費與非戰力收藏調節通膨。
- 稀有／傳奇／神話裝備、怪物卡、Boss 卡必須低供給且掉落規則公開；不賣掉率、不暗中動態改個人機率。用綁定碎片做自用保底，不讓可交易供給爆量。
- 每週監測 CRED 來源／消耗、玩家餘額分布、物價、稀有物品生成／流通、Boss 卡集中度和城市財政。


> **最新裝備經濟硬規則：不設耐久、不修理、不折舊、不死亡掉落。行商師不得提供裝備修理服務；只提供補給、鑑價、製作、改造、義體校準、插槽／刻印處理、寄售和物流。**


---

## 最新工程事實修正（2026-12-20）

G1-a 已有 Android 原生互動原型源碼，不再是「只有 G0 文件」。TANK5 Home 已有入口，獨立 NeonEdenActivity 建立 NeonEdenCanvas；有雨港 Canvas 場景、手動移動、簡單障礙碰撞、兩位固定 NPC、資料終端、兩階段線索、單一簡易敵人攻擊和 SharedPreferences demo save。

這不是完整 G1 垂直切片，也不代表成功 APK 或真機通過。請以 [NEON_EDEN_ENGINEERING_AUDIT.md](NEON_EDEN_ENGINEERING_AUDIT.md) 為準。下一步沿用現有程式，取得最新 source 的成功 APK artifact、加 emulator screenshot tests，再補完整任務、NPC、地圖、背包、敵人 AI 和 Boss。不要重做或破壞現有 NeonEdenActivity／NeonEdenCanvas。


---

## 六城轉蛋、衣櫃與 RO 風格臨界強化（2026-12-20）

完整規格：[NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md](NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md)。

六城商城各有當地主題轉蛋機，只用不可兌現 CRED 抽限定外觀，不抽戰力。城主可獲城市轉蛋營收的綁定遊戲內分成；初始模型 40% 城市基金、25% 公會城庫、20% 城主綁定津貼、15% 系統移除。不得兌換 ICP／現金，不出售 CRED／抽數。

任何已取得裝備可登錄永久外觀衣櫃，登錄不消耗原裝備，套用外觀只改視覺。+1–+5 安全、+6–+8 風險、+9–+12 臨界；高階失敗可能爆裂當件裝備，但已登錄外觀保留，不連帶刪除其他物品。+9 以上成功出現薄型發光能量膜，純視覺、不加隱藏戰力。

此為最新設計，六城完整機台、衣櫃、城主分成和強化系統尚未實作。不要把企劃當程式或實機功能。


---

## CRED-only 遊戲內經濟（不可改成付費）（2026-12-20）

六城城市轉蛋、裝備強化、保護道具、城主津貼均使用玩家遊玩取得的 CRED。任何人都不能用台幣、信用卡、Google Play、ICP、其他加密貨幣或間接付費方式購買 CRED／抽數／強化／防爆道具；CRED 不可兌現或上鏈。轉蛋只給外觀，城主分成只是遊戲內 CRED 重新分配；開發者 ICP 自願支持與遊戲內經濟完全分離。詳見 docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md。


---


## 城市轉蛋的貨幣來源更正（2026-12-20）：純遊戲幣，不是付費項目

六城轉蛋只消耗玩家透過正常遊戲取得的 CRED。CRED 不出售、不用 ICP／現金購買，也不可以透過付費會員、付費通行證、付費禮包、商品贈券或任何間接付費方式取得。不得出售單抽、十連抽、轉蛋券或提高抽率的付費服務。轉蛋只抽外觀，不給戰力；城主分成是不可兌現的遊戲內 CRED。

本專案仍自願公開獎池、機率、保底、重複品兌換和抽取紀錄，作為公平承諾。數位發展部官方處理注意事項明列非付費取得的機會型商品得不揭露該項機率；本專案選擇自願揭露。參考：
- https://law.moda.gov.tw/LawContent.aspx?id=GL000018
- https://www.gamerating.org.tw/Message/MessageView?GroupName=%E6%94%BF%E4%BB%A4%E5%AE%A3%E5%B0%8E&itemid=2530&mid=6&page=0

若未來新增任何直接／間接付費取得 CRED、抽數或抽券的路徑，必須先重新進行法規與平台政策審查。


---

## 最新 G1-a 真實程式與 APK 基線（2026-12-20）

目前 source 已不只兩位 NPC。最新 Canvas 原型有霧雀、季衡、黎醫師；季衡有有限庫存醫療包／彈藥／轉運票商店，黎醫師有「診所補給」支線，包含 CRED 購買和任務報酬。詳細以 [NEON_EDEN_ENGINEERING_AUDIT.md](NEON_EDEN_ENGINEERING_AUDIT.md) 為準。

對應 Full Native APK run #30（50600319048）成功，artifact 17355757397；包含真實 Prepare engine、ARM64、16 KB zipalign／ELF、APK signature 檢查。它是 Debug APK，尚未 TANK5 真機驗收，也沒有 screenshot PNG。

新聊天不要重做商店／診所支線；先做 run #30 真機驗收和 instrumentation screenshot，再完成 G1-b 主線、地圖、背包、敵人 AI 和 Boss。


---

> **H24 最新權威覆蓋（2026-12-20）：** 使用 [NEXT_CHAT_PROMPT.md](NEXT_CHAT_PROMPT.md)、[NEON_EDEN_PROGRESS.md](NEON_EDEN_PROGRESS.md) 和下列新規格作為最新決策。六城是六個敵對出生陣營，各有安全區、出生被動與三條技能樹；不同出生城市玩家在本城安全核心外可以互相攻擊。隱藏職業零界行者要在角色初生時自行找到出生城禁區的零號遺物。**零界行者每次死亡最多隨機噴出一件穿戴裝備，直接落在地圖讓玩家爭奪；不是整包死亡箱。**背包／倉庫不噴，普通職業完全不掉裝。被噴的是唯一原 asset_id，拾取只轉移 owner 不創造副本。詳見 [六城/PvP/零界行者規格](NEON_EDEN_SIX_FACTIONS_PVP_HIDDEN_CLASS.md) 和 [ICP Asset Ledger](NEON_EDEN_ASSET_LEDGER_SECURITY.md)。

> **H24 住宅／收益覆蓋：** 六城各有永久私人住宅系列，以 ICP 一次購買，帳號 Principal 持有，角色死亡不會失去。雨港港灣生活台、鐵潮機械工坊展間、冠霧全息檔案館、玻璃庭共生花圃、灰潮社區生活廳、失訊零訊記憶劇場。這些功能屬生活、收藏與社交，不提供戰力、Boss 掉率、稀有裝備、CRED 產出或 PvP 優勢；免費公共旅舍仍可完整遊戲。網站名為 NEON EDEN Nexus，登入使用 Internet Identity、付款由玩家自持 ICP 錢包簽署、後端核對 Ledger block 才啟用房屋權益。首版逐筆付款，不先代管玩家 ICP 餘額；subaccount 儲值延後至合規審查。詳見 [六城住宅規格](NEON_EDEN_HOUSING_DISTRICTS_ICP.md) 和 [Nexus 官網規格](NEON_EDEN_CHARACTER_LIFECYCLE_REVIVAL.md)。

> **平台／法規紅線：** Internet Identity 是登入身分，不是錢包；不同 app origin 可能產生不同 Principal，官網與 App 必須解決同一帳號身份綁定。Google Play 數位商品付款必須另外符合 Play policy；Direct APK 的 ICP 付款與 Play build 分流。台灣《虛擬資產服務法》已公布但截至 2026-12-20 官方資料仍標示未施行；任何 ICP 儲值、代管、提款或市場服務上線前必須重新查法規並取得律師意見。

本階段新增以上規格，不代表住宅 UI、Nexus 官網、ICP Canister、真實收款或全球 PvP 已實作。


---

> **H25 最新權威覆蓋（2026-12-20）：** 六城之間新增中立城「交界廢都 Eclipse Junction」，不屬於六城。神機錯亂者（Null Wraith；舊暫名零界行者）的住宅區位於中央城「失序居留帶 The Unmoored Quarter」，不屬六城領土。中央城只有回火廢場是動態安全區：主線大 Boss 重組／重生週期啟動安全；Boss 被六城勢力擊殺後安全解除，中央城全面 PvP；下一輪重組重新啟動。住宅不是安全區。

> **H25 Contract Zero：** 玩家從六城出生地、保持未完成一般主職業轉職的狀態，必須自行手動穿越敵對區域直闖主線大 Boss 核心，找到沒有地圖標記的「第七份無主委託」，完成試煉並自願接受誓約才能成為神機錯亂者。不得一鍵導航／付費解鎖。Boss 暫名原初機神・零心 The First Engine: ZEROHEART。官方職業名採「神機錯亂者」，不要繼續混用舊名。

> **H25 ICP 收益合規：** 不協助規避法律；不改名儲值、不偽裝捐款、不用境外網站／人頭錢包／拆單規避。早期預設以合規法幣支付銷售房屋／角色服務，營運者用自有資金透過合法可用的合規虛擬資產服務商買入 ICP；玩家商品直接 ICP 付款需台灣律師書面分類後才啟用；不代管玩家預存 ICP。沒有對價的創作者支持可獨立收 ICP。詳見 [ICP 合規營收計畫](NEON_EDEN_ICP_REVENUE_COMPLIANCE_PLAN.md)。

本階段僅更新設計規格，不表示中央城、Contract Zero、住宅、官網、Canister 或付款程式已實作。


---

> **H28 最新雙世界進度決策：** 全球大世界 progression 會反哺本地世界。Global 職業轉職解鎖對應生活派工；等級逐段提升 Local CRED／普通材料收益；裝備精通解鎖本地工坊圖樣和展示；世界 Boss 勝利解鎖本地記憶研究。派工仍是全帳號 24 小時一次點擊、一次領取，缺席不累積。收益階梯：全球 Lv.1–9=20、Lv.10–24=22、Lv.25–49=24、Lv.50–79=26、Lv.80–100=28 Local CRED；普通材料階段加成最高 +4。詳見 [雙世界架構](NEON_EDEN_LOCAL_ONLINE_HYBRID_ARCHITECTURE.md)。

> **H28 安全底線：** Global → Local 只解鎖本地內容；Local → Global 不接受任何貨幣、裝備、等級、任務、探索、Boss 或掛機資料。只有純外觀偏好可同步。本地所得永遠不是 ICP／World CRED／NFT，也不能轉成全球資產。LocalProgressionBenefits 必須從已由權威線上服務驗證的全球 profile 建立；本身不是簽章驗證器。


## H29 實作覆蓋 — Local Dispatch
- 本地生活台已存在 NeonEdenCanvas source：HUD 右上入口，touch／Start／Menu 開啟；面板顯示 Local CRED、素材、24h timer、三種 Starter job 和一次領取按鈕。
- LocalDispatchLedger 獨立保存 daily_dispatch；Story save 保存 story_world。兩者均用 Android Keystore AES-GCM + AtomicFile + noBackupFilesDir。
- 舊 SharedPreferences 只有在加密存檔成功後才清除。若加密讀取失敗，fail closed，不回退 plaintext。
- Starter 每 24h 20 Local CRED；材料：4 廢料／4 共生草藥／2 補給印記。缺席多日只領一次。
- 不可信離線時間、Root／Hook／App patch／時間前推只可能影響 local-only progression；不能改變全球資料。Global profile API／Canister 尚未實作，Starter-only。


## H29 Full Native 最終驗證 — run #63 success

- [Full Native run #63](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206) completed / success；source commit `0ea848ace13dd740631040017ac58488535cdc69`。
- H29 rules tests、Prepare engine、完整 Gradle APK、Prepare 資產驗證、zipalign 16 KiB、apksigner、16 個 ARM64 ELF alignment 與 artifact upload 全部通過。
- [APK Artifact ZIP](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206/artifacts/17358637987)，artifact ID `17358637987`；到期 2027-01-19 09:41:05 UTC。
- ZIP SHA-256 `b77ac7ec357efb0a1642d045d1319e41bd96ecbe1b5495501845fdd3680c7878`；APK SHA-256 `8dcc376d73bef25de100ed7fc216eaa6d32103fef073d727b47d8e46ed479b4d`。
- APK：`dev.nxnative.android.tank5` / 0.1.2 / versionCode 100200 / arm64-v8a / 142,143,026 bytes。
- #62 的單一 `resourceDisplayName` 方法引用錯誤已修正為 `dispatchResourceName`，#63 重新完整建置成功。
- Emulator PNG 與 TANK5 真機驗收仍未完成。


[H29 Debug 簽章與本機存檔安全](TANK5_DEBUG_SIGNING_AND_SAVE_SAFETY.md)；Run #30 與 Run #63 APK 的 signer 憑證不同，若手機已有舊測試版，不得直接解除安裝或清除資料。固定 Release key 尚未配置。


## H30 城主流亡／反攻／返城／全陣營均分覆蓋
使用者已指定：六城原城主為原有 Boss NPC；首次失敗流亡中央城並強化 ZEROHEART、開隱藏區；六位全叛逃才開神機錯亂者公會反攻；反攻時原城主 Boss NPC 在戰場與神機錯亂者並肩攻打；成功後同一 NPC 回城恢復城市 Boss／城主；奪回城的淨 CRED 由全體合資格神機錯亂者帳號平均分享，不限勝利公會。失敗則原城主撤回 ZEROHEART。詳見 [H30 規格](NEON_EDEN_CITY_LORD_RETURN_AND_FACTION_REVOLT.md)。H30 Java domain model／JVM tests 已加入，CI 待核驗；多人 AI／公會／Canister／分紅 UI 未完成。


## H38.2 自主學習與最新驗證補充

- AI 隨行夥伴要能主動發現未知、提出問題、研究、試做技能、反思並量測進步；也要能與主人一起學習新主題，保留共同學習日誌。
- 設計詳見 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md` 第 14–17 節。規格完成不代表 Android／Windows runtime 已實作。
- Full Native #117 與 Android validation #568 成功是 H37 工具導航版本的建置證據；H38.2 最新 Android validation #601 當時仍 in_progress。任何新聊天都要重新查最新 Actions。


## H39.1 角色像素圖集重構（2026-12-20）

- 新增 `games/neon_eden_steam/scripts/pixel_character_atlas.gd`：玩家、季衡、余姨、黎醫師各自擁有獨立輪廓、服裝像素矩陣、色彩方向與兩張走路影格；不使用生圖額度。
- `rainport_world.gd` 改由圖集讀取角色影格，NPC 有輕微待機循環，玩家移動時切換步行影格；保留原本遊戲互動與規則。
- Smoke test 新增四角色資料、玩家動畫影格差異、角色輪廓差異與未知角色安全回傳檢查。
- 本輪仍是程式化像素美術的第一階段，不等於已達正式商業美術品質；下一步要擴充四方向動畫、人物表情與更多動作，並改善可探索空間與碰撞。
