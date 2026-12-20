# H43.3｜CC0 像素素材管線切換與素材收件目錄建立（2026-12-21）

**本輪工作範圍：只建立資料夾、素材規格與交接規範；尚未替換場景圖形。**

- Repo：`UUPIECENO/tank5-native-optimizer`
- Branch：`tank5/9400e-g720mc12-foundation`
- 上一輪視覺／遊戲程式 source：`ae27d8956cf5b123b43330dc3b535d8b96f612bb`（H43.2，場景畫面尚未換圖）。
- 素材目錄結構 commit：`2620c531af5efd8fe82f876b116c352bc4549e4e`；僅新增 README／授權表／空資料夾標記，沒有改場景程式或加入 PNG。
- Godot Core CI #147 / Run `50685351812`：**SUCCESS**；對上述素材目錄 commit 執行 Godot 4.8 Import、Smoke Test、正式 Rainport、Combat、主街 Vulkan 截圖及 artifact 上傳全部成功。
- CI #147 主街截圖 Artifact [#17389389925](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50685351812/artifacts/17389389925)；這是同一 H43.2 畫面重新驗證，並非素材替換後的新美術。
- 本輪交接文件最新 commit：`76c925e99f74902284f90ee4593a78e09a6d559a`（後續如有提交仍需重新查 HEAD）。
- 素材入口：[`games/neon_eden_steam/assets/README.md`](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/games/neon_eden_steam/assets/README.md)
- 授權紀錄：[`games/neon_eden_steam/assets/ASSET_CREDITS.md`](https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/games/neon_eden_steam/assets/ASSET_CREDITS.md)

## 正式美術管線決策

停止以 GDScript 的 `draw_rect`／多邊形／`Image.set_pixel` 數學拼色塊來充當建築與角色正式外觀。新基底改用來源明確、授權為 **CC0 1.0 Universal** 的 PNG Sprite／Tileset；GDScript 負責載入、TileSet／TileMapLayer 組裝、動畫、排序、互動與遊戲邏輯。

**保留程式化效果**：既有 CanvasModulate 深藍夜色、PointLight2D 暖／冷／洋紅光、WorldEnvironment Glow、三層 GPUParticles2D 雨、地面水花、積水反射 Shader、蒸氣與獨立高解析度 CanvasLayer HUD 不改方向。純 2D Node2D／CanvasItem 路線不變，不加入真正 3D，也不使用 AI 生圖。

## 素材資料夾與放置位置

```text
res://assets/
├─ tilesets/terrain/          # rainport_ground_atlas.png
├─ tilesets/architecture/     # rainport_architecture_atlas.png
├─ signage/                   # rainport_signs.png
├─ characters/player/         # player_4dir.png
├─ characters/npcs/           # npc_kai.png、npc_auntie.png
├─ props/market/              # soup_stall.png、湯鍋／燈籠
├─ props/street/              # vending_machine、data_terminal、crate、AC、vent
├─ ui/icons/                  # ui_icons.png（非第一批必需）
└─ ASSET_CREDITS.md           # 原始來源 URL 與 CC0 授權登記
```

## 最小素材清單與建議像素尺寸

| 優先 | 素材 | 建議尺寸／格數 | 放置位置 |
|---|---|---|---|
| 1 | 等角柏油地面 atlas | 單格 64×32；建議 8×8 格＝512×256 | `tilesets/terrain/` |
| 2 | 建築三面／牆面 atlas | 基礎格 64×32；牆／側面 64×96，窗 64×64，捲門 128×96，屋頂邊 128×32 | `tilesets/architecture/` |
| 3 | 霓虹直式招牌 | 單件 32×96 或 64×128 | `signage/` |
| 4 | 主角四方向 sprite sheet | 單格 32×64；8 欄×4 列＝256×256；每列一方向，1 格站立＋7 格走路 | `characters/player/` |
| 5 | Kai／余姨 NPC | 單格 32×64；每位先 4 格待機＋4 格走路（128×128） | `characters/npcs/` |
| 6 | 熱湯攤 | 建議 128×96 或更大；湯鍋／碗／燈籠可 32×32 或 32×48 | `props/market/` |
| 7 | 販賣機／資料終端 | 32×64 或 64×96 | `props/street/` |
| 8 | 貨箱／冷氣／通風口 | 64×64／64×32／32×32 | `props/street/` |

若找到的 CC0 圖包尺寸不同，請先放原始 PNG，不要自行平滑縮放或裁切；整合時再按實際格尺寸設定 Atlas／SpriteFrames。地板與可重複建築優先 TileMapLayer；獨特大型攤位、角色與招牌使用 Sprite2D／AnimatedSprite2D，並維持正確 Y-sort。

## 匯入、像素與授權規則

- 所有 TileMapLayer、Sprite2D、AnimatedSprite2D 的 CanvasItem Texture Filter 設為 **Nearest**；禁止 Linear。關閉不必要 mipmap，保留 PNG 原尺寸與透明通道。
- CanvasModulate 負責統一夜色；必要時只對背景建築做個別 modulate，避免把角色／安全互動焦點二次壓暗。PointLight2D 繼續打亮湯攤及霓虹。
- **只接收來源頁明確標示 CC0 1.0 Universal 的素材**；「免費／可商用／免署名」不自動等於 CC0。每個檔案需在 ASSET_CREDITS.md 登記原始頁、作者、授權與下載日期。
- 外部 CC0 PNG 不要求逐像素改成八色盤；保留原圖，透過整體色調、CanvasModulate 與局部光照融入雨港風格。既有八色盤仍用於程式特效、光源色與視覺識別。
- UI 文字仍在高解析度 CanvasLayer；UI icon 是可選項，先不阻擋場景素材替換。
- Steam PC／Android 共用素材；TileMapLayer 可減少重複地面／建築物件的節點成本，但仍需實機量測 Draw Calls、FPS、記憶體與溫度。

## 當前狀態與下一步

已建立素材資料夾與規格文件，**沒有加入任何外部 PNG，也沒有改動主街場景程式碼或既有光影**。下一步等第一批 CC0 PNG 放進指定資料夾後，讀取實際圖片與格尺寸，建立 TileSet／TileMapLayer／SpriteFrames，再逐區替換原幾何佔位並跑 Vulkan runtime 截圖。使用者最終美術驗收仍保留。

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

# H42.8｜角色比例、極簡 HUD、雨港主街與 HDR 快取完成驗證（2026-12-20）

**Godot CI #125：SUCCESS**

- CI Run：50640170514  
  https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640170514
- 本輪驗證原始碼 commit：91b52165321ba75dbbc8221725650ef2ab4d2b07
- Godot 4.8 Stable；Mobile Renderer + Vulkan + HDR 2D。
- Import、Smoke Test、正式 Rainport runtime、等角戰鬥 runtime、獨立 Rainport 主街 runtime 與三份 artifact 上傳全部成功。
- 主街擷取日誌明確回報 RAINPORT_STATIC_BACKGROUND_CACHE_OK；原圖 1280×720，2×預覽 2560×1440。
- HDR PNG 擷取已先轉 RGBA8，再做 linear-to-sRGB，避免把線性 HDR 紋理錯誤存成暗黑 PNG。

## 本輪實際交付

1. **人物比例**：玩家與敵人採修長成人像素矩陣，邏輯尺寸 24×48，2 倍來源貼圖 48×96；長腿、分叉風衣、肩甲、機械前臂與靴子輪廓取代圓團／積木感敵人。角色貼圖在 _ready 建立並快取。
2. **戰鬥 HUD**：刪除左上狀態大卡、右上戰況卡和底部操作列。原生解析度 CanvasLayer 只保留左上細 HP／能量光條，以及必要的敵人名稱／血量／BREAK 細條。
3. **雨港主街**：新增獨立場景 prototypes/rainport_street_lab/rainport_street_lab.tscn。以 64×32 等角地磚、深瀝青色塊、暗色不規則水窪與青／洋紅倒影構成；包含熱湯攤、診所入口、資料終端、兩位 NPC、玩家、捲簾門、管線、冷氣箱、直式霓虹字筆畫、屋頂警示燈、販賣機、貨箱與通風口。
4. **氣氛與效能**：FastNoiseLite 不規則水窪遮罩、倒影 Shader、三層 GPUParticles2D 雨絲、熱湯蒸氣、WorldEnvironment Glow、PointLight2D。固定建築／地面在載入時烘焙成 HDR ImageTexture；遊戲執行時保留角色、雨、蒸氣、倒影等動態更新，不再每幀重畫固定街景。
5. **正式 Rainport UI**：正式探索場景也移除地點框、等級框、底部線索／遊戲幣文字，只留左上細 HP 條；互動文字移到高解析度 CanvasLayer，沒有大底板。
6. **舊存檔相容**：存檔 schema 升為 3，新增 hp=100；舊存檔載入時自動補欄位，不覆蓋既有進度。
7. **畫面驗證**：三份實際 Godot runtime artifact 均產生 PNG 原圖與 2×預覽，並已打開檢查；使用者最終美術驗收仍待確認。

## 真實遊戲畫面

| 場景 | 實際 Godot PNG |
|---|---|
| 雨港主街（熱湯攤、終端、三名角色） | [Artifact #17371104609](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640170514/artifacts/17371104609) |
| 等角偽 3D 戰鬥（玩家、兩敵人、預告區） | [Artifact #17371293846](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640170514/artifacts/17371293846) |
| 正式 Rainport 探索場景 | [Artifact #17371244890](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640170514/artifacts/17371244890) |

## 驗收界線與仍待完成

- 本輪技術驗證通過，不代表已達商業級美術完成；使用者尚未對 H42.8 PNG 作最終接受。
- Android 實機 60 FPS 尚未量測；目前完成的是快取架構與 CI Vulkan 測試，不可宣稱實機性能已證實。
- 八色 Palette Lock 已套用到角色／敵人貼圖與新主街主要像素素材；正式 Rainport 舊場景仍需逐項完成色碼稽核。
- 八方向正式人物原畫、攻擊／閃避／受擊動畫、更多武器流派、晶片、Boss 多階段、掉落與數值平衡仍待開發。
- 獨立等角主街是新美術驗收場景；正式主場景仍保留既有 Rainport，不可未經遊戲整合測試就取代。

**下一個 GPT 必須先讀 docs/NEXT_CHAT_PROMPT.md，確認目前 HEAD 和 CI，再延續開發；不可回退到舊 HUD 或黑暗 HDR 截圖版本。**

---

## 專案目前狀態（給玩家／製作者）

NEON EDEN 已有可執行的雨港劇情探索場景，以及獨立純 2D 偽 3D 等角戰鬥和主街美術展示。既有 runtime 尚含程序幾何佔位；H43.3 起正式美術基底切換為來源可驗證的 CC0 PNG Sprite／TileSet，GDScript 負責場景組裝、動畫與互動；不是 AI 生圖，也不是真正 3D。

**目前可以查看：** 上方三個 Artifact 連結內含原始遊戲畫面 PNG 與 2 倍像素預覽。主街場景包括余姨熱湯攤、診所入口、資料終端、玩家與兩位 NPC；戰鬥場景含三段連擊、閃避、技能、敵人預告、破防、超頻與神機錯亂原型。

**遊戲方向**：Godot 4.8／Steam PC；另保留 TANK5 Android 原生專案，不互相取代。CC0 PNG Sprite／TileSet、TileMapLayer、CanvasItem、GDScript 動畫與 2D Shader 組成 2:1 等角世界；CanvasModulate／PointLight2D 保留雨夜光影。暖琥珀光留給安全互動區。

**尚未完成**：完整主線與大世界、八方向動作原畫、多職業／武器／晶片、Boss 多階段、內容平衡、手把支援、Steam 發售包裝、Android 實機 60 FPS 測試。這是持續開發中的原型，不是已完成商品。

完整開發規格與接手方式：[GPT_START_HERE](docs/GPT_START_HERE.md)｜[下一聊天 GPT 提示詞](docs/NEXT_CHAT_PROMPT.md)｜[戰鬥規格](docs/NEON_EDEN_COMBAT_DESIGN.md)｜[進度紀錄](docs/NEON_EDEN_PROGRESS.md)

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

# H42.4｜純程式 2D 偽 3D、美術規範與戰鬥邏輯修正（2026-12-20）

> **本輪不是完成版宣告。** 已對程式原型做實際修正與美術規格落地；最新程式仍需由對應 commit 的 Godot CI 和 runtime 截圖驗證。

## 本輪實際修改
- 修正神機錯亂時的移動反轉重複執行問題，現在只反轉一次。
- 精準閃避改為判斷「閃避前確實在敵人攻擊預告區、閃避後離開預告區」，不再只要敵人正在蓄力就送能量。
- 敵人受擊擊退改為從玩家位置向外推開，不再一律沿玩家面向推動。
- R 重置遭遇戰時，補齊普攻、閃避、無敵、技能冷卻、神機錯亂 tick 與畫面震動等狀態重設。
- Smoke test 現在會把戰鬥場景真正加入 SceneTree，等待 _ready 執行，再檢查兩種敵人、純 2D、等角投影、精靈堆疊及精準閃避。
- 移除 Godot workflow 的 continue-on-error，核心 smoke test 失敗會使 CI 失敗，不再被忽略。
- 角色像素矩陣由舊尺寸改為 **24×48** 成人修長比例（實際輸出 ImageTexture 為 48×96，2 倍像素）。
- 戰鬥角色、敵人和雨港角色 ImageTexture 已開始套用使用者指定的八色 Palette Lock。

## 使用者最新美術規格（最高優先）
- 純 Godot 4.8 GDScript + CanvasItem Shader + WorldEnvironment；只用 Node2D／CanvasItem，嚴禁 Node3D、Camera3D、MeshInstance3D、真正 3D 模型。
- 目標：賽博龐克雨夜、2:1 等角投影、高密度像素、2D 偽 3D。
- 核心色盤：背景／建築 #0B0E17、#151B2B、#232D42；霧氣／過渡 #0D3B4C、#2A153D；焦點 #00F0FF、#FF0055、#FFB800。允許依規格計算約 15% 明暗階調；不可任意增加新色。
- 所有程式生成 Image 像素陣列必須受 Palette Lock 約束。
- 人物基準矩陣 24×48，成人修長比例；必須有髮型／頭部輪廓、高領外套或風衣、明確雙腿站姿，以及 1–2 個微弱義體發光點。
- 建築以 64×32 等角地磚為基準，拆成底層、中層、屋頂／招牌、側面與道具等子模組；不可只用一個矩形代表整棟建築。
- 琥珀暖光 #FFB800 專門凸顯安全互動區（例如熱湯攤、診所入口），與冷色雨夜形成對比。
- 使用者貼上的美術規範訊息在「冷氣……」處截斷；新 GPT 不可自行假設未收到的後續條款，應先依已知條款執行並在必要時從目前對話補讀。

## CI 與截圖狀態
- H42.3 基準 CI #70 / run `50634981683`：**success**，Godot 4.8 import、smoke tests、Rainport runtime screenshot、純 2D 戰鬥 runtime screenshot 均成功。
- H42.3 戰鬥 artifact #`17369925782`： [下載真實遊戲截圖 ZIP](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50634981683/artifacts/17369925782)，包含 640×360 原圖與 1280×720 nearest 預覽；artifact SHA-256 `5bb7ee64d302c9a19b9b530f01271f92dd74e75a8432e69bf21177db40d0e428`。
- 已實際打開 1280×720 PNG 檢查：等角場地、玩家、兩種敵人、HP／能量／失控 HUD、敵人攻擊預告可見；這是可操作開發原型，不是最終美術驗收。
- H42.4 目前程式 HEAD：`b8775f7683522510d72c2160b11487b1a17643be`。
- CI #79 / run `50635445182` 已成功，驗證程式 commit `b8775f7683522510d72c2160b11487b1a17643be`，包含 import、smoke tests、Rainport 與戰鬥 runtime 截圖；artifact #17369758097。CI #78 已取消，僅為歷史。

## 尚未完成／不可宣稱完成
- Rainport 環境繪圖仍有大量舊色碼，尚未完成全場景 Palette Lock；目前只先鎖定角色／敵人 ImageTexture。
- 64×32 等角地磚及建築模組化仍待落地。
- 角色完整四／八方向專屬原畫、idle／walk／attack／dodge／hit／fall 動畫仍待完成。
- 武器流派、晶片、Boss 多階段、弱點、處決、掉落、數值平衡、手把與長時間遊玩測試仍待完成。
- 使用者尚未對 H42.3／H42.4 畫面作最終美術驗收。

## 一般玩家現在可以理解的進度
NEON EDEN 已有一個可操作的純 2D 等角戰鬥實驗室：可移動、三段連擊、閃避、範圍斬、電磁脈衝、神經超頻，並可對抗兩種會蓄力預告攻擊的敵人。這個場景使用程式碼繪製，不是真正 3D。

**實際畫面：** [開啟 H42.4 Godot 戰鬥截圖（含 1280×720 預覽）](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50635445182/artifacts/17369758097)。H42.4 的 24×48 人物矩陣、八色調色盤與戰鬥修正已由 Godot CI #79 驗證；[查看 H42.4 實際戰鬥畫面](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50635445182/artifacts/17369758097)。

完整玩法：[NEON_EDEN_COMBAT_DESIGN.md](docs/NEON_EDEN_COMBAT_DESIGN.md)；新 GPT 接手：[GPT_START_HERE.md](docs/GPT_START_HERE.md)；下一聊天提示詞：[NEXT_CHAT_PROMPT.md](docs/NEXT_CHAT_PROMPT.md)。

---

# H42.3｜純 2D 偽 3D 戰鬥展示版完成 CI 與真實截圖（2026-12-20）

**最新可檢查版本已通過 Godot 測試，並產生可直接查看的戰鬥畫面。**

- CI #69：**success**，包含 Godot 專案解析、核心 smoke tests、雨港截圖與戰鬥截圖。  
  [查看本輪測試結果](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50634746543)
- 最新戰鬥截圖 artifact #17369468160：  
  [下載兩張實際遊戲 PNG（原圖＋2 倍預覽）](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50634746543/artifacts/17369468160)
- 原始畫面：**640×360**；2 倍 nearest-neighbor 預覽：**1280×720**。
- 原始 PNG SHA-256：`61c4a75f5be6a6220548517ca6d42b2fd3d3ef536e376245b7fda0848fa45160`
- 2× PNG SHA-256：`ed5874fc007d159ddc035b827ea22c6afcb41b32e184e1d46038af7ac876d96e`
- Artifact ZIP SHA-256：`ce98016c4ce06b09ac0bb7d097ee54e9932b449cbc2d4cf83442de647b9b7f61`
- 本輪 source commit：`4192e0d1398c4ab3408b1d34984f0f682f7779af`。

## 現在畫面有哪些東西
等角菱形地板、斜角建築切面、霓虹場地邊界、積水反光、雨絲、像素人物、立體堆疊敵人、角色腳底深度排序、敵人血量與破防條，以及紅色攻擊預告區。HUD 已移到左上、右上和底部，主要戰場保持清楚。

## 目前能測試的戰鬥
WASD／方向鍵移動、Space/J 三段連擊、Q/K 閃避、1 霓虹範圍斬、2 電磁脈衝、F 神經超頻、R 重置遭遇戰。敵人會接近、蓄力預告、攻擊和恢復；超頻會累積失控，臨界時觸發神機錯亂與反噬。

## 目前還不是完整遊戲
這是**純 2D 程式繪製的偽 3D 戰鬥原型**，不是 3D，也不是完成的正式戰鬥系統。正式方向動畫、更多武器與晶片、Boss 多階段、處決、掉落、數值平衡、手把支援及完整關卡仍待開發。畫面已能實際執行，但使用者最終美術驗收尚未完成。

新戰鬥原型仍獨立放在 `games/neon_eden_steam/prototypes/2d_pseudo3d_combat/`；正式主場景 Rainport 沒有被取代。

完整設計：[NEON_EDEN_COMBAT_DESIGN.md](docs/NEON_EDEN_COMBAT_DESIGN.md)  
新 GPT 入口：[GPT_START_HERE.md](docs/GPT_START_HERE.md)  
下一聊天完整提示詞：[NEXT_CHAT_PROMPT.md](docs/NEXT_CHAT_PROMPT.md)

---

# H42.2｜純 2D 偽 3D 戰鬥畫面已成功執行（2026-12-20）

**這次終於產生 Godot 真正執行的戰鬥畫面，不是生圖，也不是真正 3D。**

- Godot Core CI #67：**success**  
  [查看完整測試與截圖流程](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50634444967)
- 戰鬥截圖 artifact #17368773720：  
  [下載 NEON-EDEN-2D-Pseudo3D-Combat-Lab（包含兩張 PNG）](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50634444967/artifacts/17368773720)
- 實際輸出畫面：原始 PNG **640×360**，2 倍像素預覽 **1280×720**。
- 原始 PNG SHA-256：`161d0a9a82eeafa5344be53982e7475a4d58ab83ec8850d13fa753c5c8fb50ed`
- 2× PNG SHA-256：`8c9d2ead0902073387eee561f9906d1ff06a2b8650003c64d8ac6610dfcde90e`
- Artifact ZIP SHA-256：`ae5d3f16184c019ed139b11e9fb644c81e762c5ef9d9c6f729098ec9c0187594`

## 目前畫面實際呈現
- 斜角等角菱形地板、霓虹邊界、立體切面建築、積水波紋與雨絲。
- 玩家使用現有像素人物圖集；敵人使用程式碼定義的像素矩陣。
- 角色／敵人以三層 Sprite Stacking 製造厚度，依腳底深度排序。
- 兩種敵人、血量條、破防條、敵人紅色攻擊預告區。
- HUD 已重新安排到左右上角及下方，避免遮住中央戰場。
- 戰鬥按鍵：WASD／方向鍵移動、Space/J 連擊、Q/K 閃避、1 範圍斬擊、2 電磁脈衝、F 神經超頻、R 重置。

## 目前狀態
**這是可操作的戰鬥展示原型，不是完成的正式遊戲。** Godot 解析、smoke tests、雨港畫面擷取與偽 3D 戰鬥畫面擷取已通過；但角色完整方向動畫、武器動畫、Boss 多階段、晶片配裝、數值平衡和長時間遊玩測試尚未完成。使用者的最終美術驗收仍待確認。

最近另有一個小更新，讓 R 重置後也回到相同的敵人站位與預告狀態；該更新的 CI #68 正在排程／驗證中。請新聊天先檢查它的最新狀態，再決定是否需要重新擷取畫面。不要把 #67 的成功誤寫成 #68 也已通過。

**正式主場景仍是 Rainport。** 新戰鬥原型放在獨立測試資料夾，未經使用者接受及整合測試前不可取代主場景。

完整玩法與技術規格：[NEON_EDEN_COMBAT_DESIGN.md](docs/NEON_EDEN_COMBAT_DESIGN.md)。  
新聊天接手入口：[GPT_START_HERE.md](docs/GPT_START_HERE.md)；直接交接提示詞：[NEXT_CHAT_PROMPT.md](docs/NEXT_CHAT_PROMPT.md)。

---

**完整戰鬥設計文件：** [NEON EDEN 原創戰鬥系統設計](docs/NEON_EDEN_COMBAT_DESIGN.md)，整理視角技術、連擊／閃避／武器／晶片、敵人 AI、Boss、超頻失控和未完成項目。

# H42.1｜NEON EDEN 戰鬥方向重整：純 2D 偽 3D 等角動作戰鬥（2026-12-20）

## 這次做了什麼
我們沒有把遊戲改成真正 3D。新的戰鬥預覽是 **Godot Node2D 純 2D 繪製**，利用等角投影、菱形地磚、立體切面、精靈堆疊、腳底深度排序、逐像素角色、雨水／積水、霓虹光效與攻擊預告區，讓畫面看起來有空間深度。

另外建立了獨立的戰鬥展示場景，原本雨港主場景不會被覆蓋：
- 戰鬥程式：[`iso_combat_lab.gd`](games/neon_eden_steam/prototypes/2d_pseudo3d_combat/iso_combat_lab.gd)
- 場景入口：[`iso_combat_lab.tscn`](games/neon_eden_steam/prototypes/2d_pseudo3d_combat/iso_combat_lab.tscn)
- 真實執行畫面擷取：[`capture_2d_combat_screenshot.gd`](games/neon_eden_steam/tests/capture_2d_combat_screenshot.gd)

## 戰鬥原型目前包含
- WASD／方向鍵八方向移動，斜角地面座標換算成畫面位置。
- 三段近戰連擊，第三段傷害較高；攻擊有方向與距離判定。
- 閃避、短暫無敵時間、成功避開敵人預告攻擊會回復能量。
- 霓虹斷層範圍斬擊、電磁脈衝追擊。
- 敵人會靠近、蓄力、顯示紅色攻擊範圍、出招、進入恢復空檔。
- 敵人有血量、硬直累積與 BREAK 破防。
- 神經超頻提升戰力；失控值滿時觸發神機錯亂，包含控制反轉、自動攻擊、承受傷害增加，以及結束後的反噬。
- 立體切片角色、敵人像素矩陣、等角建物、地面格線、積水波紋和雨絲。

**目前這是可操作原型，不是已完成的正式戰鬥系統。** 目前有兩種測試敵人，還沒有正式職業武器組、Boss 多階段、裝備技能樹與完整平衡。

## 參考作品如何吸收優點
- 《楓之谷 2》：借鑑立體空間中的走位、技能範圍辨識、Boss 預告與場地互動；不採用真正 3D 模型。
- 《紀元：變異》（ANNO: Mutationem）：吸收賽博龐克城市氛圍、像素人物與豐富場景的結合、近戰／槍械／爆炸物多武器方向，以及武器晶片自訂的概念；我們仍以純 2D 偽 3D 管線實現。
- 自有特色：把「神經超頻—失控—神機錯亂—反噬」變成戰鬥抉擇，而非只做一般能量條。

參考資料：  
- [Steam《紀元：變異》官方介紹](https://store.steampowered.com/app/1368030/ANNO_Mutationem/?l=tchinese)：官方介紹其 2D／3D 融合、探索、劍擊、射擊、連招、手榴彈、處決與晶片武器自訂。  
- [PlayStation《紀元：變異》官方介紹](https://store.playstation.com/zh-hant-tw/concept/10001119)：官方說明其橫向與多軸操作體驗。  
- [NookGaming 試玩評論](https://www.nookgaming.com/anno-mutationem-demo-preview/)：評論指出部分攻擊動作承諾過長、連續操作不夠靈活；我們應避免把閃避鎖死在攻擊動畫後，需設計清楚的取消窗口。

## 目前狀態與下一步
- [ ] Godot 4.8 CI 解析、smoke test 與戰鬥畫面擷取：新流程已加入，等待最新結果。
- [ ] 下載並檢查 2D 戰鬥實際 PNG，修正畫面比例、文字、角色辨識度和攻擊提示。
- [ ] 完成四／八方向角色動作、武器差異、受擊／擊退／倒地動畫。
- [ ] 加入 Boss 階段、弱點部位、破防與場地危險。
- [ ] 將經測試的戰鬥模組整合回主遊戲；在驗收前不更換雨港主場景。
- [ ] 每輪同步更新首頁與 GPT 交接文件。

**重要：純 2D 是硬性方向。禁止加入 Node3D、Camera3D、MeshInstance3D 或用真正 3D 場景取代此原型。** 不使用 ImageGen，不使用生圖素材。CI 成功不等於畫面品質驗收通過。

---



---

# H41.1｜雨港美術重做版已執行並產生真實截圖（2026-12-20）

**上一版美術已被使用者退回；本輪已實際修改，而不是只補企劃文件。**

- Godot Core CI #22 / [50630934200](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50630934200)：**success**，專案解析、smoke tests、Xvfb/OpenGL 啟動、runtime screenshot 擷取與上傳全部成功。
- Source commit：`e77d5ff9a21571d21c759dfa207969108bae3d9b`。
- Screenshot artifact：[`NEON-EDEN-Rainport-Runtime-Screenshot` #17367737480](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50630934200/artifacts/17367737480)。
- 原始 PNG：320×180，SHA-256 `5ac8bc39aa5022b1ea4ee2652de9b91fa990d34c907fa331455a2b890cdf963e`。
- 本輪視覺改動：四名角色改成 26×38 像素、四格步行姿態與角色獨立色盤；角色以快取貼圖加堆疊切片渲染；雨港店面增加側牆透視、屋頂、窗框、窗光、雨棚、招牌、工具／貨架／貨櫃細節；HUD 收斂；Dual-Grid 路面恢復。
- **視覺狀態：明顯改善中的原型，仍未取得使用者最終美術驗收。** 目前仍需四／八方向專屬角色原畫、更多動作、建築模組化、室內／巷弄、材質細節和氛圍 polish。禁止稱為最終商業品質。
- 下一輪截圖流程已升級，會同時保存原始 PNG 與 4× nearest-neighbor 預覽。
- 不使用 ImageGen，不消耗生圖額度。


# H41｜美術驗收退回，雨港角色與街景重新設計（2026-12-20）

**使用者驗收：H40.2 上一張雨港畫面不合格。** 原因是建築過度矩形化、人物尺寸和輪廓不足、道路材質簡化、HUD 遮擋場景。CI 成功只證明程式可執行，不代表美術通過。

## H41 已修改
- PixelCharacterAtlas：四名主要人物重畫為 26×38 原創像素角色，包含髮型、五官、服裝分層、裝備／醫療物件、角色專屬色盤和四格步行姿態。
- Texture2D 快取：角色影格在 ready 時預先建立貼圖，再做兩層堆疊，避免每幀逐像素 draw calls。
- Rainport：修理舖、夜市、診所、貨櫃區重新構圖；增加側牆透視、屋頂、窗框、窗光、牆面紋理、雨棚、招牌、貨架、工具、貨櫃結構與街道物件。
- HUD：移除常駐任務大橫條與控制按鍵列，只保留角落狀態；初始畫面不再自動顯示長訊息。
- Dual-Grid 濕地已重新接回新道路底層。

## 驗證
- H41 首次 CI #20 因一行迴圈縮排／作用域錯誤失敗，已修正。
- 新 CI #22 / 50630934200：Godot 4.8 專案解析與 smoke tests 已成功；runtime 擷取正在執行，尚未做視覺驗收。
- 新版 runtime screenshot 完成後必須下載並檢視；未檢視前不可說美術改善已通過。
- 不使用生成圖，不消耗生圖額度。

## 美術底線
1. 主要人物在 1280×720 預覽中要能辨識臉部、髮型、服裝和裝備。
2. NPC 必須有不同輪廓，不可只換顏色。
3. 建築必須有正面／側面、屋頂、門窗、招牌、材質與功能道具。
4. 地面必須有鋪面、排水、積水、反射和路邊物件。
5. HUD 不得遮住主要場景。
6. 真實遊戲畫面檢視與使用者接受才算美術驗收。


# H40.2｜雨港真實執行畫面已擷取，繁體中文顯示修正（2026-12-20）

**Godot Core CI 第 16 輪：success**
- Run: [50629777868](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50629777868)
- Source commit: `43541dd2393f80eaf770f892695750a5c1071e51`
- 新增 CJK 系統字型候選：Microsoft JhengHei、Noto Sans CJK TC、PingFang TC、Microsoft YaHei 等；CI 安裝 `fonts-noto-cjk`，繁體中文不再顯示方框。
- Godot 4.8 專案 import、核心 smoke tests、Xvfb/OpenGL runtime 啟動、PNG 擷取與工件上傳全部成功。

**真實遊戲畫面**
- Artifact: [NEON-EDEN-Rainport-Runtime-Screenshot #17368105294](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50629777868/artifacts/17368105294)
- 原始 PNG：320×180 邏輯畫布；SHA-256：`38de0d3c5c48397f2edfc5129491f44152b77ae48df476e4f7fc49ca13a661d7`
- ZIP digest：`c32b0f6ab4b84110be47664e5a14c170c5cda870bf594ed07a259d44108f9db8`
- 這是實際 Godot 遊戲場景的執行截圖，不是概念圖；可用 nearest-neighbor 4×放大檢視。
- **視覺評價仍為原型：** 地面／店面有基本色塊和層次，角色仍是 16×16 像素矩陣與兩影格，完整四／八方向原畫、建築細節、室內、環境粒子與完整美術 polish 尚未完成。不能說已達最終商業品質。
- H40.2 仍不使用任何圖像生成，不消耗生圖額度。


# H40.1｜雨港程序化 2D 光影與地形技術切片（2026-12-20）

- 已新增 Dual-Grid 16 過渡 pattern（乾地／積水兩類），並接入雨港路面。
- 已新增 Sprite Stacking helper，角色使用兩層像素厚度切片；支援矩陣四分之一旋轉，但完整四／八方向角色原畫仍待製作。
- 已新增高度場法線圖與 CanvasTexture（diffuse／normal／specular），雨港積水使用它。
- 雨港新增三個 PointLight2D 動態光源；角色和三個調查物件依腳底 Y 座標排序。
- smoke tests 新增地形 bitmask、法線方向、材質貼圖、堆疊旋轉及 Y-sort 測試。
- **驗收界線：** 程式測試不等於畫面品質驗收；本輪沒有真實遊戲視窗截圖，仍需 runtime 美術驗收。
- 不使用任何生圖額度。


# H39.1｜純程式角色像素圖集與自動驗證通過（2026-12-20）

**本輪已提交 GitHub：** `12d7c57dea3725c526ecc5f3115be5e018369c23`

- 新增 `games/neon_eden_steam/scripts/pixel_character_atlas.gd`：玩家、季衡、余姨、黎醫師各有獨立輪廓、服裝色盤及兩張步行／動態影格。
- 雨港場景已改用角色圖集繪製；玩家移動會切換步行影格，NPC 有輕微待機循環。
- Smoke test 新增四角色圖集、玩家動畫影格差異、NPC 輪廓差異、未知角色防呆檢查。
- **Godot Core CI #50627954757：success**；Godot 4.8 專案解析及核心遊戲測試全部成功。
- **TANK 5 Android validation #50627954753：** 截至本段更新時仍在 Android SDK 後續建置流程，尚未確認 APK build／upload 結果；不要把 Godot CI 當 Android APK 驗證。
- 美術仍是程式化第一階段：尚未完成四方向動畫、表情／動作影格、碰撞與自由探索街區、室內和正式 runtime 截圖。不可宣稱達成商業級美術驗收。
- 不使用任何生圖額度。下一步：四方向移動／碰撞／可探索區域，再補動作動畫與 runtime 畫面驗收。

**最新工作入口：** `games/neon_eden_steam/project.godot`；交接先讀 `docs/GPT_START_HERE.md`。

---

# H39｜NEON EDEN 正式增加 Steam／PC 遊戲線與程式化 2D 美術（2026-12-20）

**給玩家／專案所有人：** 現在已建立獨立的 Godot 4.8 Steam／PC 專案。主角可以在雨港街區移動，與季衡、余姨、黎醫師互動，調查三項證據並作出不同結局；釣魚、打撈、修理、熱湯、遊戲幣、經驗與本機存檔已進入第一個垂直切片原始碼。

**美術可以不用任何生圖額度。** 遊戲以 GDScript 手工像素矩陣、角色獨立調色盤、建築／店面模組、雨、招牌光和濕地反射直接繪製 2D 場景。當前是程式化美術第一階段，不是最終美術驗收；要持續增加角色逐格動畫、室內、材質和街區層次，並比對使用者指定的原始參考圖。

- **Steam 發行決策：** 獨立買斷遊戲＋免費 Demo；首發離線可玩，不依賴雲端 AI、NFT 或訂閱。完整規劃：[Steam 發行與收益路線](docs/STEAM_RELEASE_AND_REVENUE_ROADMAP.md)。
- **程式化美術：** [2D 像素美術管線](docs/NEON_EDEN_PROCEDURAL_PIXEL_ART_PIPELINE.md)。
- **遊戲專案入口：** [games/neon_eden_steam](games/neon_eden_steam/README.md)。
- **新交接入口：** [GPT_START_HERE.md](docs/GPT_START_HERE.md)；下一位 GPT 先讀這裡，再查最新 Actions。
- **Godot CI #1：** `50626518629` 的初始規則／存檔測試成功。Godot Core CI #2 / `50627338915` 雖顯示 success，但日誌曾發現 `GameState` script compile error，故不算乾淨驗證；已修正並加上 script-load hard test，待新一輪 CI。
- **品質實話：** 目前屬第一個可操作開發垂直切片；尚未完成實際視窗截圖走關、手把／Steam Deck 驗收、完整正式美術、Steam 商店頁或收入。不要把 CI 成功當成遊戲品質通過。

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

- **H38.2 驗證狀態校正：** Android validation #601 / `50625317760` 在 Android SDK 安裝階段因後續文件提交造成的 workflow concurrency 而 cancelled，沒有進入 APK 編譯步驟；這不是程式測試失敗。#117 Full Native 與 #568 Android validation 仍是目前可確認的應用程式原始碼建置成功證據。下一個 GPT 必須重新查最新 Actions，不可把 cancelled 當作 pass 或 fail。

---

# H38.1 GPT 交接與最新驗證狀態（2026-12-20）

**給人類：** 這個專案的主體是 NEON EDEN 遊戲。長期要做成玩家能培養、會主動學習和提問、可隨主人跨手機／電腦移動的 AI 夥伴。現在先把遊戲真正做漂亮、做得能玩，再逐步實作 AI 夥伴。

**給下一位 GPT：** 請先讀 [GPT_START_HERE.md](docs/GPT_START_HERE.md)，再按其中順序讀美術驗收、主規格、AI 自主學習規格和交接文件。不要要求使用者編輯程式；由 GPT 自行接手、開發、測試和更新交接。

- **自主學習規格：** [EDEN LINK 自主學習與共同成長引擎](docs/EDEN_LINK_AUTONOMOUS_LEARNING.md) 已完成文件；五類記憶、好奇心佇列、主動提問、受控研究、技能卡、反思評估和共同成長目前都尚未實作成可用 AI 功能。
- **產品／商業規格：** 已建立 DFINITY 一頁合作提案與合作／收入計畫；尚未寄送、尚無資助／採購／收入，也沒有承諾訂閱費會由 DFINITY 支付。ICP 的 Motoko／Canister 實作尚未開始。
- **最近程式驗證：** Full Native #117 / ID `50622441910` 全流程 **success**；Android validation #568 / ID `50622675249` **success**。前者通過世界規則、原生 Prepare、ARM64 APK、APK 內容驗證與上傳；後者通過 Android UI／launcher build 與 debug APK 上傳。
- **這不是遊戲品質驗收：** 仍沒有 Android Emulator 完整走關證據，也沒有 TANK5 真機／手把實測。H36.2 使用者截圖已被判定美術／內容不合格；目前只能稱技術原型。
- **本輪新增文件：** `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`、`docs/GPT_START_HERE.md`、`docs/DFINITY_PARTNERSHIP_PITCH.md`、`docs/DFINITY_PARTNERSHIP_AND_REVENUE_PLAN.md`。

舊版 H37／H36 CI 快照在下方作為歷史紀錄保留；**一律以本節、GPT_START_HERE 和最新 GitHub Actions 查詢為準**。

---

# H38 最新決策｜AI 夥伴可以主動學習、提問並與主人共同成長

NEON EDEN 要培養的不是一個只會聊天的角色，而是一位有好奇心、會主動問問題、在授權範圍內研究與練習、會記住經驗並修正做法的 AI 隨行夥伴。每次學習都必須留下可檢查的記憶、技能或任務結果，並能在手機／電腦間延續同一個角色。

完整交接規格：[EDEN LINK 自主學習與共同成長引擎](docs/EDEN_LINK_AUTONOMOUS_LEARNING.md)。目前已完成規格，AI 自主學習程式尚未實作；不可把產品概念說成可用功能。

---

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


---

# NEON EDEN 最新進度 H35｜雨港第一章進入可操作原型（2026-12-20）

> **新聊天接手規則：先讀本段，再讀「下一聊天提示詞」與「完整交接」。不得要求使用者重述需求。每次聊天結束，必須把本次實際變更、進度、CI 結果、未完成事項與下一步同步更新到本專案首頁 README。**

## 給玩家看的進度

**作品方向：** 原創純 2D 賽博龐克生活冒險 RPG。人物走成熟、精緻、接近《Cyberpunk 2077》氣質的 2D 角色設計；城市以等角／斜俯視 2D 呈現。絕不使用 3D 或 2.5D。畫面採極簡 HUD，優先支援實體搖桿。

**本次新增的雨港內容：**
- 探索畫面移除常駐任務卡、資源數字清單、標題橫幅與派工大按鈕；主畫面只留小型生命值。
- 實體遊戲控制器連線時隱藏虛擬觸控控制；觸控模式使用低干擾移動盤與 A／B／X 圖示。
- Start／Menu 開啟簡潔選單；生活派工收進選單，不再佔據探索畫面。
- 雨港主線「第七分鐘失蹤」加入證據狀態、事件去重與四種結局；加密本機存檔升級到 v4，舊 v3 可讀取並在下次保存時遷移。
- 現有資料終端可取得技術證據；完成診所補給後可取得病患監測證據；向季衡購買轉運票可取得貨運帳本證據。
- 港邊新增手動釣魚流程：拋竿、等候魚訊、在時限內收竿；成功可取得額外身份牌線索。
- 取得至少一條核心證據後，舊地鐵的第 09 號月台入口才會顯現；玩家要自己走到入口，不用任務箭頭。可選擇公開廣播、交給診所、交給地下檔案商或自行封存，選擇會寫入本機任務存檔並影響後續 NPC 對話。

## 真實工程狀態

- 開發分支：`tank5/9400e-g720mc12-foundation`
- 本次目前可見分支 HEAD：`5b2efd19fa1d389fda04ccdb9cdd1b074037be1b`
- 主要遊戲程式：`android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java`
- 任務狀態模型：`android/app/src/main/java/dev/nxnative/android/RainportMissingSevenMission.java`
- 任務 JVM 測試：`android/app/src/jvmtest/java/dev/nxnative/android/RainportMissingSevenMissionJvmTest.java`
- CI 已加入任務 JVM 測試；城主反攻測試期待與神機錯亂負荷規則也有針對性修正。

## 驗證狀態（最後查詢快照）

- Full Native ARM64 APK run **#95 / 50615919199：in_progress**，當時仍在 .NET SDK 安裝階段；尚未進入規則測試、Android APK 編譯與 APK 上傳。
- Android ARM64 validation run **#429 / 50615919169：in_progress**，當時仍在 Checkout 階段；尚未完成硬體驗證、Gradle build 或 APK 上傳。
- 上述是最後一次查詢快照；新聊天必須重新查 Actions，不能沿用狀態。
- 尚無本次版本的 Emulator 實際截圖／錄影，也沒有 8849 TANK5 真機搖桿測試證據。
- Canvas 中的人物與建築仍含幾何佔位圖形。高精度 2D 角色、正式 sprite atlas、tilemap、方向動畫仍待製作。先前生成圖只屬概念稿，不是實際遊戲畫面。

## 玩家可查看的文件

- [雨港第一章：第七分鐘失蹤（人類可讀玩法介紹）](docs/NEON_EDEN_H35_RAINPORT_PLAYABLE_CHAPTER.md)
- [完整下一聊天提示詞](docs/NEXT_CHAT_PROMPT.md)
- [完整工程交接](docs/CHATGPT_HANDOVER.md)
- [UI／2D 美術規格](docs/TANK5_CYBERPUNK_UI_SPEC.md)
- [截圖與實機證據紀錄](docs/NEON_EDEN_SCREENSHOT_LOG.md)
- [本次工作紀錄](docs/WORKLOG/2026-12-20-neon-eden-h35-first-playable-chapter.md)

## 下一階段

1. 重新查 run #95／#429；修正所有測試或編譯問題，拿到真實 APK。
2. 以 Android Emulator 實際啟動雨港，測主線三條證據、釣魚、第 09 號月台、四種結局、存檔重載與極簡 HUD。
3. 驗證 USB-C／Bluetooth 控制器連線、選單導覽、隱藏觸控按鈕和斷線恢復；模擬器與 TANK5 真機分開記錄。
4. 製作高精細、成人比例、成熟賽博龐克氣質的原創純 2D 角色與場景資產，逐步替換幾何佔位畫法。
5. 擴展雨港生活技能：釣魚深化、採集／打撈、種植、料理、工坊製作、NPC 日常作息與更多章節分支。
6. 不破壞 TANK5 Native Switch 工具、既有 G1-a 內容、加密本機存檔與 Local CRED／World 資產隔離。


---

# H34.2 CI 失敗根因與修正（2026-12-20）

- Full Native run #83（ID `50614475295`）最終 `failure`；失敗發生在 `Validate TANK 5 hardware and NEON EDEN world rules` 的 `CityLordExileProgressionJvmTest`，沒有進入原生 Prepare／Gradle APK build。
- 失敗原因：測試在「沒有進行中的 counter-siege 時嘗試奪回城市」的情境使用 `expectIllegalArgument`，但領域模型正確拋出 `IllegalStateException`（目前流程狀態不允許），所以測試的例外類型期待錯誤。
- 已修正測試：`android/app/src/jvmtest/java/dev/nxnative/android/CityLordExileProgressionJvmTest.java`，只把該斷言改成 `expectIllegalState`；沒有修改或放寬 CityLordExileProgression 遊戲規則，也沒有刪除測試。
- 修正提交：`a2454dd5619af603a81d60a169c3cee946471f3a`。目前尚未取得這個修正提交的新 CI 執行結果；必須在接手時確認 Actions 是否已觸發並讀取結果。
- Validation run #389（ID `50614475380`）已 `completed / cancelled`，未完成測試；不得當成通過。
- HUD 程式修改仍是 source commit `d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`，尚未通過這次完整 APK 流程。
- 雨港 G1-b 關卡設計：[第七分鐘失蹤](NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md)，目前是設計文件，尚未實作。

[雨港 G1-b 關卡設計](docs/NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md) · [最新交接提示詞](docs/NEXT_CHAT_PROMPT.md)

# H34.1 最新 CI 狀態校正（2026-12-20）

- Full Native APK run #83（ID `50614475295`）：最新查詢仍為 `in_progress`；Job 正在安裝 native build prerequisites，尚未進入 NEON EDEN／APK 編譯步驟，不能宣稱通過。
- TANK5 validation run #389（ID `50614475380`）：已變為 `completed / cancelled`；驗證 job 在 Android SDK 安裝步驟遭取消，沒有完成 NEON EDEN 規則測試。不可把它寫成 pending 或 success。
- 這兩個狀態是本次最新查詢快照；接手時要重新查 GitHub Actions，不得假設仍是同一狀態。
- 新增雨港 G1-b 第一章關卡設計：[第七分鐘失蹤](NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md)。文件定義三種調查路徑、四種處理結局、NPC／生活系統後果及驗收條件；目前只是設計，遊戲程式尚未實作。

[雨港 G1-b 關卡設計：第七分鐘失蹤](docs/NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md)

# H34 最新進度（2026-12-20）— 極簡 HUD 已進 Android 原始碼

- **已提交 Android 程式修改**：`NeonEdenCanvas.java` 的探索 HUD 已縮到小型生命值；移除常駐任務卡、資源清單、標題橫幅、派工按鈕、說明文字。
- **觸控模式**：透明圓盤＋A／B／X 圖示；選單小圖示開啟本地派工面板；觸控 hitbox 已同步更新。
- **實體控制器**：程式新增 Android InputDevice 檢查，識別非 virtual 的 SOURCE_GAMEPAD／SOURCE_JOYSTICK，偵測到時隱藏虛擬控制；原有按鍵／搖桿軸路徑保留。
- Source commit：`d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`。
- **CI 尚未完成**：完整 ARM64 APK run #83（ID `50614475295`）in_progress；規則驗證 #389（ID `50614475380`）pending。
- **尚未完成**：Emulator 實際 PNG／錄影、TANK5 USB-C／Bluetooth 真機驗收、主選單改造、正式 2D sprite／tilemap／角色動畫。
- **美術升級**：規格更新為成熟賽博龐克氣質、高精細手繪／數位繪製純 2D 人物，不用粗糙像素小人或幾何色塊充當最終美術。場景需有分層、遮擋、雨光反射、冷暖光和生活細節。
- 下一步：先確認 Actions #83／#389，取得 emulator 實際畫面證據，驗證搖桿自動隱藏／斷線恢復，再開始正式 2D 美術資產管線。

[最新接手提示詞](docs/NEXT_CHAT_PROMPT.md) · [UI／美術規格](docs/TANK5_CYBERPUNK_UI_SPEC.md) · [實際畫面證據紀錄](docs/NEON_EDEN_SCREENSHOT_LOG.md) · [交接紀錄](docs/CHATGPT_HANDOVER.md)

# H33 最新進度覆蓋：純 2D 人物方向與控制器優先極簡 HUD（2026-12-20）

- 最新需求：人物要有《Cyberpunk 2077》成熟賽博龐克人物氣質，但改為原創純 2D；UI 再減少、操作簡單直觀、支援實體搖桿、不要常駐大量提示。
- 已完成：本聊天產生一張 2D 霓虹城市概念圖，確認視覺方向可往成熟賽博龐克人物、等角 2D 城市推進。這是概念稿，不是遊戲實機畫面或程式資產。
- 新增規格：探索畫面至少 90% 留給世界；地圖預設收起；技能列僅戰鬥／主動呼叫時顯示；取消常駐任務卡、距離數字、資源列表、按鍵圖例、派工入口、漂浮提示；互動最多一個短提示。
- 控制器：USB-C／Bluetooth；左搖桿移動、A 互動／確認、B 返回、Start／Menu 選單；控制器連線後預設隱藏虛擬控制，斷線恢復；選單支援搖桿焦點；攻擊與技能可自訂。
- 尚未完成：上述 HUD 改造尚未進入 Android 原始碼；尚未完成控制器切換的 Emulator／TANK5 真機驗收；純 2D 正式 sprite、tilemap、動畫尚未完成。
- 工程下一步：先盤點並實作 Canvas HUD 減法與 controller-first 切換，再建立 2D sprite／tilemap pipeline；保留原生 Switch 工具、G1-a 任務與 H29 派工。

[最新完整交接與實作順序](docs/NEXT_CHAT_PROMPT.md) · [極簡 HUD 規格](docs/TANK5_CYBERPUNK_UI_SPEC.md) · [概念圖／實機截圖證據界線](docs/NEON_EDEN_SCREENSHOT_LOG.md)

# H32 最新交接首頁（2026-12-20）— 純 2D × 生活探索

**使用者最新決定：** NEON EDEN 採純 2D，不做 3D／2.5D。美術參考 RO、Tree of Savior 的 2D RPG 角色與場景細節，以及 Fallout 2 的等角構圖和廢土環境敘事。HUD 必須精簡，拒絕免洗手遊式滿版 UI。

**生活感是核心玩法：** 玩家可以手動走路探索，採集、釣魚、種植、料理、製作、演奏、營火分享料理、照護賽博寵物、住宅布置、擺攤和跑商隊；NPC 有日常作息、關係和記憶。24 小時派工只是輕量補充，不能取代手動生活技能。

**H32 快速入口**
- [完整專案盤點與交接](docs/NEON_EDEN_H32_PROJECT_AUDIT_AND_HANDOVER.md)
- [純 2D 美術、極簡 HUD、六城 18 職業](docs/NEON_EDEN_VISUAL_DIRECTION_SIX_CLASSES.md)
- [可移動探索與瑪奇式生活世界](docs/NEON_EDEN_H32_LIVING_WORLD_LIFE.md)
- [最新進度](docs/NEON_EDEN_PROGRESS.md)
- [下一聊天完整提示詞](docs/NEXT_CHAT_PROMPT.md)
- [完整交接紀錄](docs/CHATGPT_HANDOVER.md)
- [本階段工作紀錄](docs/WORKLOG/2026-12-20-neon-eden-h32-2d-living-life.md)

**實際狀態：** 雨港 Canvas G1-a 幾何佔位原型和 H29 本地派工已有原始碼；H30/H31 職業與城主反攻是 Java 規則模型／JVM 測試。正式 2D sprite／tilemap、真正生活技能玩法、模擬器截圖、TANK5 真機驗收、ICP Canister 尚未完成。

---

<div align="center">

![TANK5 Cyberpunk Forge](assets/tank5-cyberpunk-overview.svg)

# TANK5 原生最佳化器
### TANK5 Native Optimizer · Cyberpunk Forge

**專為 8849 TANK 5／Dimensity 9400e／Immortalis-G720 打造的 Android 手機端 Switch 原生遊戲平台**

[完整產品規格](docs/TANK5_CYBERPUNK_UI_SPEC.md) · [開發交接與最新提示詞](docs/CHATGPT_HANDOVER.md) · [完整 APK 建置](https://github.com/UUPIECENO/tank5-native-optimizer/actions/workflows/tank5-native-apk.yml)

</div>

---

# 最新交接快照 H31｜2026-12-20

**新聊天請先讀：[唯一完整接手提示詞 H31](docs/NEXT_CHAT_PROMPT.md) · [最新交接紀錄 H31](docs/CHATGPT_HANDOVER.md) · [可驗證進度看板 H31](docs/NEON_EDEN_PROGRESS.md) · [H29 工作紀錄](docs/WORKLOG/2026-12-20-neon-eden-h29-local-dispatch.md)**

- **產品方向：**將成熟開放城市賽博龐克 RPG 的沉浸、任務自由和生活感重新創作成原創 2D 斜俯視／等角 2.5D Android 遊戲；以《Cyberpunk 2077》作高層次體驗標竿，不複製其受版權保護內容。
- **實際程式：**G1-a 已有獨立 NeonEdenActivity／Canvas、雨港手動探索、霧雀／季衡／黎醫師、資料終端、補給商店、診所支線及本機存檔。畫面仍是幾何佔位美術，G1-b 完整章節未完成。
- **最新 APK CI：**[Full Native run #30 成功](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048)，source e4be15319f1fb57324ef553c017efd9380914de2，artifact 17355757397，APK 0.1.2 Debug，SHA-256 ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da。
- **H29 實作：**雨港 Canvas 已接入本地 24H 派工 UI，含三種 Starter 工作、倒數、到期領取、本地 CRED／素材餘額；派工帳本與雨港故事存檔使用 Android Keystore AES-GCM slot。
- **存檔限制：**Root／Hook／程式修改與離線時間前推仍可能影響 Local-only 資料；本地 CRED 不可交易、兌 ICP 或上鏈。
- **真實畫面：**仍沒有 H29 Android PNG 或 8849 TANK 5 真機截圖／驗收；SVG 是派工面板設計示意，不能代替實機畫面。
- **經濟硬規則：**六城轉蛋、強化、保護材料只使用正常遊玩取得的 CRED，絕不直接或間接付費；裝備不修理、不耗耐久、不折舊、不死亡掉落。+9 以上強化可能爆裂單件，已登錄外觀保留，成功後出現薄型發光膜。
- **收益方向：**現階段以 X 推廣後玩家自願直轉 ICP 到開發者自有錢包為優先；不經遊戲代收、不抽佣、不提供遊戲權益回饋。尚無已驗證收款地址或實際 ICP 收入。

![H29 本地派工面板設計示意（非遊戲實機截圖）](assets/neon-eden-local-dispatch-panel.svg)




---

# 最新大型玩法：六城領主戰、公會攻城與反通膨經濟

![NEON EDEN 六城領主戰、六座城市 Boss、城主稅收與經濟平衡設計示意圖（非實機截圖）](assets/neon-eden-six-city-siege-economy.svg)

**最新規格已整理：** 六座城市各有獨特商業、Boss、Boss 刻印與攻城地形；公會以三階段攻城爭奪 7 天城市治理權，城主可從 NPC 商店服務稅取得遊戲內稅收分配。城主所得不是 ICP，不可兌現。

**經濟規則：**
- 裝備沒有耐久、修理費、折舊或死亡掉落，玩家可以長期珍藏自己的裝備。
- 稀有／傳奇／神話物品與 Boss 卡低供給、掉落規則公開、有綁定碎片保底；不賣掉率。
- CRED 由有限任務／事件產生，以製作、鑲嵌、義體校準、消耗品、交通、商隊、城市建設和攻城後勤等真正 Sink 控制通膨。
- 稅收分配只是轉移，不能冒充貨幣消耗；基金支出到系統服務才是 Sink。

完整規格：[六城攻城與反通膨經濟](docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md)。

## 本階段真實進度

- G0：六城、Boss、公會攻城、城主稅收、稀有供給與經濟平衡已完成文件化。
- G1-a：TANK5 Home 入口、獨立 NeonEdenActivity／Canvas、雨港場景、手動移動、三位 NPC、資料終端、簡易敵人、CRED 商店、診所補給支線與本機存檔已存在原始碼；完整 G1-b 任務尚未完成。
- APK 證據：Full Native run #30 已成功，Artifact 17355757397；APK SHA-256 ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da。
- 畫面證據：仍無 Android App 執行後的 screenshot artifact 或 TANK5 真機驗收；本圖是進度資訊圖，不是遊戲畫面。


## 第一階段收入模式｜X 推廣＋ICP 自願直接支持

**目前優先不是玩家市場抽佣，而是開發者在 X 分享真實遊戲進度，喜歡作品的玩家自願用自己的 ICP 錢包直接支持開發者自有錢包。** 不由遊戲代收、不託管、不代轉、不抽佣、不提供遊戲內商品／徽章／裝備回饋。收款地址需先核驗主網、格式和控制權，並完成小額測試才可公開；目前尚未有已驗證收款地址或入帳數據。

玩家裝備交易、怪物卡與 Boss 卡市場仍是長期遊戲玩法；第一版先用不兌現 CRED mock market，真實 ICP 交易及平台佣金暫緩。



## 六城轉蛋與裝備強化：純遊戲幣，不是付費項目

**CRED 只由玩家正常遊玩取得。** 六城轉蛋、+1 至 +12 裝備強化、保護材料和城主分成都只能使用遊戲內 CRED；不出售 CRED／抽數／強化次數，不接受台幣、信用卡、Google Play、ICP 或其他代幣，也不允許付費禮包／通行證間接贈送。CRED 不可提領、換 ICP 或上鏈。

- 六城轉蛋只抽當地限定外觀，不抽戰力。
- 城主分成只是玩家已消耗 CRED 的遊戲內重新分配，不是真實收益。
- 裝備可登錄永久衣櫃；+9 以上自願強化有爆裂風險，已登錄外觀保留；成功可產生薄型發光膜。
- 開發者 ICP 收益仍獨立來自 X 推廣後玩家自願直轉錢包，不與遊戲權益掛鉤。

[六城轉蛋／衣櫃／強化完整規格](docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md)

## G1-a 最新實際原型與完整 APK

![目前 G1-a 進度資訊圖（非遊戲截圖）](assets/neon-eden-progress-dashboard.svg)

已寫入原生 Canvas 原型：霧雀主線、季衡有限庫存補給攤、黎醫師診所補給支線、CRED、醫療包、彈藥、轉運票和本機存檔。完整 ARM64 APK CI run #30 已成功；**目前尚無 TANK5 真機截圖或真機驗收**。

- [工程盤點報告](docs/NEON_EDEN_ENGINEERING_AUDIT.md)
- [run #30 完整原生 APK CI](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048)
- [六城玩法總規格](docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md)
- [最新下一聊天提示詞](docs/NEXT_CHAT_PROMPT.md)

## 最新交接入口｜新聊天請先讀這裡

![NEON EDEN 開放城市 RPG 設計示意圖（非實機截圖）](assets/neon-eden-city-rpg-direction.svg)

**下一個 ChatGPT 聊天請先讀 [NEXT_CHAT_PROMPT.md](docs/NEXT_CHAT_PROMPT.md)。** 這份文件整理固定平台、唯一分支、完整 RPG 方向、真實開發狀態、最新 APK CI 證據、下一階段 G1 任務及每階段強制交接清單，避免只讀到過期歷史章節。

- [最新完整交接提示詞](docs/NEXT_CHAT_PROMPT.md)
- [收益策略與 ICP 商業化完整報告](docs/NEON_EDEN_MONETIZATION_PLAN.md)
- [最新交接紀錄 H20](docs/CHATGPT_HANDOVER.md)
- [原創開放城市 RPG 設計規格](docs/NEON_EDEN_CITY_RPG_DIRECTION.md)
- [可驗證進度看板](docs/NEON_EDEN_PROGRESS.md)

- [完整玩法系統：職業、行商、怪物卡、六城攻城](docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md)
- [六城領主戰、城主稅收與反通膨規格](docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md)
- [真實遊戲圖片／截圖證據紀錄](docs/NEON_EDEN_SCREENSHOT_LOG.md)
- [最新六城經濟階段工作紀錄](docs/WORKLOG/2026-12-20-neon-eden-six-city-siege-economy.md)
- [本階段工作紀錄](docs/WORKLOG/2026-12-20-neon-eden-open-city-rpg-pivot.md)


---

![TANK5 掌上主機體驗流程](assets/tank5-console-experience.svg)

## 這到底是什麼工具？

這是一套讓 **8849 TANK 5 在 Android 手機上匯入、準備、管理並執行自己合法取得的 Nintendo Switch 遊戲備份**的原生遊戲平台。

它不是一般手機清理器，也不是只改 XCI／NSP 副檔名的轉檔工具。核心使用 Valhall Native／Peanuts Native 原生 Android 遊戲執行環境，搭配手機端原生匯入器與 Prepare engine。

### XCI／NSP 到手機遊玩的流程

程式原始碼已具備以下原生路徑：

1. **遊戲來源**：原生匯入 API 支援 NSP／XCI／NSZ／XCZ；目前首頁選檔流程可處理資料夾、.nup 與 .nsp，單一 .xci 檔案的完整 UI 匯入流程尚待補齊。
2. **資料處理**：可將 NSP／XCI／NSZ／XCZ 原生匯入成專案使用的 `.nup` 封裝；未壓縮 NSP／XCI 亦有 direct read 路徑。
3. **必要資料**：使用者自行提供合法取得的遊戲檔案與所需 `prod.keys`。App 不內附遊戲、金鑰、韌體或 BIOS。
4. **Prepare**：手機端原生 Prepare engine 處理遊戲 pack、相容資料與相關工作。
5. **啟動**：遊戲進入原生 Android 執行環境，後續以每款遊戲的版本與實測結果建立相容 profile。

**重要：原始碼與雲端 APK 建置具備這些路徑，不代表每款遊戲都已在 TANK 5 真機測試成功。** 遊戲是否能啟動、畫面／音訊／操作是否正常、能否存檔與長時間穩定，必須逐款驗證。

## 你要求的功能與真實狀態

| 功能 | 目前狀態 | 下一步 |
|---|---|---|
| NSP／NSZ／XCZ 匯入介面與處理路徑 | <badge>原生程式已有</badge> | TANK5 真機匯入與遊玩驗證 |
| 單一 XCI 檔案從首頁直接匯入 | <badge color="warning">介面流程未完成</badge> | 加入 XCI 選檔、權限／空間檢查與原生處理流程 |
| NSZ／XCZ 壓縮格式 | <badge>原生程式已有</badge> | 真機檔案與 Prepare 測試 |
| 手機端 Prepare／遊戲庫 | <badge>原生流程已有</badge> | 完整新手流程與逐款驗證 |
| USB-C／Bluetooth 實體搖桿 | <badge>原生程式已有</badge> | TANK5 真機相容性測試 |
| 接上實體搖桿自動隱藏虛擬按鍵 | <badge color="success">修改版 APK CI 成功</badge> | TANK5 真機測試 |
| 虛擬搖桿版面、透明度、大小與每款遊戲設定 | <badge>原生程式已有</badge> | Cyberpunk Forge 介面整合 |
| App 多國語言 | <badge color="warning">尚未完成</badge> | zh-TW／en 完整在地化，再擴充 |
| 遊戲內語言 | <badge>已有獨立處理</badge> | 依遊戲語言支援測試 |
| 懶人匯入、一鍵 Prepare、白話救援 | <badge color="warning">開發中</badge> | 加入遊戲精靈與狀態卡片 |

### 虛擬搖桿：接上實體控制器就不擋畫面

目前原生控制器介面有三種顯示模式：

- **Auto**：支援的實體控制器接入並成功分配給遊戲玩家後，自動隱藏虛擬按鍵；最後一支控制器離線後恢復。
- **On**：即使接著實體控制器，也保留虛擬按鍵。
- **Off**：不顯示虛擬按鍵。

本階段已將 Auto 隱藏時機從「第一次按下按鍵」提前為「控制器成功接入並分配玩家」。仍保留使用者明確選擇同時使用觸控與實體控制器的特殊模式。控制器修改版 run #21 已完整建置成功；仍待 TANK 5 真機確認 USB-C／Bluetooth 接入、玩家分配、Overlay 隱藏與斷線恢復。

## 多國語言：不能把遊戲語言當成 App 翻譯

目前可確認 Android 資源有英文底稿與部分西班牙文；App 尚未完成繁體中文全介面。程式中的 `GameLanguage` 是設定 Switch 遊戲內語言，並非 App UI 的翻譯。

語言開發順序：**繁體中文 zh-TW → English → 日本語 → 한국어 → 简体中文 → Español／Français／Deutsch／Português (Brasil)**。App 語言與遊戲語言分開設定，預設跟隨手機語言，也能手動切換；缺少翻譯時回退英文。

## 懶人模式：不用懂技術也能玩

設計成一條清楚的流程：

**辨識 TANK5 → 選取自己的 XCI／NSP → 自動檢查檔案／金鑰／儲存空間 → 一鍵 Prepare → 開始遊戲 → 監測 → 必要時安全救援。**

首頁只呈現三件事：**目前狀態、代表什麼、下一步做什麼**。大型檔案會有處理階段、進度、取消與重試；錯誤先講人話，再提供一個最安全的建議。Vulkan、driver、title ID 等技術細節可展開，不強迫新手閱讀。

未來智慧診斷採「本機收集 → 分類問題 → 白話解釋 → 提供安全步驟 → 使用者同意後執行 → 記錄結果」。不要求付費 API，也不會預設上傳遊戲檔、金鑰、存檔或私人資料。

## TANK5 專屬硬體

| 項目 | 目標 |
|---|---|
| 裝置 | 8849 TANK 5 |
| SoC | MediaTek Dimensity 9400e |
| 韌體識別 | MT6989T-e／MT6989T |
| GPU 家族 | Arm Immortalis-G720 |
| GPU 核心數 | MC12 僅在 renderer／driver 明確回報時確認 |
| Android ABI | arm64-v8a |
| Package | `dev.nxnative.android.tank5` |

系統讀值、規格推定與真機尚未測試的資訊會分開顯示，不製造 GPU 溫度、FPS 或相容率。

## Cyberpunk Forge 介面方向

午夜藍黑、電光青、紫光、琥珀提示與珊瑚紅危險狀態。視覺必須服務操作，不為了霓虹犧牲可讀性。

主要畫面：Home Command Deck、Game Library、TANK5 Control Center、Vulkan Lab、Driver Safety Center、Per-game Tuning、Performance Telemetry、Recovery Desk、Update Center。

## 已驗證建置與目前限制

### 最近一次成功的完整原生 APK CI

<badge color="success">run #21 完整成功</badge>

- [GitHub Actions run #21](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593002252)：Controller AutoHide 舊版完整 APK 成功。\n- [GitHub Actions run #23](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593888676)：zh-TW 第一階段完整原生 APK 已成功建置；Artifact ID `17353201880`，ZIP digest `sha256:99bc08ab27bdcd1c9ecc05994805dcfdeecc25748cd06c109fe53d07ca04bce9`。
- 完整 ARM64 APK、真實 Android Prepare engine、APK 內含 Prepare assets 驗證、zipalign、APK v2 簽章、16 KB ELF 檢查及 artifact upload 全部成功。
- Artifact ID：`17352433479`；ZIP digest：`783067b2243d595554b1515d9e9332e95f2c1b519c068d58e7df1eef6549e98a`。
- APK package：`dev.nxnative.android.tank5`；version：`0.1.2`；APK 大小：142,077,466 bytes。
- APK SHA-256：`728afb3cf98462d871ae63d82d69588f4297029d29d38bf22cc6fa95e0135733`。
- 16 個 ARM64 原生函式庫全部 `PT_LOAD 0x4000`（16 KB）；原生 Prepare assets 均存在。
- [開啟 run #21 並下載 artifact](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593002252)

**限制：** 這是 debug APK，不是正式 Release；仍未在 TANK5 真機驗證遊戲啟動、音訊、畫面、存檔及 USB-C／Bluetooth 控制器行為。\n\n[從 GitHub Actions 下載 APK Artifact](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593002252/artifacts/17352433479)

### 驅動安全規則

- Android System Vulkan 是 TANK5 預設安全選擇。
- MaliSX2 僅供手動測試；PanVK 是實驗性，不自動啟用。
- 使用者手動設定優先於 AutoTune。
- 不用補幀數字冒充原生 FPS；電池溫度不是 GPU die 溫度。
- 不自動刪除遊戲資料或存檔；危險操作需清楚說明並確認。

## 目前開發階段

- **P0 原生基礎**：NSP／XCI 匯入、Prepare、direct path、遊戲執行與控制器底層已有程式路徑。
- **P1 控制器不遮擋**：成功分配實體控制器就 Auto 隱藏的修改版 APK CI 已成功；待 TANK5 USB-C／Bluetooth 真機驗收。
- **P2 懶人匯入與繁中引導**：首頁空遊戲卡與加入遊戲類型選擇已提交第一批 zh-TW 程式修改；run #23 完整原生 APK 建置成功；Artifact ID `17353201880`；TANK5 真機驗收仍待執行。
- [Cyberpunk Forge 手機端完整 UI 規格](docs/TANK5_CYBERPUNK_UI_SPEC.md)
- [最新開發工作紀錄](docs/WORKLOG/2026-12-20-console-experience-xci-controls-localization.md)
- [跨聊天接手紀錄與完整新聊天提示詞](docs/CHATGPT_HANDOVER.md)
- [TANK5 硬體與 G720 證據規則](docs/TANK5_9400E_G720_MC12.md)
- [完整 APK CI 工作流程](https://github.com/UUPIECENO/tank5-native-optimizer/actions/workflows/tank5-native-apk.yml)

每個有意義階段都要同步更新這個首頁、UI 規格、工作紀錄與接手提示詞。使用者不需要重新描述需求或手動改程式。

---

**產品範圍固定：只開發 8849 TANK 5 的 Android 手機端 App，不開發 Windows／PC 桌面版。**



### XCI 匯入介面缺口（已列為下一個 P2 任務）

原生 JNI 匯入器的註解列出 NSP／XCI／NSZ／XCZ → .nup，並提供 extractExefs 給 direct NSP／XCI 路徑；但目前 MainActivity 的「加入遊戲」選項仍是資料夾、.nup 或 NSP Box 的 .nsp，Nup.extOf 亦只辨識 .nup／.nsp。因此不能把單一 .xci 手機選檔匯入說成已完成。

下一步需實作 SAF XCI 選檔、檔案可讀性與空間檢查、必要時安全複製／暫存、keys 檢查、原生匯入或 direct extraction、可取消進度、失敗清理與重試；不可默默複製大型檔案或刪除原檔。


### 最新 XCI／NSP 入口說明

原生 JNI 已有 NSP／XCI／NSZ／XCZ probe、writeNup、extractExefs，LibraryScanner 也支援掃描這些副檔名；但 MainActivity 首頁 Add game 尚未接上單一 XCI 選檔匯入。現有 .nsp 檔案入口主要讀取 NSP Box plaintext NSP，不能宣稱任意加密 NSP 或單一 XCI 已可從首頁直接匯入。

### 最新 zh-TW 程式修改

- I18n.java：2519b587590cfbd532774355427dc2a60540003b。
- MainActivity.java：1a31dcf04648fe9c4e2574aaac2420df4d3ebe5d。
- [完整原生 APK run #23](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593888676)：已成功建置；Artifact ID `17353201880`。仍未完成 TANK5 真機驗收。
- [最新交接提示詞](docs/CHATGPT_HANDOVER.md) 已加入 XCI SAF Wizard 下一階段任務。


---

# NEON EDEN：AFTERLIGHT｜賽博龐克 RPG × ICP 全球世界

![NEON EDEN 系統架構圖](../assets/neon-eden-icp-architecture.svg)

![NEON EDEN 遊戲探索與成長循環](../assets/neon-eden-game-loop.svg)

**這個專案新增一款規劃內建於同一支 TANK5 Android App 的原創 2D 賽博龐克動作 RPG。** 目標不是陽春打怪，而是一座可以生活、探索、交友、解謎、戰鬥、收集和長期成長的霓虹城市。

### 世界與玩法
- 探索雨夜下城、玻璃花園、赤紅列車、記憶教堂與虛空核心。
- 有自己的房間、家具、收藏、夥伴與城市景觀。
- NPC 有個性、作息、關係、任務和記憶；玩家選擇會改變部分街區、商店、路線與劇情。
- 主線有多章節與不同結局方向；支線包含懸疑調查、人物故事、街區治理、機械寵物、秘密廣播與製作社群。
- 即時 2D 戰鬥、職業、閃避反擊、技能、怪物圖鑑、多階段 Boss、裝備詞綴、套裝與製作。
- 角色會進化外觀、技能、職業和夥伴；TANK5 原生遊戲使用的共鳴獎勵有限、使用者自願、不可提款。

### 高評價作品研究整合
研究 Baldur's Gate 3、Disco Elysium、Stardew Valley、Outer Wilds、Hollow Knight、Hades、Cyberpunk 2077 的玩家評價與設計長處。只借鑑多解法任務、探索發現、生活節奏、角色關係和 Boss 讀招，不複製原作內容。

### ICP／DFINITY 全球共用世界與收入目標
先完成離線本機 RPG，再以 Internet Identity 和 ICP Canister 加入角色同步、好友、公會、全球非同步 Boss、排行榜與賽季。免費本體，收入以明碼標價外觀、基地裝飾、夥伴、賽季和劇情章節為主；玩家自持錢包自願付款，後端核驗 Ledger 後才交付。

**商業目標是逐步讓收入足以支應 GPT 訂閱及必要營運費用，不保證盈利。** 不賣付費戰力、不賭博抽卡、不承諾空投或遊玩提款。任何私密錢包資料不進公開 repo。

### 目前真實進度（2026-12-20）
| 項目 | 狀態 |
|---|---|
| G0 世界觀、主線／支線藍圖、生活系統、UI、ICP 收益架構、Steam 研究、完整提示詞與圖解 | 文件已建立 |
| G1-a 原生 Canvas 原型（入口／雨港／移動／三位 NPC／商店／診所支線／簡易敵人／存檔） | source 已存在；完整 ARM64 APK run #30 成功；TANK5 真機待驗 |\n| G1-b 完整任務、敵人 AI、背包、掉落、Boss、聲畫與 screenshot tests | 尚未完成 |
| G2 NPC、主支線、秘密探索與區域後果 | 尚未實作 |
| G3 生活、房間、夥伴、製作、進化 | 尚未實作 |
| G4 正式原創美術、動畫、音樂與音效／TANK5 真機 | 尚未實作／實測 |
| G5–G6 ICP 身分、同步、好友、公會、全球 Boss | 尚未實作 |
| G7–G8 ICP 測試網商城、主網營運與收入 | 尚未實作；目前沒有 ICP 收入 |

### 可直接接手的完整文件
- [完整 RPG 產品企劃＋下一聊天開發主提示詞](NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md)
- [下一個聊天的獨立完整交接提示詞](docs/NEXT_CHAT_PROMPT.md)
- [Steam 高評價作品設計研究與任務藍圖](NEON_EDEN_STEAM_DESIGN_RESEARCH.md)
- [ICP／DFINITY 全球共用世界與收益架構](NEON_EDEN_ICP_ARCHITECTURE.md)
- [實際完成／未完成進度看板與 G1 驗收](NEON_EDEN_PROGRESS.md)
- [TANK5 Cyberpunk UI 規格](TANK5_CYBERPUNK_UI_SPEC.md)
- [跨聊天接手紀錄](CHATGPT_HANDOVER.md)

**下一個真正的程式里程碑：G1-b 完成可玩垂直切片。** G1-a 已有雨港手動探索、三位 NPC、有限庫存補給商店、診所支線和小型 CRED 經濟；run #30 完整原生 APK CI 成功。下一步先在 TANK5 真機驗收並加入真實截圖測試，再補完整任務、Inventory、敵人 AI 和 Boss。


---

# 最新遊戲方向更新｜NEON EDEN：AFTERLIGHT

![NEON EDEN 開放城市 RPG 設計示意圖（非實機截圖）](assets/neon-eden-city-rpg-direction.svg)

**這款 RPG 已由一般刷怪型規劃升級為「開放城市沉浸感」的原創 Android 2D 賽博龐克 RPG。** 以成熟開放城市 RPG 的體驗深度為品質標竿，但不是 Cyberpunk 2077 移植版；不拆包、不轉換、不複製原作角色、城市、任務、台詞、音樂、美術、UI 或程式。

玩家生活在原創主城 **Vesper 霧環城**。遊戲核心包含：
- 連接街區自由探索，能進入商店、住宅、屋頂、地下交通與工業設施。
- 任務有潛行、駭入、交涉／交易、槍械／近戰等多解法，選擇會改變 NPC、派系、商店和街區。
- 無固定職業；自由配置體能、反射、技術、神經、交涉、義體、武器和技能。
- 即時戰鬥、掩體、視線、裝填、彈藥、駭入、警戒和有反制機制的 Boss。
- NPC 日程與關係、街區事件、公寓／工作間、電台、收藏和義體改裝。
- 原創聲畫、動畫、視差雨城和霓虹環境；橫向手機優先，支援觸控與實體控制器。

ICP／DFINITY 全球同步、好友、公會和全球事件會在本機遊戲穩定後逐步加入；離線主線不依賴錢包。收益以自願明碼購買外觀和內容擴充為主，不能保證收入。

### 詳細文件
- [原創開放城市 RPG 詳細設計](docs/NEON_EDEN_CITY_RPG_DIRECTION.md)
- [完整 Master Prompt／跨聊天主提示詞](docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md)
- [實際進度與 G1 驗收看板](docs/NEON_EDEN_PROGRESS.md)
- [RPG UI 規格](docs/TANK5_CYBERPUNK_UI_SPEC.md)
- [本次方向調整工作紀錄](docs/WORKLOG/2026-12-20-neon-eden-open-city-rpg-pivot.md)
- [最新交接與下一聊天完整提示詞](docs/CHATGPT_HANDOVER.md)

### 目前進度（務必如實）
- G0：原創 2D 開放城市 RPG 設計文件與概念圖已建立。
- G1-a：Android 入口、Canvas 雨港場景、手動移動、三位 NPC、季衡有限庫存補給攤、黎醫師診所補給支線、簡易攻擊、CRED／藥包／彈藥／轉運票與本機保存已存在；完整任務、敵人 AI、背包、Boss 和正式聲畫仍未完成。
- ICP：Canister、Internet Identity、社交、商城、收款和收入尚未實作。
- TANK5 RPG 真機驗收：尚未執行。

### 每階段透明交接
每個開發階段結束或暫停，都必須更新專案首頁、進度看板、Master Prompt、UI 規格、Worklog、Handover、圖解和下一聊天可直接執行的完整提示詞；附 commit、CI、artifact 和真機證據。不能只在聊天口頭總結。


---




## G1-a：已存在的 Android 原生互動原型

![NEON EDEN G1-a 進度資訊圖（非遊戲截圖）](assets/neon-eden-progress-dashboard.svg)

**這不是只有企劃：原始碼裡已經有第一版可操作原型。** TANK5 首頁有 NEON EDEN 入口，獨立 Activity 會顯示雨港下層 Canvas 畫面，玩家可以手動移動、跟 NPC 對話、調查資料終端和攻擊一台簡化巡邏機械；有小型本機進度保存。

- [工程盤點：目前程式真正能做什麼、限制在哪裡](docs/NEON_EDEN_ENGINEERING_AUDIT.md)
- [MainActivity 首頁入口原始碼](android/app/src/main/java/dev/nxnative/android/MainActivity.java)
- [NeonEdenActivity 原始碼](android/app/src/main/java/dev/nxnative/android/NeonEdenActivity.java)
- [NeonEdenCanvas 原始碼](android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java)
- [最新可驗證進度](docs/NEON_EDEN_PROGRESS.md)
- [六城轉蛋／衣櫃／強化規格（純 CRED，不是付費項目）](docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md)

**目前限制：** 美術仍是 Canvas 幾何佔位圖，三位 NPC 和一條診所補給支線屬早期原型；完整主線結局、多解法、NPC 日程、Boss AI、背包物件 ID、裝備／刻印卡、商人職業／商隊、玩家市場、音樂音效均未完成。對應商店／支線 source 已通過完整原生 APK run #30；但仍沒有 App 執行截圖或 TANK5 真機驗收，不能把資訊圖當實機圖。

## NEON EDEN 如何產生收益

![NEON EDEN 收益與 ICP 付款架構（設計示意，非已部署系統）](assets/neon-eden-revenue-architecture.svg)

**商業策略：免費序章／Demo 建立玩家，再以一次性支持者包、角色與武器外觀、公寓裝飾、完成後的故事章節、原創 OST／數位美術集取得收入。** 不賣戰力、不賭博抽卡、不做 Play-to-Earn、不宣稱玩家能靠遊戲提款。

### 付款分流
- Google Play 版本：依 Google Play 規定，數位商品原則上使用 Play Billing。
- Direct APK 版本：完成法規與安全審查後，才評估玩家自持 ICP 錢包付款。
- 兩種版本共用商品權益資料，但付款驗證器分開；不能在 Play 版內暗中導流外部 ICP 付款。

### 真實進度
收益策略、價格假設、付款架構與成本報告已完成文件化；商品目錄、商城 UI、Canister、錢包、Ledger 付款、退款、主網和實際收入均尚未實作。目標是逐步支應 GPT 與營運成本，不保證獲利。


- [收益策略與 ICP 商業化完整報告](docs/NEON_EDEN_MONETIZATION_PLAN.md)
- [收入／付款架構圖（設計示意，非已部署系統）](assets/neon-eden-revenue-architecture.svg)
- [收益階段與進度](docs/NEON_EDEN_PROGRESS.md)




## 六城轉蛋的最新澄清｜純遊戲幣，不是付費項目

**每座城市的轉蛋機只消耗玩家正常遊玩取得的 CRED。** CRED 不出售、不用 ICP／現金購買、不賣抽券或抽數，也不以付費會員、通行證、付費禮包或商品贈券間接增加抽數。轉蛋只提供外觀；城主取得的分成是綁定遊戲內 CRED，並非真實收入。

即使不是付費項目，我們仍會公開獎池、機率、保底及重複品兌換規則，作為公平承諾。


## 城市轉蛋規則｜純遊戲幣，不是付費項目

每座城市的轉蛋機只消耗玩家透過正常遊戲賺取的 CRED。**不出售 CRED、抽數或轉蛋券，不可用 ICP／現金／付費會員／付費通行證／付費禮包間接取得抽數。**轉蛋只提供外觀；城主分成也是不可兌現的遊戲內 CRED。即使是非付費玩法，仍會主動公開獎池、機率與保底，作為公平承諾。

完整規格：[六城轉蛋、外觀衣櫃與臨界強化](docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md)。

### 最新工程交接入口
- [G1 原生原型工程盤點](docs/NEON_EDEN_ENGINEERING_AUDIT.md)
- [下一聊天完整接手提示詞](docs/NEXT_CHAT_PROMPT.md)
- [最新完整交接紀錄 H20](docs/CHATGPT_HANDOVER.md)
- [六城轉蛋、外觀衣櫃與臨界強化完整規格](docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md)
- [六城攻城與遊戲經濟](docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md)
- [本次「純遊戲幣轉蛋」澄清工作紀錄](docs/WORKLOG/2026-12-20-earned-currency-gacha-correction.md)


---

# 最新交接快照 H24｜2026-12-20

**下一個 ChatGPT 聊天必須先讀：**
- [H21–H24 唯一下一聊天提示詞](docs/NEXT_CHAT_PROMPT.md)
- [H24 完整交接紀錄](docs/CHATGPT_HANDOVER.md)
- [H24 可驗證進度](docs/NEON_EDEN_PROGRESS.md)
- [H24 工作紀錄](docs/WORKLOG/2026-12-20-neon-eden-h24-housing-icp-design.md)

## 六城住宅與 ICP 收益方向

![六城私人住宅與 ICP 功能解鎖設計圖（非遊戲實機畫面）](assets/neon-eden-housing-districts.svg)

六城各有永久私人住宅：雨港港灣生活台、鐵潮機械工坊展間、冠霧全息檔案館、玻璃庭共生花圃、灰潮社區生活廳、失訊零訊記憶劇場。玩家透過 NEON EDEN Nexus 官網登入，以 ICP 一次性購買，永久解鎖該城生活、收藏與社交功能。**房屋不提供戰力、Boss 掉率、稀有裝備、CRED 產出或 PvP 優勢；不買房仍可完整遊戲。**

- [完整六城住宅與 ICP 權益規格](docs/NEON_EDEN_HOUSING_DISTRICTS_ICP.md)
- [NEON EDEN Nexus 官網與角色復歸規格](docs/NEON_EDEN_CHARACTER_LIFECYCLE_REVIVAL.md)
- [ICP 唯一 asset ledger 防複製](docs/NEON_EDEN_ASSET_LEDGER_SECURITY.md)
- [六城陣營／PvP／零界單件噴裝](docs/NEON_EDEN_SIX_FACTIONS_PVP_HIDDEN_CLASS.md)

## 收款實作策略
首版採玩家自持錢包逐筆簽署 ICP 付款，後端核驗 ICP Ledger 實際 block 後啟用房屋權益；個人 ICP 預存餘額延後到法律與資金保管審查後。Internet Identity 登入與錢包付款分開處理；網站與 Android 的 Principal 一致性必須實測。**官網、ICP 付款與住宅目前都尚未實作，沒有真實 ICP 收入。**

## 玩法重要修訂
零界行者每次死亡最多隨機噴出一件當時穿戴的合格裝備，直接落在地圖上供人爭奪；背包和倉庫不噴。這取代舊版「死亡箱整包掉落」設計。普通職業仍不噴裝。原資產以 ICP 唯一 asset_id 移轉，不能複製。


---

# 最新交接 H25｜交界廢都與 ICP 合規收益

- [H25 下一聊天完整提示詞](docs/NEXT_CHAT_PROMPT.md)
- [H25 完整交接紀錄](docs/CHATGPT_HANDOVER.md)
- [H25 可驗證進度](docs/NEON_EDEN_PROGRESS.md)
- [交界廢都、Boss 動態安全區與 Contract Zero](docs/NEON_EDEN_ECLIPSE_JUNCTION_NEUTRAL_CITY.md)
- [ICP 合規營收計畫](docs/NEON_EDEN_ICP_REVENUE_COMPLIANCE_PLAN.md)
- [神機錯亂者、六城 PvP 與單件噴裝](docs/NEON_EDEN_SIX_FACTIONS_PVP_HIDDEN_CLASS.md)
- [中央城住宅與六城住宅](docs/NEON_EDEN_HOUSING_DISTRICTS_ICP.md)
- [ICP 唯一裝備資產帳本](docs/NEON_EDEN_ASSET_LEDGER_SECURITY.md)
- [H25 工作紀錄](docs/WORKLOG/2026-12-20-neon-eden-h25-neutral-city-compliance.md)

![交界廢都世界架構示意（非實機截圖）](assets/neon-eden-eclipse-junction-state.svg)

**H25 設計更新：**六城之間新增不屬任何陣營的交界廢都。唯一安全區回火廢場在主線 Boss 重組／重生期間啟動；Boss 被六城擊殺後，安全解除，中央城全面 PvP。神機錯亂者專屬住宅在中央城失序居留帶，不是安全區。隱藏轉職需未轉職新角色親自從出生地闖入 Boss 核心找到「第七份無主委託 Contract Zero」。

**ICP 收益更新：**不規避法律。早期預設以合規法幣支付銷售住宅／角色服務，再由營運者透過合規渠道用自有資金購買 ICP；直接 ICP 商品付款需律師書面分類後才開啟；首版不代管玩家預存 ICP。以上均為設計，官網、Canister 和收款尚未實作。


---

# 最新交接 H28｜全球成長反哺本地世界

- [H28 下一聊天完整提示詞](docs/NEXT_CHAT_PROMPT.md)
- [H28 完整交接紀錄](docs/CHATGPT_HANDOVER.md)
- [H28 進度看板](docs/NEON_EDEN_PROGRESS.md)
- [本地＋ICP 全球雙世界架構](docs/NEON_EDEN_LOCAL_ONLINE_HYBRID_ARCHITECTURE.md)
- [本地存檔安全與跨世界防篡改](docs/NEON_EDEN_LOCAL_SAVE_SECURITY.md)
- [H28 工作紀錄](docs/WORKLOG/2026-12-20-neon-eden-h28-cross-progression.md)

![全球成長解鎖本地生活架構（非遊戲實機截圖）](assets/neon-eden-global-local-progression.svg)

全球職業、等級、Boss 勝利與裝備精通，會解鎖本地職業生活派工、研究活動、工坊圖樣及更高的本地每日收益。每日派工依全球等級從 20 提升至最多 28 Local CRED，但仍是每 24 小時點一次、每帳號一次結算。**本地貨幣、裝備、等級和 Boss 結果不能上鏈，也不能轉成 ICP 或全球資產。**

H28 已新增 LocalProgressionBenefits Java domain model、更新 LocalIdleEconomy、更新 JVM tests 和 Full Native CI 編譯清單；全球 profile 簽章驗證、UI 接線和 Canister 仍未完成。


## H29：本地生活台已接入雨港遊戲

- [本地派工實作說明](docs/NEON_EDEN_LOCAL_DISPATCH_IMPLEMENTATION.md)
- [H29 工作紀錄](docs/WORKLOG/2026-12-20-neon-eden-h29-local-dispatch.md)
- [下一聊天完整接手提示詞](docs/NEXT_CHAT_PROMPT.md)

![派工面板設計示意，非 Android 實機截圖](assets/neon-eden-local-dispatch-panel.svg)

首次點擊啟動 24 小時派工，到期回來點一次領取並啟動下一輪。缺席多日不累積；目前開放拆解回收、屋頂共生菜園、街區補給跑腿三種 Starter 工作。全球職業與等級同步尚未接入，現在不會把本機填入的全球資料當成真實進度。H29 Full Native run #62 因一處 Java 方法名不一致而在 APK compile 失敗，已修正為 `dispatchResourceName`；run #63 已再次通過 JVM rules 與 Prepare engine，最後查詢時 Gradle APK 打包進行中。仍無新 APK artifact、Emulator PNG 或 TANK5 真機驗收。


## H29 Full Native 建置修正狀態（2026-12-20）

- 上一輪 Full Native [run #62](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50607879802)（source `689bfab2be71772e8cc836acfb5b48bb70474140`）已通過 H29 JVM rules tests 與真正 Prepare engine build，但在 `compileDebugJavaWithJavac` 因 `NeonEdenCanvas` 呼叫未定義的 `resourceDisplayName(Resource)` 失敗；沒有 APK artifact。
- 已修正為現有 `dispatchResourceName(Resource)`，修正 source commit：`0ea848ace13dd740631040017ac58488535cdc69`。
- 新 Full Native [run #63](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206) 使用修正後 commit；已再次通過 Validate TANK5／NEON EDEN JVM tests，Prepare engine build 成功。
- **最後查詢時完整 Android Gradle APK build 正在執行中**；APK verification 與 artifact upload 尚未完成。不要將其描述為已成功或已可下載。
- Emulator screenshot 與 TANK5 真機測試仍未完成。


## H29 Full Native APK — 已成功（2026-12-20）

- GitHub Actions [Full Native run #63](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206)：**completed / success**；source commit `0ea848ace13dd740631040017ac58488535cdc69`。
- 成功項目：H29 JVM rules tests、真正 on-device Prepare engine、完整 ARM64 APK build、Prepare 資產存在性驗證、`zipalign -c -P 16`、`apksigner verify --verbose`、16 個 ARM64 ELF PT_LOAD 16 KiB alignment、package/version 驗證、artifact upload。
- Artifact：[TANK5-Native-Optimizer-Full-APK.zip](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206/artifacts/17358637987)，ID `17358637987`，119,027,233 bytes；到期 2027-01-19 09:41:05 UTC。
- ZIP SHA-256：`b77ac7ec357efb0a1642d045d1319e41bd96ecbe1b5495501845fdd3680c7878`。
- APK `nxnative-debug.apk`：package `dev.nxnative.android.tank5`，versionName `0.1.2`，versionCode `100200`，ABI `arm64-v8a`，142,143,026 bytes。
- APK SHA-256：`8dcc376d73bef25de100ed7fc216eaa6d32103fef073d727b47d8e46ed479b4d`。
- 已確認包含 Prepare engine 的 ARM64 libraries 與 `assets/pack/python.zip`、`tools.zip`、`version.txt`。16 個 ARM64 shared libraries 通過 16 KiB LOAD alignment。
- #62 曾因一處方法引用錯誤而 compile failure；已改為既有 `dispatchResourceName(Resource)`，#63 重建成功。
- **仍未完成：**Android Emulator 真正啟動／UI screenshot、8849 TANK 5 真機安裝／操作／控制器／長時間穩定性驗收。這是 Debug build，並非 Release／Google Play 發行版。


## H29 安裝前簽章／存檔警告

- [Debug signing 與本機存檔安全說明](TANK5_DEBUG_SIGNING_AND_SAVE_SAFETY.md)。Run #30 舊 APK 憑證 SHA-256 為 `572d931622595501dce7fb0dc717aebbe4a59eeddfac87d1c17fd2f20c36e56e`；H29 Run #63 APK 憑證 SHA-256 為 `c9e4116cef8fe821a8358467f42c96e4721e296dafa97588b4e4f1538196d4a9`，已確認不同。
- 若裝置已安裝 Run #30／其他簽章的同 package，Android 可能拒絕覆蓋安裝。**不要解除安裝或清除資料**；H29 Keystore 加密存檔尚無跨安裝匯出／還原功能。
- H29 APK 是 Debug build；固定 Release signing key 和 GitHub Secrets 尚未配置。


## H30：六城城主 Boss 返城與神機錯亂者反攻

- [H30 城主流亡、隨軍反攻、返城與全陣營均分規格](docs/NEON_EDEN_CITY_LORD_RETURN_AND_FACTION_REVOLT.md)
- [H30 工作紀錄](docs/WORKLOG/2026-12-20-neon-eden-h30-city-lord-return-revolt.md)

六城原城主 Boss 首次被攻陷後流亡中央城、移植技術並開隱藏區；六位全流亡後解鎖神機錯亂者公會反攻，原城主 Boss NPC 親自隨軍攻城。成功後同一 Boss NPC 回城恢復城主身分；城市淨 CRED 由全體合資格神機錯亂者帳號均分。H30 目前是 Java rules/test，Actions 待驗證，並非已上線多人攻城。


---

# H31 最新視覺方向與六城職業

**正式規格：** [NEON EDEN 視覺方向、六城職業、技能樹與生活技能](docs/NEON_EDEN_VISUAL_DIRECTION_SIX_CLASSES.md)

- 六城職業：雨港潮汐游擊者、鐵潮熔爐破陣師、冠霧稜鏡滲透師、玻璃庭共生調律師、灰潮灰燼守望者、失訊回聲編織者。
- 創角只有肉身人類；轉職才開始職業義肢改造。
- 想轉成別城特色職業，必須偷渡進該城並完成特殊轉職任務。
- 神機錯亂者只能由未轉職、未改造肉身人類在中央 ZEROHEART 接取；過度改造帶來高戰力與神經失序風險。
- 美術方向：2D 斜俯視／等角 2.5D、手繪像素細節與高品質 2D 光影融合；概念圖不是實機截圖。

**H31 仍是規格整合階段，沒有新增遊戲玩法程式碼。** 六城正式場景、職業技能、義肢動畫與中央城尚未完成。下一步先完成雨港 G1-b 可玩垂直切片。
[H31 工作紀錄](docs/WORKLOG/2026-12-20-neon-eden-h31-visual-classes.md)



## H39.1 角色像素圖集重構（2026-12-20）

- 新增 `games/neon_eden_steam/scripts/pixel_character_atlas.gd`：玩家、季衡、余姨、黎醫師各自擁有獨立輪廓、服裝像素矩陣、色彩方向與兩張走路影格；不使用生圖額度。
- `rainport_world.gd` 改由圖集讀取角色影格，NPC 有輕微待機循環，玩家移動時切換步行影格；保留原本遊戲互動與規則。
- Smoke test 新增四角色資料、玩家動畫影格差異、角色輪廓差異與未知角色安全回傳檢查。
- 本輪仍是程式化像素美術的第一階段，不等於已達正式商業美術品質；下一步要擴充四方向動畫、人物表情與更多動作，並改善可探索空間與碰撞。
