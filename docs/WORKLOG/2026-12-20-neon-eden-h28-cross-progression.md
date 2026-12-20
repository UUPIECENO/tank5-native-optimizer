# H28 工作紀錄 — 全球進度解鎖本地生活與 24 小時收益階級

## 使用者最新決策
全球鏈上世界的冒險、互動、轉職、升級和裝備收集，也應讓本地世界可做的事情與收益增加；本地掛機仍維持 24 小時點一次。

## H28 產品決策
- 採用雙向體驗、單向經濟：Global → Local 解鎖本地內容；Local → Global 不接受貨幣、裝備、等級、任務、故事、Boss 結果或掛機資料。
- 全球職業解鎖對應本地生活派工；全球等級解鎖更高階工作與普通材料。
- 全球等級 1–9、10–24、25–49、50–79、80–100，每 24 小時本地派工分別發 20、22、24、26、28 Local CRED。
- 普通材料每個等級階段增加一份，最高 +4；不掉全球 Boss 卡、世界裝備或 NFT。
- 全球裝備精通 tier 1–4 解鎖本地工坊圖樣、外觀展示和住宅裝飾，不複製原裝備、asset_id 或戰鬥屬性。
- 世界 Boss 勝利解鎖本地零心記憶研究工作和紀念裝飾。
- 全帳號只有一個派工週期，每 24 小時點一次；缺席多日只領一輪。

## 新增／更新程式
- 新增 LocalProgressionBenefits.java：由 canonical global profile 計算本地內容／收益；規則要求上游先驗證 global profile。
- 更新 LocalIdleEconomy.java：新增職業專屬派工、Boss 記憶研究和 Global → Local 收益級別。
- 更新 HybridEconomyRulesJvmTest.java：測試等級收益階級、職業派工門檻、Boss 研究解鎖、不得鑄造世界資產。
- 更新 Full Native APK CI：把 LocalProgressionBenefits 加入 javac/JVM 測試集合。

## 實作邊界
這些是可測試的 Java domain rules，不等於正式全球帳號 snapshot API、ICP Canister 或 UI 已完成。尚未把 LocalProgressionBenefits 接入真正的線上登入，也未接入派工按鈕／HUD。Android Keystore／AES-GCM/AtomicFile 仍需完整 APK build 驗證，LocalSaveVault 亦尚未接到原有 RPG save flow。

## 下一步
1. 驗證 CI 的 JVM rules 與 Full Native APK build。
2. 實作 canonical global profile API／簽章驗證，避免把 local fake level 當成 global progression。
3. 接上本地派工 UI，顯示當前職業、工作清單、24 小時倒數和本地收益階級。
4. 接上本地工坊圖樣、Boss 記憶研究和六職業生活活動。
5. LocalSaveVault 與既有 Canvas save 整合，做 migration／restore safety。
6. ICP Canister 與全球多人服務仍未建立，先做 schema 和 local replica tests。

**H28 結論：全球成長會擴大本地可玩內容和本地每日收益，但本地結果永遠不能變成全球資產。**
