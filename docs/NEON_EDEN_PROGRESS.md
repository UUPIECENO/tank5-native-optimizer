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

## 下一階段

- 對正式 Rainport 全域 draw 色碼做八色 palette audit。
- 對主街構圖加強街道可玩性、場景敘事、建築辨識度和水窪倒影。
- 補角色四／八方向、攻擊／閃避／受擊／倒地動畫。
- 模組化武器、技能、敵人 AI、Boss Pattern 與晶片系統。
- 在 TANK5 Android 實機量測 60 FPS；未量測前仍只是目標。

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

## 下一輪執行順序
1. 查詢 HEAD commit `b8775f7...` 的最新 Godot CI；目前不得把較早的 #78 當作 HEAD 已通過。
2. 取得更新後真實 runtime 戰鬥截圖並檢查 24×48 角色矩陣與新調色盤的實際效果。
3. 將 Rainport 環境顏色逐步鎖定到八色盤，完成 64×32 等角地磚和建築模組。
4. 強化測試與戰鬥模組化，最後再整合主遊戲。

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

- 新增完整戰鬥設計文件 `docs/NEON_EDEN_COMBAT_DESIGN.md`，把目前原型功能、長期武器系統、敵人 AI、Boss、晶片與神機錯亂風險整理成可實作規格。

# H42.1｜純 2D 偽 3D 戰鬥實驗室已建立（2026-12-20）

- 正式確認：使用者要求的是程式碼做出 2.5D／偽 3D 效果，不是真正 3D。
- 已新增獨立 Node2D 戰鬥實驗室，主遊戲 Rainport main scene 保持不動。
- 場景使用等角菱形地板、等角建築切面、手繪像素敵人、既有 PixelCharacterAtlas 玩家圖集、StackedPixelSprite 三層偏移、腳底深度排序、積水反光和雨絲。
- 戰鬥已有八方向移動、三段近戰連擊、閃避／無敵、精準閃避能量回復、範圍斬擊、遠程脈衝、敵人蓄力和紅色攻擊預告、硬直破防、超頻與神機錯亂。
- 參考《楓之谷 2》可讀的空間戰鬥和 Boss 預告；參考《紀元：變異》的賽博場景、多武器和晶片改造方向。只吸收原理，不複製素材。
- 已更新 smoke test，確認新場景必須以 Node2D 執行且暴露純 2D／偽 3D 特徵。
- 已更新 Godot CI，會擷取 2D 戰鬥 PNG 與 2× nearest 預覽並上傳 artifact。
- **驗證狀態：** GDScript parse、smoke test、runtime screenshot 和 artifact 尚待本輪最新 CI 確認；不可宣稱已通過。
- **視覺驗收：** 使用者尚未檢視／認可新畫面。
- 下一步：查最新 CI，下載並檢視戰鬥 PNG，修正技術／畫面問題，再擴充 Boss、武器、芯片和戰鬥動畫。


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

# H39 Steam／程式化像素美術／雨港首個可操作場景（2026-12-20）

**給人類看的進度：** NEON EDEN 已新增獨立 Steam／PC Godot 專案。雨港街區開始以程式直接繪製 2D 像素場景和人物，遊戲核心含調查、對話、兩個結局、釣魚、修理、熱湯、經濟與本機存檔。這是第一個垂直切片，不是完整遊戲或最終美術。

- **不消耗生圖額度：** 使用 GDScript 手工像素矩陣、獨立角色調色盤、建築模組、雨絲、招牌、積水反光與 HUD；未使用 ImageGen。
- **遊戲入口：** `games/neon_eden_steam/project.godot`；啟動場景 `scenes/rainport_world.tscn`。
- **操作：** WASD／方向鍵移動；E 對話／調查；F 釣魚；R 修理；T 買熱湯；V 賣魚；1／2 選結局；F5 存檔；F9 讀檔。
- **核心內容：** 主線「雨港：消失的七分鐘」需要尋找中繼站電力紀錄、冷鏈貨運清單和診所病歷；結局為公開證據或先保護診所；側活動含夜釣、打撈廢料、修發電機與夜市熱湯。
- **Steam 路線：** 獨立買斷遊戲＋免費 Demo；AI／雲端服務非首發必要條件；遊戲內商城轉蛋僅使用可遊玩取得的遊戲幣，不販售付費抽卡或付費戰力。詳見 `docs/STEAM_RELEASE_AND_REVENUE_ROADMAP.md`。
- **初始 Godot CI #1 / `50626518629`：** 官方 Godot 4.8 stable 下載、專案解析、規則／存檔 smoke tests 成功。
- **新場景 CI #2 / `50627338915`：** workflow 顯示 success，但完整日誌出現 `SCRIPT ERROR: Identifier not found: GameState`。原測試未把載入錯誤轉成失敗，因此**不接受為有效場景驗證**。已修正場景狀態取得方式並加上強制 script-load test；修正提交後必須查下一輪 CI。
- **TANK 5 CI #615：** 首批 Godot 專案提交所觸發的 Android validation 成功；新文件後面的驗證需重新查最新記錄。
- **預覽限制：** 本聊天產生的 1280×720 Python 程式化像素預覽只供視覺方向討論，尚未存入 repo，也不能冒充遊戲 runtime 截圖；實際場景畫面要等 Godot 執行驗收。
- **品質限制：** 尚未有實際遊戲視窗截圖／完整走關／手把驗收；原始使用者參考圖精確視角和比例仍需比對。不可把程序化基礎畫面說成最終美術品質。

## 下一步
1. 查修正提交後的 Godot CI，必須確認場景腳本可載入且 smoke test 無 script error。
2. 以實際視窗擷取場景，檢查解析度、字體、比例與互動提示。
3. 追加四方向逐格動畫、室內 tile、碰撞與 NPC 日程。
4. 完成兩條結局完整走關及存檔往返測試。
5. 再擴充 Steam Demo 內容與商店準備。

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

## H38｜AI 夥伴自主學習與共同成長（產品規格完成，程式未實作）

使用者最新決定：夥伴要能像培養孩子一樣，主動產生好奇、自己提問、在授權資料內研究、記住經驗、反省錯誤、測試新方法、把有效做法整理成技能，並和主人長期共同成長。已新增 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`，並將規格納入夥伴設計、DFINITY 提案與下一聊天交接。技術方式是記憶檢索＋好奇心佇列＋受控學習循環＋技能卡＋客觀結果評估，不宣稱可以無限制自行改寫底層模型。自主提問、AI 工具執行、跨裝置同步和 ICP Canister 尚未實作。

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

# H35.1 最新狀態補充（2026-12-20）
- 最新 HEAD：`68818fe08349738a4848cf16c59af51c14c4a558`。
- #95 Full Native 失敗根因：職業測試錯誤地用走私路線代表一般旅行，與隱藏職業不可轉普通職業的規則衝突。
- 已新增一般旅行 API 並修改測試，確認一般旅行不能繞過跨城職業的走私要求。程式修正 commit `c6dbbe4500387021750ce7e0b82014d8ff66f470`；測試 commit `68818fe08349738a4848cf16c59af51c14c4a558`。
- 新版 Full Native #97（50616177424）及 validation #440（50616177538）最後查詢均 in_progress；必須重查，不能宣稱成功。
- 第 09 號月台目前只有外部入口解鎖和結局面板；室內探索場景未完成。
- 沒有本次新版 APK、Emulator 實際截圖或 TANK5 實機驗收；高精度 2D sprite／tilemap 仍未完成。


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

# H34 最新進度（2026-12-20）— 極簡 HUD 已進 Android 原始碼

- **已提交 Android 程式修改**：`NeonEdenCanvas.java` 的探索 HUD 已縮到小型生命值；移除常駐任務卡、資源清單、標題橫幅、派工按鈕、說明文字。
- **觸控模式**：透明圓盤＋A／B／X 圖示；選單小圖示開啟本地派工面板；觸控 hitbox 已同步更新。
- **實體控制器**：程式新增 Android InputDevice 檢查，識別非 virtual 的 SOURCE_GAMEPAD／SOURCE_JOYSTICK，偵測到時隱藏虛擬控制；原有按鍵／搖桿軸路徑保留。
- Source commit：`d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`。
- **CI 尚未完成**：完整 ARM64 APK run #83（ID `50614475295`）in_progress；規則驗證 #389（ID `50614475380`）pending。
- **尚未完成**：Emulator 實際 PNG／錄影、TANK5 USB-C／Bluetooth 真機驗收、主選單改造、正式 2D sprite／tilemap／角色動畫。
- **美術升級**：規格更新為成熟賽博龐克氣質、高精細手繪／數位繪製純 2D 人物，不用粗糙像素小人或幾何色塊充當最終美術。場景需有分層、遮擋、雨光反射、冷暖光和生活細節。
- 下一步：先確認 Actions #83／#389，取得 emulator 實際畫面證據，驗證搖桿自動隱藏／斷線恢復，再開始正式 2D 美術資產管線。

# H33 最新進度覆蓋：純 2D 人物方向與控制器優先極簡 HUD（2026-12-20）

- 最新需求：人物要有《Cyberpunk 2077》成熟賽博龐克人物氣質，但改為原創純 2D；UI 再減少、操作簡單直觀、支援實體搖桿、不要常駐大量提示。
- 已完成：本聊天產生一張 2D 霓虹城市概念圖，確認視覺方向可往成熟賽博龐克人物、等角 2D 城市推進。這是概念稿，不是遊戲實機畫面或程式資產。
- 新增規格：探索畫面至少 90% 留給世界；地圖預設收起；技能列僅戰鬥／主動呼叫時顯示；取消常駐任務卡、距離數字、資源列表、按鍵圖例、派工入口、漂浮提示；互動最多一個短提示。
- 控制器：USB-C／Bluetooth；左搖桿移動、A 互動／確認、B 返回、Start／Menu 選單；控制器連線後預設隱藏虛擬控制，斷線恢復；選單支援搖桿焦點；攻擊與技能可自訂。
- 尚未完成：上述 HUD 改造尚未進入 Android 原始碼；尚未完成控制器切換的 Emulator／TANK5 真機驗收；純 2D 正式 sprite、tilemap、動畫尚未完成。
- 工程下一步：先盤點並實作 Canvas HUD 減法與 controller-first 切換，再建立 2D sprite／tilemap pipeline；保留原生 Switch 工具、G1-a 任務與 H29 派工。

# H32 最新進度覆蓋（2026-12-20）

> 本節優先於下方較舊 H29/H30 進度歷史。完整工程盤點：`docs/NEON_EDEN_H32_PROJECT_AUDIT_AND_HANDOVER.md`。

**美術：純 2D，不做 3D／2.5D。** 參考 RO、Tree of Savior 的 2D RPG 美術質感和 Fallout 2 的等角構圖／環境敘事。HUD 極簡，讓世界佔主要畫面。

**核心體驗新增：可手動移動探索＋瑪奇式生活感。** 玩家能採集、釣魚、種植、料理、鍛造、縫製、木作、電子製作、原創音樂演奏、攝影、照護賽博寵物、營火聚會、分享料理、擺攤與商隊。NPC 有日程、關係、記憶和街區反應。24 小時派工只是補充，不能取代手動生活技能。

| 項目 | H32 真實狀態 |
|---|---|
| Android RPG 入口／獨立 Activity | 已有 |
| 雨港 G1-a 手動移動、鏡頭、簡單阻擋 | 已有，Canvas 幾何佔位美術 |
| 三 NPC、主線線索、終端、補給商店、診所支線 | 已有原始碼 |
| 簡易巡邏機械與射擊 | 已有原始碼；非完整敵人 AI |
| H29 24 小時本地派工 | 已接入 Canvas，Local CRED／普通材料 |
| Android Keystore AES-GCM + AtomicFile 本地存檔 | 已有原始碼 |
| 六城 18 職業／義肢／跨城偷渡／神機錯亂 | Java domain model + JVM tests |
| 城主叛逃／中央科技隱藏區／公會反攻／原城主隨軍與返城／陣營均分 CRED | Java domain model + JVM tests |
| 真正 2D sprite／tilemap／角色方向動畫 | 未完成 |
| 精簡 HUD | 未完成 |
| 釣魚／採集／種植／料理／製作／演奏／營火／商隊等實際玩法 | 規格已定，未接入遊戲 |
| NPC 日程與記憶 | 未完成 |
| Emulator 真實啟動 PNG | 尚無 |
| 8849 TANK5 真機測試 | 尚無 |
| ICP Canister／Nexus／全球帳號／付款 | 尚無程式碼或部署 |

## H32 工程下一步
1. 先精簡 Canvas HUD。
2. 建立純 2D tilemap／sprite pipeline。
3. 雨港生活街區垂直切片：5 位日程 NPC、釣魚、採集、種植、料理、工藝、營火聚會。
4. 把生活支線和「第七分鐘失蹤」主線串起來，驗證生活也能推進故事。
5. Emulator 真實截圖與自動化測試；其後 TANK5 真機。
6. 再擴展六城、中央城、全球服務。

# TANK5 × NEON EDEN — 可驗證進度看板（H29）

> 更新日期：2026-12-20。這是本次交接校對後的權威進度快照。若舊章節另有較早狀態，以本頁 H29 為準；每項都區分設計、原始碼、測試、CI、真機、線上部署與收入。

## 一眼看懂目前進度

**目前狀態：G1-a 原生互動原型源碼存在；G1-b 完整可玩章節尚未完成；Android 運行截圖與 TANK5 真機驗收尚無。**

| 項目 | 目前狀態 | 可核對證據 |
|---|---|---|
| 原生 Switch 核心 | 原始碼既有，應保留 | MainActivity、GameActivity、Peanuts Native、JNI |
| NEON EDEN Android 入口 | 已寫入原始碼 | MainActivity、Manifest、NeonEdenActivity |
| 雨港 Canvas 原型 | 已寫入原始碼 | NeonEdenCanvas |
| 手動移動、鏡頭、簡單建築阻擋 | 已寫入原始碼 | NeonEdenCanvas |
| 三位 NPC、終端、主線線索 | 已寫入原始碼 | 霧雀、季衡、黎醫師、資料終端 |
| 補給商店、診所支線 | 已寫入原始碼 | 限量庫存、CRED 扣款／獎勵 |
| 雨港劇情與本地派工存檔 | H29 已接 Android Keystore AES-GCM + AtomicFile slot | story_world／daily_dispatch |
| 本地 24 小時派工 UI | H29 已接入 NeonEdenCanvas source | HUD 入口、三張工作卡、倒數、到期領取、Local CRED／素材餘額 |
| 本地派工帳本 | H29 Java source 已新增 | LocalDispatchLedger；JVM tests 已寫，H29 Actions 待完成 |
| Global → Local 真正線上 profile | 尚未實作 | 無 Internet Identity／Canister canonical profile；現在 Starter-only |
| 正式 2D 美術／sprite／動畫 | 尚未完成 | 現有 Canvas 為幾何佔位畫法 |
| 完整主支線、多解法和城市後果 | 尚未完成 | 只有早期原型線索和一條短支線 |
| 正式敵人 AI／Boss | 尚未完成 | 目前為簡易巡邏機械原型 |
| 正式物品 ID／背包資料庫 | 尚未完成 | 目前是簡易 CRED／物資數量 |
| 六城原城主流亡／反攻／返城／均分 | H30 Java 領域模型與 JVM 測試已新增；Actions 待驗證 | CityLordExileProgression；多人伺服器／Boss AI／Canister／UI 未完成 |
| Bio-Trace 怪物卡／Boss 卡 | 只有設計規格 | 未接入裝備系統 |
| 行商師完整職業／劇情轉職 | 只有設計規格 | 季衡目前是簡易補給 NPC |
| 六城 CRED 轉蛋／衣櫃／+1～+12 強化 | 只有設計規格 | 未接入 Canvas |
| ICP Internet Identity／Canister／好友／公會 | 尚未實作 | 只有架構文件 |
| ICP Ledger／真實商城／交易佣金 | 尚未實作 | 無交易、無入帳、無收益 |
| X 自願 ICP 支持 | 模式已規劃，未驗證收款 | 尚未公開已驗證收款資訊，無入帳證據 |

## 最新遊戲方向（不可改回早期刷怪 RPG）

**NEON EDEN：AFTERLIGHT** 是將成熟賽博龐克開放城市 RPG 的沉浸感、街區生活、任務自由度、角色構築、槍械／近戰、潛行、駭入與義體等高層次體驗，重新創作成 TANK5 Android 原生 2D 斜俯視／等角 2.5D 遊戲。

不是 Cyberpunk 2077 的官方移植或原作轉檔。不可拆包或複製原作角色、城市、派系、任務、台詞、音樂、音效、模型、UI、商標、程式碼。所有實際內容必須原創或獲得授權。

- 主城：Vesper 霧環城。
- 六區：雨港下層、冠環商務層、灰潮住宅帶、鐵潮工業區、玻璃穹頂區、失訊地下網。
- 手動探索，沒有一鍵自動走路、任務自動導航或掛機。
- 任務有潛行／駭入／交涉／交易／戰鬥等不同解法和實際後果。
- 職業透過導師委託與試煉取得；包含行商師及跨區域補給。
- 每種怪物有特色 Bio-Trace 卡，Boss 卡稀有；可鑲嵌及未來交易。
- 六城公會戰、城主治理、城市商店服務稅與各城 Boss。
- 裝備永久保留：不設耐久、修理、折舊、死亡掉落。
- 六城外觀轉蛋與強化只用遊戲內 CRED，不能付費購買或間接取得。

[原創開放城市 RPG 設計](NEON_EDEN_CITY_RPG_DIRECTION.md) · [完整玩法系統](NEON_EDEN_GAMEPLAY_SYSTEMS.md) · [Steam 設計研究](NEON_EDEN_STEAM_DESIGN_RESEARCH.md)

## 已驗證的 G1-a 原型內容

主要 source commit：e4be15319f1fb57324ef553c017efd9380914de2。

- MainActivity 有 NEON EDEN 入口，使用獨立 NeonEdenActivity。
- NeonEdenActivity 有獨立全螢幕 lifecycle，不重用 Switch GameActivity。
- NeonEdenCanvas 建立約 4200×1800 的雨港下層虛擬世界，手動移動、跟隨鏡頭、簡易建築阻擋與 HUD。
- NPC 霧雀提供主線線索；季衡是有限庫存補給攤；黎醫師有診所補給支線。
- 資料終端可推進主線線索；簡易巡邏機械可被攻擊。
- 商店原型：醫療包 35 CRED、彈藥包 25 CRED、街區轉運票 60 CRED。
- 診所支線：交付醫療包完成後取得 55 CRED；主線終端調查原型報酬 80 CRED；巡邏機械原型回收報酬 12 CRED。
- 生命、急救包、彈藥、轉運票、CRED、任務、位置和商店庫存以 SharedPreferences 保存。
- 目前是 Canvas 程式繪製的幾何佔位美術；不是最終美術品質。

工程明細：[NEON EDEN G1 工程盤點](NEON_EDEN_ENGINEERING_AUDIT.md)。

## 最新 Full Native APK 建置證據

**Run #30：CI 成功（完整 ARM64 Debug APK 建置）。**

- Workflow：[TANK5 Native APK run #30](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50600319048)
- Run ID：50600319048；Job ID：156133624825；狀態 success。
- Source commit：e4be15319f1fb57324ef553c017efd9380914de2。
- Artifact：17355757397，TANK5-Native-Optimizer-Full-APK。
- ZIP：118,999,783 bytes；SHA-256：53ac425d8b3fb3288e5a66670b59d2c173255e75dcb6eef69cf8be39c3a1051e。
- APK：142,093,874 bytes；SHA-256：ca6964e3c73aaaa1b05e54c1ae574e68c9ce1417543fd546f1bdfc4eb2d122da。
- Package：dev.nxnative.android.tank5；versionName 0.1.2；versionCode 100200；ARM64。
- CI 驗證：實際 Prepare engine 和 assets、16 KB zipalign、apksigner、16 個 ARM64 ELF PT_LOAD 的 16 KB alignment。
- 產物為 Debug APK，不是 Release。

**重要區分：** Run #30 只證明該 source 可以成功建立完整原生 APK，不代表 TANK5 真機安裝、RPG 執行、商店操作、控制器、音訊或長時間穩定性已驗收。

## 畫面與裝置驗收狀態

- NEON EDEN Android App 實際執行後的 screenshot PNG：尚無。
- GitHub Actions emulator screenshot artifact：尚無。
- TANK5 真機截圖與操作驗收：尚無。
- SVG 進度圖及架構圖是資訊圖／概念圖，不是遊戲畫面。
- Screenshot Log：[實際遊戲畫面證據紀錄](NEON_EDEN_SCREENSHOT_LOG.md)。

下一步先建立 emulator instrumentation／UI 測試，保存入口、雨港、NPC 對話、商店、診所支線畫面；模擬器與 TANK5 真機證據分開記錄。

## 使用者最新硬性玩法決策

### CRED 與城市轉蛋
- CRED 是純遊戲內賺取貨幣。不可用台幣、信用卡、Google Play、ICP、其他 token 或任何間接付費方式購買 CRED／抽數／強化／保護符。
- 六城轉蛋只抽當地特色外觀，不抽戰力；公開獎池、機率、保底和重複品兌換。
- 城主轉蛋分配初案：40% 城市基金、25% 公會城庫、20% 城主綁定津貼、15% 系統移除；只能分配已花掉的 CRED，不得增發。
- 裝備外觀可登錄永久衣櫃，登錄不消耗裝備；+9 以上臨界強化可能爆裂單件裝備，但已登錄外觀保留，成功後出現薄型發光膜。
- 城主 CRED 是遊戲內資源，不是 ICP 收益。

### 城市、攻城及通膨
- 六城各有主題、商業、Boss、Boss 卡與攻城地形；公會透過多階段攻城競逐城市治理權。
- 城主另有 NPC 商店服務稅分配初案：2%–4% 可調、測試值 3%，分配城市基金／公會城庫／城主綁定津貼。此服務稅與轉蛋分成是兩種分開的經濟流。
- 以有限 Faucet 和真實 Sink 控制通膨；稅收轉移不是 Sink。
- 稀有裝備與 Boss 卡供給要低且透明，不得容易掉落。
- 不設裝備耐久、修理、折舊或死亡掉落。

### 職業、轉職及探索
- 以導師、個人劇情任務、證據、試煉完成轉職，不一鍵選職。
- 行商師能在城市、郊區、Boss 區外圍、高階區域經營補給和商隊；提供藥水、彈藥、裝備、情報、交通及撤離用品。
- 玩家自行找路和探索，不做自動走路、自動尋路或掛機。

## ICP 收益目前狀態

使用者目前偏好的收入方式是：在 X 推廣遊戲，有人喜歡就自願將 ICP 直接轉到開發者自有錢包。不由遊戲代收、託管、代轉或抽佣；不提供遊戲權益回饋。收款地址尚未核驗，不能放入公開首頁。尚無 Canister、Ledger 商城或實際 ICP 收入。

長期玩家裝備市場先以 CRED mock market 開始；真實 ICP 市場／佣金尚未實作且暫緩。收入能否支付 GPT 費用須看實際自願支持和成本，不能保證。

## 下一階段工作順序

1. 讀 [唯一下一聊天提示詞](NEXT_CHAT_PROMPT.md) 與 [最新 H21 handover](CHATGPT_HANDOVER.md)。
2. 檢查目前工作分支 HEAD、Gradle、Activity、Canvas、input、assets、save、tests、workflow。
3. 建立真實 emulator screenshot/instrumentation 證據。
4. 記錄 renderer 技術選型，將幾何 Canvas 原型提升成可擴充的 2D 開放街區實作。
5. 完成 15–25 分鐘主線／支線、多解法、敵人 AI／Boss、正式物品與存檔。
6. 再做劇情職業、行商師、怪物卡與 CRED mock market。
7. 再做六城攻城、城主財政、外觀轉蛋／衣櫃／強化。
8. 最後才加入 ICP 身分、全球社群、世界事件及付款。

## 每階段交接清單

- [ ] README 首頁更新。
- [ ] Progress 狀態及證據更新。
- [ ] Master Prompt 更新。
- [ ] NEXT_CHAT_PROMPT 更新成獨立完整提示詞。
- [ ] Handover 追加新節點及下聊天完整提示詞。
- [ ] Worklog 記錄本階段修改、測試和未完成事項。
- [ ] UI Spec／架構圖更新。
- [ ] Screenshot Log 更新；真機圖／模擬器圖／概念圖明確區分。
- [ ] APK run、artifact、hash、版本與驗證結果記錄。
- [ ] 從 GitHub 回讀所有更新，檢查檔案、連結與狀態一致。


---

# H22–H24 最新新增設計（尚未實作）

## 六城敵對陣營與 PvP
六城現在是六個玩家出生陣營，各有安全核心、外圍警戒區、爭奪區和高危遺址；不同出生城市玩家在安全核心外可互相攻擊。每城有一項出生被動和三條起源技能樹，詳見 [六城陣營／PvP／零界行者](NEON_EDEN_SIX_FACTIONS_PVP_HIDDEN_CLASS.md)。

## 零界行者單件噴裝
使用者已修正死亡規則：不是死亡箱整包噴裝，而是零界行者每次死亡最多隨機噴出一件當時穿戴裝備，直接落在地圖上供玩家爭奪。背包和倉庫不噴；一般職業不掉裝。被噴的是原資產，不得複製。此規則尚未寫入 Android 程式。

## ICP 資產帳本防複製
每件物品使用唯一 canonical asset_id，Canister 管理 owner、裝備狀態、世界掉落、交易託管及 provenance；死亡與拾取使用冪等 update，並發拾取只有一個成功。架構見 [ICP Asset Ledger 防複製規格](NEON_EDEN_ASSET_LEDGER_SECURITY.md)。尚未建立 Canister 或部署測試網。

## 六城 ICP 永久住宅
新增 [六城住宅與 ICP 功能解鎖規格](NEON_EDEN_HOUSING_DISTRICTS_ICP.md)。六城各一套主要住宅系列，付費購買後永久解鎖該城生活功能；功能非戰力，不影響 PvP、Boss 掉率或 CRED 產出。免費旅舍仍能完整支援主線。住宅尚未接入遊戲程式或收款。

## NEON EDEN Nexus 官網
新增 [官網、ICP 付款與角色復歸規格](NEON_EDEN_CHARACTER_LIFECYCLE_REVIVAL.md)。首版先逐筆自持錢包付款、Ledger block 核驗；個人 ICP 預存 subaccount 延後至法律與保管風險審查後。Internet Identity 與錢包簽署分開，網站與 Android 的 Principal 一致性必須驗證。官網尚未建立。

## 實作狀態
本階段新增玩法、資產安全、住宅和營收規格；**沒有新增 Android gameplay source、Canister、網站、真實付款、APK、模擬器截圖或 TANK5 真機測試。** G1-a 原型與 Run #30 APK 基線維持 H21 記錄，不能將新規格說成已完成。


---

# H25 最新進度：交界廢都與合規營收（尚未實作）

- **交界廢都 Eclipse Junction**：六城之間的中立城，不屬於任何六城。
- **回火廢場**：唯一動態安全區。Boss 重組／重生週期啟用安全；Boss 被六城擊殺後安全解除、整個中央城全面 PvP；下一輪重組重新啟動。
- **神機錯亂者失序居留帶**：設於中央城，不屬六城領土；房屋是帳號 ICP 權益但不是安全區，也不提供免戰、防噴裝或戰力。
- **Contract Zero**：新角色從六城出生地保持未轉職，親自手動闖到主線大 Boss 核心找無標記任務「第七份無主委託」，完成試煉後自願解鎖神機錯亂者。
- 官方職業名稱採用「神機錯亂者」；舊文件「零界行者」為暫名。
- Boss 原創暫名：原初機神・零心 The First Engine: ZEROHEART。

ICP 收益新路線：不規避法律。早期優先以合規法幣支付銷售房屋和角色服務，營運者再以自有資金透過合規服務商取得 ICP；直接 ICP 商品付款需律師書面確認後才開啟；自願無對價 ICP 支持獨立處理。詳見 [ICP 合規營收計畫](NEON_EDEN_ICP_REVENUE_COMPLIANCE_PLAN.md)。

**H25 尚未新增遊戲程式／官網／Canister／真實 ICP 付款／APK／實機畫面。** 以上全部是規格和工程決策。


---

# H28 最新進度 — Global 成長反哺 Local（部分程式模型已新增）

**產品決策：雙向體驗、單向經濟。** 全球大世界職業／等級／裝備精通／Boss 勝利，解鎖本地世界新生活活動、派工、材料、研究和工坊圖樣；本地任何經濟成果都不能回流全球。

- 每個全球職業解鎖本地專屬活動：Breaker 機械工坊、Signalist 訊號校準、Ghost 遺跡調查、Interface 共生研究、Merchant 商隊、Glitched 異常研究。
- 全球 Boss 勝利解鎖本地零心記憶研究。
- 全球裝備精通 tier 1–4 解鎖本地工坊配方／展示圖樣，不複製鏈上原裝備。
- 本地 24 小時派工收益：Lv.1–9 = 20、Lv.10–24 = 22、Lv.25–49 = 24、Lv.50–79 = 26、Lv.80–100 = 28 Local CRED；普通材料每階段 +1，最高 +4。
- 派工仍然全帳號一個槽、24 小時點一次；缺席多日最多只領一輪。
- Local CRED 不可交易／兌 ICP／轉 World CRED；本地裝備、Boss 和故事也不能同步成全球資產。
- 新增 LocalProgressionBenefits.java、更新 LocalIdleEconomy.java，新增 H28 JVM tests；Full Native CI 已加入該類編譯。
- 新增 H28 架構文件與圖解。

**實作界線：**目前是 Java domain model 和 JVM tests，尚未接入線上簽章 global profile API、派工 UI、既有 RPG save 或 Canister。Android Keystore／AES-GCM/AtomicFile 仍需 Full APK CI 驗證。


---

# H29 最新進度 — 本地 24 小時派工已接入雨港 Canvas（CI 待驗證）

**H29 真正新增：**本地生活台已出現在 NeonEdenCanvas HUD，支援觸控入口、手把 Start／Menu、三種基礎工作、24 小時倒數、到期一次領取並自動開始下一輪、Local CRED 和本地素材餘額顯示。

- 初階工作：拆解回收（每輪 4 廢料）、屋頂共生菜園（每輪 4 共生草藥）、街區補給跑腿（每輪 2 補給印記）。
- 初始收益：20 Local CRED／24 小時；這是 Local World 本地貨幣，不可交易、兌 ICP 或轉 World CRED。
- 缺席多日最多只領一輪；沒有背景常駐掛機，也不要求 App 保持開啟。
- 新增 LocalDispatchLedger.java，儲存派工時間、工作、Local CRED、材料與 revision；新增 AndroidLocalSaveVault slot，將派工帳本保存到 daily_dispatch。
- NeonEdenCanvas 原有雨港劇情存檔從 SharedPreferences 遷移到 story_world 加密 slot；只在加密寫入成功後才清除舊明文偏好資料。
- Android Keystore AES-GCM + AtomicFile + noBackupFilesDir 只能提高一般本地修改門檻，不保證抵抗 Root、Hook、程式修改或本地時間前推。

## H29 尚未完成

- 全球 Principal／Internet Identity／Canister 尚未建立，Global profile API 未接入；因此 H29 UI 現在只開放 Starter 三種工作，不能說全球等級已經提高當前收益。
- H29 JVM rules tests 已在 Full Native #62 與 #63 通過；#62 APK compile 曾因一處方法名稱不一致失敗，已在 `0ea848ac` 修正；#63 的 Prepare engine 已通過，APK Gradle build 正在執行。
- 沒有 H29 Android Emulator 執行截圖，也沒有 TANK5 真機截圖或測試。
- Canvas 正式美術、完整 G1-b 章節、六城／中央城完整地圖、Boss AI、多人伺服器仍未完成。

[H29 本地派工實作說明](NEON_EDEN_LOCAL_DISPATCH_IMPLEMENTATION.md) · [H29 工作紀錄](WORKLOG/2026-12-20-neon-eden-h29-local-dispatch.md) · [派工面板設計示意（非實機截圖）](../assets/neon-eden-local-dispatch-panel.svg)


## H29 CI 即時狀態（2026-12-20）

- Full Native run [#62](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50607879802)，source commit `689bfab2be71772e8cc836acfb5b48bb70474140`。
- 已成功步驟：Android SDK／NDK、原生建置工具、fontTools、**Validate TANK 5 hardware and NEON EDEN world rules**（包含 `HybridEconomyRulesJvmTest` 派工／加密存檔測試）。
- **on-device Prepare engine 已成功建置。**
- **完整 Android Gradle APK build 仍在執行中**；package validation 和 artifact upload 尚未開始。此時不能說 H29 完整 APK 成功。
- Quick validation #318–#320 因同分支後續提交而取消；quick #321 另行執行但不是 Full Native APK 證據。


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


---

# H30：六城原城主隨軍反攻與全陣營 CRED 均分（規則模型新增，CI 待驗證）

完整循環：六城原城主 Boss NPC 首次被攻陷後逃到 ZEROHEART，提供城市科技並開中央隱藏區；六位全部流亡後，神機錯亂者公會反攻模式才解鎖；反攻時原城主 Boss NPC 以友軍身分親自上戰場；成功後原城主回城恢復 Boss／城主身份；奪回城市的淨 CRED 由全體合資格神機錯亂者帳號平均分配。

| 新增規則模型 | 驗證狀態 |
|---|---|
| 六城流亡計數與六城門檻 | JVM 測試已寫，H30 Actions 待完成 |
| 反攻必須是 GLITCHED 陣營公會 | JVM 測試已寫，H30 Actions 待完成 |
| 原城主 Boss NPC 出現在反攻戰場並站在神機錯亂者側 | JVM 測試已寫，H30 Actions 待完成 |
| 反攻失敗撤回 ZEROHEART | JVM 測試已寫，H30 Actions 待完成 |
| 反攻成功原城主返城恢復 Boss／城主身分 | JVM 測試已寫，H30 Actions 待完成 |
| 全體神機錯亂者均分淨 CRED，不按公會加權 | JVM 測試已寫，H30 Actions 待完成 |
| payout ID 冪等、餘額結轉、資格快照防重播 | JVM 測試已寫，H30 Actions 待完成 |

尚未實作：真實多人攻城、Boss 戰鬥 AI／動作、世界公會與陣營身分、會員資格 snapshot Canister、城市 Treasury／Dividend Canister、城市分紅 UI。不可假裝已上線。本地存檔不會產生城主返城或陣營分紅事件。

[H30 完整規格](NEON_EDEN_CITY_LORD_RETURN_AND_FACTION_REVOLT.md) · [H30 工作紀錄](WORKLOG/2026-12-20-neon-eden-h30-city-lord-return-revolt.md)


---

# H31：遊戲視覺方向與六城職業（2026-12-20）

新增正式規格：NEON_EDEN_VISUAL_DIRECTION_SIX_CLASSES.md。

| 設計項目 | H31 結果 | 實作狀態 |
|---|---|---|
| 2D 斜俯視／等角 2.5D 美術方向 | 已定義 | 概念基準，未整體實作 |
| 六城建築、環境、色彩與視覺符號 | 已定義 | 未完成六城素材 |
| 創角肉身人類 | 已定義 | 現有角色建立流程需核對 |
| 六城特色職業與三技能樹 | 六職業規格已列 | 未完成技能與職業流程 |
| 職業義肢改造 | 轉職後才新增 | 未完成 |
| 跨城偷渡轉職 | 特殊任務規則已定 | 未完成 |
| 神機錯亂者肉身接取資格 | 已鎖定 | 未完成 |
| 過載／神經失序／死亡代價 | 規則已定 | 未完成 |
| 六城生活技能與職業專長 | 已列出 | 未完成 |

六城職業：雨港潮汐游擊者、鐵潮熔爐破陣師、冠霧稜鏡滲透師、玻璃庭共生調律師、灰潮灰燼守望者、失訊回聲編織者。隱藏職業為神機錯亂者 Null Wraith。

**視覺證據狀態：**本階段有生成式概念稿作為美術方向討論參考，不是遊戲實機畫面；仍沒有 H31 Android Emulator／TANK5 真機截圖。既有 G1-a Canvas 幾何佔位畫面尚未升級為正式美術。

下一工程階段：先核對 H30/H31 CI，再盤點現有 Canvas，完成雨港 G1-b 真正可玩垂直切片；不可先做只有外觀的六城空殼頁面。


## H39.1 角色像素圖集重構（2026-12-20）

- 新增 `games/neon_eden_steam/scripts/pixel_character_atlas.gd`：玩家、季衡、余姨、黎醫師各自擁有獨立輪廓、服裝像素矩陣、色彩方向與兩張走路影格；不使用生圖額度。
- `rainport_world.gd` 改由圖集讀取角色影格，NPC 有輕微待機循環，玩家移動時切換步行影格；保留原本遊戲互動與規則。
- Smoke test 新增四角色資料、玩家動畫影格差異、角色輪廓差異與未知角色安全回傳檢查。
- 本輪仍是程式化像素美術的第一階段，不等於已達正式商業美術品質；下一步要擴充四方向動畫、人物表情與更多動作，並改善可探索空間與碰撞。
