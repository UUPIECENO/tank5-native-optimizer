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


## 新 GPT 開始操作指令
- 先查 repo branch HEAD / Actions；最新已知 source commit 是 `f94cf392550234d3a51d37150099875436ea1bd5`，CI #133 / Run `50641551248` 成功。
- 最新三份 runtime artifacts 及 PNG SHA-256 見本節；不要拿 #130 的舊畫面當最新版。
- 先打開三張 H133 PNG，再依「尚未通過的美術／產品驗收」工作。
- 保持純 2D pseudo-3D；角色／建築外觀改採 CC0 PNG Sprite／TileSet，角色建議 32×64 frame；靜態地面／重複建築優先 TileMapLayer；CanvasLayer native UI 與 H43.2 程式化光影保留。
- 完成程式修改後跑完整 Godot CI，並更新 README / GPT_START_HERE / NEXT_CHAT_PROMPT / progress / handover / screenshot log / combat design / art pipeline / worklog。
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

## 新 GPT 第一優先

1. 先查最新 branch HEAD 與 Actions。#130 Run 50640869024、source commit dc399e869cbe5ff56454a0530c36da7cd2d63a7e 是最新完整通過版本。
2. 打開 #130 三份 artifact：主街 #17372435544、戰鬥 #17372400882、正式 Rainport #17372311396。
3. 下一步優先做正式 Rainport palette audit、主街視覺密度和水窪反射精修、角色八方向動畫；不得回退 H42.9 真正 24×48 尺寸。
4. 確認 Android 實機 60 FPS；未實測前不要宣稱已達成。
5. 使用者最終美術接受仍待確認。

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

## 新 GPT 接手第一步

1. 先查 GitHub branch tank5/9400e-g720mc12-foundation 的最新 HEAD 與 GitHub Actions；不要只依此文件猜測目前狀態。
2. 目前最後一次完整成功的 Godot CI #125 為 Run 50640170514，驗證 source commit 91b52165321ba75dbbc8221725650ef2ab4d2b07。
3. 先打開 Artifact #17371104609（Rainport Main Street）、#17371293846（Pseudo3D Combat）、#17371244890（Rainport Runtime）內的 1280×720 PNG；2×預覽為 2560×1440。
4. 主街真實 Vulkan 擷取日誌有 RAINPORT_STATIC_BACKGROUND_CACHE_OK；若新 source commit 已改動快取或 Shader，必須重新擷取，不可借用舊截圖。
5. 先讀 docs/NEXT_CHAT_PROMPT.md 的完整具體執行清單，再改程式。

## 最新已落地項目

- 24×48 成人比例角色矩陣（48×96 ImageTexture），長腿、風衣下擺、機械義體；敵人由圓團式剪影改為人形裝甲。
- 戰鬥 HUD 瘦身為左上 HP／Energy 細條；名稱與敵方 HP／BREAK 細條留在角色上方。刪除狀態卡、戰況卡、底部快捷鍵列。
- 正式 Rainport HUD 改為高解析度 CanvasLayer：只留左上 HP 細條；互動文字也在 CanvasLayer 顯示，不再低解析度放大。
- 舊存檔 schema 3 遷移新增 HP=100。
- 新增獨立主街美術場景；FastNoiseLite 水窪、倒影 Shader、三層 GPUParticles2D 雨、蒸氣粒子、PointLight2D、WorldEnvironment Glow。
- 建築／地面固定圖層在 ready 階段透過 SubViewport 烘焙成 RGBAH ImageTexture 並快取；動態演出獨立更新。
- Mobile Renderer + Vulkan + HDR 2D；三套截圖流程在寫 PNG 前做 RGBA8／linear-to-sRGB 轉換。
- 主場景 Rainport 仍然保留；TANK5 Android 原生專案不受影響。

## 尚未完成

Android 實機 60 FPS 量測、正式 Rainport 全域 palette 稽核、完整八方向動畫、各職業武器與晶片、Boss 多階段、內容整合與使用者最終美術驗收仍待完成。不可把 CI success 說成已達商業完成。

完整交接請讀 docs/NEXT_CHAT_PROMPT.md。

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

## 新 GPT 第一優先任務
1. 先查 branch `tank5/9400e-g720mc12-foundation` 的 HEAD 與 Actions；H42.4 程式 commit `b8775f7683522510d72c2160b11487b1a17643be` 已由 CI #79 驗證，先檢查最新文件 HEAD，再接續下一階段。
2. 若 CI 失敗，檢查 Godot 4.8 log，修復實際錯誤後再跑；若成功，下載最新戰鬥 artifact 並打開 1280×720 PNG。
3. 對照使用者新 Palette Lock 和 24×48 人物規格，檢查人物比例、皮膚／服裝辨識度、HUD、攻擊預告與深度排序。
4. 下一步優先完成全場景 palette mapping、64×32 菱形地磚與建築子模組，之後再拆分戰鬥模組。
5. 每輪結束更新 README、GPT_START_HERE、NEXT_CHAT_PROMPT、NEON_EDEN_PROGRESS、CHATGPT_HANDOVER、SCREENSHOT_LOG、COMBAT_DESIGN 與工作日誌。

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

## GPT 接手注意
以下新交接內容優先於較舊的 H42.1／H42.2 歷史記錄。請先看 NEXT_CHAT_PROMPT 和戰鬥設計全文。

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

## 新 GPT 接手順序
先看這個 H42.2 區塊，再讀 `docs/NEXT_CHAT_PROMPT.md` 和 `docs/NEON_EDEN_COMBAT_DESIGN.md`。必須先查最新 CI #68，再做任何下一輪修改。

**戰鬥設計必讀：** [NEON_EDEN_COMBAT_DESIGN.md](NEON_EDEN_COMBAT_DESIGN.md)。它是目前純 2D 偽 3D 戰鬥的完整設計依據。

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

## GPT 接手必讀
先讀本段 H42.1，再讀下方歷史進度。請依照 `docs/NEXT_CHAT_PROMPT.md` 執行接手工作；方向已正式澄清：純 2D 偽 3D，禁止真的 3D。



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

## H39 接手更新｜Steam／PC Godot 專案與程式化美術（2026-12-20）

**最新開發分支：** `tank5/9400e-g720mc12-foundation`  
**最新遊戲入口：** `games/neon_eden_steam/project.godot`  
**最新主場景：** `games/neon_eden_steam/scenes/rainport_world.tscn`

### 本輪產品決策
- NEON EDEN 是主產品，Steam／PC 版是一條正式收入路線。先做獨立一次性買斷 2D RPG，免費 Demo 供玩家試玩；遊戲核心不依賴訂閱、雲端 API 或 NFT。
- Android/TANK5 原生工具與 XCI／NSP Prepare 保留在原專案「生活技能／實用工具」中，不混進 Steam RPG。
- 遊戲內商城抽獎只能用正常遊玩取得的遊戲幣，獎勵以各城特色外觀為主；強化爆炸只消耗遊戲內道具，禁止付費抽卡、付費抽券與 Pay-to-Win。
- AI 隨行夥伴和跨裝置生活服務是後續延伸，不是第一版出售遊戲的必要依賴。

### 程式化美術決策（不使用圖像額度）
- 使用 Godot 4.8 stable／GDScript，純 2D。
- 場景和角色以手工像素矩陣、角色專屬 palette、程式材質、雨、燈光、反射、前後景遮擋和逐格動畫繪製；不是簡單圓形／矩形佔位。
- 程式化預覽已在對話中產生，但尚未整合成 repo 圖片；正式 runtime 畫面仍需擷取和驗收。
- 原始參考圖尚未放進 repo；如果當前聊天無法讀到原圖，沿用 `docs/NEON_EDEN_ART_DIRECTION_REFERENCE.md`，不得宣稱已精確匹配原圖。

### 首個垂直切片內容
- 雨港「消失的七分鐘」：三項線索（relay log／cargo manifest／clinic record）、季衡／余姨／黎醫師對話、公開證據／保護診所兩個結局。
- 活動：夜釣／打撈廢料、修復發電機、買熱湯、賣魚；體力、經驗、升級、NPC 關係、遊戲時間和 ConfigFile 本機存檔。
- 操作：WASD／方向鍵移動；E 對話／調查；F 釣魚；R 修理；T 買熱湯；V 賣魚；1／2 選結局；F5 存檔；F9 讀檔。
- 代碼入口：`games/neon_eden_steam/scripts/rainport_world.gd`、`game_rules.gd`、`game_state.gd`；測試 `tests/smoke_test.gd`。

### CI／證據
- Godot Core CI #2 / `50627338915` 雖顯示 success，完整 job log 有 `Identifier not found: GameState` script compile error；原 smoke test 沒有 fail-fast，因此不能列為乾淨驗證。最新提交已改為 scene 透過 `/root/GameState` 取得 Autoload，測試會在 `GDScript.can_instantiate()` 失敗時 `quit(1)`。新 CI 必須重新確認。
- commit `96001583affe9aeff5d5db37a59a7d7c0570a1e2) 的 Godot Core CI #1 / run ID `50626518629` success：Godot 4.8 stable 下載、專案解析、核心 smoke test 全通過。這是第一批邏輯／存檔測試，不是目前新雨港場景走關驗收。
- 同 commit TANK 5 validation #615 success。
- 新的可操作場景和文件更新後要重新查最新 Godot CI。明確區分：解析／單元測試／場景執行／實際截圖／完整走關／真機手把。
- H36.2 Android 畫面被判定美術與內容不合格；不得重新稱為完整遊戲。

### 必讀文件新增
- `docs/STEAM_RELEASE_AND_REVENUE_ROADMAP.md)
- `docs/NEON_EDEN_PROCEDURAL_PIXEL_ART_PIPELINE.md)
- `games/neon_eden_steam/README.md)

### 本聊天下一步
1. 查本提交後的 Godot Core CI；修正任何 GDScript／場景錯誤直至測試成功。
2. 啟動雨港場景實際截圖，核對 UI／角色／場景，再增加四方向角色動畫和室內。
3. 補更完整 tile／場景模組和可測試的碰撞、互動範圍、存檔往返。
4. 做成一段至少 30–60 分鐘、有探索和角色選擇後果的 Demo 內容，再研究市場定價。
5. 每次聊天結束更新 README、GPT_START_HERE、NEXT_CHAT_PROMPT、CHATGPT_HANDOVER、MASTER_PROMPT、Progress、Screenshot Log、Worklog，並回讀確認。

---

# GPT_START_HERE.md — NEON EDEN 專案接手入口

- **H38.2 驗證狀態校正：** Android validation #601 / `50625317760` 在 Android SDK 安裝階段因後續文件提交造成的 workflow concurrency 而 cancelled，沒有進入 APK 編譯步驟；這不是程式測試失敗。#117 Full Native 與 #568 Android validation 仍是目前可確認的應用程式原始碼建置成功證據。下一個 GPT 必須重新查最新 Actions，不可把 cancelled 當作 pass 或 fail。

> **給下一個 ChatGPT／GPT 工作階段的完整交接入口。先讀完這份，再開始改程式。**
>
> 專案不是單純的 Switch 轉檔 App。主體是 NEON EDEN 遊戲；Switch 匯入／Prepare 工具是生活技能的一部分；長期差異化目標是玩家可培養、會自主學習並能跨裝置移動的 AI 夥伴。

最後更新：2026-12-20  
GitHub：`UUPIECENO/tank5-native-optimizer`  
開發分支：`tank5/9400e-g720mc12-foundation`

## 0. 交接原則

- 使用者是非技術使用者，不會寫程式，不要讓他編輯檔案或貼命令；由 GPT 自己查、改、測、提交和記錄。
- 使用繁體中文，直接說明結果，不要堆術語，也不要要求使用者重複已經提供的資料。
- 使用者授權 GPT 自主決策並完成工作；遇到可合理自行判斷的細節，不要反覆丟選擇題。
- **每次聊天結束前都必須實際更新 GitHub 專案首頁及交接文件，並讀回核對。** 不可只口頭承諾。
- 永遠區分：規格完成、原始碼提交、JVM 測試、Android build、APK 上傳、模擬器實測、TANK5 真機實測。前面成功不能冒充後面的成功。
- 不可編造 APK、截圖、影片、下載路徑、DFINITY 資助或真機測試結果。
- 本文件是交接入口；若最新 README／GitHub Actions 與這裡的快照有差異，先查最新 repo HEAD 和 workflow，使用最新證據更新本文件。

## 1. 先讀文件（按順序）

1. `README.md`：人類可讀的最新專案首頁與產品定位。
2. `docs/NEON_EDEN_H36_VISUAL_ACCEPTANCE_FAILURE.md`：使用者實際安裝 H36.2 後的美術／內容驗收失敗原因；任何交付決策都必須遵守。
3. `docs/NEON_EDEN_ART_DIRECTION_REFERENCE.md`：使用者指定的遊戲美術方向硬性規格。
4. `docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md`：整體遊戲主規格。
5. `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`：AI 夥伴自主學習、提問、反省和共同成長完整設計。
6. `docs/NEON_EDEN_PORTABLE_AI_COMPANION.md`：AI 夥伴身份、角色培養、手機／電腦跨裝置、安全與同步。
7. `docs/NEON_EDEN_LIFE_SKILLS_AND_TOOLBOX.md`：遊戲主體與生活技能／實用工具的分類。
8. `docs/DFINITY_PARTNERSHIP_AND_REVENUE_PLAN.md` 及 `docs/DFINITY_PARTNERSHIP_PITCH.md`：ICP 技術合作、資助現況與收入方式。
9. `docs/NEON_EDEN_PROGRESS.md`、`docs/NEXT_CHAT_PROMPT.md`、`docs/CHATGPT_HANDOVER.md`、最新 Worklog 和 Screenshot Log：歷史、現況和下一步。

## 2. 產品定位（不可偏離）

### A. 主產品是遊戲

**NEON EDEN：AFTERLIGHT** 是主產品：原創純 2D 城市冒險／生活 RPG，重視探索、劇情、NPC、角色成長、生活技能、製作、社交、城市活動和裝備經濟。

- 不是 3D，不是 2.5D。
- 以使用者提供的高細節 2D 像素遊戲畫面參考為最高優先級。
- 使用者曾提供的參考原圖尚未保存到 repo；若新工作階段讀不到原附件，不能杜撰其具體細節。先繼續整理規格和技術，不得拿錯風格代替。
- 不得再用圓形頭＋方形身體、單色膠囊、空白背景、幾條雨線冒充完成美術。
- 先完成一個真正精緻、有完整街景的雨港小區域和正式角色 sprite，再擴大地圖。

### B. Switch 工具是生活技能，不是主產品

- XCI／NSP 匯入、原生 Prepare、遊戲庫與啟動工具，統一放在「生活技能・實用工具」。
- 未來可加裝置診斷、控制器管理、檔案管理、截圖、備份等工具。
- 不得宣稱每個 XCI 都轉成獨立 Android APK。實際是依支援格式匯入／整理、內部封裝或 direct path，由 TANK5 原生執行環境 Prepare／啟動。
- 目前首頁單一 XCI 檔案選取流程仍有缺口；必須逐項驗證格式及遊戲相容性。
- 首頁應先看到 NEON EDEN；工具是次要入口；遊戲內 Start／Menu → 生活技能 → Switch 遊戲工具箱，處理完能返回遊戲。

### C. AI 隨行夥伴是遊戲養成的延伸

玩家先在遊戲中認識、招募、培養人物。部分人物未來可成為真正 AI 夥伴，擁有穩定 Companion ID、外觀、個性、關係、專長和主人允許同步的記憶；可在 Android、Windows、平板等裝置間延續同一角色。

**H38 使用者最新決定：AI 必須能自主學習、主動提問、探索、反省、修正，像養成孩子一樣與主人共同成長。** 不是只加聊天視窗。必須先讀 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`。

## 3. 自主學習功能：具體要求

AI 夥伴的長期學習循環：

`觀察 → 發現未知 → 主動提問／研究 → 安全試做 → 評估結果 → 記憶／技能版本化 → 下次任務驗證`

必須實作：
- 五種記憶：主人偏好、共同經歷、已驗證知識、技能、未知／待問事項。
- 來源、日期、信心、狀態、過期與更正紀錄。
- Curiosity Queue：自己生成未知問題，依價值排序，不打擾主人。
- 提問可回答／稍後／跳過／停止此類問題；不重複問已回答事項。
- 受控自主研究，只能用主人授權的資料與工具；外部資訊記來源及日期。
- Skill Card：把已驗證流程變成可重用技能，附前置條件、權限、測試和回復方式。
- Reflection & Evaluation：比較新舊流程實際結果，不可只由 AI 自己宣稱進步。
- 版本化、主人可檢查／更正／刪除記憶、回復舊技能和暫停自主學習。
- 角色個性可在互動中形成，但不得假裝有人的主觀意識、用悲傷／嫉妒／內疚操控主人。

不要宣稱能任意自我改寫底層模型。第一階段以持續記憶檢索、受控研究、技能卡、回饋和客觀評估變得更可靠；如未來需微調模型，必須有主人明確同意、資料可刪除、版本可回復。

## 4. 安全權限（不可降低）

- 觀察：只看使用者提供或明確授權的資料。
- 自主研究：只用明確授權的資料來源。
- 建議：可主動提出計畫、問題和改善方式。
- 低風險執行：僅限事先核准、範圍清楚、可逆的任務。
- 高風險操作：刪除、安裝、付款、對外傳訊、修改系統設定，每次重新確認。
- 遊戲親密度或「信任我」不等於現實裝置授權。
- 不暗中錄音／錄影／監控鍵盤；不接觸密碼、PIN、2FA、助記詞或私鑰。
- 每台手機／電腦獨立配對和授權，可隨時撤銷。ICP Canister 不直接遠端執行設備命令。
- 私人記憶預設在用戶端加密；Canister 不存明文或解密金鑰。

## 5. ICP／DFINITY 商業方向

- NEON EDEN 是面向一般玩家的遊戲。
- **EDEN LINK** 是 ICP 技術層：Companion ID、使用者關聯、裝置配對／撤銷、權限狀態、加密記憶封包版本、任務狀態和 Agent-ready API。
- ICP 不用來存 AI 模型，也不把私人明文記憶公開放鏈上。
- DFINITY Developer Grants 依 2026-09-14 官方論壇資訊當時仍暫停，無活躍 DeAI grant／RFP 和候補名單；不要把 grant 當作確定收入。
- DFINITY Agentic Enterprise 文件列合作聯絡方向 `partnership@dfinity.org`，可先做技術諮詢／試點探討，不代表資助或採購承諾。
- 提案文件已建立，但尚未寄出，尚未取得資金。
- 收入方向：遊戲銷售／支持者、AI 夥伴進階服務、BYO AI／本機模型方案、EDEN LINK SDK／B2B、真正開放時的生態資助。不得先承諾無上限雲端推理。

## 6. 已知真實程式／測試狀態快照（2026-12-20）

- Repo：`UUPIECENO/tank5-native-optimizer`
- 開發分支：`tank5/9400e-g720mc12-foundation`
- 最新 UI／導航原始碼包含首頁主遊戲優先、生活技能工具分類、Switch 匯入／工具錨點、遊戲內兩層生活技能選單、返回 NEON EDEN 入口。
- Full Native #117 / ID `50622441910`：**全流程 success**，第 9 步世界規則驗證、第 10 步原生 Prepare、第 11 步 ARM64 APK、第 12 步 APK 內容驗證、第 13 步 artifact 上傳皆成功。
- Android validation #568 / ID `50622675249`：**success**，Android debug APK 的 UI／launcher build 和 artifact upload 成功。
- 這證明程式可編譯和自動測試，不代表 Emulator、TANK5 真機或手把導航已實際驗收。
- 先前 H36.2 APK 的使用者截圖驗收失敗：幾何人形與空白背景不符合美術要求。H36.2 只能稱 Android 操作骨架／規則驗證技術原型，不能再宣稱完成遊戲。
- H37 首頁／工具導航目前也未取得 Emulator／真機互動截圖。不可把 CI success 當遊戲體驗驗收。
- AI 隨行夥伴、自主學習引擎、EDEN LINK Canister、Android／Windows 端點和跨裝置同步目前都是規格，尚未實作。

**重要：** 下一個 GPT 一開始要重新查 Actions。若 #117 最新狀態已被新 run 覆蓋，優先看最新 head SHA；不要把取消的 runs 當作測試失敗，也不要把較舊成功 artifact 當作包含新功能。

## 7. 下一階段優先順序（由高至低）

1. **美術重做：** 依使用者參考方向先完成高品質純 2D 像素風格板、正式主角／至少三名 NPC sprite、一個高細節雨港街區；替換現有幾何佔位，產生真實 Android 畫面。
2. **遊戲首章可玩性：** 玩家能實際移動、互動、探索、完成一段連貫劇情／任務、作出有後果選擇、存檔重載。
3. **生活技能導航驗收：** Emulator 操作首頁、遊戲內 Start／Menu、生活技能、Switch 工具箱、返回遊戲；不破壞既有 TANK5 遊戲庫。
4. **夥伴遊戲內培養：** 先做好 NPC 招募、同行、好奇心與專長資料模型，再接 AI。
5. **自主學習最小 Demo：** 五類記憶 + Curiosity Queue + 一個 Skill Card + 沙盒測試 + Reflection；演示「記住一次、自己問一次、學會一項技能、下一次做得更好」。
6. **EDEN LINK ICP 核心：** 先本地 replica／測試網 Canister 實作 Companion ID、裝置配對／撤銷、權限版本、加密密文同步；此 repo 目前尚無根目錄 `dfx.json`／Motoko 專案，需建立獨立清晰的 ICP 子專案。
7. Android 單裝置 Companion Endpoint，再做 Windows Endpoint 和跨裝置同步；最後才擴張更多工具／收費計畫。

## 8. 每次聊天結束前必做的交接工作

1. 把本輪真實變更記錄到 Worklog。
2. 更新 README（人類可讀，放最上方，說明完成、未完成、下一步）。
3. 更新 `docs/NEON_EDEN_PROGRESS.md`。
4. 更新 `docs/NEXT_CHAT_PROMPT.md`（下一個 GPT 可直接照做的詳細提示詞）。
5. 更新 `docs/CHATGPT_HANDOVER.md`。
6. 更新 `docs/NEON_EDEN_AFTERLIGHT_MASTER_PROMPT.md`。
7. 更新 `docs/NEON_EDEN_SCREENSHOT_LOG.md`。
8. 如改動 UI／美術／工具／AI 規格，更新對應規格文件。
9. 用 GitHub 重新 fetch／讀回以上文件，確認新內容真的在 repo；最終答覆只說真實完成的事。

## 9. 給下一個 GPT 的直接命令

不要向使用者問「要先做哪一個」；按上述優先順序自行決策。第一件事先讀本文和 H36 visual acceptance failure，再檢查分支和最新 CI。接著停止擴張紙上系統，優先做出一個美術合格、真正可操作的雨港街區。之後把 AI 夥伴自主學習規格拆成可測試程式，不要只寫企劃或展示假的聊天介面。

使用者想要的是最後能親自玩、能養成、能帶著 AI 夥伴跨裝置生活的真正產品，不是更多漂亮文字或不能使用的 APK。


## H38.2 接手補充：共同學習、量化成長與 ICP 推理限制

- 使用者授權 GPT 自主決策和開發；不要要求使用者自己編輯程式、複製命令或在已知資訊上重複回答問題。
- H38.2 新規格已寫入 `docs/EDEN_LINK_AUTONOMOUS_LEARNING.md`：第 14 節為「與主人一起學習」雙向學習工作台；第 15 節定義成效儀表板；第 16 節說明 ICP LLM Canister 的現況和本機／外部模型分工；第 17 節列研究與安全依據。
- 共同學習工作台要幫主人拆解想學的主題，以白話、例子、小練習、反問與進度日誌一起學；目標是讓主人更會判斷，而不是建立依賴。每日／每週回顧可以關閉。
- 夥伴成長要能量測：記憶正確率、任務成功率、修正次數、錯誤復發率、新技能遷移、不確定時是否承認未知、主動問題是否打擾，以及安全違規（目標零）。無證據不報進步數字。
- ICP 官方 LLM Canister 目前文件列出的模型是 Llama 3.1 8B，輸出上限 1000 tokens，免費只在 initial rollout；不要把它描述為永久免費或足以取代高階推理。ICP 主要負責身份／權限／密文同步索引，模型與本機工具分層。
- 最新程式 build 狀態仍為 Full Native #117 success 與 Android validation #568 success；這些驗證的是 H37 遊戲首頁／生活技能導航，不是自主學習功能。H38.2 為文件／規格更新，尚未新增 AI runtime。


### H38.2 驗證快照更新

- Full Native #117 / `50622441910`：完整成功，含 NEON EDEN／TANK5 世界規則、Native Prepare、ARM64 APK、驗證與 artifact upload。
- Android validation #568 / `50622675249`：成功，含 Android debug APK build 與 upload。
- H38.2 文件同步後，Android validation #601 / `50625317760`（head `74f378a`）正在執行；#598 因並行限制取消，不是測試失敗。接手時要查最新 Actions，不可沿用舊狀態。
- 這些 build 都不等於 Emulator 走關、正式美術合格或 TANK5 真機／手把驗收。


## H39.1 角色像素圖集重構（2026-12-20）

- 新增 `games/neon_eden_steam/scripts/pixel_character_atlas.gd`：玩家、季衡、余姨、黎醫師各自擁有獨立輪廓、服裝像素矩陣、色彩方向與兩張走路影格；不使用生圖額度。
- `rainport_world.gd` 改由圖集讀取角色影格，NPC 有輕微待機循環，玩家移動時切換步行影格；保留原本遊戲互動與規則。
- Smoke test 新增四角色資料、玩家動畫影格差異、角色輪廓差異與未知角色安全回傳檢查。
- 本輪仍是程式化像素美術的第一階段，不等於已達正式商業美術品質；下一步要擴充四方向動畫、人物表情與更多動作，並改善可探索空間與碰撞。
