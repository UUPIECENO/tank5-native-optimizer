# NEON EDEN G1 原生原型工程盤點

> 查核日期：2026-12-20  
> Repository：UUPIECENO/tank5-native-optimizer  
> Branch：tank5/9400e-g720mc12-foundation  
> **本次已驗證 source commit：e4be15319f1fb57324ef553c017efd9380914de2**  
> 狀態：已有原生可操作原型，完整 RPG 垂直切片仍未完成。程式碼盤點、CI 建置和 TANK5 真機驗收必須分開。

## 1. 核心結論

G1-a 已不只是單純走路畫面。現有 Android 原型已包含：

- TANK5 首頁的 NEON EDEN 入口。
- 獨立 NeonEdenActivity，不重用 Switch GameActivity。
- NeonEdenCanvas 雨港下層 2D Canvas 場景，手動移動、鏡頭、簡化阻擋和 HUD。
- 三位固定 NPC：霧雀（主線情報）、季衡（補給商人）、黎醫師（診所支線）。
- 可互動資料終端，推進主線線索。
- 季衡的有限庫存補給攤：醫療包、彈藥包、街區轉運票，使用 CRED 購買。
- 黎醫師的「診所補給」支線：玩家從季衡購買醫療包後交給黎醫師，獲得 55 CRED 報酬。
- 簡易巡邏機械、玩家攻擊、彈藥消耗、急救包使用。
- 本機 SharedPreferences 保存玩家位置、任務、CRED、物資與商店存量。

以上是 source 已存在的功能；不是全部都已經過 TANK5 真機驗收。Canvas 圖像仍為程式繪製的佔位美術，並非最終畫面品質。

## 2. 程式入口與模組

| 檔案 | 已存在功能 | 邊界 |
|---|---|---|
| android/app/src/main/java/dev/nxnative/android/MainActivity.java | TANK5 Home 顯示「進入 NEON EDEN」入口 | 入口不等於完整遊戲 |
| android/app/src/main/AndroidManifest.xml | 註冊獨立 NeonEdenActivity、橫向、exported=false | 仍需 UI／裝置測試 |
| NeonEdenActivity.java | 獨立全螢幕 Activity、keep-screen-on、pause/resume/dispose | 不替代 Switch GameActivity |
| NeonEdenCanvas.java | Canvas 渲染、角色移動、三 NPC、終端、商店、診所支線、簡易戰鬥、CRED、HUD、存檔 | 簡易原型，不是完整引擎 |

主要 source commit：
- 482167e4447f7f7012e8cb856584b1230cf30f65 — 新增獨立 Android Activity 入口。
- a516493ecc52c6536b90bfb28a3b04753fd8da58 — Activity 恢復螢幕常亮。
- 9dd5fd112ec28f2269d21bf7a2355bd01e83a0d0 — 第一版 Rainport Canvas。
- f2eb0f9a9046a3e003038906b16cf8efbae30917 — 多點觸控座標修正。
- e4be15319f1fb57324ef553c017efd9380914de2 — 加入商人商店、CRED 經濟、診所補給支線。

## 3. 目前玩家可以做什麼

### 3.1 手動探索與控制
- 雨港下層目前以 4200 × 1800 的虛擬世界尺寸繪製。
- 左下觸控搖桿控制角色；鏡頭跟隨玩家。
- 支援 D-pad／WASD、方向鍵、手把搖桿軸。
- A／Enter 互動；B／Space 攻擊；X／Y 使用醫療包。
- 右側 UI 有互動、射擊、急救按鈕。
- 有簡單可走區域和建築阻擋，但尚非完整 tile map、導航網格或多房間場景。

### 3.2 NPC 與任務
- **霧雀：** 玩家靠近對話後推進主線「第七分鐘失蹤」；線索指向貨櫃旁資料終端。
- **季衡：** 雨港折疊補給攤；互動可打開有限庫存商店。
- **黎醫師：** 診所補給支線；先接任務，再向季衡買一份醫療包，交給黎醫師後完成支線並取得 55 CRED。
- **資料終端：** 主線階段推進至追查失訊訊號源，並給予原型階段的 80 CRED 調查報酬。

### 3.3 商人商店（已寫入原始碼）
| 商品 | 原型售價 | 原型效果 | 初始存量 |
|---|---:|---|---:|
| 急救醫療包 | 35 CRED | 回復 30 生命 | 4 |
| 脈衝彈藥包 | 25 CRED | 增加 8 發 | 6 |
| 街區轉運票 | 60 CRED | 供已探索站點交通功能使用 | 2 |

- 庫存有限；售完不會自動刷新。
- 購買會扣除 CRED，存量和物資數量寫入本機保存。
- 商店支援觸控選購，手把 A 購買／B 關閉。
- 這是早期原型商店，不是完整商人職業、跨城商隊或玩家交易市場。

### 3.4 CRED 來源和原型經濟
- 原型初始 CRED：120。
- 診所支線完成：+55 CRED。
- 主線資料終端：+80 CRED。
- 巡邏機械擊敗：+12 CRED 原型回收報酬。
- 商店購買會消耗 CRED。
- **CRED 是遊戲內貨幣，不是付費項目。** 本原型沒有 CRED 充值、ICP 兌換或付費抽數。

### 3.5 戰鬥
- 目前只有一台簡化巡邏機械。
- 玩家在攻擊距離內可射擊，需消耗彈藥。
- 敵人有簡單 health；擊敗時給 12 CRED 原型回收報酬。
- 敵人目前沒有真正追擊、尋路、攻擊、躲避、階段變化或 Boss 機制。
- 顯示的感測模組是原型掉落文字；目前沒有完整背包／唯一物件 ID／可交易資產。

### 3.6 本機存檔
SharedPreferences 保存：
- save version、玩家 X/Y。
- 主線 questStage、sideQuestStage、主線報酬旗標。
- droneHealth。
- credits、medkits、ammo、transitTickets。
- 商店醫療包／彈藥／轉運票存量。

尚不是完整角色／背包／世界狀態資料庫，也沒有跨裝置雲端同步。

## 4. 尚未實作的完整 RPG 系統

- 15–25 分鐘完整主線、多支線、多解法、對話樹和明確結局。
- NPC 日程、記憶、派系信任、城市後果。
- 真正的資料化 tile map、室內外切換、屋頂和地下探索。
- 正式角色 sprite、動畫、粒子、光照、環境音、音樂、戰鬥音效。
- 真正敵人 AI、槍械／近戰差異、掩體、潛行、駭入和機制 Boss。
- 完整背包、裝備物品模型、怪物卡、裝備鑲嵌、外觀衣櫃和裝備強化。
- 劇情職業轉職、行商師完整職業、商隊、危險區補給。
- 六城、城市 Boss、公會、三階段攻城、城主稅收。
- 六城 CRED 外觀轉蛋、公開獎池／保底、臨界強化爆裂與光膜。
- 全球玩家市場、escrow、Internet Identity、Canister、好友、公會全球同步。
- X 創作者支持頁面與收款地址核驗。
- Instrumentation screenshot tests、真實 App screenshot artifact 和 TANK5 真機驗收。

## 5. 已查證 APK CI（對應目前商店／診所支線 source）

<badge color="success">完整原生 APK CI 成功</badge>

- Workflow Run #30：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048
- Run ID：50600319048
- Source commit：e4be15319f1fb57324ef553c017efd9380914de2
- Job：156133624825，完整 job success。
- Artifact ID：17355757397
- Artifact 名稱：TANK5-Native-Optimizer-Full-APK
- Artifact ZIP：118,999,783 bytes
- Artifact ZIP SHA-256：53ac425d8b3fb3288e5a66670b59d2c173255e75dcb6eef69cf8be39c3a1051e
- APK：142,093,874 bytes
- APK SHA-256：ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da
- Package：dev.nxnative.android.tank5
- versionCode：100200
- versionName：0.1.2
- ABI：arm64-v8a。
- 驗證：真實 Android Prepare engine build success；APK 具備 libpython3.14.so、libnxpack.so、libdmsh_xlate.so、assets/pack/python.zip、tools.zip、version.txt；zipalign 16 KB 檢查成功；apksigner verify successful；16 個 ARM64 .so 的 PT_LOAD alignment 均為 0x4000。

**這是 Debug APK，不是 Play／正式 Release，也不是 TANK5 真機驗收。** CI 成功只能證明建置、封裝和靜態驗證通過，不能證明在 TANK5 上啟動、商店操作、音訊、控制器或長時間遊玩已通過。

另有較早 UI-only run #159（50599893340）成功，但該次使用 fake pack engine，已由本次完整原生 run #30 取代為較新的 APK 基線。Run #160（50600319030）已取消。

## 6. 下一階段 G1-b

1. 先提供／安裝 run #30 APK 做 TANK5 真機啟動測試；若簽章衝突，不要清除舊資料或要求使用者先卸載，先保護存檔並診斷。
2. 加 Android instrumentation／UI screenshot test，從實際 APK 擷取雨港、NPC 對話、商店、診所支線畫面；模擬器和 TANK5 真機圖片分開標。
3. 把主線第三階段完成目標真正做完，補任務紀錄／獎勵／重開還原。
4. 把簡化建築阻擋提升成資料化地圖／碰撞；增加室內入口和更完整街區。
5. 將補給物品改成正式 inventory item model，加入拾取、使用、保存和測試。
6. 做有視線／追擊／攻擊／反制的敵人 AI，再做一個真正多階段 Boss。
7. 後續接劇情職業、行商師、怪物刻印卡、裝備、六城攻城、六城 CRED 外觀轉蛋、衣櫃和強化。

## 7. 下一聊天提示

新聊天先讀本文件、docs/NEXT_CHAT_PROMPT.md、docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md、docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md。直接沿用 NeonEdenActivity／NeonEdenCanvas，不重做入口。

最新 source 已有三 NPC、有限庫存補給攤、診所補給支線、CRED 和本機小型存檔；對應的完整原生 APK run #30 success，artifact 17355757397。不要再把商店／診所支線寫成未實作。六城轉蛋、衣櫃、強化、六城攻城仍未實作。

CRED 僅由遊戲取得；不賣 CRED／抽數／抽券／強化／保護符，不接受台幣／ICP／Google Play／付費禮包或間接付費，不可兌現或上鏈。城主分成只是遊戲內 CRED 重新分配。開發者 ICP 收入與遊戲貨幣完全分離。

先讓 run #30 APK 真機驗收並做 screenshot test，然後按 G1-b 任務表繼續工程實作。每階段更新首頁、進度、主提示詞、UI spec、worklog、handover、next prompt 和 screenshot log；不得把規格當實作、CI 當真機測試或概念圖當實機截圖。


## 8. 最新經濟硬規則：CRED 不是付費項目

六城轉蛋、裝備強化、保護材料與城主津貼均只使用玩家正常遊玩取得的 CRED。不得出售 CRED／抽數／強化次數／保護符；不接受台幣、信用卡、Google Play、ICP、其他代幣、付費禮包、通行證或第三方代充；CRED 不可兌現或上鏈。城主分成是遊戲內 CRED 重新分配，不是現金／ICP。創作者 ICP 支持是 X 推廣後玩家自願直接轉到開發者錢包，完全與遊戲內權益分開。

詳細規則見 [六城轉蛋／衣櫃／臨界強化](NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md) 和 [最新交接 H20](CHATGPT_HANDOVER.md)。
