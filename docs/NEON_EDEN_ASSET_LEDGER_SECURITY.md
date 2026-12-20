# NEON EDEN — ICP 唯一資產帳本與單件隨機噴裝防複製規格

> H23/H24 技術決策｜2026-12-20  
> **狀態：架構設計；尚無 Canister 原始碼、測試網部署或安全稽核。**

## 核心原則

每件裝備只有一個由 ICP Canister 建立的 canonical asset_id。owner、裝備狀態、地圖掉落與市場託管都由同一權威帳本管理。Android 只保存顯示快取，不能建立 ID、改 owner、決定噴裝或自行宣告拾取成功。

## 資產狀態

MINTED → INVENTORY ↔ EQUIPPED → WORLD_DROP → INVENTORY（新 owner）

交易：INVENTORY → ESCROW → INVENTORY（新 owner）。

同一 asset_id 同一時間只能有一種狀態。已鑲嵌卡片隨母裝備作為組合轉移，不可留副本。

## 零界行者單件噴裝

- 只有權威 match service 確認零界行者死亡才啟動。
- Canister 從權威角色資料讀取當前合格穿戴裝備欄，不接受客戶端指定 item ID。
- 背包、倉庫、未裝備收藏與任務綁定物不進抽選池。
- 初始規則為合格穿戴欄位等機率選一件，不按稀有度加權。
- 每個 death_event_id 最多產生 0 或 1 件掉落；同一事件重試不可重新抽第二件。
- 抽中的原 asset_id 轉為 WORLD_DROP，地圖 entity 只引用該 asset_id，不複製物品。
- 第一位完成權威拾取 update 的玩家取得原物；多人並發拾取只有一人成功。
- 初始測試掉落保留 180 秒，逾時未拾取後銷毀，正式時間再封測調整。
- 普通職業死亡永遠不呼叫噴裝流程。

## ICP 隨機與非同步流程

1. 驗證 match_id、Principal、死亡結果、規則版本、nonce 和簽章收據。
2. 建立唯一 PendingDeath，保存 death_event_id、角色版本與候選穿戴 asset_id，暫時鎖住裝備變更。
3. 由 Canister 取得 ICP raw_rand，不使用 Android Math.random。
4. 因 raw_rand 呼叫會跨 await，回呼後重新驗證 pending 狀態、角色版本、nonce 與候選裝備。
5. 用無偏差抽選從候選列表選一件。
6. 在同一 Canister update 中將資產改成 WORLD_DROP、建立地圖掉落引用、清空角色裝備欄並追加 provenance event。
7. 若 callback trap，當前 callback 的狀態變更回滾，但 await 前已提交的 pending lock 可能仍存在；必須有 timeout/recovery，重試同一 death_event_id，不能重新建立新的死亡事件。
8. 沒有合格穿戴裝備時本次不噴裝，但零界等級／技能仍歸零。

## 世界拾取

claim_world_drop 驗證 caller Principal、角色存活、區域、拾取距離和 PvP 資格；drop entity 仍存在且引用該 asset_id；asset state 仍是 WORLD_DROP；claim_id 尚未完成。

單一權威 update 將 owner 改為拾取者、state 改為 INVENTORY、移除地圖掉落引用並追加來源事件。相同 claim_id 重送回傳既有結果。多名玩家同時拾取只有第一筆有效 update 成功。

## 住宅權益帳本

住宅 entitlement 由 Canister 保存：
- entitlement_id、property_id、city_id、owner_principal、purchase_order_id、payment_block_index、house_version、feature_set_version、status。
- 房屋購買和資產所有權不能靠網站前端 callback 啟用；必須核驗 Ledger block。
- 住宅權益帳號綁定、永久保留，與角色死亡及零界噴裝系統分離。
- 首版不把住宅 NFT 化；只有未來要允許外部錢包轉讓才評估 ICRC-7，且 token 必須對應唯一 entitlement_id。

## 防複製測試

- 同一死亡 receipt 重播 100 次，只能產生一個死亡事件和最多一件掉落。
- 100 名玩家並發拾取同一掉落，只有一個 owner 變更成功。
- 同一 asset 不得同時 EQUIPPED、ESCROW 和 WORLD_DROP。
- 修改 Android SharedPreferences／SQLite 不得改變 Canister owner。
- 偽造 owner、asset_id、drop_id、claim_id 或 match receipt 必須拒絕。
- await 回呼時若角色版本變更，不能用過期快照噴裝。
- Canister upgrade 前後 asset count、owner count、state count、provenance head 一致。
- 一般職業死亡不掉裝，零界死亡最多噴一件當時穿戴裝備，倉庫／背包保留。

## DFINITY 特性與限制

- Canister update 透過 subnet 共識執行；單一 Canister 訊息成功時狀態原子提交，trap 回滾該訊息的變更。
- await 前後是不同訊息回合，期間可能被其他訊息改變狀態；callback 必須 revalidate。
- Stable Memory／Stable Structures 保存資產、pending death、世界掉落和事件履歷。
- Certified Variables 可讓客戶端驗證 owner／來源 query 的證書；不代替 update 權限檢查。
- Canister controller 權限被攻破、應用邏輯 bug 或戰鬥伺服器謊報仍可能造成風險；必須加密鑰管理、replay audit、升級審核和資產對帳。
- ICRC-7 只為少數外部錢包需要的收藏資產評估；NFT 標準不會自動防止遊戲邏輯複製。

## 官方依據

- Canisters：https://docs.internetcomputer.org/concepts/canisters/
- Ledger and subaccounts：https://docs.internetcomputer.org/guides/digital-assets/ledgers/
- Wallet integration：https://docs.internetcomputer.org/guides/digital-assets/wallet-integration/
- Safe retries：https://docs.internetcomputer.org/guides/canister-calls/idempotency/
- Certified Variables：https://docs.internetcomputer.org/guides/backends/certified-variables/
- Verifiable randomness：https://docs.internetcomputer.org/guides/backends/randomness/

**承諾：唯一 asset_id、唯一 owner、可稽核來源、冪等死亡／拾取／交易，防止正常流程中的雙花與裝備複製；不宣稱絕對不可能遭到任何攻擊。**


---

## H25：中央世界狀態與神機錯亂單件噴裝

新增權威狀態：
- `world_boss_cycle_id`：主線大 Boss 每一輪重組／重生／擊殺的唯一週期識別。
- `boss_phase`：RECONSTITUTING／ALIVE／ASSAULTED／DEFEATED。
- `sanctuary_state`：RECLAIMED（回火廢場安全）／OPEN_PVP（全中央城 PvP）。
- `zone_id`：每個世界區域的 PvP／Safe Zone flags；住宅不能覆蓋伺服器設定。
- Boss 擊殺 receipt 必須與 `world_boss_cycle_id` 綁定；同一輪只能切換一次安全狀態。
- Boss 重組週期開始時回火廢場重新開啟；Boss 被六城擊殺後只更新區域旗標，不對住宅／裝備權益做副本操作。
- 世界掉落 `WORLD_DROP` 仍只引用原 asset_id；中央城 PvP 區域變更不改變裝備 owner。

神機錯亂者的住宅 entitlement、世界安全區、角色職業資格是三種不同權益／狀態，必須在 Canister 資料模型與 API 中分離。

