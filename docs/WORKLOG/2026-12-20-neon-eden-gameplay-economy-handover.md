# 階段整合紀錄 — 2026-12-20：遊戲系統、商人市場、創作者收益與交接總整理

## 本階段使用者最新確認

使用者要求 NEON EDEN 成為有深度的原創開放城市 2D 賽博龐克 RPG；不是普通刷怪、免洗手遊或自動走路遊戲。並補充以下不可漏掉的設計：
- 參考成熟 MMORPG 的劇情職業與轉職流程：玩家透過導師故事、任務和試煉逐步轉職。
- 加入正式的商人職業，能在城市、郊區、Boss 危險區外圍和高階區域經營補給、販售藥水／裝備／交通票／撤離用品、修理和寄售。
- 每種怪物有自己的原創特色刻印卡，能插入裝備；Boss 卡極稀有並改變流派。
- 玩家裝備與怪物卡未來可交易，但本機不能偽造所有權或複製物品。
- 玩家必須自己探索；不做一鍵自動走路、自動尋路跑任務或掛機刷裝。
- 使用者澄清目前主要收入想法是透過 X 推廣遊戲，喜歡的人自願直接把 ICP 轉進開發者自己的錢包；這不是遊戲代收、不是 P2P 市場抽佣，也不給付費回饋。
- 遊戲內裝備市場仍可作為長期玩法；第一版用不可兌現遊戲幣 mock market。真實 ICP 玩家交易／平台佣金先暫緩。

## 本階段新增文件

- `docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md`：整合世界、探索、職業／轉職、行商師、怪物刻印卡、Boss 卡、裝備鑲嵌、玩家市場、安全、G1 驗收。
- `docs/NEON_EDEN_CREATOR_SUPPORT_MODEL.md`：X 推廣、自願直轉 ICP、無回饋、錢包安全、入帳記錄及台灣法規／稅務注意事項。
- `assets/neon-eden-progress-dashboard.svg`：實際進度資訊圖。標示 G0 設計已文件化、G1 未實作、當前支持模式和沒有實機 RPG 截圖；不是遊戲畫面。
- `docs/NEON_EDEN_SCREENSHOT_LOG.md`：真實遊戲截圖證據索引、每張截圖 metadata 和 CI 擷取規則；當前明確記錄「尚無 RPG 實機截圖」。
- 更新 `docs/NEON_EDEN_MONETIZATION_PLAN.md`：優先自願支持、延後真實玩家交易平台。
- 之前新增的收益架構 SVG 和詳細收益報告仍保留；只用於商業流程說明，不代表已部署付款系統。

## 畫面證據誠實性

- 截至本階段，RPG Activity／Renderer／可玩場景／戰鬥都未實作，所以目前**沒有真正 NEON EDEN 遊戲畫面截圖**。
- 不可把 SVG、概念圖或生成圖片標作實機畫面。
- G1 之後必須在 Android UI/instrumentation test 從真實 App 擷取 PNG，附 commit、APK version、emulator／真機、解析度、測試流程和 SHA-256，並以 GitHub Actions artifact 保存。
- TANK5 真機圖與 emulator 圖要分開標示。

## 狀態邊界

本階段完成的是遊戲規格整合、商業策略和交接文件，不是遊戲功能實作。G1 原生遊戲入口、地圖、角色、碰撞、NPC、任務、戰鬥、職業、行商、刻印卡、市場與 ICP 功能都尚未實作；目前沒有 X 支持者數或 ICP 入帳證據。

## 下一階段

G1 工程盤點與原生 2D 遊戲垂直切片：
1. 檢查 Android Gradle／Activity／renderer／資產／觸控／控制器／存檔。
2. 建立獨立 RPG Activity／Renderer，不破壞原 Switch 引擎。
3. 實作手動探索的雨港下層可玩街區和主線／支線。
4. 加入可操作的 NPC、戰鬥、敵人 AI、Boss、獎勵和本機存檔。
5. 實際擷取 emulator 截圖並保存 CI artifact；TANK5 真機測試另做。
6. 之後加入導師轉職、行商師、怪物卡、裝備插槽和 mock market。
7. ICP 自願支持入口等收款地址核驗和安全測試後再公開；不先做真實 P2P ICP 市場。

## 每階段交接（強制）

每個階段完成前更新 README、Progress、Master Prompt、UI spec、Worklog、Handover、NEXT_CHAT_PROMPT、遊戲系統規格、截圖索引和可視化資訊圖；回讀文件並附 commit／CI／artifact／真機證據。不得把企劃當實作、模擬器畫面當真機圖、概念圖當實機截圖。
