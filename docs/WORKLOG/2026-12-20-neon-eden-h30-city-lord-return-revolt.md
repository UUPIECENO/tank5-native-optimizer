# H30 工作紀錄 — 六城城主流亡、原城主隨軍反攻與全陣營均分

## 使用者既定規則
- 六城原城主本身就是各城 Boss NPC。
- 首次被公會攻城打敗後，Boss NPC 逃往中央城，將該城獨有技術移植給 ZEROHEART，打開該城中央隱藏區。
- 六城全體原城主流亡後，才開啟神機錯亂者陣營公會反攻模式。
- 反攻時原城主 Boss NPC 出現在戰場，與神機錯亂者攻擊方一起作戰。
- 成功奪回後，同一位原城主 NPC 回到該城，恢復該城市 Boss／城主身分；失敗則撤回中央城。
- 城市奪回後的可分配淨收益由全體合資格神機錯亂者帳號平均分配，不只給勝利公會。

## H30 Java 領域模型
- CityLordExileProgression 新增 CityLordStatus、CounterSiegeBattleRecord、CounterSiegeRecord、RevenueDistribution。
- 六城歷史流亡數達 6 才開啟 isGlitchedGuildModeUnlocked。
- beginGlitchedCounterSiege 要求 GLITCHED 陣營並確認六城反攻模式已解鎖；回傳包含原城主 Boss 名稱、攻擊方身分、玩家控制旗標的戰場記錄。
- 反攻失敗後原城主撤回 ZEROHEART，城市仍未奪回。
- 反攻成功需對應 active battle，同一原城主回城成為 RETURNED_AS_CITY_LORD_BOSS。
- 隱藏區解鎖與科技移植歷史永久保留；城市回歸後對 ZEROHEART 的最終戰增益停用。
- 每個奪回城市的可分配淨 CRED 依全球資格快照中的 Principal/account 均分；勝利公會不加權；整數餘額結轉；唯一 payout ID 冪等。
- 所有世界事件 revision、城市 ID、battle ID、payout ID 均作檢查；模型明確要求使用權威服務 receipts，不把本機 save 當世界事件。

## JVM 測試範圍
- 六城未全部流亡前無法開啟公會反攻模式。
- 六城全部流亡後才解鎖。
- 六城公會不能發起 Glitched 反攻。
- 城主 Boss 作為友軍出現但仍是 NPC，不是玩家控制寵物。
- 攻城失敗 Boss 回中央城；成功後同一 Boss 回城復位。
- 城市沒有奪回前不可分紅。
- 10 名合資格帳號均分 105 CRED，各得 10，餘 5；下一期帶入 25 後，總池 30，各得 3。
- 防止重播分紅、修改資格 snapshot、跨世界 receipt 與 stale revision。

## 真實邊界
這是 Java rules model，不代表已實作多人公會、戰鬥 AI、Canister、Global profile、城市營運收入服務或 UI。淨收益採遊戲內 CRED，不是 ICP、台幣或投資收益；local save 不能決定任何全球事件。

## 本階段檔案
- `android/app/src/main/java/dev/nxnative/android/CityLordExileProgression.java`
- `android/app/src/jvmtest/java/dev/nxnative/android/CityLordExileProgressionJvmTest.java`
- `docs/NEON_EDEN_CITY_LORD_RETURN_AND_FACTION_REVOLT.md`

## 下一步
1. H30 新 Full Native JVM 測試通過。
2. 新增原城主 Boss AI 戰場支援技能、撤退／返回動畫和城市 Boss encounter 狀態。
3. 建立權威 Global Guild、Faction Membership Snapshot 和城市 CRED Treasury／Dividend Canister。
4. 接入城市奪回地圖／公會 UI／全陣營分紅 UI；禁止把本地偽造分紅結果同步上鏈。
