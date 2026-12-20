# DFINITY 合作與產品收入計畫
更新日期：2026-12-20
狀態：研究完成、策略草案；尚未提交申請、尚未聯絡 DFINITY、尚未取得收入或資助。

## 1. 結論先講

**值得把 AI 隨行夥伴放到 ICP 上做，但不應把商業計畫押在 DFINITY 直接買下遊戲。**

我建議把產品分成兩層：
- **NEON EDEN：** 真正的主產品，原創純 2D 城市冒險 RPG。AI 夥伴先在遊戲中被培養，建立角色、性格、關係和專長。
- **EDEN LINK：** 以 Internet Computer 為基礎的可攜式 AI 夥伴服務，負責 Companion ID、使用者身份關聯、裝置配對、權限與撤銷、加密記憶同步和任務連續性。

遊戲提供獨特的角色體驗；EDEN LINK 則是可被其他 ICP 應用或 AI 服務採用的技術產品。**對 DFINITY 提案時，應先把 EDEN LINK 的 ICP 技術價值說清楚，NEON EDEN 是它最容易讓一般人理解的示範場景。**

## 2. 目前 DFINITY 資助現況（2026-12-20）

- DFINITY Developer Grants 官方頁仍介紹資助目標和曾獲資助案例，但單看舊頁面不能推斷申請正在開放。
- 2026-09-14，DFINITY 團隊在官方 Developer Forum 明確回覆：Developer Grants 仍然暫停、當時沒有 DeAI grant 或 targeted RFP 等其他活躍資助計畫，也沒有候補名單。
- 所以目前不能把一般 Developer Grant 當成可立即申請的現金來源；不應花時間找不存在的候補名單，也不應用舊表單當成開放證據。
- DFINITY 的 2026-12 Agentic Enterprise 資料則介紹 Open SaaS、OpenCloud／Cloud Engines 的 early access，並列出 `partnership@dfinity.org`。這代表有合作諮詢入口和生態產品方向，但 OpenCloud 是付費雲端服務，不是贈款；合作信箱也不是資助承諾。
- DFINITY 的 Requests for Startups 舊清單列過 DID Registry、文件分享／協作、Web3 automation 等方向，可作為技術定位參考，不能視為目前正在招募的 RFP。

來源（官方優先）：
1. DFINITY Developer Forum，2026-09-14 資助狀態回覆：https://forum.dfinity.org/t/buhdda-icp-development-update-and-grant-program-guidance/75633
2. DFINITY Agentic Enterprise（2026-12）：https://internetcomputer.org/document-library/agentic-enterprise/
3. DFINITY Grant RFPs／Requests for Startups：https://github.com/dfinity/grant-rfps
4. ICP Canisters 官方文件：https://docs.internetcomputer.org/concepts/canisters/
5. ICP Service Discoverability／ICP MCP 官方文件：https://docs.internetcomputer.org/guides/frontends/service-discoverability/
6. ICP 應用架構官方文件：https://docs.internetcomputer.org/getting-started/app-architecture/

## 2.1 更重要的產品差異：自主學習與共同成長

EDEN LINK 的核心不是將聊天記錄同步到另一台裝置，而是每位角色會在授權範圍內建立好奇心清單、主動提問、研究資料、測試工作方法、記錄失敗並整理技能卡。夥伴依主人確認的偏好和共同經歷改善任務方式；跨裝置同步同一角色的身份、已驗證技能、待辦和加密記憶。這能形成長期使用價值，而不是只能靠一次性遊戲銷售。

完整規格已建立，但程式尚未實作。第一個 Demo 應證明「記住一次→主動問一次→學成一項技能→下次做得更好」，再談訂閱定價。

## 3. 我們跟 ICP／DFINITY 的真正契合點

不是「把一個手機遊戲搬上區塊鏈」，而是：

### A. 可攜式 AI 角色身份
- 角色有穩定 Companion ID，身份不綁單一手機、作業系統或 AI 模型。
- Internet Identity／Principal 可用於使用者帳戶關聯；要避免把同一個使用者的私人資料公開化。
- 角色的外觀、個性、專長和遊戲成長狀態可與使用者身份關聯，但可攜資料與遊戲資產應明確分層。

### B. 權限與裝置配對
- Canister 記錄裝置配對狀態、授權範圍、有效期限、撤銷與操作回執。
- Android／Windows Companion Endpoint 各自操作本機設備；Canister 不會遠端直接執行手機或電腦命令。
- 所有裝置寫入權限由使用者在該裝置單獨授予；高風險動作需逐次確認。

### C. 加密記憶和跨裝置連續性
- 私人記憶在使用者裝置端加密，Canister 僅保存密文、摘要和版本狀態。
- 使用者掌握解密金鑰；同步可暫停、匯出、刪除或撤銷。
- 不能把聊天記錄、密碼或私人文件明文放進公開鏈上資料。

### D. Agent-ready 的 ICP 服務
ICP 官方 Service Discoverability 指南已定義 Agent 透過應用 URL 發現 Canister 組成、介面、行為、可查詢資料，並在登入使用者的權限下行動。參與 ICP MCP 時需要發布 `/.well-known/ic-architecture` manifest，並接受相應 Operator Terms；應先完成隱私政策、權限模型和 API 文件，再選擇加入。
- 我們應讓 EDEN LINK 的 Canister 介面可被標準化 Agent 發現和呼叫。
- 不應只說「我們用 ICP 存資料」；要展示 ICP 能帶來的身份持續性、權限治理、服務可發現性和跨裝置連接。

## 4. 對 DFINITY 的提案方式

### 不建議的說法
- 「請 DFINITY 買下我的遊戲。」
- 「我們只想要錢付 ChatGPT 訂閱。」
- 「我們已完成跨裝置 AI 管理。」（目前尚未實作）
- 「所有 XCI 都已轉成 APK。」（目前不是此能力）

### 建議的說法
「我們正在打造以 NEON EDEN 為示範產品的可攜式 AI 夥伴服務 EDEN LINK。角色可跨遊戲、Android、Windows 保持身份和使用者授權的記憶；ICP Canister 提供可驗證的身份關聯、權限狀態、撤銷和 Agent-ready API；實際設備操作仍留在各裝置的安全端點。想請 DFINITY 評估技術契合度、ICP MCP 整合方式和可能的合作試點。」

### 合作請求的順序
1. 技術諮詢與架構 review。
2. DFINITY／ICP Developer Forum 技術展示與社群回饋。
3. 評估 ICP MCP manifest／Canister API 是否符合 agent-ready 規格。
4. 探討技術合作、雲端試點支持、共同案例或產品展示。
5. 等有可驗收原型、使用者數據和商業模式後，再談專案授權、商業採購或其他合作。

DFINITY 直接收購或一次買斷整個遊戲：目前找不到公開的固定申請機制或購買計畫，不該將它列為主要收入預期。

## 5. 最有機會產生現金的收入組合

| 收入來源 | 交付內容 | 何時才可開始收費 |
|---|---|---|
| 遊戲支持者／創始會員 | 支持開發、開發日誌、測試資格、正式發布後的限定外觀或署名 | 有清楚畫面、進度和支持者權益條款後；不可把未完成遊戲當成已交付商品 |
| NEON EDEN 遊戲銷售 | 完整遊戲本體、章節、外觀 DLC | 首章真正可玩、美術通過驗收、安裝與保存流程穩定後 |
| AI 夥伴訂閱 | 跨裝置同步、更多記憶空間、進階任務與整合能力 | Android／Windows 端點實際可用並有成本測算後 |
| BYO AI／本機模型方案 | 使用者接自己的模型帳戶或本機模型，付費買管理與同步服務 | 模型切換、權限和使用量控制完成後 |
| B2B／SDK／客製整合 | 把 EDEN LINK 身份、配對、權限和記憶 API 整合到其他應用 | Canister API、文件、Demo、權限安全測試完成後 |
| 生態合作／資助 | ICP 技術里程碑、Canister 基礎服務、Agent-ready 整合 | 計畫重新開放或有明確合作方、試點預算時 |

### 讓你有預算持續使用 AI 開發工具的做法
- 在正式預算中設一項「開發工具與 AI 輔助研發」：包括 ChatGPT／其他模型訂閱、程式測試工具、雲端建置和設計工具。
- 這筆支出必須服務於明確的交付里程碑；補助能否報銷訂閱費，必須依當時計畫規則確認，不能先假設可報。
- 產品初期不要承諾免費提供無上限雲端 AI 推理。優先採本機模型或 BYO AI，付費方案再補貼特定用量，避免每多一位用戶就增加不可控成本。
- 遊戲支持者款項和 AI 服務訂閱收入要清楚分帳，保留收款、退款、服務成本和開發支出紀錄。

## 6. 先把「能拿給別人看」做出來

DFINITY 不會因為一份漂亮企劃就自然購買產品。正式接洽前至少要有：

1. 一段符合使用者指定美術方向的 NEON EDEN 真實 APK 畫面和可操作第一章；目前這是優先未完成項目。
2. ICP Testnet／local replica 上的 Companion ID Canister demo，可建立、查詢和撤銷身份關聯。
3. 加密記憶同步 Demo：兩個瀏覽器／裝置看到同一角色任務狀態，Canister 端只有密文。
4. 手機／電腦端至少完成一個低風險操作，例如讀取使用者指定資料夾清單或建立一個提醒，並展示使用者授權與操作紀錄。
5. ICP MCP discoverability manifest、Candid 介面、API 文件、威脅模型與隱私政策草案。
6. 一頁提案、Demo 影片、里程碑與預算。

## 7. 預算提案建議（不把數字當成已獲批）

先以小型可驗收試點提出預算，而不是一次向 DFINITY 要一筆大型收購款：
- 角色身份與 Canister 後端開發
- 加密記憶同步與安全檢查
- Android／Windows 端點原型
- ICP MCP 整合與測試
- 高品質 2D 遊戲 Demo 與實機驗收
- 開發工具／AI 輔助研發／CI 測試成本
- 使用者研究、文件、隱私與安全審查

未確認資助計畫前，不先填一個看似確定的 grant 金額。若未來計畫開放，再按照它的里程碑、費用和報帳規則重編預算。

## 8. 下一步執行順序

1. 先完成 NEON EDEN 高品質純 2D 美術與第一個真正可玩的街區，不再用 H36.2 的幾何人形畫面作 Demo。
2. 以獨立 ICP 專案建立 EDEN LINK 第一個 Motoko Canister：Companion ID、使用者 Principal 關聯、設備配對與撤銷。
3. 加入 client-side encryption 的記憶封包和版本同步。
4. 先用兩個瀏覽器或兩個測試端點展示同一位夥伴移動，再接 Android／Windows。
5. 加入 ICP MCP discoverability 規格。
6. 有真實 Demo 之後再發布 Developer Forum 展示貼文，並寄出 partnership 詢問。
7. 同時建立支持者／早期測試者收入方式，和可重複收費的 AI 夥伴服務；不把未開放的 DFINITY grant 當唯一收入來源。

## 9. 對外聯絡草稿

DFINITY Agentic Enterprise 官方文件列出的合作信箱為 `partnership@dfinity.org`。以下只是草稿，尚未寄出：

Subject: Exploring an ICP-native portable AI companion and agent-ready identity pilot

Hello DFINITY Partnerships Team,

We are developing EDEN LINK, a portable companion identity and permission layer, demonstrated through NEON EDEN, a 2D life-adventure game where users cultivate persistent AI companions.

Our goal is to let the same user-controlled companion continue across a game, Android, and Windows while preserving its identity, user-approved memory, task continuity, and revocable device permissions.

We believe the Internet Computer could provide the persistent identity association, canister-backed permission state, encrypted memory synchronization metadata, and agent-discoverable APIs. Device actions would remain on local Android and Windows endpoints, with least-privilege access and explicit user confirmation.

We have reviewed the ICP service-discoverability and ICP MCP requirements and would appreciate guidance on whether this architecture is a fit for an agent-ready ICP application, a technical collaboration, or a future pilot.

We are not representing this as a finished product: the game and cross-device companion are being built in milestones. We can share a one-page architecture and a working canister demo as they become available.

Thank you for your time,
NEON EDEN / EDEN LINK team



## H38.2 新增產品護城河：雙向共同學習

AI 夥伴不只學主人，也要教主人。共同學習工作台讓使用者選擇想學的主題，夥伴將知識拆成白話解釋、生活例子、小練習和複習問題；雙方將已確認知識、待解問題和下一步保存成共同日誌。夥伴也必須主動指出自己的不確定與錯誤，讓主人一起查證。這個功能應提升使用者能力，不以製造依賴為目標。

第一個可展示的學習 Demo：主人教會夥伴一項非敏感、低風險的檔案分類偏好；夥伴自行發現一個模糊規則並提出一個問題；回答後產生候選技能卡，在測試資料夾通過既定案例；下一次任務比較修正次數與成功率；所有記憶和技能可查看、刪除、回滾。
