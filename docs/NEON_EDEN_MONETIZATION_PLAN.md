# NEON EDEN：AFTERLIGHT — 收益策略與 ICP 商業化報告

> 更新日期：2026-12-20  
> 文件定位：商業模式與產品策略，不是收入承諾、投資建議或已上線付款規格。任何預估數字均為假設情境，不能視為實際營收預測。

## 1. 執行摘要：我們怎麼賺錢

**核心策略：先做出真正值得玩的原創 2D 開放城市 RPG，再賣玩家看得見、買得懂、確實有價值的數位內容；ICP 是收款與全球權益基礎設施，不是遊戲的投機賣點。**

收入來源排序：
1. **劇情章節／新街區擴充**：新區域、主線、支線、NPC、派系、Boss、探索和結局。這是最具長期價值的收入來源。
2. **角色／武器／義體純外觀**：服裝、髮型、武器造型、入場效果、義體燈效；不得增加戰力。
3. **公寓／工作間裝飾**：家具、牆面、燈光、音響、展示櫃、夥伴棲位和室內主題。
4. **支持者典藏包**：原創原聲帶、數位美術設定集、桌布、製作幕後、紀念徽章。
5. **後期品牌合作／原創創作者合作**：只在已經有穩定玩家社群後評估，不在遊戲主畫面塞大量廣告。

免費本體先讓玩家感受到品質；付費內容是額外選擇，不鎖住主線必要能力、不出售勝利、不製造付費壓力。

## 2. 產品與付費設計

### 免費內容（建立玩家與口碑）
- 可完整體驗的序章與雨港下層入門任務。
- 基礎角色構築、槍械／近戰／潛行／駭入玩法。
- 基礎裝備、義體和公寓功能。
- 基本存檔與離線主線。
- 初期基本好友／社群功能（後續網路版完成後）。

免費內容必須真的好玩，不能只是一段刻意卡住玩家、逼迫付款的試玩版。

### 一次性商品（先行收入）

以下是**測試用價格假設**，並非已決定售價。正式價格應按內容量、所在地購買力、平台費率和玩家測試調整。

| SKU | 測試價格假設 | 玩家拿到什麼 | 上線時機 |
|---|---:|---|---|
| Afterlight Supporter Pack | US$2.99–4.99 | 原創外觀、基地裝飾、徽章、幕後內容 | 有可玩 Demo 後 |
| Character Style Pack | US$1.99–3.99 | 服裝、髮型、外觀、動作 | 首區內容穩定後 |
| Apartment Theme Pack | US$2.99–4.99 | 一套主題家具、燈光與收藏展示 | 公寓系統完成後 |
| District Story Expansion | US$5.99–9.99 | 新街區、任務、NPC、Boss 和故事 | 完整擴充章節完成後 |
| Original OST / Artbook | US$4.99–7.99 | 原創音樂、美術設定集與數位收藏 | 素材完成並取得權利後 |
| Chapter Bundle | US$12.99–19.99 | 多個已完成章節組合 | 至少兩個付費章節後 |

**定價原則：**
- 玩家購買前看到明確內容清單、價格、付款方式和是否永久解鎖。
- 商品不能只寫「稀有」或「限時」，必須解釋實際內容。
- 不做付費抽卡、不賣未知內容箱、不賣戰力、不賣經驗、不收復活費。
- 不做一開始就沒有持續服務價值的月費訂閱。Google Play 規定訂閱需要持續、反覆提供價值，不能把一次性商品包裝成訂閱。  
  官方政策：https://support.google.com/googleplay/android-developer/answer/18977446

### 後期可選收入
- 付費故事擴充季，但必須先完成內容再販售。
- 玩家自願支持的原聲帶／美術集。
- 與 ICP 生態專案或獨立創作者合作推出原創內容；合作內容要有授權和分潤契約。
- 玩家創作市集只在有內容審核、著作權管理、封鎖檢舉、退款及分潤稽核能力後再評估。

## 3. ICP 如何收款並真正交付商品

### 建議架構

```text
NEON EDEN Android
  ├─ 商品目錄／價格／內容預覽
  ├─ Google Play build：Google Play Billing
  └─ Direct build：玩家自持 ICP 錢包
                   |
                   v
             Order Canister
       建立唯一訂單、商品、價格、期限
                   |
                   v
              ICP Ledger
       玩家主動簽署轉帳，資產進入商家帳戶
                   |
                   v
          Ledger / Index 核驗
       收款方、金額、memo、時間、block index
                   |
                   v
            Entitlement Canister
       冪等發放商品權益、保留訂單憑證
                   |
                   v
              Android Game
       解鎖造型／章節／公寓內容
```

### 直接 ICP 付款流程

1. App 顯示商品名稱、完整內容、最終 ICP 金額和收款方識別。
2. Order Canister 建立唯一 `order_id`、商品 ID、金額、到期時間、使用者 Principal 和訂單 memo。
3. 玩家使用自己掌控的 ICP 錢包簽署轉帳；App／Canister 不保管助記詞或私鑰。
4. 後端查詢 ICP Ledger／Index，核對正確 Ledger、收款帳戶、金額、memo／訂單識別、交易時間和唯一 block index。
5. 只有核驗成功才發放權益；一個 block index 不得重複兌換。
6. 處理少付、超額付款、過期訂單、重複 callback、網路中斷、退款和客服查詢。
7. 每張訂單保留可稽核紀錄；玩家能在帳戶內查到已購買內容。

官方 ICP Ledger 文件指出 ICP Ledger 支援 ICRC-1／ICRC-2，並配有 Index Canister；應在執行時查詢 ledger fee 與 decimals，不要把費用寫死。ICRC-1 交易可用 ledger block index 作為結果識別，需正確處理重複交易。  
官方文件：https://docs.internetcomputer.org/guides/digital-assets/ledgers/

### 帳戶格式的重要事項

- ICP 舊式 AccountIdentifier 是 32 bytes／64 位十六進位字串。
- ICRC-1 帳戶是 `owner Principal + optional 32-byte subaccount`，兩種格式不能因外觀相似就混用。
- 使用者先前提供的候選收款字串沒有寫入本公開文件；雖然其 32-byte 格式與 checksum 檢查通過，仍不能單憑 checksum 證明帳戶由使用者控制，也不能直接當成 ICRC-1 owner Principal。
- 上主網前應建立／核驗由使用者控制的商家 ICP 帳戶，做小額測試，並在私密營運設定中保存正確的收款 Principal／subaccount 或適用的 Legacy AccountIdentifier。
- 絕不要求使用者向 App 或 ChatGPT 提供私鑰、助記詞或恢復碼。

### ICP 定價建議

第一版先用清楚、固定的 ICP 標價，顯示完整小數位與費用；營運端定期檢查 ICP 價格波動並更新價格表。若未來改用美元參考價換算 ICP，必須使用可靠價格來源、短效報價期限、失效時停止付款，並在簽署前讓玩家確認最後 ICP 數量。

## 4. Google Play 與 ICP 付款不可混為一談

Google Play 現行政策（有效日期標示為 2026-12-09）規定，Play 發行 App 的數位內容、遊戲內商品和訂閱，原則上必須使用 Google Play Billing；政策也禁止在不符合例外條件時，透過 App 內按鈕、連結、WebView 或其他流程把使用者帶去替代付款。某些國家／地區在註冊相應方案後才有替代帳單或外部優惠例外。  
官方政策：https://support.google.com/googleplay/android-developer/answer/18977446

因此建議採用**渠道分離**：

| 發行方式 | 付款方式 | 目的 |
|---|---|---|
| Google Play 版本 | Google Play Billing | 遵守 Play 數位商品付款要求 |
| Direct APK 版本 | 完成法規與安全評估後，才使用 ICP Wallet／Ledger | 讓玩家自願用 ICP 購買內容 |
| Web 公開商品說明 | 只提供一般產品資訊；是否能導流付款需依發行渠道政策確認 | 讓玩家了解商品，不用來規避商店規則 |

兩種 build 共用商品 SKU 和權益系統，但付款驗證器分開；不可在 Play 版內隱藏 ICP 付款連結或用帳號流程暗中導流。

Google Play 對區塊鏈代幣化資產另有要求：若 App 銷售或讓玩家取得 tokenized digital assets，必須在 Play Console 財務功能聲明中申報，產品也要標示 tokenized asset；不得宣傳或美化遊玩／交易可能賺錢。NFT 抽取未知價值、賭注與真實價值獎勵尤其不應採用。  
官方政策：https://support.google.com/googleplay/android-developer/answer/13607354

**我的決策：第一版不發行遊戲代幣、不做 NFT 抽卡、不做 Play 版鏈上戰利品。** 先用帳號綁定的數位商品權益，降低合規、詐騙和營運複雜度。等真的有玩家與成熟安全方案，再評估選擇性鏈上收藏品。

## 5. ICP Canister 成本與營運

ICP 上的 Canister 不代表免費營運。Canister 以 cycles 支付計算、儲存和訊息成本；使用者 query calls 目前不收費，但 update messages、跨 Canister 呼叫和儲存都會消耗 cycles。1 GiB 儲存一年約 10T cycles；1T cycles 約等於 1 XDR，官方文件換算約 US$1.30–1.40。數字會隨協議費率與 XDR/USD 變化，需在部署時重新核算。  
官方文件：https://docs.internetcomputer.org/concepts/cycles/

成本控制：
- 即時戰鬥、碰撞、動畫、遊戲音效與每幀輸入留在手機本機，不送上鏈。
- Canister 只儲存角色摘要、任務進度、社交關係、商品權益、世界事件和訂單憑證。
- 大型圖片／音樂先在 Android APK 資產包或適當資產分發方案處理，不把不必要的大型媒體永久存進每個玩家的 Canister。
- 監控 Canister cycles 低水位、月度更新訊息量、儲存量、凍結門檻和備援。
- 線上服務 cycles 不足時，降級雲端功能；離線主線仍然可玩。
- 每月記錄 ICP 收入、退款、Ledger fee、cycles、匯兌／提領成本、平台費、稅務、GPT 訂閱和外包支出。

## 6. 收入情境試算（不是預測）

以下只作敏感度分析。假設每位付費玩家購買一件 US$4.99 商品、且平台費暫以 15% 示範；未扣稅、退款、付款處理費、匯兌成本、營運、客服、行銷、開發和 cycles，不能視為實際淨利。

| 每月活躍玩家（假設） | 付費比例（假設） | 付費人數 | 月營收毛額 | 扣示例 15% 後 |
|---:|---:|---:|---:|---:|
| 1,000 | 3% | 30 | US$149.70 | US$127.25 |
| 5,000 | 5% | 250 | US$1,247.50 | US$1,060.38 |
| 10,000 | 5% | 500 | US$2,495.00 | US$2,120.75 |

15% 不是任何情況的保證費率。Google Play 官方服務費依交易地區、開發者是否符合／加入方案、產品類型和區域 rollout 而變動；部分符合 15% tier 的開發者，在適用市場年度首 US$1M 收益使用 15%，超過後可能適用 30%。正式發售時以 Play Console 當下條款為準。  
官方費率：https://support.google.com/googleplay/android-developer/answer/112622

### 損益兩平公式

`每件商品可留存金額 = 售價 × (1 - 平台費率) - 每件付款／退款／匯兌等變動成本`

`損益兩平付費件數 = 向上取整((GPT 費用 + cycles + 其他固定成本) ÷ 每件商品可留存金額)`

示例：US$4.99 商品、假設平台費 15%，扣平台費後約 US$4.24；如果每月需要支應的合計成本假設為 US$30，在還沒扣其他成本前約需 8 筆成交。這只是算式示例，不代表 GPT 訂閱費或本專案實際成本是 US$30。

**我的判斷：少量玩家時，收入不會自然足以支應 GPT。先證明玩家願意付費、控制內容成本、累積回購，再擴大內容產能。**

## 7. 玩家從哪裡來：收入前必須有獲客計畫

1. **先做可玩的短 Demo：** 玩家應在 15–25 分鐘內體驗一個有多解法、有後果的委託，而不是看一堆宣傳畫。
2. **TANK5／掌機社群：** 用實際 TANK5 遊戲畫面、搖桿操作、城市探索短片展示產品差異。
3. **ICP 社群：** 分享真正有技術內容的 Canister／Ledger／Internet Identity 整合紀錄；不以代幣投機吸引玩家。
4. **開發日誌與短影片：** 展示城市變化、駭入解法、角色義體構築、Boss 反制和玩家選擇造成的差異。
5. **繁中與英文優先：** 首階段完成 zh-TW／en；之後依實際社群來源擴充日文、韓文等語言。
6. **玩家邀請：** 邀請好友可獲得不具貨幣價值的外觀或徽章；不以 ICP 現金拉人頭。
7. **回饋循環：** 每個章節結束後收集玩家最喜歡的任務、放棄點、錯誤和購買意願；先修好玩法再增加商品。

不要在遊戲內放大量彈窗廣告。它會傷害沉浸感、降低付費信任，還會把美術與任務設計的價值稀釋。

## 8. 指標與試營運門檻

每週追蹤：
- 安裝數、首次啟動、教學完成率、首章完成率。
- D1／D7／D30 回訪、每次遊玩時長、玩家退出位置。
- 付費轉換率、平均每付費玩家收入（ARPPU）、回購、退款和客服問題。
- 每位活躍玩家的 Canister cycles／儲存成本。
- 每月毛收入、平台費、退款、稅務／匯兌、cycles、GPT 與製作費後的實際結餘。

首輪建議找 30–50 位封閉測試者，先觀察玩家能否自己玩懂、願不願意回來、願不願意買支持者包。這是測試樣本規劃，不代表市場規模。未完成可玩 Demo 前不做大量付費廣告，不預售尚未製作的章節。

## 9. DFINITY Grant／資助不能當作短期收入

截至 2026-09-14，DFINITY Developer Forum 上有 DFINITY 相關回覆指出一般 Developer Grants 仍關閉，當時沒有其他可申請的 DeAI／targeted RFP 等方案，也沒有登記候補名單。這是當時可查證的狀態，不代表未來永不重開；但本計畫不能把 grant 當成確定收入。  
來源：https://forum.dfinity.org/t/buhdda-icp-development-update-and-grant-program-guidance/75633

可以做的事：
- 追蹤 DFINITY 官方 grant／RFP 公告，真的重新開放再申請。
- 把 ICP 技術元件做成可展示的開源技術成果，以便將來申請 bounty／合作。
- 只有收到正式獎助核准與里程碑條款後，才把款項納入預算。

## 10. 我替專案作出的商業決策

### 先做
- 免費序章＋可玩 Demo。
- 一次性支持者包、角色外觀、公寓裝飾。
- 第一個完成的故事章節作為高價值付費擴充。
- Play build 與 Direct build 分離付款流程；渠道權益統一。
- ICP Direct checkout 先測試網、後主網；每筆交易可稽核、付款與發貨冪等。

### 暫不做
- 遊戲代幣、玩家提款、Play-to-Earn、投機空投。
- NFT 抽卡、賭博、付費戰力、付費復活、能量限制和 FOMO 限時商品。
- 任何未經審查的 Play 內 ICP 錢包付款或外部結帳導流。
- 月費訂閱，除非真的有持續每月交付的服務價值。
- 玩家 UGC 商品市集，直到有授權檢查、內容審核、封鎖、檢舉、退款和分潤流程。
- 把 DFINITY Grant 當作已確定可取得的資金。

## 11. 收益里程碑

| 階段 | 交付 | 收入狀態 |
|---|---|---|
| M0 | 原創世界／玩法企劃、成本模型與合規路線 | 無收入 |
| M1 | 可玩 Demo、玩家測試、免費序章 | 無收入；驗證需求 |
| M2 | Supporter Pack／第一批外觀，依法選擇收款渠道 | 首筆可能收入 |
| M3 | 第一個付費故事章節、公寓裝飾與回購 | 驗證可持續付費 |
| M4 | ICP Ledger Direct checkout、訂單核驗、權益與退款完成 | 可收取 ICP（限合規渠道） |
| M5 | 全球同步、好友、公會、社群活動 | 增加留存與內容需求 |
| M6 | 多章節、原聲帶、合作內容、營運成本核算 | 評估是否能覆蓋 GPT／cycles／營運費 |

每階段都要以數據決定是否擴張，不因為有商城就宣稱商業模式已成立。

## 12. 官方資料與政策來源

- Google Play 數位商品付款政策：https://support.google.com/googleplay/android-developer/answer/18977446
- Google Play 區塊鏈內容政策：https://support.google.com/googleplay/android-developer/answer/13607354
- Google Play 服務費：https://support.google.com/googleplay/android-developer/answer/112622
- ICP Ledger／ICRC-1／ICRC-2：https://docs.internetcomputer.org/guides/digital-assets/ledgers/
- ICP Canister cycles／儲存／訊息成本：https://docs.internetcomputer.org/concepts/cycles/
- DFINITY Developer Grants 最新可查證討論：https://forum.dfinity.org/t/buhdda-icp-development-update-and-grant-program-guidance/75633

## 13. 下一階段商業工程任務

1. 先把商品與權益模型寫成資料結構，不急著連真錢包。
2. 定義 SKU、版本、售價、商品內容、退款政策、地區和付款渠道。
3. 先用本機 mock ledger 測試訂單、重複交易、少付、超額、過期與重複發貨。
4. 再用 ICP local replica／測試環境和 test ledger 寫 Canister、Order、Entitlement tests。
5. 決定 Play 與 Direct build 的渠道隔離方式，正式確認平台政策與台灣相關法規。
6. 上主網前完成商家帳戶控制權核驗、小額交易、退款／客服流程、稅務確認、安全審查和 cycles 預算。
7. 任何階段完成都更新首頁、Progress、Master Prompt、UI spec、Worklog、Handover、NEXT_CHAT_PROMPT 和收入報告。


## 14. 本機修改、盜版與付費權益保護（重要新增）

### 14.1 先接受一個技術現實

- Android APK 是交付到玩家手上的程式。只要玩家掌握裝置和檔案，具有足夠技術能力的人就可能反編譯、修改、重新簽名、攔截網路請求或修改本機存檔。
- 混淆、加密資產、完整性檢查和 APK 簽章只能提高修改成本，不能保證「0 破解」。
- **任何純離線、完全由客戶端決定是否解鎖的付費內容，都可能被繞過。** 若把付費判斷寫成 `if (localSave.unlocked == true)`，這就是不合格的收益架構。
- 即使 GitHub 原始碼改成 Private，也只會降低原始碼外洩風險，不能阻止玩家修改已經發佈的 APK。公開過的原始碼、公開 forks、下載副本也不能靠改成 Private 全部收回。

### 14.2 Repository 原始碼保護

2026-12-20 最近查核時，`UUPIECENO/tank5-native-optimizer` GitHub visibility 是 **Public**。

建議在正式商業化前將 source repository 改為 Private，並限制只有必要開發者／CI 身分可讀取。GitHub 官方提醒：把 Public 改成 Private 後，現有公開 forks 仍會公開並從原 repo 網路分離；已下載的 copies 也無法遠端刪除。改成 Private 不代表歷史外洩消失。
官方說明：https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/managing-repository-settings/setting-repository-visibility

不可把私鑰、助記詞、Google service account JSON、簽署 keystore、CI secrets、Ledger 管理金鑰放進 repo。Release signing key 必須放在受限的安全儲存／CI secrets，不得放進 APK 或 Git history。Debug APK 不作正式付費版本發佈。

### 14.3 付費權益必須由服務端核定

建議建立唯一的 entitlement authority：
- `ProductCatalog`：SKU、商品版本、渠道、價格、權益類型。
- `OrderService`：訂單 ID、玩家帳號、價格、期限、付款狀態。
- `EntitlementService`：玩家真正擁有的 SKU／章節／造型權益、發放來源、撤銷與退款狀態。
- `PurchaseVerifier`：各付款渠道專屬驗證器（Play Billing 與 ICP Ledger 分開）。
- `AuditLog`：交易 block／purchase token、唯一事件 ID、時間、發貨結果和冪等記錄。

付費解鎖不可相信本機存檔、APK 內布林值、前端 callback 或玩家自行提交的 SKU。只有完成後端核驗才發放權益。

### 14.4 Google Play 版防修改

- 使用 Google Play Billing 的購買 token，送到安全後端用 Google Play Developer API 驗證；只有狀態為 `PURCHASED` 才授予權益；`PENDING` 不發貨。
- 後端追蹤購買狀態、退款、撤銷、重複通知和權益同步；事件處理必須冪等。
- 可評估 Play Integrity API 的 app integrity／account details verdict，協助判斷是否來自未遭修改、由 Play 安裝的 App；不將完整性 verdict 當成唯一安全邊界。
- 即使使用 Play Integrity，也不能保證每台裝置、每一種破解手法都會被阻止。

官方：
- Purchase verification / secure backend：https://developer.android.com/google/play/billing/security
- Play Billing backend：https://developer.android.com/google/play/billing/backend
- Play Integrity：https://developer.android.com/google/play/integrity/overview

### 14.5 Direct APK／ICP 版防修改

- 玩家以 Internet Identity 或其他已核准身份登入；錢包私鑰仍由玩家錢包控制，不交給遊戲。
- ICP Ledger 確認付款後，由 Canister／可信後端寫入權益紀錄；前端不得自行確認收款。
- 權益憑證採後端簽署的短期／可續期 entitlement ticket，內容含 Principal、SKU、版本、期限、唯一 ID／nonce、渠道和撤銷版本；App 僅內嵌驗簽公鑰，簽署私鑰不在 APK。
- 憑證離線快取可提供有限寬限期，讓合法玩家短期斷網仍能玩已購內容；重新連線時同步最新權益與退款／撤銷狀態。
- 不把加密資產包的解密金鑰當成絕對保護；只要客戶端能解密，足夠有能力的攻擊者也可能提取金鑰或繞過檢查。
- 若內容完全離線且沒有定期核驗，破解者仍可能修改客戶端跳過 entitlement check。產品需接受這個殘餘風險，不可為防盜版而懲罰正常離線玩家。

### 14.6 離線遊戲與線上權益如何兼顧

我建議分三層：
1. **永久離線核心內容：** 免費序章、已買斷的基礎單機內容與本機存檔；不要求每次啟動都連網。
2. **購買後可離線使用的內容：** 曾核實購買後取得簽署權益票據，提供寬限期／定期續期。票據失效或無法驗證時，不刪存檔、不鎖住已擁有的基礎遊戲；以清楚方式請玩家重新連線確認。
3. **必須線上權威的功能：** 好友、公會、交易、排行榜、世界 Boss、賽季名次、伺服器任務結果和市場。這些資料由 Canister／後端保存與驗證；不能讓修改本機存檔就改變全球結果。

### 14.7 反作弊與防竄改

- R8／資源混淆、APK release signing、debug／release variant 分開、build provenance、依賴掃描、檔案 hash 和 CI 驗證。
- 檢查 app signature／version／完整性，將高風險行為送後端判斷；不要只靠本機 root detector 或字串檢查。
- 所有服務端請求有身份授權、nonce／timestamp、速率限制、防重放、冪等 ID 和稽核日誌。
- 線上經濟由伺服器保存唯一資料；戰利品、商城、交易、排行榜和世界 Boss 不能信任玩家傳來的本機數值。
- 單機遊玩可允許使用者 mod（視版權與公平性策略），但線上經濟、排名與社群伺服器資料必須與單機修改分開；可疑客戶端可以限制參加競爭性線上活動，而非無故刪除單機存檔。
- 建立安全回報管道、版本更新、撤銷失竊權益與帳號復原程序。

### 14.8 商業決策

**不追求絕對無法破解（技術上做不到），而是讓破解不會直接改變真實付款、帳戶權益、全球經濟和社群公平。** 以 Private source、簽署 Release、服務端權益、可驗證付款、線上權威資料和持續更新提高濫用成本；保留合理離線體驗。不能用過度 DRM 讓合法買家比破解者更難玩。


---

# 收益模式重大修正：X 推廣＋ICP 自願直接支持（2026-12-20）

**這是目前第一階段採用的收入模式，優先於先前討論的玩家市場抽佣。**

- 開發者在 X 發表原創遊戲實機片段、版本進度、開發日誌和玩家討論。
- 玩家喜歡作品，完全自願使用自己的 ICP 錢包，直接轉帳至開發者自己控制的收款錢包。
- 不經遊戲代收、不替玩家保管／交換／轉移 ICP、不建立資金池、不拆分款項、不抽玩家付款佣金。
- 這是沒有遊戲內回饋的 Creator Support／Voluntary Tip，不以支持金額解鎖物品、裝備、徽章、特權或數位內容。
- X 是推廣渠道，不會因發文自動產生 ICP 收益；收入只會在玩家自願轉帳後發生。
- 收款地址必須先核對主網、格式、錢包控制權並完成小額測試；此前提供的候選字串不寫入公開 repo。
- 入帳需要保存 ICP 數量、交易／block、時間、TWD 參考價及憑證；不能宣稱免稅。

Google Play 官方政策指出，100% tip／contribution 交給創作者、且不換取任何數位內容或服務時，可視為 P2P payment，不要求 Play Billing；提供任何徽章、貼紙、功能或其他數位服務就不再符合這個條件。正式上架仍按當時政策核對：https://support.google.com/googleplay/android-developer/answer/10281818

完整流程及台灣法規／稅務注意事項見 [NEON_EDEN_CREATOR_SUPPORT_MODEL.md](NEON_EDEN_CREATOR_SUPPORT_MODEL.md)。

### 玩家裝備市場的最新決策
怪物刻印卡、Boss 卡、裝備鑲嵌、玩家交易和行商師仍是遊戲玩法目標；但真實 ICP P2P 裝備市場與平台抽佣暫緩。先做不兌現的遊戲內測試市場；法律、平台政策、反作弊與安全審查完成後再評估真實 ICP 市場。先前研究的 5% 佣金只是舊草案，不是目前商業模式。


---

## 15. 六城領主戰的收益界線與裝備經濟補充（2026-12-20）

六城、公會攻城與城主商店收益的完整規格見 [NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md](NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md)。

- 城主取得的是 NPC 城市商店服務稅的**遊戲內 CRED 分配**，不是 ICP／現金分紅，不能轉出遊戲。
- 稅率 2%–4%、初始 3% 與 50% 城市基金／30% 公會城庫／20% 城主綁定津貼為測試假設；實作前要模擬經濟並做公會治理反壟斷。
- 玩家市場第一版用不兌現遊戲幣；真實 ICP 裝備市場和平台佣金仍暫緩。
- 裝備沒有耐久、沒有修理費、沒有折舊、沒有死亡掉落。保留裝備取得來源、改造歷史、卡片刻印、使用紀錄和自訂徽記，強化收藏與情感。
- CRED 通膨由有限任務／活動 Faucet 和真正 Sink 控制。稅收轉到城主或公會只是重新分配，不算 Sink。
- 稀有／傳奇／神話裝備與 Boss 卡低供給、公開掉落規則、不賣機率；綁定保底材料確保自用玩家長期可取得目標，但不大量增加可交易卡的流通供給。


---

## 16. 六城外觀轉蛋與城主遊戲內收益（2026-12-20）

新增六城主題外觀轉蛋規格，見 [NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md](NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md)。

- 城市轉蛋使用遊戲內可賺取、不可兌現 CRED；目前不出售 CRED 或抽數，不連 ICP／現金。獎品只會改外觀，不改戰力。
- 城主可分得城市轉蛋營收的綁定 CRED 津貼，初始分配提案為 40% 城市基金、25% 公會城庫、20% 城主綁定津貼、15% 系統移除。此為遊戲內預算／分成，不是開發者收入，也不是現金收入。
- 重複外觀轉成城市織影券，衣櫃可直接兌換指定未收藏外觀；保底與逐項機率公開。
- 任何遊戲內裝備可登錄外觀衣櫃，不消耗裝備本身。高階強化可爆裂單件裝備，但衣櫃已登錄外觀保留；強化成功的薄膜特效只是視覺。
- 開發者真實收入模式仍與遊戲內轉蛋分開：X 推廣後玩家可自願直接支持開發者 ICP 錢包；目前沒有經核驗的收款地址、沒有入帳或正式營收數據。
- 台灣如涉及直接／間接付費取得機會型商品，正式推出前必須完成機率揭露、提示、保存抽取紀錄和法務審查；不得假設不賣 CRED 就當然免除所有義務。


---


## 城市轉蛋的貨幣來源更正（2026-12-20）：純遊戲幣，不是付費項目

六城轉蛋只消耗玩家透過正常遊戲取得的 CRED。CRED 不出售、不用 ICP／現金購買，也不可以透過付費會員、付費通行證、付費禮包、商品贈券或任何間接付費方式取得。不得出售單抽、十連抽、轉蛋券或提高抽率的付費服務。轉蛋只抽外觀，不給戰力；城主分成是不可兌現的遊戲內 CRED。

本專案仍自願公開獎池、機率、保底、重複品兌換和抽取紀錄，作為公平承諾。數位發展部官方處理注意事項明列非付費取得的機會型商品得不揭露該項機率；本專案選擇自願揭露。參考：
- https://law.moda.gov.tw/LawContent.aspx?id=GL000018
- https://www.gamerating.org.tw/Message/MessageView?GroupName=%E6%94%BF%E4%BB%A4%E5%AE%A3%E5%B0%8E&itemid=2530&mid=6&page=0

若未來新增任何直接／間接付費取得 CRED、抽數或抽券的路徑，必須先重新進行法規與平台政策審查。
