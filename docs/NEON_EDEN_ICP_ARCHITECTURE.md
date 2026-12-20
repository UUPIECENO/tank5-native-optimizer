# NEON EDEN × ICP／DFINITY — 全球互通與收入架構
> 架構設計文件，不代表 Canister、付款或營收已部署。

## 拓樸
\`\`\`text
TANK5 Android App
├─ Native Console：Switch 匯入／Prepare／Play／控制器／Vulkan
├─ NEON EDEN Local：2D 世界／戰鬥／任務／生活／本機存檔
└─ NEON EDEN Online（自願連線）
   ├─ Internet Identity
   ├─ 角色雲端同步
   ├─ 好友／公會／排行榜
   ├─ 全球非同步 Boss／賽季
   └─ 商品／付款／權益
              ↓
ICP Canisters
├─ Eden World：角色／任務／全球事件
├─ Eden Social：邀請／好友／公會／封鎖／檢舉
└─ Eden Economy：商品／訂單／Ledger 收據／權益
        ↓                       ↓
   ICP Ledger               Cycles Reserve
   玩家自願付款              開發者支付運算和儲存成本
\`\`\`

## 為何先做非同步共用世界
Canister 適合持久狀態、身份授權、全球事件與付款核驗；即時走位、碰撞與技能輸入需要快速回應。第一版玩家在本機即時戰鬥，Canister 聚合全球 Boss、公會任務和賽季事件。即時合作留待玩家規模與延遲測試後再研究 P2P／WebRTC／relay。

## Canister 職責
- **Eden World：** 雲端角色摘要、等級、職業、外觀、任務摘要、收藏、世界 Boss、排行榜；stable memory、schema migration、匯出復原。
- **Eden Social：** 邀請碼好友、公會、公告、預設短語、封鎖、檢舉和速率限制。
- **Eden Economy：** 商品 SKU、售價、order ID、付款期限、Ledger block index、付款核驗、權益發放；冪等防重複交付。
初期不過度拆分 Canister，待規模和權限邊界明確再分離。

## 身分、隱私和玩家互通
Internet Identity 自願登入，訪客／離線模式可玩主線。多裝置同步用 revision 和衝突提示；付費權益以後端為準。玩家可選擇公開角色名片、邀請碼好友、公會、預設短語、全球 Boss、排行榜與賽季。禁止自動讀取通訊錄或不必要個資；不同步 Switch 遊戲本體、keys、存檔、Title ID、遊戲名稱或私人路徑。共鳴經驗只作低價值不可提款遊戲內經驗，不作 ICP／法幣獎勵依據。

## 收入與安全
免費本體；自願明碼購買角色／夥伴／武器外觀、房間裝飾、賽季通行證、故事章節、原聲帶支持者包。不賣戰力、不賭博抽卡、不承諾空投或提款。
付款流程：商品與總額顯示 → 玩家自持錢包簽署 → Ledger 交易核驗 → 核對收款方、金額、memo／order reference、唯一 block index → 冪等交付。先測試網，測過少付、錯帳戶、重放、重複 callback、取消和退款再考慮主網。
私鑰／助記詞永不進 App 或 repo；收款資料放私密營運設定。使用者提供的 64 位候選字串不放公開文件，不因字串外觀認定為 Principal 或已驗證收款地址，須先唯讀核對格式、控制權和小額測試。

## Cycles 與營收目標
Canister 運算、儲存與網路由營運者準備 cycles 支付；不是玩家每走一步付 gas。建立餘額監控、低水位警報、預算和降級；線上功能失效時離線 RPG 不受影響。每月計算 ICP 實收、退款、Ledger fee、cycles、GPT 訂閱和其他成本。商業目標是逐步支應 GPT 訂閱和必要服務費，不保證獲利。
官方資料：
- https://docs.internetcomputer.org/getting-started/app-architecture/
- https://docs.internetcomputer.org/concepts/canisters/
- https://docs.internetcomputer.org/guides/authentication/internet-identity/
- https://docs.internetcomputer.org/guides/digital-assets/ledgers/
- https://docs.internetcomputer.org/concepts/cycles/
