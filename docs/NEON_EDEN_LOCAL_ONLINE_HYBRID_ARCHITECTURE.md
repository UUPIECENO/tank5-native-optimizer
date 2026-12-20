# NEON EDEN — 本地世界與 ICP 大世界的雙向成長架構

> H28 規格與實作更新｜2026-12-20  
> **核心答案：全球世界的職業、等級、裝備收集與 Boss 成就，會逐步解鎖本地世界的新活動、新配方和更高的本地每日收益；本地所得永遠不能反向鑄造全球資產。**

## 1. 產品原則：雙向體驗，單向經濟

玩家不是玩兩款互不相干的遊戲。全球世界的成長會讓本地生活變得更豐富；本地世界也有完整的冒險、生活和經濟循環。但兩本經濟帳本絕不互通。

- **Global → Local：**全球大世界經權威服務確認的進度，可以解鎖本地內容和本地收益級別。
- **Local → Global：**本地資源、貨幣、角色等級、裝備、任務完成、掛機時間、Boss 擊殺和故事進度，全部不能轉成全球資產。
- **純外觀偏好：**可以同步 UI 配色、觸控配置等無經濟價值設定。
- 全球進度快照只能從登入後的權威帳號服務取得；本地存檔不得自行聲稱全球角色等級、職業或 Boss 勝利。
- 即使玩家修改本地資料，最多影響本地世界，不會增加 World CRED、ICP、全球裝備、Boss 掉落、房屋權益或市場資產。

這是遊戲公平與經濟隔離架構，不是規避法律的手段。

## 2. 全球成長如何反哺本地世界

### A. 職業轉職：開啟專屬生活玩法

| 全球職業 | 本地解鎖活動 | 本地收益方向 |
|---|---|---|
| 破陣者 Breaker | 機械工坊、重型廢料回收 | SCRAP、MECH_PART、工坊圖樣 |
| 訊網師 Signalist | 訊號校準、資料修復 | DATA_SHARD、裝置裝飾圖樣 |
| 幽行者 Ghost | 夜間遺跡調查、街區追蹤 | RELIC_DUST、探索線索收藏 |
| 界面客 Interface | 共生溫室研究、寵物照護 | BIO_SAMPLE、花園與寵物住宅裝飾 |
| 行商師 Merchant | 城際商隊、補給委託、行情調查 | COURIER_STAMP、商店展示與生活委託 |
| 神機錯亂者 Glitched | 異常研究、零心記憶分析 | ANOMALY_FRAGMENT、MEMORY_ECHO、專屬住宅展示 |

每種職業不只是一個戰鬥技能組，而是也改變本地生活方式和可承接工作。這不會複製全球職業角色或其戰鬥數值。

### B. 等級：提高本地工作層級與每日成果

全球角色等級只提升已經解鎖的本地派工收益，不改變全球資產：

| 全球等級 | 每 24 小時 Local CRED | 普通材料增量 | 本地解鎖 |
|---|---:|---:|---|
| Lv.1–9 | 20 | +0 | 三種基礎工作 |
| Lv.10–24 | 22 | +1 | 職業專屬工作開始解鎖 |
| Lv.25–49 | 24 | +2 | 中階工作與配方 |
| Lv.50–79 | 26 | +3 | 高階生活委託 |
| Lv.80–100 | 28 | +4 | 頂級本地派工與裝飾圖樣 |

最高收益只有 28 Local CRED／24 小時，相對起始 20 增加 40%，不會無限放大。全帳號只有一個派工週期，不會每個角色各領一份。

### C. 裝備與收藏：解鎖配方，不複製原物

全球裝備收藏和裝備精通等級可以解鎖：
- 本地工坊的造型圖樣與展示框。
- 裝備材質研究、外觀薄膜和房間展示裝飾。
- 已鑲嵌怪物卡／Boss 卡的資料投影與研究桌主題。
- 住宅中的武器展示架、寵物記憶投影和角色收藏牆。

**不會把鏈上裝備複製一份到本地背包。** 全球裝備原物仍由 ICP asset ledger 管理；本地只解鎖研究內容、製作圖樣或不可交易的展示投影，不繼承原裝備的戰鬥數值、asset_id 或交易權。

### D. 世界 Boss 與全球事件：解鎖本地研究和生活委託

- 首次完成世界 Boss 擊殺紀錄：解鎖零心記憶研究工作。
- 參與不同世界 Boss cycle：解鎖不同的本地研究場景和展覽裝飾。
- 六城攻城／城主歷史：解鎖城市生活活動、商人委託與社區紀念品圖樣。
- 神機錯亂者成功完成 Contract Zero：解鎖本地異常研究路線和失序居留帶展示內容。

這些是本地生活活動和不可交易內容，不會增加全球 Boss 掉率或世界貨幣。

## 3. 24 小時一次點擊派工

這項規則維持使用者已指定的 Pi 式簡單體驗：

1. 第一次點擊選擇工作並啟動 24 小時週期，不立即給獎勵。
2. 24 小時內再次點擊，只顯示倒數，不可提前領取，也不能中途換工作。
3. 滿 24 小時後再次點擊，先領取上一輪成果，再立即開始下一輪。
4. 離線數天都只領一輪，不累積缺席週期。
5. 每個帳號只有一個派工週期，不因角色數量增加而重複領取。
6. 全球職業／等級可以增加工作類型和每輪成果，但不增加每日領取次數。
7. 本地時間可以被 Root／hook 裝置操縱；這只影響不能匯出的 Local CRED，不會污染全球經濟。

### 工作種類

| 工作 | 初始素材 | 全球進度解鎖 |
|---|---|---|
| 廢料回收 | SCRAP | 基礎工作 |
| 屋頂園藝 | HERB | 基礎工作 |
| 社區快遞 | COURIER_STAMP | 基礎工作 |
| 行商商隊 | COURIER_STAMP | Merchant Lv.10 |
| 夜間遺跡調查 | RELIC_DUST | Ghost Lv.10 |
| 訊號校準 | DATA_SHARD | Signalist Lv.10 |
| 機械工坊 | MECH_PART | Breaker Lv.20 |
| 共生研究 | BIO_SAMPLE | Interface Lv.20 |
| 異常調查 | ANOMALY_FRAGMENT | Glitched Lv.20 |
| 零心記憶研究 | MEMORY_ECHO | 全球 Boss 至少勝利一次 |

普通材料用於本地製作、料理、住宅裝飾和普通商店消耗。禁止派工掉出可交易 Boss 卡、全球裝備、NFT 或 ICP。

## 4. 本地經濟防通膨

- Local CRED 和 World CRED 是兩種不同的貨幣，UI 必須分開顯示。
- Local CRED 不可轉帳、不可交易、不可兌 ICP、不可上鏈。
- 一次每日派工最高 28 Local CRED；缺席多日不補發。
- 進階工作主要增加普通材料種類和生活配方，不靠無限增加貨幣。
- 本地 CRED 有用途：城市轉蛋（只抽本地外觀）、料理、住宅裝飾、一般商店、工坊加工和普通生活服務。
- 本地轉蛋絕不產出全球可交易資產。
- global progression benefit 有硬上限，不可以付費購買等級或派工倍數。

## 5. 防本地修改與信任邊界

### 已新增的 Android 模組

- LocalIdleEconomy：單一 24 小時工作週期，一輪一次領取，缺席不累積。
- LocalProgressionBenefits：將權威全球等級、職業、Boss 勝利與裝備精通轉為本地內容解鎖和本地派工級別。
- HybridWorldBoundary：只有純外觀偏好能由本地同步；本地故事、稱號、貨幣、裝備和 Boss 成果不能同步成全球資料。
- LocalSaveCrypto：AES-256-GCM 本地存檔驗證。
- AndroidLocalSaveKeyStore：Android Keystore 非匯出金鑰，支援 StrongBox 時優先。
- AndroidLocalSaveVault：noBackupFilesDir、AtomicFile 安全寫入。

### 必須保持的技術分工

- LocalProgressionBenefits 只能在全球帳號服務驗證其來源後，使用該全球 profile snapshot 建立；不能相信本地存檔的等級欄位。
- 這個 benefits model 本身不是簽章驗證器；線上層未完成前不可把本機傳入的數字當成已驗證進度。
- 本地存檔加密只提升一般修改門檻；Root、Frida、記憶體 hook、系統時間修改與重播舊存檔仍可能影響純本地遊戲。
- 因 Local CRED／本地裝備永遠不進全球市場，離線作弊不會改變全球資產。
- 全球 World CRED、Boss reward、玩家裝備、房屋 entitlement、排行與交易永遠由伺服器／ICP Canister 確認。

## 6. 實作狀態

| 模組 | 狀態 |
|---|---|
| 雙世界、雙帳本規格 | H28 文件 |
| Global → Local 職業／等級／Boss 進度解鎖規則 | Java domain model 已新增 |
| 本地工作種類和職業要求 | Java domain model 已新增 |
| 24 小時單次派工 | Java domain model 已新增 |
| 全球等級本地收益硬上限 | Java domain model 已新增 |
| 本地與全球資料隔離 | Java domain model + JVM tests |
| AES-GCM 本地存檔 | Java module + JVM tests |
| Android Keystore／AtomicFile vault | Android source 已新增，待 CI Gradle build |
| 真正從 Canister 取得簽章 global profile | 尚未實作 |
| 本地派工 UI 和活動場景 | 尚未實作 |
| LocalSaveVault 接入現有 RPG save | 尚未實作 |
| ICP Canister／全球伺服器 | 尚未建立 |

## 7. 下一步工程

1. CI 驗證 JVM tests 和完整 Android Gradle build。
2. 建立 Global profile snapshot API；正式開啟全球登入後才提供驗證後進度。
3. 把 LocalProgressionBenefits 接到本地派工 UI；沒有有效全球 snapshot 時使用 Starter tier。
4. 建立職業專屬本地工作畫面、素材庫、工坊圖樣和住宅展示。
5. 把 LocalSaveVault 接到真正的本地遊戲存檔入口，確保不覆蓋舊存檔。
6. 建立全球 Canister asset ledger 和 World CRED；禁止任何 Local-to-World 經濟轉換。

**總結：全球冒險越深入，本地生活越豐富；但全球經濟不會被離線修改或掛機產出污染。**


---

## H29 已接入 Android 本地派工 UI 與存檔

H28 規則模型已在 H29 接到雨港 Canvas：
- `LocalDispatchLedger` 保存一個 local dispatch slot；三種 Starter job、Local CRED、普通素材、cycle start、last observed wall clock 和 revision 都在 payload 中。
- `NeonEdenCanvas` HUD 出現 24H 派工入口與工作面板；只有 Starter jobs 開放，全球等級和職業尚未從權威 API 注入。
- `AndroidLocalSaveVault` slot：`story_world` 保存本機劇情；`daily_dispatch` 保存派工；每個 slot 由同一 Keystore AES-GCM key 保護，AtomicFile 寫入 noBackupFilesDir。
- 舊 plaintext SharedPreferences 僅在 story_world encrypted write 成功後清除；如加密資料不存在才讀取 legacy save 遷移；驗證失敗不回退明文。

**反本地修改的真實邊界：** AES-GCM 可偵測一般檔案位元修改，但不能抵抗 Root／Frida／App patch／記憶體 hook／舊存檔回放，也不能證明離線 wall clock 前推了真實 24 小時。因此任何可交易或可兌換價值都必須由全球權威時間與 Canister 帳本產生；本地派工永遠是不可交易的 Local CRED 和普通素材，沒有 Local-to-World bridge。

CI 證據待 H29 commit 的 Actions；H28 run #317 不是 H29 證據。
