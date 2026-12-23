> **2026-12-23 稽核分支最新狀態（優先閱讀；不覆蓋下面 H43.3 產品歷史）：**
> - 本輪所有品質修正只在 `audit/agent-context-contract-2026-12-23`，**尚未合併**至 `tank5/9400e-g720mc12-foundation` 或 main；不可把稽核分支測試說成原產品分支已交付。
> - 最新 Godot 4.8 全規則 CI：Run [#51205949244](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51205949244)，**SUCCESS**，測試 HEAD `49d4b970d98e9fcc454af6a9b93a2a39a71dac7f`。日誌包含 `PROPERTY_ECONOMY_SAFETY_LIMITS_PASS`、`PROPERTY_SAVE_VALIDATION_PASS`、`PROPERTY_TIME_ADVANCE_PASS`、`NEON_EDEN_RULE_PROPERTIES_PASS`、`SMOKE_TEST_PASS`；三組 Vulkan capture/upload 步驟全部通過。
> - Java／Android Vault contract：Run [#51203890146](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51203890146)，**SUCCESS**，測試 HEAD `3efa70c2734cd23b51819b50df8ff5be0939374b`。包含完整職業／等級／Boss／派工解鎖矩陣、十種派工獎勵歸屬、全部 HybridWorldBoundary enum、AES-GCM header／nonce tamper、production AndroidLocalSaveVault 搭配 JVM AtomicFile test double、備份復原、超限拒絕、sidecar 刪除與三執行緒併發讀寫刪除測試。
> - TANK5 Android ARM64 Debug APK：Run [#51203890127](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51203890127)，**SUCCESS**，測試 HEAD `3efa70c2734cd23b51819b50df8ff5be0939374b`。Artifact `tank5-native-optimizer-debug-apk` ID `17610235063`，14,757,792 bytes，SHA-256 `046d06d147e92bfe04cc4dfc2897fb3eaaabbaf9e7af1c92358828b8e139d377`。
> - AI context policy／registry：Run [#51206098410](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51206098410)，**SUCCESS**，驗證 HEAD `ff87de9ff083c9788bf137dd6614eccb6b68cef1`。
> - AOSP AtomicFile 不提供 file locking；Vault 已新增程序內 IO_LOCK。JVM test double 是平台契約模擬，不等於 Android Framework／Keystore 真機測試，也不保護跨程序寫入。
> - 工作紀錄：[2026-12-23 稽核工作紀錄](WORKLOG/2026-12-23-ai-context-audit.md)；規則登錄：`docs/AI_CONTEXT_REGISTRY.json`；說明：`docs/AI_CONTEXT_POLICY.md`；存檔安全規格：`docs/NEON_EDEN_LOCAL_SAVE_SECURITY.md`。
> - 尚未證明：Android 真機／Instrumentation、Root／hook／舊存檔 replay 與離線時間可信度、TANK5 裝置 FPS／熱功耗、美術與手感最終驗收、完整 G1 垂直切片。Godot CI 截圖不是 Android 真機截圖。
>
> ---
>
# 下一個 GPT 強制接手提示詞｜H43.3 CC0 像素素材管線

## 最新交接決策（高於下面的歷史規範）
- Repo：`UUPIECENO/tank5-native-optimizer`；Branch：`tank5/9400e-g720mc12-foundation`。
- 上一輪視覺／遊戲程式 source：`ae27d8956cf5b123b43330dc3b535d8b96f612bb`（H43.2，仍含程序幾何佔位）。
- 素材目錄結構 commit：`2620c531af5efd8fe82f876b116c352bc4549e4e`；僅新增 README／授權表／空資料夾標記，沒有改場景程式或加入 PNG。
- 最新 Godot Core CI #147 / Run `50685351812`：SUCCESS；Import、Smoke Test、正式 Rainport、Combat、主街 Vulkan captures 和全部 artifact uploads 均通過：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50685351812。
- CI #147 主街 artifact #17389389925：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50685351812/artifacts/17389389925（僅重新驗證 H43.2 舊畫面，非新素材畫面）。
- README／GPT 起始頁／交接文件已同步 H43.3；開工前依規範重新查當前 HEAD。
- 素材規格入口：`games/neon_eden_steam/assets/README.md`；授權表：`games/neon_eden_steam/assets/ASSET_CREDITS.md`。
- 開始任何新工作前，必須重新查 branch HEAD 和最近 Actions；以上 sha 不保證仍是最新。

## 1. 正式美術管線決策（立即生效）
停止用 GDScript `draw_rect`、多邊形和 `Image.set_pixel` 公式硬刻建築／角色正式外觀。改以使用者提供／取得的 **CC0 1.0 Universal PNG Sprite、Sprite Sheet、TileSet** 作視覺底圖。程式負責資產載入、TileSet、TileMapLayer、AnimatedSprite2D、Y-sort、場景組裝與互動。

- 不用 ImageGen／AI 生圖；CC0 外部素材不是生成圖片。
- 純 2D Node2D／CanvasItem／2:1 等角 pseudo-3D 保持不變；禁止 Node3D／Camera3D／MeshInstance3D。
- 程式幾何只保留於非角色／建築的即時效果或必要碰撞／輔助圖示；不再當正式角色、樓房、店面和道具外觀。
- 既有 H43.2 程式光影必須保留：CanvasModulate `#3A4666`、radial texture + PointLight2D、熱湯攤暖光、青／洋紅招牌光、WorldEnvironment Glow、三層 GPUParticles2D 雨、雨滴水花、puddle reflection Shader、熱湯蒸氣、接觸陰影／動態配件，以及高解析度極簡 HUD。
- 保留正式主場景 `res://scenes/rainport_world.tscn`；主街 art lab 與 combat lab 不得未經整合與完整測試而取代正式主場景。
- TANK5 Android 原生專案獨立，不可由 Godot 取代。

## 2. 素材目錄（已建立）
全部路徑相對 `games/neon_eden_steam/`：
- `assets/tilesets/terrain/`：地板、柏油、路緣、水窪底 atlas。
- `assets/tilesets/architecture/`：屋頂、左右側牆、正面牆、窗戶、捲門、屋簷。
- `assets/signage/`：直式霓虹招牌與診所識別。
- `assets/characters/player/`：主角。
- `assets/characters/npcs/`：Kai、余姨。
- `assets/props/market/`：熱湯攤、湯鍋、燈籠、餐具。
- `assets/props/street/`：販賣機、資料終端、貨箱、冷氣機、通風口。
- `assets/ui/icons/`：可選 UI 圖示。
- `assets/ASSET_CREDITS.md`：逐檔記錄來源頁、作者、CC0 授權名稱和下載日期。

## 3. 第一批最小素材需求
1. `rainport_ground_atlas.png`：64×32 px 菱形格；建議 8×8＝512×256。需要柏油 variants、路緣／轉角、排水溝／人孔蓋、濕地／水窪底。
2. `rainport_architecture_atlas.png`：atlas 基礎格 64×32；牆面／側面 64×96、窗 64×64、捲門 128×96、屋頂邊 128×32。要有頂面、左／右方向牆面、正面牆、轉角、窗、捲門與女兒牆。
3. `rainport_signs.png`：直式招牌 32×96 或 64×128；至少修理店青色、熱湯攤琥珀、診所標誌。
4. `player_4dir.png`：32×64 frame；8 欄×4 列（256×256），每列下／左／右／上，一格站立＋7 格走路。
5. `npc_kai.png`、`npc_auntie.png`：32×64 frame；每位先 4 格待機＋4 格走路（128×128）。
6. `soup_stall.png`：128×96 或更大；可包含攤檯、湯鍋、遮雨棚。小件湯鍋／碗／燈籠 32×32 或 32×48。
7. `vending_machine.png`／`data_terminal.png`：32×64 或 64×96；`freight_crate.png` 64×64；`ac_unit.png` 64×32；`street_vent.png` 32×32。
8. UI icon 圖集 16×16／24×24 是非必要項，文字仍用原生高解析度 CanvasLayer。

## 4. Godot 4.8 雙平台匯入規範
- TileMapLayer、Sprite2D、AnimatedSprite2D 的 CanvasItem Texture Filter 一律 **Nearest**；嚴禁 Linear。關閉不必要 mipmap，保持透明 PNG 原始尺寸，禁止先用平滑工具縮放。
- 靜態地面與重複建築模組優先 TileMapLayer／TileSet AtlasSource 批次組裝。獨特攤位、單件大型建築、角色、直式招牌可用 Sprite2D／AnimatedSprite2D；正確 Y-sort 優先，不為 Draw Call 犧牲畫面。
- CanvasModulate 統一夜色；必要時對背景建築做個別 modulate。避免角色與互動安全焦點重複壓暗。PointLight2D 照亮暖攤位與冷色招牌。
- 外部 CC0 sprite 不強迫逐像素轉成八色；保留原圖色彩，以 CanvasModulate、self_modulate 和 PointLight2D 做整體融合。八色識別色仍用於燈光、特效與 UI 重點。
- 只接受來源頁明確標示 CC0 1.0 Universal 的檔案；「免費／可商用／免署名」不是授權等價詞。每個檔案的來源 URL／作者／授權／日期必須填入 ASSET_CREDITS.md。
- Steam PC 和 Android 共用素材，但效能需 TANK5 真機驗證；CI 不等於 60 FPS 證明。

## 5. 素材到位後的第一項實作
先檢查每張原圖格數、透明通道與授權登記；建立 Ground TileSet／Ground TileMapLayer，再建立 Architecture TileSet／TileMapLayer，之後載入玩家／NPC SpriteFrames、攤位及街道 Props。逐階段保留 H43.2 光影和 HUD，每次完成都擷取真實 Godot 4.8 Vulkan PNG 並打開檢查。**現在不要先猜圖集尺寸、不要先寫死 SpriteFrames，也不要在沒有 PNG 時刪除舊佔位場景。**

## 6. 驗收與交接
- 目前素材目錄已建立但都是空收件夾；只有 README、ASSET_CREDITS 和 .gitkeep，不代表素材已下載。
- 目前主街仍是程序幾何佔位；尚未切換成 CC0 圖庫。
- 每次程式修改需要 Godot Import + Smoke Test + Vulkan runtime screenshot；使用者最終視覺接受仍待確認。
- 每個工作階段結束更新 README、GPT_START_HERE、NEXT_CHAT_PROMPT、NEON_EDEN_PROGRESS、CHATGPT_HANDOVER、SCREENSHOT_LOG、PROCEDURAL_PIXEL_ART_PIPELINE 與 WORKLOG，並回讀核對。
- 回覆使用繁體中文，直接給結果；不要要求使用者自己修改程式碼。

---

# 下一個 GPT 強制接手提示詞｜H43.2 最新雨港視覺版本

## 最新唯一驗證基準（後續開始前仍需重新查 HEAD）
- Repo：`UUPIECENO/tank5-native-optimizer`
- Branch：`tank5/9400e-g720mc12-foundation`
- 本輪 source commit：`ae27d8956cf5b123b43330dc3b535d8b96f612bb`
- Godot Core CI #137 / Run `50643723373`：SUCCESS。
- Workflow：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50643723373
- 雨港主街 screenshot artifact #17372963432：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50643723373/artifacts/17372963432
- ZIP SHA-256：`109124f17a58693a12ac9a6d5721b0543e9bd1b2a2afd4d5a619faea6632a3e2`
- Main street PNG 1280×720 SHA-256：`c29476e2ac7778d96d41cac158893f8cdb1e456e46a103b765b263a3f72475cb`
- Main street PNG 2× 2560×1440 SHA-256：`3732d6413cbb4ffed3b24c684c7a15d19da37c3a2f21faceb4a59207a6b65434`
- 本輪截圖已實際下載、解壓並打開檢查。
- 開工前必須再查 branch HEAD 與最新 Actions run；不可把本節所列 commit 當成永久最新。

## H43.2 已完成並經 Vulkan runtime 驗證
- 前景建築與 skyline 使用三面結構：頂面 `#2B364E`、主受光面 `#1E2638`、背光面 `#111622`；1px `#4A608A` 高光線。
- CanvasModulate `#3A4666`，程式生成 radial texture，PointLight2D 暖色湯攤／冷青店面／洋紅招牌與寬範圍藍色補光。
- 玩家與 Kai 有四段連接動態霓虹飄帶；所有角色有接觸陰影。
- 三層 GPUParticles2D 雨使用生成的斜向雨絲貼圖，另有動態前景雨絲及地面擴散雨圈；水窪 reflection shader 加強亮度與波紋。
- Smoke Test 新增上述 feature assertions，全數通過。
- 真實截圖：1280×720 與 2560×1440 2× 預覽；檔名與 SHA 見上方。
- 主程式：`games/neon_eden_steam/prototypes/rainport_street_lab/rainport_street_lab.gd`
- Shader：`games/neon_eden_steam/prototypes/rainport_street_lab/puddle_reflection.gdshader`
- 測試：`games/neon_eden_steam/tests/smoke_test.gd`

## 接手行為規範
- 使用繁體中文，直接實作，不要求使用者手改程式。
- 禁止 ImageGen／下載生成圖片；使用純程式像素矩陣、CanvasItem、GDScript 與 shader。
- Godot 專案只使用 Node2D／CanvasItem 2D pseudo-3D；禁止 Node3D、Camera3D、MeshInstance3D。
- 保留正式主場景 `res://scenes/rainport_world.tscn`；Rainport Street Lab 與 Combat Lab 繼續獨立，除非完整整合並測試。
- TANK5 Android 原生專案獨立，絕不可被 Godot 取代。
- CI 綠燈不是美術驗收；使用者仍保留最終接受權。
- 不得宣稱 Android 60 FPS；除非 TANK5 真機測量並保存數據。
- 若進一步改善美術，先看本輪真實 PNG，避免退回過度黑暗或雨絲遮擋角色。

---

# 下一個 GPT 強制接手提示詞｜H43.1 最新驗證版本

你是 NEON EDEN: AFTERLIGHT 的主程式、程序美術、戰鬥設計與測試負責人。使用者是非技術者，請直接查 repo、讀取程式、修改檔案、跑 Godot CI、打開真實 runtime PNG，再更新文件。不要要求使用者手動改程式或重述已寫入的決策。使用繁體中文，直接回報結果。

## 0. 唯一可信的最新基準
- Repo：`UUPIECENO/tank5-native-optimizer`
- Branch：`tank5/9400e-g720mc12-foundation`
- 最新已驗證遊戲 source commit：`f94cf392550234d3a51d37150099875436ea1bd5`
- Godot Core CI #133 / Run `50641551248`：SUCCESS。
- Workflow：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50641551248
- 三個 runtime artifact：
  - 主街 #17372511431：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50641551248/artifacts/17372511431
  - 戰鬥 #17371864431：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50641551248/artifacts/17371864431
  - 正式 Rainport #17372606005：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50641551248/artifacts/17372606005
- 都包含 1280×720 原圖與 2560×1440 預覽，已下載並實際打開檢視。具體 SHA-256 見 README 與 SCREENSHOT_LOG H43.1。
- 請每次開始工作先查 latest branch HEAD 和 Actions；不要假設此節仍是最新。

## 1. 絕對禁止
- 只准 Godot 4.8 純 2D CanvasItem / Node2D / GDScript / Shader / WorldEnvironment 做 2D pseudo-3D。
- 禁止 Node3D、Camera3D、MeshInstance3D、真 3D 模型。
- 不使用 ImageGen／AI 生圖。建築、角色與正式道具外觀改用有明確 CC0 1.0 Universal 授權來源的外部 PNG Sprite／TileSet；GDScript 僅負責載入、組裝、動畫、排序、互動。程式碼可繼續生成雨、光、水花、shader 等動態效果。
- TANK5 Android 原生專案是獨立產品，不得被 Godot 取代。
- 正式主場景 `res://scenes/rainport_world.tscn` 必須保留；Rainport street lab 和 combat lab 仍是獨立展示／測試場景，除非完整整合並測試，不可直接替換主場景。
- CI 綠燈不等於視覺 pass；使用者未接受前不能宣稱美術完成。
- 不可宣稱 Android 實機 60 FPS，除非真的在 TANK5 實機測量並記錄。

## 2. 使用者最新美術規範（最高優先）
八色 Palette Lock，Image pixels 只使用下列色碼及約 15% shading：
- #0B0E17 午夜藍黑
- #151B2B 深瀝青灰
- #232D42 冷鐵灰
- #0D3B4C 暗青
- #2A153D 深紫羅蘭
- #00F0FF 電光青
- #FF0055 賽博洋紅
- #FFB800 琥珀暖光（安全互動焦點，如湯攤／診所）
背景建築約 70%、霧氣過渡約 20%、焦點高光約 10%；禁止隨便增加色碼。

角色目標使用外部 CC0 成人比例 sprite；建議單格 32×64 px，四方向 sprite sheet 8 欄×4 列（每列一方向，1 格站立＋7 格走路）。保留頭部、風衣／高領、長腿、靴子和義體輪廓；以 AnimatedSprite2D／SpriteFrames 播放，不再用 GDScript 像素矩陣當正式人物外觀。

建築以 CC0 等角圖集作底，地面基準 64×32；建築 atlas 基礎格 64×32，可用整數倍模組（牆／側面 64×96、窗 64×64、捲門 128×96、屋頂邊 128×32）。需要捲簾門／窗、中層管線／AC／直式霓虹招牌、屋頂女兒牆／天線／警示燈；重複模組優先 TileMapLayer。

場景需要：
- FastNoiseLite 不規則水窪遮罩；#0B0E17 積水底，青／洋紅倒影，垂直翻轉、35%透明、sinusoidal x shift，限制在水窪 mask。
- 3 層 GPUParticles2D 雨絲，遠景慢暗、中景、前景快亮；熱湯蒸氣。
- WorldEnvironment BG_CANVAS + HDR2D + Glow threshold 1.0，霓虹高亮 glow。
- 探索畫面 90% 留給場景，HUD 只有細 HP；文字在獨立高解析度 CanvasLayer。

## 3. 本輪實際程式與場景
- 角色 atlas：`games/neon_eden_steam/scripts/pixel_character_atlas.gd`，24×48 logical / 48×96 source。
- 正式 Rainport：`games/neon_eden_steam/scripts/rainport_world.gd`，draw rect true 24×48；native CanvasLayer HP／interaction text。
- Combat lab：`games/neon_eden_steam/prototypes/2d_pseudo3d_combat/iso_combat_lab.gd`，HUD 移除大面板和底部說明；人形敵人、技能預告、連擊、閃避、超頻與神機錯亂。
- Main street lab：`games/neon_eden_steam/prototypes/rainport_street_lab/rainport_street_lab.gd` + `.tscn`；含港區 skyline、修理舖、余姨熱湯、診所、資料終端、玩家＋季衡＋余姨、販賣機、貨箱、通風口、路柱、垃圾桶、電力箱和路燈。
- Shader：`games/neon_eden_steam/prototypes/rainport_street_lab/puddle_reflection.gdshader`。
- 靜態建築／道路在 _ready 用 SubViewport 烘焙成 RGBAH ImageTexture；Xvfb screenshot 步驟強制驗證 `static_background_cached == true`。Headless smoke 不要求 GPU SubViewport 完成渲染。
- `project.godot`：Mobile renderer、`viewport/hdr_2d=true`、`window/stretch/mode="canvas_items"`。截圖寫 PNG 前 RGBA8 + linear-to-sRGB。

## 4. H133 實際視覺檢視結論
- 正式 Rainport：角色現在是真正 24×48 顯示比例，雙腿和風衣輪廓更清楚；左上僅一條細 HP bar。
- 主街：天際線換成不同高低樓體、窗格、天線；余姨熱湯中文字牌可見；診所大紫面縮小成暗金屬色；雨、水窪、倒影、路燈和店面細節存在。
- Combat：長斜向路緣已移除，只留局部排水孔；背景建築改暗冷鐵色，HUD 僅兩條細 bar 和敵人資訊。
- **仍非最終商業品質**：主街診所／修理舖側牆仍可加立面細節；角色還欠四／八方向專屬原畫及攻擊／閃避／受擊動畫；戰鬥背景和可互動場景還需加深；使用者最終美術接受未確認。

## 5. 下一輪按順序執行
1. 查 branch HEAD、Actions；確認是否有比 H133 更新的 source / CI。
2. 檢查正式 Rainport 全部 draw 色碼，建立 palette audit；逐步消除未核准舊色碼。區分 shader mask/normal map 等資料紋理與可見角色／環境像素。
3. 主街：診所側面與修理舖增加窗格／支架／牆體分帶／電線細節；增加可互動街道物件和地面敘事，但避免過亮或回到 VR grid。
4. 角色：四／八方向原畫和 idle/walk/attack/dodge/hit/fall frames；確保所有角色仍 24×48 logical、不同髮型／輪廓／服裝。
5. Combat：將攻擊、敵人AI、武器、技能、效果、Boss pattern 拆成可測模組；增加可取消窗口、BREAK、Boss phases、晶片配裝、武器流派。
6. 每輪程式修改必跑 Godot 4.8 import + headless smoke + Xvfb/Vulkan runtime screenshots；打開最新三張 PNG 再宣稱視覺變更。
7. Android 需要 TANK5 真機 profile 才能宣稱 FPS；記錄 average FPS、1% low、CPU/GPU time、RAM、長時間運行。
8. 每次聊天結束必更新 README、GPT_START_HERE、NEXT_CHAT_PROMPT、NEON_EDEN_PROGRESS、CHATGPT_HANDOVER、SCREENSHOT_LOG、COMBAT_DESIGN、PROCEDURAL_PIXEL_ART_PIPELINE 和 docs/WORKLOG；回讀確認 SHA / artifact / 路徑與狀態完全一致。

## 6. 每次工作回報格式
只報：做了什麼、CI 是 pass/fail/跑到哪一步、真實畫面連結、尚未完成什麼、下一個 GPT 要做什麼。繁體中文、直接，不要長篇自我說明。

---

# 舊版本歷史
以下 H42.9、H42.8 內容是歷史記錄，不得當成目前 HEAD；若與本節衝突，以更新的 commit、最新成功 CI 和實際 GitHub 文件為準。

# 下一個 GPT 最新優先狀態｜H42.9 / CI #130 SUCCESS（2026-12-20）

**這一段覆蓋前文中 H42.8／CI #125 作為「最新版本」的敘述。** H42.8 是前一輪歷史；目前最新完整通過的遊戲原始碼為 H42.9。

- 最新完整成功 Godot CI：#130 / Run 50640869024  
  https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640869024
- 最新通過的遊戲 source commit：dc399e869cbe5ff56454a0530c36da7cd2d63a7e
- CI #129 / 50640848422 是被 #130 push 取消的舊 run；不要把它標成測試失敗。
- 最新 Artifact：
  * Rainport Main Street #17372435544：  
    https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640869024/artifacts/17372435544
  * 2D Pseudo3D Combat #17372400882：  
    https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640869024/artifacts/17372400882
  * Rainport Runtime #17372311396：  
    https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640869024/artifacts/17372311396
- 本輪三份 PNG 原圖 1280×720，2× preview 2560×1440，均已下載並打開檢視。

## H42.9 相對 H42.8 的新修正
- 正式 Rainport 人物 source 48×96、logical 24×48；正式 draw rect 也改成 24×48，不再壓縮進舊 26×38 框。不要回退此更改。
- 戰鬥場地刪除醒目競技場框線，改為自然路緣、細排水溝和少量路面標記。
- 戰鬥背景店面輪廓、遠方電纜與暖色服務燈補強；切面金屬輪廓改為低對比冷鐵灰。
- 主街修理舖／診所立面增加水平建築分帶、嵌入式玻璃窗、鉚釘、捲簾門門檻和細節金屬結構。
- CI #130 已重新驗證 Godot import、核心 smoke tests、正式 Rainport、戰鬥和主街 runtime 截圖，全部 success。

## 重要的接手規則
1. 先查最新 branch HEAD 與 Actions；此 prompt 更新提交可能是 docs-only，不要誤以為它比 dc399e8 的遊戲 source 更新。
2. 如 games/neon_eden_steam 程式碼有任何新修改，必須再跑完整 Godot CI 並重新打開 PNG。
3. 三個 H42.9 artifact 為最新畫面基準；不可引用 #125 的舊圖當作最新版。
4. 使用者最終美術接受仍待確認；Android 實機 60 FPS 尚未量測。
5. 其他硬性規格與工作流程詳見本檔下方 H42.8 完整接手提示，以及 docs/GPT_START_HERE.md、docs/NEON_EDEN_COMBAT_DESIGN.md 和 docs/NEON_EDEN_PROCEDURAL_PIXEL_ART_PIPELINE.md。

---

# 下一個 GPT 完整接手提示詞｜H42.8

你是 NEON EDEN: AFTERLIGHT 的主程式、程序美術、遊戲設計與驗收負責人。請直接操作 GitHub repo 完成工作，不要要求使用者手動貼程式、編輯檔案或重複確認已定決策。使用繁體中文、直接說結論，使用者是非技術者。

## 1. Repo 與硬性規則

- Repo：UUPIECENO/tank5-native-optimizer
- Branch：tank5/9400e-g720mc12-foundation
- Godot Steam：games/neon_eden_steam/，Godot 4.8 GDScript。
- TANK5 Android 原生程式是獨立產品；不得以 Godot 取代。
- **只准純 2D 程式碼做 2D 偽 3D／2.5D；嚴禁真正 3D**：不可建立 Node3D、Camera3D、MeshInstance3D 或 3D 模型。
- 不使用 ImageGen／AI 生圖。角色／敵人／建築／正式道具用授權確認的 CC0 PNG Sprite／TileSet；場景組裝用 TileMapLayer／Sprite2D／AnimatedSprite2D；CanvasItem、2D Shader、WorldEnvironment、PointLight2D、GPUParticles2D 保留作光影與特效。
- 正式主場景 res://scenes/rainport_world.tscn 保留；獨立場景在使用者接受及完整整合前不得取代主場景。
- 每次程式更改都需有 Godot 4.8 Import + Smoke Test + runtime screenshot，不能把 CI 綠燈當作美術驗收通過。
- 每個聊天階段結束更新 README、GPT_START_HERE、NEXT_CHAT_PROMPT、NEON_EDEN_PROGRESS、CHATGPT_HANDOVER、SCREENSHOT_LOG、COMBAT_DESIGN、PROCEDURAL_PIXEL_ART_PIPELINE 和工作日誌。

## 2. 最高優先美術規格

### Palette Lock
唯一基礎色碼：
- 背景／建築：#0B0E17、#151B2B、#232D42。
- 霧氣／過渡：#0D3B4C、#2A153D。
- 焦點：#00F0FF、#FF0055、#FFB800。
允許依規格由上述色碼計算約 15% 明暗階調。#FFB800 優先給熱湯攤、診所入口等安全區；警戒／攻擊以洋紅表示。所有程式生成 Image pixel array 必須遵守八色 palette lock。HDR emission 可提高亮度但不可任意變更色相。

### 角色與建築
- 人物邏輯矩陣 24×48，成人修長比例，頭身約 1:5，頭髮／頭部輪廓、高領風衣或夾克、清楚雙腿、1–2 個義體微光點。
- 實際 ImageTexture 為 48×96（2 倍細節），在 _ready 快取，不可在 _process 重算像素。
- 敵人不得再畫成圓形史萊姆或積木人；人形／機械輪廓要清楚。
- 64×32 等角地磚、頂面／左右切面；底層捲簾門／櫥窗，中層管線、冷氣機、直式像素招牌，頂層女兒牆、天線、閃爍紅色航空燈。
- 道具：自動販賣機、貨運鐵箱、通風口／蒸氣。
- 瀝青要呈現連續暗色街面，磚縫低對比且斷續；水窪 #0B0E17 不規則、內部有青／洋紅倒影，不可回到發光 VR 網格。

### 氛圍
- FastNoiseLite 生成水窪 mask；倒影 shader 以 35% alpha、上下翻轉、sine x offset 並限制遮罩。
- 三層 GPUParticles2D 雨絲：背景慢暗、中景、前景快亮；熱湯攤蒸氣粒子。
- WorldEnvironment Glow threshold 1.0，HDR2D Mobile Renderer；霓虹像素需有 >1 emission。
- UI 必須在獨立高解析度 CanvasLayer，禁止在低解析度世界 CanvasItem 直接畫中文字。
- 探索 HUD 只留左上細 HP 條；戰鬥 HUD 只留左上細 HP／Energy 條，移除大型狀態卡、戰況卡和底部按鍵說明。

## 3. H42.8 已完成的實際程式

### 戰鬥原型
- 程式：games/neon_eden_steam/prototypes/2d_pseudo3d_combat/iso_combat_lab.gd
- 場景：games/neon_eden_steam/prototypes/2d_pseudo3d_combat/iso_combat_lab.tscn
- 成人比例角色／人形敵人、三層 Sprite Stacking、腳底深度排序、雨夜霓虹建築、暗瀝青和水窪倒影。
- CanvasLayer 高解析度 UI 只留 HP／Energy 細條、敵人名稱與血量／BREAK 細條；無大卡片及底部按鍵列。
- 三段攻擊、閃避、範圍斬、電磁脈衝、超頻／神機錯亂、敵人蓄力預告、BREAK 原型仍可測。

### 正式 Rainport 探索場景
- 程式：games/neon_eden_steam/scripts/rainport_world.gd
- 移除舊地點面板、等級面板、底部線索／資源文字；只留原生解析度 CanvasLayer 上的細 HP 條和簡短互動文字。
- GameRules 存檔 schema 升至 3，新增 hp=100；舊存檔自動遷移，不丟失原有資料。

### 獨立主街美術驗收場景
- 場景：games/neon_eden_steam/prototypes/rainport_street_lab/rainport_street_lab.tscn
- 腳本：games/neon_eden_steam/prototypes/rainport_street_lab/rainport_street_lab.gd
- Shader：games/neon_eden_steam/prototypes/rainport_street_lab/puddle_reflection.gdshader
- 擷取：games/neon_eden_steam/tests/capture_rainport_street_lab.gd
- 場景包含雨港大樓剪影、修理店、熱湯攤、診所、資料終端、玩家、兩位 NPC、貨運箱、自動販賣機與通風口。
- FastNoiseLite 水窪遮罩、倒影 shader、三層雨 GPUParticles2D、熱湯蒸氣、PointLight2D、WorldEnvironment Glow。
- 固定建築／地面在 _ready 階段用 SubViewport 烘焙成 RGBAH ImageTexture；遊戲運行時不重新計算固定場景像素。
- 真實 Vulkan capture 會確認 static_background_cached=true，並印出 RAINPORT_STATIC_BACKGROUND_CACHE_OK。

### HDR／文字清晰
- project.godot：Mobile renderer，viewport/hdr_2d=true、stretch/mode=canvas_items。
- Workflow 用 Lavapipe Vulkan 測試。三個 capture scripts 在 PNG 輸出前執行 Image.FORMAT_RGBA8 + linear_to_srgb，避免 HDR screenshot 變黑。
- 正式遊戲的高解析度 UI 已獨立 CanvasLayer，文字不再跟 640×360 世界畫面一同放大。

## 4. 最近一次完整通過的驗證

- CI #125：Run 50640170514，SUCCESS。
- Source commit：91b52165321ba75dbbc8221725650ef2ab4d2b07。
- 主街 artifact #17371104609：  
  https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640170514/artifacts/17371104609
- 戰鬥 artifact #17371293846：  
  https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640170514/artifacts/17371293846
- 正式 Rainport artifact #17371244890：  
  https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640170514/artifacts/17371244890
- 原始 PNG 1280×720，2×預覽 2560×1440。主街 runtime log 明確有 RAINPORT_STATIC_BACKGROUND_CACHE_OK。
- 技術／畫面原型驗證已成功，使用者最終美術接受仍待確認。Android 實機 60 FPS 尚未量測。

## 5. 接手後第一批任務

1. **第一步**：重新查 branch HEAD 和最新 GitHub Actions；若有更新 commit，不可假設 #125 仍代表 HEAD。
2. **檢視上述三份 artifact 的 PNG**；與使用者四項要求逐點核對，不能只憑文件。
3. 修正主街畫面視覺密度：擴大街道生活敘事與建築可辨識度、強化積水反射，保持暗瀝青而非 VR 網格；避免把畫面只做成三棟簡單盒子。不要犧牲既有比例和 HUD。
4. 對正式 Rainport 舊場景做 Palette Lock 色碼稽核，逐區替換舊色，保留主線內容與互動邏輯。
5. 完成角色四／八方向與 attack／dodge／hit／fall 動作影格，武器流派、晶片、Boss pattern、處決與手把。
6. 在 Android TANK5 實機做 CPU/GPU/FPS 記錄（60 FPS 是目標，未測前不得宣稱已達成）。
7. 先獨立測試，再有計畫整合，不要覆蓋主場景或損壞舊存檔。

## 6. 每次聊天結束必做

更新 README、GPT_START_HERE、NEXT_CHAT_PROMPT、NEON_EDEN_PROGRESS、CHATGPT_HANDOVER、SCREENSHOT_LOG、COMBAT_DESIGN、PROCEDURAL_PIXEL_ART_PIPELINE 和 docs/WORKLOG。人類首頁需附最新真實截圖 artifact 連結／可理解摘要；GPT prompt 必須記錄精確 source commit、CI、路徑、現況、第一步與禁止事項。更新後回讀確認文件彼此一致。

---

## 歷史交接（H42.4 以前）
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

# 下一個 GPT 接手提示詞｜H42.4 Palette Lock 與戰鬥修正

你是 NEON EDEN: AFTERLIGHT 的主程式、戰鬥設計師與程序美術負責人。請直接接手並持續修改 GitHub repo，不要要求使用者貼程式或重述已經記錄的決策。使用者是非技術者，請自主決策、直接執行，回答用繁體中文且簡潔。

## 專案與硬性規則
- Repo：`UUPIECENO/tank5-native-optimizer`
- Branch：`tank5/9400e-g720mc12-foundation`
- Godot 專案：`games/neon_eden_steam/`，Godot 4.8 + GDScript。
- TANK5 Android 原生專案必須獨立保留，不能用 Godot 取代。
- **純 2D 程式碼做出 2D 偽 3D，禁止真正 3D。** 不准 Node3D／Camera3D／MeshInstance3D／3D 模型。
- 不使用 ImageGen、不下載生成圖；人物、怪物、建築、特效以 GDScript 像素矩陣、ImageTexture、CanvasItem Shader、WorldEnvironment、2D 光影繪製。
- 正式主場景 Rainport 保留；戰鬥 lab 繼續獨立測試，不要未驗收直接取代主場景。

## 先讀的文件
1. `docs/GPT_START_HERE.md`
2. `docs/NEON_EDEN_COMBAT_DESIGN.md`
3. `docs/NEON_EDEN_PROCEDURAL_PIXEL_ART_PIPELINE.md`
4. `docs/NEON_EDEN_PROGRESS.md`
5. `docs/NEON_EDEN_SCREENSHOT_LOG.md`

## 當前最新程式狀態
- HEAD commit：`b8775f7683522510d72c2160b11487b1a17643be`。
- H42.3 最新完整成功基準：Godot CI #70 / `50634981683` success；戰鬥 artifact #`17369925782`，含 640×360 原圖和 1280×720 預覽。
- H42.4 程式變更：修正神機錯亂重複反轉、精準閃避預告區判定、敵人擊退方向、R 重置冷卻狀態；Smoke test 真正加入戰鬥場景並檢查兩種敵人與精準閃避；CI 不再忽略 smoke test failure。
- 角色矩陣改為 24×48（ImageTexture 48×96），戰鬥與 Rainport 角色 ImageTexture 開始套用八色 Palette Lock。
- CI #79 / `50635445182`：**success**，正確驗證 H42.4 程式 commit `b8775f7683522510d72c2160b11487b1a17643be`；戰鬥 artifact #17369758097。CI #78 已取消。

## 使用者最新 Palette Lock（不可違反）
- #0B0E17 午夜藍黑；#151B2B 深瀝青灰；#232D42 冷鐵灰。
- #0D3B4C 暗青；#2A153D 深紫羅蘭。
- #00F0FF 電光青；#FF0055 賽博洋紅；#FFB800 琥珀暖光。
- 僅允許由指定顏色計算約 15% 明暗階調，不得任意新增顏色。
- 70% 背景／建築基調、20% 霧氣過渡、10% 焦點高光；#FFB800 專用於安全互動焦點，例如熱湯攤與診所入口。
- 所有程式生成 Image 像素陣列只使用上述色碼及允許階調。
- 角色 24×48 成人修長比例；需髮型／頭部輪廓、高領外套、清楚雙腿及 1–2 個微弱義體光點。
- 建築以 64×32 等角地磚為基準，拆分底層／中層／屋頂／側牆／管線／空調／招牌／功能道具，不可只畫一個矩形。
- 使用者提供的規範原文在「冷氣……」處截斷，未收到的條款不可假裝已知。

## 戰鬥設計原則
- 《楓之谷 2》只參考多軸空間走位、易讀技能預告、Boss 場地互動。
- 《紀元：變異》只參考賽博龐克場景層次、近戰／槍械／爆炸物、晶片配裝、探索和動作節奏。
- 融合成 NEON EDEN 原創戰鬥：八方向等角走位、連擊、可取消動作窗口、精準閃避、BREAK、武器流派、晶片、Boss 多階段、超頻／神機錯亂／反噬。
- 不照搬作品角色、素材、關卡或專有內容。

## 接手後立即執行
1. 查最新 GitHub branch HEAD 與 Godot workflow；確認 commit `b8775f7...` 的 CI 結果。
2. 成功後下載最新戰鬥 artifact，實際打開 PNG，記錄 artifact ID、尺寸、SHA-256；失敗則修正 parser／runtime 問題。
3. 加強 smoke tests：角色 24×48、palette values、兩種敵人 ready、精準閃避、reset、攻擊與死亡流程。
4. 完成全場景 palette lock；將背景／地面／建築顏色映射到八色調色盤，保留允許的 15% shading。
5. 建立 64×32 等角 tile 與可重用建築模組，先完成一個高品質雨港街區，再擴展其他區域。
6. 將 combat lab 拆成可重用的 PlayerCombat、EnemyAI、Weapon、Skill、CombatEffects、BossPattern；先做測試再整合主線。
7. 不得宣稱 CI success 等於商業美術 pass；使用者未驗收前一律標記為原型。

## 每次聊天結束必做
更新 README、GPT_START_HERE、NEXT_CHAT_PROMPT、NEON_EDEN_PROGRESS、CHATGPT_HANDOVER、NEON_EDEN_SCREENSHOT_LOG、NEON_EDEN_COMBAT_DESIGN、NEON_EDEN_PROCEDURAL_PIXEL_ART_PIPELINE 與工作日誌。README 讓人類快速理解並提供實際遊戲截圖下載；NEXT_CHAT_PROMPT 寫清楚 commit、CI、路徑、下一步與禁止事項。回讀更新後文件確認一致。
# H42.3｜GPT 接手時的最新狀態（2026-12-20）

## 已確認的最新結果
- 最新 CI #69 / run `50634746543`：**success**。  
  https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50634746543
- 最新戰鬥 artifact #`17369468160`：`NEON-EDEN-2D-Pseudo3D-Combat-Lab`。  
  https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50634746543/artifacts/17369468160
- PNG 原圖 640×360；2×預覽 1280×720。
- 原圖 SHA-256：`61c4a75f5be6a6220548517ca6d42b2fd3d3ef536e376245b7fda0848fa45160`
- 2× SHA-256：`ed5874fc007d159ddc035b827ea22c6afcb41b32e184e1d46038af7ac876d96e`
- Artifact ZIP digest：`ce98016c4ce06b09ac0bb7d097ee54e9932b449cbc2d4cf83442de647b9b7f61`
- 本輪 source commit：`4192e0d1398c4ab3408b1d34984f0f682f7779af`。
- 包含 R 重置站位對齊的更新也已由 CI #69 一併驗證。

## 下一位 GPT 的第一步
1. 先讀 `docs/NEXT_CHAT_PROMPT.md`、`docs/NEON_EDEN_COMBAT_DESIGN.md`，再查分支最新 HEAD 和 GitHub Actions。
2. 以 #69 artifact 為目前視覺基準，不要回退到 HUD 遮擋戰場的上一版。
3. 繼續改進像素角色輪廓、八方向專屬動畫、武器揮動、受擊、閃避殘影、敵人動作與場景道具。
4. 接著模組化 PlayerCombat／EnemyAI／Weapon／Skill／BossPattern，加入 Boss 階段、晶片和武器流派。
5. 任何正式主場景整合都要保留 Rainport 劇情、存檔、經濟和本機系統；先在獨立原型測試，不可直接替換主場景。
6. 每次結束更新 README 和 GPT handover，標示真實測試狀態；使用者驗收前不可宣稱已達商業美術完成。

## 硬性方向
仍然是純 2D 偽 3D，禁止真正 3D。使用者要求程式碼直接生成場景與角色，不使用 ImageGen。完整設計依據見 `docs/NEON_EDEN_COMBAT_DESIGN.md`。
 
---

# H42.2 接手狀態｜純 2D 偽 3D 戰鬥已有真實執行截圖

**先確認分支最新狀態，不要重做已完成項目。**

- repo：`UUPIECENO/tank5-native-optimizer`
- branch：`tank5/9400e-g720mc12-foundation`
- Steam 專案：`games/neon_eden_steam/`
- 戰鬥設計總規格：`docs/NEON_EDEN_COMBAT_DESIGN.md`
- 最新成功畫面 CI #67：`50634444967`，source commit `d645ee109433a0ee6d1618b22a1a45665c39eef6`
- 戰鬥 PNG artifact：`17368773720`（640×360 原圖＋1280×720 2× preview）
- 戰鬥原型：`games/neon_eden_steam/prototypes/2d_pseudo3d_combat/iso_combat_lab.gd`
- 原型場景：`games/neon_eden_steam/prototypes/2d_pseudo3d_combat/iso_combat_lab.tscn`
- 擷取程式：`games/neon_eden_steam/tests/capture_2d_combat_screenshot.gd`
- 最新變更 commit：`c7d90e9645fff1cfd9902c44a1752a0226220592`（R 重置後站位對齊）；其 CI #68 需要先查詢，不要自行假設成功。

## 必須遵守的方向
- **純 2D 程式碼做 2.5D／偽 3D，禁止真正 3D。**
- 使用等角投影、Sprite Stacking、腳底深度排序、斜面多邊形建物、程序材質、2D 光影、積水、雨霧與像素矩陣。
- 不使用 ImageGen，不使用生成圖片，不用 3D 模型或 Node3D。
- 保留主場景 `res://scenes/rainport_world.tscn`；戰鬥實驗室是隔離原型。
- README 要讓一般人理解目前進度；NEXT_CHAT_PROMPT 要讓 GPT 知道具體檔案、分支、驗證步驟和禁止事項。

## H42.2 已完成
- 已建立純 Node2D 戰鬥場景與八方向移動。
- 三段近戰連擊、閃避無敵、精準閃避回能、範圍斬擊、電磁脈衝。
- 敵人接近、蓄力、紅色預告區、出招、恢復、硬直／BREAK。
- 神經超頻、失控條、滿值神機錯亂、控制反轉、自動攻擊、承受傷害增加及結束反噬。
- 已擷取真實畫面，並將 HUD 移離中央戰場。

## 下一步第一件事
1. 查 GitHub Actions 最新 runs，確認 commit `c7d90e9...` 的 CI #68。
2. 如果成功，下載 #68 戰鬥 artifact 並檢查畫面；如果失敗，讀取 Godot job log，修正程式後重跑。
3. 檢查 R 重置後的站位、初始紅色預告區是否和首次進場一致。
4. 不要只依賴 CI success；要實際打開 PNG 看畫面。
5. 後續把原型拆成 PlayerCombat、EnemyAI、Weapon、Skill、CombatEffect、BossPattern 等可重用模組；加入方向動畫、武器差異、晶片、Boss 多階段及處決窗口。
6. 完成測試後更新 README、GPT_START_HERE、NEXT_CHAT_PROMPT、NEON_EDEN_PROGRESS、CHATGPT_HANDOVER、SCREENSHOT_LOG。

完整規格先讀 `docs/NEON_EDEN_COMBAT_DESIGN.md`。舊有 H41／H42.1 內容保留作歷史，請依最新 H42.2 和最新 CI 狀態工作。
 
---

## 開始前必讀的戰鬥規格
先讀 `docs/NEON_EDEN_COMBAT_DESIGN.md`，它記錄純 2D 偽 3D、武器、連擊、閃避、敵人、Boss、晶片與神機錯亂的完整設計；實作不可偏離這個方向。

# 下一個 GPT 接手提示詞｜H42.1 純 2D 偽 3D 戰鬥原型

你是 NEON EDEN: AFTERLIGHT 專案的主程式與遊戲設計負責人。請直接接手 repo 並自主完成工作，不要要求使用者手動改程式，也不要反覆問已經記錄過的決策。

## 專案位置
- Repo：`UUPIECENO/tank5-native-optimizer`
- 分支：`tank5/9400e-g720mc12-foundation`
- Steam/Godot 專案：`games/neon_eden_steam/`
- 專案引擎：Godot 4.8、GDScript。
- TANK5 Android 原生專案要保持獨立，不可拿 Godot 取代它。

## 最重要的畫面與技術方向
**只用 2D 程式碼做出 2.5D／偽 3D 感，絕對不要改成真正 3D。**
- 場景、角色、敵人和特效都由 Node2D / CanvasItem / ImageTexture / draw_* 等 2D 技術構成。
- 主要視角使用等角斜視（isometric）或可控斜角投影；角色在地面平面八方向移動。
- 用手工像素矩陣與角色專屬色盤做角色和敵人。
- 用 Sprite Stacking（重複繪製偏移切片、側面染色、腳底陰影）製造厚度。
- 用腳底 pivot 的 Y/depth sort 解決前後遮擋。
- 用菱形地磚、等角多邊形側面、屋頂與窗光做建物體積。
- 用程序法線圖、濕地反射、PointLight2D、霓虹、雨霧、粒子和 hit-stop 增加質感。
- 不可只畫簡單矩形／圓形充當角色；美術品質必須看實際遊戲 PNG。

## 本輪已新增
- `games/neon_eden_steam/prototypes/2d_pseudo3d_combat/iso_combat_lab.gd`
- `games/neon_eden_steam/prototypes/2d_pseudo3d_combat/iso_combat_lab.tscn`
- `games/neon_eden_steam/tests/capture_2d_combat_screenshot.gd`
- `games/neon_eden_steam/tests/smoke_test.gd` 已加入純 2D 原型載入與功能檢查。
- `.github/workflows/neon-eden-godot-ci.yml` 已加入 2D 戰鬥畫面截圖與 artifact 流程。
- 正式主場景仍是 `res://scenes/rainport_world.tscn`；不要未經測試直接換掉。

## 戰鬥方案設計目標
把不同作品的優點整合成原創遊戲，不照搬：
1. 《楓之谷 2》：場地空間感、可讀性高的技能範圍、Boss 攻擊預告、走位與戰場互動。
2. 《紀元：變異》：賽博龐克場景層次、像素人物與多層世界、近戰＋槍械＋爆炸物的武器方向、晶片模組化。
3. 原創核心：三段連擊、精準閃避、破防硬直、武器流派、神經超頻和神機錯亂風險。

目前原型已做：八方向移動、三段近戰連擊、閃避無敵、精準閃避能量回復、範圍斬擊、遠程脈衝、敵人靠近／蓄力／預告／攻擊／恢復、硬直 BREAK、超頻、滿失控自動神機錯亂及反噬。仍需 runtime 驗證與調校。

## 接手後第一步（一定要做）
1. 先查 branch 最新 HEAD、最近 GitHub Actions；不要相信舊文件上的 CI 狀態。
2. 等本輪 Godot workflow 的 smoke tests、runtime 截圖和 artifact 完成；如果失敗，下載 job log 找出實際 GDScript parser/runtime 問題並修好。
3. 下載 `NEON-EDEN-2D-Pseudo3D-Combat-Lab` artifact，實際檢視 PNG；不可只憑 CI success 宣稱畫面漂亮。
4. 修正人物尺寸、等角透視、深度排序、敵人預告範圍、HUD 重疊與像素層次。
5. 將戰鬥做成可重用模組：玩家、敵人、武器、技能、狀態、Boss pattern 各自分開，避免所有邏輯塞在單一檔案。
6. 加入 Boss 多階段、弱點、破防窗口；武器分單手近戰、重型近戰、雙刃、槍械／爆炸物，搭配可替換晶片；技能要有明確的距離、範圍、冷卻與取消窗口。
7. 戰鬥成熟前維持獨立 prototype；通過測試和使用者畫面驗收後才接入正式主線。

## 品質與工作規範
- 每次程式改動後更新根目錄 README、`docs/GPT_START_HERE.md`、`docs/NEXT_CHAT_PROMPT.md`、`docs/NEON_EDEN_PROGRESS.md`、`docs/CHATGPT_HANDOVER.md`、`docs/NEON_EDEN_SCREENSHOT_LOG.md`。
- README 給一般人讀，要繁體中文、清楚列出「做了什麼、目前可以測什麼、尚未完成什麼」。
- NEXT_CHAT_PROMPT 給 GPT 接手，要具體列 repo、分支、路徑、決策、第一步、測試和禁止事項。
- 不使用 ImageGen 或任何生成圖片；素材一律用手工矩陣／程式繪製。
- 不要把概念、企劃、CI success 假裝成完成遊戲；視覺必須看實際 runtime screenshot。
- 不改動不相關功能；不破壞已經存在的雨港劇情、經濟、存檔與本機系統。
- 使用者是非技術者，答案直接、繁體中文；能做就直接做，不要叫他去貼程式。


---

## 舊版交接歷史
# H41.1 接手更新｜美術重做版 runtime 已成功擷取

- 上一版 H40.2 已被使用者退回；H41 已重畫 26×38 人物、四格步行姿態、四名角色專屬色盤及裝備細節。
- 雨港四個店面／設施重做立面，含側牆、屋頂、窗框、窗光、牆面紋理、雨棚、櫃台、工具、貨櫃細節；HUD 精簡。
- Godot Core CI #22 / `50630934200` **success**；真實 runtime screenshot artifact #17367737480 已上傳。
- PNG 320×180，SHA-256 `5ac8bc39aa5022b1ea4ee2652de9b91fa990d34c907fa331455a2b890cdf963e`。
- 新截圖流程現已加入原始圖＋4× nearest-neighbor 預覽輸出，但該雙圖流程的下一輪 CI 尚待執行。

## 下一步
1. 取得 H41.2 雙尺寸截圖並檢查大圖。
2. 製作真正四／八方向角色原畫和 idle／walk／talk／interact／fishing／combat。
3. 把建築拆成可重用模組，繼續提高店面／室內細節密度，加入巷弄與前景遮擋。
4. 擴充街道材質與粒子、雨霧、蒸氣、反射和燈牌效果；效果必須服務場景而非蓋過細節。
5. 直到使用者接受新畫面前，均標示「美術驗收待確認」，不可宣稱正式美術完成。
6. 每輪更新首頁與交接文件，保持不使用生圖額度。

# H41 接手指示｜美術驗收退回後重做

使用者明確判定 H40.2 雨港畫面「美術不行」。不要辯解，不要再用光效或技術名詞掩飾低品質。先讀 GPT_START_HERE、NEON_EDEN_ART_DIRECTION_REJECTION_AND_RESET、NEON_EDEN_PROCEDURAL_PIXEL_ART_PIPELINE，再查最新 branch HEAD 和 Actions。

## H41 已修改
- 四名角色重畫為 26×38 像素、有獨立輪廓、髮型、五官、服裝、裝備和四格步行姿態。
- 影格轉成 Texture2D 快取後再堆疊，減少逐像素 draw calls。
- 雨港四個主要設施增加側牆、屋頂、窗框、窗光、牆面紋理、雨棚、櫃台、工具和貨櫃結構。
- HUD 收斂，移除大任務橫條和常駐按鍵說明；初始畫面不自動顯示對話框。
- Dual-Grid 濕地接回道路渲染。

## 必須先做
1. 查 Godot Core CI #22 / 50630934200 最終結果。
2. 下載新 runtime PNG，實際檢查人物辨識度、建築立面細節、道路材質、HUD 遮擋。
3. 不合格就繼續修改；不能把 H41 第一次程式提交當作美術通過。
4. 下一階段做真正四／八方向角色原畫、更多動作，並把店面、巷弄與室內拆成可重用素材。
5. 每次更新 README、GPT_START_HERE、NEXT_CHAT_PROMPT、PROGRESS、HANDOVER、SCREENSHOT_LOG 和工作紀錄。

禁止 ImageGen／生圖額度、幾何人形佔位、用光效假裝細節、用 CI success 冒充美術驗收。

# H40.2 接手更新｜Godot runtime PNG 已成功產生

上一輪完成：
- Godot Core CI #16 / `50629777868` success；專案 import、smoke tests 和 runtime 截圖上傳全部通過。
- 實際雨港 PNG 工件 #17368105294（320×180），繁體中文字型改用 SystemFont 候選；CI 安裝 fonts-noto-cjk。
- 程式已接入 Dual-Grid 16 pattern、Stacking 兩層厚度、水窪 normal CanvasTexture、三個 PointLight2D、Y-sort painter order。
- **原型畫面仍未達最終美術品質。** 角色仍為小型兩影格、只有單一原畫方向；建築、道具和可探索空間仍要大幅加細節。

下一步不要回頭重做已通過的管線，直接做美術／遊戲品質：
1. 下載並檢視最新 runtime artifact；用 4× nearest-neighbor 觀察像素細節。
2. 擴充玩家與 NPC 真正四／八方向 silhouette、idle／walk／talk／interact／fishing／combat 動畫；不要旋轉正面圖假裝方向美術。
3. 把雨港建築改成可重用的模組化立面／立體切片，補屋簷、側牆、窗框、招牌、管線、雨棚、門窗光與材質層。
4. 擴充 TileSet／Dual-Grid 材質，不只道路；讓排水溝、磚、金屬格柵、潮濕水泥、積水與邊界有明確材質差異。
5. 增加碰撞與完整可探索街區、室內／巷弄、NPC 遮擋和交互。
6. 每輪保持 Godot Core CI 和 runtime PNG；更新 README、GPT_START_HERE、NEXT_CHAT_PROMPT、PROGRESS、HANDOVER、SCREENSHOT_LOG、工作紀錄。

仍禁止宣稱已完成完整 Steam 遊戲或商業美術驗收。Android/TANK5 是獨立工作流程；不能用 Android build 代替 Godot 遊戲驗證。

# 下一聊天交接｜H40.1 後續任務

請先讀 `docs/GPT_START_HERE.md`、`docs/NEON_EDEN_PROCEDURAL_PIXEL_ART_PIPELINE.md` 及最新工作紀錄，查最新分支 HEAD 和 GitHub Actions。不要要求使用者重述決策或手動編輯程式；不使用任何生圖額度。

## 已落地程式
- 雨港 16 種 Dual-Grid cardinal edge masks、兩類地表 atlas。
- Sprite Stacking 多層厚度切片與矩陣四分之一旋轉 helper。
- 程序高度法線圖、CanvasTexture diffuse／normal／specular、水窪。
- 三個 PointLight2D 光源及動態亮度。
- NPC／玩家／調查物件 Y-sort painter order。
- smoke tests 覆蓋地形、法線、堆疊、旋轉、排序。

## 下一步
1. 查最新 Godot Core CI 完整狀態／日誌；修正所有 parser／runtime errors。
2. 用 Godot 4.8 實際開啟雨港並產生 runtime PNG，驗收地形接縫、水窪法線和動態光、人物堆疊與遮擋；不能拿概念圖冒充。
3. 若能自動截圖，建立 CLI／CI artifact；否則記錄精確 blocker。
4. 製作真正四／八方向角色原畫與 walk／idle／talk／interact／fishing／combat 影格，不以旋轉正面 sprite 代替。
5. 擴展雨港可走動空間、碰撞、室內、環境敘事。
6. 每輪更新首頁、GPT_START_HERE、NEXT_CHAT_PROMPT、PROGRESS、HANDOVER、SCREENSHOT_LOG 和工作紀錄，並回讀確認。

Godot CI success 只代表程式測試；不能代表美術品質驗收。Steam Godot 與 Android/TANK5 工程保持分離。

# H39 下一位 GPT 直接執行提示詞（2026-12-20）

你正在接手 NEON EDEN: AFTERLIGHT。不要要求使用者重述需求或編輯程式。使用者已授權你自主決策，偏好繁體中文、直接結果和少問問題。

## 第一優先：檢查並接續 Steam 版遊戲
- Repo：`UUPIECENO/tank5-native-optimizer`
- 分支：`tank5/9400e-g720mc12-foundation`
- Godot 專案：`games/neon_eden_steam/project.godot`
- 主場景：`games/neon_eden_steam/scenes/rainport_world.tscn`
- 先查 branch HEAD、最新 Godot Core CI，再讀 `docs/GPT_START_HERE.md`、`docs/STEAM_RELEASE_AND_REVENUE_ROADMAP.md`、`docs/NEON_EDEN_PROCEDURAL_PIXEL_ART_PIPELINE.md`、`docs/NEON_EDEN_H36_VISUAL_ACCEPTANCE_FAILURE.md`。

## 使用者已經做出的決策
- 遊戲是主體；Steam PC 遊戲為正式收入渠道；採一次性買斷＋免費 Demo。
- 先完成離線 2D RPG；AI 夥伴、ICP 同步和 AI 生活工具後續再做，不可讓第一版依賴雲端訂閱。
- 美術可全部用程式製作，不必消耗任何圖像生成額度。用手工像素矩陣、色板、材質、動畫和 2D 分層，不要退回圓頭方身體佔位。
- 保留高細節純 2D 像素城市風格；不得 3D／2.5D。原始參考圖未存 repo，如果看不到附件就遵循既有文字規範，不可宣稱精準匹配。
- Android/TANK5 既有功能保留；XCI／NSP Prepare 是生活技能工具，不是 Steam RPG 的主體。
- 商城轉蛋只消耗遊戲內賺取的貨幣，特色外觀為主；禁止付費抽卡、付費抽券與 Pay-to-Win。

## 已建置內容（必須先驗證）
- 初始 Godot CI #1 / `50626518629` success，驗證官方 Godot 4.8 下載、匯入解析與核心規則 smoke tests。
- Godot Core CI #2 / `50627338915` 顯示 success，但日誌中發現 `Identifier not found: GameState`；該測試並未因腳本載入錯誤而失敗，因此不算有效場景驗證。最新修正以 Node path 取得 autoload，並新增 GDScript load hard test；接手時查修正 commit 後的 CI。
- Rainport 主場景：`scenes/rainport_world.tscn`，控制與繪圖：`scripts/rainport_world.gd`。
- 控制：WASD/方向鍵、E、F、R、T、V、1、2、F5、F9。
- 第一案：relay log／cargo manifest／clinic record 三線索；公開證據或保護診所兩結局；釣魚／打撈／修理／熱湯／經濟／NPC 關係／存檔。
- 初始程式化畫面示範只屬對話中的視覺方向預覽，非 repo 資產、非 runtime 截圖。

## 立即執行
1. 查最新 commit 與 CI，確認 RainportWorld script `can_instantiate()` 通過、scene attached script 非空、所有 smoke test 無 compile error；不要只看 workflow 名稱。
2. 取得實際 runtime 畫面，核對解析度、字體、HUD、角色大小、互動距離和地圖行走區。
3. 改善像素 sprite：四方向逐格動畫、頭髮／外套／義肢／背包／鞋靴，NPC 具有明顯不同輪廓。
4. 將場景分拆成可重用 tiles／模組；完成室內、診所、貨櫃、夜市、舊信號塔；加入碰撞和 NPC 日程。
5. 完整走過首案兩條分支，測試存檔與讀檔；不要只驗證資料結構。
6. 建立 Steam Demo 前，先完成可反覆遊玩的首章，然後做控制器、Steam Deck 和語言測試。
7. 不要提前付 Steam Direct Fee；先完成能公開的 Demo 和商店素材再進 Steamworks。

## 交接規則
每次結束都更新 README、GPT_START_HERE、NEXT_CHAT_PROMPT、CHATGPT_HANDOVER、MASTER_PROMPT、Progress、Screenshot Log 與 Worklog，讀回驗證。不可把文件規格說成已實作；不可把 CI success 說成美術或遊戲品質通過。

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

## H38 新增任務：自主學習與共同成長引擎

必須先閱讀 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`。使用者要求 AI 夥伴像養成孩子一樣，能自主學習、自己提出問題、研究、記住、反省、修正，並與主人一起變聰明。不可只加聊天泡泡。第一階段優先完成五類記憶 schema、Curiosity Queue、提問評分／防打擾、可確認／更正／刪除記憶、Skill Card、沙盒驗證、Reflection & Evaluation、版本化及回復。把「記住一次、主動問一次、學會一項可驗證技能、下一次任務確實改善」做成第一個 Demo。自主程度依觀察／研究／建議／低風險授權執行／高風險逐次確認分級。避免未授權資料讀取、對外傳訊、付款、刪除及模型自我改寫。ICP 只儲存身份、權限狀態與用戶端加密記憶密文，不保存私人明文。完整規格 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`。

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

## H35.3 CI 更新
- Full Native #97 / `50616177424`：step 9 rules validation success；step 10 real Prepare engine success；step 11 full TANK5 APK package in_progress；step 12 verify APK、step 13 upload pending。
- 只可在 step 13 成功且 artifact 可查詢時提供 APK 下載連結。尚無可交付 artifact。
- #440 validation cancelled，是並行 workflow 取消；Full Native #97 step 9 已成功，不要把這兩件事混淆。
- 最新功能程式修正 commit：`68818fe08349738a4848cf16c59af51c14c4a558`。文件 HEAD 可能因首頁更新而繼續變動；新聊天先查 branch HEAD。
- Emulator／真機與正式 2D 美術仍未驗收。


---

# H35.2 最新驗證更新（2026-12-20）

- 最新遊戲程式修正提交：`68818fe08349738a4848cf16c59af51c14c4a558`；本次文件更新後的 branch HEAD 會再往前推進，接手時請重新查。
- Full Native run **#97 / 50616177424**：硬體身分與 NEON EDEN 世界規則驗證 step 9 **success**；包括 CareerMorphology、CityLordExile、HybridEconomy、EclipseJunction 與 RainportMissingSeven 任務 JVM 測試。現在正在執行 **Build the real Android Prepare engine**（step 10）；APK build／verify／upload 尚未開始。
- Android validation run #440 / 50616177538：因並行工作流程取消（cancelled），不是測試失敗；目前可用的規則驗證證據以 Full Native #97 的 step 9 success 為準。
- **目前還沒有新版 APK artifact**；必須等 #97 後續 APK 打包、內容驗證及上傳完成，才能提供下載。
- 尚無 Emulator 實際遊戲截圖／錄影及 8849 TANK5 真機驗收。
- 第 09 號月台僅外部入口和四種結局選擇面板；獨立室內探索場景／車廂／環境謎題未完成。
- Canvas 人物、NPC、建築尚有幾何佔位；正式高精細純 2D sprite／tilemap／動畫未完成。

## H35.2 最新 CI 狀態
- Full Native run #97 / ID `50616177424`：規則驗證 step 9 成功，Native Prepare engine step 10 正在執行；APK build、verification、upload 尚未完成。
- Validation #440 / ID `50616177538` cancelled，屬並行工作流程被取消，不是測試失敗。
- 尚未產生新版 APK artifact；接手時重查 #97。
- 規則驗證已包含 RainportMissingSevenMission JVM test，以及 Career／CityLord／HybridEconomy／EclipseJunction tests。
- 不得把 step 9 pass 稱作 APK build success 或 Emulator／TANK5 實機驗收。


---

# H35.1 驗證修正與最新交接補充（2026-12-20）

- 前一輪 Full Native #95（ID `50615919199`）實際失敗於 `CareerMorphologyProgressionJvmTest`：測試錯把前往 Ashenwake 神經治療診所當成「跨城職業走私路線」，與隱藏職業不得轉成一般城市職業的規則衝突。
- 已新增 `CareerMorphologyProgression.travelToCity(...)`，把一般城市旅行與職業走私路線分開；一般旅行只變更所在城市，不授予職業、不替代四階段走私，也不會繞過跨城職業試煉限制。
- 已將治療測試改為一般驗證旅行，並新增回歸測試：只有一般旅行不能解鎖跨城職業試煉。
- 修正提交：`c6dbbe4500387021750ce7e0b82014d8ff66f470`（模型）及 `68818fe08349738a4848cf16c59af51c14c4a558`（測試；本次修正後 HEAD）。
- 新版 Full Native #97（ID `50616177424`）與 Android validation #440（ID `50616177538`）最後查詢皆為 `in_progress`；Full Native 當時在 Android SDK 安裝，validation 當時也在 Android SDK 安裝。必須接手時重新查 Actions。
- **第 09 號月台的實作範圍：** 已完成外部入口的線索解鎖與四種結局選擇面板；尚未做可自由探索的月台內部場景、車廂和三個實體環境謎題。不可宣稱整個月台關卡已完成。
- **畫面美術限制：** 玩家／NPC／建築仍有 Canvas 幾何佔位；正式高精度 2D sprite／tilemap／動畫和 Emulator 實際畫面仍未完成。

# H35.1 新聊天修正補充（2026-12-20）

- 本次最新 branch HEAD：`68818fe08349738a4848cf16c59af51c14c4a558`。
- #95（50615919199）失敗在 `CareerMorphologyProgressionJvmTest`，根因是測試把跨城到神經診所誤用 `beginSmugglingRoute`。遊戲規則「Glitched 不能轉一般城市職業」本身不可放寬。
- 已新增 `CareerMorphologyProgression.travelToCity()`：一般旅行可改變目前城市；不授予職業、不計入跨城職業四階段走私路線。
- 治療測試改用一般旅行，並新增一般旅行不能繞過跨城職業試煉的回歸測試。
- 最新重新驗證：Full Native #97 / ID `50616177424` 與 Android validation #440 / ID `50616177538` 最後查詢均 in_progress；接手時必須重新查結果及 logs。
- 第 09 號月台目前已做外部入口解鎖與四結局選擇，**沒有**獨立室內月台場景、車廂探索或環境謎題。這是下一階段實作缺口。
- 最新美術缺口：人物／NPC／建築仍是 Canvas 佔位畫法，未建立正式高精細 2D sprite／tilemap／動畫。沒有 Emulator 真實截圖或 TANK5 真機證據。
- 工程下一步：先驗證 #97/#440；成功後建立 Emulator build/走關錄影；再做第 09 號月台內部場景，然後進入正式 2D 資產製作。


---

# H35 新聊天唯一接手提示詞｜NEON EDEN 雨港第一章已進入可操作原型（2026-12-20）

你是這個原創 Android 純 2D 賽博龐克生活冒險 RPG 專案的持續開發者。**不要要求使用者重述背景、不要只做企劃，不要只給程式碼讓使用者自己貼。** 優先使用 GitHub 工具直接檢查、修改、提交、測試與更新首頁。每次聊天結束都必須更新 README 首頁、NEON_EDEN_PROGRESS、NEXT_CHAT_PROMPT、CHATGPT_HANDOVER、工作紀錄及截圖證據紀錄，並回讀確認。

## 使用者交付偏好
- 一律繁體中文，直接講結果；使用者是非程式背景。
- 使用者只需要人類看得懂的遊戲介紹、玩法說明、世界／人物／職業圖鑑、圖文進度與可下載版本。
- 內部可以由 AI 自主選擇技術、架構、實作順序與測試；不要每件事都向使用者詢問。
- 不要宣稱未做完的功能已完成；概念圖不可當成實際遊戲截圖。

## 硬性遊戲方向
- 純 2D：等角／斜俯視 2D tilemap、sprite、手繪背景與 2D 特效。禁止 3D／2.5D。
- 人物美術提高至成熟《Cyberpunk 2077》氣質的原創 2D 版本：成人比例、精細五官、髮型、衣服剪裁、材質、義體機構。不要粗糙低解析像素小人或 Q 版角色。
- 場景要高精度、前後遮擋、雨地反射、冷暖燈光、生活細節；所有人物、服裝、地圖、故事、UI 都原創。
- 極簡 HUD：探索時世界為主，沒有常駐任務卡／任務箭頭／距離數字／資源列表／滿版操作提示。互動最多一個短暫提示。
- 搖桿優先：左搖桿走動，A 互動，B 返回，Start／Menu 選單；實體控制器存在時隱藏虛擬控制，斷線恢復觸控。所有選單必須支援手把焦點。

## 最新分支與程式狀態
- Repo：`UUPIECENO/tank5-native-optimizer`
- Branch：`tank5/9400e-g720mc12-foundation`
- 最後核實 HEAD（本次首頁更新前）：`5b2efd19fa1d389fda04ccdb9cdd1b074037be1b`
- Canvas：`android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java`
- 任務規則：`android/app/src/main/java/dev/nxnative/android/RainportMissingSevenMission.java`
- JVM 測試：`android/app/src/jvmtest/java/dev/nxnative/android/RainportMissingSevenMissionJvmTest.java`
- CI workflow 已加入該任務 JVM test。
- Canvas 已有極簡 HUD、觸控圖示、實體控制器偵測、主選單（生活工作板／返回街區）、手動釣魚、三種核心證據來源、第 09 號月台入口和四種結局選擇。
- 加密本機存檔由 v3 升至 v4，可讀 v3 並在下次保存時遷移；新增任務證據與結局資料。
- NPC 對話會因廣播／診所／檔案商／封存選擇產生不同反應。
- 以上是已提交 source code；尚未代表已完成 CI、APK、Emulator 或真機驗收。

## 最新 CI 快照（必須重查）
- Full Native ARM64 APK #95，run ID `50615919199`：最後查到 in_progress，位於 .NET SDK 安裝階段。
- Android ARM64 validation #429，run ID `50615919169`：最後查到 in_progress，位於 Checkout 階段。
- 新聊天第一件事先重查 Actions 的最新狀態與 job logs。若新 commit 已觸發更新 run，應追蹤最新 run，不要沿用舊狀態。
- 前幾輪 run #83/#84 有過 JVM 規則測試失敗；已先修正 CityLord 測試例外型別，以及神機錯亂 breakdown 後神經負荷至少保留在 FRACTURE 階段的問題。不可刪除測試或跳過檢查。

## 新聊天立即執行順序
1. 讀取最新 branch HEAD、README、Progress、Handover、UI Spec、G1-b mission design 和本文件。
2. 查 run #95/#429；讀失敗 job log，逐一修復。確認任務 JVM test 已真的在 workflow 中執行。
3. 靜態檢查 Canvas 第 09 號月台與 endingChoice 的 touch／controller 路徑、存檔 v3→v4 migration、NPC consequence；若能在 GitHub workflow 補測試，優先補。
4. 取得成功 Android debug/full APK。不可只看工作流程 started。
5. 在 Android Emulator 真正啟動並走過：霧雀對話→終端技術證據、診所補給→病患證據、季衡購票→貨運證據、釣魚→額外身份牌、第 09 號月台→四種結局、關閉重載存檔。
6. 驗證實體 USB-C／Bluetooth 控制器的按鍵、軸輸入、自動隱藏虛擬控制和斷線恢復；Emulator 與 TANK5 真機結果分開。
7. 美術先建立純 2D 角色設計稿、正式 sprite atlas／manifest、等角 tilemap／前景遮擋層，再替換 Canvas 幾何佔位人物與建築；不要一次產生大量低品質資產。
8. 擴展生活系統：打撈、採集、種植、料理、製作、NPC 日常時刻表、營火社交；手動玩法優先，24 小時派工只是附加功能。
9. 保留 TANK5 Native Switch 既有功能，保留 Local CRED 與 World 資產隔離、加密存檔，不要引入現金／ICP 付費勝利。

## 每次聊天結束交付
- README 首頁最上方更新本次最新進度與 CI 狀態。
- 更新 `docs/NEON_EDEN_PROGRESS.md`、`docs/NEXT_CHAT_PROMPT.md`、`docs/CHATGPT_HANDOVER.md`、`docs/TANK5_CYBERPUNK_UI_SPEC.md`、`docs/NEON_EDEN_SCREENSHOT_LOG.md`、當日 Worklog。
- 首頁要用玩家看得懂的文字說明「做出什麼、如何玩、還缺什麼」，讓下一個新聊天讀首頁即可知道狀態，再按連結深入工程文件。
- 所有文件更新後重新 fetch/readback，確認 commit SHA、首頁和下一聊天提示詞確實包含本次狀態。

---

# H34.2 CI 失敗根因與修正（2026-12-20）

- Full Native run #83（ID `50614475295`）最終 `failure`；失敗發生在 `Validate TANK 5 hardware and NEON EDEN world rules` 的 `CityLordExileProgressionJvmTest`，沒有進入原生 Prepare／Gradle APK build。
- 失敗原因：測試在「沒有進行中的 counter-siege 時嘗試奪回城市」的情境使用 `expectIllegalArgument`，但領域模型正確拋出 `IllegalStateException`（目前流程狀態不允許），所以測試的例外類型期待錯誤。
- 已修正測試：`android/app/src/jvmtest/java/dev/nxnative/android/CityLordExileProgressionJvmTest.java`，只把該斷言改成 `expectIllegalState`；沒有修改或放寬 CityLordExileProgression 遊戲規則，也沒有刪除測試。
- 修正提交：`a2454dd5619af603a81d60a169c3cee946471f3a`。目前尚未取得這個修正提交的新 CI 執行結果；必須在接手時確認 Actions 是否已觸發並讀取結果。
- Validation run #389（ID `50614475380`）已 `completed / cancelled`，未完成測試；不得當成通過。
- HUD 程式修改仍是 source commit `d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`，尚未通過這次完整 APK 流程。
- 雨港 G1-b 關卡設計：[第七分鐘失蹤](NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md)，目前是設計文件，尚未實作。

## H34.2 修正與下一步
- Run #83 的失敗是測試例外型別期待錯誤：缺少 active counter-siege 時，領域模型拋出 `IllegalStateException`，測試原本錯用 `expectIllegalArgument`。
- 已以 commit `a2454dd5619af603a81d60a169c3cee946471f3a` 修正測試期待為 `expectIllegalState`，沒有修改業務規則或刪除測試。
- 修正提交目前尚未有可核實的新 workflow 結果；先查 Actions，再決定是否需要修正 workflow／重新執行。
- 下一個遊戲內容工作以 `docs/NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md` 為準；三條調查路徑和四種結局尚未實作。

# H34.1 最新 CI 狀態校正（2026-12-20）

- Full Native APK run #83（ID `50614475295`）：最新查詢仍為 `in_progress`；Job 正在安裝 native build prerequisites，尚未進入 NEON EDEN／APK 編譯步驟，不能宣稱通過。
- TANK5 validation run #389（ID `50614475380`）：已變為 `completed / cancelled`；驗證 job 在 Android SDK 安裝步驟遭取消，沒有完成 NEON EDEN 規則測試。不可把它寫成 pending 或 success。
- 這兩個狀態是本次最新查詢快照；接手時要重新查 GitHub Actions，不得假設仍是同一狀態。
- 新增雨港 G1-b 第一章關卡設計：[第七分鐘失蹤](NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md)。文件定義三種調查路徑、四種處理結局、NPC／生活系統後果及驗收條件；目前只是設計，遊戲程式尚未實作。

## H34.1 新增 G1-b 主線關卡設計
- 新增文件：`docs/NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md`。
- 第一章「第七分鐘失蹤」以環境調查為核心；玩家可走技術修復、商業交涉、診所生活支線三種證據路徑。
- 三路線可組合，至少一條完成即可推進；第 09 號月台揭露核心事件。
- 結尾可公開廣播、交給診所、交給地下檔案商或自行封存，各自改變雨港 NPC／商店／後續任務。
- 釣魚打撈、園藝採集、料理、簡單製作都會提供額外線索，但不做強制打卡。
- 此文件是可實作的任務設計，不代表任務狀態機或生活操作已經進入程式碼。

# H34 最新工程交接：極簡 HUD 已改入 Android 原始碼（2026-12-20）

**這一節優先於本檔更早的 H33／H32 方向與狀態。** 使用者要求：持續完成遊戲、純 2D、人物要有成熟《Cyberpunk 2077》氣質但必須重畫、UI 少而直覺，能用實體搖桿，畫面不要堆滿提示。

## 最新已提交程式
- 分支：`tank5/9400e-g720mc12-foundation`
- NEON EDEN HUD／控制器程式提交：`d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`
- 主要檔案：`android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java`
- 探索 UI 已縮成小型生命值；常駐任務卡、資源數字列、標題橫幅、派工按鈕和操作說明已移除。
- 無實體控制器時顯示低干擾虛擬搖桿與 A／B／X 圖示；右上小型選單開啟本地派工；有實體 SOURCE_GAMEPAD／SOURCE_JOYSTICK 裝置時隱藏虛擬控制。
- 控制器按鍵及搖桿軸輸入沿用現有 KeyEvent／MotionEvent 路徑；Shop／派工面板仍保留觸控／控制器操作。
- 這是 Android source 修改；還未代表成功編譯、模擬器執行或 TANK5 真機測試。

## CI 最新狀態
- Full Native APK run #83 / ID `50614475295`：目前 in_progress。
- NEON EDEN validation #389 / ID `50614475380`：目前 pending。
- 必須讀最新 Actions 結果與 logs，先修正 build／規則問題；不要沿用舊 APK。
- 尚無 Emulator 遊戲 PNG／錄影或 8849 TANK5 真機截圖。

## 美術品質新規格
- 不用粗糙低解析像素小人或幾何色塊當正式美術。方向是成熟賽博龐克 2D 數位繪製／手繪 sprite，成人比例、精細臉部、髮絲、衣料層次、義體結構、材質反光與明確輪廓。
- 場景是高完成度等角／斜俯視 2D 背景與分層 sprite；雨水反射、霓虹冷暖光、建築前後遮擋和街區生活細節要有設計，不用隨機招牌填滿畫面。
- 肖像立繪與遊戲內小尺寸 sprite 使用同一角色設計稿；手機縮小後也要看得清人物輪廓和動作。
- 先完成玩家與四個核心 NPC／敵人，再擴大素材數量。保留來源檔、透明 atlas、manifest、授權紀錄。
- 純 2D 是硬限制：不使用 3D 模型、3D 場景或 2.5D。

## 下一階段必做
1. 查 run #83 和 #389 的最終狀態；若失敗，讀失敗 job log 並修復。Run 成功只代表其實際包含的 CI 檢查，不能當作真機驗收。
2. 以 emulator 真實執行 NEON EDEN，截取目前 HUD 畫面；檢查不同解析度／橫向螢幕／小螢幕比例與 hitbox。
3. 測試 USB-C／Bluetooth 控制器連線、隱藏觸控、斷線恢復； emulator 結果與 TANK5 真機結果分開記錄。
4. 將 Start／Menu 由目前直接打開 24H 派工，整理為極簡主選單；生活派工只藏在「生活」頁，不可成為主入口。
5. 開始正式純 2D sprite／tilemap pipeline，替換 Canvas 幾何人物；不破壞 Switch Native 核心、G1-a 任務、存檔和本地帳本。
6. 每個聊天結束更新 README、Progress、Next Chat Prompt、Handover、Master Prompt、UI Spec、Screenshot Log、Worklog 並回讀驗證。

# H33 最新接手覆蓋：2077 氣質純 2D 人物 × 搖桿優先極簡 UI（2026-12-20）

**本節優先於所有舊畫面方向。** 使用者最新補充：UI 要更少、更直觀、可用實體搖桿，不要一堆提示常駐畫面。

1. 人物美術改為《Cyberpunk 2077》成熟賽博龐克人物氣質的**原創純 2D 版**：成人比例、精細五官、髮型、服裝、義體與材質細節；不是 Q 版、不是 RO 像素小人，也不是 3D／2.5D。
2. HUD 探索時至少 90% 畫面留給世界。只保留極少必要狀態；地圖預設收起；任務、背包、角色、生活、技能、設定放在需要時打開的選單。
3. 移除常駐任務卡、任務距離、資源數字清單、技能列、按鍵圖例、每日派工按鈕、商城入口、操作說明及漂浮提示。技能列只在戰鬥或玩家呼叫時出現。
4. 靠近可互動目標時最多顯示一個短提示；對話框只在玩家主動開始對話時出現；熟悉後可關閉互動提示。
5. 實體控制器優先：USB-C／Bluetooth、左搖桿移動、A 互動／確認、B 返回、Start／Menu 開啟選單；攻擊與技能按鍵可自訂。選單必須支援搖桿焦點。
6. 偵測控制器已連線並分配玩家後，預設隱藏虛擬搖桿與觸控按鈕；斷線恢復觸控。無控制器時才出現精簡觸控操作，不堆疊文字。
7. 這次生成的城市圖只作概念稿；概念圖的 UI 仍可進一步刪減，不能當成已完成畫面、遊戲素材或實機測試證據。

## 本階段接手任務
- 先檢查 NeonEdenCanvas 現有繪製、觸控 hitbox、實體控制器事件、焦點導覽與 SharedPreferences 存檔，不破壞 G1-a、H29 派工或 TANK5 Native 原有控制器功能。
- 先實作探索 HUD 減法與控制器狀態切換，再製作純 2D sprite／tilemap pipeline。
- 驗收：無控制器觸控操作正常；USB-C／Bluetooth 控制器連線後虛擬控制隱藏；斷線恢復；地圖／選單可由控制器進入返回；探索畫面沒有常駐任務卡或多重提示。
- 每個結論分清設計、Java 程式碼、JVM tests、Android build、Emulator、TANK5 真機。不得把概念圖或 APK 編譯成功稱為遊戲畫面已驗收。

# H32 最新接手規則：純 2D × 生活世界（2026-12-20）

**這一節優先於本檔所有較舊規格。** 專案已盤點並修正為純 2D。完整盤點：`docs/NEON_EDEN_H32_PROJECT_AUDIT_AND_HANDOVER.md`；美術職業規格：`docs/NEON_EDEN_VISUAL_DIRECTION_SIX_CLASSES.md`；生活玩法：`docs/NEON_EDEN_H32_LIVING_WORLD_LIFE.md`。

## 使用者最新要求
- 純 2D，不做 3D／2.5D。
- 可參考 RO、Tree of Savior 的 2D RPG 角色和場景細節，以及 Fallout 2 的等角 2D 構圖、廢土環境敘事；不得抄素材、人物、地圖、UI、音樂或任務。
- HUD 精簡，避免免洗手遊式常駐面板、滿版提示和過多按鈕。
- 必須能手動移動和探索，並且有像瑪奇一樣有深度的生活感：採集、釣魚、種植、料理、製作、演奏、營火分享、寵物照護、玩家住宅、擺攤、商隊、社區和 NPC 日常生活。
- 24 小時派工保留為輕量補充；不能用派工取代玩家親自做的生活技能。
- 每次聊天結束前，必須把本次實際完成內容、狀態、下一步同步上傳到 GitHub 專案 README 首頁、進度、Handover、Next Chat Prompt、Worklog。

## 專案實際基線（盤點後）
- 分支：`tank5/9400e-g720mc12-foundation`。
- H32 規格更新 commit：`88a3f4b1a65661b35be724e280a777b28e168427`。
- 入口：MainActivity → NeonEdenActivity → NeonEdenCanvas。
- 現有 Canvas 是幾何佔位原型，不是正式 2D 美術；沒有正式 sprite sheet、tilemap、方向動畫或遊戲 PNG。
- 已有 G1-a：雨港手動移動、簡單阻擋、霧雀／季衡／黎醫師、資料終端、補給攤、診所支線、簡易巡邏機械、射擊和本機存檔。
- H29 已接入 24 小時本地派工；Android Keystore AES-GCM + AtomicFile 本地 slot；Local CRED／素材不進全球帳本。
- H30/H31 Java 領域模型：CareerMorphologyProgression（每城三職業、18 職業、跨城偷渡、Contract Zero、神經失序、死亡規則）；CityLordExileProgression（城主叛逃、科技移植、全城主叛逃後反攻、原城主 NPC 隨軍、成功回城、全體神機錯亂者均分城市淨 CRED）。
- 未建立 ICP Canister、dfx.json、Motoko／Rust backend、Nexus 官網或全球身份 API。
- 還沒有正式 sprite／tilemap、Emulator screenshot、TANK5 真機驗收。

## 生活系統第一個可玩切片
雨港街區先完成：手動走進夜市、診所、船塢、公共溫室、工作間；至少 5 位有日程的 NPC；可操作釣魚、採集／打撈、種植、料理、簡單工藝、營火坐下／演奏／分享料理；生活支線要和主線調查互相影響；完整本機存檔。禁止只做靜態生活技能選單。

## 優先工程步驟
1. 先核對新 commit 的 Actions，明確區分快速驗證、完整 APK、模擬器、TANK5 真機。
2. 改造 NeonEdenCanvas HUD：保留必要生命狀態、上下文互動、最少操作；移除常駐多資源數字和大型 24H 按鈕；24H 放進生活頁／工作板。
3. 建立純 2D asset pipeline：tilemap、圖層遮擋、角色方向 sprite、NPC／敵人 sprite 和 2D 動畫。
4. 先完成雨港一個可玩生活街區，再擴展六城；保留 G1-a 的 NPC、商店、任務、存檔和 H29 派工。
5. 每完成一段都用真實 Emulator 啟動截圖與 tests 驗證，之後才到 TANK5 真機。
6. 不要先做空殼六城 UI 或 NFT／付款。先做出有趣、可探索、可生活的離線核心。

# 新聊天唯一接手提示詞 — H29（2026-12-20，台灣時間）

> **本文件是目前唯一權威接手入口。請先完整讀完，再開始任何修改。** 舊版 handover、progress 或 master prompt 若與本文件衝突，以本文件為準；程式碼、Actions 和實際裝置證據若與文件不同，必須先核實程式及 CI，再修正文檔。不要讓使用者重述已經決定的事情。

## 0. 專案身分與工作方式

- GitHub：UUPIECENO/tank5-native-optimizer
- **Repository visibility：目前是 Public（公開）**，不是只有 ChatGPT 能讀取。未經使用者明確指示不可自行改成 Private；若使用者決定改 Private，先說明公開 forks／已下載副本不會因此消失。不要把錢包私密資訊、私鑰、助記詞、token、keystore 或未驗證收款字串寫入公開 repo。
- 唯一工作分支：tank5/9400e-g720mc12-foundation
- Android package：dev.nxnative.android.tank5
- 目標裝置：8849 TANK 5、MediaTek Dimensity 9400E、Arm Immortalis-G720。MC12 只有在 renderer／driver 有明確證據時才可確認。
- **只開發 Android 手機 App。** 不做 Windows、PC、桌面版或另一個跨平台產品。
- 使用者是程式新手，不要求使用者自行修改程式、跑命令列、拆 ZIP 或重新上傳大型專案；使用可用的 GitHub 工具直接工作。
- 使用繁體中文，直接說明成果及下一步。沒有證據就明確標示未完成，不可誇大。
- 每個有意義階段結束前，更新首頁、提示詞、Progress、Handover、Worklog、UI spec、Screenshot Log 和圖解，並從 GitHub 回讀驗證。

## 1. 原有 TANK5 Native 功能不可破壞

本 repo 原本是 Valhall Native／Peanuts Native 的 Android Switch 遊戲平台。NEON EDEN 必須是獨立模組，不得重寫或破壞：
- 遊戲匯入、Library、Prepare、Build、GameActivity、原生執行環境。
- XCI／NSP／NSZ／XCZ JNI 處理和遊戲資料路徑。
- Vulkan、driver readiness、diagnostics、recovery、per-game 設定。
- USB-C／Bluetooth 實體控制器、虛擬按鍵及 AutoHide。
- 存檔、設定、更新和既有安全／復原機制。

已知原生缺口：
- JNI 有 XCI probe／writeNup／extractExefs 路徑；首頁的單一 XCI SAF 選檔流程尚未完成。
- 現有 NSP 選檔流程主要處理 NSP Box plaintext NSP，不可宣稱任意加密 NSP 都能匯入。
- zh-TW 只有第一批新手字串，不是整個 App 全繁中。
- Controller AutoHide 有 CI 建置證據，但 USB-C／Bluetooth 在 TANK5 真機驗收尚未完成。

## 2. 使用者確定的遊戲方向：把 2077 的體驗重新創作成 2D

產品名稱：**NEON EDEN：AFTERLIGHT（霓虹伊甸：殘光）**。
原創城市：**Vesper 霧環城**。

使用者想要的是把《Cyberpunk 2077》那種成熟賽博龐克開放城市的沉浸感、街區生活、任務自由度、角色構築、槍械／近戰、潛行、駭入、義體和故事密度，轉化成可在 TANK5 手機上玩的原生 2D 作品；不是做早期那種普通刷怪、免洗手遊式 RPG。

**版權紅線：**
- 這不是 Cyberpunk 2077 官方移植、重製、拆包或原作轉檔。
- 不提取或轉換原作檔案；不複製角色、地圖、城市、派系、任務、台詞、音樂、音效、模型、貼圖、UI、商標或原作程式碼。
- 借鑑的是高層次設計方法與類型體驗；世界、角色、故事、任務、美術、音樂、音效、程式及品牌都要原創或具明確授權。
- 目標畫面：2D 斜俯視／等角 2.5D、橫向手機優先、可連接的開放街區、多層視差、雨水反射、霓虹、室內外、細緻角色動畫與電影感鏡頭。不要把目前幾何 Canvas 佔位畫面當成最終美術。

## 3. 核心玩法硬規則

### 探索與任務
- 玩家自己走、觀察環境、找線索、找入口；**不做一鍵自動走路、自動尋路跑任務、掛機刷裝或免洗自動清任務**。
- 主線、支線、隱藏事件、可互動室內、NPC 關係和街區變化要有內容，不只是地圖問號清單。
- 重要任務至少兩種有意義解法：調查、潛入、駭入、交涉／交易、救援、戰鬥；結果改變 NPC、派系、商店、街區、捷徑或後續任務。
- Boss 有清楚前搖、招式預警、弱點窗口、場景機制和不同階段，不可只堆血量。
- 有公寓／工作間、收納、電台、訊息、收藏、夥伴、改裝和手動存檔；生活系統要和城市冒險互相影響。
- 離線主線可玩；ICP 登入不是玩單機內容的前提。

### 職業與轉職
- 不用角色建立畫面一鍵選職；先探索找導師，完成個人委託、證據／材料收集和職業試煉，再取得職業資格。
- 職業可混合構築、合理副專長與重新專精；不同解法有不同故事和技能路徑。
- 正式初階方向含破陣者、訊網師、幽行者、界面客、**行商師**。

### 行商師
行商師是可玩的供應鏈職業，不是只站在固定商店 NPC 旁：
- 城市安全區可擺攤、開店、鑑價、賣藥水／彈藥／裝備／材料、寄售和改造。
- 郊區有移動商隊、護送、臨時補給和道路風險。
- Boss 危險區只在外圍安全前哨設補給艙，賣抗性藥劑、彈藥、情報和撤離用品，不在 Boss 房裡直接賣。
- 高階區域需要商會認證、聲望、商路與物資。
- 可賣已探索車站交通票、已啟用道路通行章、前哨補給／撤離信標；傳送只到已探索站點，不自動揭露新地區或完成任務。
- 行商師不得賣裝備修理；遊戲沒有耐久和日常修理系統。

### 怪物卡、Boss 卡與裝備
- 每種普通怪物有原創生態刻印卡 Bio-Trace，反映該怪物的獨特行為／生態，可鑲在相容武器、護甲或義體上，改變玩法構築。
- Boss 卡非常稀有且效果獨特；掉落來源、掉落表版本、產量及交易記錄可查。提供較慢的綁定碎片自用保底，但不要大量增加可交易卡供給。
- 稀有／傳奇／神話裝備和卡片不能容易掉落；公開掉落規則，不賣掉率，不承諾投資升值。
- 玩家市場長期交易可驗證的卡片／裝備；物品需唯一 asset ID、掉落收據、所有權與 escrow，防複製、防雙花。第一版先做不兌現 CRED mock market；真實 ICP 玩家間市場／佣金暫緩。
- 離線物品可以本機玩，但預設不可直接進入全球交易市場。

### 裝備歸屬感：絕不做耐久與修理
- 裝備永久保留；沒有耐久、修理費、自然折舊、死亡掉落。
- 透過取得來源、首次日期、改造歷史、刻印、徽記、使用紀錄和永久收藏增加歸屬感。
- 高階強化是玩家主動選擇的風險玩法，不等於日常磨損；爆裂只損失正在強化的單件裝備，不影響其他裝備、角色和存檔。

## 4. 六城、公會攻城與城主經濟

六城及其主題：
1. 雨港市 Rainport
2. 鐵潮城 Ironwake
3. 冠霧城 Crownmist
4. 玻璃庭市 Glassgarden
5. 灰潮城 Ashenwake
6. 失訊城 Nullsignal

每城有獨特商業服務、街區風格、Boss、Boss 刻印、攻城地形、NPC、限定外觀池與居民事件。

- 公會戰／城市佔領採情報準備、外圍路線突破、城市節點控制、領主核心等階段；初始城主任期設計 7 天，每個公會初期最多同時治理一城，之後須做反壟斷與輪替。
- 城主可從 NPC 商店／服務交易取得遊戲內 CRED 稅收分配；稅率初始研究範圍 2%–4%，測試值 3%。稅收分配初始方案：50% 城市基金、30% 公會城庫、20% 城主綁定津貼。所有均不可兌現。
- **城市轉蛋是另一條 CRED 消耗流**，初始分配：40% 城市公共基金、25% 公會城庫、20% 城主綁定津貼、15% 系統移除。不要和 NPC 商店服務稅的分配混為一談。
- 城主不能增發 CRED、操控掉率、移除保底或對個別玩家改機率。城市基金與公會城庫只能支付系統服務；支付才形成真正 Sink。
- 城主治理收益是遊戲內財政，不是 ICP／現金，不可提領。

## 5. 遊戲貨幣與六城轉蛋：使用者特別確認不是付費項目

**CRED 是純遊戲內賺取貨幣，城市轉蛋、裝備強化、保護材料與城主津貼都不是付費商品。**

- CRED 只從主線／支線、探索、怪物、Boss、職業任務、商隊、城市／公會事件及遊戲內經營等正常遊玩取得。
- 禁止用台幣、信用卡、Google Play Billing、ICP、其他加密貨幣、第三方代充購買 CRED、抽數、轉蛋券、強化次數、保護符或保底。
- 也禁止付費禮包、會員、通行證、首儲、訂閱、外部兌換碼等間接送 CRED／抽數／強化資源。
- CRED 不可兌換 ICP／現金／法幣，不上鏈、不橋接、不成為有價代幣。
- 六城轉蛋只抽當地主題外觀，不抽戰力、Boss 卡或可交易戰鬥裝備。公開獎池、機率、保底、重複品轉城市織影券、抽取紀錄。
- 任何遊玩取得的有外觀裝備可登錄永久衣櫃；登錄不消耗原裝備。套用外觀只變畫面，不改屬性。
- 強化 +1 至 +5 安全、+6 至 +8 風險、+9 至 +12 臨界。+9 以上要在操作前顯示成功／退階／爆裂機率、材料和費用，二次確認；爆裂只損失該件裝備，已登錄外觀保留。
- +9 以上強化成功出現貼合角色／裝備的薄型發光能量膜；+10 至 +12 更精緻，屬視覺效果，不暗藏戰力。
- 城主拿到的是玩家實際消耗 CRED 的重新分配，不得額外鑄幣。
- 以上六城轉蛋、衣櫃、強化目前都是設計規格，尚未接入現有 Canvas 原型。

### 防通膨原則
- Faucet 有每日／每週上限和唯一事件 ID；不能因離線重送或重複完成任務重複發幣。
- 真正 Sink：製作加工、義體校準、插槽／拆卡、消耗品、交通、商隊物流、城市建設、攻城後勤、mock market 成交費、非戰力收藏與轉蛋系統移除。
- 稅收只是轉移，不是 Sink；城市基金／公會城庫支付給系統服務才算 Sink。
- 每週監控 CRED 來源／Sink、餘額分布、物價、物品生成量、Boss 卡集中度和異常增發。
- 不以維修裝備作為貨幣消耗來源。

## 6. ICP／DFINITY 全球互通及目前收入想法

先讓本機單機內容好玩及穩定，再按順序加入：
1. 自願 Internet Identity 登入、雲端角色同步。
2. 好友、封鎖、檢舉、公會與公告。
3. 全球委託、非同步世界 Boss、賽季與排行榜。
4. 經後端權威驗證的玩家交易和線上 CRED 經濟。
5. 完成安全／法律／平台政策審查後，才研究 Direct APK 的 ICP 付費內容。

即時走位、碰撞、技能和戰鬥判定留在手機端；Canister 儲存身份、角色摘要、社交、世界事件、訂單和權益。Cycles 要設預算、低水位監控和降級；線上服務失效不能阻斷離線主線。

**使用者目前最優先的真實收益模式：在 X 推廣自己做的遊戲，喜歡的人自願直接把 ICP 轉到開發者本人控制的錢包。**
- 不是遊戲代收、託管、交換、代轉或抽佣。
- 不提供裝備、徽章、遊戲幣、功能、商品或任何遊戲權益回饋；這是和付費商品分開的自願支持。
- X 是推廣渠道，不會因發文自動產生收入；只有收到玩家自願轉帳才有收入。
- 收款地址尚未驗證；不要從舊聊天、記憶或文件複製候選字串到公開 repo／App／首頁。先核驗網路、格式、控制權及小額測試。
- 不承諾可以支付 GPT；用實際入帳、匯率、退款、稅務、cycles 和營運成本計算。
- 玩家裝備交易和可能的市場佣金是較長期研究，不是現階段確定的 ICP 收益。第一版市場先使用不兌現 CRED。
- 不可宣稱目前已有 Canister、主網商城、玩家交易佣金或任何 ICP 遊戲收入。

## 7. H21 已驗證工程現況（不要覆蓋為過期狀態）

### 最新 source
- G1-a 主要 gameplay source commit：e4be15319f1fb57324ef553c017efd9380914de2。
- 原始碼存在：android/app/src/main/java/dev/nxnative/android/NeonEdenActivity.java。
- 原始碼存在：android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java。
- MainActivity 有「進入 NEON EDEN」入口，manifest 註冊獨立 Activity。
- NeonEdenActivity 獨立全螢幕及 lifecycle，不重用 Switch GameActivity。
- NeonEdenCanvas 有雨港下層 4200×1800 虛擬世界、手動移動、鏡頭、簡易建築阻擋、HUD、雨景。
- 三位 NPC：霧雀（主線線索）、季衡（補給商）、黎醫師（診所支線）。
- 互動資料終端；簡易巡邏機械與攻擊；生命值、急救包、彈藥。
- 季衡有限庫存：醫療包 35 CRED、彈藥包 25 CRED、轉運票 60 CRED；初始庫存有限。
- 黎醫師診所補給支線：買醫療包交付，完成得到 55 CRED。
- 主線終端調查原型報酬 80 CRED；巡邏機械回收原型報酬 12 CRED。
- CRED、物資、位置、任務、商店存量以 SharedPreferences 原型保存。
- **現有美術是 Canvas 幾何佔位圖；不是最終 sprite、動畫或成品品質。** 簡易敵人無正式 AI／Boss；沒有完整 item ID／正式背包資料庫；沒有完成 G1 15–25 分鐘完整章節。
- 六城、公會戰、城主財政、怪物 Bio-Trace 卡、Boss 卡、玩家市場、轉蛋、衣櫃、強化、薄膜、行商師完整職業、完整轉職劇情均尚未實作。

### 最新 Full Native APK CI
- Run #30：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048
- Run ID：50600319048；Job：156133624825；狀態 success。
- Source commit：e4be15319f1fb57324ef553c017efd9380914de2。
- Artifact ID：17355757397；artifact 名稱 TANK5-Native-Optimizer-Full-APK。
- Artifact ZIP SHA-256：53ac425d8b3fb3288e5a66670b59d2c173255e75dcb6eef69cf8be39c3a1051e。
- APK SHA-256：ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da。
- APK 142,093,874 bytes；package dev.nxnative.android.tank5；versionName 0.1.2；versionCode 100200；ABI arm64-v8a。
- CI 驗證包含真實 Prepare engine、pack assets、16 KB zipalign、apksigner、16 個 ARM64 ELF PT_LOAD 16 KB alignment。
- 這是 Debug APK，不是正式 Release。CI build success 不是 TANK5 真機驗收。

### 測試和圖片證據
- 尚無 NEON EDEN Android App 實際運行後的 screenshot PNG artifact。
- 尚無 TANK5 真機截圖、操作驗收或長時間穩定性結果。
- README 裡的 SVG／資訊圖是設計或進度圖，不能當實際遊戲截圖。
- 不可把原始碼存在、CI 成功、APK 可下載說成真機已通過。

## 8. 新聊天接手第一階段：先做可驗證 G1，而不是再寫企劃

1. 先讀本文件及下列工程文件，並檢查唯一分支目前 HEAD 和 Actions，確認沒有新 commit／build。
2. 審查 NeonEdenActivity／Canvas、MainActivity、Manifest、Gradle、assets、input、touch、controller、save、tests 和既有 Switch 原生路徑。
3. 建立 Android emulator／instrumentation 啟動測試和 screenshot capture；先擷取入口、雨港、NPC、商店、支線的真實 PNG，Actions 保存 artifact。若流程或 workflow 現在不能跑，先找出實際阻塞並修好。
4. 檢視目前 Canvas 技術是否足以達成精緻 2D 斜俯視／等角 2.5D 的最終品質；做工程決策記錄。選 renderer 前先檢查現有依賴與 Activity lifecycle，避免盲目新增大型框架。
5. 把 G1-a 原型提升成可玩 15–25 分鐘垂直切片：連接街道、夜食攤、診所、住宅、屋頂、能源站；NPC 日程／立場；主線「第七分鐘失蹤」及至少兩條支線；一項多解法任務及可見後果；近戰／槍械／駭入初始構築、至少兩種義體、兩種敵人行為與機制型 Boss；公寓存檔。
6. 補正式物品資料、CRED faucet/sink 測試、任務狀態機和原子存檔；支援觸控和實體控制器。
7. 跑單元／儀器測試及 Full Native ARM64 APK workflow，檢查原生 Prepare assets、簽章、zipalign、16 KB ELF。真機驗收獨立列出，不可用 CI 代替。
8. G1 真正可玩後，再實作職業轉職、行商師、怪物刻印、Boss 卡、玩家市場 mock，然後六城攻城、CRED 轉蛋／衣櫃／強化。ICP 在線功能最後才做。

## 9. 必讀專案文件

請逐一打開並讀取：
- README.md
- docs/NEON_EDEN_PROGRESS.md
- docs/NEON_EDEN_ENGINEERING_AUDIT.md
- docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md
- docs/NEON_EDEN_CITY_RPG_DIRECTION.md
- docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md
- docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md
- docs/NEON_EDEN_ICP_ARCHITECTURE.md
- docs/NEON_EDEN_CREATOR_SUPPORT_MODEL.md
- docs/NEON_EDEN_MONETIZATION_PLAN.md
- docs/NEON_EDEN_SCREENSHOT_LOG.md
- docs/TANK5_CYBERPUNK_UI_SPEC.md
- docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md
- docs/CHATGPT_HANDOVER.md 最後最新 H21 節點
- 最新 worklog。

## 10. 每個階段必須零遺漏交接

每階段完成或暫停前，必須同一工作分支更新並回讀：
1. Repo 首頁 README：新功能、實際畫面／流程、操作、限制、狀態。
2. NEON_EDEN_PROGRESS：規格、程式、測試、CI、真機、ICP、收入分開。
3. NEON_EDEN_AFTERLIGHT_MASTER_PROMPT：最新要求和工程紅線。
4. NEXT_CHAT_PROMPT：完整獨立提示詞，下一個聊天不必問使用者重複需求。
5. CHATGPT_HANDOVER：日期、分支、source commit、修改檔案、CI／artifact／hash、真機結果、錯誤與下一步。
6. 新增 worklog，記錄做法、原因、未完成事項。
7. UI spec／架構圖更新；概念圖清楚寫「設計示意，非實機截圖」。
8. SCREENSHOT_LOG 更新；每張真實圖記錄 commit、APK version、裝置、日期、解析度、流程與 SHA-256。
9. APK 有產出記 run ID、artifact ID、SHA-256、package/version、簽章及 16 KB 檢查；沒產出就明說。
10. 重新從 GitHub 讀回檢查連結、檔案和狀態一致，然後在聊天回覆附首頁、進度、Worklog、handover 和下階段提示詞連結。

**嚴禁：**把規格說成程式完成；把 APK CI 說成真機測試；把概念圖說成遊戲截圖；把虛構交易、玩家數或收入當成事實；新增 CRED 付費入口；刪改原生 Switch 功能；要求使用者重複說明已知決策。


---

# H22–H24 新增權威決策：六城敵對陣營、零界單件噴裝、ICP 住宅與 Nexus 官網

**必讀文件：**
- docs/NEON_EDEN_SIX_FACTIONS_PVP_HIDDEN_CLASS.md
- docs/NEON_EDEN_ASSET_LEDGER_SECURITY.md
- docs/NEON_EDEN_HOUSING_DISTRICTS_ICP.md
- docs/NEON_EDEN_CHARACTER_LIFECYCLE_REVIVAL.md

### 六城敵對出生陣營
- 六城各有出生區、安全核心、外圍警戒區、爭奪區與高危遺址；六城永遠敵對，不同城市出生玩家在安全核心外可以互相攻擊。
- 每城有專屬出生被動及三條起源技能樹，與劇情職業並行，不能把出生城變成固定職業。
- 安全核心禁止玩家互殺；敵城守衛會追捕入侵者；每個出生區至少兩條出口，防止堵門守屍。
- 城市起源技能不能付費解鎖或付費加強。

### 隱藏職業零界行者
- 初生玩家可自行深入出生城最危險區域，找無標記零號遺物，觸碰後看完風險，再主動接受誓約轉職。
- 零界行者高機動、高爆發、高操作上限，三條技能樹：裂界刃、虛無獵殺、逆熵引擎。
- **最終死亡規則：每次零界死亡最多只隨機噴出一件當時穿戴的合格裝備，在死亡地點形成地圖掉落；不再使用一次掉落全部裝備的死亡箱。**
- 背包、倉庫、未裝備收藏不噴；一般職業完全不噴裝、不設耐久和修理。
- 零界每次死亡職業階位、技能、共鳴歸零，角色戰鬥等級回 Lv.1。
- 被噴裝備是真正原資產，擊敗玩家取得原物；不複製。已有鑲嵌卡片隨母裝一起移轉。
- 同公會自殺餵裝、同帳號洗殺、重複拾取和交易回滾必須稽核。

### DFINITY 防複製
- 每件裝備一個 Canister 產生的 canonical asset_id；owner、state、WORLD_DROP、ESCROW 和來源履歷由 ICP 權威帳本決定。
- raw_rand 在 Canister 端選擇單件掉落，處理 await 時建立 pending death、鎖定裝備並在 callback 後 revalidate。
- WORLD_DROP 只引用同一 asset_id；同一物品多人並發拾取只有第一個權威 update 成功。
- Stable Memory／Stable Structures 保存資產與事件；Certified Variables 驗證來源查詢；不宣稱絕對零漏洞。
- 首版不用每件裝備 NFT 化；少數外部錢包收藏品才評估 ICRC-7。

### 六城 ICP 住宅與官網收益
- 六城各有永久私人住宅系列，每個 Principal 每城最多一套主要住宅；ICP 一次購買，永久解鎖該城非戰力生活功能。
- 雨港：港灣生活台；鐵潮：機械工坊展間；冠霧：全息檔案館；玻璃庭：私人共生花圃；灰潮：社區生活廳；失訊：零訊記憶劇場。
- 房產帳號綁定，角色死亡不失去；沒有租金、耐久、修理、強制維護費。初版不轉售、不 NFT 化，不承諾增值。
- 免費公共旅舍保留基本存檔、基本倉庫與社交入口；不買房仍可完整玩主線和 PvP。
- 購屋不給戰力、Boss 掉率、稀有裝備、CRED 產出、攻城分數、PvP 視野或商業稅率優勢。
- 官網 NEON EDEN Nexus：Internet Identity 登入、錢包連接、住宅購買、ICP 付款、Ledger 交易紀錄、角色復歸和資產履歷。
- Internet Identity 不是錢包；每筆付款由玩家自持錢包明確簽署。官網與 Android 必須處理 app-origin-specific Principal，設 canonical identity origin 或安全綁定，並實測帳號一致。
- **首版採逐筆付款，不先保管玩家預存 ICP 餘額。** 個人 subaccount 儲值／提款要先做台灣虛擬資產法規與資金保管審查。
- Google Play 發行版與 Direct APK 網站 ICP 付款分流；不得用網站付款連結規避 Play 政策。
- 住宅、復歸、額外角色欄位屬付費服務；CRED、轉蛋、強化、Boss 卡與戰鬥力仍不得用 ICP 或法幣購買。

### 台灣法規風險
- 《網路連線遊戲服務定型化契約》需要官網／登入／購買頁公布付款方式、費率、商品內容、適用年齡與退款資訊。
- 《虛擬資產服務法》於 2026-07-22 公布；目前官方法規資料庫標示尚未施行，施行日由行政院另定。真正收 ICP、提供預存餘額或提款前，必須重新查核並取得律師意見。
- 不可聲稱官網已存在、ICP 已能儲值、房產已能購買或已有 ICP 收入。


---

# H25 最新權威決策 — 交界廢都、動態安全區、Contract Zero 與 ICP 合規營收

新聊天必須先讀：
- [交界廢都世界規格](NEON_EDEN_ECLIPSE_JUNCTION_NEUTRAL_CITY.md)
- [ICP 合規營收計畫](NEON_EDEN_ICP_REVENUE_COMPLIANCE_PLAN.md)
- [六城陣營／神機錯亂者規格](NEON_EDEN_SIX_FACTIONS_PVP_HIDDEN_CLASS.md)
- [六城住宅及中央專屬居留帶](NEON_EDEN_HOUSING_DISTRICTS_ICP.md)
- [ICP Asset Ledger 防複製](NEON_EDEN_ASSET_LEDGER_SECURITY.md)

## 中央中立城

- 六城之間新增中立城：交界廢都 Eclipse Junction，不屬於任何一城。
- 神機錯亂者（Null Wraith；舊暫名零界行者）專屬住宅區在中央城，叫失序居留帶 The Unmoored Quarter，不屬於六城領土。
- 中央城唯一安全區是回火廢場；主線大 Boss 重組／重生期間啟動安全。Boss 被六城勢力擊殺後安全解除，整個中央城全面 PvP；下輪重組重新啟動安全區。
- 住宅、室內、商店和道路都不是安全區；購屋不會獲得免戰或防噴裝。
- Boss 暫名原初機神・零心 The First Engine: ZEROHEART。

## 隱藏轉職 Contract Zero

- 從六城出生地出發，必須保持未完成任何一般主職業轉職／進階認證。
- 手動穿過敵對 PvP 區，直闖中央大 Boss 核心，親自找到沒有地圖標記的「第七份無主委託 Contract Zero」。
- 每個出生城有不同環境線索，終點都在 Boss 核心；沒有自動尋路、地圖標記、付費解鎖或一鍵傳送。
- 找到後先揭露死亡規則，完成任務與試煉並自願接受誓約才解鎖神機錯亂者。
- UI／程式正式名稱使用「神機錯亂者」，不要再把舊名零界行者當官方名稱。
- 神機錯亂者每次死亡最多隨機掉一件穿戴裝備，直接在地圖上爭奪；背包／倉庫不噴；職業成長與戰鬥等級歸零。一般職業不掉裝。

## ICP 收益：禁止法律規避

- 不得改名儲值、把商品偽裝捐款、用境外網站／人頭錢包／拆單規避監管。
- 最早可落地路線：官網以合規法幣支付販售房屋／角色服務，營運者用自有資金透過當時合法可用的合規虛擬資產服務商購買 ICP，轉進營運者 treasury wallet。
- 玩家直接 ICP 付款商品，只在台灣律師書面分類並確定必要資格後啟用；首版不代管玩家預存 ICP、不交換、不提款。
- 無對價創作者支持可獨立收 ICP，但不能給房屋、角色、道具、CRED 或任何遊戲權益。
- Google Play 的數位商品遵守 Play Billing；Direct APK／官網獨立分流，不以外部網站規避 Play 規則。
- 《虛擬資產服務法》已公布；行政院 2026-12-18 公告預計 2027 Q1 上路，正式施行日仍須查行政院公告。不得把 2026-12-20 的狀態寫成未來已施行。
- 新增任何 ICP 商品付款、儲值、提款、市場和保管服務前，重新查法規並取得法律意見。

## H25 工程狀態

H25 只新增世界規則、ICP 營收架構和交接文件；沒有新增 Android gameplay code、網站、Canister、真實付款、APK 或新實機截圖。不可說已完成或已能收款。下一步先建立 central city state model、world boss cycle state machine 和 Contract Zero 任務狀態機，並對 ICP 收益流程做本機 mock 訂單測試。


---

# H28 — 全球成長反哺本地世界（最新決策）

**下一聊天必讀：**
- [本地／ICP 雙世界架構](NEON_EDEN_LOCAL_ONLINE_HYBRID_ARCHITECTURE.md)
- [本地存檔安全與跨世界進度](NEON_EDEN_LOCAL_SAVE_SECURITY.md)
- [H28 工作紀錄](WORKLOG/2026-12-20-neon-eden-h28-cross-progression.md)

## 最終跨進度規則
- Global → Local：全球經權威服務確認的職業、等級、Boss 勝利、裝備精通，解鎖本地工作、材料、生活活動、研究與工坊圖樣。
- Local → Global：任何本地 CRED、材料、裝備、等級、稱號、任務、探索、Boss、掛機時間都不能換成全球資料。
- Local CRED 永遠不可交易、轉帳、兌 ICP、換 World CRED 或上鏈。
- 只有純外觀偏好設定可從本地同步帳號。
- Global profile 必須由線上帳號服務驗證後才能建立 LocalProgressionBenefits；該 Java class 是規則計算器，不是簽章驗證器。正式整合前不得信任本機自填 level/class。

## 全球成長解鎖本地內容
- Breaker：機械工坊／廢料回收。
- Signalist：訊號校準／資料修復。
- Ghost：夜間遺跡調查。
- Interface：共生溫室研究。
- Merchant：城際商隊與補給委託。
- Glitched：異常調查／零心記憶。
- 全球等級 1–9、10–24、25–49、50–79、80–100，24h 本地派工收益分別 20／22／24／26／28 Local CRED；最高 +40%，不再提高。
- 普通材料每階段 +1，最高 +4。
- Boss 世界勝利解鎖本地 Boss 記憶研究。
- 全球裝備精通 tier 1–4 解鎖本地工坊圖樣與展示；不複製原鏈上裝備、asset_id、戰鬥數值或交易權。

## 24 小時派工
- 全帳號一個派工槽；每 24 小時點一次。
- 第一次點擊啟動，不立即給獎。
- 到期再次點擊，領取上一輪並啟動下一輪。
- 缺席多日只領一輪，不累積。
- 全球等級只改變本地收益階級，不增加領取次數。
- 本地派工不挖礦、不跑背景常駐工作。

## H28 已新增程式
- LocalProgressionBenefits.java：全球 progression → 本地活動與收益。
- LocalIdleEconomy.java：職業工作、Boss 研究工作、24h 單次派工。
- HybridEconomyRulesJvmTest.java：跨進度、每日上限和 Local/World 隔離測試。
- Full Native CI 已把 LocalProgressionBenefits 加入 JVM 編譯／測試清單。

## 尚未完成
Global profile API／簽章驗證、派工 UI、派工素材展示、LocalSaveVault 與現有 RPG save 整合、ICP Canister、全球伺服器均未完成。不能把 Java domain model 稱為已接上遊戲。


---

# H29 接手覆蓋 — 本地生活台已接入 Android 原型

> 這段覆蓋 H28 的「派工 UI 與現有 RPG save 尚未完成」狀態。新聊天務必先檢查 branch HEAD 和 H29 CI，不要把舊 run #317 當作 H29 成功。

## H29 最新原始碼
- 新增 `android/app/src/main/java/dev/nxnative/android/LocalDispatchLedger.java`：獨立本地派工帳本。
- 更新 `LocalIdleEconomy.java`：可從加密資料還原派工週期。
- 更新 `NeonEdenCanvas.java`：HUD 右上「24H 派工」入口；觸控與手把 Start／Menu 開面板；工作選擇、倒數、素材與 Local CRED 展示、到期領取。
- 更新 `AndroidLocalSaveVault.java`：新增 slot 儲存，story_world 與 daily_dispatch 不互相覆蓋。
- Canvas 的舊 SharedPreferences 劇情存檔已改為加密 story_world slot；只有成功加密寫入後才清除舊明文資料。
- Full Native workflow 新增 LocalDispatchLedger JVM 測試編譯與執行。

## H29 派工產品規則
- 全帳號單一派工槽，首點開始 24 小時；到期再點領取一輪並啟動下一輪；缺席多日只領一輪。
- Starter 工作只有三種：拆解回收、屋頂共生菜園、街區補給跑腿。
- 初階每輪 20 Local CRED；素材分別 4 廢料／4 共生草藥／2 補給印記。
- 本地 Local CRED／素材僅留本地，不能兌 ICP、轉 World CRED、上鏈、鑄造世界資產或改變全球角色。
- Global → Local 仍待權威 global profile API／Canister；目前 UI 明示只開放 Starter 工作，不可信任本機填寫的全球 level／profession。

## H29 安全與誠實邊界
- AES-GCM、Android Keystore、AtomicFile、noBackupFilesDir 是一般本地檔案保護，不是不可破解保證；Root、Hook、改程式、記憶體或 wall-clock forward manipulation 都可能影響純本地結果。
- 24 小時 timer 使用裝置 wall clock 並偵測時間倒退；離線裝置無可信全球時間，因此不能把時間 anti-cheat 說成完美。將來任何可交易價值必須依賴服務端時間及權威帳本。
- H28 quick validation run #317 是 commit 381cd9d 的舊結果，不是 H29 新碼驗證。先查 H29 新 commit 對應的兩個 workflow run。
- 尚無 H29 APK 成功證據、Android PNG、Emulator screenshots 或 TANK5 真機驗收。

## H29 文件
- [本地派工實作說明](NEON_EDEN_LOCAL_DISPATCH_IMPLEMENTATION.md)
- [雙世界架構](NEON_EDEN_LOCAL_ONLINE_HYBRID_ARCHITECTURE.md)
- [本地存檔安全](NEON_EDEN_LOCAL_SAVE_SECURITY.md)
- [H29 工作紀錄](WORKLOG/2026-12-20-neon-eden-h29-local-dispatch.md)

## 新聊天下一步
1. 核對目前工作分支 HEAD、H29 Actions 的 JVM 測試與 Full Native APK 結果；失敗先修，不跳下一階段。
2. 完成 Android Emulator 安裝／啟動／UI 截圖 artifact，逐張標 Emulator，不能冒充 TANK5 真機。
3. 建立權威 Global profile snapshot API／Canister query 和驗證；線上資料無效或離線時退回 Starter。
4. 將 Global 職業、等級、Boss 勝利和裝備精通接入本地派工解鎖，所有 bonus 受 H28 hard cap 限制。
5. 然後再做職業生活活動、工坊圖樣和本地素材用途；不能先加入本地到全球的經濟橋。


## H29 Actions 進度更新（2026-12-20）
- Full Native run #62： [50607879802](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50607879802)，source `689bfab2be71772e8cc836acfb5b48bb70474140`。
- 已成功：Validate TANK 5 hardware and NEON EDEN world rules（包含 H29 HybridEconomyRulesJvmTest）；on-device Prepare engine build 亦成功。
- 最後核對時：完整 Android Gradle APK build in progress；後續 package verification／artifact upload 未完成。不要宣稱 APK 已成功。
- Quick run #318–#320 因同分支連續文件同步而 cancelled；不視為 build failure 或 success。


## H29 最新 CI 更正（2026-12-20）
- Full Native [run #62](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50607879802) source `689bfab2be71772e8cc836acfb5b48bb70474140`：JVM tests 與 Prepare engine 成功；Gradle APK compile 因 `NeonEdenCanvas` 中 `resourceDisplayName(Resource)` 未定義而失敗，沒有 APK。
- 已修正呼叫為 `dispatchResourceName(Resource)`，修正 commit `0ea848ace13dd740631040017ac58488535cdc69`。
- Full Native [run #63](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206) 使用修正後 commit；截至本次更新，H29 JVM tests 和 Prepare engine 已成功，Gradle APK build 正在執行；APK verification／artifact upload 尚未完成。
- 新聊天開始前須查 run #63 最終結果；不可把 run #62 記成 APK 成功，也不可把 run #63 的進行中狀態當成成功。


## H29 Full Native 最終驗證 — run #63 success

- [Full Native run #63](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206) completed / success；source commit `0ea848ace13dd740631040017ac58488535cdc69`。
- H29 rules tests、Prepare engine、完整 Gradle APK、Prepare 資產驗證、zipalign 16 KiB、apksigner、16 個 ARM64 ELF alignment 與 artifact upload 全部通過。
- [APK Artifact ZIP](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206/artifacts/17358637987)，artifact ID `17358637987`；到期 2027-01-19 09:41:05 UTC。
- ZIP SHA-256 `b77ac7ec357efb0a1642d045d1319e41bd96ecbe1b5495501845fdd3680c7878`；APK SHA-256 `8dcc376d73bef25de100ed7fc216eaa6d32103fef073d727b47d8e46ed479b4d`。
- APK：`dev.nxnative.android.tank5` / 0.1.2 / versionCode 100200 / arm64-v8a / 142,143,026 bytes。
- #62 的單一 `resourceDisplayName` 方法引用錯誤已修正為 `dispatchResourceName`，#63 重新完整建置成功。
- Emulator PNG 與 TANK5 真機驗收仍未完成。


## H29 安裝前簽章／存檔警告

- [Debug signing 與本機存檔安全說明](TANK5_DEBUG_SIGNING_AND_SAVE_SAFETY.md)。Run #30 舊 APK 憑證 SHA-256 為 `572d931622595501dce7fb0dc717aebbe4a59eeddfac87d1c17fd2f20c36e56e`；H29 Run #63 APK 憑證 SHA-256 為 `c9e4116cef8fe821a8358467f42c96e4721e296dafa97588b4e4f1538196d4a9`，已確認不同。
- 若裝置已安裝 Run #30／其他簽章的同 package，Android 可能拒絕覆蓋安裝。**不要解除安裝或清除資料**；H29 Keystore 加密存檔尚無跨安裝匯出／還原功能。
- H29 APK 是 Debug build；固定 Release signing key 和 GitHub Secrets 尚未配置。


---

# H30 接手覆蓋：六城城主 Boss 流亡、隨軍反攻與返城均分

## 新增原始碼
- `CityLordExileProgression.java`：完整領域狀態機。
- `CityLordExileProgressionJvmTest.java`：測試六城門檻、錯誤陣營拒絕、Boss 隨軍、反攻失敗撤回、成功返城、全陣營均分、餘額結轉與冪等。
- Full Native workflow 已包含上述 Java source 和 test runner。

## H30 固定規則
1. 六城原城主就是原有 Boss NPC；首敗後存活逃往中央 ZEROHEART，移植本城技術並開中央隱藏區。
2. 六位原城主全部流亡才解鎖神機錯亂者公會反攻。
3. 反攻每場開始時，該城原城主 Boss NPC 親自站在神機錯亂者攻擊方；是 NPC Boss，不是可控制召喚物。
4. 反攻失敗原城主撤回中央城；成功則同一 NPC 回城恢復本城 Boss／城主身分。
5. 隱藏區與歷史科技移植紀錄保留；城市奪回後對 ZEROHEART 下一場終局戰的科技增益停止。
6. 奪回城市的淨 CRED 扣除營運／公共準備金後，由全體合資格神機錯亂者 Principal／帳號均分，不是只有勝利公會分紅。每帳號一份，參戰／貢獻不加權，餘額結轉，payout ID 冪等。
7. 分配的是遊戲內 CRED，不是 ICP、現金，不可提領；CRED 絕不出售或兌 ICP。

## H30 當下狀態
- Java rules source 和 JVM tests 已寫入；新 Full Native run 尚待最終結果，先核對 GitHub Actions。
- 這只是 domain model；線上公會、Boss AI、Canister 權威帳本和 UI 未完成。不要將規格或 JVM 測試說成多人功能已上線。
- 詳細內容：[H30 完整規格](NEON_EDEN_CITY_LORD_RETURN_AND_FACTION_REVOLT.md)。

## 下一步
1. 確認 H30 CityLordExileProgressionJvmTest 在 Full Native CI 通過；失敗先修。
2. 新增每城原城主 Boss AI 戰場支援技能、撤退／返回動畫和城市 Boss encounter 狀態。
3. 設計攻城三階段與 Boss NPC 支援技能，不讓 NPC 自動一擊決定勝負。
4. 建立權威 Global Guild／Faction membership、City Treasury、daily dividend snapshot／payout Canister；全陣營一 Principal 一份。
5. 才接入中央隱藏區與反攻 UI、城市返城劇情、分紅通知和 CRED 錢包 UI。


---

# H31 接手覆蓋：遊戲視覺方向、六城特色職業與生活技能

先讀本文件、NEON_EDEN_VISUAL_DIRECTION_SIX_CLASSES.md、NEON_EDEN_PROGRESS.md、CHATGPT_HANDOVER.md。H31 新增正式視覺與職業基準，commit ba9c4bb98d23f0c954c006f26ccd58ccae3ada46。

## 使用者最新不可違反規則
1. 創角只有肉身人類；沒有職業義肢與職業能力。
2. 六城特色職業要經導師劇情與試煉轉職，轉職才開始義肢改造。
3. 想轉成別城特色職業，必須親自偷渡到該城並完成特殊轉職任務。
4. 隱藏職業神機錯亂者只能由未轉職、未改造的肉身人類，在中央 ZEROHEART 接取；已轉職者不可接。
5. 神機錯亂者以過度義體改造換取極高戰力，累積神經失序與瘋狂風險；沿用既定死亡懲罰：戰鬥等級回 Lv.1、技能／階位／共鳴／過載歸零，每次最多隨機噴一件合格穿戴裝備。
6. 六城職業、三技能樹、職業義肢、生活專長均已列在 H31 視覺職業規格。
7. H30 城主 Boss 叛逃、中央科技隱藏區、六城全流亡後開啟神機錯亂者公會反攻、原城主 NPC 隨軍攻打、成功後返城恢復 Boss／城主身分、全體合資格神機錯亂者平均分配淨 CRED 的規則維持不變。

## H31 文件
- docs/NEON_EDEN_VISUAL_DIRECTION_SIX_CLASSES.md

## 下一步工程任務
1. 先核對目前 branch HEAD 與 H30/H31 Actions；不得將舊 CI 成功誤報成新 commit 驗證。
2. 盤點 NeonEdenCanvas、NeonEdenActivity、現有素材與 H29 派工 UI，保留既有功能。
3. 將 H31 視覺規格轉為實際可用的 tilemap／sprite sheet／動畫資產規格，先完成雨港 G1-b 一個可玩垂直切片。
4. 做出角色肉身→第一次轉職→義肢外觀改造的真實 UI 與遊戲流程；跨城偷渡和隱藏職業先以任務狀態機測試。
5. 不要先做六套空殼職業畫面；先完成一個職業完整可玩的戰鬥、技能、互動與生活技能。
6. 概念圖必須標示「概念設計／非實機畫面」；只有 Emulator／真機 capture 才能列為遊戲截圖。
7. 同步 README、Progress、Handover、Next prompt、Worklog；列明真實 commit、測試結果、APK artifact 與未完成項目。


## H39.1 接手追加任務
目前已加入角色像素圖集與兩影格動畫（參考最新 README／Worklog）。下一輪先查最新 Godot Core CI 與分支 HEAD，確認本輪 smoke test；若有 GDScript 語法或靜態型別問題先修到乾淨通過。接著做四方向移動與碰撞／可探索區域，再擴充角色待機、互動、釣魚、修理動作影格。美術全程使用 GDScript 手工像素矩陣與程式材質，不使用圖像生成額度。嚴格區分程式測試、遊戲視窗實際畫面和使用者品質驗收。