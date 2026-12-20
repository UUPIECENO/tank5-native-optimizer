# H24 工作紀錄 — 六城住宅區與 ICP 永久功能

## 使用者最新決策
每座城市設有住宅區，玩家可以在官方網站登入並以 ICP 購買住宅，購買後解鎖該城特色功能。

## 本階段設計決策
- 六城各有一個永久私人住宅系列；帳號每城最多一套主要住宅。
- 雨港：港灣生活台；鐵潮：機械工坊展間；冠霧：全息檔案館；玻璃庭：私人共生花圃；灰潮：社區生活廳；失訊：零訊記憶劇場。
- 各住宅提供非戰力生活、收藏、社交、資料整理與造型互動，不給 PvP、Boss 掉率、稀有掉落、CRED 產出或交易稅優勢。
- 免費公共旅舍仍提供基本存檔、基本倉庫與主線所需功能；不購屋也能完整玩遊戲。
- 房屋權益歸帳號 Principal；普通角色死亡和零界噴裝均不會失去房屋；無租金、維修、耐久或強制費。
- 首版住宅不轉售、不 NFT 化，防止早期炒房；未來轉讓才評估 ICRC-7 與資產帳本。
- ICP 付款透過官方 Nexus 網站；Internet Identity 登入與錢包簽署分開，網站/App 要處理 origin-specific Principal 的一致性。
- 首版先做逐筆錢包付款和 Ledger block 核驗；玩家 ICP 預存餘額延後到法律與保管風險審查後。
- Google Play 版與 Direct APK ICP 付款分流；正式出售前完成台灣線上遊戲契約、退款、未成年人與虛擬資產法規檢視。

## 官方資料查核
- ICP Ledger 可用獨立 subaccount 管理用戶入帳；需透過 ledger block／index 核實付款，不能信任前端 callback。
- Internet Identity 對不同 app origin 可能產生不同 Principal，必須設 canonical origin 或安全帳號連結。
- ICP wallet signer 要求使用者對每筆重要操作明確核准。
- Google Play Payments policy 對 Play 內數位商品／功能有付款要求。
- 台灣《虛擬資產服務法》於 2026-07-22 公布，截至本工作紀錄日期官方法規資料庫仍標示尚未施行，施行日期由行政院另定。

## 本階段實作狀態
本階段只完成產品／系統／商業規格與交接文件，不建立官網、不部署 ICP Canister、不接真實 ICP 付款、不修改 Android gameplay source、不產生新 APK 或真機截圖。

## 下一步
1. 核對 repo 是否已有 ICP／dfx／Canister 目錄。
2. 建立住宅權益和 ICP order 的型別、狀態機及測試。
3. 本機／local replica 測試 Ledger 核驗和冪等訂單，不碰主網資金。
4. 建立 Nexus 官網首頁和 II 登入 prototype；驗證網站與 Android 的 Principal 綁定方式。
5. 完成房屋資料模型、房屋 UI 與六城住宅互動原型。
6. 真實收款前由台灣律師檢視虛擬資產法、遊戲定型化契約、退款和 Play 分流。
