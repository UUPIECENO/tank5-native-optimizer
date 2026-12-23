# Latest verified capture set — Godot 4.8 Core CI #51205949244

- Tested source HEAD: `49d4b970d98e9fcc454af6a9b93a2a39a71dac7f`; run result: **SUCCESS**.
- Rainport Runtime: artifact [17610515897](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51205949244/artifacts/17610515897), SHA-256 `43d1a12ab4845df68e645aeb959cf7b76a915ac9f32a7933e12fbe38e88e1fbc`.
- 2D Combat Lab: artifact [17609922734](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51205949244/artifacts/17609922734), SHA-256 `21f8136b5bbf000d7daf86ebd7e11801b64361e1fa0704f69ec70994e0455715`.
- Rainport Main Street: artifact [17609818094](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51205949244/artifacts/17609818094), SHA-256 `f314fd430fb7ee517201ecdc4218d88f480ee67fe4b8183dbf4fe84f5a5b973a`.
- Core Smoke Test and full `rules_property_test.gd` passed, including `PROPERTY_ECONOMY_SAFETY_LIMITS_PASS`, save validation, all fishing rolls, endings, economy boundaries and O(1) clock tests.
- These are Godot headless/Vulkan CI captures. They are not TANK5 Android device screenshots or user visual acceptance.

---

# 2026-12-23｜Executable gameplay/save contracts + latest Godot capture

- Isolated branch: `audit/agent-context-contract-2026-12-23`; no merge to the TANK5 development branch.
- Godot 4.8 CI [#51201119391](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51201119391): **SUCCESS** at tested HEAD `69d87927f3b7c0460b0df63b1c4d4c9400d7007a`.
- New deterministic tests include evidence/ending logic, 100 fishing rolls, crafting and shop boundaries, save migration/validation, and constant-time clock rollover including a 1,000,000,000,000-minute jump.
- Rainport Runtime Artifact [#17608256375](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51201119391/artifacts/17608256375), SHA-256 `1a8130598aece25eae36e9c336c0c961a861b560921e13ea28a89ee4f2bf3c16`.
- 2D Combat Artifact [#17607383983](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51201119391/artifacts/17607383983), SHA-256 `2482da6da007a80579b72672353f2699408afd22d74bcaddcd67939a98882163`.
- Rainport Main Street Artifact [#17607941316](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51201119391/artifacts/17607941316), SHA-256 `97240e4acbe71d874f3380c8b9f8e71580e08e29a4e0a09fea6fc2be30d0d300`.
- These are CI Godot Vulkan captures, not TANK5 Android device screenshots. User visual acceptance and Android device performance remain pending.

---

# H43.3｜CC0 素材目錄建立後的 Godot CI 重驗（2026-12-21）

- CI #147 / Run 50685351812：SUCCESS；觸發 source commit `2620c531af5efd8fe82f876b116c352bc4549e4e`（新增素材目錄／文件，沒有場景程式改動）。
- Import、Smoke Test、正式 Rainport、Combat、Rainport Main Street Vulkan captures 與三份 artifact upload 全部成功。
- Main Street artifact #17389389925：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50685351812/artifacts/17389389925
- 本輪沒有外部 PNG 素材，因此截圖仍是 H43.2 程序幾何版本；不能當作 CC0 素材替換驗收。
- 最新交接文件在本次後續 docs commit 中更新；開工前必須重新查 branch HEAD。

---

# H43.2｜雨港主街三面體、動態光照與雨夜效果升級（2026-12-20）

**Godot Core CI #137：SUCCESS**

- Workflow：[#137 / 50643723373](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50643723373)
- 已驗證遊戲 source commit：`ae27d8956cf5b123b43330dc3b535d8b96f612bb`
- Repo branch：`tank5/9400e-g720mc12-foundation`
- Godot 4.8 Mobile Renderer + Vulkan + HDR 2D。
- Import／GDScript parse、Smoke Test、正式 Rainport runtime capture、等角戰鬥 runtime capture、獨立 Rainport 主街 runtime capture 與全部 artifact upload 均成功。
- 主街 artifact [#17372963432](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50643723373/artifacts/17372963432)；ZIP SHA-256：`109124f17a58693a12ac9a6d5721b0543e9bd1b2a2afd4d5a619faea6632a3e2`。

## 本輪四項視覺改造

1. **三面等角建築**：背景樓群與前景店面明確分成頂面 `#2B364E`、主受光牆面 `#1E2638`、背光面 `#111622`；屋頂邊、轉角與主要垂直稜線以 `#4A608A` 1px rim line 勾邊。
2. **真實 2D 光照**：程式生成中心亮、邊緣透明的 radial light texture，使用 PointLight2D；新增 `CanvasModulate #3A4666` 深藍夜間環境底光、熱湯攤琥珀暖光、修理舖／診所／資料終端冷青光、洋紅招牌光與寬範圍冷色環境補光。WorldEnvironment glow 保留並加強。
3. **角色接地與動態配件**：三名角色均有腳底接觸陰影；主角與 Kai 有四段相連的青／洋紅飄帶，依時間正弦波飄動。角色矩陣與 24×48 logical 尺寸未改。
4. **雨夜層次**：三層 GPU 雨絲改用程式生成斜向 streak texture，提升可見度；另有 54 條動態前景雨絲、12 組擴張淡出的地面雨滴圈；水窪倒影強度提高，加入正弦波紋。

## 真實 Godot Vulkan 截圖

- 主街 1280×720 PNG：`rainport-street-lab.png`；SHA-256：`c29476e2ac7778d96d41cac158893f8cdb1e456e46a103b765b263a3f72475cb`。
- 主街 2560×1440 2× nearest preview：`rainport-street-lab-2x.png`；SHA-256：`3732d6413cbb4ffed3b24c684c7a15d19da37c3a2f21faceb4a59207a6b65434`。
- Artifact ZIP：[下載主街截圖 ZIP](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50643723373/artifacts/17372963432)。
- 截圖已從本次 CI artifact 下載、解壓，並實際打開檢查；不是概念示意圖。

## 驗收界線與後續

- 本輪視覺改善已通過技術與真實 Vulkan runtime 驗證；使用者最終美術接受仍待確認。
- 畫面仍屬程序美術原型；角色仍需更細緻的專屬姿勢／動畫，環境也能再增加故事敘事與互動物件。
- TANK5 Android 實機 FPS／1% low／功耗／溫度尚未在本輪測量；不得把 Godot CI 的 Vulkan 成功當成 Android 60 FPS 證明。
- 正式主場景 `res://scenes/rainport_world.tscn` 未被替換；Android 原生 TANK5 專案未被 Godot 取代。
- 下一 GPT 必須先查最新 branch HEAD、最近 Actions run 與實際截圖，再開始新工作；本節 commit 也可能被後續工作更新。

# H43.1｜雨港主街第二輪美術修整、24×48 角色與極簡戰鬥場（2026-12-20）

**Godot CI #133：SUCCESS**

- CI run：[#133 / 50641551248](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50641551248)
- 驗證 source commit：`f94cf392550234d3a51d37150099875436ea1bd5`
- Repo branch：`tank5/9400e-g720mc12-foundation`
- Godot 4.8 Mobile Renderer + Vulkan + HDR 2D；Import、Smoke Test、正式 Rainport runtime、Combat runtime、獨立主街 runtime、三份 artifact 上傳全部成功。

## 人類可讀的完成內容

1. **人物比例修正**：角色邏輯矩陣為 24×48，來源貼圖 48×96；正式 Rainport 的繪製框也改成真正 24×48，不再把角色塞進舊 26×38 框。主角有長腿、分叉風衣、肩甲、機械前臂和靴子；敵人為人形機械裝甲，不是圓形史萊姆。
2. **極簡 HUD**：戰鬥場移除左上大面板、右上戰況卡與底部按鍵列；只保留左上 HP／能量細光條，以及敵人名稱、血量與 BREAK 細條。正式 Rainport 使用獨立原生解析度 CanvasLayer 顯示細 HP 條與必要互動文字。
3. **雨港街景重作**：主街獨立場景有港區樓群、修理舖、熱湯攤、診所、資料終端、玩家、兩位 NPC、貨箱、販賣機、路柱、垃圾桶、電力箱和路燈。熱湯攤新增可辨識的「余姨熱湯」招牌、遮雨棚、燈籠、湯鍋、碗、調味罐及座椅。
4. **建築細節**：加入捲簾門、立面窗格、外露管線、冷氣室外機、直式霓虹像素筆畫、屋頂天線與航空警示燈。診所大面積紫色面已改成暗鐵灰／瀝青色，紫色只保留少量識別點。
5. **雨夜氣氛與效能**：FastNoiseLite 水窪遮罩、波動倒影 shader、三層 GPUParticles2D 雨、熱湯蒸氣、PointLight2D、WorldEnvironment Glow；固定建築與道路在載入時烘焙成 RGBAH ImageTexture 快取，動態角色／雨／反射繼續更新。
6. **戰鬥場景**：移除競技場發光邊界和長斜向路緣，只留局部排水細節；屋頂和建築切面降為低對比冷鐵灰，保留敵人攻擊預告及等角走位。
7. **字體清晰度**：Godot 專案使用 `canvas_items` stretch；HUD 位於獨立高解析度 CanvasLayer，不跟著 640×360 世界畫面一起放大模糊。

## 最新實際畫面（Godot runtime，不是企劃示意圖）

| 畫面 | 原圖 | 2× 預覽 |
|---|---|---|
| 雨港主街 | 1280×720 | 2560×1440 |
| 等角戰鬥 | 1280×720 | 2560×1440 |
| 正式 Rainport | 1280×720 | 2560×1440 |

- 主街 Artifact #17372511431：[下載真實主街截圖 ZIP](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50641551248/artifacts/17372511431)；ZIP SHA-256：`cd28984dc466cd3d1cff38d58a55ddd21d58c1d213b539032012cf3fee12d5eb`。
- 戰鬥 Artifact #17371864431：[下載真實戰鬥截圖 ZIP](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50641551248/artifacts/17371864431)；ZIP SHA-256：`650ed519cbac08592a53d966ac19ae146a12e6314348eb3978ea94954d7505c3`。
- 正式 Rainport Artifact #17372606005：[下載正式雨港截圖 ZIP](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50641551248/artifacts/17372606005)；ZIP SHA-256：`33739ef4d76534bf9732014bca4651b80595fb5c93d075b3d072f8330eadb9c9`。

### PNG SHA-256（已實際檢查尺寸與檔案）
| 場景 | PNG | SHA-256 |
|---|---|---|
| 主街 1280×720 | `rainport-street-lab.png` | `1c19e9079bd9fbb67108005043243949b09663944f7ec1689effa2cb2bbbd12f` |
| 主街 2560×1440 | `rainport-street-lab-2x.png` | `7dca1c5d8899fe96452170f71828e92379fef995d5b9c0f51dea21963ab03a44` |
| 戰鬥 1280×720 | `2d-isometric-combat.png` | `7ce83ceae03c6075c5f3e50af01e027d9224b4dd511853d020969f486ca578e1` |
| 戰鬥 2560×1440 | `2d-isometric-combat-2x.png` | `83c0e235abc03b4f550b7d147d41e3b55d0dcf817d818d52a80d80e83c0a1669` |
| Rainport 1280×720 | `rainport-world.png` | `da316aa6945e168f707e056931f6e716d7cfb62439a697e1a4da39c44a76f5c1` |
| Rainport 2560×1440 | `rainport-world-2x.png` | `ae912a7ac69fd9332eded1d8e1de36b04a638a12c94a0f9e9036a6a74d274c37` |

## 尚未通過的美術／產品驗收（不可宣稱完成）

- 這是可執行的程序美術原型，並非最終商業美術。主街診所的等角側面仍可更細緻，街道空間需要更多環境敘事和可互動場景。
- 角色目前有基本方向翻面與步行影格；仍欠完整四／八方向專屬原畫、idle／run／attack／dodge／hit／fall 動畫和武器專屬動作。
- 戰鬥背景仍需更豐富但低干擾的立面、可互動場景物件、Boss 場地機關、武器／晶片／掉落與數值平衡。
- 正式 Rainport 的舊場景也還有大量舊色碼 draw 指令，需逐區完成 Palette Lock audit。
- Android TANK5 實機 60 FPS 尚未量測；Godot CI Vulkan 成功不能當成 Android 實機效能證明。
- 使用者尚未正式接受最終美術。

## 下一輪工作排序

1. 先查最新 branch HEAD 和 Godot CI，不要假設本節仍是最新版本。
2. 對正式 Rainport 全部 draw 顏色做 Palette Lock audit，將舊色碼逐步映射成八色盤。
3. 進一步細化診所／修理舖側牆、屋簷、排水、積水反射和街道可互動道具。
4. 補角色四／八方向動畫、近戰／槍械／武器技能動畫和敵人受擊狀態。
5. 將戰鬥拆成 PlayerCombat、EnemyAI、Weapon、Skill、CombatEffects、BossPattern，並增加真實玩法測試。
6. 用 TANK5 Android 實機量測 FPS、1% low、CPU/GPU frame time、記憶體與連續運行負載；未實測不寫「60 FPS 已達成」。

# H42.9｜Rainport 真正 24×48 尺寸、店面立面與戰鬥路緣精修（2026-12-20）

**Godot CI #130 / Run 50640869024：SUCCESS**

- 最新 source commit：dc399e869cbe5ff56454a0530c36da7cd2d63a7e
- GitHub Actions：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640869024
- #129 因後續 push 被取消，#130 才是最新完整通過版本。
- Godot 4.8 Mobile/Vulkan Import、Smoke Test、正式 Rainport、等角戰鬥、主街 runtime capture 與三份 artifact upload 全部成功。

## H42.9 新增修正
- 正式 Rainport 的角色從舊 26×38 繪製框更正為真正 24×48 logical draw rect；來源貼圖為 48×96，角色沒有再被壓扁。
- 戰鬥場景縮小路緣／移除大型競技場框線，改為較自然的路緣、排水溝與中斷式磨損路面標記。
- 主街修理店／診所立面增加水平建築分帶、鉚釘、兩側嵌入式玻璃窗、捲簾門門檻與警示邊，冷氣外機與管線細節保留。
- 最新三份 PNG 已實際打開檢視；角色比例與場景結構可見。

## 最新 Artifact
- 主街 #17372435544：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640869024/artifacts/17372435544  
  ZIP SHA-256：2fae7e952a57fd3a88becd246d4abfc4bb5eb2a02f3d21b59945207b59753dc0
- 戰鬥 #17372400882：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640869024/artifacts/17372400882  
  ZIP SHA-256：e5cb1b1a99458880d89d653a139c1277bb717c5735e53f99b87be5941461d931
- 正式 Rainport #17372311396：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640869024/artifacts/17372311396  
  ZIP SHA-256：ce495e5a0b579be4e61f60114ce94e46c4ec3d8025af0cc53b16c02711cece9e
- 三組均包含 1280×720 原圖與 2560×1440 2×預覽。

## 最新 PNG SHA-256

| 場景 | 原始 1280×720 | 2× 2560×1440 |
|---|---|---|
| 主街 | 07ec12aee0b39e0904f97aa0d5ef5e742ae37c779101f86a661c35cd233a99fe | 9ab3fa2521aac51d941ab068e1c2460a57db7e2814b04351632a1c79874ccfb1 |
| 戰鬥 | d1f3819428906c08c64356df8418d6cb99169731bbbd66f8658f7632767cec99 | 2a96339a672d6f24a506ef7004c05192cf284d80199f0915d31d65e6b35eebbb |
| 正式 Rainport | 6d8b5018deafdccfba18b8481da99e1bfef2923d933c10bea251aeaf78660182 | 6d4157682604fc531e08b442c2132642c72b056561fd5bb2ff10739b1a7de419 |

**驗收界線：** #130 技術／runtime 驗證成功，最新畫面已檢視；使用者最終美術接受仍待確認。Android 實機 60 FPS 尚未量測。

---

# H42.8｜Mobile/HDR2D 真實執行截圖（CI #125）

- CI Run #125 / 50640170514：SUCCESS。
- Source commit：91b52165321ba75dbbc8221725650ef2ab4d2b07。
- 主街 artifact #17371104609；ZIP SHA-256：9e2e5e569414f414cceb3895698714e33a9d409545b434da004e74e51805d856。
- 戰鬥 artifact #17371293846；ZIP SHA-256：9f99065101e59f2bf7df93b48c23ed8795066ac7462e2c9d61e51f7d7722c469。
- 正式 Rainport artifact #17371244890；ZIP SHA-256：1abf332895f3f2675f98e3807f8f75fdcfba9beec57cc452f6def4a6a92069dd。
- Artifact links:
  * 主街：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640170514/artifacts/17371104609
  * 戰鬥：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640170514/artifacts/17371293846
  * Rainport：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640170514/artifacts/17371244890
- 三份皆包含 1280×720 原圖及 2560×1440 nearest 預覽。
- 主街 runtime log：RAINPORT_STATIC_BACKGROUND_CACHE_OK；RAINPORT_STREET_SCREENSHOT_OK: 1280 x 720；RAINPORT_STREET_PREVIEW_OK: 2560 x 1440。

## 下載後實際 PNG SHA-256

| 場景 | 1280×720 原圖 | 2560×1440 2×預覽 |
|---|---|---|
| 主街 | cb9fc5e25001d2670e530788edd58449d98c7ed3a179f9da4a95dea94d47e700 | a2ffff9d573c3f228847db4849fe37a157144d806fae8c530e8e3606c9ee3af5 |
| 戰鬥 | ebd68ec9bd39a7df78e448f36e8e883c9ff98a06e50e9d10ad8e5b6dcfedb035 | a67ead8d9eb2d141d66d3e473db35685b87251123f6ced4437813f4e136775bc |
| Rainport | 84e9ab53a7981effd4edd7f55e7aa7dc65bff2f7a72f736937dadc27273577be | 28800dee425ddcaf68d13693619a9e7a5cfdc6a639a96239b4d2c68d45b161b2 |

**驗收界線：** Godot Mobile/Vulkan runtime、CanvasLayer HUD、主街 HDR bake 和截圖皆通過；使用者最終美術驗收及 Android 實機 60 FPS 尚未完成。

---

# H42.4 驗證完成｜24×48 角色、Palette Lock 與戰鬥修正（2026-12-20）

**Godot CI #79：SUCCESS**

- CI run：[`50635445182`](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50635445182)
- 驗證的程式 commit：`b8775f7683522510d72c2160b11487b1a17643be`
- 戰鬥畫面 artifact：[`17369758097`（原圖＋2×預覽）](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50635445182/artifacts/17369758097)
- PNG 尺寸：640×360；2× nearest 預覽：1280×720。
- 原圖 SHA-256：`e33ad327b8115df70f2c862d35ac61951be5a0fb831e9a12b73efc4e37b28f82`
- 2× PNG SHA-256：`c15f35cd24df0f56cd293796deff683fe0b51167d54e5a04b91763092cb1683a`
- Artifact ZIP SHA-256：`00c1c24a4371a9d892ade72a1268eefe7d1d7bd86f21cd755a6f9c069335f4de`

CI 所有步驟均成功：Godot 4.8 import、核心 smoke tests、Rainport runtime 截圖、純 2D 戰鬥 runtime 截圖及兩份 artifact 上傳。已實際打開 1280×720 戰鬥圖；人物比例變高、角色與敵人使用鎖定色盤，戰場與 HUD 可辨識。這仍是開發原型，尚未達成最終美術驗收。

**注意：** 此次 CI 驗證的程式 commit 是 `b8775f7...`；後續 README／交接文件更新不改變這份程式驗證結果。後續任何程式修改都必須重新跑 CI。

---

## H42.4｜新調色盤與 24×48 角色更新（CI #79 已通過）
- HEAD：`b8775f7683522510d72c2160b11487b1a17643be`。
- 新增：24×48 人物矩陣、八色 Palette Lock、戰鬥邏輯修正、強制 smoke test。
- CI #79 / `50635445182` success；artifact #17369758097，640×360 原圖＋1280×720 預覽。原圖 SHA-256 `e33ad327b8115df70f2c862d35ac61951be5a0fb831e9a12b73efc4e37b28f82`；2× SHA-256 `c15f35cd24df0f56cd293796deff683fe0b51167d54e5a04b91763092cb1683a`；ZIP SHA-256 `00c1c24a4371a9d892ade72a1268eefe7d1d7bd86f21cd755a6f9c069335f4de`。
- 不得使用舊 H42.3 PNG 冒充 H42.4 新畫面。

## H42.3｜最新可實際查看的純 2D 偽 3D 戰鬥截圖
- Godot CI #70 / run `50634981683`：success。
- Artifact #`17369925782`：[下載真實 Godot PNG（640×360 + 1280×720）](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50634981683/artifacts/17369925782)。
- Artifact ZIP SHA-256：`5bb7ee64d302c9a19b9b530f01271f92dd74e75a8432e69bf21177db40d0e428`。
- Source commit：`1cd0ab2d738d49bfc67e415dbc291919aeedb057`。
- 已打開 1280×720 圖檢查：等角場地、玩家、兩種敵人、HUD、攻擊預告均可見；原型可辨識但仍需更高密度場景、人物動作和使用者最終驗收。

---

## H42.3｜最新純 2D 偽 3D 戰鬥截圖（CI #69）

- CI run #69 / `50634746543`：success。  
  https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50634746543
- Artifact #`17369468160`：`NEON-EDEN-2D-Pseudo3D-Combat-Lab`。  
  https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50634746543/artifacts/17369468160
- 輸出檔：`2d-isometric-combat.png`（640×360），`2d-isometric-combat-2x.png`（1280×720）。
- 原圖 SHA-256：`61c4a75f5be6a6220548517ca6d42b2fd3d3ef536e376245b7fda0848fa45160`。
- 2× PNG SHA-256：`ed5874fc007d159ddc035b827ea22c6afcb41b32e184e1d46038af7ac876d96e`。
- Artifact ZIP SHA-256：`ce98016c4ce06b09ac0bb7d097ee54e9932b449cbc2d4cf83442de647b9b7f61`。
- Source commit：`4192e0d1398c4ab3408b1d34984f0f682f7779af`。
- 視覺檢查：左上生命／能量／失控面板，右上戰況提示，底部操作列，中央玩家／兩種敵人與紅色攻擊預告皆可辨識，HUD 不再蓋住中央戰鬥。
- 戰鬥仍屬開發原型，尚未取得使用者最終美術驗收。
## H42.2｜純 2D 偽 3D 戰鬥畫面（2026-12-20）

- Godot Core CI #67 / run `50634444967`：success。  
  https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50634444967
- Artifact #`17368773720`：`NEON-EDEN-2D-Pseudo3D-Combat-Lab`。  
  https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50634444967/artifacts/17368773720
- 原圖 640×360；2× preview 1280×720。
- 原圖 SHA-256：`161d0a9a82eeafa5344be53982e7475a4d58ab83ec8850d13fa753c5c8fb50ed`。
- 2× PNG SHA-256：`8c9d2ead0902073387eee561f9906d1ff06a2b8650003c64d8ac6610dfcde90e`。
- 畫面具有等角菱形地磚、切面建築、三層像素堆疊人物、腳底深度排序、雨水／積水、敵人血量／破防條與紅色蓄力預告。
- HUD 已移至左上、右上及底部；中央主要戰場不再被訊息框遮擋。
- 美術狀態：可操作開發原型，使用者最終驗收待確認。不要宣稱正式商業美術完成。
- 最新 R 重置對齊更新 commit `c7d90e9645fff1cfd9902c44a1752a0226220592` 的 CI #68 待確認；確認後若產生新 artifact，應以更新版本取代本記錄的「最新」。
 
## H42.1｜純 2D 偽 3D 戰鬥截圖狀態（2026-12-20）
- 新增截圖入口：`games/neon_eden_steam/tests/capture_2d_combat_screenshot.gd`
- 預期 artifact 名稱：`NEON-EDEN-2D-Pseudo3D-Combat-Lab`
- 預期輸出：`2d-isometric-combat.png` 與 `2d-isometric-combat-2x.png`
- 輸出真實 PNG 後再填 CI run、artifact ID、尺寸、SHA-256；未產生前不可編造數據。
- 畫面驗收點：純 2D、等角地磚、角色立體堆疊、前後遮擋、敵人紅色攻擊預告、HUD 清楚、繁體字可讀、角色和敵人尺寸足夠。


---

## H41.1｜美術重做版真實遊戲畫面（2026-12-20）

- 使用者退回 H40.2 畫面後，H41 已重做人物與店面；本次截圖是真實 Godot 4.8 runtime，不是概念稿。
- Godot Core CI #22 / `50630934200` success；[run](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50630934200)。
- Source commit：`e77d5ff9a21571d21c759dfa207969108bae3d9b`。
- Artifact：[H41 Rainport screenshot #17367737480](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50630934200/artifacts/17367737480)。
- 原始 PNG：320×180；SHA-256 `5ac8bc39aa5022b1ea4ee2652de9b91fa990d34c907fa331455a2b890cdf963e`。
- Artifact ZIP digest：`8c2e76d852b4b9597d00bfa824a0bff9a60f6dd20b54af1c34349d7a752aa3f1`。
- 檢查畫面可見角色尺寸與服裝輪廓提升、中央夜市雨棚／招牌／貨架更完整、診所窗框和側牆、維修舖立面和道路材質；UI 大橫條移除。
- **結論不是最終 pass：** 此版本比 H40.2 明顯改善，但仍是原型；角色四／八方向、細節層次、建築獨特識別、更多環境敘事與可探索空間仍待完成，使用者最終接受未知。
- H41.2 起，擷取 workflow 同時保存原始 PNG 和 4× nearest-neighbor PNG；雙圖輸出尚待下一輪 CI 確認。
- 不使用 ImageGen。

---


## H41｜美術驗收退回與新版畫面待驗（2026-12-20）

- 使用者已判定 H40.2 畫面「美術不行」；正式記為視覺驗收不合格，不再當作可接受美術成果展示。
- H41 新增 26×38 角色圖集、四格走路姿態、Texture2D 堆疊渲染、店面側牆透視與細節材質、精簡 HUD。
- H41 首次 Godot CI #20 因 rainport_world.gd 迴圈縮排／作用域錯誤失敗；已修正。
- Godot Core CI #22 / 50630934200：解析與 smoke tests success；runtime 截圖步驟執行中，尚待新 artifact。
- 新截圖取得後須記錄 artifact、commit、尺寸、SHA-256，並由人眼檢查；測試成功不代表美術 pass。
- 不使用 ImageGen，不消耗生圖額度。

---


## H40.2｜Godot 真實執行畫面 PNG（2026-12-20）

- Godot Core CI #16：`50629777868` success；[查看執行記錄](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50629777868)。
- Git commit：`43541dd2393f80eaf770f892695750a5c1071e51`。
- Artifact：[`NEON-EDEN-Rainport-Runtime-Screenshot` #17368105294](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50629777868/artifacts/17368105294)，有效期限 2027-01-19。
- PNG 尺寸：320×180（Godot 專案邏輯畫布）；SHA-256：`38de0d3c5c48397f2edfc5129491f44152b77ae48df476e4f7fc49ca13a661d7`。
- ZIP digest：`c32b0f6ab4b84110be47664e5a14c170c5cda870bf594ed07a259d44108f9db8`。
- 真正由 Godot 4.8 啟動雨港場景、Xvfb + OpenGL 擷取；不是設計圖／概念圖。
- 第一輪截圖發現繁體中文字型缺字；H40.2 改用 SystemFont 字型候選並在 CI 安裝 `fonts-noto-cjk`，本張可正常顯示繁體中文字。
- **美術驗收狀態：技術展示通過，最終美術不通過／未驗收。** 角色仍是 16×16 雙影格、方向原畫不足；建築和地面細節、室內、完整可探索空間仍待升級。

---


## H40.1 程序美術技術狀態（2026-12-20）

- 雨港原始碼已接入程序 Dual-Grid、Sprite Stacking、normal-map CanvasTexture、PointLight2D 和 Y-sort。
- **本輪沒有真實 Godot runtime screenshot。** 程序 atlas／normal textures 是執行時資源，不是遊戲畫面 PNG。
- 待取得 Godot 4.8 實際視窗截圖後再記錄 commit SHA、視窗解析度、測試步驟和 PNG SHA-256。
- 不得以參考圖、概念圖、程式碼或獨立繪圖代替 runtime screenshot。

---


# H39 畫面證據與程式化預覽（2026-12-20）

- **對話預覽（非遊戲執行截圖）：** 本輪使用 Python 程式在 320×180 邏輯畫布上繪製像素風雨港街景，再放大為 1280×720；包含修理舖、余姨夜市、診所、貨櫃、路面反光、雨勢與像素人物。這證明不使用生圖額度也能做出程式化畫面，但該 PNG 尚未存入 repo，也不是 Godot runtime 證據。
- **Godot Core CI #2 / `50627338915`：** 雖然 workflow 狀態為 success，完整 job log 有 `Identifier not found: GameState`，不算有效場景通過；已新增修正與 fail-fast 測試，待新 CI。
- **Godot 新場景：** `games/neon_eden_steam/scenes/rainport_world.tscn` 和 `scripts/rainport_world.gd` 已新增；待本次提交 CI 和實際運行截圖驗收。
- **初始 Godot CI #1：** `50626518629` success；它在新場景建立前執行，不可拿來證明新場景實際顯示成功。
- **仍缺：** Godot 執行視窗完整截圖／錄影、走過全地圖、完整兩結局走關、Steam 控制器、Steam Deck、TANK5 真機／手把。

---

# H38.2 新增決策｜AI 會主動學習、提問，並與主人一起成長（2026-12-20）

**給人類看的進度：** 這個 AI 夥伴將像一起成長的學習搭檔。它會累積經驗、了解主人已確認的偏好、主動發現未知、提出有價值的問題、研究授權資料、在安全環境練習技能，並用下一次任務證明是否進步。它也會幫主人學新知，保留雙方共同學習的進度。這不是只有聊天記錄同步，也不是假裝 AI 已有人的意識。

- **技術可行性：** 現階段先以長期記憶、技能卡、受控研究、反思與客觀評測達成持續成長；不需要每次對話都重訓大型模型。底層模型權重若要改變，必須另做資料治理、訓練、評測與回復，不是初期方案。
- **本輪新增規格：** 自主學習文件已補上「與主人一起學習」工作台、學習成效指標、ICP 模型能力限制和研究／安全依據。完整文件：[EDEN LINK 自主學習與共同成長引擎](docs/EDEN_LINK_AUTONOMOUS_LEARNING.md)。
- **目前完成狀態：** 產品與技術規格完成；自主學習引擎本身仍未進入可使用的 App 功能。現在沒有已完成的 AI 角色自我學習、主動提問或跨裝置實際同步服務。
- **安全規則：** 可以主動研究及提出建議，但新技能須在沙盒測試、評估和版本化後才啟用；不能自行修改安全政策或擴大手機／電腦權限。高風險操作仍要逐次確認，主人可暫停、撤銷和刪除。
- **ICP 的分工：** ICP／EDEN LINK 優先負責角色身份、裝置配對／撤銷、權限版本及用戶端加密後的記憶同步；AI 推理可選本機或外部模型。ICP 官方 LLM Canister 目前文件列出 Llama 3.1 8B、輸出上限 1000 tokens，免費僅限 initial rollout，不能假設免費永久或能取代高階模型。
- **最近程式驗證：** Full Native #117 / `50622441910` success；Android validation #568 / `50622675249` success。這是 H37 生活技能首頁／選單導航版本的建置驗證，不代表 H38.2 AI 功能已實作。
- **仍然未通過的項目：** H36.2 實際安裝畫面已被使用者判定美術／內容不合格；目前沒有 Emulator 完整走關證據，也沒有 TANK5 真機／手把驗收。不可用 CI success 冒充遊戲品質通過。
- **下一步順序：** 先完成真正符合參考圖的純 2D 像素美術與可玩的雨港首章；再做遊戲內夥伴培養；接著做本機五類記憶＋主動提問 MVP；然後做沙盒技能學習／測試；最後才接 EDEN LINK Canister、Android／Windows 端點和跨裝置同步。
- **完整 GPT 接手入口：** [GPT_START_HERE.md](docs/GPT_START_HERE.md)。新聊天必須讀取該檔及自主學習規格，不得要求使用者編輯程式或重述已知決策。

---

# H38.1 GPT 交接與最新驗證狀態（2026-12-20）

- **下一位 GPT 必讀：** `docs/GPT_START_HERE.md`，內容包含產品定位、使用者限制、文件閱讀順序、當前真實狀態、技術／品質界線、優先順序與每次聊天結束必做的 GitHub 交接清單。
- **自主學習：** 完整規格 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md` 已建立；AI 主動提問、五類記憶、受控研究、技能卡、反思評估、跨裝置連續成長尚未實作。
- **Full Native #117 / ID `50622441910`：success。** 世界規則、原生 Prepare、完整 ARM64 APK、APK 內容驗證、artifact 上傳全部成功。
- **Android validation #568 / ID `50622675249`：success。** Android UI／launcher build 和 debug APK artifact upload 成功。
- **真實限制：** build success 不代表 Emulator／TANK5 真機遊玩驗收；H36.2 實機截圖已被美術／內容驗收判定不合格。當前仍是技術原型，需先重做正式 2D 角色和街區場景。
- **ICP／DFINITY：** 提案／商業計畫文件已建立，未寄出、未取得合作或資助；本 repo 尚未建立 EDEN LINK 的 dfx／Motoko Canister 子專案。
- 下方較舊 CI 快照是歷史紀錄，不能覆蓋本節狀態；工作開始時仍要查最新 Actions。

---

## H38.1 截圖狀態

本輪沒有新的 Emulator 或 TANK5 真機遊戲畫面。Full Native #117 和 Android validation #568 通過的是建置／自動驗證，不能視為畫面驗收。H36.2 使用者回傳畫面已在 H36.3 記錄為美術與內容不合格；正式 2D 美術替換前不得把該畫面用作宣傳成果。

# H37.1 新增長期核心特色｜可培養、可跨裝置移動的 AI 隨行夥伴（2026-12-20）

- **使用者新決定：** 遊戲內培養的人物，未來可以接入 AI，協助管理手機和電腦；同一位角色能跟著使用者移動到其他裝置。
- **產品定位：** NEON EDEN 仍是主遊戲。AI 隨行夥伴是生活技能與角色養成的延伸，不是把遊戲變成工具 App，也不是單純加一個聊天視窗。
- **角色連續性：** 可培養人物有穩定 Companion ID、外觀、名字、性格、遊戲內專長、關係與使用者允許同步的記憶；換手機／電腦後仍是同一位夥伴，任務能在裝置間接續。
- **培養方式：** 透過同行、任務、對話、生活技能、信任與專長訓練，逐步解鎖規劃、檔案整理、資料搜尋、文書、技術診斷等角色專長。
- **跨裝置架構：** 之後分別提供 Android／Windows 等 Companion Endpoint；以 QR／一次性配對碼連結，安全同步角色身份、任務狀態和允許保存的記憶。Windows 端點只服務 AI 夥伴，不代表把 TANK5 Switch 原生模擬工具移植至 PC。
- **現實裝置能力：** 可在使用者分別授權後協助行事曆、提醒、使用者選定檔案、文件和工作流程；不宣稱無限制控制所有手機／電腦，遵守各作業系統的正式權限。
- **安全底線：** 本機優先、最小權限、逐台裝置配對、記錄每次操作、隨時撤銷；刪檔、安裝、付款、發送外部訊息或系統設定更動等高風險動作逐次確認；不暗中錄音／監控鍵盤，不接觸密碼、PIN、2FA、助記詞或私鑰。遊戲親密度或角色指令不會自動變成裝置授權。
- **實作狀態：** 目前完成產品規格與安全架構文件，Android AI 工具操作、Windows 端點、加密跨裝置同步都尚未實作。不能把文件規格說成已可使用功能。
- **正式規格：** [AI 隨行夥伴與跨裝置角色系統](docs/NEON_EDEN_PORTABLE_AI_COMPANION.md)；[生活技能與實用工具箱](docs/NEON_EDEN_LIFE_SKILLS_AND_TOOLBOX.md)。
- **開發優先順序：** 先把遊戲美術與核心冒險／生活系統做好，再建立遊戲內可培養夥伴，接著做單一裝置的唯讀／建議 AI，最後才做手機／電腦端點和跨裝置連續體驗。

固定交接規則：每次聊天結束更新本首頁、Progress、NEXT_CHAT_PROMPT、CHATGPT_HANDOVER、Master Prompt、工作紀錄與截圖紀錄，並回讀確認。

---

## H37 程式驗證快照（2026-12-20）

- **Full Native #116 / ID `50622193324`：** `in_progress`；Checkout、cache、Java 21、.NET 10 已成功，正在安裝 Android SDK／NDK；規則測試、Android Prepare、APK 編譯及上傳尚未開始。
- **Android validation #556 / ID `50622193343`：** 已觸發，當前仍在 pending，尚無測試結果。
- **涉及的 Android 導航原始碼：** MainActivity 首頁／生活技能工具區 commit `dc9758e`，NEON EDEN 生活技能二層選單 `329504c`，短橫向螢幕選單適配 `e2bfa07`，移除未確認圖示依賴 `cf1b091`。Full Native #116 將驗證目前分支內容。
- **AI 隨行夥伴：** 本輪完成產品規格、安全邊界及跨裝置外觀呈現設計；Android／Windows AI 執行端、工具權限橋接與加密同步尚未實作。
- Full Native #116 完成前不得把新首頁或選單標示為 build success；也沒有宣稱 Emulator／TANK5 真機 UI 已驗收。

---

# H36.3 實際畫面驗收不合格｜交付名稱與品質方向修正（2026-12-20）

- **使用者已實際安裝並提供 H36.2 畫面截圖；結論：不合格。** 畫面中的玩家／NPC 是圓形與長方形幾何佔位，背景只有深色底、雨線與水平色線，缺少完整街區、店面、建築、招牌、道具、角色細節和場景層次。
- **修正產品標示：** H36.2 只可稱「Android 操作骨架／規則驗證技術原型（Debug Prototype）」，不是完整遊戲、不是符合使用者美術方向的可玩產品。之前將它稱作完整可玩遊戲是錯誤交付判斷。
- **CI 成功的範圍：** Full Native #111 / `50619130863` 確實通過 JVM 規則測試、Prepare 引擎、ARM64 APK 編譯、APK 內容／簽章／16 KB ELF 對齊檢查和 artifact 上傳；這些只證明可編譯與自動測試成功，不證明美術品質、實際遊戲內容或真機遊玩品質。
- **美術方向重新鎖定：** 使用者提供的參考圖為唯一高優先級視覺基準；要求原創、高細節、統一風格的純 2D 像素城市美術。角色需完整 sprite，街景需有細節密度、建築／店面／街道物件、前後景遮擋、光影與雨夜材質，不能用幾何人形或空白背景冒充。
- **下一階段先完成一個高品質雨港街區**：先完成正式玩家、霧雀、季衡、黎醫師 sprite 和完整主街場景，再整合實際互動與任務流程；暫停以擴張資料模型／增加更多謎題作為主要進度的做法。
- **交付門檻：** 必須有實際 APK 擷取畫面、正式角色與場景素材、可連貫遊玩的第一章流程、存檔重載、Android Emulator 完整走關證據；TANK 5 真機／USB-C／Bluetooth 手把驗收另列。門檻未通過前一律只能稱技術原型。
- **驗收紀錄：** [H36.2 實際畫面美術與內容驗收失敗紀錄](docs/NEON_EDEN_H36_VISUAL_ACCEPTANCE_FAILURE.md)；[最新純 2D 美術規範](docs/NEON_EDEN_ART_DIRECTION_REFERENCE.md)。
- **APK 工件仍存在：** Full Native #111 debug APK artifact `17362949876`，但它只供開發者測試，不再作為已完成遊戲交付或品質通過證據。

固定交接規則：每次聊天結束都更新本首頁、進度、NEXT_CHAT_PROMPT、CHATGPT_HANDOVER、工作紀錄與截圖紀錄，並回讀確認。

---

## H36.2 實際畫面驗收（使用者提供截圖）

- 截圖尺寸 1080×498。畫面顯示簡單幾何人形、純色空間、雨線與 HUD；缺少正式角色 sprite 與城市場景。此畫面是使用者實際執行 APK 後回傳，不是概念示意。
- 結論：美術驗收不合格。不可把它當正式截圖宣傳，也不可稱此版本符合已指定的參考圖風格。完整問題與門檻見 `docs/NEON_EDEN_H36_VISUAL_ACCEPTANCE_FAILURE.md`。

# H36.2 最新交付｜第 09 號月台關卡、操作修正與 APK 成功（2026-12-20）

- **完整建置已成功：** Full Native #111 / run ID `50619130863`；13 個工作步驟全數成功，包括世界規則 JVM 測試、原生 Prepare 引擎、ARM64 APK 編譯、APK 內容／簽章／16 KB 原生函式庫對齊驗證與 artifact 上傳。
- **H36.2 新 APK 已可下載：** [GitHub Actions artifact #17362949876](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50619130863/artifacts/17362949876)。Artifact 名稱 `TANK5-Native-Optimizer-Full-APK`，119,063,192 bytes；有效期限至 2027-01-19。
- **直接 APK：** `NEON-EDEN-H36.2-TANK5.apk`，142,224,946 bytes（約 135.6 MiB）；Package `dev.nxnative.android.tank5`；versionName `0.1.2`、versionCode `100200`；僅含 `arm64-v8a`。這是 debug 測試版，不是商店正式版。
- **APK SHA-256：** `f2b9001e24270cf7e9f6c5bea109209056558495b68f162c76244f147dd3b255`。
- **Artifact ZIP SHA-256：** `718502c7bc4590e743e5b322215b5f72c550effa423a6bacbadeecb6a7777fb6`。
- **CI 證據：** `Platform09InteriorPuzzleJvmTest: PASS`；APK v2 signature verified；16 個 ARM64 shared libraries 全部符合 `0x4000`（16 KB）PT_LOAD alignment；package/version/ABI 核對成功。
- **H36.2 操作修正：** 最新程式 commit `723ddd7a38087bc75d7f37ae053c3ca26d2b38b6`：月台出生點移出出口互動半徑，避免初次按 A 直接返回；觸控模式新增 Y 醫療包按鈕。這兩項都包含在 #111 新 APK。
- **關卡內容：** 獨立第 09 號月台室內、三路電源謎題、00:07 時鐘、三段記憶、車廂封鎖碰撞、可行走列車與深處四種結局選擇；加密存檔 v5 兼容 v3／v4。
- **Android validation #506 / ID `50619130842`：** 因 workflow concurrency 在 SDK 階段取消，不是測試失敗；完整驗證以 Full Native #111 成功流程為準。
- **使用者指定的美術方向：** 2026-12-20 提供的參考圖是主美術最高優先級；所有角色、場景、物件、光影與 UI 統一遵循它。規格見[NEON EDEN 美術方向基準](docs/NEON_EDEN_ART_DIRECTION_REFERENCE.md)。原圖尚未存入 GitHub repo；若未來聊天無法讀取原附件，必須重新取得，不得杜撰圖片細節。
- **仍未有的實機證據：** 本輪工作環境沒有 Android Emulator／adb，因此沒有遊戲畫面截圖或完整走關影片；也尚未完成 8849 TANK 5 USB-C／Bluetooth 手把驗收。正式 2D 美術資產尚未整合，Canvas 幾何佔位仍待替換。

固定交接規則：每次聊天結束都更新本首頁、NEON_EDEN_PROGRESS、NEXT_CHAT_PROMPT、CHATGPT_HANDOVER、工作紀錄與截圖證據紀錄，並回讀確認。

---

## H36.1 證據更新
- User-provided art direction image (2026-12-20): visual reference only, not a game screenshot; specification is `NEON_EDEN_ART_DIRECTION_REFERENCE.md`. The image bytes are not stored in this repository.
- Full Native #110: APK build and all CI packaging checks succeeded; artifact #17362907938.
- Still no Android Emulator / adb screenshot or video, and no TANK 5 physical-device capture. Do not use code drawings or concept art as runtime evidence.

# H35.3 最新建置進度（2026-12-20）

- Full Native run **#97 / ID `50616177424`**：規則驗證 step 9 **success**；Native Prepare engine step 10 **success**；完整 TANK5 APK 打包 step 11 **in_progress**；APK 內容驗證 step 12、上傳 step 13 尚未開始。
- CityLord／CareerMorphology／HybridEconomy／EclipseJunction／RainportMissingSeven 等規則與 JVM 測試已在 step 9 一起通過。
- 新版 APK 尚未產生或上傳；只有 step 13 完成並查到 artifact 後才能交付下載。
- Android validation run #440 cancelled，並行取消；不覆蓋 Full Native #97 已成功的 step 9 測試證據。
- 最新功能修正 commit `68818fe08349738a4848cf16c59af51c14c4a558`；最新文件分支 HEAD 請新聊天重新查詢。
- Emulator 走關截圖／錄影、TANK5 USB-C／Bluetooth 實機測試、高精度 2D sprite／tilemap 仍未完成。
- 第 09 號月台目前只有外部入口與四結局面板；室內探索／車廂／環境謎題仍待製作。


---

# H35.2 最新驗證更新（2026-12-20）

- 最新遊戲程式修正提交：`68818fe08349738a4848cf16c59af51c14c4a558`；本次文件更新後的 branch HEAD 會再往前推進，接手時請重新查。
- Full Native run **#97 / 50616177424**：硬體身分與 NEON EDEN 世界規則驗證 step 9 **success**；包括 CareerMorphology、CityLordExile、HybridEconomy、EclipseJunction 與 RainportMissingSeven 任務 JVM 測試。現在正在執行 **Build the real Android Prepare engine**（step 10）；APK build／verify／upload 尚未開始。
- Android validation run #440 / 50616177538：因並行工作流程取消（cancelled），不是測試失敗；目前可用的規則驗證證據以 Full Native #97 的 step 9 success 為準。
- **目前還沒有新版 APK artifact**；必須等 #97 後續 APK 打包、內容驗證及上傳完成，才能提供下載。
- 尚無 Emulator 實際遊戲截圖／錄影及 8849 TANK5 真機驗收。
- 第 09 號月台僅外部入口和四種結局選擇面板；獨立室內探索場景／車廂／環境謎題未完成。
- Canvas 人物、NPC、建築尚有幾何佔位；正式高精細純 2D sprite／tilemap／動畫未完成。


---

# H35.1 驗證修正與最新交接補充（2026-12-20）

- 前一輪 Full Native #95（ID `50615919199`）實際失敗於 `CareerMorphologyProgressionJvmTest`：測試錯把前往 Ashenwake 神經治療診所當成「跨城職業走私路線」，與隱藏職業不得轉成一般城市職業的規則衝突。
- 已新增 `CareerMorphologyProgression.travelToCity(...)`，把一般城市旅行與職業走私路線分開；一般旅行只變更所在城市，不授予職業、不替代四階段走私，也不會繞過跨城職業試煉限制。
- 已將治療測試改為一般驗證旅行，並新增回歸測試：只有一般旅行不能解鎖跨城職業試煉。
- 修正提交：`c6dbbe4500387021750ce7e0b82014d8ff66f470`（模型）及 `68818fe08349738a4848cf16c59af51c14c4a558`（測試；本次修正後 HEAD）。
- 新版 Full Native #97（ID `50616177424`）與 Android validation #440（ID `50616177538`）最後查詢皆為 `in_progress`；Full Native 當時在 Android SDK 安裝，validation 當時也在 Android SDK 安裝。必須接手時重新查 Actions。
- **第 09 號月台的實作範圍：** 已完成外部入口的線索解鎖與四種結局選擇面板；尚未做可自由探索的月台內部場景、車廂和三個實體環境謎題。不可宣稱整個月台關卡已完成。
- **畫面美術限制：** 玩家／NPC／建築仍有 Canvas 幾何佔位；正式高精度 2D sprite／tilemap／動畫和 Emulator 實際畫面仍未完成。

## H35.1 進度證據校正
- 最新程式 HEAD `68818fe08349738a4848cf16c59af51c14c4a558`；新版 CI #97／#440 最後查詢 in_progress，尚無成功建置結論。
- 第 09 號月台目前只有入口顯現與四種結局面板；沒有實際內部探索場景可拍。
- 還沒有本次版本的 Emulator 遊戲 PNG／影片或 TANK5 真機照片；美術仍包含 Canvas 幾何佔位。


---

## H35：Rainport 第一章源碼進度與證據界線（2026-12-20）
- 已提交 Canvas 程式：極簡 HUD、主選單、外接控制器偵測、釣魚點、三種主線證據來源、第 09 號月台及四種結局選單。
- 任務狀態 model 和 JVM test 已建立並納入 Android workflow。
- **CI 尚未完成**：Full Native #95（50615919199）in_progress，停在 .NET SDK setup；validation #429（50615919169）in_progress，停在 checkout（最後查詢快照，接手需重查）。
- 尚無本次版本 Emulator 實際 PNG／影片；尚無 TANK5 真機畫面。不得把任何概念稿當成遊戲實際截圖。
- Canvas 畫面仍含幾何人物與場景佔位畫法；正式高精度 2D sprite／tilemap／動畫尚未完成。
- 下一次實機取證要截：探索 HUD、港邊釣魚、診所／商人／終端線索、第 09 號月台和四種結局、重開遊戲後任務狀態。


---

# H34.2 CI 失敗根因與修正（2026-12-20）

- Full Native run #83（ID `50614475295`）最終 `failure`；失敗發生在 `Validate TANK 5 hardware and NEON EDEN world rules` 的 `CityLordExileProgressionJvmTest`，沒有進入原生 Prepare／Gradle APK build。
- 失敗原因：測試在「沒有進行中的 counter-siege 時嘗試奪回城市」的情境使用 `expectIllegalArgument`，但領域模型正確拋出 `IllegalStateException`（目前流程狀態不允許），所以測試的例外類型期待錯誤。
- 已修正測試：`android/app/src/jvmtest/java/dev/nxnative/android/CityLordExileProgressionJvmTest.java`，只把該斷言改成 `expectIllegalState`；沒有修改或放寬 CityLordExileProgression 遊戲規則，也沒有刪除測試。
- 修正提交：`a2454dd5619af603a81d60a169c3cee946471f3a`。目前尚未取得這個修正提交的新 CI 執行結果；必須在接手時確認 Actions 是否已觸發並讀取結果。
- Validation run #389（ID `50614475380`）已 `completed / cancelled`，未完成測試；不得當成通過。
- HUD 程式修改仍是 source commit `d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`，尚未通過這次完整 APK 流程。
- 雨港 G1-b 關卡設計：[第七分鐘失蹤](NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md)，目前是設計文件，尚未實作。

## H34.2 CI 失敗與畫面證據更新
- Full Native #83 failed in the domain-rule JVM test before native Prepare／Gradle APK build; it did not generate a new APK.
- Root cause: a negative test expected IllegalArgumentException while the correct transition guard throws IllegalStateException when no active counter-siege exists.
- Test expectation fixed in commit `a2454dd5619af603a81d60a169c3cee946471f3a`; new CI result not yet confirmed.
- No Emulator or TANK5 screenshot exists for the new HUD. No gameplay screenshot has been generated from Android runtime.

# H34.1 最新 CI 狀態校正（2026-12-20）

- Full Native APK run #83（ID `50614475295`）：最新查詢仍為 `in_progress`；Job 正在安裝 native build prerequisites，尚未進入 NEON EDEN／APK 編譯步驟，不能宣稱通過。
- TANK5 validation run #389（ID `50614475380`）：已變為 `completed / cancelled`；驗證 job 在 Android SDK 安裝步驟遭取消，沒有完成 NEON EDEN 規則測試。不可把它寫成 pending 或 success。
- 這兩個狀態是本次最新查詢快照；接手時要重新查 GitHub Actions，不得假設仍是同一狀態。
- 新增雨港 G1-b 第一章關卡設計：[第七分鐘失蹤](NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md)。文件定義三種調查路徑、四種處理結局、NPC／生活系統後果及驗收條件；目前只是設計，遊戲程式尚未實作。

## H34.1 新關卡文件與驗證界線（2026-12-20）
- 雨港 G1-b 主線「第七分鐘失蹤」已建立關卡設計文件；三調查路線、四種選擇結局、生活技能支線及驗收條件均有文件定義。
- 該文件不是遊戲實際場景或 Android 執行截圖；目前仍沒有 G1-b 的 Emulator PNG／影片或 TANK5 真機畫面。
- Full Native #83 最新為 in_progress；validation #389 已 cancelled。沒有可宣稱成功的新 APK 或新規則驗證證據。

## H34：極簡 HUD 程式已提交，但尚無真實截圖（2026-12-20）

- NEON EDEN Canvas HUD 已改成小型生命值＋條件式觸控控制；有外接實體控制器時，虛擬控制按鈕應隱藏。
- 常駐任務卡、資源列表、標題橫幅及派工按鈕已從 drawHud 移除。
- 這項修改僅有 source commit `d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`；Full APK run #83 尚在 in_progress，規則驗證 #389 pending（接手時需重查最新狀態）。
- 尚無由 Android Emulator 真正執行 NEON EDEN 後擷取的 PNG／影片；也沒有 8849 TANK5 真機截圖。
- 目前人物／建築仍是 Canvas 幾何佔位畫法；還沒有成熟 2D 角色 sprite、tilemap 或方向動畫。
- 未來的概念圖、設計稿或生成圖仍不得標成遊戲實際截圖。

## H33：2077 氣質 2D 角色與極簡 HUD 概念確認（2026-12-20）

- 本聊天生成一張成熟賽博龐克角色與霓虹等角城市的 2D 概念稿。
- 圖片僅供角色比例、服裝／義體細節、城市色彩和氣氛參考；不是 NEON EDEN 實際 Android 截圖、不是 repo 內正式資產，也沒有對應 APK／commit。
- 使用者隨後要求 UI 再少、直觀並支援搖桿，因此概念稿上的小地圖與技能按鈕也不是最終 HUD：探索時預設隱藏，只有玩家主動開啟或進入戰鬥才顯示。
- 正式探索畫面目標：至少 90% 顯示世界；無任務卡、無常駐距離、無資源清單、無按鍵圖例、無成排漂浮提示；最多只在互動範圍內顯示一個短提示。
- **證據限制：** 沒有 Emulator PNG，沒有 TANK5 真機 PNG，沒有 2D sprite／tilemap 已實作證據。

# NEON EDEN：實際遊戲畫面與截圖證據紀錄（H21）

> 更新：2026-12-20。這份紀錄只接受由實際 Android App 執行後擷取的畫面。概念 SVG、生成圖片、UI 設計稿不得標成實機遊戲截圖。

## 目前真實狀態

- NEON EDEN G1-a 原生 Canvas 程式存在：入口、雨港場景、HUD、手動移動、三位 NPC、資料終端、補給商店、診所補給支線、簡易巡邏機械及本機存檔。
- 最新完整原生 APK CI：run #30 成功，source commit e4be15319f1fb57324ef553c017efd9380914de2，artifact ID 17355757397。
- **仍沒有 Android App 實際執行後的 screenshot PNG artifact。**
- **仍沒有 TANK5 真機啟動／操作截圖與驗收。**
- 目前 Canvas 是幾何佔位美術，尚未達到正式 2D 斜俯視／等角 2.5D 美術品質。
- 進度 SVG、架構圖、設計資訊圖不是遊戲截圖。

## 目前可擷取、但仍待實際執行的原型畫面

| 畫面 | 原始碼狀態 | 圖片證據狀態 |
|---|---|---|
| TANK5 Home 的 NEON EDEN 入口 | 已有 | 尚無 PNG |
| 雨港下層世界、HUD、雨景 | 已有 | 尚無 PNG |
| 手動搖桿與右側互動／射擊／急救按鈕 | 已有 | 尚無 PNG |
| 霧雀主線對話／資料終端 | 已有 | 尚無 PNG |
| 季衡有限庫存補給商店 | 已有 | 尚無 PNG |
| 黎醫師診所補給支線 | 已有 | 尚無 PNG |
| 簡易巡邏機械與攻擊 | 已有 | 尚無 PNG |
| 職業轉職、行商師完整攤位 | 尚未實作 | 尚無 PNG |
| Bio-Trace 卡／Boss 卡／插槽 | 尚未實作 | 尚無 PNG |
| 六城攻城／城主財政 | 尚未實作 | 尚無 PNG |
| 六城轉蛋／外觀衣櫃／+9 臨界強化／能量薄膜 | 尚未實作 | 尚無 PNG |
| ICP 身分、公會、全球 Boss、商城 | 尚未實作 | 尚無 PNG |

## 每張真實截圖的必要資訊

每張圖至少要保存：
- Git commit SHA、APK versionName／versionCode。
- 裝置型號；明確標示「Android Emulator」或「8849 TANK 5 真機」。
- Android API、螢幕方向、解析度、測試日期。
- 重現步驟，例如「啟動 → 進入 NEON EDEN → 雨港 → 季衡 → 打開商店」。
- 畫面功能與當時已知問題。
- 原始 PNG／影片位置及 SHA-256。
- 不能將模擬器截圖標成 TANK5 真機圖。

## 自動化截圖驗收

下一步建立 Android instrumentation／UI test：
1. 在 emulator 啟動 TANK5 App。
2. 進入 NeonEdenActivity，等待首幀穩定。
3. 擷取入口、雨港 HUD、NPC／終端、商店、診所支線等 PNG。
4. Actions 保存 screenshot PNG、測試結果、logcat 和對應 APK。
5. 在 README 逐張展示並標記 emulator／commit。
6. TANK5 真機測試另行完成和記錄；不以 emulator 代替。

建議 artifact 名稱：
- neon-eden-ui-screenshots
- neon-eden-instrumentation-results
- tank5-device-screenshots（只收真機證據）

若 workflow 尚不支援 emulator 或 screenshot capture，要記錄實際 blocker、修正流程後再執行，不可留一個只有名稱沒有輸出的假 artifact。

## 六城／經濟 UI 的截圖邊界

六城 Boss、公會攻城、城主財政、城市商店服務稅、CRED 來源／Sink、Bio-Trace 卡、Boss 卡、玩家市場、城市轉蛋、衣櫃、強化警告和薄型發光膜目前都只是設計規格，尚無實際遊戲畫面。

未來任何城市轉蛋／強化畫面必須明確顯示：
- CRED 只能透過正常遊玩取得。
- 無購買 CRED／抽數／強化／保護符／保底按鈕。
- 不含 ICP／現金充值或間接付費入口。
- 城主分成是綁定遊戲內 CRED，不是 ICP／現金。

## 已驗證 APK 建置證據（不是畫面證據）

- Full Native run #30：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048
- Source commit：e4be15319f1fb57324ef553c017efd9380914de2
- Artifact ID：17355757397
- APK SHA-256：ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da
- Package／version：dev.nxnative.android.tank5／0.1.2 Debug
- ARM64；真實 Prepare engine、16 KB zipalign、apksigner 和 ARM64 ELF alignment 驗證通過。
- **Run #30 不包含 emulator screenshot；也沒有 TANK5 真機截圖。**


---

## H24 新增住宅功能畫面狀態

以下都是新設計規格，並非 Android 遊戲實機畫面；目前沒有住宅 UI source、Android 執行 PNG 或 TANK5 真機截圖：
- 六城住宅總覽與六種住宅外觀。
- 雨港港灣生活台。
- 鐵潮機械工坊展間。
- 冠霧全息檔案館。
- 玻璃庭私人共生花圃。
- 灰潮社區生活廳。
- 失訊零訊記憶劇場。
- NEON EDEN Nexus 登入、錢包連接、ICP 訂單和 Ledger 區塊核驗狀態。

新增的 assets/neon-eden-housing-districts.svg 是設計資訊圖，不是遊戲截圖；不能標記成 emulator 或 TANK5 device screenshot。


---

## H25 新增中央城畫面證據狀態

以下全部是設計規格，尚無 Android UI source、emulator screenshot 或 TANK5 真機 PNG：
- 交界廢都 Eclipse Junction 世界地圖。
- 回火廢場唯一動態安全區開啟／關閉狀態。
- 原初機神・零心 Boss 核心與六城攻伐事件。
- 失序居留帶神機錯亂專屬住宅街區。
- 第七份無主委託 Contract Zero 隱藏終端與誓約確認。
- Nexus 官網合規付款、商品條款和法幣結帳頁。

新增 assets/neon-eden-eclipse-junction-state.svg 是世界架構示意，不是遊戲實機截圖。


---

## H28 跨進度新畫面規劃（目前只有設計圖，非實機）

- 全球職業解鎖的本地生活派工面板。
- Lv.1–9 到 Lv.80–100 的 Local CRED 收益階梯。
- Boss 勝利後的零心記憶研究活動。
- 裝備精通解鎖的工坊圖樣、住宅收藏展示。
- Local／World 雙帳本明確分隔。

新增 assets/neon-eden-global-local-progression.svg 是架構圖，不是 Android 遊戲實機畫面；目前沒有上述新功能的 Emulator 或 TANK5 截圖。


---

## H29：本地 24 小時派工 UI source 狀態

- 已加入 NeonEdenCanvas HUD 右上「24H 派工」入口。
- 已寫入派工面板 source：倒數、進度條、三種基礎工作卡、Local CRED 與本地素材餘額、開始／領取按鈕、touch 操作。
- 可由實體控制器 Start／Menu 開啟，方向鍵上下選擇、A／Enter 確認、B／Esc 關閉。
- `assets/neon-eden-local-dispatch-panel.svg` 是設計示意，不是遊戲執行截圖。
- **仍沒有 H29 Android Emulator PNG、影片或 8849 TANK 5 真機截圖。** 只有新 Actions 成功且真的執行 Emulator 截圖後，才能新增 PNG 證據。


## H29 Full Native 最終驗證 — run #63 success

- [Full Native run #63](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206) completed / success；source commit `0ea848ace13dd740631040017ac58488535cdc69`。
- H29 rules tests、Prepare engine、完整 Gradle APK、Prepare 資產驗證、zipalign 16 KiB、apksigner、16 個 ARM64 ELF alignment 與 artifact upload 全部通過。
- [APK Artifact ZIP](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206/artifacts/17358637987)，artifact ID `17358637987`；到期 2027-01-19 09:41:05 UTC。
- ZIP SHA-256 `b77ac7ec357efb0a1642d045d1319e41bd96ecbe1b5495501845fdd3680c7878`；APK SHA-256 `8dcc376d73bef25de100ed7fc216eaa6d32103fef073d727b47d8e46ed479b4d`。
- APK：`dev.nxnative.android.tank5` / 0.1.2 / versionCode 100200 / arm64-v8a / 142,143,026 bytes。
- #62 的單一 `resourceDisplayName` 方法引用錯誤已修正為 `dispatchResourceName`，#63 重新完整建置成功。
- Emulator PNG 與 TANK5 真機驗收仍未完成。


---

## H30 城主反攻：尚無運行畫面

- H30 新增 Java 領域規則和 JVM 測試，尚未新增 Android Canvas 視覺介面或多人攻城場景。
- 目前沒有六城 Boss 隨軍反攻的 Android PNG、模擬器畫面或真機畫面。
- 後續 UI／場景原型只能在實際 App 執行並截圖後列為遊戲畫面；概念 SVG／示意圖需清楚標示。


---

## H32：純 2D 與生活世界畫面證據

- 使用者確認純 2D：參考 RO、Tree of Savior 的 2D 畫面品質與 Fallout 2 的等角 2D 構圖／環境敘事。
- 使用者要求 HUD 精簡、不要免洗手遊式滿版 UI。
- 本階段有一張生成式視覺概念稿供方向討論；**不是 NEON EDEN 實機畫面，也不是 repo 中的遊戲資產**。
- 現有 NeonEdenCanvas 仍是幾何佔位畫面；尚無正式 sprite、tilemap、方向動畫。
- 尚無 Emulator 實際啟動 PNG、影片或 8849 TANK5 真機截圖。
- 生活世界（釣魚、採集、種植、料理、製作、演奏、營火、商隊等）目前是設計規格，尚未接入 Android 原始碼。


## H32 生活世界畫面證據
- 生成式 2D 生活城鎮圖只作概念參考，不是 NEON EDEN 實機截圖或遊戲資產。
- 生活技能、NPC 日程、營火分享、釣魚、園藝、料理、製作與商隊已納入設計，尚未在 Android 原始碼中實作。
- 沒有 Emulator PNG，也沒有 TANK5 真機 PNG。


## H39.1 程式化角色圖集（2026-12-20）
- 已加入玩家、季衡、余姨、黎醫師四套獨立手工像素輪廓與兩影格動畫資料，程式入口 `games/neon_eden_steam/scripts/pixel_character_atlas.gd`。
- 本紀錄不是遊戲執行時截圖。尚待 Godot CI、視窗實際擷取與使用者美術驗收；不得把圖集程式碼截圖冒充遊戲畫面。
