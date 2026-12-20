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

# H43.2｜程序光影與等角建築升級（CI #137 SUCCESS）

## 本輪驗證
- Source `ae27d8956cf5b123b43330dc3b535d8b96f612bb`；Godot Core CI #137 / Run `50643723373` SUCCESS。
- 主街 Artifact #17372963432：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50643723373/artifacts/17372963432
- ZIP SHA-256：`109124f17a58693a12ac9a6d5721b0543e9bd1b2a2afd4d5a619faea6632a3e2`
- Main street PNG 1280×720：`c29476e2ac7778d96d41cac158893f8cdb1e456e46a103b765b263a3f72475cb`
- Main street PNG 2560×1440：`3732d6413cbb4ffed3b24c684c7a15d19da37c3a2f21faceb4a59207a6b65434`

## H43.2 管線新增
- `CanvasModulate` 用 `#3A4666` 作深藍環境底光。
- 由程式建立 RGBA radial texture（中心不透明、邊緣透明），掛載在多組 PointLight2D：琥珀暖光、青色修理舖／診所／資料終端、洋紅招牌，以及寬範圍藍色環境補光。
- 建築三面固定值：roof `#2B364E`、lit wall `#1E2638`、shadow wall `#111622`；輪廓與結構轉角使用 `#4A608A` 1px 線。
- 角色腳下有 contact ellipse shadow；主角和 Kai 的四段飄帶以 sin wave 動態更新。
- 三層 GPU rain 使用程式生成的斜向 streak texture；另有手繪即時雨絲與雨滴擴張圈。
- Puddle shader 提高 reflection strength，使用 screen-space sine wave 讓倒影亮度／位置有細微變化。
- 所有靜態環境仍在載入時烘焙成 RGBAH ImageTexture；雨絲／水花／角色／波紋維持動態。

## 驗證及範圍
- Godot 4.8 Mobile/Vulkan Import、Smoke Test、正式世界 capture、Combat capture、Rainport street capture 與 artifact uploads 全部成功。
- 真實截圖已打開檢查；不以 CI 成功取代使用者最終美術驗收。
- TANK5 Android 真機 FPS 仍未量測。

---

# H43.1｜程序美術管線與最新真實場景（CI #133 SUCCESS）

## 最新驗證
- Source commit `f94cf392550234d3a51d37150099875436ea1bd5`；Godot CI #133 / Run `50641551248` success。
- 主街 Artifact #17372511431；戰鬥 #17371864431；正式 Rainport #17372606005。
- 三個場景輸出 1280×720 PNG 和 2560×1440 2× nearest preview，均已打開檢查。

## 已執行的程序美術
- 24×48 logical 角色矩陣，ImageTexture 48×96；正式 Rainport draw rect 也是真正 24×48。
- 八色 Palette Lock；角色／建築像素矩陣在載入階段建好並快取。
- 主街用 64×32 等角座標，背景 skyline 由不同高低樓體、窗格、天線和警示燈構成；修理舖／熱湯攤／診所均有分層立面。
- 店面包含捲簾門、窗格、外露管線、AC 外機、直式像素招牌、屋頂女兒牆和閃爍警示燈。
- FastNoiseLite irregular puddle mask + mirrored sin-wave reflection shader；雨粒子三層、熱湯蒸氣、WorldEnvironment glow、PointLight2D。
- 固定背景由 SubViewport 一次烘焙為 RGBAH ImageTexture；Xvfb runtime capture 必須檢查快取非空。Headless smoke 只測資源和邏輯。
- UI 專用 CanvasLayer，專案 canvas_items stretch；HDR screenshot 轉 RGBA8 + linear-to-sRGB。

## H133 畫面檢視結果
- 主街：港區樓群更豐富、余姨熱湯中文招牌可見、診所紫色大面縮為暗色金屬面、街角有路柱／電力箱／垃圾桶／路燈。
- 戰鬥：不再有大型 arena outline 或長斜 curb；保持小型 drain detail。
- 正式 Rainport：角色顯示不再壓扁。
- **不代表商業美術 pass**；仍待使用者驗收，並需持續提高建築細節、道路敘事、角色專屬動畫。

## 下一步
1. 正式 Rainport draw 顏色全域 Palette audit。
2. 建築側牆、屋簷、排水、積水反射和 street props 再補細節。
3. 做角色四／八方向專屬矩陣及 attack/dodge/hit/fall 動畫。
4. 用 TANK5 Android 真機量測 FPS、1% low、CPU/GPU time、RAM；60 FPS 是目標，不是已驗收事實。

---

## H42.9｜24×48 正式繪製尺寸與建築立面補強

- 正式 Rainport 角色圖集來源為 48×96，代表 24×48 logical sprite；draw rect 也固定為 24×48，不再沿用舊 26×38 壓縮框。
- 戰鬥場地的場域邊界改成自然路緣與排水溝，不再使用大面積競技場外框。
- 主街建築增加立面水平分帶、窗格、鉚釘、捲簾門底邊和細節金屬結構。
- CI #130 / Run 50640869024 success，三份最新 Vulkan runtime artifact 均成功。

---

## H42.8｜雨港主街、靜態 HDR 快取與高解析度 UI

### 獨立主街美術場景
- 場景：prototypes/rainport_street_lab/rainport_street_lab.tscn。
- 腳本：prototypes/rainport_street_lab/rainport_street_lab.gd。
- Shader：prototypes/rainport_street_lab/puddle_reflection.gdshader。
- 使用者驗收要點：深瀝青路面、低對比等角接縫、FastNoiseLite 不規則深色積水、青／洋紅倒影、暖色熱湯攤和診所入口。
- 場景展示修理店／熱湯攤／診所／資料終端、玩家與兩名 NPC、貨運箱、販賣機和通風口。
- 三層 GPUParticles2D 雨、熱湯蒸氣、PointLight2D、WorldEnvironment Glow。

### 靜態場景快取
- _ready() 建立角色 ImageTexture、噪聲水窪遮罩、粒子與燈光。
- 固定建築／地面由 SubViewport 一次繪製，擷取 Image 後轉 RGBAH，再轉 ImageTexture；背景使用 Sprite2D 顯示。
- Runtime capture 必須回報 RAINPORT_STATIC_BACKGROUND_CACHE_OK；若沒有，算未通過。
- Headless smoke 不適合判斷 GPU SubViewport 的實際渲染，快取驗收放在 Xvfb + Vulkan runtime capture。
- 動態角色、雨絲、蒸氣和倒影波紋仍每幀更新；Image pixel generation 不在 _process 執行。

### HDR 與高解析度 UI
- 專案 renderer 為 Mobile，viewport/hdr_2d=true；WorldEnvironment Glow threshold=1.0。
- HDR screenshot texture 在寫 PNG 前必須 convert RGBA8 + linear_to_srgb；若省略會使畫面偏暗。
- UI 對話與細條放在獨立高解析度 CanvasLayer；正式 Rainport 和 Combat 都已套用。

### Android 效能驗收
- ImageTexture 靜態快取是 60 FPS 的效能設計方向；CI Vulkan 不等同 TANK5 Android 實機測量。
- 必須後續實機量測 FPS、1% low、CPU/GPU frame time、記憶體和連續運行負載。未測前不得聲稱達成 60 FPS。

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

# H42.4｜使用者指定 Palette Lock 與角色規格

## 嚴格八色調色盤
- 背景／建築主色（約 70%）：午夜藍黑 `#0B0E17`、深瀝青灰 `#151B2B`、冷鐵灰 `#232D42`。
- 霧氣／過渡（約 20%）：暗青 `#0D3B4C`、深紫羅蘭 `#2A153D`。
- 焦點（約 10%）：電光青 `#00F0FF`、賽博洋紅 `#FF0055`、琥珀暖光 `#FFB800`。
- 只允許由這八色計算約 15% 明暗階調；禁止隨意新增色碼。所有程式生成 Image 像素陣列必須受此 palette lock 約束。
- 琥珀色只用於安全互動焦點，例如熱湯攤燈籠、診所入口；警戒／危險以洋紅色表達。

## 角色矩陣與建築比例
- 角色標準矩陣：24×48，成人修長比例，不可 Q 版大頭。必須呈現頭部髮型、高領風衣／夾克、腰身、清楚雙腿、站姿剪影和 1–2 個微弱義體光點。
- 建築基準：64×32 等角地磚。建築必須由底層、中層、屋頂／招牌、側牆、管線／冷氣／道具等模組組成，具有頂面和側面切角，不得是單一矩形。
- 畫面技術：Godot 4.8 GDScript、CanvasItem Shader、WorldEnvironment、Node2D、ImageTexture、程序法線、Sprite Stacking、腳底深度排序、雨霧、濕地反射與 2D 光源。

## H42.4 已落地項目與差距
- 已將 PixelCharacterAtlas 矩陣改為 24×48，ImageTexture 48×96。
- 戰鬥與 Rainport 角色 ImageTexture palette 已改為八色鎖定方案，smoke test 加入色碼白名單檢查。
- **尚未完成：** Rainport 大量環境 draw 色碼仍待 palette lock；64×32 地磚與建築模組尚未全部建立；角色四／八方向動作仍待製作。

---

# H41.1 真實畫面驗證（2026-12-20）

- Godot Core CI #22 / `50630934200` success，產生 H41 runtime artifact #17367737480。
- 320×180 原始 PNG SHA-256：`5ac8bc39aa5022b1ea4ee2652de9b91fa990d34c907fa331455a2b890cdf963e`。
- 相較 H40.2：角色 16×16 改為 26×38 並加入四格姿態；店面從單純矩形改為帶側牆／屋頂／窗框／雨棚／貨架／道具的多層立面；HUD 不再用寬任務條遮蔽畫面。
- 目前只算視覺原型改善，不是最終美術 pass；需更多方向原畫、動作、建築模組、室內、巷弄與材質 polish。
- 新版 CI 截圖工具已修改為輸出原始 PNG 和 4× nearest-neighbor 預覽；等下一輪 CI 驗證雙輸出。


# H41 美術退回與重新設計（2026-12-20）

H40.2 真實遊戲截圖已被使用者判定「美術不行」。缺陷是人物過小、輪廓單薄、店面像平面矩形、地面細節不足、HUD 遮擋。不能只靠更多霓虹光或 shader 解決。

本輪修改：
- 26×38 像素角色：玩家／季衡／余姨／黎醫師各有獨立手工 silhouette、髮型、五官、服裝層、裝備和專屬配色；增加四格走路姿態。
- Texture caching：角色影格只在場景 ready 時生成 ImageTexture，執行中以貼圖切片繪製。
- 雨港店面：修理舖、夜市、診所與貨櫃加入側牆、屋頂輪廓、窗框／窗光、牆面材質、雨棚、櫃台、貨架、工具與貨櫃細節。
- HUD：縮至角落狀態，移除常駐寬任務條與底部按鍵列；初始不顯示長訊息。
- Dual-Grid 濕地重新接入道路底層。

H41 首輪 CI 因迴圈縮排錯誤失敗，已修正。CI #22 已通過 import 與 smoke tests，正在執行 runtime screenshot；未檢視新畫面前不得宣稱美術通過。

## H40.2 runtime 驗收與繁體字型修正（2026-12-20）

- Godot Core CI #16 成功，已產生真實 runtime screenshot artifact #17368105294（320×180，SHA-256 `38de0d3c5c48397f2edfc5129491f44152b77ae48df476e4f7fc49ca13a661d7`）。
- 截圖捕獲的是實際 `rainport_world.tscn`，由 Xvfb + OpenGL 運行；CI 工件可在 GitHub Actions 下載。
- 修正 `ThemeDB.fallback_font` 缺 CJK glyph：改用 `SystemFont` 候選 Microsoft JhengHei、Noto Sans CJK TC、PingFang TC、Microsoft YaHei 等；CI 安裝 `fonts-noto-cjk`。
- 跨裝置仍須注意系統字型可能不同；若追求所有 PC／Steam Deck 一致排版，後續需採開放授權可再散布的字型資產及 fallback 測試。
- 截圖可證明程序地形、堆疊精靈、法線水窪與 PointLight2D 能在遊戲執行；**不代表完成商業美術**。角色方向原畫、建築細節、地表材質、室內和遊戲內容還要持續精修。


# H40.1｜Dual-Grid、Sprite Stacking、法線光照與 Y-Sort 已接入雨港原始碼
更新：2026-12-20

本輪新增的可執行程式：
- `scripts/dual_grid_terrain.gd`：執行時生成 4×8 atlas；乾燥柏油與積水兩種地表各有 16 個四邊接縫 bitmask（N/E/S/W）。
- `scripts/stacked_pixel_sprite.gd`：將手工像素矩陣畫成多層偏移切片，增加可見厚度；支援 90°／180°／270° 矩陣旋轉。真正完整的四／八方向角色原畫仍需逐方向繪製。
- `scripts/procedural_normal_map.gd`：從高度場計算法線貼圖，建立含 diffuse／normal／specular 的 CanvasTexture，供雨港水窪使用。
- `scripts/world_depth_sort.gd`：角色與可互動物件依腳底 Y 值排序。
- `rainport_world.gd`：整合地形 atlas、水窪法線、三個 PointLight2D 霓虹／暖色光源及 Y-sort painter order。

## 技術與範圍界線
- 這是本專案的 16 種 cardinal-edge 過渡系統，不代表完整任意地形編輯器。
- Sprite Stacking 目前以兩層偏移切片展示厚度；旋轉 helper 已測試，但玩家／NPC 背面、側面與斜向逐格圖仍待製作。
- 法線圖由 GDScript 執行時生成並放入 CanvasTexture；需以 Godot runtime 檢查實際亮度、效能和材質混色。
- 新素材不使用任何圖像生成服務，不消耗生圖額度。
- Smoke tests 只證明 atlas、法線、堆疊、旋轉與排序邏輯可執行；不能替代真實遊戲畫面的美術驗收。

## 後續優先順序
1. Godot 4.8 headless import／smoke tests。
2. 修正 parser／runtime errors。
3. 產生真正 Godot runtime screenshot，檢查地形接縫、水窪法線、動態光和角色遮擋。
4. 製作角色四／八方向專屬輪廓及 idle／walk／interact／combat 幀。
5. 擴充可走動街區、碰撞、室內與環境敘事。

---

# NEON EDEN 程式化 2D 像素美術管線

更新：2026-12-20  
狀態：**程式化場景繪製已進入遊戲原始碼；正式美術驗收仍未完成。**

## 核心決策

美術可以完全不依賴生成圖額度。遊戲的地面、店面、建築、招牌、道具、光影、雨勢、人物像素 sprite 與動畫，都可以由確定性的程式化繪圖產生。這不是把簡單幾何形狀當角色，而是以手工定義的像素圖樣、材質色板、像素群組、輪廓、衣褶、裝備細節與逐格變化，組合成可重用的原創素材。

程式化繪圖和低品質佔位的區別：
- **不合格佔位：** 單純圓頭＋方形身體、純色背景、幾條雨線。
- **本專案程式化美術：** 先定義人物像素矩陣與角色專屬調色盤；建築按模組製作牆面、窗、門、雨棚、管線、招牌、照明和損耗；路面由材質像素組成，反射依光源分層；角色有髮型／頭罩、臉部、服裝分區、機械義肢、腰帶、背包、靴子與動畫影格。

## 已提交的第一個可操作場景方向

- 專案：`games/neon_eden_steam/`
- 主場景：`scenes/rainport_world.tscn`
- 繪圖與操作：`scripts/rainport_world.gd`
- 邏輯與存檔：`scripts/game_rules.gd`、`scripts/game_state.gd`
- 工作解析度：320×180 邏輯畫布，視窗以 1280×720 顯示；使用像素對齊與 nearest-neighbour 的畫面設計方向。
- 畫面分層：遠景港灣樓群、電纜與雨霧、中景修理舖／夜市／診所／貨櫃、近景街道與水窪、角色、雨絲、HUD。
- 首章角色：玩家、季衡、余姨、黎醫師；各自使用獨立的像素矩陣與色盤。
- 細節組件：招牌邊框、窗格、工具、貨櫃筋條、發電機指示燈、診所十字、攤位遮雨棚、暖燈、路面積水反射。

## 下一階段品質要求

1. 將角色像素矩陣拆成可版本化的角色定義，補足四方向走路、待機、互動、釣魚、受傷、工作等影格。
2. 使用模組化 tile／scene generator 製作店內、診間、碼頭、巷弄和建築背面，不要把整張地圖畫成一個不可拆的函數。
3. 讓光源照明和積水反射有一致的色彩／方向／強度規則；雨、蒸氣、燈牌閃爍和 NPC 小動作以固定 seed 或可重播時間產生。
4. 每個區域有獨立輪廓和色彩識別，避免所有建築只是換顏色的矩形。
5. 所有角色保持同一 pixel density、描邊厚度、陰影階數和角色頭身比例；玩家和 NPC 必須在實際遊戲縮放下可辨識。
6. 以原始參考圖核對視角、構圖、角色大小、色調、細節密度；目前沒有把使用者原始參考圖的位元檔存入 repo，若新工作階段無法讀到附件，先使用既有文字規格，絕不假稱已精準還原。
7. 正式畫面驗收使用遊戲執行時擷取圖，不拿單獨的 Python／概念預覽冒充遊戲實際畫面。

## 不使用生成圖的資產擴展

- 手工像素資料：角色、敵人、互動道具、圖示與小型裝飾。
- 程式材質：磚牆、鏽蝕鋼板、潮濕水泥、柏油、玻璃、布棚、金屬網、積水。
- 程式光影：小範圍彩色光暈、招牌色光、窗光、雨霧遮罩、反射碎片；全部使用 2D。
- 程式動畫：角色逐格矩陣、雨絲偏移、霓虹故障、窗光呼吸、蒸氣循環、旗布和吊牌擺動。
- 這些方法不需要雲端推理、訂閱、外部圖片或圖像生成配額；主要成本是設計與測試時間。

## 本輪限制

已建立的是首個可執行 2D 場景的程序化美術與操作骨架；仍未完成高細節正式人物動畫、所有室內場景、完整主線和原始參考圖逐項對照。不得宣稱已達最終美術品質。
