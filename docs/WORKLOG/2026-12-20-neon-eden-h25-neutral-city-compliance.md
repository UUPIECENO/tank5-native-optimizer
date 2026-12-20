# H25 工作紀錄 — 交界廢都、動態安全區、第七份無主委託與 ICP 合規收益路線

## 使用者最新決策
- 神機錯亂者的住宅區不屬於六城領土，應設在六城之間的中央中立城市。
- 中央城市唯一安全區是主線大 Boss 重生期間的廢棄場；若大 Boss 被六城勢力擊殺，該安全區解除，中央城變成 PvP 區。
- 要取得神機錯亂隱藏職業，必須從六城出生地保持未轉職狀態，直衝大 Boss 中心找到隱藏任務。
- ICP 收費不得以改名、拆單、境外網站或代收地址規避法律；必須設計可持續收益又能合規營運的路徑。

## H25 設計決策
- 新增中央中立城：交界廢都 Eclipse Junction，不屬任何六城。
- 唯一動態安全區：回火廢場。Boss 重組／重生週期啟動安全，Boss 被六城擊殺後安全解除，中央城全面 PvP。
- 神機錯亂專屬居住帶：失序居留帶 The Unmoored Quarter，住宅不等於安全區，不會防 PvP 或噴裝。
- 主線 Boss 原創名稱：原初機神・零心 The First Engine: ZEROHEART。
- 隱藏轉職任務：第七份無主委託 Contract Zero。玩家從任一六城出生地、未完成一般轉職、親自手動探索到 Boss 核心，找到不標記的任務終端，完成試煉後自願接受誓約。
- 以「神機錯亂者」作使用者目前指定名詞；舊文件的「零界行者」為暫用別稱，不要讓兩套規則互相矛盾。

## ICP 收益重設（拒絕規避法律）
- 禁止偽裝捐款、改名儲值、用境外網站／人頭錢包／拆單規避監管。
- 先用一般合法付款方式販售清楚標價的住宅／角色服務，再由營運者透過當時合法可用的虛擬資產服務商，以營運者自有資金購買 ICP，降低代管玩家 ICP 的需求。
- 玩家自願 ICP 支持若無任何遊戲權益回報，獨立列為無對價支持，不混入商品購買。
- 直接 ICP 商品付款只在律師書面分析其法規分類、必要許可與平台規範後才啟用。
- 首版不做玩家 ICP 預存、代管、交換或提款。
- Google Play 版遵守 Play Billing；Direct APK／官網獨立銷售並公開契約、費率、退款、年齡和稅務資訊。
- 依 2026-12-18 行政院消息，虛擬資產服務法預計 2027 Q1 上路；公布法律目前施行日期仍待行政院正式指定。

## 新增／更新文件
- docs/NEON_EDEN_ECLIPSE_JUNCTION_NEUTRAL_CITY.md
- docs/NEON_EDEN_ICP_REVENUE_COMPLIANCE_PLAN.md
- 更新 docs/NEON_EDEN_SIX_FACTIONS_PVP_HIDDEN_CLASS.md
- 更新 docs/NEON_EDEN_HOUSING_DISTRICTS_ICP.md
- 更新 docs/NEON_EDEN_CHARACTER_LIFECYCLE_REVIVAL.md
- 更新 docs/NEON_EDEN_ASSET_LEDGER_SECURITY.md
- 更新 docs/NEXT_CHAT_PROMPT.md、Progress、Master Prompt、Gameplay Systems、City Economy、UI Spec、Screenshot Log、Handover、README。
- 新增 assets/neon-eden-eclipse-junction-state.svg。

## 實作邊界
本階段更新世界規則、商業結構和交接文件；沒有新增 Android 遊戲程式、網站、ICP Canister、真實付款或 APK。交界廢都、Boss 狀態、安全區、第七份委託和住宅均尚未實作。

## 下一步
1. 建立中央城市 map data／zone flags／Boss cycle state machine。
2. 實作回火廢場安全區的伺服器權威狀態切換。
3. 新增 Contract Zero 任務狀態機與六城線索。
4. 建立神機錯亂角色資料和單件隨機噴裝流程。
5. 先實作 ICP canonical asset ledger 的 unit tests；同時建立官網支付 UI mock，不接主網資金。
6. 付費功能的真正付款前，取得台灣律師書面分類意見；確認 Play／Direct APK 分流。
