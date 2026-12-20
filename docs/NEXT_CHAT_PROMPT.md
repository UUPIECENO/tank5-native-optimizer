# 下一個 ChatGPT 聊天 — 唯一接手提示詞（2026-12-20）

> **請把這份文件當成目前最高優先級交接入口。** 先讀完再開始工作。它是給下一個新聊天直接使用的操作提示，不是宣傳文案。若舊文件與本文件衝突，以本文件最新決策為準；若程式碼與文件狀態不一致，先查 GitHub 實際內容和 CI，再更正文件。

## 1. 你接手的是什麼

- GitHub：`UUPIECENO/tank5-native-optimizer`
- 唯一開發分支：`tank5/9400e-g720mc12-foundation`
- Android package：`dev.nxnative.android.tank5`
- 裝置：8849 TANK 5，MediaTek Dimensity 9400e，Arm Immortalis-G720；**MC12 只有在 renderer／driver 明確提供證據時才能確認**。
- 平台限制：只開發 Android 手機 App；禁止開發 Windows／PC／桌面版或跨平台產品。
- 使用者是程式初學者，不要叫他手動改程式、跑命令列、拆 ZIP 或重傳整個大型 repo。能透過已授權 GitHub 工具完成的工作直接完成。
- 回覆使用繁體中文，直接、實際、清楚；不可捏造完成狀態、測試結果、效能、玩家數或收入。

## 2. 原有 TANK5 原生工具不可被破壞

本專案原本是 Valhall Native／Peanuts Native 的 TANK5 Android 原生 Switch 遊戲平台。保留既有：
- 遊戲資料匯入、Library、Prepare、Build、GameActivity 和原生執行環境。
- XCI／NSP／NSZ／XCZ 原生 JNI 能力和檔案處理。
- Vulkan readiness、driver safety、diagnostic、recovery、per-game 設定。
- USB-C／Bluetooth 實體控制器與虛擬按鍵 AutoHide。
- 存檔、設定、更新和既有安全／復原流程。

已知缺口：
- 原生 JNI 有 XCI probe／writeNup／extractExefs 路徑，但首頁單一 XCI SAF 選檔匯入流程尚未完成。
- 現有 .nsp picker 主要支援 NSP Box plaintext NSP，不能宣稱任意加密 NSP 都能匯入。
- 首頁只有第一批 zh-TW 新手字串，並非全 App 繁中完成。
- 控制器 AutoHide 曾有完整 CI artifact，但 USB-C／Bluetooth TANK5 真機驗收尚未完成。

## 3. 最新 RPG 產品決策（不可改回早期刷怪 RPG）

產品名：**NEON EDEN：AFTERLIGHT（霓虹伊甸：殘光）**。
原創城市：**Vesper 霧環城**。

使用者否決了早期偏向普通刷怪、固定三職業的 RPG 草案。最新方向是：以成熟開放城市賽博龐克 RPG 的城市沉浸、角色自由、任務分支與生活感為品質標竿，重新創作一款 TANK5 Android 原生 2D 遊戲。

**重要版權邊界：不是 Cyberpunk 2077 官方移植、非官方重製或原作轉檔。** 不拆包、不抽取、不轉換原作資產；不複製其程式碼、角色、城市、派系、任務、台詞、音樂、音效、模型、貼圖、UI 或品牌。所有遊戲內容必須原創或有明確授權。只借鑑高層次設計原則。

### 玩法要求

- 2D 斜俯視／等角 2.5D、橫向手機優先；不是陽春平面刷怪場景。
- 連接式開放街區，可進入街道、室內、商店、住宅、屋頂、地下交通和工業設施。
- 城市有 NPC 日程、人物關係、街區事件、派系、人脈、聲望、警戒、監控、交通、停電和社區變化。
- 重要任務至少兩種解法：潛行、駭入、交涉／交易、槍械或近戰；結果必須改變人物、派系、商店、街區或後續任務。
- 不固定職業。體能、反射、技術、神經、交涉、義體、技能與裝備共同構築近戰／槍手／駭客／潛行／混合玩法。
- 即時 2D 槍械／近戰、掩體、視線、彈藥、裝填、裝置、駭入與警戒；Boss 有前搖、反制和階段機制。
- 玩家有可互動公寓／工作間：睡眠存檔、收納、武器與義體改裝、電台、訊息、收藏、夥伴。
- 原創街區：雨港下層、冠環商務層、灰潮住宅帶、鐵潮工業區、玻璃穹頂區、失訊地下網。
- 原創派系：城務協議局、灰潮互助會、零號診所、靜電電台、鏡面董事會。
- 原創視差雨城、精細角色與武器動畫、光影、粒子、環境音、Dark Synth／Industrial Electronic 配樂和獨立音效。
- 操作必須適合 TANK5 觸控及 USB-C／Bluetooth 控制器；接上成功分配的控制器後沿用 AutoHide。
- 離線主線必須可玩。ICP 不能成為進入單機內容的前置條件。

## 4. ICP／DFINITY 與收入目標

本機玩法穩定之後，才逐步加入自願 Internet Identity、角色雲端同步、好友、公會、全球委託／世界事件、排行榜與賽季。即時走位、碰撞、攻擊每幀留在手機；ICP 用於身份、持久狀態、社群、全球事件和付款權益。

收入設計：免費本體；玩家自願明碼購買外觀、武器造型、服裝、夥伴外觀、公寓裝飾、原聲帶、完整劇情章節。不能賣戰力、賭博抽卡、遊玩提款或承諾獲利。營收目標是逐步支應 GPT 訂閱與必要營運成本，**絕對不能保證一定賺錢**。

付款先在 ICP 測試網，驗證收款方、金額、memo／order reference、唯一 Ledger block index、防重放、冪等交付、少付、錯帳戶、取消和退款後，才能考慮主網。cycles 由營運者準備並監控。私鑰、助記詞、恢復資料、未驗證收款資料不得放進公開 repo、APK 或前端。不要把使用者之前提供的候選 64 位字串直接認定成 Principal 或 ICP Ledger 收款帳戶；需唯讀核驗格式、控制權和小額測試，而且不得把私密資料寫進公開文件。

## 5. 目前真實進度

### 設計文件

已建立／更新：
- `docs/NEON_EDEN_CITY_RPG_DIRECTION.md`：最新開放城市 RPG 規格、街區、派系、義體、任務、UI、G1 與版權紅線。
- `assets/neon-eden-city-rpg-direction.svg`：概念架構圖，明確標記非遊戲截圖。
- `docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md`：完整主提示詞和每階段更新規則。
- `docs/NEON_EDEN_PROGRESS.md`：可驗證里程碑。
- `docs/NEON_EDEN_ICP_ARCHITECTURE.md`：ICP／DFINITY 設計基線。
- `docs/NEON_EDEN_STEAM_DESIGN_RESEARCH.md`：高評價作品設計研究。
- `docs/TANK5_CYBERPUNK_UI_SPEC.md`：原生 App 和 RPG UI 規格。
- `docs/WORKLOG/2026-12-20-neon-eden-open-city-rpg-pivot.md`：本次方向修正紀錄。
- `docs/CHATGPT_HANDOVER.md`：歷史交接與 H11 最新完整交接。

### RPG 程式狀態

**最新真實狀態：G0 設計文件完成；G1-a 已有三 NPC、CRED 有限庫存商店、診所補給支線和 Android Canvas 互動原型；完整 ARM64 原生 APK run #30 成功。G1-b 完整垂直切片、實際 App screenshot、TANK5 真機驗收尚未完成。** 以最新 H19／Engineering Audit 為準。
- RPG Activity／Renderer／真正可玩場景：未實作。
- 城市地圖、碰撞、角色、戰鬥、槍械、潛行、駭入：未實作。
- NPC、派系、任務分支、城市後果、公寓、存檔：未實作。
- 正式原創 sprite／動畫／音樂／音效：未完成。
- Internet Identity、Canister、好友、公會、全球事件：未實作。
- ICP Ledger 商城、付款、主網和收入：未實作，目前沒有 RPG ICP 收入。
- TANK5 真機 RPG 測試：未執行。

### 已知原生 APK CI 基線（不是 RPG build）

- Run #23：`50593888676`
- URL：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593888676
- Source commit：`1a31dcf04648fe9c4e2574aaac2420df4d3ebe5d`
- Job：`156114232480`，主要建置步驟均成功。
- Artifact ID：`17353201880`
- Artifact 名稱：`TANK5-Native-Optimizer-Full-APK`
- ZIP 大小：118,988,128 bytes
- ZIP digest：`sha256:99bc08ab27bdcd1c9ecc05994805dcfdeecc25748cd06c109fe53d07ca04bce9`
- Package：`dev.nxnative.android.tank5`
- 它是 Debug APK，不是正式 Release；CI success 不等於 TANK5 真機驗收，也不表示 RPG 已存在。
- 此 artifact 的原始建置 source commit 是 zh-TW 第一批程式修改的 commit，不包含本次 RPG 文件變更。

## 必讀商業化補充\n\n閱讀 `docs/NEON_EDEN_MONETIZATION_PLAN.md`，遵守 Play／Direct 付款渠道隔離、ICP Ledger 核驗、cycles 預算與無收入不得宣稱有收入的原則。收益策略已文件化，但商城、付款、Canister 和實際交易均未實作。G1 可玩內容與玩家測試優先，不能先做真錢包付款。\n\n## 6. 下一階段 G1 — 直接動手，不要再只寫企劃

### 第一輪：先查工程底層
1. 讀 `AGENTS.md`、`PEANUTS.md`、`README.md`、本檔、`docs/CHATGPT_HANDOVER.md` 最後一節、RPG direction、progress、UI spec 和最新 WORKLOG。
2. 查唯一開發分支最新 HEAD，確認各文件和 source code 實際狀態；查最新 Actions，不要使用過期 CI 狀態。
3. 檢查 Android Activity lifecycle、Gradle、theme、renderer／Surface、assets、input、touch、controller、storage、save、test 和現有依賴。
4. 比較現有技術與可行的原生 Android 2D renderer。先提出工程決策記錄，再用最小可測試方案實作；不得未檢查就引入大型框架。
5. 確認 NEON EDEN 與 Switch Native 功能完全分離；原本匯入／Prepare／執行流程不得被 RPG 改壞。

### 第二輪：雨港下層 G1 可玩垂直切片

G1 目標不是只有一個會走路的 demo，而是 15–25 分鐘可重玩、可存檔的任務：
- 連接街道、夜食攤、診所、住宅、屋頂和能源站。
- 至少 3 位有名字、對話、立場和簡單日程的 NPC。
- 主線「第七分鐘失蹤」與至少 2 條不同玩法支線。
- 至少一個任務有潛行／駭入／交涉／戰鬥兩種以上有效解法，結果可見。
- 近戰／槍械／駭入初始構築，至少兩種義體且有取捨。
- 至少兩種敵人行為與一個有前搖、反制、階段機制的 Boss。
- 報酬、裝備、情報、派系／警戒變化、公寓／工作間存檔和改裝入口。
- 基本原創視差場景、動畫、環境音／戰鬥音效；不以空白方塊冒充正式畫面。
- 觸控和 Android 實體控制器均可操作。
- 原子存檔、版本號、重開還原、取消／離開和錯誤恢復。

### 第三輪：驗收
- 編寫可測試邏輯與 Android 單元／儀器測試。
- 執行完整 full-native ARM64 APK workflow，確認原本 Prepare assets、簽章、zipalign 和 16 KB ELF。
- 若可執行 UI／instrumentation，保存實際截圖；概念 SVG 不得當作實機圖。
- TANK5 真機測試獨立列出：觸控、控制器、音訊、畫面、存檔、效能和至少長時間穩定性。沒有裝置測試證據就寫未測。

## 7. 每個階段的零遺漏交接制度（強制）

每個有意義的階段完成或暫停前，**同一個開發分支必須完成以下所有項目**：

1. **GitHub 首頁 README**：詳細說明新增功能、玩家入口、操作流程、介面或示意圖、實際完成度、限制和下一步。
2. **Progress 看板**：逐項分開「企劃／程式已寫／測試通過／CI 通過／真機驗收／ICP 部署／實際收入」。
3. **Master Prompt**：同步最新需求、最新設計決策、工程紅線和下一階段命令。
4. **Handover**：記錄日期、branch、source commit、修改檔案、實際測試證據、CI run／artifact、失敗和未完成事項、下一聊天完整提示詞。
5. **Worklog**：新增一份階段工作紀錄，保留決策原因和做過的工作。
6. **UI spec 與架構圖**：更新操作畫面、資訊層級和模組關係。概念圖必須標註「設計示意，非實機截圖」。
7. **下一聊天專用提示檔**：更新 `docs/NEXT_CHAT_PROMPT.md`，不得只寫「請繼續」；要讓另一個聊天不需要使用者重講需求。
8. **回讀驗證**：更新後重新從 GitHub 讀回所有文件，確認檔案存在、連結正確、狀態沒有矛盾、舊資訊已標為歷史。
9. **APK／真機／ICP 證據**：有產出時記錄 run ID、artifact ID、hash、package/version、簽章、16 KB、裝置測試、Canister ID、Ledger 交易等；沒有產出就明確寫未執行。
10. **聊天結尾交接**：回覆使用者時附首頁、進度、工作紀錄、提示詞和交接連結，清楚列已完成與未完成。不能把計畫說成完成。

每次階段交接的建議標題：
- S0：工程盤點與技術選型
- S1：原生遊戲入口與 renderer 骨架
- S2：雨港下層場景與玩家操作
- S3：任務／NPC／多解法
- S4：戰鬥／義體／Boss
- S5：公寓／裝備／存檔
- S6：聲畫／效能／真機驗收
- S7+：ICP 全球互通與商業化

## 8. 本檔版本規則

每次完成階段後，更新本檔首頁的「目前狀態」和末尾的「下一聊天提示詞」，同時更新 README、Progress、Master Prompt、UI spec、Worklog、Handover。保持一份最新權威版本，過期提示詞要標「歷史／已取代」，避免新聊天讀錯。

**接手者第一項工作：讀本檔，然後開始 G1 工程盤點；不要問使用者已經回答過的產品範圍問題。**


---

## 9. 收益與 ICP 商業化最新決策（2026-12-20）

先讀 [docs/NEON_EDEN_MONETIZATION_PLAN.md](NEON_EDEN_MONETIZATION_PLAN.md)。目標是讓 NEON EDEN 透過玩家自願購買高品質內容產生真實營收，逐步支應 GPT 訂閱與營運費；不保證收入。

建議 SKU：免費序章／Demo、一次性 Supporter Pack、角色／武器純外觀、公寓裝飾、完成後的故事章節、原創 OST／數位美術集。不賣戰力、不賭博抽卡、不 Play-to-Earn、不發可提款遊戲代幣、不製造 FOMO。

**付款渠道硬規則：**
- Google Play 版本的數位商品原則上使用 Google Play Billing；不要在 Play build 內放 ICP wallet 外部付款連結，除非符合當時的國別／方案例外並完成註冊。
- Direct APK 版本才評估玩家自持 ICP 錢包付款，並先完成台灣法規、錢包整合、安全審查和測試網。
- 共用 SKU／權益服務，但付款驗證器分開。
- 先商品模型與 mock ledger，再 local replica／test ledger；付款需核對 Ledger、收款 Principal／subaccount、金額、memo、時間、block index，且冪等發貨。
- 私鑰、助記詞永遠不進 App、repo 或聊天。

ICP cycles 用於 canister compute、storage、messages；需要監控餘額與 freezing threshold，線上功能低餘額降級，離線主線不受影響。DFINITY grants 截至 2026-09-14 論壇回覆仍暫停，不能當成收入來源。

### 下一個聊天的商業任務
G1 可玩切片優先於錢包和商城。先驗證遊戲好玩與 30–50 位封閉測試者需求，再實作商品／權益 schema、商品頁和 mock payments。只有本機遊戲與退費流程穩定後，才做 ICP 測試網；主網付款須完成法律、商戶帳戶、交易安全、退款、稅務與 cycles 審查。


---

## 本機修改與收益保護（最新硬性要求）

**純離線且由手機自行判斷購買權益的系統一定能被有能力的玩家修改；不能承諾 0 破解。** 不能以本機存檔旗標、APK 裡的隱藏變數或前端購買 callback 作為付費解鎖依據。

最近查核（2026-12-20）：GitHub repository `UUPIECENO/tank5-native-optimizer` 目前 visibility 是 **Public**。正式商業化前建議改為 Private，限制原始碼和 CI 存取；但 Private 不會讓已公開 forks 或下載副本消失。未經使用者明確授權不可變更 repo visibility。GitHub 官方說明：https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/managing-repository-settings/setting-repository-visibility

安全設計：
- Google Play 版：Purchase token 送安全後端查 Google Play Developer API；只有 PURCHASED 才發放、PENDING 不發放；後端追蹤退款／撤銷／重複通知；評估 Play Integrity 檢查 App 完整性。官方：https://developer.android.com/google/play/billing/security 、https://developer.android.com/google/play/billing/backend 、https://developer.android.com/google/play/integrity/overview
- Direct APK／ICP 版：後端／Canister 核對 Ledger 交易後寫入權益；簽發包含 Principal、SKU、版本、期限、nonce 的 entitlement ticket。簽章私鑰留在後端，App 只放驗簽公鑰。離線使用可有短期寬限，但不能假裝這能阻止高手 patch。
- 所有線上經濟、商城、排行榜、公會、交易和世界 Boss 由後端／Canister 保存權威資料；不能相信玩家本機傳來的金幣、掉落、排名或付費旗標。
- 已購單機內容可離線使用；不因斷網刪存檔或封鎖免費核心內容。線上競爭功能只接受經驗證客戶端及伺服器資料。
- Release signing key、ICP 管理金鑰、Google service account、私鑰／助記詞不得進 repo、APK 或聊天；使用 GitHub Secrets／受限安全儲存。R8／資產加密只是提高破解成本，不是絕對保護。

詳細方案請讀 `docs/NEON_EDEN_MONETIZATION_PLAN.md` 第 14 節。



---

## 10. 收益模式最新修正：X 推廣＋玩家自願直轉 ICP

使用者澄清目前想法：他只是透過 X 推廣自己製作的遊戲，喜歡的人自願把 ICP 直接轉入開發者自己的錢包。**這是第一階段的優先收入模式**，不是遊戲代收、不是玩家間交易、也不是平台抽佣。

- X 發遊戲實機片段、開發日誌、功能更新和官方下載／介紹連結。
- 官方置頂貼文可提供經核驗的 ICP 主網收款地址，玩家自行用錢包轉帳；資金直接進開發者自有錢包。
- 支持完全自願；不以支持金額解鎖裝備、徽章、權益、數位內容或特權，不提供對價回饋。
- 遊戲與 X 不保管玩家私鑰、不代收、不交換、不託管、不代轉 ICP，也不抽取支持款。
- X 本身不會因貼文自動發 ICP；只有玩家主動轉帳才有支持收入。
- 候選 64 位 hex 字串沒有確認前不可公開；先確認主網、legacy account 格式、控制權與小額測試，並保持私密金鑰不外流。
- 台灣稅務上不能簡單宣稱「叫捐款就免稅」。財政部對網路創作者的平台打賞／分潤收入已有所得和營業稅相關規範；直接 wallet-to-wallet 的法律及稅務判定要依實際事實確認。保存交易與估值紀錄。

Google Play 官方政策對 P2P tip 有例外：100% 交付創作者且不提供任何數位內容／服務（包括徽章、貼紙）時，不要求 Play Billing；任何回饋會改變條件。https://support.google.com/googleplay/android-developer/answer/10281818

先讀 `docs/NEON_EDEN_CREATOR_SUPPORT_MODEL.md`。

玩家裝備市場與怪物卡交易仍保留為長期遊戲功能，但先做不兌現的遊戲內市場。真實 ICP 裝備交易、託管或平台佣金暫緩，待法律與平台政策審查後再決定。原先 5% 市場佣金不再是現階段收入模型。


## 11. 最新整合遊戲系統與畫面證據（2026-12-20）

請把以下文件當作本次最新具體玩法範圍，不要遺漏：
- `docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md`：手動探索、開放城市、主支線、劇情職業轉職、五種初階職業（破陣者、訊網師、幽行者、界面客、**行商師**）、商人跨區域攤位／補給／鑑價／義體校準／寄售／交通與撤離服務、怪物專屬 Bio-Trace 刻印卡、Boss 稀有卡、裝備插槽、拆卡、玩家市場、物品唯一 ID 與防複製規格。
- `docs/NEON_EDEN_CREATOR_SUPPORT_MODEL.md`：目前第一階段收入是 X 推廣後玩家自願直轉 ICP 到開發者本人控制的錢包；不代收、不託管、不代轉、不抽佣、不給遊戲內回饋。候選錢包字串沒有核驗前不可公開。
- `docs/NEON_EDEN_MONETIZATION_PLAN.md`：收入策略、APK 修改風險、權益保護和市場長期規劃。
- `docs/NEON_EDEN_SCREENSHOT_LOG.md`：所有真實遊戲截圖的證據登記；目前明確記錄**已有原型 source 和成功 APK，但尚無 RPG 實際執行截圖**。
- `assets/neon-eden-progress-dashboard.svg`：可視化進度資訊圖，不是遊戲畫面。

最新使用者明確要求：
1. 不做免洗手遊自動尋路／一鍵走路／自動任務／掛機刷裝；玩家自己探索。
2. 職業由導師故事、任務、證據和試煉解鎖，不是一鍵選職。
3. 正式包含行商師，能在安全城市、郊區、Boss 區外圍和高階地區賣藥水、裝備、補給、交通票／撤離用品，並管理商隊、鑑價、義體校準和寄售。
4. 每種怪物有自己特色的原創刻印卡可鑲裝；Boss 卡稀有且有獨特 build 效果。
5. 長期玩家市場可交易合格怪物卡與裝備；每件物品唯一 asset ID 和伺服器來源紀錄，本機離線掉落預設不可交易。第一版先用不兌現遊戲幣 mock market。
6. 收入第一優先為 X 推廣＋玩家自願直接 ICP 支持到開發者自有錢包。市場 ICP 交易佣金暫緩，不能把舊 5% 假設當已定方案。

### 真實畫面要求

不能用概念圖冒充實機畫面。G1-a 原型 source 已存在，但在成功建置並執行前，首頁仍應明確標示沒有 NEON EDEN RPG 實機圖片。G1 必須加入 Android instrumentation／UI screenshot 測試，將真實 APK 執行畫面存為 GitHub Actions artifact；每張圖記錄 commit、APK version、裝置（emulator 或 TANK5）、日期、解析度和測試路徑。模擬器圖不得標真機。

### G1 直接執行
先工程盤點，再建立獨立 RPG Activity／Renderer 和雨港下層 15–25 分鐘垂直切片；保留原 Switch Native 功能。切片需手動探索、碰撞、NPC、主支線、多解法、戰鬥、Boss、存檔與觸控／控制器。職業、行商師、怪物卡和市場在 G1 playable foundation 後逐階段加，不得只繼續寫企劃。


---

## 12. 最新新增：六城領主戰、稀有供給與反通膨（2026-12-20）

必讀 [docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md](NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md)。

六城：雨港、鐵潮、冠霧、玻璃庭、灰潮、失訊。每城有城市 Boss、Boss 專屬刻印、特色 NPC 商業與三階段公會攻城。城主任期建議 7 天；NPC 商店服務稅率 2%–4%，初始 3%；稅池 50% 城市公共基金、30% 公會城庫、20% 城主綁定津貼。這些都只是不可兌現 CRED，不會發 ICP 或現金。

**裝備永久保留：不設耐久、不修理、不折舊、不因死亡掉落。** 裝備記錄來源、改造、刻印和個人徽記，鼓勵長期陪伴。

遊戲幣 CRED 必須有有限 Faucet 和真正 Sink；稅收分配不是 Sink，只有支付給系統服務才是 Sink。稀有／傳奇／神話裝備和 Boss 卡低供給、掉率透明且版本化；不賣掉率、不暗中對不同玩家調機率。用角色綁定 Boss 殘響碎片做自用保底，但不可大量增發可交易 Boss 卡。重複刷怪不大量產生 CRED。玩家市場先用不可兌現遊戲幣 mock，真實 ICP 市場與佣金延後。

G1 原生可玩切片優先；六城、公會戰、城主稅收與經濟系統是後續里程碑，不要只繼續寫規格。

---

## 13. 六城領主戰與遊戲經濟最新交接（最高優先）

新聊天必須閱讀 [docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md](NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md)。

使用者最新確認：
- 六城各有不同文化、商店、需求、城市 Boss、Boss 刻印和攻城戰場。
- 公會可攻城佔領，城主從 NPC 商店服務交易取得遊戲內 CRED 稅收分配；初始測試稅率 3%（2%–4% 範圍），分配為 50% 城市基金、30% 公會城庫、20% 城主綁定津貼。不得兌換 ICP／現金。
- 攻城戰多階段、多路線、攻守目標，不是只有互相 PK；任期建議 7 天，公會初期最多同時佔一城。
- **不可加入裝備耐久、修理費、裝備折舊、死亡掉裝或強制裝備維護。** 裝備要永久保留，透過來源、改造、卡片刻印、徽記和收藏紀錄建立歸屬。
- 稀有裝備與 Boss 卡供給必須低且透明；掉落表版本公開，不賣掉率、不暗中動態調個人機率。保底以角色綁定碎片完成，避免增加可交易卡供給。
- CRED 有有限 Faucet 與真正 Sink；稅收分配是轉移，只有支付給系統服務並移出流通才是 Sink。Sink 用製作、插槽／鑲嵌、卡片拆卸、義體校準、藥水彈藥、交通、商隊、城市建設、攻城後勤、mock 市場成交費與非戰力收藏。
- 新手基礎補給需可負擔；不以死亡罰款、每日租金、離線扣錢控制通膨。

此階段已文件化，尚未實作。G1 原生可玩切片仍是下一個程式里程碑。

> **最新裝備決策補充：行商師不提供玩家裝備修理，遊戲沒有裝備耐久或修理系統。商人服務是補給、販售、鑑價、製作、改造、義體校準、插槽／刻印處理、寄售與物流。**


---

# 最新程式狀態校正（2026-12-20）— G1-a 原生原型已存在

本節優先於本文件較早的「只有 G0 文件／G1 尚未開始」敘述。詳細證據見 [docs/NEON_EDEN_ENGINEERING_AUDIT.md](NEON_EDEN_ENGINEERING_AUDIT.md)。

**已存在源碼：**
- MainActivity.buildHome()：TANK5 首頁已顯示「進入 NEON EDEN」入口。
- AndroidManifest.xml：已註冊 .NeonEdenActivity。
- NeonEdenActivity.java：獨立全螢幕 Activity，生命週期會 pause／resume／dispose。
- NeonEdenCanvas.java：Android Canvas 雨港場景、手動觸控搖桿、D-pad／鍵盤／搖桿軸、三位固定 NPC、資料終端、簡易任務階段、單一巡邏機械攻擊和小型 SharedPreferences 存檔。

**未完成：** 完整主線／支線／多解法和結局、NPC 日程／記憶、正式地圖、敵人 AI、Boss、正式背包物件與真正掉落、職業轉職、行商師職業／商隊、裝備與刻印卡、音樂音效、正式美術、Instrumentation screenshot、TANK5 真機驗收和 ICP。現有季衡商店與黎醫師單一補給支線已存在 source。佔位 Canvas art 不是最終美術。

舊 run #23（50593888676）早於原型。Run #25（50599797851）被取消。run #159（50599893340）是較早 UI-only fake-pack debug build，不含最新商店／診所支線。**Run #30（50600319048）已完整成功建置包含商店／診所支線的 full-native APK**，artifact ID 17355757397；source commit e4be15319f1fb57324ef553c017efd9380914de2。

## G1-b 直接接著做

1. 不要重建／取代現有 Activity 入口；沿用三位 NPC／季衡商店／黎醫師支線現有 source。
2. 先用 run #30 APK 做 TANK5 真機安裝與啟動驗收；記錄 APK／artifact／hash／package／version／16 KB 檢查。
3. 加 instrumentation screenshot test 和 Actions artifact，先取得 emulator 真實畫面；TANK5 真機測試另外做。
4. 完成主線狀態／結局和更多支線、完整街區碰撞和室內入口；NPC 第三位已存在，不要重複新增。
5. 加 inventory／drops／真正保存的物品與任務狀態。
6. 加敵人 AI 和真正 Boss 機制；不是只增加敵人 HP。
7. 之後才接職業／轉職、行商、刻印卡、六城攻城與經濟系統。

每階段必須同步更新首頁、Progress、Master Prompt、UI spec、Worklog、Handover、NEXT_CHAT_PROMPT、Screenshot Log、架構／進度圖；回讀確認後再交接。


---

## 14. 使用者最新追加：六城轉蛋、外觀衣櫃、RO 風格強化（2026-12-20）

必讀 [docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md](NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md)。

- 每個城市商城有一台城市主題轉蛋機，消耗遊戲幣 CRED 抽當地特色外觀裝備。
- 城主從所在城市轉蛋機實際營收取得遊戲幣分成；初始提案：40% 城市基金、25% 公會城庫、20% 城主綁定津貼、15% 系統直接移除。不得兌換 ICP／現金，津貼有任期上限。
- 轉蛋只抽外觀，不抽戰力；公開獎池、機率、保底、重複券和抽取紀錄。不出售 CRED 或抽數。
- 任何取得的裝備都可「登錄外觀」到永久衣櫃；登錄不消耗原裝備，套用外觀只改視覺不改數值。
- 強化 +1–+5 安全、+6–+8 風險、+9–+12 臨界。+9 以上失敗可能爆裂單件裝備；先顯示成功／降級／爆裂機率並二次確認。已登錄外觀不因爆裂消失。
- +9 臨界強化成功後出現貼合角色／裝備外型的薄型發光能量膜，+10–+12 更細緻；只屬視覺效果，不藏額外戰力。
- 沒有日常耐久／修理費／自然折舊；高階爆裂是玩家明確自願的風險強化。
- 六城全系統尚未實作。先在雨港 G1 原型做小範圍轉蛋／衣櫃／強化試做，再資料驅動擴展六城。


---

## 最新硬性補充：CRED 只靠遊玩取得，轉蛋／強化絕不付費（2026-12-20）

使用者已明確澄清：六城轉蛋與裝備強化使用的是遊戲內 CRED，不是付費項目。所有接手者都必須遵守：
- CRED 只能透過遊戲內玩法賺取。
- 不得用台幣、信用卡、Google Play、ICP 或任何加密貨幣購買 CRED、抽數、強化次數或保護符。
- 不得以付費禮包、付費通行證、首儲、第三方代充或其他間接方式送 CRED／抽數。
- CRED 不可兌換法幣／ICP，不上鏈、不轉成有價資產。
- 轉蛋只抽六城限定外觀，不含戰力、Boss 卡或可交易戰鬥裝備。
- +9 以上強化使用遊戲內 CRED／材料，爆裂風險與保護道具均不得付費購買。
- 城主分成只是玩家消耗 CRED 後的遊戲內重新分配，沒有任何真實金流；不得額外增發。
- 開發者的 ICP 收益只來自另一條獨立的 X 推廣＋玩家自願直轉開發者錢包，不能與轉蛋／強化／裝備權益掛鉤。

完整說明和 CRED 分帳例子見 docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md 最末的「最終補充」章節。


---

# 轉蛋付費性質更正（2026-12-20）：純遊戲幣，不是付費項目

使用者已明確確認，六城商城轉蛋只消耗玩家透過正常遊玩取得的 CRED，**不是付費項目**。此決策覆蓋較早任何容易被理解為付費轉蛋的描述。

- CRED 只由主線、支線、探索、打怪、Boss、職業任務、城市／公會活動和遊戲內經營產生。
- 不出售 CRED、轉蛋券、單抽、十連抽，不提供可換抽數的付費商品。
- 禁止用 ICP、現金、信用卡、Google Play Billing、付費會員、付費通行證、付費禮包、商品贈券或其他直接／間接付費方式取得 CRED／抽數。
- 不因付費增加抽數、提高機率或加速保底。
- CRED、轉蛋外觀與城主津貼不可兌換 ICP／現金；城主分成純屬遊戲內經濟。
- 仍自願公開獎池、機率、保底和重複品處理，作公平性承諾。
- 數位發展部官方說明將相關機率揭露義務限於直接／間接付費的機會型商品；官方處理注意事項列明非付費取得者得不揭露該項機率。本專案仍主動揭露：https://law.moda.gov.tw/LawContent.aspx?id=GL000018 、 https://www.gamerating.org.tw/Message/MessageView?GroupName=%E6%94%BF%E4%BB%A4%E5%AE%A3%E5%B0%8E&itemid=2530&mid=6&page=0
- 若未來增加任何付費取得 CRED／抽數／抽券路徑，必須先重新完成法規與平台政策審查，不得自行新增。


---

## 16. 最新可下載 APK（2026-12-20）

最新已完成的完整原生 Android APK 是 run #30：
- https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048
- Source commit `e4be15319f1fb57324ef553c017efd9380914de2`
- Artifact ID `17355757397`
- APK SHA-256 `ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da`
- 版本 `0.1.2` Debug、ARM64。
- v2 簽章、16 KB zipalign、16 個 ARM64 ELF PT_LOAD 對齊和真實 Prepare assets 驗證通過。
- 包含現有 G1-a 原型及季衡補給商店／黎醫師診所支線 source。
- 未做 TANK5 真機操作驗收，亦沒有 screenshot artifact；不可宣稱已真機通過。


---

## 最新 source 與 APK 基線校正（2026-12-20）

**目前 G1-a 已包含三位 NPC、有限庫存商店、診所補給支線與 CRED 小型經濟。** 主要新增 source commit：e4be15319f1fb57324ef553c017efd9380914de2。

### 已實際寫入 NeonEdenCanvas
- 霧雀：主線線索。
- 季衡：有限庫存補給攤，醫療包 35 CRED、彈藥包 25 CRED、街區轉運票 60 CRED。
- 黎醫師：診所補給支線；購買醫療包後交付，獲 55 CRED。
- 主線資料終端調查給 80 CRED；巡邏機械原型回收給 12 CRED。
- 可使用醫療包、彈藥；CRED、物資和商店庫存有 SharedPreferences 原型保存。
- 這是 Canvas prototype 功能，不是完整正式商店／行商師／物品資料庫。

### 最新 Full Native CI
- Run #30：50600319048，成功：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048
- Source commit：e4be15319f1fb57324ef553c017efd9380914de2
- Artifact ID：17355757397
- Artifact ZIP：118,999,783 bytes；SHA-256 53ac425d8b3fb3288e5a66670b59d2c173255e75dcb6eef69cf8be39c3a1051e
- APK：142,093,874 bytes；SHA-256 ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da
- package dev.nxnative.android.tank5；versionCode 100200；versionName 0.1.2；arm64-v8a。
- 真實 Prepare engine、zipalign 16 KB、apksigner、16 個 ARM64 ELF PT_LOAD 對齊 0x4000 全通過。
- Debug APK，未做 TANK5 真機驗收，沒有 screenshot artifact。
- run #159 是較早 UI-only fake-pack debug build；不能把它當 Full Native 最新 APK。run #160 已取消。

### 下一個工程步驟
1. 以 run #30 APK 做 TANK5 真機啟動／觸控／手把／音訊／商店和支線驗收；若簽章衝突先保護既有 App 資料。
2. 加 instrumentation screenshot tests，保存雨港、NPC 對話、商店、診所支線 PNG；emulator 與真機標示分開。
3. 完成主線目標與結局、地圖／碰撞、正式 inventory、敵人 AI 和真正 Boss。
4. 再逐步實作 CRED-only 城市轉蛋、永久外觀衣櫃、+9 臨界強化和六城城主攻城。


---

## Run #30 APK 詳細驗證摘要（最新 baseline）

- Full native run #30：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048
- Source commit：e4be15319f1fb57324ef553c017efd9380914de2
- Artifact ID：17355757397；ZIP SHA-256：53ac425d8b3fb3288e5a66670b59d2c173255e75dcb6eef69cf8be39c3a1051e。
- APK SHA-256：ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da。
- APK 142,093,874 bytes；package dev.nxnative.android.tank5；versionName 0.1.2；versionCode 100200；arm64-v8a。
- CI 已驗證真實 Prepare engine、pack assets、zipalign 16 KB、apksigner、16 個 ARM64 ELF 16 KB alignment。
- Debug APK；沒有 TANK5 真機測試，也沒有 Android screenshot PNG。

下一聊天第一件工程工作：使用者可安裝 run #30 APK 後提供裝置回饋；同時加入 emulator instrumentation test 取得真實 screenshot artifact。不能稱作真機已驗收。
