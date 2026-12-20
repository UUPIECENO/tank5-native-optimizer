# NEON EDEN CC0 像素素材入口

這是《NEON EDEN: AFTERLIGHT》Godot 4.8 Steam／Android 共用的外部像素素材目錄。

## 資料夾地圖

```text
res://assets/
├─ tilesets/
│  ├─ terrain/          # 64×32 等角地面、路緣、排水與水窪底圖
│  └─ architecture/     # 建築屋頂、牆面、側面、窗戶、捲門等模組
├─ signage/              # 直式霓虹招牌、店名牌、診所標誌
├─ characters/
│  ├─ player/            # 主角站立／走路 sprite sheet
│  └─ npcs/              # Kai、余姨等 NPC sprite sheet
├─ props/
│  ├─ market/            # 熱湯攤、湯鍋、燈籠、攤位配件
│  └─ street/            # 販賣機、資料終端、貨箱、冷氣機、通風口
├─ ui/
│  └─ icons/             # 小型 UI 圖示（非必要；UI 文字不放這裡）
└─ ASSET_CREDITS.md      # 每張外部素材的原始網址與 CC0 證明
```

## 先放哪裡

| 你下載的素材 | 放置位置 | 建議檔名 |
|---|---|---|
| 等角柏油路、地磚、路緣、積水底圖 | `tilesets/terrain/` | `rainport_ground_atlas.png` |
| 建築牆面、頂面、左右側牆、捲簾門、窗戶 | `tilesets/architecture/` | `rainport_architecture_atlas.png` |
| 直式招牌、霓虹字樣、診所標誌 | `signage/` | `rainport_signs.png` |
| 玩家人物 | `characters/player/` | `player_4dir.png` |
| Kai、余姨及其他 NPC | `characters/npcs/` | `npc_kai.png`、`npc_auntie.png` |
| 熱湯攤、湯鍋、桌椅、燈籠 | `props/market/` | `soup_stall.png` |
| 販賣機、資料終端、貨箱、AC、通風口 | `props/street/` | 依物件命名，例如 `vending_machine.png` |
| UI 小圖示 | `ui/icons/` | `ui_icons.png` |

請先保留下載素材的原始檔名與原始尺寸，不要自行壓縮、裁切或改成 JPG。若檔名不同，直接放進正確資料夾即可，整合時會建立對照表。

## 第一批最小素材規格

### A. 地面（最高優先）
- 檔名：`tilesets/terrain/rainport_ground_atlas.png`
- 基準單格：**64×32 px**，菱形 2:1 等角地磚。
- 建議圖集：8 欄 × 8 列（512×256 px）。
- 至少包含：4 種深色柏油變化、直／橫路緣與轉角、排水溝／人孔蓋、濕地或水窪底圖。
- 地磚必須能無縫拼接；不要把水面反射畫死在地磚內，反射會繼續由 Shader 動態處理。

### B. 建築（第二優先）
- 檔名：`tilesets/architecture/rainport_architecture_atlas.png`
- Atlas 基礎格仍使用 **64×32 px**；模組可以佔用基礎格的整數倍。
- 最小必需：屋頂頂面、左／右方向立面、正面牆、轉角／柱、窗戶、捲簾門、屋簷／女兒牆。
- 建議模組尺寸：牆面／側面 64×96 px；窗戶 64×64 px；捲門 128×96 px；屋頂邊條 128×32 px。
- 建築素材要有透明背景或清楚的 tile 邊界；最好提供不同受光面的版本，不要只有單張正面平面牆。

### C. 招牌（第三優先）
- 檔名：`signage/rainport_signs.png`
- 建議單件：**32×96 px** 或 **64×128 px**，透明背景。
- 最少 3 種：修理店青色招牌、熱湯攤琥珀招牌、診所青／白識別標誌；另有洋紅裝飾燈條更好。
- 招牌本體不必烘焙光暈，光暈交給既有 PointLight2D。

### D. 主角（第四優先）
- 檔名：`characters/player/player_4dir.png`
- 建議單格：**32×64 px**，透明背景、腳底置中、成人比例。
- 建議圖集：8 欄 × 4 列（256×256 px）；每列一個方向（下／左／右／上），第 1 格站立，其餘 7 格走路循環。
- 必須有清楚頭部、軀幹、長腿與鞋底；不要 Q 版大頭。若 CC0 圖包只提供 32×48 或 48×64，原圖仍可先放入，我會按實際格尺寸調整切圖設定。

### E. NPC（第五優先）
- 檔名：`characters/npcs/npc_kai.png`、`npc_auntie.png`
- 建議單格：**32×64 px**，透明背景。
- 每位 NPC 至少 4 格站立／待機、4 格走路；若只找到單張站立圖，也可以先放入作為第一階段素材。

### F. 熱湯攤與街道物件（第六優先）
- `props/market/soup_stall.png`：建議 **128×96 px** 或更大，透明背景，包含攤檯、湯鍋或遮雨棚；湯鍋／碗／燈籠可另拆 32×32 或 32×48 px。
- `props/street/vending_machine.png`、`data_terminal.png`：建議 **32×64 px** 或 64×96 px。
- `freight_crate.png`：建議 **64×64 px**。
- `ac_unit.png`：建議 **64×32 px**；`street_vent.png`：建議 **32×32 px**。

### G. UI 圖示（最後才需要）
- `ui/icons/ui_icons.png`：建議 16×16 或 24×24 px 格。
- HP／文字／互動提示仍由獨立高解析度 CanvasLayer 繪製，不使用低解析度字體貼圖。

## CC0 與檔案要求
1. **只收明確標示 CC0 1.0 Universal 的素材**；「免費下載」、「可商用」或「免署名」不等於 CC0。
2. 每批素材請在 `ASSET_CREDITS.md` 記錄素材名稱、原始下載頁 URL、作者／發布者、授權名稱、下載日期、原始檔名。
3. 不要只記圖片直連；要留授權說明頁，方便日後審查。若同一包混有不同授權，不能整包視為 CC0。
4. 保留 PNG 原檔、透明通道與像素原尺寸。不要先用平滑縮放；必要縮放只在 Godot 使用 Nearest。
5. 可以一包圖集含多種尺寸，但請同時提供每張圖的格尺寸／動畫列順序；不確定時先不要重切。

## Godot 4.8 匯入與執行規則
- TileMapLayer 與 Sprite2D／AnimatedSprite2D 的 CanvasItem Texture Filter 一律設為 **Nearest**；嚴禁 Linear。
- 關閉會造成像素邊緣混色的平滑縮放與不必要 mipmap；像素藝術材質使用 nearest sampling。
- 靜態地面與可重複建築模組優先以 TileMapLayer／TileSet AtlasSource 批次排列；唯一大型攤位、招牌與大型裝飾可用 Sprite2D，不為了減 Draw Calls 犧牲正確排序。
- 角色改由 AnimatedSprite2D／Sprite2D 動畫格載入；保留角色腳底為 Y-sort pivot。
- 原本已驗證的 CanvasModulate 夜色、PointLight2D 暖／冷光、三層 GPUParticles2D 雨、雨滴水花、積水反射 Shader、WorldEnvironment Glow 與高解析度 HUD 必須保留。
- CanvasModulate 先統一壓暗環境；必要時只對背景建築套用個別 modulate，角色與互動焦點不要被重複壓暗。
- Steam PC 與 Android 共用同一批 PNG／TileSet；Android 端再量測真機 FPS、記憶體與溫度，不以 CI 結果推定效能。

## 目前狀態
此目錄是素材收件／規格區。**目前尚未替換場景幾何，也尚未導入任何外部圖檔。** 等你放入第一批 PNG 後，再建立 TileSet、TileMapLayer、SpriteFrames 並實際擷取 Vulkan 截圖驗收。
