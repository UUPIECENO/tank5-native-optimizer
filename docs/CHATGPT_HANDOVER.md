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
# H43.3｜CC0 像素素材管線切換與素材收件目錄建立（2026-12-21）

**本輪工作範圍：只建立資料夾、素材規格與交接規範；尚未替換場景圖形。**

- Repo：`UUPIECENO/tank5-native-optimizer`
- Branch：`tank5/9400e-g720mc12-foundation`
- 上一輪視覺／遊戲程式 source：`ae27d8956cf5b123b43330dc3b535d8b96f612bb`（H43.2，場景畫面尚未換圖）。
- 素材目錄結構 commit：`2620c531af5efd8fe82f876b116c352bc4549e4e`；僅新增 README／授權表／空資料夾標記，沒有改場景程式或加入 PNG。
- Godot Core CI #147 / Run `50685351812`：**SUCCESS**；對上述素材目錄 commit 執行 Godot 4.8 Import、Smoke Test、正式 Rainport、Combat、主街 Vulkan 截圖及 artifact 上傳全部成功。
- CI #147 主街截圖 Artifact [#17389389925](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50685351812/artifacts/17389389925)；這是同一 H43.2 畫面重新驗證，並非素材替換後的新美術。
- 本輪 README／GPT 起始頁／交接文件已同步 H43.3；下一個工作階段仍須重新查當前 branch HEAD。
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


## 接手操作清單
- Repo：`UUPIECENO/tank5-native-optimizer`；Branch：`tank5/9400e-g720mc12-foundation`。
- Steam 專案：`games/neon_eden_steam/`；Godot 4.8；TANK5 Android 原生專案獨立保留。
- 先確認 HEAD / 最新 workflow；H133 程式 commit：`f94cf392550234d3a51d37150099875436ea1bd5`，CI #133 成功。
- 使用者美術規範以完整八色 Palette Lock + 24×48 + 64×32 iso + FastNoiseLite puddles + 3-layer rain + HDR glow + high-res CanvasLayer 為最高優先。
- 下一輪：全域 Palette audit → 建築側牆細節 → 角色方向與攻擊動畫 → 武器／晶片／Boss → Android 60 FPS profile。
- 使用者非技術者，不要求他貼程式；自主執行並以繁體中文回報。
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

## 最新接手資訊

- Branch HEAD：dc399e869cbe5ff56454a0530c36da7cd2d63a7e。
- 最新完整通過 Godot CI：#130／50640869024。
- #129 是取消的舊 run，不是失敗程式結果；#130 覆蓋所有最新程式更改。
- 最新三組實際畫面 Artifact：主街 #17372435544、戰鬥 #17372400882、Rainport #17372311396。
- H42.9 已將正式 Rainport 角色 draw rect 調成 true 24×48；不可回退成 26×38。
- 本輪後續若更改任何 games/neon_eden_steam 程式，必須再執行完整 Godot CI 並檢查 PNG。

---

# H42.8｜角色比例、HUD、雨港主街、HDR 靜態快取驗證（2026-12-20）

**Godot CI #125 / Run 50640170514：SUCCESS**  
Source commit：91b52165321ba75dbbc8221725650ef2ab4d2b07  
驗證內容：Godot 4.8 Import、Smoke Test、正式 Rainport runtime、純 2D 等角戰鬥 runtime、主街 runtime screenshot 與 artifacts 上傳全部成功。

## 本輪交付
- 人物／敵人 24×48 邏輯矩陣，48×96 ImageTexture，成人修長比例、人形敵人剪影。
- 戰鬥 HUD 刪除左右大面板與底部按鍵說明；CanvasLayer 僅保留左上 HP／Energy 細條和敵人細資訊。
- 正式 Rainport 刪除地點／等級／線索／資源大面板；CanvasLayer 僅保留 HP 細條和互動訊息，舊存檔 schema 3 遷移補 hp=100。
- 新增獨立 Rainport 主街場景，含熱湯攤、診所、資料終端、玩家＋兩位 NPC、貨箱、販賣機、通風口。
- 64×32 等角地磚、暗瀝青、FastNoiseLite 水窪、倒影 Shader、三層雨粒子、蒸氣、PointLight2D、WorldEnvironment Glow。
- 靜態街景在 _ready 烘焙為 RGBAH ImageTexture；runtime capture 確認 RAINPORT_STATIC_BACKGROUND_CACHE_OK。
- Mobile/Vulkan/HDR2D；三套 PNG 擷取程式使用 RGBA8 + linear_to_srgb，避免 HDR 線性紋理轉 PNG 偏暗。

## 最新實際畫面
- 主街 #17371104609：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640170514/artifacts/17371104609
- 戰鬥 #17371293846：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640170514/artifacts/17371293846
- 正式 Rainport #17371244890：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50640170514/artifacts/17371244890
- 三份均為 1280×720 原圖＋2560×1440 2×預覽。
- PNG SHA256 和 artifact digest 詳見 docs/NEON_EDEN_SCREENSHOT_LOG.md。

## 尚未通過的驗收
- 使用者最終美術驗收仍待確認。
- Android 實機 60 FPS 未量測。
- 正式 Rainport 舊場景尚需完整 Palette Lock 色碼稽核。
- 完整八方向角色動畫、武器／晶片／Boss／處決仍待開發。

下一步：查最新 HEAD/CI → 打開最新 PNG → 精修主街密度及地面反射 → 正式 Rainport palette audit → 角色方向／戰鬥內容 → Android profile。

---

## 交接硬性提醒
- CI #125 SUCCESS 的驗證 source commit 為 91b52165321ba75dbbc8221725650ef2ab4d2b07。
- 先查 branch HEAD 與 Actions；若有後續程式修改，重新測試。
- 主街 GPU bake 檢查必須在 Vulkan runtime capture，不可放在 headless smoke。
- HDR PNG 必須 RGBA8 + linear_to_srgb；HDR static bake 用 RGBAH 保留 emission。
- 正式 Rainport 和 Combat UI 保持 CanvasLayer，不可移回低解析度 world draw。
- HP schema 3 遷移需要保留；不要讓舊存檔丟進度。
- 使用者未驗收前，不可宣稱達到商業級美術；Android 60 FPS 未實機測試。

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

## 接手操作清單
- Repo/branch：`UUPIECENO/tank5-native-optimizer` / `tank5/9400e-g720mc12-foundation`。
- Steam 專案：`games/neon_eden_steam/`；Godot 4.8。
- H42.4 程式 commit `b8775f7683522510d72c2160b11487b1a17643be` 已由 CI #79 / run `50635445182` success 驗證；artifact #17369758097。開始新工作前仍須檢查是否有更新的程式 commit。
- 先看最新 PNG，再改美術；不使用生圖。
- 下一階段：全域 palette lock → 64×32 等角地磚／建築模組 → 方向動畫 → 武器／晶片／Boss → 手把與長時間測試。
- 每個工作階段結束都更新人類首頁和 GPT 接手 prompt，並記錄實際 CI 與截圖證據。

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

## 完整戰鬥規格
請先讀 [NEON_EDEN_COMBAT_DESIGN.md](NEON_EDEN_COMBAT_DESIGN.md)，不要只依賴本交接摘要。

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



## 接手摘要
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

# H39 最新交接摘要｜Steam Godot／程式化像素美術（2026-12-20）

- 使用者明確說明：美術可以純程式完成，不要使用任何生圖額度。採 Godot 4.8 GDScript、手工像素矩陣、專屬色盤、建築模組、雨與反射、逐格動畫；不要用粗糙幾何人形佔位。
- 已新增獨立 Steam／PC 專案：`games/neon_eden_steam/`；主場景改為雨港可操作場景 `scenes/rainport_world.tscn`。
- 操作：WASD／方向鍵移動；E 互動／調查；F 釣魚；R 修理；T 熱湯；V 賣魚；1／2 結局；F5 存檔；F9 讀檔。
- 首章有三項調查資料、三名 NPC、兩種結局、釣魚／打撈／修發電機／夜市熱湯、遊戲幣／體力／經驗／等級／關係／本機存檔。
- Steam 商業方式：買斷本體＋免費 Demo，先離線完整遊戲；AI 夥伴後續；不支付 Steamworks 費用直至 Demo 與商店素材足夠成熟。
- 商城轉蛋使用遊戲中賺取的貨幣，不使用現金；不做付費抽卡與 Pay-to-Win。
- Godot 初始 CI #1 / ID `50626518629` 成功，但只驗證初始規則／存檔測試；本次新場景的 CI 必須重新查。TANK 5 validation #615 成功。
- 程式化預覽 PNG 只存在於本對話附件，不是遊戲 runtime 截圖，也不是 repo 資產。實際場景需要 Godot 執行截圖驗收。
- 下一位 GPT：先查最新分支 HEAD 和 Godot CI，讀 `docs/GPT_START_HERE.md` 及本文件列出的新規格；不要要求使用者貼命令或編輯程式。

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

## H38 自主學習夥伴核心規格

使用者希望遊戲角色不是固定聊天機器人，而是能像養成孩子一樣自主提問、學習、記憶、反省、修正、形成專長，並跟主人共同成長。已建立規格文件 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`，包含 Curiosity Queue、五類記憶、主動提問排程、自主研究與沙盒測試、Skill Registry、反思評估、人格成長、權限分級、ICP／EDEN LINK 分工及驗收流程。此為規格，不是已實作功能。下一位 GPT 優先交付可測試的學習循環，不得只做聊天 UI。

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

# H35.1 交接修正：一般城市旅行與職業走私已分離（2026-12-20）

最新 branch HEAD：`68818fe08349738a4848cf16c59af51c14c4a558`。
#95 失敗根因是測試把一般旅行誤用職業走私路線；已新增 `travelToCity()`，測試也確認一般旅行不會繞過跨城職業條件。不要改回舊測試，也不要放寬隱藏職業限制。

新版 CI #97（50616177424）與 #440（50616177538）最後查詢 in_progress。重查 Actions 後讀取每個失敗 job log。

第 09 號月台只完成外部入口解鎖／四結局選擇；內部場景、列車車廂、環境謎題都還沒做。Canvas 人物與環境仍是佔位美術；沒有 Emulator PNG／影片、真機驗收或新版 APK。


---

# H35 交接紀錄｜雨港第一章進入可操作原型（2026-12-20）

最新分支 HEAD（本次文件更新前）：`5b2efd19fa1d389fda04ccdb9cdd1b074037be1b`。
主要程式：`NeonEdenCanvas.java`；任務規則：`RainportMissingSevenMission.java`；測試：`RainportMissingSevenMissionJvmTest.java`。

## 本次做了什麼
1. 極簡 HUD 與控制器優先：探索畫面刪除常駐資訊；實體控制器偵測存在時隱藏虛擬觸控；Start/Menu 主選單提供生活工作板與返回街區。
2. 任務狀態模型：任務核心證據、生活額外證據、重複事件保護、四種結局、版本化 binary encode/decode。
3. 現有終端、診所與商人互動已連接三個核心證據。
4. 港邊釣魚有拋竿、等魚、短時間收竿與額外身份牌證據。
5. 第 09 號月台入口顯示由核心證據控制；玩家要親自走到入口；四種結局以觸控／手把選擇，並改變三位 NPC 後續對話。
6. 加密本機主存檔升級 v4，解碼接受 v3 與 v4；舊 v3 不丟棄原進度。

## 目前不可以宣稱
- 尚無 CI 完成結果。最近 run #95（50615919199）在 .NET setup；#429（50615919169）在 Checkout；接手時重查。
- 尚無成功的新 APK／Emulator 操作截圖／TANK5 實機測試。
- Canvas 人物與建築尚非最終美術，使用幾何佔位畫法。高精細純 2D sprite 和 tilemap 還沒完成。
- Android 實際互動整合雖已提交，但尚未 Emulator 實際完整走關驗收；JVM 測試只驗證任務模型本身。

## 新聊天先做
讀 `README.md`、`docs/NEXT_CHAT_PROMPT.md`、`docs/NEON_EDEN_PROGRESS.md`、本文件、`docs/TANK5_CYBERPUNK_UI_SPEC.md`、`docs/NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md`。
第一件事重新查 Actions #95／#429。若失敗讀 job logs。接著拿成功 APK、跑 Emulator 完整流程並截圖，再驗證控制器。其後開始高品質 2D 角色／地圖資產管線。
保留 TANK5 Switch Native 功能、G1-a 舊內容、H29 派工、Local CRED／World 資產隔離與加密存檔。

**固定規則：每次聊天結束都更新 GitHub 專案首頁進度與交接提示，並回讀確認；使用者不應需要提醒。**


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

# H34 實際程式交接（2026-12-20）

NEON EDEN 最新程式已由規格進入第一批 HUD 實作：
- Source commit：`d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`。
- 修改檔：`android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java`。
- 生命值以小型狀態條顯示；常駐標題、任務卡、資源數字列、24H 派工入口、底部操作說明移除。
- 觸控控制顯示透明移動盤及 A／B／X 字母按鈕；右上簡單選單圖示開啟派工面板。
- `hasPhysicalController()` 遍歷 Android InputDevice，排除 virtual device，檢查 SOURCE_GAMEPAD／SOURCE_JOYSTICK；連接後不顯示觸控控制。
- 觸控 hitbox 隨按鈕位置更新；原有遊戲按鍵／搖桿軸輸入、Shop／dispatch 行為保留。
- Start／Menu 現在仍開啟派工面板，這只是過渡入口；下一步須建主選單，把派工收進「生活」。
- 尚未完成任何 emulator／TANK5 真機驗收；CI run #83 in_progress、#389 pending（最近已查到的狀態，接手時必須重查）。

美術的新標準：成熟賽博龐克 2D 數位繪製／手繪 sprite；成人比例、細緻五官、服裝層次與義體結構；場景高完成度等角／斜俯視 2D 分層。禁止 3D／2.5D，也不再用低解析幾何小人當正式美術。所有素材必須原創或有明確授權。

接手先查 CI，後做 emulator，之後才做搖桿真機；再把 Start/Menu 主選單整理好，正式建立 sprite／tilemap pipeline。保留 TANK5 原生 Switch 引擎、G1-a 任務、加密本機存檔與 LocalDispatchLedger。不得把程式已提交說成已通過 CI 或已能在真機運作。

# H33 交接覆蓋：最新畫面與控制器需求（2026-12-20）

使用者最新決策必須優先遵守：
- 人物視覺是《Cyberpunk 2077》成熟賽博龐克氣質的**原創純 2D 版本**，成人比例、精細臉部、服裝剪裁、義體和材質；不可做 Q 版，也不做 3D／2.5D。
- 探索 HUD 至少 90% 畫面留給遊戲世界；地圖預設收起，任務／背包／角色／生活／設定收進選單。
- 不要常駐任務卡、任務距離、資源清單、技能列、按鍵圖例、操作說明、派工卡、商城入口或漂浮提示。
- 互動只在靠近時顯示單一簡短提示；對話窗由玩家主動開啟；熟悉後可關閉提示。
- 以實體 USB-C／Bluetooth 搖桿為主：左搖桿移動、A 互動／確認、B 返回、Start／Menu 開選單；攻擊與技能可自訂。控制器連線後自動隱藏觸控虛擬按鈕，斷線才恢復；選單需能用搖桿操作。
- 本次生成的城市圖是概念稿，不是 Android 執行截圖、正式 sprite、tilemap 或已接入遊戲的資產。概念圖目前仍顯示少量地圖／技能按鈕，正式 UI 必須比圖中更精簡。

當前實作狀態沒有因為概念圖而改變：NeonEdenCanvas 仍為幾何佔位；這次 UI 規格尚未實作；沒有 Emulator PNG 或 TANK5 真機驗收。本階段只更新設計與交接，不宣稱程式完成。

下一工程任務：讀取 docs/TANK5_CYBERPUNK_UI_SPEC.md、docs/NEON_EDEN_PROGRESS.md、docs/NEON_EDEN_H32_PROJECT_AUDIT_AND_HANDOVER.md 和最新 branch HEAD；先檢查 Canvas touch hitboxes、KeyEvent／controller routing、焦點導覽、既有存檔格式，實作極簡探索 HUD 和自動隱藏虛擬控制，再逐步製作純 2D 角色與場景資產。

# TANK5 Native Optimizer — 持續開發交接紀錄

> 本文件是跨聊天接續工作的唯一交接入口。每完成一個有意義的開發階段，必須更新本文件的「目前狀態、變更紀錄、驗證結果、下一步」及最下方的「新聊天接手提示詞」。不要只留下摘要而漏掉實際分支、提交 SHA、建置編號或測試證據。

## 0. 本次檢查基準（2026-12-20）

- GitHub 專案：`UUPIECENO/tank5-native-optimizer`
- TANK5 工作分支：`tank5/9400e-g720mc12-foundation`
- 本文件上一輪交接基準 HEAD：`d6ff6be67e0d289f6ffaaec7a9e329a56e6ee994`
- 本階段最新已知工作分支 HEAD：`21242c699424f0ee147c11e1a7d3be7c0dbf4e6b`（Android-only README／產品頁提交；交接文件本次更新會再產生新 SHA）
- GitHub `main` HEAD：`e827062e0da0302b025b3bb550698fc9d829057d`（2026-12-19 15:38:52 UTC）
- 在 `d6ff6be` 時，工作分支比 main 領先 32 個提交、落後 0 個提交。該數字是歷史比較基準，不是目前差異數。**所有 TANK5 程式與最新功能以工作分支為準。**
- 使用者上傳的 `tank5-native-optimizer-main.zip` 是 main 線來源；本次已直接從 GitHub 讀取工作分支，不需要再次上傳 208 MB 原始碼 ZIP。
- 原始專案本質：Valhall Native / Peanuts Native 原生 Android Switch 執行環境的 TANK5 裝置專用分支，不是一般 Android 清理器，也不是只做介面的測試殼。
- **最新明確範圍修正：只做 Android 手機端 TANK5 9400e 專屬 App。** 不開發 Windows 工作台、PC 版 Switch Native Studio、桌面 XCI 轉 EXE 或其他跨平台產品。

## 1. 專案目標與裝置

目標裝置：
- 裝置：8849 TANK 5
- SoC：MediaTek Dimensity 9400e；部分韌體回報識別字為 `MT6989T-e` / `MT6989T`
- GPU 家族：Arm Immortalis-G720
- MC12（12 核）只有在實際 renderer／driver 明確回報時才能標示為已確認；不能只憑通用 G720 字樣推斷。
- ABI：`arm64-v8a`

核心目標：
- 保留完整 Valhall Native / Peanuts Native 原生引擎及上游修正，不可為了方便改成只有 UI 的假引擎版本。
- 在 TANK5 裝置層加入精確 SoC/GPU 辨識、繁體中文介面、專屬識別、Vulkan readiness、溫度／電池資訊及診斷報告。
- 安全優先：未完成真機測試之前，Android 系統 Vulkan driver 為預設；MaliSX2 僅允許使用者手動測試；PanVK 為實驗性 driver，不得自動強制啟用。
- 不內含遊戲資料、韌體、BIOS 或金鑰。使用者須自行提供合法取得的檔案。

## 2. 已有實作（以工作分支程式碼為準）

- TANK5 專用 application ID：`dev.nxnative.android.tank5`
- 版本：`0.1.2`
- ABI：`arm64-v8a`
- TANK5 Control Center：Settings → Help → TANK5 專用控制中心。
- 控制中心顯示 SoC、GPU renderer 證據、GPU tier、RAM、目前 Vulkan driver、最近一次 Vulkan readiness 摘要、Android thermal status、電池溫度等。
- 可開啟完整 Vulkan Readiness 檢查與 graphics self-test。
- 可複製／分享診斷報告，報告涵蓋裝置、driver、Vulkan readiness、thermal、battery、ABI、build fingerprint 與最近遊戲 log 資訊。
- SoC fallback 與 renderer 證據分開呈現；MT6989T-e / MT6989T 不與 MT6989（Dimensity 9300）或 MT6991（Dimensity 9400）混淆。
- 不可把電池溫度或 Android thermal status 說成 GPU die 溫度。
- TANK5 專屬啟動器識別、T5 emblem、色彩配置與 zh-TW / Hant 字典已加入；翻譯字典以外的上游字串仍可能顯示英文。
- 工作分支另有 CI、繁體中文品牌、診斷與完整 APK 工作流程：
  - `.github/workflows/tank5-android.yml`：快速 launcher/UI smoke test，使用 fake pack engine，**不是可玩正式包**。
  - `.github/workflows/tank5-native-apk.yml`：完整 ARM64 原生 Prepare engine 建置流程，應以此流程產生完整 APK。

相關文件：
- `docs/TANK5_9400E_G720_MC12.md`
- `docs/RELEASE_NOTES_TANK5_0.1.2.md`
- `docs/TANK5_FULL_APK_BUILD.md`

## 3. 0.1.2 完整 APK 建置證據（已成功）

GitHub Actions：
- Workflow：TANK 5 Native APK (full Prepare engine)
- Run ID：`50589406224`
- Run 編號：`12`
- 狀態：completed / success
- Head branch：`tank5/9400e-g720mc12-foundation`
- Head SHA：`d6ff6be67e0d289f6ffaaec7a9e329a56e6ee994`
- Artifact ID：`17351690502`
- Artifact 名稱：`TANK5-Native-Optimizer-Full-APK`
- Artifact 建立時間：2026-12-20 06:12:48 UTC
- Artifact 到期時間：2027-01-19 06:12:44 UTC
- Artifact ZIP 大小：118,985,411 bytes（GitHub 回報）
- Artifact ZIP SHA-256：`e155a9492513e57e906abcfbbacc78cf62a16092e37e116aa07f0a5fb891aa9b`

本次已經下載並解開該 GitHub Actions artifact，得到 APK：
- APK 內部檔名：`nxnative-debug.apk`
- APK 大小：142,077,382 bytes
- APK SHA-256：`da23a706cff97b76180a08cb56dfb188269793d66849c4669a28ff61a425fd3c`
- Workflow 驗證 package：`dev.nxnative.android.tank5`
- Workflow 驗證 versionName：`0.1.2`
- Workflow 成功完成下列步驟：
  1. TANK5 hardware identity JVM tests
  2. `peanuts/scripts/ondevice-stage.sh` 真正建置 on-device Prepare engine
  3. Gradle 完整 ARM64 APK build（非 fake pack engine）
  4. 檢查必要的 native libraries 與 pack assets
  5. `zipalign -c -P 16`
  6. `apksigner verify --verbose`
  7. 檢查所有 ARM64 ELF PT_LOAD segment 的 16 KiB alignment
  8. 檢查 package ID 與 versionName
  9. 產生 APK SHA-256 並上傳 artifact

本次又對實際下載的 APK 做獨立檢查：
- APK 中找到 16 個 `lib/arm64-v8a/*.so`。
- 使用 `readelf -lW` 逐一檢查，16 個 shared libraries 的每個 LOAD segment alignment 均為 `0x4000`（16 KiB）。
- APK 中可確認包含：
  - `libpython3.14.so`
  - `libnxpack.so`
  - `libdmsh_xlate.so`
  - `libSPIRV-Tools-shared.so`
  - `libzbicdec.so`
  - `libdmsh_spvn.so`
  - `libdmsh_rwspin.so`
  - `libunoodle.so`
  - `assets/pack/python.zip`
  - `assets/pack/tools.zip`
  - `assets/pack/version.txt`

重要區分：
- **完整原生 APK 已在雲端成功建置並通過 workflow 所列的包裝驗證。**
- **尚未完成 8849 TANK 5 真機安裝、實際啟動、Vulkan 渲染、遊戲相容性、效能、溫度與長時間穩定性驗證。**
- 成功的 GitHub Actions artifact 不是 GitHub Release，也不代表已發布到 Google Play 或已安裝到使用者手機。
- 不得將快速 UI smoke-test artifact 稱為完整可玩包；此處已取得的是 full Prepare engine workflow 的 artifact。

## 4. 真機測試前的安全規則

1. 初次安裝與測試先維持 Android system Vulkan driver。
2. 不要自動安裝或強制選擇 MaliSX2；要由使用者手動切換並保留回復 system driver 的路徑。
3. PanVK 是 experimental，不能預設啟用。
4. 不要把 G720 MC7 / MC8 社群數據當成 MC12 測試。
5. 不要聲稱已達特定 FPS、溫度、功耗或可玩性，除非有 TANK5 真機記錄。
6. 未經記錄 title ID、game build ID、裝置 fingerprint、GPU renderer、Vulkan driver/version 的遊戲，不應加入特定遊戲效能 patch。
7. 遊戲檔、韌體、BIOS、金鑰不屬於 APK 內容。

## 5. 下一個工作階段：優先順序

### P0 — 讓使用者取得並安裝已建置 APK
- 提供目前已下載的完整 APK 檔案，不要求使用者再下載 208 MB 原始碼 ZIP。
- 指導使用者在 TANK5 安裝。若覆蓋安裝因 debug signing key 不同或 versionCode 問題失敗，先讀取錯誤訊息，不要直接要求清除資料；先確認是否有重要設定。
- 安裝完成後確認 App 名稱、版本 0.1.2、啟動成功及權限狀態。

### P1 — 真機硬體診斷
- 在控制中心產生完整診斷報告。
- 保存並檢查 SoC property、Build fingerprint、GLES renderer、Vulkan physical device、vendor/device ID、Vulkan API、driver ID/version/info、extensions、supported ABIs、Android thermal status、battery temperature/voltage/state。
- 診斷結果應區分「renderer/driver 明確觀測」與「由 SoC 推論」。

### P2 — 基礎穩定性
- 檢查冷啟動、背景/前景切換、旋轉/視窗尺寸、控制器輸入、儲存權限、遊戲匯入流程、Prepare 流程及錯誤訊息。
- 執行 Vulkan readiness 與 graphics self-test，保存原始 log 和報告。
- 每一項問題都要記錄重現步驟、實際輸出、裝置 fingerprint 和對應 commit。

### P3 — 遊戲與效能測試
- 每款遊戲記錄 title ID、game build ID、設定、driver、Vulkan facts。
- 至少記錄 native FPS、frame-time percentiles、1% low、電池功耗/溫度與 Android thermal status。
- 進行短測與至少 10 分鐘長測；如遇異常溫度、GPU hang、crash 或資料損壞，立即回復安全設定並保留 log。
- 完成可重複的 TANK5 MC12 證據後，才評估 MaliSX2 與各遊戲專用 profile。

### P4 — 正式發佈前
- 重新跑 full native APK workflow。
- 更新版本號、release notes、checksum、安裝/升級/回退說明。
- 先標示為 TANK5 0.1.2 test build；只有真機驗證完成後才能考慮正式 GitHub Release。

## 6. 每個聊天階段都必須更新的交接規則

每完成一個有意義的工作階段，ChatGPT 必須：
1. 將最新狀態寫入本文件（或更新此文件），包括日期、branch、commit SHA。
2. 清楚區分已完成、雲端通過、真機未測、推測與待辦。
3. 列出實際改動檔案、測試命令、測試結果與失敗項目。
4. 更新「下一個工作階段」。
5. 更新最下方完整的新聊天接手提示詞，使新聊天不用重問已知資訊。
6. 不可只說「已完成」；沒有真機或 CI 證據就必須標示未驗證。
7. 優先直接使用 GitHub 連線讀取與提交程式碼；使用者不懂程式，不應要求使用者手動修改原始碼或上傳大型 ZIP，除非確實無法透過現有連線完成。

## 7. 可直接貼到新聊天的完整接手提示詞

你現在接手的是 **TANK5 Native Optimizer** 專案。請先完整讀取 GitHub 檔案 `docs/CHATGPT_HANDOVER.md`，再檢查 GitHub repository 與工作分支，然後直接延續開發，不要要求使用者重新描述。

**專案來源**
- Repository：`https://github.com/UUPIECENO/tank5-native-optimizer`
- 工作分支：`tank5/9400e-g720mc12-foundation`
- 本交接文件基準 HEAD：`d6ff6be67e0d289f6ffaaec7a9e329a56e6ee994`
- 不要把 `main` 誤當成 TANK5 最新分支；本次基準時工作分支比 main ahead 32 commits。
- 核心是 Valhall Native / Peanuts Native 原生 Android Switch 執行環境，不是一般清理 App，也不是 fake UI demo。

**使用者需求與工作方式**
- 使用繁體中文。
- 使用者不是程式設計師，請自行讀取 GitHub、分析程式碼、執行可用的 CI/檢查並完成可安全完成的修改。
- 不要要求使用者重複提供已知資料，也不要要求重新上傳整個大型 ZIP；優先使用 GitHub connector 和既有 CI artifact。
- 每個有意義的聊天階段結束前，更新 `docs/CHATGPT_HANDOVER.md`，並提供一段完整、可直接貼進新聊天的交接提示詞。
- 不要承諾背景工作或未來才交付；所有工作都要在當前聊天可完成的範圍內執行。
- 不要捏造 build 成功、裝置測試、FPS、溫度、相容性或已發布狀態。

**硬體目標**
- 8849 TANK 5
- MediaTek Dimensity 9400e；韌體識別可能是 MT6989T-e / MT6989T
- GPU 家族 Immortalis-G720
- MC12 只有在 renderer / driver 明確報告時才可確認，不能由一般 G720 字串推斷。
- ARM64

**目前程式與功能**
- TANK5 package ID：`dev.nxnative.android.tank5`
- 版本：0.1.2
- TANK5 Control Center 位於 Settings → Help。
- 有硬體辨識、繁體中文部分在地化、Vulkan readiness、graphics self-test、thermal/battery diagnostics、分享完整報告。
- Android system Vulkan 是安全預設；MaliSX2 可由使用者手動測試；PanVK 為實驗性，不可自動選擇。
- 電池溫度不是 GPU die 溫度。
- 沒有遊戲資料、BIOS、firmware、keys。

**已驗證的雲端建置**
- Full native workflow run：`50589406224`（run #12，success）
- Artifact ID：`17351690502`
- Artifact 名稱：`TANK5-Native-Optimizer-Full-APK`
- Artifact expiry：2027-01-19 06:12:44 UTC
- APK SHA-256：`da23a706cff97b76180a08cb56dfb188269793d66849c4669a28ff61a425fd3c`
- package ID / versionName 已由 CI 檢查為 `dev.nxnative.android.tank5` / `0.1.2`
- 完整 Prepare engine、Gradle APK、APK signature、zipalign、16 KiB ELF segment alignment 都通過。
- 實際 APK 內含 16 個 ARM64 shared libraries；本次另以 readelf 獨立檢查，所有 LOAD alignment 都是 0x4000。
- 這是 debug-signed CI artifact，不是正式 GitHub Release。
- 尚未在使用者實體 TANK5 測試，因此不得稱為已完成真機驗證或正式可玩發佈。

**立即任務**
1. 先確認目前工作分支 HEAD 是否已變更，檢查本交接文件與相關 workflow。
2. 使用者已需要一份容易取得的 APK；優先提供既有 full-native artifact 的 APK，不要讓使用者下載大型原始碼 ZIP。
3. 接著帶使用者在 TANK5 安裝並取得診斷報告；安裝問題要先依錯誤精準處理，不要讓使用者冒然清資料。
4. 根據真機診斷修復問題；修改後更新文件、commit 到 TANK5 工作分支、執行 CI。
5. 真機測試前保持 system Vulkan 為預設，不要自動強制 MaliSX2/PanVK。
6. 每完成一階段，更新本文件及最下方的新聊天接手提示詞。

**安全與品質原則**
- 保留現有原生引擎與既有功能，避免重寫或刪除無關程式。
- 修改前先讀原始碼、測試與 upstream/license 約束。
- 不要引入沒有來源的二進位檔、封閉 driver、遊戲資料或金鑰。
- CI success 只代表雲端建置與自動檢查成功；真機結果必須有真機 log 證明。
- 先完成可重複、可回退的穩定性工作，再做高風險效能調校。


---

# 最新交接覆蓋規則（2026-12-20）— 本節優先於上方舊版歷史提示

## A. 使用者已最終確認的產品範圍

**只做 Android 手機端的 TANK 5 9400e 專屬工具。**

上方歷史對話曾討論 Windows Switch Native Studio、PC 端 XCI 轉 EXE 與 Windows/Android 雙平台，這些都已被使用者明確更正並排除。新聊天不得再提出或開發 PC／Windows 版，不可擴大產品範圍。

正式目標：
- App 名稱：TANK5 Native Optimizer／TANK5 原生最佳化器。
- 裝置：8849 TANK 5。
- SoC：Dimensity 9400e（韌體識別可能 MT6989T-e／MT6989T）。
- GPU：Immortalis-G720；MC12 需 renderer／driver 明確回報才算確認。
- Package：`dev.nxnative.android.tank5`。
- 核心：Valhall Native／Peanuts Native 的 Android 原生 Prepare engine 與遊戲執行能力。

## B. 賽博龐克 UI 是硬性產品規格

Cyberpunk Forge 色彩語言：午夜藍黑、電光青、紫光、琥珀提示、珊瑚紅危險狀態。

必須落實在 App 真正畫面，而不只是 GitHub 宣傳文：
- 首頁控制台與首次啟動引導。
- 遊戲庫與每款遊戲頁。
- TANK5 控制中心。
- Vulkan Lab。
- GPU Driver 安全中心。
- 每款遊戲最佳化頁。
- 效能監測頁。
- 故障診斷與安全回復。
- 更新與版本中心。

介面要繁體中文、白話、圖文並茂、點擊目標清楚；新手先看到「現在狀態、代表什麼、下一步做什麼」，技術細節可展開。不能為了霓虹效果犧牲可讀性。沒有實測數據時顯示「尚未收集」，不可製造 FPS、溫度、相容率或成功狀態。

## C. 本階段 GitHub 已提交成果

- App 控制中心新手文字與測試順序：`b4f2be17c42a0bcd4d7c07fddfeb3e7c59395555`
- TANK5 Cyberpunk Forge 色盤：`4284591525e50856d1be423d1f8a6cabd8e22eb2`、`45c9c197e9152f014ab03d3c051cdaf95c1a41a7`
- 跟隨 app 資源色盤的觸控回饋：`a7fe6a271af411e810de6e61d5397b3eb4bc8a8f`
- 首頁 SVG 主視覺：`585d7581b49896b6c007e14674156456dd416719`
- 詳細手機產品與 UI 規格：`350400cf45731dea69b43e96f253fc8487e560cd`
- TANK5 開發分支 README：`21242c699424f0ee147c11e1a7d3be7c0dbf4e6b`
- GitHub 預設 main 首頁 README：`95fca7011f87ca06c9924f42de09930b08e128b9`
- 本階段 worklog：`0f7e6ecc289b78af4c937de53bd1b03bace80e0f`
- 最新交接覆蓋前的開發分支 HEAD：`023caaa26bab921038a2199e8f8d7a9b0e89eacf`

重要文件：
- `README.md`
- `assets/tank5-cyberpunk-overview.svg`
- `docs/TANK5_CYBERPUNK_UI_SPEC.md`
- `docs/WORKLOG/2026-12-20-android-only-cyberpunk-forge.md`
- `docs/CHATGPT_HANDOVER.md`

## D. CI／APK 狀態（本次查核）

- 完整原生 APK workflow：run `50591993983`，head SHA `a7fe6a271af411e810de6e61d5397b3eb4bc8a8f`。查核當下仍在執行 Gradle 完整 APK build；Prepare engine 與硬體 identity JVM tests 步驟已通過，Verify APK 與 Upload artifact 尚未開始。
- Android validation workflow：run `50592138853`，head SHA `21242c699424f0ee147c11e1a7d3be7c0dbf4e6b`，因後續 push/concurrency 而取消，不能算成功。
- 0.1.2 基準 full-native APK workflow #12（run `50589406224`）是成功的舊版建置，**不包含本階段 Cyberpunk UI 更新**。
- 目前尚未取得本階段新版 APK artifact。後續聊天必須重新查 Actions 最新 run，不要把舊 APK 當作最新 UI 版。
- 真正 TANK5 真機安裝、Vulkan、遊戲、畫面、效能、溫度與長時間測試仍未驗證。

## E. 下一階段順序

1. 重新查最新 TANK5 branch HEAD 與 Actions 最新 run。
2. 確認 run `50591993983` 是否完成。若成功，下載並驗證 artifact；若失敗，抓取可取得的 job logs，修正失敗點後重跑。
3. 核對 APK package、versionName、debug signature、native Prepare engine assets、16 KB ELF alignment、SHA-256。
4. 繼續 Android App 首頁與首次啟動流程，不要只停在 Control Center。
5. 完成 Vulkan Readiness 的新手卡片：通過／注意／不支援／尚未收集，並逐項說明「代表什麼、對遊戲的影響、下一步」。
6. 完成核心 zh-TW 文案，不可假裝全 App 已翻譯。
7. 真機測試開始前仍維持 System Vulkan；MaliSX2 手動測試；PanVK 不自動啟用。
8. 每個有意義階段要更新 main README（當產品介紹有變）、開發分支 README、UI 規格、WORKLOG 與本文件，最後一節必須保持最新完整提示詞。

## F. 最新可直接貼到新聊天的接手提示詞

你現在接手 **TANK5 Native Optimizer — Android-only 手機端專案**。使用者已最終指定只需要 TANK 5 9400e 專屬 Android 工具。請勿開發 Windows／PC 版、PC Switch Native Studio、桌面 XCI 轉 EXE 或跨平台產品。

**先讀文件**
1. `README.md`（GitHub 預設首頁產品介紹）
2. `docs/TANK5_CYBERPUNK_UI_SPEC.md`（手機端完整功能與 UI 規格）
3. `docs/WORKLOG/2026-12-20-android-only-cyberpunk-forge.md`（最近階段工作紀錄）
4. `docs/CHATGPT_HANDOVER.md`（唯一交接歷史與本段最新提示詞）

**GitHub**
- Repository：`https://github.com/UUPIECENO/tank5-native-optimizer`
- TANK5 開發分支：`tank5/9400e-g720mc12-foundation`
- 每次開始先查最新 HEAD，不要假設歷史 SHA 仍是最新。
- 直接用 GitHub 讀寫程式碼和文件，不要要求使用者重傳大型 ZIP 或手動修改原始碼。

**產品定位**
- 只做 Android 手機端。
- 裝置：8849 TANK 5。
- SoC：MediaTek Dimensity 9400e／MT6989T-e／MT6989T。
- GPU：Immortalis-G720；MC12 必須由 renderer／driver 明確證明。
- Package：`dev.nxnative.android.tank5`。
- 以 Valhall Native／Peanuts Native 原生 Android Prepare engine 為核心，保留完整原生引擎與既有功能。

**UI 規格**
- 賽博龐克 Cyberpunk Forge：午夜藍黑、電光青、紫光、琥珀提醒、珊瑚紅危險狀態。
- GitHub 首頁已加入 SVG 產品主視覺與繁體中文產品介紹。
- App 真正介面必須同步落地，不是只做宣傳圖。
- 完整目標頁面：Home Command Deck、Game Library、TANK5 Control Center、Vulkan Lab、Driver Safety Center、Per-game Tuning、Performance Telemetry、Recovery Desk、Update Center。
- 使用繁體中文與白話說明；每個頁面讓使用者知道「現在狀態、代表什麼、下一步」。
- UI 必須圖文並茂、觸控友善、可讀性高，支援小螢幕、橫向與控制器。
- 沒有真實數據就顯示尚未收集，不能造假 FPS、GPU 溫度、MC12 或相容率。

**安全規則**
- System Vulkan 是 TANK5 預設。
- MaliSX2 只能手動測試。
- PanVK 是 experimental，不能自動啟用。
- 手動設定永遠優先於 AutoTune。
- 電池溫度／Android thermal status 不是 GPU die 溫度。
- 不把 G720 MC7／MC8 數據當 MC12 實測。
- 不包含遊戲本體、BIOS、firmware 或 keys；使用者自行提供合法取得的遊戲資料。
- 雲端 CI 成功不代表真機遊戲通過。

**立即任務**
1. 查最新 branch HEAD 與 Actions workflow。
2. 查核 full-native run `50591993983`；它曾在 Prepare engine 成功後進入 Gradle APK build，但結果尚未查明。
3. 若成功，下載最新 full-native artifact，核對 APK package/version/signature/hash/16 KB alignment/Prepare assets；若失敗，檢查 logs，修復並重跑。
4. 繼續製作 Android 首頁、首次啟動引導、Vulkan 結果卡片與 zh-TW 核心流程。
5. 完成後建立新的完整原生 APK；再安排 TANK5 實機測試。
6. 每一階段必須 commit GitHub、更新產品頁、UI 規格、交接文件及 WORKLOG，並在回覆末尾給出下一新聊天可直接複製的完整提示詞。

不要詢問已經確定的產品範圍；自行做安全、可回復、可驗證的決策並直接完成。


---

# G. 最新交接覆蓋規則（2026-12-20）— XCI／NSP 掌上主機、搖桿不遮擋、多語言與懶人流程

> **本節是目前最新權威交接，優先於本文件較早的歷史段落和舊提示詞。** 專案仍只做 Android 手機端，不得切回 Windows／PC／桌面版。

## G1. 使用者最新確認的產品目標

使用者要求本工具真正成為 **8849 TANK 5 上可以在手機端匯入 XCI／NSP、處理遊戲並遊玩，並具有直覺介面與控制器整合的 Android 掌上主機平台**。以下需求已列入產品規格：

1. 使用者在手機選擇自己合法取得的 XCI／NSP（以及程式支援的 NSZ／XCZ）遊戲備份。
2. App 自動檢查檔案、所需 keys、儲存空間、遊戲版本、更新與 DLC。
3. 手機端原生匯入器自動選擇直接讀取或建立 `.nup`，接著執行 Prepare。
4. Prepare 完成後一鍵啟動遊戲、保存狀態並顯示診斷。
5. 接上實體搖桿時虛擬按鍵應自動隱藏，不應遮住遊戲畫面。
6. 支援多國語言；繁體中文與英文優先。
7. 新手不必懂 Vulkan、NCA、RomFS、ExeFS、shader 或 Title ID，只要依照「現在狀態 → 代表什麼 → 下一步」完成操作。
8. 採本機優先的 GPT 式智慧診斷：讀取目前狀態、分類問題、白話解釋、提供安全建議、使用者同意後才執行、保留處理結果。不要強制付費 AI API，也不得默默上傳遊戲檔、金鑰或存檔。

這些是產品目標，不得把尚未開發或尚未在 TANK5 真機驗證的功能寫成已完成。

## G2. 原始碼已確認的 XCI／NSP 能力

本分支原始碼已有下列路徑，不是從零開始：

- `android/app/src/main/java/dev/peanuts/importer/Native.java`：原生介面文件記載 NSP／XCI／NSZ／XCZ → `.nup`，使用者自行提供 keys。
- `android/app/src/main/java/dev/peanuts/build/Importer.java`：將 native importer 串接 Android Build／Prepare。
- `android/app/src/main/java/dev/peanuts/pack/FirstImport.java`：NSP／XCI Build 可產生遊戲 `.nup`。
- `android/app/src/main/java/dev/peanuts/build/NspDirect.java`：未壓縮 NSP／XCI direct read／launch 路徑；壓縮 NSZ／XCZ 或 NCZ content 依格式走適當轉換流程。
- `android/app/src/main/java/dev/nxnative/android/GameActivity.java`：direct NSP／XCI 啟動時會檢查使用者自己的 `prod.keys`。

產品對外說法：原生程式已經有 XCI／NSP 等匯入、direct path 和手機 Prepare 能力；但尚未完成 TANK5 實體手機的完整逐款遊戲測試。不得承諾所有遊戲可玩。啟動、畫面、音訊、輸入、存檔、穩定性必須分開驗收。

安全限制：不捆綁或散佈遊戲備份、prod.keys、firmware、BIOS，也不提供未授權下載來源。使用者必須自行合法取得檔案與 keys。

## G3. 本階段已提交的實體控制器修正

既有程式已包含 Android InputManager／InputDevice 偵測、實體按鍵與搖桿軸輸入、TouchControls Overlay、TouchPage 編輯器、Auto／On／Off，以及每款遊戲控制配置。

原本 Auto 模式是在實體控制器第一次按鍵或移動搖桿時才隱藏觸控按鍵；本階段將它提前到控制器成功被分配給遊戲玩家時立即隱藏。

本階段 code commits：
- `48ecf05e2a13739957c8042bee57522f7ef3dac1` — `AutoHide.java`：語意改為 `padConnected()`。
- `1cfa9587995c6aa6e38c38c73b6847e3b4fd0b23` — `TouchControls.java`：切換至 controller assigned 狀態即隱藏。
- `8b2adfe92e50b235e6fc9dcdbac476811ee679ea` — `GameActivity.java`：`padConnected` 加入玩家時即呼叫 `controls.setGamepad(true)`。
- `bca577d2eeceb753e694a479e9664cf83875126c` — `AutoHideJvmTest.java`：相應測試改用 `padConnected()`。

最後一支控制器移除後，既有路徑會呼叫 `controls.setGamepad(false)`，讓 Auto 恢復觸控按鍵。Auto／On／Off 仍保留；使用者明確要求觸控與實體搖桿並用的特殊模式也要保留。

**尚未完成：** 本次修改後的新 APK CI 正在進行；USB-C／Bluetooth 實體 TANK5 測試未做。未取得真機證據前不要說已在 TANK5 成功。

## G4. App 多國語言現況

- Android 資源有英文底稿 `values/strings.xml`。
- 有部分西班牙文 `values-es/strings.xml`。
- 尚未有完整 zh-TW App UI 資源；仍有很多 Java hard-coded English strings。
- `GameLanguage.java` 是 Switch 遊戲內的語言選擇，不是 App UI 翻譯。

下一階段先完整 zh-TW／en，再擴充 ja／ko／zh-CN／es／fr／de／pt-BR。App 語言和遊戲內語言必須分開，支援系統語言自動選擇與 App 手動鎖定；缺翻譯時回退英文。要檢查首頁、遊戲庫、匯入、Prepare、錯誤、控制器、診斷、救援、更新及 TalkBack 文案，不能只翻譯設定頁。

## G5. GPT 式懶人流程目標

### 新手路徑
`辨識 TANK5 → 選擇合法遊戲備份 → 檢查檔案／keys／空間 → 自動選擇 direct 或 .nup → 一鍵 Prepare → 開始遊戲 → 監測 → 必要時救援`

使用者畫面先顯示：
- 現在狀態。
- 這代表什麼。
- 唯一最建議的下一步。
- 真實的 Prepare 階段、進度、取消、重試。
- 失敗時保留原始遊戲檔與存檔，提供安全操作。

### 智慧診斷
本機優先，採已知錯誤分類／log parser／裝置狀態與相容性資料；GPT／AI 文字解釋未來可選用，但不是必要依賴。任何 driver、檔案刪除、shader 清理、存檔還原或設定變更，都必須先說明影響並取得使用者確認。沒有量測就顯示「尚未收集」，不做假 FPS／GPU 溫度／相容率。

## G6. 本階段 GitHub 發布紀錄

- `747b080cc96dcaaf90481a75eedd9b571583ef1f` — 新增 `assets/tank5-console-experience.svg`，說明 XCI／NSP 到遊戲、控制器 Auto Hide、多語言及懶人流程。
- `c50ec7e101bee9ad4195edbd7989f4daf308ac92` — 更新 `docs/TANK5_CYBERPUNK_UI_SPEC.md`，加入第 10 節完整功能與驗收規格。
- `da8ad95b55d4e9b014a696c639b0bbd46a04c41d` — 更新 TANK5 開發分支 README，含功能現況總表與圖片。
- `14e6c9758814a75c06b4966e343fe25b54c98a00` — 更新預設 main README 首頁，使專案首頁看得到這個產品方向與進度。
- `8c8c3e2d2a568d2e90aa478d6cafc29d0a25c6bb` — 建立本階段 worklog。

重要頁面：
- 專案首頁：`https://github.com/UUPIECENO/tank5-native-optimizer`
- TANK5 branch：`https://github.com/UUPIECENO/tank5-native-optimizer/tree/tank5/9400e-g720mc12-foundation`
- 產品圖：`https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/assets/tank5-console-experience.svg`
- 詳細規格：`https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/TANK5_CYBERPUNK_UI_SPEC.md`
- Worklog：`https://github.com/UUPIECENO/tank5-native-optimizer/blob/tank5/9400e-g720mc12-foundation/docs/WORKLOG/2026-12-20-console-experience-xci-controls-localization.md`

## G7. Actions 建置狀態

- 修改前最近一次完整 APK CI run #17：`50591993983`，head `a7fe6a271af411e810de6e61d5397b3eb4bc8a8f)，完整 native Prepare、APK build、verify engine、artifact upload 都成功。
- Artifact ID：`17352770412`。
- Artifact ZIP digest：`4dd657c8ef13c72c29402b72c1d5bebdbdd41693782baef031c8d51f0d11442e`；此為 ZIP digest，不是 APK 本身 SHA-256。
- Run #17 在此次 controller connection code patch 前，不含該修改。
- 本次修改後新的完整 native run #21：`50593002252`，URL `https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593002252`，head SHA `bca577d2eeceb753e694a479e9664cf83875126c`。本次查核時 status 為 `in_progress`，Job `156110832441` 已通過 setup、checkout、工具安裝和硬體識別，正執行 real Android Prepare engine；Gradle APK build、engine verification、artifact upload 尚未完成。
- 不要把 run #17 舊 artifact 當作已包含 controller patch 的最新版。
- 新規格與首頁文件提交後分支 HEAD 為 `8c8c3e2d2a568d2e90aa478d6cafc29d0a25c6bb`；run #21 的 source head 是 code patch commit，文件提交不代表新 APK 包含後續無關文字資產。

## G8. 下一階段明確任務

1. 查詢目前工作分支 HEAD、run #21 最新狀態、jobs／logs／artifact。若成功，下載並核對 APK package、version、signature、zipalign、16 KB ELF LOAD alignment、native Prepare assets 及 APK SHA-256；若失敗，查看 logs 修正並重跑。
2. 新 APK 必須包含目前 controller AutoHide code；不能只用 run #17。
3. 完成 TANK5 首頁／首次啟動 wizard：裝置確認 → Vulkan Readiness → 加入合法遊戲 → 檢查 keys／空間／格式 → Prepare → Play。
4. 完成完整 zh-TW／en UI 字串抽離，不要只是把 README 翻成中文。
5. 在真實 TANK5 上先測一個合法 XCI／NSP，再測 USB-C／Bluetooth 搖桿隱藏和斷線恢復、觸控、畫面、音訊、存檔、熱狀態與至少 10 分鐘遊戲。
6. 每一階段更新 main README、開發分支 README、UI spec、worklog、此 handover 與完整下一聊天提示詞。

## G9. 下一聊天可直接貼上的完整接手提示詞（目前最新）

你現在接手 **TANK5 Native Optimizer — 8849 TANK 5 Android-only 掌上主機產品**。先讀最新 GitHub 檔案，再立即查 branch HEAD 和 GitHub Actions，不要要求使用者重複說明或重新上傳大型 ZIP。

### Repository 與範圍
- Repository：`https://github.com/UUPIECENO/tank5-native-optimizer`
- 唯一工作分支：`tank5/9400e-g720mc12-foundation`
- 唯一產品：Android 手機 App，目標 8849 TANK 5／Dimensity 9400e／Immortalis-G720。
- 禁止開發 Windows／PC／桌面版、Switch Native Studio 或跨平台版本。
- Package：`dev.nxnative.android.tank5`。
- 核心為 Valhall Native／Peanuts Native Android 原生遊戲執行、遊戲匯入和 Prepare engine。

### 使用者要的成品
做出真正可以在 TANK5 手機上選取自己合法取得的 XCI／NSP（以及程式支援的 NSZ／XCZ）、檢查資料與使用者自己的 keys、手機端匯入與 Prepare、遊戲管理與啟動的工具。原始碼已有 native importer、`.nup` 與未壓縮 NSP／XCI direct path；不要把原始碼路徑等同所有遊戲已可玩，必須逐款真機驗證。App 不捆綁遊戲、keys、firmware 或 BIOS。

### 控制器
- 原始程式已有 USB／Bluetooth Android InputDevice、實體按鍵／搖桿軸、虛擬 TouchControls、TouchPage、版面編輯和 Auto／On／Off。
- 最新功能修改：
  - `48ecf05e2a13739957c8042bee57522f7ef3dac1`
  - `1cfa9587995c6aa6e38c38c73b6847e3b4fd0b23`
  - `8b2adfe92e50b235e6fc9dcdbac476811ee679ea`
  - `bca577d2eeceb753e694a479e9664cf83875126c`
- 需求：實體控制器接入並成功分配玩家後即隱藏虛擬按鍵；最後一支 controller 離線後 Auto 恢復。使用者可選 Auto／On／Off，明確的觸控並用模式要保留。
- run #21 `50593002252` 是本次 controller patch 的 full-native workflow；先查結果。run #17 `50591993983` 成功但不含 patch。

### 多國語言
- 目前英文底稿、部分西班牙文，完整 App zh-TW 未完成。
- `GameLanguage.java` 是遊戲內語言，不是 App UI locale。
- 先完整繁體中文／英文，再日文、韓文、簡體中文、西班牙文、法文、德文、巴西葡萄牙文。
- App locale 與遊戲內語言獨立；支援跟隨 Android 系統語言及手動選擇。

### 懶人模式與 GPT 式診斷
- 操作：辨識 TANK5 → 選擇遊戲檔 → 檢查檔案、keys、儲存空間、版本和 DLC → 自動選擇 direct 或 `.nup` → 一鍵 Prepare → Play → 診斷與救援。
- 用「現在狀態／代表什麼／下一步」取代新手需要研究技術名詞。
- Prepare 要顯示真實階段、進度、取消、重試；失敗保留原始遊戲資料。
- 智慧診斷本機優先，分類錯誤、白話解釋、提供安全步驟，使用者同意才操作；無需強制付費 API。
- 不擅自換 driver、刪檔、刪存檔或上傳使用者敏感資料。

### 設計與證據標準
- Cyberpunk Forge：午夜藍黑、電光青、紫光、琥珀、珊瑚危險色；繁體中文可讀，不只做宣傳圖。
- 首頁／分支 README 已有掌上主機體驗圖：`assets/tank5-console-experience.svg`。
- 詳細規格在 `docs/TANK5_CYBERPUNK_UI_SPEC.md` 第 10 節。
- 本階段 worklog：`docs/WORKLOG/2026-12-20-console-experience-xci-controls-localization.md`。
- 每個有意義階段必須更新首頁、開發 README、UI spec、worklog、handover 和下一聊天提示詞。
- 不捏造 FPS、GPU 溫度、MC12、相容率、CI 或真機成功。雲端 CI success 不代表 TANK5 真機可玩。
- System Vulkan 預設；MaliSX2 手動測試；PanVK 不自動啟用。

### 立即開始
1. 查最新分支 HEAD 與 full-native Actions run #21 狀態。
2. build 成功後取得 run #21 artifact，核對 package/version/signature/zipalign/16 KB ELF/native Prepare/hash；失敗抓 job logs、修復並重跑。
3. 繼續首次啟動與加入遊戲 Wizard，做成真實 Android UI。
4. 完成 zh-TW／en 全 App UI。
5. TANK5 真機測合法 XCI／NSP 及 USB-C／Bluetooth controller；逐項記錄畫面、音訊、觸控、存檔、熱狀態與長時間穩定性。
6. 所有工作直接透過 GitHub 讀寫程式與文件，不要求使用者重複描述或手動修改程式。

請直接延續並完成可安全、可驗證的工作，不要再詢問已知產品範圍。


## G10. 最新狀態補充（2026-12-20，晚於 G7 的重新查核）

- 開發分支 HEAD 在本次交接補充前查到：`3ba38dde10e3a3fd2f14f5c40a40b5f0b08d6114`。此 HEAD 包含最新 branch README CI 狀態說明。
- 分支 README 最後一次更新：`3ba38dde10e3a3fd2f14f5c40a40b5f0b08d6114`。
- 本階段 worklog 最後一次更新：`a551e332b360324580082df5e17b48ccd450e833`。
- 預設 main README 圖文補充：`e37b8dbba6cd9d982f707421fd9fd893eb7ecca5`，已內嵌掌上主機流程 SVG，不只是文字連結。
- Run #21 `50593002252` 最新查核進度已前進：
  - hardware identity validation：success
  - real Android Prepare engine build：success
  - full TANK5 Gradle APK build：in_progress
  - verify APK contains real Prepare engine：pending
  - upload full native APK：pending
  - 尚無 artifact，尚不能提供新版 APK。
- 本文件最後更新會產生新的 Git commit；後續新聊天務必再讀 branch HEAD，不要沿用上述舊 HEAD。

本階段的重點仍是：XCI／NSP 原生路徑已存在；控制器連線立即隱藏程式已修改；完整 App zh-TW 與 TANK5 真機測試尚未完成。

---

# H. 最新交接覆蓋規則（2026-12-20）：run #21 成功與 APK 已取得

> 本節優先於本文件之前的所有舊狀態。之前 G7–G10 對 run #21 的「進行中／尚無 artifact」已過時，請以本節為準。

## H1. 最新已知 GitHub 狀態

- 開發分支：`tank5/9400e-g720mc12-foundation`。
- 本次更新開始前 handover HEAD：`f2e2630502bb2f86a83b823b006bddb2aa76cf68`；本節及文件更新會再產生新 commits，下一個聊天必須重新查 HEAD。
- 預設 main 首頁已同步最新控制器修改版 APK CI 成功狀態（main README commit：`8d4473c3174e98f0323142da5d7a2ca0f5315d9f`）。
- 分支 README、UI spec、worklog 及本 handover 已依序更新，記錄 run #21 成功、artifact、APK SHA-256 和真機測試限制。

## H2. run #21 完整成功（不是進行中）

- Workflow：`TANK 5 Native APK (full Prepare engine)`。
- Run ID：`50593002252`；run number：21；結論：`success`。
- Source HEAD：`bca577d2eeceb753e694a479e9664cf83875126c`（包含 controller AutoHide code patch）。
- Job ID：`156110832441`；13 個主要 build／verify／upload steps 均成功。
- Artifact ID：`17352433479`；名稱：`TANK5-Native-Optimizer-Full-APK`；Artifact ZIP digest：`783067b2243d595554b1515d9e9332e95f2c1b519c068d58e7df1eef6549e98a`。
- Artifact URL：`https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593002252`。

## H3. APK 已下載及獨立核對

- APK 檔名：`nxnative-debug.apk`。
- 大小：142,077,466 bytes（約 136 MiB）。
- Package：`dev.nxnative.android.tank5`；versionName：`0.1.2`；ABI：`arm64-v8a`。
- APK SHA-256：`728afb3cf98462d871ae63d82d69588f4297029d29d38bf22cc6fa95e0135733`。
- 16 個 ARM64 shared libraries 均存在；所有 ELF PT_LOAD segments 均為 `0x4000`（16 KB）。
- 原生 Prepare engine 資產存在：`libpython3.14.so`、`libnxpack.so`、`libdmsh_xlate.so`、`libSPIRV-Tools-shared.so`、`assets/pack/python.zip`、`assets/pack/tools.zip`、`assets/pack/version.txt`。
- GitHub CI log 證明 `zipalign -c -P 16` 成功、APK v2 signature verified、package/version 正確。
- 這是 debug-signed CI APK，不是正式 GitHub Release。

## H4. 重要未完成項目

- 尚未在使用者實體 8849 TANK 5 安裝及測試。
- 尚未確認任何一款 XCI／NSP 遊戲已完整可玩。
- 尚未完成 USB-C／Bluetooth 控制器在 TANK5 真機接入、玩家分配、隱藏 Overlay、斷線恢復驗收。
- App 完整 zh-TW／en 多語言尚未完成；現有英文底稿與部分西班牙文不能宣稱完整多語言。
- 新手加入遊戲 Wizard、Prepare 狀態卡與本機 GPT 式診斷仍待開發。

## H5. 下一階段任務順序

1. 把 run #21 APK 提供給使用者安裝；若遇簽章衝突，先取得錯誤畫面，不要要求清除資料或直接卸載。
2. 在 TANK5 上測 USB-C／Bluetooth 控制器及 Auto／On／Off，驗證最後一支控制器斷線後恢復觸控。
3. 用使用者合法取得的遊戲檔測試 XCI／NSP：檔案檢查、keys、空間、direct／.nup、Prepare、啟動、畫面、音訊、輸入、存檔及至少 10 分鐘穩定性。
4. 直接讀取 MainActivity 的 Home／Add game 現有流程，在不破壞原生 launcher 的前提下製作新手 Wizard 和真實進度卡片。
5. 開始完整 zh-TW／en 字串抽離及 App locale 設定；App 語言與遊戲內語言分離。
6. 每個階段更新 main README、分支 README、UI spec、worklog、handover 和下一聊天完整提示詞。

## H6. 下一個新聊天可直接貼上的完整提示詞

你現在接手 **TANK5 Native Optimizer — 8849 TANK 5 Android-only 掌上主機產品**。先讀取 GitHub 最新 branch HEAD 和以下文件，不要要求使用者重複描述或上傳大型 ZIP：

- Repository：`https://github.com/UUPIECENO/tank5-native-optimizer`
- 唯一開發分支：`tank5/9400e-g720mc12-foundation`
- README：`README.md`
- UI 規格：`docs/TANK5_CYBERPUNK_UI_SPEC.md`
- Worklog：`docs/WORKLOG/2026-12-20-console-experience-xci-controls-localization.md`
- Handover：`docs/CHATGPT_HANDOVER.md`

**產品範圍固定**
- 只做 Android 手機端，目標 8849 TANK 5／Dimensity 9400e／Immortalis-G720；禁止 Windows／PC／桌面版。
- Package：`dev.nxnative.android.tank5`。
- 保留 Valhall Native／Peanuts Native 原生引擎、匯入、Prepare、遊戲執行與現有功能。
- 產品目標是手機匯入使用者合法取得的 XCI／NSP（原始碼另有 NSZ／XCZ 路徑）、檢查 keys／空間／版本、direct 或 .nup、Prepare、遊戲庫及啟動；不得提供遊戲、keys、firmware 或 BIOS。

**控制器修改版 APK 已成功建置**
- Run #21：`50593002252`，結論 success。
- Source commit：`bca577d2eeceb753e694a479e9664cf83875126c`。
- Artifact ID：`17352433479`。
- Package/version：`dev.nxnative.android.tank5`／`0.1.2`。
- APK SHA-256：`728afb3cf98462d871ae63d82d69588f4297029d29d38bf22cc6fa95e0135733`。
- 16 個 ARM64 native libs 的 ELF PT_LOAD 均為 16 KB；Prepare assets、zipalign、APK v2 signature、package/version 驗證成功。
- 這是 debug APK；沒有 TANK5 真機安裝／遊戲／控制器測試證據。

**使用者體驗要求**
- Cyberpunk Forge：午夜藍黑、電光青、紫光、琥珀、珊瑚紅；真實 App UI，不只宣傳圖。
- XCI／NSP 新手流程：選檔 → 檢查檔案／keys／空間 → 自動選 direct 或 .nup → Prepare → Play。
- 控制器接入並分配玩家後立即隱藏虛擬按鍵；最後一支控制器離線後 Auto 恢復；保留 Auto／On／Off 及同時觸控模式。
- 完整 zh-TW／en 優先，再擴展 ja／ko／zh-CN／es／fr／de／pt-BR。App UI 語言與遊戲內語言分開。
- 新手只看「目前狀態／代表什麼／下一步」；提供真實進度、取消、重試與安全救援。
- GPT 式診斷先本機分類與白話說明，不強制付費 API、不自動上傳遊戲檔／keys／存檔，也不擅自執行高風險修復。

**立即工作**
1. 重新查最新 branch HEAD 與 run #21 artifact，不要依賴舊 SHA。
2. 安排使用者在 TANK5 安裝此 debug APK；若簽章不相容先取得錯誤截圖，保護資料。
3. 真機測 XCI／NSP、Prepare、遊戲啟動、畫面、音訊、存檔及 USB-C／Bluetooth controller。
4. 讀 MainActivity 現有 Home／Add game 流程，實作真正的新手加入遊戲 Wizard 和進度卡，不要重寫 launcher 或假造功能。
5. 完成 zh-TW／en App UI 字串抽離與 locale 設定。
6. 每階段更新首頁、分支 README、UI spec、worklog、handover，記錄 commit、CI、測試證據與完整下一聊天提示詞。

**安全與證據規則**
- System Vulkan 預設；MaliSX2 手動測試；PanVK 不自動啟用。
- 不虛構 MC12、FPS、GPU 溫度、相容率或真機成功。
- 雲端 CI 成功不代表遊戲已在 TANK5 可玩。
- 使用繁體中文，直接工作，不詢問已知產品範圍；使用者不是程式設計師，盡量透過 GitHub 完成。


## H7. XCI 單檔匯入 UI 缺口（2026-12-20，最新檢查）

經檢查 MainActivity.java、Nup.java、PickedNup.java、GameCopy.java、NspDirect.java 與 dev.peanuts.importer.Native：

- Native JNI API 註解列出 NSP／XCI／NSZ／XCZ → .nup，並提供 probe、writeNup、extractExefs。
- NspDirect 描述的是 direct NSP／XCI dump folder，依賴 nsp-direct.tsv manifest。
- 目前 MainActivity.addGame() 的 UI 選項仍是資料夾、.nup 或 NSP Box .nsp；Nup.extOf() 僅辨識 .nup／.nsp。
- 所以 **原生層具備 XCI 能力，但單一 XCI 檔案從首頁選取到匯入完成的使用者流程尚未完成**。此項必須列為 P2 高優先，不得宣稱已可直接使用。

### H7.1 XCI Wizard 實作要求

1. Android SAF 選取單一 XCI；不強迫使用者開啟 All files access。
2. 顯示檔案大小、可讀性、來源與可用儲存空間；先檢查再開始。
3. 檢查使用者自己的 keys；不包含、不下載、不散佈 keys。
4. 選擇原生 .nup 建置或 direct extraction，清楚說明對儲存空間與啟動方式的影響。
5. 進度必須來自真實 native callback；支援取消、重試、失敗說明及 .part 暫存清理。
6. 不刪除或改寫原始 XCI；取消或失敗保留來源檔。
7. 成功後加入遊戲庫，並明確顯示尚需 Prepare／真機相容性測試的狀態。

### H7.2 最新下一步

先讀 docs/TANK5_CYBERPUNK_UI_SPEC.md 第 12 節，分析原生 importer 的實際呼叫鏈與 keys 設定來源，再實作 XCI SAF 流程；不要只修改檔案選擇器的副檔名就宣稱完成。同步完成 zh-TW 新手文案、容量檢查、取消／重試與回復安全性測試。


## H8. 最新新聊天完整接手提示詞（2026-12-20；優先於 H6 舊提示）

你現在接手 **TANK5 Native Optimizer — 8849 TANK 5 Android-only 掌上主機產品**。請直接延續 GitHub 現有程式碼與文件，不要要求使用者重新描述或上傳 208 MB ZIP。

### 專案位置與範圍
- Repository：https://github.com/UUPIECENO/tank5-native-optimizer
- 唯一開發分支：tank5/9400e-g720mc12-foundation
- 只做 Android 手機 App；禁止 Windows／PC／桌面版與跨平台工作台。
- 裝置：8849 TANK 5／MediaTek Dimensity 9400e／Immortalis-G720；MC12 需 renderer／driver 明確證據。
- Package：dev.nxnative.android.tank5。
- 核心：Valhall Native／Peanuts Native 原生 Android 遊戲執行、匯入與 Prepare engine。
- 先重新查最新 branch HEAD；本提示詞的 SHA 是歷史紀錄，不可當成最新 HEAD。

### 必读文件
1. README.md（main 專案首頁）
2. docs/TANK5_CYBERPUNK_UI_SPEC.md（尤其第 10、11、12 節）
3. docs/WORKLOG/2026-12-20-console-experience-xci-controls-localization.md
4. docs/CHATGPT_HANDOVER.md（尤其 H 節；H8 是最新提示）

### 最新成功 APK 證據
- GitHub Actions run #21：50593002252，完整成功。
- Source commit：bca577d2eeceb753e694a479e9664cf83875126c（包含控制器 AutoHide patch）。
- Artifact ID：17352433479。
- Package/version：dev.nxnative.android.tank5／0.1.2。
- APK SHA-256：728afb3cf98462d871ae63d82d69588f4297029d29d38bf22cc6fa95e0135733。
- 16 個 ARM64 native libraries 全部 PT_LOAD 16 KB alignment；Prepare assets、zipalign、APK v2 signature、package/version 檢查成功。
- 這是 debug APK，不是正式 Release；未完成 TANK5 真機安裝、遊戲或控制器驗收。

### 產品功能與目前真實狀態
- 原生 JNI importer API 註解列出 NSP／XCI／NSZ／XCZ → .nup，並提供 probe／writeNup／extractExefs。
- 未壓縮 NSP／XCI 有 direct dump-folder／nsp-direct.tsv 路徑。
- **重要缺口：** MainActivity.addGame() 的現有首頁選項仍是資料夾、.nup 或 NSP Box .nsp；Nup.extOf() 只辨識 .nup／.nsp。底層有 XCI 能力不代表單一 XCI 檔案可從首頁完成匯入。請先解決這個 P2 高優先缺口。
- XCI Wizard 必須做 SAF 單檔選擇、檔案大小／可讀性／來源、keys 檢查、可用空間檢查、原生 .nup 或 direct extraction、真實進度、取消／重試、暫存清理及原始檔保護。不可只加副檔名就宣稱完成。
- NSP／NUP／資料夾現有路徑也要逐款真機驗證；任何遊戲不能預設宣稱可玩。
- 使用者自備合法遊戲資料與 keys；App 不捆綁、不下載、不散佈遊戲、keys、firmware 或 BIOS。

### 控制器
- 已有 USB／Bluetooth Android InputDevice、實體按鍵／軸、虛擬 TouchControls、TouchPage、每款遊戲版面及 Auto／On／Off。
- 控制器分配玩家後立即 Auto 隱藏修改已包含在 run #21 APK；最後一支斷線恢復既有流程保留。
- 尚未在 TANK5 真機驗證 USB-C／Bluetooth、Auto／On／Off、觸控並用、斷線恢復及橫向畫面。

### 多語言與懶人模式
- 目前英文底稿與部分西班牙文；完整 App zh-TW／en 尚未完成。
- GameLanguage 是 Switch 遊戲內語言，不是 App UI 語言。
- 先完整 zh-TW／en，再擴展 ja／ko／zh-CN／es／fr／de／pt-BR；App 語言與遊戲內語言分開。
- 首頁採「目前狀態／代表什麼／下一步」；Prepare 顯示真實階段、進度、取消、重試及白話錯誤說明。
- GPT 式診斷本機優先，無需強制付費 API；不默默上傳遊戲檔／keys／存檔，不擅自執行換 driver、刪檔或清除存檔等高風險動作。

### 視覺與安全
- Cyberpunk Forge：午夜藍黑、電光青、紫光、琥珀提醒、珊瑚紅危險狀態；真實 App UI，不只宣傳圖。
- System Vulkan 預設；MaliSX2 手動測試；PanVK 不自動啟用。
- 不虛構 MC12、FPS、GPU 溫度、相容率或真機成功。電池溫度不是 GPU die 溫度。
- 手動設定優先於 AutoTune；所有危險操作要先說明並取得使用者確認。

### 立即開發順序
1. 查最新 branch HEAD、run #21 artifact 與現有程式碼，確認文件狀態。
2. 深入追蹤 Native.probe／writeNup／extractExefs、keys 設定來源、NspDirect manifest 與 Game／Pack 加入路徑。
3. 設計並實作單一 XCI SAF Wizard；支援檢查、容量預估、原生處理、進度、取消、重試、暫存回收與保留原檔。
4. 補齊 XCI UI JVM tests／可測試邏輯，再跑完整 full-native APK CI。
5. 接著完成 zh-TW／en 核心 UI 字串與首頁新手流程。
6. 提供 run #21 APK 給使用者安裝；若簽章錯誤先取得畫面，不可要求直接清資料或解除安裝。
7. 真機逐項驗證 XCI／NSP、Prepare、畫面、音訊、控制器、存檔及至少 10 分鐘穩定性。
8. 每一個有意義階段更新 main README、開發分支 README、UI spec、worklog、handover 與完整下一聊天提示詞。

使用繁體中文，使用者不是程式設計師；能透過 GitHub 完成的工作直接完成，不要詢問已知產品範圍，不要捏造測試結果。


---

# H9. 最新交接（2026-12-20）— zh-TW 新手入口與 XCI 匯入缺口

> 本節為最新權威接手資訊。保留前面章節作歷史，不可用較舊提示覆蓋本節。

## 最新程式提交
- I18n.java：2519b587590cfbd532774355427dc2a60540003b。
- MainActivity.java：1a31dcf04648fe9c4e2574aaac2420df4d3ebe5d。
- 已為首頁空遊戲卡、加入遊戲類型選擇加入第一批繁體中文：資料夾、.nup／.nsp、All files access 權限說明與步驟標籤。
- 原生檔案選擇器、GameCopy、PickedNup、gamePicked、Prepare 流程未重寫；這不是完整 zh-TW 翻譯。

## 最新 CI
- Full native APK run #23：50593888676。
- URL：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593888676
- Source commit：1a31dcf04648fe9c4e2574aaac2420df4d3ebe5d。
- 已 rerun cancelled run #22 job。最近查核狀態：in_progress；TANK5 hardware identity validation 已成功，正在建置真正 Android Prepare engine；Gradle APK、封裝驗證、Artifact upload 尚未完成。
- 沒有這次 zh-TW 程式修改的 APK Artifact；不得提供 run #21 APK 冒充新版本。
- Hardware validation run #61 曾被取消，尚未完成該次獨立 workflow。

## XCI／NSP 能力的精確狀態（重要）

### 原生底層已有
- dev.peanuts.importer.Native 的 JNI API 有 probe、writeNup、extractExefs，註解列出 NSP／XCI／NSZ／XCZ → .nup。
- LibraryScanner 的根資料夾掃描支援 .nsp／.xci／.nsz／.xcz／.nup，使用 importer probe 讀出 title ID、app ID、kind、version、name。
- GameSheet／Build pipeline 已有 raw NSP／XCI direct build 或先匯入 .nup 的路徑；未壓縮檔案可檢查 direct path，壓縮內容須走 import。
- NspDirect.canDirect 會檢查壓縮格式／.ncz 內容與 manifest 不允許的路徑字元。

### 手機首頁操作缺口
- MainActivity 的 Add game 現有入口主要是資料夾、.nup 或 NSP Box 的 .nsp；單一 .xci SAF 選檔與匯入流程尚未接上。
- MainActivity 的 .nsp picker 走 Nup／Nsp reader，這個路徑主要讀 NSP Box 產生的 plaintext NSP；不要宣稱任意加密 NSP 都能從此入口直接匯入。
- 因此「原生 JNI 有 XCI 能力」不等於「使用者目前能從首頁選一個 XCI 就完成匯入並遊玩」。
- 這是下一個 P2 的高優先缺口，README 已明確揭露。

## 下一階段：真正完成 XCI 單檔匯入
1. 追蹤 LibraryScanner、Library、GamePagePort、GameSheet、BuildPipeline、NspDirect、Native.probe／writeNup／extractExefs 的端到端呼叫關係。
2. 新增首頁 Add game 的 XCI 選檔入口，使用 Android SAF；先確認本機檔案是否能 random-access。不要把 cloud provider pipe 當成可隨機讀取檔案。
3. 檢查 prod.keys 是否存在及可讀；以 Native.probe 取得標題、版本與 base/update/DLC 分類；不在 UI thread 讀取大型檔案。
4. 顯示容量預估、direct／.nup 建議、原始檔保留方式；不默默複製大型 XCI。
5. 需要 staging copy 時，顯示真實進度、取消、剩餘空間、重試；中斷只清理本 App 自己的暫存，不動原始檔。
6. 將掃描結果接入既有 Game／GamePage／GameSheet，不能只加副檔名而留下空白卡或不可 Build 的卡。
7. 為檔案辨識、title ID、keys 缺失、空間不足、取消／重試加入可測試的純 Java 邏輯與 JVM tests。
8. 執行完整 native APK CI，驗證 16 KB alignment、signature、Prepare assets；再真機測試合法 XCI。

## 其他產品要求
- 只開發 8849 TANK 5 Android App，不開發 Windows／PC。
- TANK5 Dimensity 9400e／Immortalis-G720；MC12 只有 driver 明確回報才可確認。
- controller AutoHide patch 已在 run #21 APK 成功建置，但尚未真機驗收。
- zh-TW 第一批程式修改已提交；全 App zh-TW／en、日韓等語言及手動 locale 選擇尚未完成。
- 使用者要求 Cyberpunk Forge 真實可操作 UI、懶人流程、多國語言、實體搖桿接入自動隱藏觸控鍵。
- GPT 式診斷先本機規則與 log parser，不依賴付費 API；不默默上傳 ROM／keys／存檔。

## H10. 下一個新聊天完整提示詞

你接手 TANK5 Native Optimizer。先讀最新 GitHub 分支 README、docs/TANK5_CYBERPUNK_UI_SPEC.md、最新 WORKLOG、docs/CHATGPT_HANDOVER.md 最後一節；查最新分支 HEAD 和 Actions，不要要求使用者重新解釋或上傳 ZIP。

Repository：https://github.com/UUPIECENO/tank5-native-optimizer
唯一分支：tank5/9400e-g720mc12-foundation
產品：只做 8849 TANK 5 Android 手機端，禁止 Windows／PC 桌面版。
Package：dev.nxnative.android.tank5。

最新程式：
- I18n.java commit 2519b587590cfbd532774355427dc2a60540003b。
- MainActivity.java commit 1a31dcf04648fe9c4e2574aaac2420df4d3ebe5d。
- 首頁空遊戲卡與加入遊戲類型選擇已開始支援繁體中文；全 App 翻譯未完成。

CI：
- run #23：50593888676，URL https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593888676。
- 最近狀態：TANK5 identity 已成功，正在建置 Android Prepare engine；尚無新 APK artifact。先查最新狀態。
- run #21 成功 APK（controller AutoHide patch）Artifact ID 17352433479，APK SHA-256 728afb3cf98462d871ae63d82d69588f4297029d29d38bf22cc6fa95e0135733；但它不含最新 zh-TW UI 修改，是 debug build，不是 Release。

核心功能目標：
- 使用者自己的 XCI／NSP／NSZ／XCZ 匯入、檢查、Prepare、啟動遊戲。
- JNI Native 有 probe／writeNup／extractExefs；LibraryScanner 支援掃描 XCI；GameSheet／Build pipeline 有 direct／.nup 路徑。
- 重要缺口：MainActivity Add game 尚未接上單一 XCI SAF 選檔匯入；.nsp picker 主要走 NSP Box plaintext reader，不可宣稱任意加密 NSP 可直接用。
- 下一步優先完成 XCI 單檔 SAF Wizard，整合 LibraryScanner／GamePage／GameSheet；keys、空間、random access、direct／.nup、真實進度、取消、重試及保留原始檔。
- Controller AutoHide 已在 run #21 APK；實體 USB-C／Bluetooth 真機測試未完成。
- App zh-TW／en 優先，其後 ja／ko／zh-CN／es／fr／de／pt-BR；App locale 與遊戲內語言分開。
- GPT 式診斷先本機規則／log parser，不強制付費 API、不默默上傳 ROM／keys／存檔。

安全規範：
- System Vulkan 預設；MaliSX2 手動；PanVK 不自動啟用。
- 不虛構 FPS、GPU die 溫度、MC12、相容率或真機成功。
- 不刪除使用者原始遊戲檔與存檔；staging 只清理 App 自己建立的暫存。
- Cyberpunk Forge 午夜藍黑、電光青、紫光、琥珀、珊瑚紅；可讀性優先，真正可操作，不是宣傳圖。

請直接查 CI，完成 XCI SAF 匯入流程與測試，接著完成全 App zh-TW／en，持續更新首頁、UI spec、WORKLOG 和 handover。使用繁體中文，不詢問已知產品範圍。


---

# H11. NEON EDEN：AFTERLIGHT × ICP × Steam 設計研究（2026-12-20）

使用者最高目標：在同一支 TANK5 Android App 加入原創 2D 賽博龐克 RPG，擁有探索冒險、主線、支線、生活感、NPC 關係、角色進化、怪物、Boss、裝備、夥伴、房間、城市事件、高品質 UI／美術／音樂／特效；逐步接 ICP／DFINITY 全球共用世界與玩家自願付費，商業目標逐步覆蓋 GPT 訂閱和必要營運成本。

必讀文件：
- \`docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md\`
- \`docs/NEON_EDEN_STEAM_DESIGN_RESEARCH.md\`
- \`docs/NEON_EDEN_ICP_ARCHITECTURE.md\`
- \`docs/NEON_EDEN_PROGRESS.md\`
- \`assets/neon-eden-icp-architecture.svg\`
- \`docs/TANK5_CYBERPUNK_UI_SPEC.md\`

## 設計決策
- 原創 NEON EDEN：AFTERLIGHT，2D 俯視 3/4 角度，橫向 Android 手機優先。
- 參考 Baldur's Gate 3、Disco Elysium、Stardew Valley、Outer Wilds、Hollow Knight、Hades、Cyberpunk 2077；只借鑑多解法任務、NPC 關係、探索、生活節奏、Boss 讀招和故事回饋，不複製原作素材。
- 首區首批目標：1 條主線、3 條不同類型支線、2 個隱藏事件、3 位 NPC、1 種精英敵人、1 個章節 Boss。
- 先做離線 RPG；再做 Internet Identity、角色同步、好友、公會、非同步全球 Boss；最後做測試網付款和主網營運。
- 收入以自願外觀、基地、夥伴、季票和故事章節為主，不賣戰力、不賭博抽卡、不承諾空投或遊玩提款。
- 所有收款識別資料和私鑰／助記詞不得進公開 repo。

## 真實狀態
G0 產品企劃、設計研究、ICP 架構、提示詞、圖解和進度看板已建立。G1 可玩角色／地圖／戰鬥／Boss／存檔尚未實作；正式美術聲音未完成；ICP、商城、付款及收益尚未實作；沒有 RPG 真機測試或 ICP 收入紀錄。

## 下一階段 G1
檢查 AGENTS.md、PEANUTS.md、Activity、theme、Gradle、assets、儲存、控制器和 CI。建立獨立 RPG 模組，不破壞 Switch 原生功能。交付可玩的角色移動、地圖碰撞、一種怪物 AI、普攻／閃避／技能、掉落、升級、一個多招式 Boss、本機原子存檔、繁中 HUD、觸控與實體控制器；跑 JVM／instrumentation 和完整 ARM64 CI，另列 TANK5 真機測試。

## 下一聊天完整提示詞
請讀 \`docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md\`、\`docs/NEON_EDEN_STEAM_DESIGN_RESEARCH.md\`、\`docs/NEON_EDEN_ICP_ARCHITECTURE.md\`、\`docs/NEON_EDEN_PROGRESS.md\`、\`AGENTS.md\`、\`PEANUTS.md\` 和 UI spec。固定只做 \`UUPIECENO/tank5-native-optimizer\` 的 \`tank5/9400e-g720mc12-foundation\` Android 分支，package \`dev.nxnative.android.tank5\`。不可做 PC 版，不可破壞 Switch 原生核心。不要停留企劃，直接開始 G1 本機可玩垂直切片：角色、地圖、碰撞、怪物、戰鬥、掉落、升級、Boss、存檔、繁中 HUD、觸控和實體控制器。先本機離線，再 ICP 測試網；主網收款需 Ledger 核驗、防重放、冪等交付、cycles 預算和安全審查。每階段更新首頁和交接，不重問已知需求。


---

# H11. 2026-12-20 — 最新決策：2077 級城市沉浸感的原創 2D 開放城市 RPG

> **這是最新權威交接節點。** 使用者否決早期偏向一般刷怪／固定職業的 RPG 草案。往後開發以本節和 `docs/NEON_EDEN_CITY_RPG_DIRECTION.md` 為準；舊章節僅保留歷史紀錄。

## A. 使用者已確認的方向

使用者希望遊戲達到成熟開放城市賽博龐克 RPG 的沉浸感與玩法深度，並重製成適合 Android 的原生 2D 遊戲體驗。**不是直接把 Cyberpunk 2077 原作轉檔、拆包或移植。** 必須創作獨立 IP，所有角色、城市、派系、任務、台詞、地圖、美術、動畫、音樂、音效、UI 和程式都要原創或明確授權。

- 產品：**NEON EDEN：AFTERLIGHT（霓虹伊甸：殘光）**
- 原創主城：**Vesper 霧環城**
- 原生 Android 2D 斜俯視／等角 2.5D，橫向手機優先。
- 城市自由探索、連接街區、室內／屋頂／地下交通、NPC 日程與記憶、派系、人脈、聲望、警戒與社區事件。
- 重要委託至少有兩種解法：潛行、駭入、交涉／交易、槍械或近戰；選擇必須造成 NPC／派系／商店／街區／後續任務的可見變化。
- 玩家無固定職業，以體能、反射、技術、神經、交涉、義體、武器與裝備自由構築近戰／槍手／駭客／潛行／混合流派。
- 即時 2D 戰鬥、掩體、視線、彈藥、裝填、駭入、潛行、警戒與可反制 Boss。
- 玩家有可互動的公寓／工作間，可存檔、收納、改裝義體、整理武器、聽電台、讀訊息、展示收藏和照顧夥伴。
- 城市街區：雨港下層、冠環商務層、灰潮住宅帶、鐵潮工業區、玻璃穹頂區、失訊地下網。
- 派系：城務協議局、灰潮互助會、零號診所、靜電電台、鏡面董事會。
- ICP／DFINITY 是自願的身份、角色同步、好友、公會、全球事件和透明定價的自願付費層；離線主線必須可玩。
- 商業目標是逐步支應 GPT 訂閱與必要營運費用，不保證盈利；不賣戰力、不賭博抽卡、不提供遊玩提款。

## B. 固定工程條件（不可偏離）

- Repository：`UUPIECENO/tank5-native-optimizer`
- 唯一開發分支：`tank5/9400e-g720mc12-foundation`
- Android package：`dev.nxnative.android.tank5`
- 目標：8849 TANK 5／MediaTek Dimensity 9400e／Immortalis-G720；MC12 只有 renderer／driver 證據明確回報才能確認。
- 只做 Android 手機 App，不做 Windows／PC／桌面版。
- 保留 Valhall Native／Peanuts Native Switch 匯入、Prepare、執行、Vulkan、控制器、診斷和復原功能；RPG 必須獨立模組，不可破壞原有功能。
- 使用者不寫程式；能透過 GitHub 完成就直接完成，不要求手動改碼或重傳大型 ZIP。
- 不把錢包私鑰、助記詞、恢復資料或未驗證收款識別字串放入公開 repo、APK、前端或本文件。

## C. 最新新增／更新檔案（2026-12-20）

- `docs/NEON_EDEN_CITY_RPG_DIRECTION.md`：完整開放城市玩法、街區、派系、義體、槍械／近戰／潛行／駭入、生活、UI、G1 驗收和版權紅線。
- `assets/neon-eden-city-rpg-direction.svg`：設計示意圖，**不是遊戲截圖**。
- `docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md`：最新方向覆蓋舊規格；含每階段更新規則與新聊天提示詞。
- `docs/NEON_EDEN_PROGRESS.md`：G0–G9 可驗證進度與 G1 下一步。
- `docs/TANK5_CYBERPUNK_UI_SPEC.md`：城市入口、HUD、任務終端、情報板、角色構築、公寓、控制與無障礙規格。
- `docs/WORKLOG/2026-12-20-neon-eden-open-city-rpg-pivot.md`：本階段決策與交接紀錄。
- 開發分支 README 與預設 main README：需列出最新遊戲方向與文件入口。

## D. 最新已查證的 TANK5 建置基線

- Full native APK run #23：`50593888676`
- Actions：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593888676
- Source commit：`1a31dcf04648fe9c4e2574aaac2420df4d3ebe5d`
- 最新 job：`156114232480`，13 個主要步驟全部 completed / success。
- Artifact ID：`17353201880`，名稱 `TANK5-Native-Optimizer-Full-APK`。
- ZIP 大小：118,988,128 bytes。
- ZIP digest：`sha256:99bc08ab27bdcd1c9ecc05994805dcfdeecc25748cd06c109fe53d07ca04bce9`。
- Package：`dev.nxnative.android.tank5`；這是完整原生 Debug APK，不是正式 Release。
- CI 包含真實 Prepare engine、APK 封裝檢查、zipalign、簽章、16 KB ELF 驗證和 artifact upload。
- **這不是 RPG 功能驗收，也不是 TANK5 真機驗收。** 尚未證明遊戲畫面、音訊、控制器、XCI／NSP 或長時間遊玩在真機全部成功。

### 舊紀錄錯誤校正

本文件 H9 先前曾記載 run #23 仍在建置中、沒有 artifact。這是當時的歷史狀態，已由後續實際查詢取代。2026-12-20 最新查核已確認 run #23 completed / success、artifact ID `17353201880`。**未來交接以本 H11 的 CI 狀態為準，舊 H9 只當時間線，不得當最新狀態。**

## E. NEON EDEN 真實開發進度

- G0 原創城市 RPG 設計文件：已建立／已更新。
- RPG Activity／Renderer／實際可玩的城市場景：尚未實作。
- 角色移動／碰撞／槍戰／近戰／潛行／駭入：尚未實作。
- NPC 日程／記憶／派系聲望／警戒／任務分支：尚未實作。
- 義體、武器改裝、公寓、存檔、城市後果：尚未實作。
- 正式原創 sprite／動畫／音樂／音效：尚未完成。
- Internet Identity／Canister／好友／公會／全球事件：尚未實作。
- ICP Ledger 商城／收款／收益：尚未實作；目前沒有 ICP 收入。
- TANK5 RPG 真機測試：尚未執行。
- 不得把設計示意 SVG 當作遊戲畫面或實際完成的功能。

## F. 下一階段必須實作的 G1

1. 檢查 Activity lifecycle、Gradle、theme、現有 renderer、資產載入、觸控／實體控制器輸入、本機儲存和現有測試。
2. 確認對 TANK5 最合適、可測試且可長期維護的原生 2D renderer；避免未經評估就引入龐大依賴。
3. 加入獨立 NEON EDEN 入口與模組；原本 Switch Native 功能不得回歸破壞。
4. 做出雨港下層連接街道、夜食攤、診所、住宅、屋頂和能源站的可探索街區。
5. 至少 3 位具名字、對話、不同立場和簡單日程的 NPC。
6. 主線「第七分鐘失蹤」及至少 2 條支線；至少一個委託提供潛行／駭入／交涉／戰鬥多解法，並有可見後果。
7. 初始可玩構築包括近戰、槍械與駭入工具；至少兩種義體及合理取捨。
8. 至少兩種敵人行為和一個有預警、反制與階段機制的精英／Boss 戰。
9. 報酬、裝備、情報、派系或警戒狀態、公寓入口與可還原的本機存檔。
10. 觸控與 Android 實體控制器都可操作；有基本原創音效／環境音及視差層次。
11. 單元／儀器測試與 full native ARM64 APK CI 通過；TANK5 真機驗收獨立標示。

## G. 每階段詳細交接規則（強制）

每一個有意義的階段完成或暫停時，必須完成下列交接，不准只在聊天中口頭回報：
1. 首頁 README：以繁體中文圖文說明新功能、入口、操作、畫面、已知限制、進度與文件連結。
2. `docs/NEON_EDEN_PROGRESS.md`：逐項分清「已規劃／已實作／單元測試／CI／真機驗收／線上部署／有收入」。
3. Master Prompt：加入最新決策和下一階段完整提示。
4. Handover：新增階段編號、日期、分支、commit、檔案清單、測試證據、未解問題、下一階段具體任務和可直接貼到新聊天的完整提示詞。
5. Worklog：建立當階段專屬紀錄。
6. UI spec 和 SVG：更新真實介面／架構圖；概念圖必須標「設計示意，非實機截圖」，真實 UI 截圖只能由實際 App 取得。
7. CI／APK：記錄 run ID、artifact ID、大小、hash、package／version、signature、16 KB 檢查結果。
8. 真機／ICP：記錄設備、測試步驟、實際結果、交易／Canister 證據；未測就寫未測。
9. 下一聊天提示詞必須獨立完整：repo、branch、package、目標、限制、實際完成狀態、具體下一步、驗收條件和文件更新清單。新聊天不得讓使用者重講已知需求。

## H. 下一聊天完整執行提示詞

接手 `UUPIECENO/tank5-native-optimizer`，唯一開發分支 `tank5/9400e-g720mc12-foundation`，Android package `dev.nxnative.android.tank5`，目標 8849 TANK 5／Dimensity 9400e。只開發 Android，不做 Windows／PC／桌面版。保留 Valhall Native／Peanuts Native 的 Switch 匯入、Prepare、執行、Vulkan、控制器、存檔、診斷和復原功能，不重寫或破壞原功能。

先讀 README、AGENTS.md、PEANUTS.md、docs/CHATGPT_HANDOVER.md 最後一節、docs/NEON_EDEN_CITY_RPG_DIRECTION.md、docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md、docs/NEON_EDEN_PROGRESS.md、docs/TANK5_CYBERPUNK_UI_SPEC.md 和最新 WORKLOG。最新方向是具有成熟開放城市 RPG 沉浸感的**獨立原創 2D 賽博龐克 RPG**，不是直接移植 Cyberpunk 2077。原創主城 Vesper 霧環城；2D 斜俯視／等角 2.5D；城市生活、任務多解法、槍械／近戰／潛行／駭入、義體自由構築、派系／警戒、NPC 記憶、公寓生活與選擇後果。

不要再只做企劃。先檢查現有 Android 專案和技術結構，再建立獨立 NEON EDEN 模組。G1 要做出雨港下層 15–25 分鐘可玩任務，含連接街道／夜食攤／診所／住宅／屋頂／能源站的街區、3 位 NPC、1 條主線與至少 2 條支線、一個多解法委託、近戰／槍械／駭入、兩種義體、敵人 AI、機制型 Boss、裝備報酬、城市後果、公寓存檔、原創聲畫、觸控與實體控制器。離線主線必須可玩。

執行測試並跑完整 ARM64 APK CI；TANK5 真機驗收另列，不能拿 CI 代替。之後才做 ICP Internet Identity、角色同步、好友、公會、全球事件、Ledger 測試網商城和主網安全審查。收入只是希望逐步支應 GPT 訂閱與營運成本，不保證盈利。每個階段都詳細更新 README、progress、Master Prompt、UI spec、worklog、handover、架構圖和下一聊天提示詞。不詢問已知產品範圍，不捏造功能或測試完成狀態。


## I. 單一權威提示詞入口

新聊天請優先閱讀並完整遵循 [`docs/NEXT_CHAT_PROMPT.md`](NEXT_CHAT_PROMPT.md)。這份文件整合固定產品範圍、最新 RPG 方向、CI 基線、已完成／未完成狀態、下一階段工作和每階段 0 遺漏交接清單。若歷史章節與它衝突，以最新 H11 與 NEXT_CHAT_PROMPT 為準。


---

# H12. 2026-12-20 — NEON EDEN 收益模式、ICP 付款與商業化交接

> **此節是最新商業化權威交接。** 只完成商業研究與文件，沒有商城程式、Canister、付款或實際收入。不可把本節規劃寫成已上線。

## A. 本次新增文件與提交

- `docs/NEON_EDEN_MONETIZATION_PLAN.md` — 收益來源、SKU 定價假設、ICP 收款流程、Play／Direct 發行渠道、cycles 成本、收入情境、獲客策略、DFINITY grants 現況和商業里程碑。
  - Commit：`c61950cbede3ad5e38690f17928e92a22211c54d`
- `assets/neon-eden-revenue-architecture.svg` — Play／Direct 兩條付款路徑及共用商品權益示意圖，**不是已部署系統圖**。
  - Commit：`81f380b3a5b8058818ac374e94ff265e32c2dcd1`
- `docs/NEON_EDEN_ICP_ARCHITECTURE.md` — 加入渠道隔離、ICRC 核驗和 cycles 控制。
  - Commit：`151a0f1cbca47feb445376c8ed169bbc7a88116e`
- `docs/NEON_EDEN_PROGRESS.md` — 新增 M0–M6 商業化里程碑，標示目前無收入。
  - Commit：`24211093ed1e0cad207cddad3093e71f66502cfb`
- `docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md` — 加入正式商業化固定要求。
  - Commit：`e71fc635e3d8ca62e1b3a51ab8dd1549e2b41417`
- `docs/NEXT_CHAT_PROMPT.md` — 加入最新收益決策、渠道政策和商業化下一階段。
  - Commit：`b0f7141820af97abc3c9db6d6b174b260a622827`
- `docs/TANK5_CYBERPUNK_UI_SPEC.md` — 加入 City Exchange、購買確認、Purchase Library 和營運後台 UI 規格。
  - Commit：`72427494cefe0cf340eb3d951c8833b18ab1aed9`
- `docs/WORKLOG/2026-12-20-neon-eden-monetization.md` — 本階段工作紀錄。
  - Commit：`712e4d2081406a2363ee80d9539bc89209b3172e`
- 開發分支 README 更新收益策略入口與摘要。
  - Commit：`56ccb1146e31b7e70b51edb646452625d59f20ba`
- 預設 main README 更新收益策略入口與摘要。
  - Commit：`09879e266be149f65636937ea68be3bdbc30bf96`

## B. 使用者收益目標與我的商業決策

目標是讓 NEON EDEN 產生可驗證的真實營收，逐步支應 GPT 訂閱和必要營運費用。**不保證收入，不把 ICP 價格上漲、空投、玩家提款或 grant 當作收益。**

建議商品順序：
1. 免費序章／可玩 Demo，先讓玩家感受到遊戲品質。
2. 一次性 Supporter Pack：原創外觀、基地裝飾、紀念徽章、幕後內容。
3. 角色／武器／義體外觀、公寓主題。
4. 完成後的故事章節／街區擴充。
5. 原創 OST、數位美術設定集、合作內容。

所有價格都是測試假設，非正式定價。首版不賣戰力、不賭博抽卡、不做 FOMO、不 Play-to-Earn、不做遊玩提款、不發遊戲代幣、不做未知內容 NFT 抽箱。首版不做月費，除非未來確實提供持續每月價值。

## C. Google Play／Direct APK 付款隔離（最高優先政策規則）

Google Play 現行政策（頁面標示 2026-12-09 生效）規定，Play 發行 App 的遊戲商品／數位內容原則上使用 Google Play Billing；未符合國別／特定方案例外前，不可在 App 內經按鈕、WebView、連結、訊息或帳戶流程導向外部替代付款。

- Google Play 版：數位商品先用 Play Billing。
- Direct APK 版：只有在台灣法規、錢包整合、商家帳戶控制權、稅務與安全審查後，才採玩家自持 ICP 錢包。
- 兩種 build 共用 SKU 和權益服務，但付款驗證器分開。
- 不得在 Play build 內暗藏 ICP 外部付款連結。
- 如果 App 銷售／發放 tokenized digital assets，需遵守 Google Play Blockchain-based Content 申報與透明度要求；因此第一版不採用 NFT／tokenized asset。

政策來源：
- https://support.google.com/googleplay/android-developer/answer/18977446
- https://support.google.com/googleplay/android-developer/answer/13607354
- https://support.google.com/googleplay/android-developer/answer/112622

## D. ICP 付款與營運架構

- ICP Ledger 支援 ICRC-1／ICRC-2；ICRC-1 帳戶型態為 owner Principal + optional 32-byte subaccount；查詢 ledger fee／decimals，不硬編碼。
- 每筆 order 有唯一 order id、SKU、金額、期限、memo／reference。
- 玩家自持錢包簽署轉帳；後端核對 Ledger ID、收款帳戶、金額、memo、時間和唯一 block index，冪等發放商品權益。
- 一個交易 block 不得重複換取商品；處理少付、超額、過期、重播、退款和中斷。
- 使用者上一聊天提供的候選 64 位 hex 收款字串沒有放入公開文件。其 32-byte 格式和 checksum 檢查通過，但**checksum 不等於證明擁有帳戶，也不能直接當成 ICRC-1 Principal**；需要用可驗證的商家 Principal／subaccount 或相容的 legacy ledger route 重新核實。
- Canister compute／storage／messages 由 cycles 支付。官方文件指出 1 GiB 儲存一年約 10T cycles、1T cycles 約 1 XDR（當前文件估算約 US$1.30–1.40）；正式部署需重新估算。線上低 cycles 時降級，不影響離線主線。
- 即時戰鬥留在 Android 本機，ICP 只負責身份、同步、社群、世界事件、訂單和權益。

官方來源：
- https://docs.internetcomputer.org/guides/digital-assets/ledgers/
- https://docs.internetcomputer.org/concepts/cycles/

## E. 收入情境與商業現實

報告用 US$4.99 商品和假設 15% 平台費做敏感度示例：
- 1,000 MAU × 3% 付費＝30 筆，毛額 US$149.70，扣假設平台費後約 US$127.25。
- 5,000 MAU × 5%＝250 筆，毛額 US$1,247.50，扣假設平台費後約 US$1,060.38。
- 10,000 MAU × 5%＝500 筆，毛額 US$2,495.00，扣假設平台費後約 US$2,120.75。

這些不是預測；未扣稅、退款、付款處理、匯兌、cycles、行銷、客服和內容製作。Play 費率依市場和方案變動，15% 是假設情境，正式發售時以 Play Console 當下條款為準。

### DFINITY grants
截至 2026-09-14，DFINITY Developer Forum 回覆一般 Developer Grants 仍關閉，當時沒有其他可申請的 DeAI／targeted program，亦無候補名單。不可把 grant 當作預算或預期收入；將來重開再申請。
來源：https://forum.dfinity.org/t/buhdda-icp-development-update-and-grant-program-guidance/75633

## F. 下一階段執行順序

1. 先完成 G1 可玩雨港下層切片，優先驗證玩家是否喜歡、是否回來。
2. 找 30–50 位封閉測試者驗證完成率、回訪、玩法問題和付費意願。
3. 定義商品 SKU／Entitlement schema、本機假付款和退款測試，不連真錢包。
4. 確認 Play build／Direct build 發行和付款政策隔離。
5. 在 ICP local replica／test ledger 建立 order／entitlement canister，測少付、重複 block、重放、退款、付款中斷。
6. 確認台灣法規、商家帳戶、稅務、客訴、退款、cycles 監控後，才評估主網付款。
7. 首次真實收入後才建立月報：gross、fees、refunds、taxes、cycles、GPT、製作成本、net cash / ICP。

## G. 下一聊天商業交接提示

請先讀 `docs/NEXT_CHAT_PROMPT.md` 與 `docs/NEON_EDEN_MONETIZATION_PLAN.md`。最新決策：先 G1 可玩內容與玩家測試，商品 schema／mock payment 次之，ICP test ledger 再後，主網最後。絕不能先做 Play 版內 ICP 付款連結；Play／Direct build 要渠道隔離。所有價格與收入數字都是假設，不能宣稱已賺到錢。每個階段都需更新首頁、Progress、Master Prompt、UI spec、Worklog、Handover、NEXT_CHAT_PROMPT、圖解和下一聊天完整提示詞。


---

# H13. 2026-12-20 — 本機修改、原始碼保密與收益權益保護

## 本次使用者提出的風險

使用者指出玩家可以修改本機遊戲，可能繞過付費並影響收入。這是有效風險，已正式加入收益策略和新聊天提示詞。

## 最新查核：GitHub 可見性

- Repo：`UUPIECENO/tank5-native-optimizer`
- 查核日期：2026-12-20
- GitHub API 回報 visibility：**Public**
- 意味著訪客可以查看目前 repo 的公開程式碼和文件。
- 建議正式商業化前改為 Private，但尚未執行，因為變更 repo visibility 需使用者明確同意。
- GitHub 官方說明：改成 Private 不會把先前 public forks 變成 Private，也不會刪掉已下載 copies：https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/managing-repository-settings/setting-repository-visibility

## 重要技術現實

1. APK 發到玩家手機後，技術能力足夠的人可能反編譯、patch、重簽 APK、修改存檔或攔截本機驗證；沒有 100% 不可破解的 Android DRM。
2. 把 GitHub repo 改成 Private 只能限制未來原始碼存取，不能阻止玩家修改已發佈 APK，也不會收回既有副本。
3. 純離線客戶端無法同時做到「永遠完全離線」與「絕對不可繞過付費驗證」。設計要誠實取捨。
4. 混淆、資產加密、簽章、完整性檢查可增加修改成本；不能宣稱百分之百防破解。

## 決定採用的收益保護架構

- 付費權益由後端／Canister 權威資料庫核定，絕不信任本機存檔旗標、APK 布林值或前端付款 callback。
- Play build：purchase token 送安全後端驗證 Google Play Developer API；只有 PURCHASED 才發權益，PENDING 不發；後端處理退款、撤銷和重複通知。可評估 Play Integrity appIntegrity verdict。
- Direct APK／ICP build：玩家自持錢包簽署，後端／Canister 核對 Ledger、收款方、金額、memo、block index 後發 entitlement；使用後端簽署的短期／可續期權益票據，App 只含驗簽公鑰，簽章私鑰不在 APK。
- 已買斷的單機內容可離線；已驗證購買可快取權益票據並提供合理寬限期。票據過期時不刪存檔、不鎖免費核心遊戲，提示重新連線更新權益。
- 線上世界、好友、公會、交易、排行榜、世界 Boss、賽季、伺服器任務結果由 Canister／後端作唯一權威；不相信本機金幣、戰利品、排名或付費旗標。
- Release signing key、ICP 管理金鑰、Google service account 和所有 secret 放在受限的安全儲存／CI secrets，不進公開 repo 或 APK。
- R8／資源混淆、資產包加密、App signature、Play Integrity 是分層防護，不是絕對保證。

官方技術依據：
- Google Play Billing purchase verification：https://developer.android.com/google/play/billing/security
- Play Billing backend：https://developer.android.com/google/play/billing/backend
- Play Integrity：https://developer.android.com/google/play/integrity/overview

## 本階段文件狀態

- `docs/NEON_EDEN_MONETIZATION_PLAN.md` 第 14 節新增本機修改威脅模型、Private repo、Play／ICP 權益核驗、離線票據、線上權威資料和反作弊分層。
- `docs/NEXT_CHAT_PROMPT.md` 加入不可繞過付費權益的工程規則。
- 待同步更新首頁、progress、Master Prompt、worklog 和商業 UI 規格。

## 下一階段工程任務

1. 保持目前免費離線核心內容，避免將每次啟動綁死在網路。
2. 建立 ProductCatalog／OrderService／PurchaseVerifier／EntitlementService／AuditLog 的資料模型。
3. 先用 mock purchases 測重複付款、退款、pending、取消、重放和離線票據過期。
4. 對 Play 與 Direct APK 使用不同 purchase verifier，共享 entitlement authority。
5. 線上經濟、排行榜、社交與世界 Boss 只讀寫後端權威狀態。
6. 安全測試與付費商品法規確認完成前不啟用真錢付款。
7. 私人 repo 的變更仍需使用者明確同意；不可擅自修改 visibility。


---

# H14. 2026-12-20 — 最新完整遊戲玩法與收益方向整合交接

> **最新權威節點。** 新聊天不要只讀歷史 H11–H13；請優先讀 `docs/NEXT_CHAT_PROMPT.md`、`docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md`、`docs/NEON_EDEN_CREATOR_SUPPORT_MODEL.md` 和 `docs/NEON_EDEN_SCREENSHOT_LOG.md`。

## A. 使用者最後確認的完整方向

- 只做 TANK5 Android，package `dev.nxnative.android.tank5`，唯一分支 `tank5/9400e-g720mc12-foundation`。原 Valhall Native／Peanuts Native Switch 匯入、Prepare、執行、Vulkan、控制器和復原功能全部保留。
- NEON EDEN 是原創 2D 開放城市賽博龐克 RPG；只借鑑 Cyberpunk 2077 的抽象城市沉浸設計，不拆包、不轉換、不複製任何原作素材或具體表達。
- 玩家自己探索，不做一鍵自動走路、自動尋路跑任務、掛機刷裝。
- 職業需劇情轉職：玩家從無籍者開始，找導師、做個人委託、收集證據、完成試煉後才轉職。
- 五種初階職業：破陣者、訊網師、幽行者、界面客、**行商師**；後續能進階和混合專精。
- 行商師是完整職業：城市攤位、郊區商隊、Boss 區外圍補給艙、高階商會；賣藥水、彈藥、裝備、情報、鑑價、義體校準、寄售、已探索站點交通票和撤離用品。
- 每種怪物有原創特色 Bio-Trace 刻印卡，能插入武器／護甲／義體。Boss 卡珍稀、有專屬流派效果和公開掉落來源。
- 玩家交易卡片和裝備是長期玩法目標。第一版先做不兌現遊戲內貨幣 mock market；物品有唯一 asset ID、來源、owner、escrow、稽核紀錄，不能讓本機修改複製。
- 交易市場真實 ICP 佣金暫緩，不沿用舊 5% 草案作現階段商業模式。
- 第一階段收入已澄清為 X 推廣遊戲，喜歡的人自願用 ICP 錢包直接轉進開發者自己控制的錢包；遊戲不代收、不託管、不代轉、不抽支持款；不提供遊戲內道具、徽章、權益或服務回饋。
- 收款候選地址在驗證主網格式／控制權／小額交易前不得公開；助記詞、私鑰和 recovery phrase 絕不放 repo／APK／聊天。

## B. 最新新增／整合檔案

- `docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md`：完整玩法系統。
- `docs/NEON_EDEN_CREATOR_SUPPORT_MODEL.md`：X 推廣＋ICP 自願直接支持。
- `assets/neon-eden-progress-dashboard.svg`：進度資訊圖，不是遊戲畫面。
- `docs/NEON_EDEN_SCREENSHOT_LOG.md`：真實畫面索引和截圖證據規範。
- `docs/WORKLOG/2026-12-20-neon-eden-gameplay-economy-handover.md`：這次整合工作紀錄。
- 已更新 Master Prompt、Next Chat Prompt、UI Spec 和 Progress，之後須同步更新 README 與本交接。

## C. 真正完成 vs 尚未完成

**文件已完成（G0）：** 開放城市、手動探索、主支線、多解法、劇情職業、商人經營、怪物卡、Boss 卡、裝備鑲嵌、mock 市場、創作者支持模式和防修改收益架構已文件化。

**RPG 程式未實作（G1 尚未開始）：**
- RPG Activity／Renderer、角色移動、鏡頭、碰撞、地圖、NPC、對話。
- 主線／支線任務狀態、潛行、戰鬥、駭入、Boss。
- 劇情職業轉職和導師試煉。
- 行商師攤位／商隊／危險區補給／交通票／撤離物品。
- Bio-Trace 卡、Boss 卡、裝備插槽和拆卡。
- 玩家市場、escrow、所有權轉移。
- ICP 身份／Canister／全球同步／支持資訊頁。
- X 推廣內容、收款地址核驗、實際入帳。
- **目前沒有真正 NEON EDEN RPG 實機截圖。** 目前 SVG 是設計或進度資訊圖，不可冒充 App screenshot。

## D. 真實截圖強制流程

- G1 需加入 Android instrumentation／UI tests，擷取真實 App screenshot。
- CI 保存 screenshot PNG 作為 Actions artifact；記錄 build commit、APK version、emulator／真機、日期、解析度和對應功能。
- 模擬器圖片不稱作 TANK5 真機圖。
- 首頁每次功能更新都展示真實圖；尚無圖時明確標示尚未有實機畫面。
- 不得由 ImageGen／SVG 生成圖偽稱實機畫面。

## E. 下一階段 G1

1. 檢查 Activity／Gradle／renderer／assets／input／controller／storage／test。
2. 新增獨立 NEON EDEN Android 2D Activity／Renderer，不影響 Switch Native。
3. 手動探索雨港下層 15–25 分鐘垂直切片：街道、夜食攤、診所、住宅、屋頂、能源站。
4. 3 位以上 NPC、主線「第七分鐘失蹤」、至少兩條支線、一個多解法任務和可見後果。
5. 玩家移動／碰撞／鏡頭／互動、近戰／槍械／駭入、敵人 AI、機制 Boss、本機存檔。
6. 觸控／實體控制器完整操作，離線可玩。
7. 建 instrumentation screenshot tests，CI artifact 保存實際畫面；後續 TANK5 真機驗收另做。
8. 每階段回寫首頁／Progress／Master Prompt／UI Spec／Worklog／Handover／Next Chat Prompt／Screenshot Log。

## F. 收益方向不要搞混

第一階段是「創作者自願支持」：X 推廣 → 玩家看到實際遊戲 → 玩家自己錢包直接轉 ICP 至開發者地址。無遊戲權益回饋、無代收／託管／代轉、無抽佣。Google Play 官方政策對 100% 給創作者且無任何數位內容／服務回饋的 tip 有 P2P 例外；若提供徽章、裝備、服務或數位內容就不符合該條件，需要重新依政策確認。
官方：https://support.google.com/googleplay/android-developer/answer/10281818

目前 GitHub repo visibility 最近查核仍是 Public。若使用者希望保護原始碼，可在得到明確同意後再改 Private；改 Private 不能收回已被 fork 或下載的副本。未經同意不要改設定。

## G. 下一聊天完整提示詞

請先讀 `docs/NEXT_CHAT_PROMPT.md`、`docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md`、`docs/NEON_EDEN_CREATOR_SUPPORT_MODEL.md`、`docs/NEON_EDEN_SCREENSHOT_LOG.md`。固定只做 `UUPIECENO/tank5-native-optimizer` 唯一分支 `tank5/9400e-g720mc12-foundation` Android package `dev.nxnative.android.tank5`；不做 PC 版、不破壞原 Switch Native。

最新使用者決策：手動探索、劇情轉職、含行商師商人職業、每種怪物特色刻印卡／Boss 稀有卡、裝備插槽、未來玩家市場。市場先做 mock 遊戲內貨幣，不先收 ICP 佣金。第一階段收入是 X 推廣後玩家自願直接轉 ICP 到開發者自有錢包，無遊戲內回饋、無遊戲代收／託管／抽佣。地址未核驗不能公開。

目前 RPG 只有設計文件；G1 Activity／Renderer／可玩場景／戰鬥／任務／職業／交易都未實作，沒有實機截圖。不要將概念 SVG 或生成圖當遊戲實機畫面。直接做 G1 工程盤點與雨港下層 15–25 分鐘原生可玩切片；加 instrumentation screenshot artifact。每個階段詳細更新所有交接文件和專案首頁；回讀確認後再回報完成。


---

# H15. 2026-12-20 — 六城領主戰、公會攻城、稀有掉落與反通膨經濟

> **最新大型玩法交接節點。** 本節的規格優先於舊章節中任何可能提到裝備修理、裝備耐久或單純玩家市場抽佣的描述。唯一詳細規格：[NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md](NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md)。

## A. 使用者新增要求

- 要有類似經典 MMORPG 的公會戰與佔領城市；公會成為城主後，能從城市內 NPC 商店／服務取得某個比例的遊戲內收益。
- 每座城市有自己的特色商店、生活文化、城市 Boss、Boss 刻印和攻城場景。
- 遊戲幣和稀有物品不可容易大量掉落，需要平衡和控制通膨。
- 使用者明確否決裝備修理：裝備應有歸屬感，不能加入耐久耗損、修理費或強迫維護。

## B. 六座城市設定

1. 雨港市 Rainport：自由港、夜市、藥品與貨運；Boss「深潮巨匣」；刻印「深潮回收協議」。
2. 鐵潮城 Ironwake：鍛造、武器、義體；Boss「熔爐君王」；刻印「熔心反應爐」。
3. 冠霧城 Crownmist：企業高層、情報與駭入；Boss「天衡監理體」；刻印「天衡稜鏡」。
4. 玻璃庭市 Glassgarden：生物科技、抗性藥劑與夥伴照護；Boss「無日女王」；刻印「日蝕虹膜」。
5. 灰潮城 Ashenwake：社區、醫療、基礎生活用品；Boss「疫巢守母」；刻印「灰潮共生膜」。
6. 失訊城 Nullsignal：地下資料、駭入零件和稀有刻印；Boss「回聲編譯者」；刻印「回聲根密鑰」。

每座城市必須有獨特地圖機制、商業供需、攻城地形和非戰力城主建設，不可只換背景色。

## C. 公會攻城與城主

- 攻城戰三階段：情報與後勤、外圍多路線突破／城市節點控制、領主核心。
- 勝負看目標控制和任務，不只比擊殺數。
- 初始任期建議 7 天；每週一個攻城窗口，提前公告。
- 初期每公會最多同時治理一座城市，防止壟斷。
- 城主不能阻止非公會玩家進城、使用基本商店、打主線或挑戰 Boss。
- 初始城市服務稅 3%，允許 2%–4% 區間調整，結帳明確顯示。
- 稅池分配：50% 城市公共基金、30% 公會城庫、20% 城主綁定津貼。
- 城主津貼只能用於非戰力外觀、典禮和公共展示；全數為不可兌現 CRED，絕非 ICP 或現金。
- 城市基金／公會城庫是真正花在 NPC 系統建設與公共服務後才算 Sink；稅收轉帳本身只是重新分配。

## D. 最新裝備規則：永久保留

- **不設裝備耐久、不收修理費、不折舊、不因死亡掉裝、不強制維護。**
- 玩家裝備可以長期使用、收藏和展示。
- 歸屬感來源：取得來源、取得日期、Boss 擊敗紀錄、改造歷史、刻印組合、個人徽記、自訂名稱和使用里程碑。
- 玩家可以自行選擇交易或分解，但必須明確確認；系統不會暗中移除裝備。

## E. CRED 貨幣供給與通膨

- 主要貨幣 CRED；Supply Marks 和 Boss Echo Shards 為綁定資源；派系聲望是進度值；ICP 與 CRED 完全分離。
- Faucet 有限：任務一次性報酬、首次探索、有限城市懸賞、商隊護送、活動預算和有限 Boss 里程碑。
- 重複刷怪／Boss 不大量產 CRED，主要取得材料和綁定碎片。
- 真正 Sink：製作加工、插槽／刻印鑲嵌和拆卸、義體校準／重新專精、藥水彈藥與戰術裝置、已探索交通、商隊／倉儲、城市建設、攻城後勤、mock market 成交費和公寓／非戰力收藏。
- 不用死亡罰款、裝備折舊、離線租金或每日登入稅。
- 稅收移轉不是 Sink；只將錢支付給系統服務並從流通中移除才算 Sink。
- 每週監測 CRED Faucet／Sink、玩家餘額中位數與前 1% 集中度、物價、稀有物品生成量／存量、Boss 卡持有集中和城市財政。

## F. 稀有裝備與 Boss 卡供給

- 常見裝備是一般探索來源；精良主要來自精英；稀有來自高難區域／事件；傳奇來自 Boss／高難委託；神話 Boss 卡只來自特定高階 Boss。
- 不使用未經模擬的假精確掉率，不賣掉率，不暗中動態降低個別玩家的機率。
- 所有掉落表和版本公開；直接掉落低供給。
- 角色綁定 Boss 殘響碎片提供自用保底，不產生可交易卡，因此不會讓市場供給爆量。
- 可交易卡只由伺服器驗證的線上遭遇事件建立；離線掉落可自用但不可交易。
- 不保證市場價值、不宣稱 Boss 卡是投資。

## G. 目前開發狀態

- 上述均是 G0 設計規格，尚未實作。
- G1 原生 Android RPG Activity／Renderer、城市地圖、任務、戰鬥、Boss 尚未實作。
- 沒有實際攻城多人測試、城市稅收結算或經濟模擬數據。
- 沒有真實 NEON EDEN RPG 實機截圖；新 SVG 是設計資訊圖。
- 此階段未產生 ICP 收入，開發者收入模式仍為 X 推廣後玩家自願直接支持至開發者自有 ICP 錢包，不提供遊戲回饋、不代收、不抽佣。

## H. 新聊天必須先做什麼

先讀 `docs/NEXT_CHAT_PROMPT.md`、`docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md`、`docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md`、`docs/NEON_EDEN_SCREENSHOT_LOG.md`。固定只做 TANK5 Android，不做 PC 版、不破壞原 Switch Native。G1 工程盤點與雨港下層可玩垂直切片優先；六城、公會戰、經濟模擬後續分階段實作。每個階段更新首頁、進度、Master Prompt、UI spec、worklog、handover、next-chat prompt、screenshot log 和資訊圖，回讀驗證，附 commit／CI／artifact／真機證據。不把設計文件說成實際功能。


# H15-A. 2026-12-20 — 裝備永久保留的商人服務更正

行商師不提供玩家裝備修理或耐久恢復，因為遊戲沒有裝備耐久系統。舊章節提到「修理」或「維修」的裝備服務一律視為已被本節取代。商人仍提供補給、售賣藥水／裝備、鑑價、製作、改造、義體校準、刻印插槽處理、寄售、貨運和商隊服務。不得將裝備修理列入遊戲幣 Sink。


---

# H16. 2026-12-20 — G1-a Android 原生互動原型源碼盤點（最新狀態）

> **本節優先於此前 H14–H15 中任何「RPG G1 完全未實作／只有文件」的狀態敘述。** 目前已有第一版獨立 Android Canvas 原型；但完整垂直切片和真機驗收仍未完成。

## A. 查核基準
- Repository：UUPIECENO/tank5-native-optimizer
- Branch：tank5/9400e-g720mc12-foundation
- 查核 HEAD：29ff3d6a886df7c3f042031ef7ae9a145dd61d94
- Android package：dev.nxnative.android.tank5
- 最新工程盤點：[NEON_EDEN_ENGINEERING_AUDIT.md](NEON_EDEN_ENGINEERING_AUDIT.md)

## B. 已存在實際原始碼
- MainActivity.buildHome() 有 TANK5 Home 的 NEON EDEN 入口。
- Manifest 已註冊獨立 .NeonEdenActivity，橫向、exported=false。
- NeonEdenActivity.java 全螢幕建立獨立 NeonEdenCanvas，pause／resume／dispose 時保存小型本機狀態。
- NeonEdenCanvas.java 有 Canvas 雨港場景、4200×1800 世界、遠景視差、手動移動、鏡頭、簡單建築阻擋、觸控搖桿、互動／攻擊按鈕、D-pad／鍵盤／搖桿軸。
- 兩位固定 NPC：「霧雀」「季衡」；一個資料終端；一台簡化巡邏機械。
- 互動會將主線線索階段 0→1→2；攻擊會降低巡邏機械 health。
- SharedPreferences 保存位置、questStage、droneHealth。

## C. 程式源提交
- Activity entry：482167e4447f7f7012e8cb856584b1230cf30f65
- Activity screen-on fix：a516493ecc52c6536b90bfb28a3b04753fd8da58
- Canvas prototype：9dd5fd112ec28f2269d21bf7a2355bd01e83a0d0
- Multi-touch fix：f2eb0f9a9046a3e003038906b16cf8efbae30917

## D. 不可誇大的限制
- 佔位向量美術，未有正式 sprite／骨架動畫。
- 只有兩位 NPC，無日程／記憶／完整對話樹。
- 任務只推進兩個線索階段，沒有完整主線結局、支線或多解法。
- 簡化矩形碰撞，不是資料化 tile map。
- 巡邏機械沒有 AI 追擊／攻擊／階段，不是 Boss。
- 掉落只有訊息，不是背包物件。
- 商人只有台詞，沒有實際商品庫存、買賣、價格或交易。
- 無武器切換、潛行、駭入、職業／轉職、行商經營、刻印卡與玩家市場。
- 無音樂／音效／正式動畫、無完整存檔 schema。
- 沒有真實遊戲截圖，沒有 TANK5 真機驗收。

## E. CI 證據
- Run #23（50593888676）雖成功並有 artifact 17353201880，但其 source commit 早於 Canvas 原型，不能視為 prototype build。
- Run #25（50599797851）完整 APK workflow 被取消，沒有 artifact。
- Run #159（50599893340）查核時正停在 Build Android debug APK (UI and launcher integration)，最終狀態需再查。
- 尚無成功新 source APK artifact；不得把未完成 run 當成功。
- 沒有 TANK5 實機截圖或控制器驗收。

## F. G1-b 下一步
1. 先查 run #159 最終狀態；若取消／失敗，修正並重新跑最新 full-native APK。
2. 成功後記錄 artifact／hash／package／version／16KB。
3. 加 instrumentation／UI screenshot test，保存 emulator screenshot artifact。
4. 完成第三位 NPC、完整任務、正式地圖碰撞、背包／真掉落、敵人 AI 和 Boss。
5. 職業／行商／怪物卡／裝備／市場／六城／ICP 後續依里程碑逐步加入。
6. 每階段更新所有交接文件和 README；真機測試另列，不把 CI 當真機驗收。

## G. 新聊天必讀提示
下一個聊天先讀 docs/NEXT_CHAT_PROMPT.md、docs/NEON_EDEN_ENGINEERING_AUDIT.md、本 H16 和 docs/NEON_EDEN_SCREENSHOT_LOG.md。不要重寫已存在的 NeonEdenActivity／NeonEdenCanvas 入口；沿用並改善現有 prototype。第一優先是成功建置目前 source、加 emulator screenshot test 和把雨港下層第一個任務做完整。不要拿 run #23 的舊 artifact 當成包含原型的 build；要用新 source 成功 run 的 artifact。不要宣稱真機測試，除非有 TANK5 的實際測試證據。


---

# H18. 2026-12-20 — 城市轉蛋是純遊戲幣玩法，不是付費項目

使用者明確更正：六城各城市商城的轉蛋機，只消耗玩家正常遊玩取得的 CRED，**不是付費項目**。此節優先於舊交接中任何含糊的機率揭露／付費轉蛋描述。

硬規則：
- CRED 僅透過主線、支線、探索、打怪、Boss、職業任務、城市／公會活動及遊戲內經營取得。
- 不出售 CRED、抽數、轉蛋券或任何可換抽數的商品。
- 不允許 ICP／現金／信用卡／Google Play Billing／付費會員／付費通行證／付費禮包／商品贈券或其他直接間接付費換取 CRED、抽數、轉蛋券。
- 不因付費提高抽率、加速保底或增加抽數。
- 轉蛋只出外觀，不出戰力；城主分成是不可兌現 CRED，不是真實收入。
- 自願公開完整獎池、機率、保底、重複品兌換和抽取紀錄，作為玩家公平承諾。
- 數位發展部官方規範第六點針對付費取得機會型商品；主管機關處理注意事項指出非付費取得者得不揭露該項機率。官方來源：https://law.moda.gov.tw/LawContent.aspx?id=GL000018 、 https://www.gamerating.org.tw/Message/MessageView?GroupName=%E6%94%BF%E4%BB%A4%E5%AE%A3%E5%B0%8E&itemid=2530&mid=6&page=0
- 目前六城轉蛋程式未實作；本節為固定設計規則。

新聊天先讀 `docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md` 最新章節，再依 G1 原型狀態往下開發。

---

# H19. 2026-12-20 — 商人／診所支線原型、Full Native APK run #30 與純遊戲幣轉蛋規則

> 本節為最新接手狀態，優先於 H16 與 H18 中仍未更新的舊進度。新聊天先讀 docs/NEXT_CHAT_PROMPT.md、docs/NEON_EDEN_ENGINEERING_AUDIT.md 和 docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md。

## A. 使用者最後確認的轉蛋／強化貨幣原則

**城市轉蛋和裝備強化是純遊戲內 CRED，不是付費商品。**
- CRED 只由任務、探索、Boss、職業任務、活動和遊戲內經營取得。
- 不出售 CRED、轉蛋抽數、強化次數、轉蛋券、保護符或保底次數。
- 不接受台幣、信用卡、Google Play、ICP、其他加密貨幣或第三方代充。
- 不透過付費禮包、會員、付費通行證、首儲、訂閱、商品贈券等間接取得 CRED／抽數。
- CRED 不可兌換 ICP／現金、不上鏈、不橋接。
- 城主從轉蛋／NPC 商店取得的只有遊戲內 CRED 重新分配，不是 ICP／現金收益，不得額外增發。
- 轉蛋只出外觀，不出戰力。
- 開發者真實 ICP 支持仍為 X 推廣後玩家自願直接轉帳到開發者自有錢包，完全不和遊戲權益掛鉤。

## B. G1-a 最新實際原型程式

最新相關 source commit：e4be15319f1fb57324ef553c017efd9380914de2。
- MainActivity 有 TANK5 Home NEON EDEN 入口。
- 獨立 NeonEdenActivity／NeonEdenCanvas。
- 雨港下層 Canvas 世界、手動搖桿、D-pad／鍵盤／手把軸。
- 三位 NPC：霧雀、季衡、黎醫師。
- 霧雀主線線索與資料終端。
- 季衡有限庫存商店：醫療包 35 CRED、彈藥包 25 CRED、轉運票 60 CRED。
- 黎醫師診所補給支線：買醫療包交付，完成取得 55 CRED。
- 主線資料終端調查報酬 80 CRED；巡邏機械擊敗報酬 12 CRED。
- 急救包／彈藥消耗、CRED／庫存／任務／位置本機 SharedPreferences 保存。
- Canvas art 仍為佔位幾何圖；敵人尚無 AI/Boss；掉落不是正式 inventory item ID。

## C. Full Native APK run #30 成功（對應上面 source）

- Run：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048
- Run ID：50600319048；Job ID：156133624825；完整成功。
- Source commit：e4be15319f1fb57324ef553c017efd9380914de2。
- Artifact ID：17355757397，名稱 TANK5-Native-Optimizer-Full-APK。
- ZIP size：118,999,783 bytes；ZIP SHA-256：53ac425d8b3fb3288e5a66670b59d2c173255e75dcb6eef69cf8be39c3a1051e。
- APK size：142,093,874 bytes；APK SHA-256：ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da。
- package dev.nxnative.android.tank5；versionCode 100200；versionName 0.1.2；ARM64。
- CI 驗證：真實 on-device Prepare engine build；APK 內有 python.zip、tools.zip、version.txt、libnxpack.so 等；zipalign 16 KB、apksigner successful；16 個 ARM64 ELF PT_LOAD 全部 0x4000。
- 這是 Debug APK，不是正式 Release；沒有 TANK5 真機驗收或 screenshot artifact。

歷史 UI-only run #159（50599893340）以 fake pack engine 建置，不能作為最新 Full Native APK；run #160（50600319030）取消。

## D. 六城轉蛋／衣櫃／強化目前狀態

設計文件：[NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md](NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md)
- 六城各城市限定外觀池。
- CRED 只靠遊玩取得，沒有付費充值／抽數。
- 初始分配 40% 城市公共基金、25% 公會城庫、20% 城主綁定 CRED、15% 系統移除；需經濟模擬。
- 永久外觀衣櫃，登錄不消耗原裝備。
- +9 以上臨界強化有明示爆裂率；已登錄外觀保留。
- +9 以上成功出現薄型發光膜。
- **以上轉蛋、衣櫃、強化和城主分成尚未接入原生 Canvas。** 當前只有補給商店，不要把它描述為已經有轉蛋。

## E. 真機／畫面證據
- Run #30 Full Native build success，不是 TANK5 真機測試。
- 尚無 TANK5 真機啟動、商店操作、控制器、音訊、存檔長時間驗收。
- 尚無 NEON EDEN Android 執行後的 screenshot PNG artifact；Canvas 幾何畫面和 SVG 進度圖不能稱作正式遊戲截圖。

## F. 新聊天第一步
1. 先看 docs/NEXT_CHAT_PROMPT.md 和最新源碼。
2. 使用 run #30 APK 在 TANK5 真機測試。若已有同 package App，簽章不一致時不要盲目卸載或清資料；先保存現有存檔並處理安裝問題。
3. 加 instrumentation screenshot test，擷取雨港、NPC、補給商店、診所支線畫面；標示 emulator／真機。
4. 補任務完整度、地圖碰撞、inventory、敵人 AI／Boss。
5. 再實作 CRED-only 城市轉蛋、衣櫃和強化，不引入付費 CRED。


---

# H20. 2026-12-20 — 最終一致性核對、run #30 APK 基線與新聊天交接方式

> 這是目前最新交接節點。較早 H16 是 Canvas 初版兩位 NPC 的歷史快照；H19/H20 反映後續加入商店、診所支線、第三位 NPC 和 full-native APK run #30 的最新狀態。請勿把 H16 的當時狀態當成目前狀態。

## 1. 最新可驗證 source

- 最新相關 gameplay source commit：e4be15319f1fb57324ef553c017efd9380914de2。
- 最新原型範圍：三 NPC、季衡有限庫存補給商店、黎醫師診所補給支線、主線資料終端、簡易巡邏機械、CRED／藥包／彈藥／轉運票、小型 SharedPreferences save。
- 完整工程清單：docs/NEON_EDEN_ENGINEERING_AUDIT.md。
- 真實截圖索引：docs/NEON_EDEN_SCREENSHOT_LOG.md。

## 2. Run #30 Full Native APK

- Run：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048，success。
- Job：156133624825，完整步驟成功。
- Artifact：17355757397，TANK5-Native-Optimizer-Full-APK。
- ZIP size：118,999,783 bytes；ZIP SHA-256：53ac425d8b3fb3288e5a66670b59d2c173255e75dcb6eef69cf8be39c3a1051e。
- APK size：142,093,874 bytes；APK SHA-256：ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da。
- Package：dev.nxnative.android.tank5；versionName 0.1.2；versionCode 100200；ABI arm64-v8a。
- 驗證通過：真實 Prepare engine、pack 資產、16 KB zipalign、apksigner、16 個 ARM64 ELF PT_LOAD alignment 0x4000。
- Debug APK；尚未 TANK5 真機驗收；無 emulator／TANK5 真實 screenshot PNG artifact。

## 3. 最新使用者確認的遊戲貨幣界線

六城轉蛋、裝備強化、保護材料、城主津貼全部使用正常遊玩取得的 CRED，不是付費項目。永不出售 CRED／抽數／強化／防爆材料，不可用台幣／信用卡／Google Play／ICP／其他 token 或付費禮包／通行證間接取得；CRED 不可兌換 ICP／現金、不上鏈。城主分成是遊戲內 CRED 重分，不是真實收益。開發者 ICP 收益只來自 X 推廣後玩家自願直接轉帳開發者自有錢包，沒有任何遊戲權益回饋。

## 4. 真實圖片狀態

- 原型 source 有 Canvas HUD、NPC、商店和診所支線。
- 目前沒有 App 執行後的 screenshot PNG artifact，也沒有 TANK5 真機截圖。
- 進度 SVG 是資訊圖，不能當作遊戲畫面。
- 下一階段第一項是成功啟動 run #30 APK，擷取 emulator／TANK5 真實畫面，記錄 source commit、APK version、裝置、解析度、測試步驟和 SHA-256。

## 5. 新聊天如何接手

使用者只需在新聊天貼入以下文字即可，不需要重新解釋產品需求：

> 請接手 GitHub 專案 UUPIECENO/tank5-native-optimizer，唯一開發分支 tank5/9400e-g720mc12-foundation，Android package dev.nxnative.android.tank5。先完整讀取 docs/NEXT_CHAT_PROMPT.md、docs/NEON_EDEN_ENGINEERING_AUDIT.md、docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md、docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md、docs/NEON_EDEN_SCREENSHOT_LOG.md 和 docs/CHATGPT_HANDOVER.md 最新 H20。只做 8849 TANK5 Android，不做 PC；保留原 Switch Native／Peanuts Native。
>
> 最新 source 已有獨立 NeonEdenActivity／Canvas、雨港手動移動、霧雀／季衡／黎醫師三位 NPC、季衡有限庫存補給商店、黎醫師診所補給支線、CRED／醫療包／彈藥／轉運票和小型本機存檔。對應 Full Native APK run #30 成功（run ID 50600319048，artifact ID 17355757397，source commit e4be15319f1fb57324ef553c017efd9380914de2）。它是 Debug APK，沒有 TANK5 真機驗收，也沒有遊戲實際 screenshot PNG。
>
> 第一階段先用 run #30 APK 在 TANK5 真機驗收，再加 emulator instrumentation screenshot tests，擷取雨港、三位 NPC、商店和診所支線真實畫面並上傳 Actions artifact；模擬器和真機分開標示。之後完成 15–25 分鐘主線／多支線／多解法、正式 inventory、地圖碰撞、敵人 AI 和 Boss。
>
> 硬性遊戲規則：玩家手動探索、不做自動尋路／掛機；職業經劇情導師與轉職試煉解鎖，含行商師；裝備沒有耐久／修理／折舊／死亡掉落；怪物 Bio-Trace 卡和 Boss 卡稀有；六城公會攻城與城主制度；六城轉蛋和 +1 至 +12 強化只使用遊戲內賺取的 CRED，絕不出售 CRED／抽數／強化次數／保護符，也不接受台幣、Google Play、ICP 或任何間接付費。城主分成只是 CRED 重分，不是真實收益。開發者 ICP 收益只透過 X 推廣後玩家自願直轉開發者自有錢包，無遊戲權益回饋。
>
> 每個聊天階段都必須更新 README、Progress、Master Prompt、UI Spec、Worklog、Handover、NEXT_CHAT_PROMPT、Screenshot Log 和資訊圖。只報告真實程式／CI／真機結果；不把概念圖當實機圖，不把 CI success 當真機測試，不把規格當已實作。


---

# H21. 2026-12-20 — 新聊天接手核對、G1-a 原始碼與使用者決策總整理

> 本節是最新 H21 權威接手節點。舊 H20 及更早章節保留為歷史。新聊天先讀 docs/NEXT_CHAT_PROMPT.md；如果舊文件寫「RPG Activity／Renderer 尚未實作」，那是早期記錄，已被 H19／H20／本節更新。注意：目前已有原生 Activity 與 Canvas prototype，但還不是完整遊戲引擎或完成品。


**隱私狀態補充：** H21 查核時 repository visibility 為 Public，任何人都可能讀取公開原始碼／文件。未經使用者明確授權不可自行改成 Private；改 Private 也不會收回已公開 forks 或下載副本。絕不可在公開文件放入私鑰、助記詞、token、keystore 或未驗證收款字串。
## 1. 本次真實查核基準

- Repository：UUPIECENO/tank5-native-optimizer
- 唯一工作分支：tank5/9400e-g720mc12-foundation
- 本次 H21 文件整理前 Branch HEAD：120f1244461a32fd644ed3078881958c44556209
- 最新 gameplay source commit：e4be15319f1fb57324ef553c017efd9380914de2
- 最新 Full Native APK：run #30，ID 50600319048，Job 156133624825，status success。
- Artifact：17355757397，ZIP SHA-256 53ac425d8b3fb3288e5a66670b59d2c173255e75dcb6eef69cf8be39c3a1051e。
- APK SHA-256 ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da；APK 142,093,874 bytes；package dev.nxnative.android.tank5；version 0.1.2／versionCode 100200／ARM64 Debug。
- Run #30 的步驟確認真實 Prepare engine、pack assets、16 KB zipalign、apksigner 與 16 個 ARM64 ELF PT_LOAD 16 KB alignment 成功。
- 這不是 Release，也沒有 TANK5 真機驗收。無 emulator screenshot artifact，無 TANK5 PNG。

## 2. G1-a 原型程式已存在的真實功能

讀取工作分支實際原始碼：
- android/app/src/main/java/dev/nxnative/android/MainActivity.java
- android/app/src/main/java/dev/nxnative/android/NeonEdenActivity.java
- android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java
- AndroidManifest.xml
- docs/NEON_EDEN_ENGINEERING_AUDIT.md

確認：
- MainActivity 有 NEON EDEN 入口。
- 獨立 NeonEdenActivity，全螢幕、pause／resume／dispose，不重用 Switch GameActivity。
- NeonEdenCanvas 約 4200×1800 虛擬雨港下層世界，有手動移動、鏡頭、簡易阻擋、雨景、HUD 和觸控／D-pad／鍵盤／手把輸入。
- NPC 霧雀、季衡、黎醫師；霧雀主線線索，季衡有限庫存商店，黎醫師診所補給支線。
- 資料終端、簡易巡邏機械與玩家攻擊。
- 商店商品：醫療包 35 CRED、彈藥包 25 CRED、街區轉運票 60 CRED；限量庫存。
- 診所支線完成 +55 CRED；主線終端調查 +80 CRED；巡邏機械原型回收 +12 CRED。
- 生命、急救包、彈藥、轉運票、CRED、位置、任務、商店庫存有 SharedPreferences 原型存檔。
- Canvas 目前仍是幾何佔位畫法；沒有精細正式 sprite／角色動畫／正式音樂聲效、完整地圖、敵人 AI 或 Boss。沒有正式物品 ID／完整背包資料庫。

## 3. 尚未實作的內容

以下均是設計規格，不能寫成已上線：
- G1-b 15–25 分鐘完整主線與多支線、多解法後果、NPC 日程／關係、完整街區。
- 正式 renderer／高品質原創 sprite／動畫／環境音／戰鬥音樂。
- 完整近戰／槍械／駭入、義體、掩體、敵人 AI／Boss 機制。
- 劇情職業轉職、行商師跨區域商隊與補給艙。
- Bio-Trace 怪物卡、稀有 Boss 卡、正式裝備插槽、交易市場。
- 六城、城市 Boss、公會攻城、城主商店服務稅和城主財政。
- 六城 CRED 外觀轉蛋、永久衣櫃、+1～+12 強化、+9 爆裂及發光薄膜。
- Internet Identity、Canister、好友、公會、全球事件、Ledger 商城和真實 ICP 交易。
- Emulator screenshot、TANK5 真機圖片與操作驗收。
- 目前無任何遊戲 ICP 收入。

## 4. 使用者最終決策彙整

### 2D 賽博龐克開放城市
以 Cyberpunk 2077 的城市沉浸、自由角色構築、任務密度、生活感與戰鬥體驗作為標竿；作品內容必須是完全原創，不做原作資產轉換或複製。只做 Android 手機，離線主線可玩。

### 探索、職業、商人
玩家自行探索，不一鍵自動走路、不自動尋路跑任務、不掛機。職業透過導師和劇情任務轉職；行商師能在城市／郊區／Boss 外圍／高階區域販售藥水、彈藥、裝備、材料、情報、交通和撤離用品，並管理商隊。

### 怪物卡、裝備、交易
每種怪物特色 Bio-Trace 卡，Boss 卡極稀有，可裝備鑲嵌並形成流派。玩家市場先用不可兌現 CRED mock market 和伺服器權威驗證；真實 ICP 市場與佣金暫緩。稀有掉落必須低且透明。

### 六城、公會戰、城主
六城各有主題和城市 Boss。公會可攻城、佔領城市，初始治理期 7 天。城主可取得 NPC 商店服務稅與城市轉蛋的綁定 CRED 分配，不能兌換 ICP／現金。服務稅分配與轉蛋 CRED 分配是兩條不同經濟流。

### 裝備與貨幣
裝備沒有耐久、修理、折舊或死亡掉落。所有裝備可以永久收藏；外觀登錄不消耗原裝備。+9 以上強化可爆裂目前單件，已登錄外觀保留；成功後有薄型發光膜。

**CRED 是正常遊玩取得的純遊戲幣，不是付費項目。** 不出售 CRED／抽數／券／強化／防爆材料，不接受台幣、信用卡、Google Play、ICP、其他代幣或任何間接付費。CRED 不可兌現或上鏈。城市轉蛋只出外觀；公開獎池、機率、保底與重複兌換。

### ICP 收益
現階段主要模式是 X 推廣遊戲，喜歡的人自願直接把 ICP 轉給開發者本人控制的錢包；不經遊戲代收、不託管、不代轉、不抽佣，也不給遊戲內權益回饋。收款地址尚未核驗，不得公開或從舊訊息抄入 repo。玩家交易佣金是長期研究，不是目前已落地收入。不能保證收益。

## 5. 文件一致性修正

本 H21 階段會更新：
- docs/NEXT_CHAT_PROMPT.md：重寫為唯一獨立接手提示詞。
- docs/NEON_EDEN_PROGRESS.md：按 source／CI／screenshots／device／online／revenue 分開列狀態，避免 Run #23 被誤當最新 APK。
- docs/NEON_EDEN_SCREENSHOT_LOG.md：確認 HUD／商店等原型 UI 程式已存在，但 screenshot PNG 仍然沒有。
- docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md：加入 H21 最新方向與硬性決策覆蓋。
- README.md：首頁入口連往 H21 提示詞和進度。
- 新增 H21 Worklog。
- 本階段不新增 gameplay code、不新建 APK，也不宣稱真機測試。

## 6. 下一聊天第一個工程目標

先建立可重現的 Android emulator instrumentation／UI screenshot test，產生雨港、HUD、三位 NPC、季衡商店、黎醫師支線的真實 PNG 和 Actions artifact；同時檢查 Gradle／Activity／renderer 選型。之後把現有 prototype 提升成真正的 15–25 分鐘開放城市任務切片，保留 Switch Native 核心。

必讀 docs/NEXT_CHAT_PROMPT.md，再讀 docs/NEON_EDEN_ENGINEERING_AUDIT.md、docs/NEON_EDEN_PROGRESS.md、docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md、docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md、docs/NEON_EDEN_CITY_GACHA_ENHANCEMENT_WARDROBE.md、docs/NEON_EDEN_SCREENSHOT_LOG.md 和本文件。

## 7. H21 交接結論

**目前遊戲不是零進度：G1-a 原生互動原型存在，Run #30 完整 APK CI 成功；但完整 G1-b、正式美術、真實遊戲截圖、TANK5 真機驗收、ICP 連線和收益都未完成。** 下一聊天必須從這個事實開始，不可重新回到只有企劃的假設，也不可把早期 prototype 說成成品。


---

# H24. 2026-12-20 — 六城住宅、ICP 官網付款與房產功能解鎖

## 使用者最新決策
每座城市需要有住宅區，玩家可透過官網登入帳號並以 ICP 購買住宅，購買後啟用該城特色功能。此功能要成為遊戲長期收入來源之一。

## H24 設計決策
- 六城各有永久私人住宅系列，每個 Principal 每城最多持有一套主要房產。
- 雨港海霧浮棧寓／港灣生活台；鐵潮熔芯工坊宅／機械工坊展間；冠霧鏡面雲廈／全息檔案館；玻璃庭共生溫室居所／私人花圃；灰潮社區宅／社區生活廳；失訊地下情報室／零訊記憶劇場。
- 住宅購買使用 ICP，一次性永久帳號權益；角色死亡、繼承者重建和零界噴裝都不會失去房屋。
- 免費公共旅舍仍提供必要基本功能，未購屋玩家可完整遊玩。
- 住宅只增加生活、收藏、社交、探索紀錄和非戰力互動；不加戰力、Boss 掉率、稀有掉落、CRED 產出、PvP 視野、攻城分數、商隊收益或交易稅率。
- 房屋不收租金、耐久、修理或強制維護費；首版帳號綁定、不轉售、不鑄 NFT、不做房產炒作。
- 建立 NEON EDEN Nexus 官網，規劃 II 登入、錢包連接、ICP 付款、Ledger 交易核驗、房屋權益、角色復歸、資產履歷和客服中心。
- Internet Identity 登入與錢包簽署是不同功能；II 依 app origin 可能產生不同 Principal，官網與 Android 必須有 canonical identity origin 或安全帳號連結並實測。
- 首版逐筆付款，玩家用自持錢包簽署，Canister／後端核對 ICP Ledger 實際 block 後才啟用權益；個人 ICP 預存 subaccount 延後到資產保管及台灣法律審查後。
- Google Play 數位商品支付與 Direct APK ICP 網站支付分流，正式上線前核對最新政策。
- 台灣《虛擬資產服務法》已於 2026-07-22 公布；截至 2026-12-20 官方法規資料庫仍顯示尚未施行、施行日期待行政院另定。真正提供 ICP 儲值、保管、提款或市場服務前需法律意見。

## H24 新增文件
- docs/NEON_EDEN_HOUSING_DISTRICTS_ICP.md
- docs/NEON_EDEN_CHARACTER_LIFECYCLE_REVIVAL.md
- docs/NEON_EDEN_ASSET_LEDGER_SECURITY.md
- docs/NEON_EDEN_SIX_FACTIONS_PVP_HIDDEN_CLASS.md
- assets/neon-eden-housing-districts.svg
- docs/WORKLOG/2026-12-20-neon-eden-h24-housing-icp-design.md

同步更新：README、NEXT_CHAT_PROMPT、NEON_EDEN_PROGRESS、NEON_EDEN_AFTERLIGHT_MASTER_PROMPT、GAMEPLAY_SYSTEMS、SIX_CITIES_SIEGE_ECONOMY、TANK5_CYBERPUNK_UI_SPEC、SCREENSHOT_LOG。

## 實作狀態
H24 是規格與交接文件階段。**沒有建立官網、沒有部署 Canister、沒有 Internet Identity／ICP 收款整合、沒有住宅遊戲內 UI、沒有新增 Android gameplay source、沒有新 APK、沒有真實付款或實機截圖。** H21 G1-a 原型和 Run #30 APK 狀態仍是目前可驗證程式基線。

## 下一步
1. 審查 repository 是否已有 ICP／dfx／Motoko／Rust backend 目錄及 CI。
2. 建立住宅 entitlement、付款 order、角色復歸和 asset ledger 的型別與狀態機。
3. 用 local replica／測試 Ledger 驗證逐筆付款、重複 block 防重放和權益單次兌換。
4. 建立 Nexus 官網視覺原型，驗證 II Principal 在網站與 Android 的一致性。
5. 建立六城住宅 UI 原型及可互動家園場景，最後才接主網收款。
6. 真實收 ICP 前確認《虛擬資產服務法》最新施行狀態、台灣網路遊戲契約、消費者退款與 Google Play 分流。

**H24 結論：住宅和 ICP 收入成為正式產品方向，但目前只有設計和文件，沒有真實收款或房屋功能。**


---

# H25. 2026-12-20 — 交界廢都、動態安全區、第七份無主委託與 ICP 合規營收

## 使用者最新世界規則
- 神機錯亂者住宅不屬六城領土，位於六城之間的中央中立城市。
- 中央城市名稱：交界廢都 Eclipse Junction。
- 中央城唯一安全區是回火廢場；主線大 Boss 重組／重生期間開啟安全。Boss 被六城勢力擊殺後安全解除，中央城全面 PvP；下一輪 Boss 重組重新開啟安全。
- 房屋、住宅內部、店舖和道路都不是安全區；購屋不能免戰或防噴裝。
- 隱藏職業要求從六城出生地保持未完成一般職業轉職，親自手動直闖大 Boss 核心，找到無標記的「第七份無主委託 Contract Zero」並完成試煉。

## H25 原創世界命名
- 中央主線 Boss：原初機神・零心 The First Engine: ZEROHEART。
- 神機錯亂專屬住宅：失序居留帶 The Unmoored Quarter；先完成 Contract Zero 取得身份，再以帳號權益購買。
- 「神機錯亂者」是最新官方職業稱呼；舊文件的「零界行者」只是早期暫名，程式／UI 不可混用。
- 中央城唯一動態安全區：回火廢場。住宅不是安全區。

## ICP 收益合規方案
- 明確拒絕以改名儲值、捐款偽裝商品、境外網站、人頭錢包、拆單或代收方式規避法律。
- 早期預設路線：官網透過合規法幣支付銷售住宅／角色服務；營運者完成履約、費用與稅務後，以自身資金透過當時合法可用的合規虛擬資產服務商買入 ICP，轉入營運者自有 treasury wallet。
- 玩家商品直接 ICP 付款，只在台灣律師書面判斷實際流程的法規分類、必要資格及平台規範後才啟用。
- 首版不做玩家 ICP 預存、代管、交換或提款。
- 無對價自願 ICP 支持可獨立列出，不附帶住宅、角色、道具、CRED 或任何遊戲權益，不能用捐款包裝商品銷售。
- Google Play 版遵守 Play Billing；Direct APK／官網付款分流，不能用外部網站規避 Play policy。
- 台灣《虛擬資產服務法》於 2026-07-22 公布，法規資料庫當前標示施行日由行政院另定；行政院 2026-12-18 表示預計 2027 Q1 上路。正式施行日期仍要以後續行政院公告為準。

## H25 新增文件
- docs/NEON_EDEN_ECLIPSE_JUNCTION_NEUTRAL_CITY.md
- docs/NEON_EDEN_ICP_REVENUE_COMPLIANCE_PLAN.md
- assets/neon-eden-eclipse-junction-state.svg
- docs/WORKLOG/2026-12-20-neon-eden-h25-neutral-city-compliance.md

同步更新：docs/NEON_EDEN_SIX_FACTIONS_PVP_HIDDEN_CLASS.md、docs/NEON_EDEN_HOUSING_DISTRICTS_ICP.md、docs/NEON_EDEN_CHARACTER_LIFECYCLE_REVIVAL.md、docs/NEON_EDEN_ASSET_LEDGER_SECURITY.md、docs/NEXT_CHAT_PROMPT.md、docs/NEON_EDEN_PROGRESS.md、docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md、docs/NEON_EDEN_GAMEPLAY_SYSTEMS.md、docs/NEON_EDEN_SIX_CITIES_SIEGE_ECONOMY.md、docs/TANK5_CYBERPUNK_UI_SPEC.md、docs/NEON_EDEN_SCREENSHOT_LOG.md。

## H25 實作狀態
H25 完成世界、遊戲規則、收入方案與交接文件更新；沒有新增 Android gameplay source、官網程式、ICP Canister、真實付款、APK 或新實機截圖。交界廢都、Boss state machine、Contract Zero、神機錯亂住宅、ICP 付款均未實作。

## 下階段工程順序
1. 建立 central city world map／zone flags／Boss cycle state machine 型別與單元測試。
2. 加入回火廢場唯一安全區的權威狀態轉換與客戶端視覺警示。
3. 建立 Contract Zero 任務狀態機和六城不同出生線索；要求未轉職狀態、手動探索與 Boss 核心觸發。
4. 建立神機錯亂角色 state 與每次死亡最多噴一件穿戴裝備的伺服器權威流程。
5. ICP canonical asset ledger 先本機／local replica 測試；官網先做 mock UI，不接主網資金。
6. 收款前取得台灣律師書面意見並完成消費者契約、退款、稅務、Play／Direct APK 分流。

**H25 結論：中央中立城成為六城以外的 PvP／主線 Boss 核心；神機錯亂者住宅在中央城且不提供安全；ICP 收益改為合法可持續路線，不使用規避監管的包裝。**


---

# H28. 2026-12-20 — Global progression 解鎖 Local 生活活動與每日收益

## 使用者最新決策
全球鏈上大世界的冒險、互動、職業轉職、提升等級和裝備收集，應該使本地世界可做的事情與收益增加。本地派工仍然像 Pi 一樣 24 小時點一次。

## H28 正式規則
- 採用雙向體驗、單向經濟：Global → Local 解鎖活動和本地收益；Local → Global 永遠不能把本地經濟或角色成長變成全球權益。
- 全球職業解鎖專屬本地派工：Breaker 機械工坊、Signalist 訊號校準、Ghost 夜間遺跡調查、Interface 共生溫室研究、Merchant 城際商隊、Glitched 異常研究。
- 全球 Boss 勝利至少一次解鎖本地零心記憶研究。
- 全球裝備精通 tier 1–4 解鎖本地工坊圖樣、裝備材質研究、住宅展示；不複製鏈上原裝備、asset_id、數值或交易權。
- 全球角色等級分段提升本地每日派工：Lv.1–9 = 20、Lv.10–24 = 22、Lv.25–49 = 24、Lv.50–79 = 26、Lv.80–100 = 28 Local CRED／24h。普通材料各階段 +1，最高 +4。
- 每帳號一個派工週期。第一次點擊開始 24 小時；時間到後再次點擊領取上一輪並開始下一輪；缺席多日只領一輪。
- 本地 CRED 永遠不可交易、兌 ICP、轉 World CRED 或上鏈。本地裝備、卡片、寵物、任務、故事、等級、Boss 結果也不能同步成全球資產。
- 只有無經濟價值的純外觀偏好可以由本地同步到帳號。
- LocalProgressionBenefits 必須由已驗證的權威全球 profile snapshot 建立；它本身是規則計算器，不是簽章驗證器。

## H28 程式與測試
- 新增 android/app/src/main/java/dev/nxnative/android/LocalProgressionBenefits.java。
- 更新 LocalIdleEconomy.java，加入職業專屬工作和 Boss 記憶研究工作。
- 更新 HybridEconomyRulesJvmTest.java，測試收益階梯、職業限制、Boss 解鎖及不能鑄造全球資產。
- 更新 Full Native APK workflow，把 LocalProgressionBenefits 加入 javac/JVM tests。
- 新增 docs/NEON_EDEN_LOCAL_ONLINE_HYBRID_ARCHITECTURE.md、docs/NEON_EDEN_LOCAL_SAVE_SECURITY.md、assets/neon-eden-global-local-progression.svg、H28 worklog。
- 同步更新 NEXT_CHAT_PROMPT、Progress、Master Prompt、Gameplay Systems、UI Spec、Screenshot Log。

## H28 實作邊界
已新增 Java domain rules 與 JVM tests，尚未接上全球 account snapshot API／簽章驗證、派工 UI、工坊場景、LocalSaveVault 的既有遊戲存檔整合或 ICP Canister。不能把它們稱為完整上線功能。CI 仍須回報實際執行結果。

## 下一步
1. 查看 Full Native CI 的 JVM 測試和 Gradle APK build；失敗即修正。
2. 實作權威 global profile snapshot endpoint／簽章驗證；無效或離線時使用 Starter tier，不信任本地填寫的 global level。
3. 接入本地派工 UI：一個 24 小時按鈕、工作類型、倒數、Local CRED 收益階級和材料回報。
4. 接入職業生活活動、Boss 記憶研究、裝備精通工坊圖樣與住宅展示。
5. 把 AndroidLocalSaveVault 接到實際 RPG save flow，保留備份／遷移和安全回復。
6. 仍未建立 ICP Canister 或全球伺服器，下一步要先建立資料模型與 local replica tests。

**H28 結論：全球冒險越深入，本地生活越豐富；但本地資產永遠不能反向鑄造全球價值。**


---

# H29 交接 — 本地生活台、24 小時派工與加密存檔接入

## 本階段真實新增
- 新增 `LocalDispatchLedger.java`，保存一個帳號級本地派工週期、工作類型、本地 CRED、素材數量和 revision。
- 更新 `LocalIdleEconomy.State.restore`，支援從加密 payload 還原活動週期。
- 更新 `NeonEdenCanvas.java`：HUD 派工入口、觸控／手把 Start／Menu、三張工作卡、倒數進度條、Local CRED／素材餘額、領取與續派工。
- 更新 `AndroidLocalSaveVault.java`：新增 slot API，各本機用途獨立檔案；仍使用 Android Keystore AES-GCM、AtomicFile 和 noBackupFilesDir。
- Canvas 原有 SharedPreferences 劇情存檔遷移為 `story_world` 加密 slot；派工帳本為 `daily_dispatch`。只有 encrypted write 成功後才清除舊明文 SharedPreferences。
- 更新 `HybridEconomyRulesJvmTest.java` 測試一輪開始、滿 24 小時領取、材料和 CRED、序列化還原、時間倒退和損壞 payload。
- 更新 Full Native workflow 將 LocalDispatchLedger 加入 JVM tests。

## H29 功能規則
- 三種 Starter 工作：拆解回收（4 廢料）、屋頂共生菜園（4 共生草藥）、街區補給跑腿（2 補給印記）。
- 初階 20 Local CRED／24h；第一次點擊開始不發獎，24 小時後再次點擊只領一輪並開下一輪；缺席多日不補發。
- Global → Local progression model 尚未接入權威線上 profile，面板目前明示 Starter only；勿將全球收益階梯宣稱已經生效。
- 本地所得不可交易、兌 ICP、轉 World CRED、上鏈或創造全球資產。

## 安全限制
- Android Keystore AES-GCM + AtomicFile 提高本地檔案防竄改能力，不可宣稱防住 Root／Hook／記憶體修改／App patch／回放／前推時間。
- 派工使用本機 wall clock，偵測已記錄的時間倒退；離線無可信全球時間，這個計時只適用純本地不可交易資源。
- 目前沒有新的 APK、H29 CI 成功、Emulator PNG、TANK5 真機驗收或 ICP Canister。
- H28 quick validation run #317 的 commit 是 `381cd9df`，不能當 H29 測試證據。

## 本階段檔案
- `android/app/src/main/java/dev/nxnative/android/LocalDispatchLedger.java`（新）
- `android/app/src/main/java/dev/nxnative/android/LocalIdleEconomy.java`
- `android/app/src/main/java/dev/nxnative/android/AndroidLocalSaveVault.java`
- `android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java`
- `android/app/src/jvmtest/java/dev/nxnative/android/HybridEconomyRulesJvmTest.java`
- `.github/workflows/tank5-native-apk.yml`
- `docs/NEON_EDEN_LOCAL_DISPATCH_IMPLEMENTATION.md`
- `assets/neon-eden-local-dispatch-panel.svg`

## 下一階段
1. 查 H29 quick validation 和 Full Native APK workflow 的新 run。
2. 修正 CI 失敗，下載核驗 H29 APK；不以 quick fake pack UI build 代替 Full Native APK。
3. 加 Emulator instrumentation + PNG artifact。
4. 建權威 Global profile API／Canister，驗證後才提供職業、等級、Boss 和裝備精通到本地派工。
5. 繼續完成 G1-b 真正可玩的主支線，保留原有 TANK5 Native 功能。

### 可直接貼到新聊天的接手提示詞
接手 NEON EDEN：AFTERLIGHT／TANK5 Android 專案。請先讀 `docs/NEXT_CHAT_PROMPT.md`、本文件最後的 H29 區塊、`docs/NEON_EDEN_PROGRESS.md` 及 `docs/NEON_EDEN_LOCAL_DISPATCH_IMPLEMENTATION.md`。唯一工作分支 `tank5/9400e-g720mc12-foundation`。先核對分支 HEAD 和 H29 Actions。H29 新增本地派工 UI、LocalDispatchLedger、AndroidLocalSaveVault slot、story_world encrypted save migration，Global profile API 尚未接入，Starter-only，CI／APK／截圖狀態需以新 run 查核。不可聲稱已真機測試，不可把本地 CRED 或本地修改同步成任何鏈上資產。只開發 Android，不破壞 Switch Native 原有功能，使用繁體中文、直接透過 GitHub 修改，不要求使用者手動改碼。


## H29 CI 即時進度 — Full Native run #62

- URL：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50607879802
- Source commit：`689bfab2be71772e8cc836acfb5b48bb70474140`
- 已成功：Android SDK／NDK、native prerequisites、fontTools、TANK5 hardware + NEON EDEN JVM validation（包括 H29 派工帳本／24 小時／加密 payload tests）、真正 on-device Prepare engine build。
- 最後查詢時完整 Android Gradle APK build 正在執行，package verification 與 artifact upload 尚未完成。
- 因此目前狀態應標示「H29 JVM tests + Prepare engine passed；Full APK pending」，不是 APK completed。
- Quick workflow #318–#320 cancelled 由同 branch push concurrency 引起；不能把取消當成測試失敗。


## H29 Full Native 建置修正狀態（2026-12-20）

- 上一輪 Full Native [run #62](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50607879802)（source `689bfab2be71772e8cc836acfb5b48bb70474140`）已通過 H29 JVM rules tests 與真正 Prepare engine build，但在 `compileDebugJavaWithJavac` 因 `NeonEdenCanvas` 呼叫未定義的 `resourceDisplayName(Resource)` 失敗；沒有 APK artifact。
- 已修正為現有 `dispatchResourceName(Resource)`，修正 source commit：`0ea848ace13dd740631040017ac58488535cdc69`。
- 新 Full Native [run #63](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206) 使用修正後 commit；已再次通過 Validate TANK5／NEON EDEN JVM tests，Prepare engine build 成功。
- **最後查詢時完整 Android Gradle APK build 正在執行中**；APK verification 與 artifact upload 尚未完成。不要將其描述為已成功或已可下載。
- Emulator screenshot 與 TANK5 真機測試仍未完成。


### H29 編譯修正記錄

- Gradle error：`NeonEdenCanvas.java:957` 找不到 `resourceDisplayName(Resource)`。
- 根因：呼叫名稱與同檔已定義的 `dispatchResourceName(Resource)` 不一致。
- 修正提交：`0ea848ace13dd740631040017ac58488535cdc69`，只更正方法呼叫，不刪除既有功能。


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

# H30 交接 — 六城城主 Boss 流亡、隨軍反攻、返城與全陣營均分

本階段規格與原始碼：
- `CityLordExileProgression.java`：六城首次流亡、六位全流亡後開公會反攻、原城主 Boss NPC 加入神機錯亂者攻擊方、反攻失敗撤回、成功返城恢復 Boss／城主身分、全陣營 CRED 淨收益平均分配。
- `CityLordExileProgressionJvmTest.java`：測試六城門檻、Guild faction guard、NPC ally、failed siege retreat、successful return、faction-wide dividend equal share、carry remainder、idempotency、stale／cross-world events。
- 新增完整規格：[NEON_EDEN_CITY_LORD_RETURN_AND_FACTION_REVOLT.md](NEON_EDEN_CITY_LORD_RETURN_AND_FACTION_REVOLT.md)。

使用者確定流程：六城原城主 Boss 首次被攻陷後逃到中央城 ZEROHEART，移植科技並開隱藏區；六位全流亡才開神機錯亂者公會反攻；反攻時原城主 Boss NPC 與神機錯亂者並肩作戰；成功後同一原城主回城恢復 Boss／城主身分；失敗則撤回中央城；奪回城市的淨 CRED 由全體合資格神機錯亂者帳號平均分配，不限參戰公會。

技術狀態：H30 Java domain model + JVM test 已提交並觸發 Full Native CI。該測試尚未確認最終成功；多人攻城、Boss AI、Guild/Principal 服務、Canister、Treasury／Dividend 與 UI 都尚未實作。CRED 是遊戲內貨幣，不是 ICP 或現金，不可提領。

下一步先驗證 H30 CI，再建立原城主 Boss ally battle profile、攻城流程事件，以及全球會員快照與分紅 Canister。


---

# H31 交接 — 視覺方向、六城特色職業與生活技能

新增正式規格：docs/NEON_EDEN_VISUAL_DIRECTION_SIX_CLASSES.md（commit ba9c4bb98d23f0c954c006f26ccd58ccae3ada46）。

使用者確認：創角只有肉身人類；轉職才新增職業義肢改造；六城職業需導師任務與試煉；轉成別城特色職業必須偷渡到該城完成特殊轉職任務；神機錯亂者只能由未轉職、未改造的肉身人類在中央 ZEROHEART 接取，已轉職者不能；過度改造帶來強大戰力與神經失序／瘋狂風險，並沿用既定死亡懲罰。

H31 六城職業：
- 雨港：潮汐游擊者 Tidal Skirmisher。
- 鐵潮：熔爐破陣師 Forgebreaker。
- 冠霧：稜鏡滲透師 Prism Infiltrator。
- 玻璃庭：共生調律師 Symbiote Weaver。
- 灰潮：灰燼守望者 Ashwarden。
- 失訊：回聲編織者 Echo Binder。
- 隱藏：神機錯亂者 Null Wraith。

每個職業有三條技能樹、專屬義肢和生活專長；生活技能可跨職業培養。正式視覺方向為手繪像素細節＋高品質 2D 光影、2D 斜俯視／等角 2.5D、夜藍黑／電光青／紫色異常／琥珀提示／珊瑚紅危險 HUD。

重要：H31 規格不是功能完成。當前已知可玩內容仍以 G1-a 雨港 Canvas 與 H29 本地派工為準；六城正式素材、六職業技能、義肢動畫、中央城、多人公會反攻均未完成。生成式概念圖不得稱為實機截圖。

下一步：核對 H30/H31 CI，盤點 Android RPG 現有原始碼與資產，完成雨港 G1-b 一個可操作垂直切片，並持續同步 README／Progress／Next prompt／Worklog。


# H32 交接補充 — 純 2D 與瑪奇式生活世界（2026-12-20）

## 本階段專案盤點
- 專案分支基準：`tank5/9400e-g720mc12-foundation`；H32 規格 commit `88a3f4b1a65661b35be724e280a777b28e168427`。
- 入口：`MainActivity` → `NeonEdenActivity` → `NeonEdenCanvas`。
- Canvas 是單一 Android View，直接用 Canvas/Paint 繪製雨港 4200×1800 虛擬世界；現有角色／NPC／建築為幾何佔位，不是正式 sprite 美術。
- G1-a 現有手動移動、簡單阻擋、三位 NPC、資料終端、補給商店、診所支線、簡易巡邏機械、射擊和 SharedPreferences 原型存檔。
- H29 24 小時派工已接 Canvas；本機派工使用 LocalDispatchLedger 和獨立加密存檔 slot；Android Keystore AES-GCM + AtomicFile。
- H30/H31 新增 CareerMorphologyProgression（18 職業、跨城偷渡、肉身 Contract Zero、過載失序、死亡懲罰）及 CityLordExileProgression（城主叛逃、技術移植、反攻、原城主隨軍、奪回返城、神機錯亂者全陣營均分淨 CRED）。均為 deterministic Java 規則模型，不是全球權威服務。
- 完整 Git tree 7,856 paths；沒有 dfx.json、Motoko/Rust Canister、.did、ICP backend、Nexus web frontend；沒有 NEON EDEN 正式 sprite、tilemap、動畫圖集與遊戲 PNG。

## 使用者最新美術要求
- 純 2D：RO／Tree of Savior 的 2D 角色與場景品質；Fallout 2 的等角構圖和廢土環境敘事。
- 絕不做 3D／2.5D。
- HUD 乾淨；探索時畫面 80% 以上留給世界，常駐只留生命／必要狀態、小地圖（可收合）和最少操作；上下文互動提示只在附近出現。
- 不要像免洗手遊，不要滿屏面板、數字、巨大任務卡和常駐 24H 派工按鈕。

## 瑪奇式生活感（只借鑑高層次體驗，全部重做成原創賽博龐克）
可手動移動到場景物件並操作：採礦／拆解、打撈、釣魚、植物採集、園藝、料理、藥劑、機械鍛造、縫製染色、木作家具、電子製作、原創樂曲演奏、坐下休息、營火分享料理、攝影／旅行日誌、寵物照護、住宅布置、攤位、商隊。所有生活技能跨職業可學；職業只提供專精。NPC 有工作與休息日程、關係和記憶。公共旅舍／溫室／工作台可用，不買房也能完整遊玩。手動生活活動是主玩法，24h派工是輕量補充。

## 第一個可玩生活垂直切片
雨港夜市＋診所＋船塢＋公共溫室＋工作間；至少五位有可觀察日程的 NPC；實際釣魚、採集／打撈、種植、料理、簡易生活工藝、營火社交；至少一條生活支線與主線「第七分鐘失蹤」互相影響；可存檔重進；觸控與手把可操作。

## CI／測試狀態
- H29 Full Native #63 成功只對應 source 0ea848a；不能拿來替 H30/H31/H32背書。
- H30/H31 quick validation #363（source 71352b9）成功。
- 同 source Full Native #78 失敗，卡在「Validate TANK 5 hardware and NEON EDEN world rules」。
- H31 docs Android debug #369（source 78e96bc）success，只證明 Android ARM64 Debug build/upload，不是 Full Native Prepare，也不是 TANK5 真機。
- H32 文件 commit 後要重新查 Actions。
- 無 Android Emulator 截圖、無 TANK5 真機截圖與驗收。

## 下一聊天要做
1. 查 H32 文件 commit 的最新 Actions，分清快速驗證／Full Native／Emulator／真機。
2. 先把 NeonEdenCanvas HUD 極簡化，保留既有功能和操作位置，派工移入生活頁／工作板。
3. 建立純 2D tilemap／sprite pipeline；先雨港角色和一個街區。
4. 落實手動移動探索與生活玩法，而不是只做生活技能名單或選單。
5. 完成 Emulator PNG artifact、測試步驟，再交 TANK5 真機驗收。
6. 每次聊天結束前更新 GitHub README 首頁、Progress、Master Prompt、Next Chat Prompt、Handover、Worklog、Screenshot Log；README 首頁須顯示這次完成了什麼、哪些仍未完成、下一步。


## H39.1 角色像素圖集重構（2026-12-20）

- 新增 `games/neon_eden_steam/scripts/pixel_character_atlas.gd`：玩家、季衡、余姨、黎醫師各自擁有獨立輪廓、服裝像素矩陣、色彩方向與兩張走路影格；不使用生圖額度。
- `rainport_world.gd` 改由圖集讀取角色影格，NPC 有輕微待機循環，玩家移動時切換步行影格；保留原本遊戲互動與規則。
- Smoke test 新增四角色資料、玩家動畫影格差異、角色輪廓差異與未知角色安全回傳檢查。
- 本輪仍是程式化像素美術的第一階段，不等於已達正式商業美術品質；下一步要擴充四方向動畫、人物表情與更多動作，並改善可探索空間與碰撞。
