# 開發階段紀錄 — 2026-12-20：六城領主戰、城主稅收、稀有供給與反通膨

## 使用者新增決策

- 要有類似經典 MMORPG 的公會戰、城市佔領與城主制度。
- 城主可從城市 NPC 商店／服務交易額取得部分收益。
- 每座城市要有自己的風格、經濟特色和城市 Boss。
- 遊戲幣和稀有裝備不可容易取得，必須控制供給。
- 明確否決裝備耐久與修理費：裝備應有歸屬感，不應逼玩家維護。

## 本階段設計結果

- 六座城市：雨港市、鐵潮城、冠霧城、玻璃庭市、灰潮城、失訊城；各有 NPC 商業特色、城市 Boss、Boss 刻印與攻城地形。
- 公會攻城採情報準備、多路線外圍突破、城市節點控制、領主核心三階段；城主任期初始提案 7 天，每公會初期最多同時持有一城。
- 城主可調整 NPC 商店服務稅 2%–4%，初始測試值 3%；稅額先按 50% 城市公共基金、30% 公會城庫、20% 城主綁定津貼分配。所有城主利益均不可兌現、不可轉為 ICP。
- 經濟貨幣精簡為 CRED、綁定 Supply Marks、派系聲望、綁定 Boss Echo Shards；ICP 完全分離。
- 貨幣來源 Faucet 有上限與唯一事件 ID；真正 Sink 包含製作加工、義體校準、鑲嵌／拆卡、消耗品、交通、商隊、城市建設、攻城後勤、mock market 成交費、非戰力收藏。
- 稅收分配是貨幣轉移而非 Sink；城市基金／公會城庫實際支付給系統服務後才算 Sink。
- 稀有／傳奇／神話裝備和 Boss 卡採低供給、公開掉落版本、不賣掉率、綁定碎片保底；可交易 Boss 卡產量與自用保底分開。
- 裝備永久保留，不設耐久、不修理、不折舊、不死亡掉落；以取得來源、改造歷史、刻印和徽記建立歸屬感。

## 更新文件

- 新增 `docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md`。
- 更新 `docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md`。
- 更新 `docs/NEON_EDEN_PROGRESS.md`。
- 更新 `docs/NEXT_CHAT_PROMPT.md`。
- 更新 `docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md`。
- 更新 `docs/TANK5_CYBERPUNK_UI_SPEC.md`。
- 更新 `docs/NEON_EDEN_MONETIZATION_PLAN.md`。
- 更新 `docs/NEON_EDEN_SCREENSHOT_LOG.md`。
- 接下來同步 README、handover、dashboard infographic 和完整下一聊天提示詞。

## 狀態邊界

上述是 G0 設計規格；六城場景、公會／攻城、城主稅收、貨幣模擬、掉率模擬和相關 UI 均未實作。此階段沒有新增 RPG 實機截圖、沒有真實多人測試、沒有實際遊戲內稅收或 ICP 收入。

## 下一步

先完成 G1 原生 Android RPG 垂直切片，確保探索、任務、戰鬥、NPC 和存檔真正可玩。之後加入職業／行商師、怪物卡、六城 Boss、公會攻城、城市稅收，再做可驗證的 CRED Faucet／Sink 模擬和市場 mock。不可先堆商城、NFT 或真實 ICP 市場。

## 強制階段交接

每階段必須更新 GitHub 首頁、Progress、Master Prompt、UI spec、Worklog、Handover、NEXT_CHAT_PROMPT、Screenshot Log 和示意圖；附 commit、CI、artifact、真機證據。真實遊戲截圖和概念圖必須分開標示。
