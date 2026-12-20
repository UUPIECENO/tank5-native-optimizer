# H21 工作紀錄 — 2026-12-20：新聊天交接核對與單一權威狀態整理

## 本階段目的

新聊天接手時，完整閱讀既有交接紀錄，確認使用者最近的決策、GitHub branch、G1-a 原始碼、Full Native APK CI 和真實截圖證據，消除舊文件互相矛盾造成的錯誤接手風險。

## 查核基準

- Repository：UUPIECENO/tank5-native-optimizer
- 工作分支：tank5/9400e-g720mc12-foundation
- 本次更新前分支 HEAD：120f1244461a32fd644ed3078881958c44556209
- H20 主要 gameplay source commit：e4be15319f1fb57324ef553c017efd9380914de2
- Run #30：50600319048，完整 Full Native APK workflow success
- Job：156133624825
- Artifact：17355757397
- ZIP SHA-256：53ac425d8b3fb3288e5a66670b59d2c173255e75dcb6eef69cf8be39c3a1051e
- APK SHA-256：ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da
- APK：dev.nxnative.android.tank5／0.1.2／versionCode 100200／ARM64 Debug

## 原始碼查核

已從指定工作分支讀取：
- android/app/src/main/java/dev/nxnative/android/NeonEdenActivity.java
- android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java
- android/app/src/main/java/dev/nxnative/android/MainActivity.java
- docs/NEON_EDEN_ENGINEERING_AUDIT.md
- docs/NEON_EDEN_SCREENSHOT_LOG.md
- docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md
- docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md
- docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md
- docs/NEXT_CHAT_PROMPT.md
- docs/CHATGPT_HANDOVER.md 最新 H20 節點。

確認 G1-a source 有獨立 Activity／Canvas、雨港場景、手動移動、三 NPC、終端、簡易巡邏機械、有限庫存商店、診所補給支線、CRED／消耗品及 SharedPreferences 原型存檔。Canvas 美術仍是幾何佔位；不是完成版 2D 美術。

Run #30 artifact 可查；但無 Android screenshot artifact，也沒有 TANK5 真機驗收。完整事實見 NEON_EDEN_ENGINEERING_AUDIT.md 和 NEON_EDEN_SCREENSHOT_LOG.md。

## 本聊天確認的使用者設計基線

- 以 Cyberpunk 2077 的開放城市沉浸感、角色自由度和任務品質作為高層次標竿，重新創作為原創 Android 2D 作品；不移植或複製受版權保護素材／角色／地圖／台詞／音樂／UI／程式。
- 原創城市 Vesper 霧環城；2D 斜俯視／等角 2.5D。
- 手動探索，沒有自動走路、自動任務導航或掛機。
- 劇情導師、個人委託和試煉解鎖職業，含行商師。
- 行商師可於城市、郊區、Boss 危險區外圍及高階區域經營補給／商隊。
- 普通怪物特色 Bio-Trace 卡、低供給 Boss 卡、裝備鑲嵌與玩家市場。
- 六城各有 Boss、公會攻城和城主治理；城主從遊戲內 NPC 商店服務稅及城市轉蛋 CRED 分配取得遊戲內津貼。
- 裝備永久保留，不修理、不耐久、不折舊、不死亡掉落。
- 六城外觀轉蛋只消耗遊玩取得的 CRED；絕不出售 CRED／抽數／強化／保護符，也不接受現金、ICP 或間接付費。
- +9 以上高階強化自願承擔爆裂風險；原裝備登錄的外觀永久保留；成功後出現薄型發光膜。
- CRED 限制 Faucet、建立真正 Sink，抑制通膨；稀有物品不容易掉落。
- 收益第一優先仍是 X 推廣後玩家自願直轉 ICP 到開發者自有錢包，無遊戲權益回饋；收款地址尚未驗證，不得公開。市場交易的真實 ICP 佣金暫緩。

## 本次完成的文件整理

- 重寫 docs/NEXT_CHAT_PROMPT.md 為單一完整 H21 接手提示詞。
- 重寫 docs/NEON_EDEN_PROGRESS.md，將 source、CI、畫面、真機和線上收入分開。
- 更新 docs/NEON_EDEN_SCREENSHOT_LOG.md，修正原型已存在但截圖未取得的狀態。
- 在 docs/CHATGPT_HANDOVER.md 追加 H21，並保留 H20 以前歷史。
- 在 docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md 加入 H21 權威覆蓋段。
- 更新 README 首頁入口，連到最新提示詞、交接、進度和證據。
- 本階段沒有新增 gameplay source、APK 或真機測試；這次是交接核對／文件一致性工作，不可宣稱增加了新遊戲功能。

## 下一階段

1. 重新查詢 branch HEAD 和 latest workflow，確認 H21 commit。
2. 建立 emulator instrumentation screenshot capture，先取得真實原型 PNG。
3. 確認 Canvas 現有方案能否支撐最終 2D 視覺，完成 renderer 選型記錄。
4. 沿用現有模組，補完整 G1 任務、NPC、正式物品、敵人 AI／Boss 和存檔。
5. 跑測試和 Full Native APK CI；將真機驗收分開列示。


## Repository 隱私狀態

H21 查核時 GitHub repository visibility 為 Public。沒有更改 visibility；未取得使用者明確授權，不可自行改成 Private。公開 repo 不得包含私鑰、助記詞、API token、release keystore 或未驗證錢包收款字串。
