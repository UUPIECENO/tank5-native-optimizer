# 工程階段紀錄 — 2026-12-20：CRED 僅遊戲內取得與商店／診所支線 APK 驗證

## 使用者澄清
使用者明確表示：六城轉蛋、裝備強化所用的是遊戲幣，不是付費項目。

## 商業與經濟硬規則
- CRED 只由遊戲內任務、探索、活動、商隊與其他玩法取得。
- 不出售 CRED、抽數、抽券、強化次數或保護符。
- 不接受台幣、信用卡、Google Play Billing、ICP、其他加密貨幣、第三方代充或任何間接付費購買 CRED／抽數。
- CRED 不可兌換 ICP／現金、不上鏈、不橋接成有價資產。
- 城主只取得玩家已消耗 CRED 的遊戲內重新分配，不增加貨幣供給；這不是開發者收入。
- 開發者 ICP 收益仍是 X 推廣後玩家自願直接轉帳到開發者自有錢包，與 CRED 和所有遊戲權益完全分離。
- 六城轉蛋只出外觀；強化材料也只能透過遊戲內取得。

## 源碼盤點更新
最新相關 code commit：
- e4be15319f1fb57324ef553c017efd9380914de2 — 商人有限庫存、CRED 貨幣、醫療包／彈藥／轉運票和診所補給支線。

最新 Canvas 已包含：
- 三位 NPC：霧雀、季衡、黎醫師。
- 主線線索對話與資料終端。
- 季衡補給攤三種物品，有限庫存與 CRED 扣除。
- 黎醫師診所補給支線：玩家買藥包並交付，取得 55 CRED。
- 急救包使用、彈藥消耗、轉運票和原型敵人。
- SharedPreferences 保存任務、CRED、物品數量和庫存。
- 這些仍是 G1 原型，不是完整行商師職業或正式物品資料庫。

## Run #30 完整原生 APK 證據
- URL：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048
- Run ID：50600319048，Job ID：156133624825，完整成功。
- Source commit：e4be15319f1fb57324ef553c017efd9380914de2
- Artifact ID：17355757397，name TANK5-Native-Optimizer-Full-APK。
- ZIP 大小：118,999,783 bytes；ZIP SHA-256：53ac425d8b3fb3288e5a66670b59d2c173255e75dcb6eef69cf8be39c3a1051e。
- APK 大小：142,093,874 bytes；APK SHA-256：ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da。
- Package dev.nxnative.android.tank5，versionCode 100200，versionName 0.1.2，arm64-v8a。
- CI 已通過真實 Prepare engine、APK 內容檢查、zipalign 16KB、apksigner、16 個 ARM64 ELF PT_LOAD 0x4000。
- Debug APK，未做 TANK5 真機驗收，沒有真實遊戲截圖。

## 文件更新
- CRED-only 不付費規則已在六城轉蛋規格、六城經濟、Gameplay Systems、Progress、Master Prompt、Next Chat Prompt、UI Spec 和 gacha clarification worklog 中明確。
- 需更新 Engineering Audit、README、Progress、Next Chat Prompt、Handover H19、Screenshot Log，並修正舊記錄中的 two-NPC／no-shop／run159 pending 狀態。

## 下一階段
1. 讓使用者在 TANK5 試裝 run #30 Debug APK；簽章衝突先保護既有資料，不要求盲目卸載。
2. 加 instrumented screenshot tests 和 Actions PNG artifact。
3. 完成主線任務目標、正式 inventory item model、室內／地圖／碰撞。
4. 加真正敵人 AI 和 Boss。
5. 後續做六城 CRED-only 外觀轉蛋、衣櫃與強化原型；保護道具與抽數永不付費。
