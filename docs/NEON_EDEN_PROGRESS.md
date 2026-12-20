# TANK5 × NEON EDEN — 可驗證進度看板

> 更新：2026-12-20。這是跨聊天最新進度基準。企劃、程式、測試、CI、真機驗收、線上部署和收入必須分開列示；未有證據不可標完成。

## 最新遊戲方向（已確認）

**NEON EDEN：AFTERLIGHT** 是以成熟開放城市賽博龐克 RPG 的沉浸感和自由度為品質標竿、重新創作的 Android 原生 2D 遊戲。不是直接移植 Cyberpunk 2077 原作。完整設計見 [原創 2D 開放城市 RPG 設計規格](NEON_EDEN_CITY_RPG_DIRECTION.md)。

- 主城：Vesper 霧環城；雨港下層、冠環商務層、灰潮住宅帶、鐵潮工業區、玻璃穹頂區、失訊地下網。
- 核心玩法：開放街區探索、任務多解法、槍械／近戰、潛行、駭入、義體和技能自由構築、派系與警戒、NPC 日常／記憶、公寓生活、城市狀態後果。
- 呈現：2D 斜俯視／等角 2.5D、橫向手機優先；原創高細節美術、視差、光影、動畫、音樂和音效。
- ICP：離線本機主線優先；後續自願登入、角色同步、好友、公會、全球事件和自願付費外觀／章節。
- 版權：只借鑑抽象設計方法，不複製原作素材、角色、任務、台詞、音樂、地圖、UI 或程式。

[設計示意圖（非遊戲截圖）](../assets/neon-eden-city-rpg-direction.svg)

## 既有 TANK5 原生 App

| 項目 | 狀態 | 證據／限制 |
|---|---|---|
| Android package dev.nxnative.android.tank5 | 原始碼已有 | 僅 Android |
| Valhall Native／Peanuts Native 原生底層 | 原始碼已有 | 不代表每款遊戲可玩 |
| 原生 Prepare engine | 完整 APK workflow 成功 | Run #23 成功；雲端編譯不等於真機 |
| XCI／NSP／NSZ／XCZ JNI 底層 | API 已有 | 首頁單一 XCI 選檔流程未完成 |
| 首頁新增遊戲 zh-TW 第一批 | 程式已提交 | 不是全 App 翻譯 |
| Controller AutoHide | 舊版完整 CI 成功 | USB-C／Bluetooth 真機驗收待做 |
| TANK5 Vulkan／硬體診斷 | 原生頁與資料收集已有 | MC12 需 renderer／driver 證據 |
| 全 App zh-TW／en | 未完成 | 多頁仍有英文 |
| XCI 單檔 SAF Wizard | 未完成 | 選檔、keys、空間、random access、進度、取消、重試 |
| TANK5 逐款遊戲實測 | 未完成 | 不宣稱相容率 |

## 最近一次完整 APK CI

- Run #23：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593888676
- Source commit：`1a31dcf04648fe9c4e2574aaac2420df4d3ebe5d`
- Artifact ID：`17353201880`
- ZIP 大小：118,988,128 bytes
- ZIP digest：`sha256:99bc08ab27bdcd1c9ecc05994805dcfdeecc25748cd06c109fe53d07ca04bce9`
- 狀態：完整 Android 原生 Debug APK 建置成功；不是 Release，沒有 TANK5 真機遊戲驗收證據，也不是 RPG build。

## NEON EDEN RPG 各階段狀態

| 階段 | 交付內容 | 目前狀態 |
|---|---|---|
| G0-a | 原始世界觀、生活、主支線、ICP 概念 | 舊版文件已建立；部分玩法方向已由本次決策取代 |
| G0-b | 開放城市 RPG 方向、原創城市／派系、義體／戰鬥／駭入、任務多解法、G1 範圍 | **本次已完成文件規格** |
| G0-c | 首頁、Master Prompt、UI 規格、handover、worklog、圖解、獨立新聊天提示詞 | **本次文件更新並回讀確認** |
| G1 | Android 原生入口／Canvas 互動原型／雨港下層可玩垂直切片 | **G1-a 原型源碼已存在；完整 G1-b 切片、CI 成功 build、截圖與真機測試未完成** |
| G2 | 任務解法、NPC 日程／記憶、派系聲望、警戒與城市後果 | 尚未實作 |
| G3 | 公寓生活、義體改裝、武器改造、裝備、夥伴、原創內容擴充 | 尚未實作 |
| G4 | 正式原創 sprite／動畫／環境、戰鬥音樂／音效、效能最佳化 | 尚未實作 |
| G5 | TANK5 真機觸控／控制器／存檔／效能驗收 | 尚未執行 |
| G6 | Internet Identity、角色同步、備份與衝突處理 | 尚未實作 |
| G7 | 好友、公會、全球委託／世界事件 | 尚未實作 |
| G8 | ICP Ledger 測試網商城、訂單核驗、冪等交付、退款流程 | 尚未實作 |
| G9 | 主網安全審查、cycles 預算、收益核算與營運 | 尚未實作；沒有 ICP 收入紀錄 |

## 本次新完成的文件工作

- `docs/NEON_EDEN_CITY_RPG_DIRECTION.md`：最新原創 2D 開放城市 RPG 詳細設計。
- `assets/neon-eden-city-rpg-direction.svg`：開放城市玩法結構示意圖（非遊戲截圖）。
- `docs/NEXT_CHAT_PROMPT.md`：下一個聊天可直接使用的獨立完整提示詞，含工程限制、真實狀態、G1 任務與階段交接清單。
- Master Prompt 加入方向覆蓋、每階段交接制度和可直接貼入新聊天的最新提示詞。
- README、UI spec、worklog、handover 已更新；更新後回讀確認文件與連結。

## G1 下一步：直接做可玩內容

1. 檢查 Android 專案的 Activity lifecycle、Gradle、theme、renderer、assets、input、storage、控制器和測試架構。
2. 確定原生 2D renderer 選型與資產載入策略；新模組獨立，不動 Switch 核心。
3. 實作雨港下層場景：街道、夜食攤、診所、住宅、屋頂、能源站；場景需有碰撞、鏡頭、室內外轉換。
4. 實作 3 位具名字、對話、立場與簡單日程的 NPC。
5. 實作主線「第七分鐘失蹤」及至少 2 條支線；至少一個委託有潛行／駭入／交涉／戰鬥多種解法與可見結果。
6. 實作近戰／槍械／駭入初始流派、至少 2 個義體、一種敵方 AI、多招式機制型 Boss。
7. 實作報酬、裝備、情報、派系／警戒變化、公寓存檔與改裝入口。
8. 支援觸控與 Android 實體控制器；新增測試，跑完整 ARM64 APK CI。
9. TANK5 真機驗收獨立記錄，不用 CI 結果代替。

## 每階段更新清單（強制）

- [ ] Repo 首頁 README：新增內容、實際 UI／流程、已知限制、進度和文件入口。
- [ ] `docs/NEON_EDEN_PROGRESS.md`：規格／實作／測試／CI／真機分狀態。
- [ ] Master Prompt：最新決策、禁止事項、目前目標和下一階段提示詞。
- [ ] `docs/CHATGPT_HANDOVER.md`：完整新聊天交接與可複製提示詞。
- [ ] `docs/WORKLOG/`：本階段日期、變更、驗證、問題和下步。
- [ ] UI spec／架構 SVG：說明介面變化；概念圖標「非實機截圖」。
- [ ] APK／真機／ICP 部署如有產出，記錄 run／artifact／hash／交易或 canister 證據。

完成階段不可只說「更新了」；必須給出連結、commit、測試狀態和未完成項。


---

## 商業化與收益進度（2026-12-20）

| 項目 | 狀態 | 說明 |
|---|---|---|
| 收益策略與 SKU 定價假設 | **報告文件已建立** | 不代表已決定正式價格或有玩家付費 |
| 商品目錄／權益資料模型 | 尚未實作 | 先有商品和權益 schema，不連真錢包 |
| Google Play 付款政策研究 | 已查閱官方政策 | Play 數位商品原則上使用 Play Billing，例外需符合方案條件 |
| Direct APK ICP 付款 | 尚未實作 | 需法律／安全審查與測試網驗證 |
| Ledger 訂單／收款／冪等交付 | 尚未實作 | 需核對金額、memo、唯一 block index |
| ICP cycles 成本監控 | 尚未實作 | 先估算低頻角色同步和訂單場景成本 |
| DFINITY grants | 不列為收入 | 截至 2026-09-14 官方論壇回覆一般計畫仍暫停；未來可再查 |

### 收益策略文件
- [完整收益與 ICP 商業化報告](NEON_EDEN_MONETIZATION_PLAN.md)
- [付款渠道與權益交付流程圖（設計示意，非已部署系統）](../assets/neon-eden-revenue-architecture.svg)
- [ICP 架構補充](NEON_EDEN_ICP_ARCHITECTURE.md)

### 收益里程碑
| 階段 | 交付 | 狀態 |
|---|---|---|
| M0 | 商業模式、價格假設、渠道政策、ICP 付款架構和成本報告 | **文件已建立** |
| M1 | 可玩 Demo 與 30–50 位封閉測試玩家需求驗證 | 尚未執行 |
| M2 | 支持者包／外觀商品與商品權益系統 | 尚未實作 |
| M3 | 已完成故事章節付費擴充與回購驗證 | 尚未實作 |
| M4 | Direct build ICP 測試網付款與訂單驗證 | 尚未實作 |
| M5 | ICP 主網、退款、cycles 預算與正式營運 | 尚未實作 |
| M6 | 實際收入與成本核算，確認能否支應 GPT／營運費 | 尚無收入資料 |

### 狀態邊界
**本階段沒有商品上架、Canister 付款、玩家付費或 ICP 收入。** 本次只完成商業策略研究與交接文件。


---

## 最新第一階段收入模式（2026-12-20）

**X 推廣＋玩家自願直接 ICP 支持** 是目前優先方案。

| 項目 | 狀態 | 說明 |
|---|---|---|
| X 推廣內容策略 | 文件已建立 | 實機短片、開發日誌、更新與置頂支持說明 |
| 玩家自願 ICP 支持 | 設計已確認 | 玩家直接轉帳到開發者自有錢包；無回饋、無遊戲代收、無抽佣 |
| ICP 收款地址驗證 | 尚未完成 | 需要主網格式、控制權與小額測試；候選字串不公開 |
| 入帳／匯率／稅務記錄 | 尚未實作 | 記錄交易 block、ICP 數量、時間、TWD 參考價與憑證 |
| 玩家裝備交易 | 長期玩法設計 | 先做不兌現遊戲內市場 |
| 真實 ICP 裝備市場／5% 平台佣金 | 暫緩 | 需法律、平台政策、資安及營運審查 |
| 實際 X 支持者數／ICP 收入 | 尚無資料 | 尚未公開收款地址／尚無入帳證據 |

### 文件
- [X 推廣＋ICP 創作者自願支持模型](NEON_EDEN_CREATOR_SUPPORT_MODEL.md)
- [完整收益策略報告](NEON_EDEN_MONETIZATION_PLAN.md)
- [收益／付款架構圖](../assets/neon-eden-revenue-architecture.svg)

### 商業模式狀態修正
早期的「玩家 ICP 裝備交易、平台收 5% 佣金」改列未來研究，不是目前第一階段方案。玩家市場先用不兌現遊戲內貨幣進行原型測試，避免把直接收款的創作者支持與提供第三方交易服務混為一談。


---

# 最新整合進度（2026-12-20）

## G0：企劃與交接文件

<badge color="success">設計文件整合完成</badge>

已整合：
- 原創 2D 開放城市賽博龐克 RPG，城市生活、主線／支線和多解法任務。
- 手動探索，不做自動尋路、一鍵跑任務或掛機刷裝。
- 劇情職業／轉職流程，包含破陣者、訊網師、幽行者、界面客、行商師。
- 行商師可經營城市攤位、郊區商隊、Boss 外圍補給艙、高階商會，販售藥水、彈藥、裝備、鑑價、義體校準、寄售、交通和撤離服務。
- 怪物特色刻印卡、Boss 稀有卡、裝備插槽、鑲嵌／拆卡。
- 玩家市場和物品唯一 ID／來源驗證／escrow 的長期設計；第一版先 mock 遊戲內不可兌現貨幣。
- X 推廣＋玩家自願直接轉 ICP 至開發者自有錢包作第一階段收入；不代收、不託管、不抽支持款、不提供遊戲回饋。
- 防本機 APK／存檔修改的收益權益安全規則。
- 真實遊戲截圖登記和 CI 自動截圖要求。

## 實際功能與圖片狀態

<badge color="success">G1-a 原生互動原型源碼已存在</badge> <badge color="warning">G1-b 完整垂直切片尚未完成</badge>

**目前不再是只有 G0 文件：G1-a 已有 TANK5 Home 入口、獨立 NeonEdenActivity、NeonEdenCanvas 雨港場景、手動移動、三位 NPC、資料終端、簡易巡邏機械攻擊／本機存檔。** 但這只是互動原型，不是完整垂直切片；完整主線結局、更多支線、多解法、NPC 日程／記憶、正式地圖／碰撞、敵人 AI、Boss、正式背包／掉落、聲畫、職業／行商進階、刻印卡／市場與 ICP 功能仍未完成。詳見 [G1 原生原型工程盤點](NEON_EDEN_ENGINEERING_AUDIT.md)。

因此目前**沒有真正 NEON EDEN RPG 實機遊戲截圖**。以下只有概念／架構／進度資訊圖：
- [城市玩法架構示意圖](../assets/neon-eden-city-rpg-direction.svg) — 非遊戲截圖。
- [收益模式示意圖](../assets/neon-eden-revenue-architecture.svg) — 非付款系統截圖。
- [進度看板資訊圖](../assets/neon-eden-progress-dashboard.svg) — 狀態資訊，不是遊戲畫面。

真實畫面登記：[NEON EDEN SCREENSHOT LOG](NEON_EDEN_SCREENSHOT_LOG.md)。

## 專案文件總覽

| 主題 | 文件 |
|---|---|
| 唯一交接入口 | [NEXT_CHAT_PROMPT.md](NEXT_CHAT_PROMPT.md) |
| 完整玩法規格 | [NEON_EDEN_GAMEPLAY_SYSTEMS.md](NEON_EDEN_GAMEPLAY_SYSTEMS.md) |
| 城市 RPG 設計 | [NEON_EDEN_CITY_RPG_DIRECTION.md](NEON_EDEN_CITY_RPG_DIRECTION.md) |
| X＋ICP 自願支持 | [NEON_EDEN_CREATOR_SUPPORT_MODEL.md](NEON_EDEN_CREATOR_SUPPORT_MODEL.md) |
| 收益與風險報告 | [NEON_EDEN_MONETIZATION_PLAN.md](NEON_EDEN_MONETIZATION_PLAN.md) |
| 真實截圖證據 | [NEON_EDEN_SCREENSHOT_LOG.md](NEON_EDEN_SCREENSHOT_LOG.md) |
| UI 介面規格 | [TANK5_CYBERPUNK_UI_SPEC.md](TANK5_CYBERPUNK_UI_SPEC.md) |
| 工作紀錄 | [本次整合紀錄](WORKLOG/2026-12-20-neon-eden-gameplay-economy-handover.md) |
| 全部歷史交接 | [CHATGPT_HANDOVER.md](CHATGPT_HANDOVER.md) |

## G1-b 下一個要完成的真正遊戲

1. 已盤點 Android Activity／Canvas／觸控／控制器與 SharedPreferences；下一步先讓原型 source 通過完整 APK CI，並加 instrumentation screenshot test。
2. 新增獨立 NEON EDEN Activity／Renderer，完全保護 Switch Native／Prepare。
3. 建立雨港下層可探索街區，玩家手動移動、碰撞、鏡頭和物件互動。
4. NPC 對話、主線「第七分鐘失蹤」、至少兩條支線和一個多解法委託。
5. 基礎近戰／槍械／駭入、敵人 AI、精英／Boss 和本機存檔。
6. 加入實際 screenshot instrumentation 測試，CI artifact 能下載真實 UI 圖。
7. TANK5 真機操作、畫面、音訊、存檔和控制器驗收另列。

職業／行商師先完成 G1 基礎後接入；刻印卡、Boss 卡和 mock market 再逐階段加入；ICP 全球同步與付款不提前阻塞單機內容。

## 第一階段收益狀態

| 項目 | 狀態 |
|---|---|
| X 推廣內容與創作者支持模型 | 文件已完成 |
| ICP 收款地址核驗／小額主網測試 | 尚未完成 |
| X 支持者／ICP 實際入帳 | 尚無資料 |
| 遊戲內玩家市場（mock currency） | 尚未實作 |
| 真實 ICP 玩家市場／佣金 | 暫緩、需法律與平台政策審查 |
| Canister／Internet Identity | 尚未實作 |

## 下一聊天必須遵守的原則

先讀 `NEXT_CHAT_PROMPT.md` 和 `NEON_EDEN_GAMEPLAY_SYSTEMS.md`，然後直接開始 G1 工程盤點，不重問產品範圍。每一階段交付真實程式、測試和畫面證據；每次也必須更新 README、Progress、Master Prompt、UI spec、Worklog、Handover、NEXT_CHAT_PROMPT、Screenshot Log 和資訊圖。


---

# 六城領主戰與經濟平衡（2026-12-20）

<badge color="success">設計已文件化</badge> <badge color="warning">功能尚未實作</badge>

| 系統 | 最新規格 | 實際程式狀態 |
|---|---|---|
| 六座城市 | 雨港、鐵潮、冠霧、玻璃庭、灰潮、失訊，各有商業、生態與城防 | 未實作 |
| 城市 Boss | 每城獨特 Boss、戰鬥機制和專屬刻印 | 未實作 |
| 公會攻城 | 三階段、多路線、多人目標、公會治理 | 未實作 |
| 城主稅收 | NPC 商店服務稅 2%–4%，預設 3%；50/30/20 分配測試模型 | 未實作 |
| CRED 經濟 | 有限 Faucet、真正 Sink、城市預算上限和遙測 | 未實作 |
| 稀有裝備／Boss 卡 | 低供給、公開掉率版本、綁定碎片保底 | 未實作 |
| 裝備耐久／修理 | **不設耐久、不修理、不折舊、不死亡掉裝** | 設計決策已鎖定 |
| 通膨監測 | 每週供給／消耗／財富集中／物價／掉落存量監測 | 未實作 |

### 經濟設計的硬性更正
- 裝備不收修理費，也不自然損壞；玩家應對裝備有長期歸屬感。
- 通膨用製作加工、義體安裝校準、刻印鑲嵌／拆卸、消耗品、交通、商隊、城市建設、攻城後勤、市場成交費與非戰力收藏調節。
- 稀有裝備和遊戲幣不易大量產生；重複刷怪以材料／綁定進度為主，不大量發 CRED。
- 稅收轉入城市基金、公會金庫和城主津貼不算貨幣 Sink；後續花給系統服務才算。
- 掉率不針對個人，不賣掉率、不賣 Boss 卡；公開版本並有綁定保底。

詳細規格：[六城攻城與反通膨經濟](NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md)。


---

## G1-a 原生互動原型實際程式狀態（2026-12-20）

- [工程盤點報告](NEON_EDEN_ENGINEERING_AUDIT.md)
- [MainActivity 首頁入口原始碼](../android/app/src/main/java/dev/nxnative/android/MainActivity.java)
- [獨立 NeonEdenActivity 原始碼](../android/app/src/main/java/dev/nxnative/android/NeonEdenActivity.java)
- [NeonEdenCanvas 畫面／玩法原始碼](../android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java)
- [AndroidManifest 註冊](../android/app/src/main/AndroidManifest.xml)

**已存在程式：** 首頁入口、獨立 Activity、Canvas 雨港街區、手動移動、鏡頭、簡單碰撞、三位固定 NPC（霧雀、季衡、黎醫師）、資料終端、兩段主線線索、巡邏機械攻擊、季衡有限庫存補給商店、黎醫師診所補給支線、CRED／藥包／彈藥／轉運票、SharedPreferences 保存玩家位置／任務、敵人、貨幣與庫存。

**尚未通過的驗收：** run #30 完整原生 APK build 已成功；但尚無 emulator screenshot artifact，尚未 TANK5 真機驗收。run #23 是更舊 source；run #25 已取消；run #159 是較早 UI-only fake-pack debug build；run #30 才是包含商店／診所支線的完整 native APK。

![G1 原生原型進度圖（不是遊戲畫面）](../assets/neon-eden-progress-dashboard.svg)


---

## 六城轉蛋、城主收益、衣櫃與強化（2026-12-20）

<badge color="success">設計文件已建立</badge> <badge color="warning">尚未接入原型</badge>

| 系統 | 設計 | 程式狀態 |
|---|---|---|
| 六城轉蛋機 | 每城獨立主題池、外觀限定、公開機率、保底、重複券 | 未實作 |
| 城主轉蛋收益 | 40% 城市基金／25% 公會城庫／20% 城主綁定津貼／15% 系統移除 | 未實作 |
| 外觀衣櫃 | 裝備登錄不消耗原物品、可換外觀 | 未實作 |
| 安全強化 | +1–+5 不爆裂 | 未實作 |
| 風險強化 | +6–+8 可降級／消耗保護材料 | 未實作 |
| 臨界強化 | +9–+12 失敗可能爆裂單件裝備 | 未實作 |
| 強化能量膜 | +9 以上成功後出現貼合輪廓的發光薄膜 | 未實作 |

### 經濟安全邊界
- 轉蛋只有外觀，不給戰力；CRED 不可兌現，不出售抽數或 CRED，不與 ICP 兌換。
- 每池公開獎品、逐項／分類機率、保底、活動期間、重複品轉換比例和抽獎收據。
- 爆裂只影響單一主動強化的裝備；已登錄衣櫃外觀保留。沒有日常耐久與修理費。
- 城主不得改機率、保底或個別玩家運氣；城主收益只限綁定遊戲內資源，設任期上限。
- 上述比例是初始提案，尚未模擬／上線。轉蛋、衣櫃、強化皆未實作。
- 台灣線上遊戲若提供直接或間接、部分或全部付費購買的機會型商品，機率揭露與提示要求必須在正式商業化前由法務審查；本專案目前設計不出售 CRED／抽數，但不將此當作法律豁免。

詳細規格：[六城轉蛋、衣櫃與強化規格](NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md)。


### 商店、支線與城市轉蛋最新分界
- G1 原型已新增：季衡補給商店（醫療包／彈藥／轉運票、有限庫存、CRED 扣除）、黎醫師「診所補給」支線和任務報酬；這些程式尚待新 source CI／APK artifact 驗證。
- 六城主題轉蛋、城主分成、外觀衣櫃、臨界強化與發光薄膜：**本階段只有設計文件，尚未實作。**
- 最新規格：[六城轉蛋、衣櫃與強化](NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md)。


---

## CRED 與轉蛋的最終界線（2026-12-20）

**這不是付費商城項目。** 六城轉蛋、裝備強化、保護材料、城主分成全都只使用玩家靠任務／探索／活動取得的遊戲幣 CRED。

- 不出售 CRED、抽數、強化次數、保護符；不接受台幣、信用卡、Google Play、ICP 或其他加密貨幣換取。
- 不允許付費禮包、付費通行證、首儲或第三方代充間接送 CRED／抽數。
- CRED 不可兌換 ICP／現金，也不上鏈。
- 轉蛋只提供城市限定外觀；強化只使用遊戲內 CRED 和材料。
- 城主分成是遊戲內 CRED 重新分配，不是現金／ICP 分紅。
- 創作者 ICP 收益只來自 X 推廣後玩家自願直接轉帳，與遊戲內 CRED、轉蛋、強化和權益完全無關。

完整規格：[NEON EDEN 六城轉蛋、城主分成、衣櫃與強化](NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md)。


---


## 城市轉蛋的貨幣來源更正（2026-12-20）：純遊戲幣，不是付費項目

六城轉蛋只消耗玩家透過正常遊戲取得的 CRED。CRED 不出售、不用 ICP／現金購買，也不可以透過付費會員、付費通行證、付費禮包、商品贈券或任何間接付費方式取得。不得出售單抽、十連抽、轉蛋券或提高抽率的付費服務。轉蛋只抽外觀，不給戰力；城主分成是不可兌現的遊戲內 CRED。

本專案仍自願公開獎池、機率、保底、重複品兌換和抽取紀錄，作為公平承諾。數位發展部官方處理注意事項明列非付費取得的機會型商品得不揭露該項機率；本專案選擇自願揭露。參考：
- https://law.moda.gov.tw/LawContent.aspx?id=GL000018
- https://www.gamerating.org.tw/Message/MessageView?GroupName=%E6%94%BF%E4%BB%A4%E5%AE%A3%E5%B0%8E&itemid=2530&mid=6&page=0

若未來新增任何直接／間接付費取得 CRED、抽數或抽券的路徑，必須先重新進行法規與平台政策審查。


---

## 使用者最新確認：轉蛋與強化是遊戲幣玩法，不是付費商品（2026-12-20）

<badge color="success">貨幣原則已鎖定</badge>

- 城市轉蛋、強化、保護材料、城主分成全部使用遊戲內賺取的 CRED。
- CRED 不出售，不可用台幣、信用卡、Google Play、ICP 或其他代幣購買。
- 不用任何間接付費方案送抽數／CRED／強化保護符。
- CRED 不可提領、兌換 ICP／現金或上鏈。
- 城主收到的是遊戲內 CRED 分成，不是真實金流；分配只重分玩家已消耗的 CRED。
- 創作者 ICP 支持是獨立的自願轉帳，沒有任何遊戲內回饋。

此原則已寫入六城轉蛋／強化文件、六城經濟文件和下一聊天提示詞，不得改成付費抽卡。

---

# 最新 Android 全原生 APK 建置結果（2026-12-20）

<badge color="success">Full-native build #30 成功</badge>

- Workflow run：[#30 — 50600319048](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048)
- APK source commit：`e4be15319f1fb57324ef553c017efd9380914de2`
- GitHub Actions artifact：`17355757397`（`TANK5-Native-Optimizer-Full-APK`）
- Artifact ZIP SHA-256：`53ac425d8b3fb3288e5a66670b59d2c173255e75dcb6eef69cf8be39c3a1051e`
- APK：`nxnative-debug.apk`，142,093,874 bytes（約 135.5 MiB）
- APK SHA-256：`ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da`
- Package：`dev.nxnative.android.tank5`
- Version：`0.1.2`（versionCode 100200）
- ABI：`arm64-v8a`
- APK v2 signature verification：通過。
- zipalign：`-P 16` 驗證通過。
- 16 個 ARM64 shared libraries 的 PT_LOAD segment 全部為 16 KiB 相容對齊（`0x4000`）。
- 真實 Prepare engine assets 驗證：通過，包含 `libpython3.14.so`、`libnxpack.so`、`libdmsh_xlate.so`、`assets/pack/python.zip`、`tools.zip`、`version.txt`。

### 此 APK 包含的 RPG 原型程式
來源 commit 已包含雨港下層 Canvas 原型、季衡有限庫存補給商店、CRED 購買、藥包／彈藥／轉運票、黎醫師「診所補給」支線和相關本機存檔欄位。

### 尚未證明
- 這是 Debug CI APK，不是正式 Release 簽署版本。
- CI build 成功不等於已在 8849 TANK5 真機操作成功。
- 尚無 emulator screenshot artifact，也尚無 TANK5 真機截圖。
- 六城轉蛋、城主財政、外觀衣櫃、裝備強化和發光薄膜目前仍只有規格，尚未加入這個 APK。
- 這個 artifact 的來源 commit 是上述 source commit；後續 README／交接文件提交不會改變這個 APK 內的程式內容。

下載：[GitHub Actions run #30 與 APK artifact](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048)。


---

## 最新完整原生 APK 與實際商店／支線程式（2026-12-20）

<badge color="success">Full-native APK CI run #30 成功</badge>

- Source commit：e4be15319f1fb57324ef553c017efd9380914de2
- [GitHub Actions run #30](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048)
- Artifact ID：17355757397；ZIP SHA-256：53ac425d8b3fb3288e5a66670b59d2c173255e75dcb6eef69cf8be39c3a1051e
- APK SHA-256：ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da
- Package：dev.nxnative.android.tank5；versionName 0.1.2；versionCode 100200；ARM64。
- 已驗證：real Prepare engine、assets/pack/python.zip／tools.zip／version.txt、zipalign 16KB、apksigner、16 個 ARM64 ELF PT_LOAD 0x4000。
- 這是 Debug APK，不是 Release；未做 TANK5 真機測試，沒有 App 執行後的 screenshot artifact。

### G1-a 已有互動內容補充
- 霧雀、季衡、黎醫師三位 NPC。
- 季衡有限庫存商店：醫療包 35 CRED、彈藥包 25 CRED、轉運票 60 CRED；存量與購買會保存。
- 黎醫師診所支線：買醫療包後交付，完成可得 55 CRED。
- 主線資料終端調查報酬 80 CRED；簡易巡邏機械回收報酬 12 CRED。
- CRED 在本原型是遊戲幣；六城轉蛋／強化未來也只用遊戲內 CRED，永不出售、充值或換 ICP。
- 商店和支線已寫入原生 Canvas；六城轉蛋／衣櫃／+9 強化尚未實作。


---

## 最新交接位置

最新權威交接節點為 [H20](CHATGPT_HANDOVER.md)；下一個聊天先讀 [NEXT_CHAT_PROMPT.md](NEXT_CHAT_PROMPT.md)，並參照 [Engineering Audit](NEON_EDEN_ENGINEERING_AUDIT.md) 和 [Screenshot Log](NEON_EDEN_SCREENSHOT_LOG.md)。不要把 H16 舊時間點的兩位 NPC／無商店狀態當成現在。
