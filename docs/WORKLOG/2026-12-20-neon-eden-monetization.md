# 商業化研究紀錄 — 2026-12-20：NEON EDEN 收益模式與 ICP 付款路線

## 本階段目的

使用者要求說明如何讓 NEON EDEN 產生收益、希望收入能逐步支應 GPT 訂閱，並要求加入助手自己的商業想法、同步更新首頁和下一聊天交接。

## 本階段重要結論

1. 收入核心不是代幣投機，而是讓玩家願意為原創遊戲內容付費。
2. 優先商品：免費序章／Demo、一次性支持者包、角色／武器純外觀、公寓裝飾、完成後的劇情章節、原創 OST／數位美術集。
3. 不做 Play-to-Earn、遊戲提款、付費戰力、賭博抽卡、未知內容 NFT 箱和 FOMO；首版不發遊戲代幣。
4. Google Play 版本與 Direct APK 版本付款路線分離：Play 數位商品原則上走 Play Billing；Direct build 在法規與安全審查後才可用玩家自持 ICP 錢包。
5. 共用 SKU／Entitlement，但付款驗證器分離；先 mock ledger、本機測試、ICP test ledger，再評估主網。
6. ICP Ledger 付款要核驗 Ledger ID、收款帳戶、金額、memo、時間與 block index；一個 block index 只能發貨一次。查詢 ledger fee／decimals 不硬編碼。
7. Canister cycles 由營運者支付和監控；即時戰鬥留在手機，雲端只保存角色摘要、社群、訂單和全球事件。
8. DFINITY Developer Grants 截至 2026-09-14 的 DFINITY Developer Forum 回覆仍指出計畫暫停、當時沒有其他可申請計畫；不把 grants 當預算收入。
9. 所有價格均為測試假設，不代表已決定正式價格。情境試算不是收入預測。
10. 使用者之前提供的候選 64 位 hex 收款字串未寫入公開文件；checksum 檢查通過不等於證明控制權，也不等於 ICRC-1 Principal。

## 新增文件與圖解

- `docs/NEON_EDEN_MONETIZATION_PLAN.md`：收益來源、定價假設、渠道隔離、ICP 付款核驗、Google Play 政策、cycles 成本、收入敏感度、獲客和收益里程碑。
- `assets/neon-eden-revenue-architecture.svg`：Play／Direct 付款渠道和共享權益服務示意圖；不是已部署付款系統。
- 更新 `docs/NEON_EDEN_ICP_ARCHITECTURE.md`：加入商業支付和安全規則。
- 更新 `docs/NEON_EDEN_PROGRESS.md`：加入 M0–M6 商業化里程碑，明確目前無收入。
- 更新 `docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md`：把收益方式納入固定產品需求。
- 更新 `docs/NEXT_CHAT_PROMPT.md`：加入商業化政策和下一階段任務。
- 更新 `docs/TANK5_CYBERPUNK_UI_SPEC.md`：加入商品展示、付款確認、購買紀錄和營運後台 UI 規格。
- README 和跨聊天 Handover 尚需加入本報告入口、最新交接節點和回讀驗證。

## 本階段狀態邊界

本次完成的是研究與文件設計。**商城、SKU 資料庫、ICP Canister、Internet Identity、錢包連線、Ledger 收款、Play Billing、退款和實際收入全部尚未實作。** 不得宣稱已有玩家付款或 ICP 收入。

## 主要官方來源

- Google Play Payments：https://support.google.com/googleplay/android-developer/answer/18977446
- Google Play Blockchain-based Content：https://support.google.com/googleplay/android-developer/answer/13607354
- Google Play Service Fees：https://support.google.com/googleplay/android-developer/answer/112622
- ICP Ledger：https://docs.internetcomputer.org/guides/digital-assets/ledgers/
- ICP Cycles：https://docs.internetcomputer.org/concepts/cycles/
- DFINITY grants status：https://forum.dfinity.org/t/buhdda-icp-development-update-and-grant-program-guidance/75633

## 下一階段

先完成 G1 可玩切片，並用 30–50 位封閉測試者測玩家是否願意回來／願意購買；其後設計商品與權益 schema、mock payment，再測試網 ICP 結帳。不可因商業報告完成就跳過可玩品質。
