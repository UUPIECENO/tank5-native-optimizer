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

# H35 目前實作狀態補充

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

## H34：極簡探索 HUD 與控制器優先（2026-12-20）
- 原始碼：`android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java`。
- Source commit：`d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`。
- `drawHud()` 已改為探索畫面只顯示小型生命值；移除常駐遊戲標題、任務目標卡、CRED／醫療包／彈藥／轉運票數字列、24H 派工按鈕和底部操作說明。
- 觸控模式保留透明移動圓盤與 A／B／X 簡單圖示；小型右上選單圖示開啟生活派工面板。觸控按鈕 hitbox 已同步調整。
- 新增實體控制器來源檢查：遍歷 Android InputDevice，排除 virtual device，辨識 SOURCE_GAMEPAD／SOURCE_JOYSTICK；偵測到實體控制器時隱藏虛擬移動盤與觸控動作按鈕，並忽略一般世界觸控控制。既有 KeyEvent／Joystick 軸輸入保留。
- Start／Menu 目前仍直接開啟本地生活派工面板；完整主選單與生活選單導覽仍未製作。對話／toast 只在玩家互動或系統事件後短暫出現。
- 不改動存檔格式、G1-a 任務流程或 LocalDispatchLedger。此修改尚未證明 USB／Bluetooth 真機自動隱藏行為已通過。
- CI：完整 ARM64 APK run #83（ID `50614475295`）目前 in_progress；NEON EDEN validation #389（ID `50614475380`）目前 pending。等待最新狀態確認前，不得宣稱成功。
- 沒有 Emulator PNG、影片或 TANK5 真機截圖。人物與城鎮仍是 Canvas 幾何佔位美術，尚無正式 2D sprite／tilemap。

## H34 美術品質升級：2077 氣質的原創純 2D（2026-12-20）
- 不再採用粗糙低解析像素小人或幾何色塊作最終人物。角色改為**高精緻度 2D 手繪／數位繪製 sprite**：成熟成人比例、可信的頭身與四肢、清楚五官、髮絲分束、服裝層次、縫線／磨損、材質反光、義體機構與小型識別細節。
- 風格目標是成熟賽博龐克動畫電影的角色設計，將《Cyberpunk 2077》的氣質重新創作成可逐格播放的 2D 角色；不可複製原作角色、服裝、Logo、介面或美術素材。
- 世界場景採高完成度等角／斜俯視 2D 背景與分層 sprite：建築結構有前後遮擋、窗內生活、招牌、潮濕地面反射、雨霧、冷暖光源和有辨識度的街區陳設。不要用大量隨機霓虹字代替環境設計。
- 角色必須在縮小到手機實際遊戲尺寸時仍能讀懂輪廓、服裝和動作；特寫肖像可另用高精度 2D 立繪。兩者共用同一角色設計稿與色彩設定。
- 正式資產規格：透明背景 PNG／WebP sprite atlas；方向、動作、影格順序以 manifest 描述；來源檔保留分層（例如 Krita／OpenRaster／PSD），輸出由可重複的 asset build 產生。每張圖有授權與來源紀錄。
- 優先完成玩家、霧雀、季衡、黎醫師、巡邏機械五組可辨識角色；玩家至少待機、行走、跑步、互動、攻擊、受擊六種動作。不可先做大量低品質 NPC。
- 本條是品質門檻與資產製作規格，不代表目前 Android 專案已經擁有正式 sprite；現有 Canvas 仍有幾何佔位人物。

# NEON EDEN：AFTERLIGHT — H32 專案實際盤點與交接

日期：2026-12-20  
Repository：UUPIECENO/tank5-native-optimizer  
Branch：tank5/9400e-g720mc12-foundation  
H32 視覺／生活方向 commit：88a3f4b1a65661b35be724e280a777b28e168427  
H32 提示詞／進度／交接 commit：16fbea5224109ffbbcf6243185badeb397624fdd

## 1. 專案定位

本 repository 是 TANK5 Native Optimizer / Peanuts Native Android App，並加入獨立 Android 原生 RPG「NEON EDEN：AFTERLIGHT」。NEON EDEN 不是獨立 PC 遊戲；它以獨立 Activity 與原本 Switch 匯入／Prepare／執行工具共存。不得為 RPG 改動破壞原有 Switch Native 功能。

## 2. 真正的視覺方向

使用者最新確認：
- 純 2D，參考 RO、Tree of Savior 的 2D RPG 角色與場景美術品質。
- 可參考 Fallout 2 的等角 2D 構圖、廢土場景與環境敘事。
- 不做任何 3D 模型、3D 場景、3D 相機、3D UI，不稱 2.5D。
- HUD 精簡，避免免洗手遊式滿版按鈕、常駐任務面板、資源長列與過度提示。
- 遊戲需有手動移動探索和類似 Mabinogi 的生活沉浸感，而非只有戰鬥／刷裝。

## 3. 實際 Android 程式入口

MainActivity 的 TANK5 首頁有「進入 NEON EDEN：霓虹伊甸」入口，啟動 NeonEdenActivity；AndroidManifest 已註冊獨立橫向 Activity。NeonEdenActivity 自己管理全螢幕、生命週期、螢幕常亮與控制器 KeyEvent。NeonEdenCanvas 是單一 Android View，直接用 Android Canvas/Paint 繪製遊戲世界與 HUD。

### NeonEdenCanvas 現況
- 虛擬世界大小約 4200×1800，雨港下層單一主要街區。
- 地面、建築、招牌、NPC、玩家、巡邏機械均由幾何圖形直接繪製。
- 手動虛擬搖桿移動、相機跟隨、簡單建築阻擋。
- 三位 NPC：霧雀（主線）、季衡（有限庫存補給商）、黎醫師（診所支線）。
- 可互動資料終端，推進「第七分鐘失蹤」主線線索。
- 補給商店出售醫療包、彈藥包和已探索站點轉運票。
- 診所補給支線：從季衡買醫療包交給黎醫師。
- 一台簡易巡邏機械、玩家射擊／彈藥、生命值、急救包。
- 本機 SharedPreferences 原型存檔保存位置、任務、CRED、物資與店舖庫存。
- 目前沒有正式 tilemap、sprite sheet、動畫、尋路、複雜敵人 AI、多房間地圖或 Boss。

### 舊 HUD 為何看起來雜
drawHud 同時常駐：
- 大標題、地區、章節文字、CRED／藥劑／彈藥／轉運票數字。
- 生命條。
- 主線和支線兩行目標卡。
- 左下大型固定搖桿。
- 右下互動／射擊／急救三個固定按鈕和操作說明。
- 右上常駐大型「24H 派工」。
- 底部對話或 Toast。
這是原型功能測試 HUD，不是最終介面。下一步應改成常駐生命／必要狀態＋小型可收合地圖＋最少操作；互動鍵在附近有互動目標才出現；24H 派工移入生活頁或工作板。

## 4. 已有本機派工和加密存檔

H29 派工：拆解回收、屋頂共生菜園、街區補給跑腿。每 24 小時最多領一輪，不補領缺席天數。Local CRED 和普通材料不轉成全球資產。LocalDispatchLedger 是本機規則帳本；故事／派工獨立 slot 使用 Android Keystore key、AES-GCM、AtomicFile 和 no-backup app 私有路徑。
- 這可防普通存檔直接編輯，但無法保證 Root／Hook／控制整個執行環境的 Android 絕對安全。
- 離線裝置時間不可用作全球資產驗證。
- HybridWorldBoundary 明確禁止 Local CRED 轉 World CRED、ICP 或鏈上資產。
- Global → Local 的權威職業／等級／Boss 解鎖 profile 尚未接入，目前仍是 Starter-only。

## 5. 六城 18 職業和神機錯亂規則模型

CareerMorphologyProgression.java / CareerMorphologyProgressionJvmTest.java：
- 創角純肉身人類。
- 六城每城三條特色職業，共 18 條；每條職業有義肢、四個招牌技能與生活技能。
- 跨城職業需四段偷渡：未標記邊境路線、假身份、當地接應者、目標城市試煉，再完成當地導師職業任務。
- 第一件一般職業義肢永久關閉 Contract Zero 資格。
- 神機錯亂者只可在中央 ZEROHEART 核心由未轉職、未改造肉身人類閱讀風險後自願接取。
- 三棵技能樹：神經暴走、鋼骸獵殺、零心共鳴。
- 過載推高神經失序；達 100 負荷觸發受限 12 秒失控反應和神經傷疤，不會自動攻擊隊友、平民或友方 NPC。
- 一般職業死亡不噴裝、不扣 CRED；神機錯亂者死亡等級／階位歸 1、技能節點／共鳴／過載歸零、加神經傷疤和復歸疲勞，最多從合格穿戴欄掉一件原資產，測試期保留 180 秒。
- 這是 deterministic Java domain model 和 JVM tests，不是已接上線上權威世界服務。

## 6. 六城城主流亡與反攻規則模型

CityLordExileProgression.java / CityLordExileProgressionJvmTest.java：
- 六城原城主就是原城 Boss NPC。某城首次被有效公會攻城攻陷後，原 Boss NPC 不死亡，流亡至中央 ZEROHEART。
- 城主帶走本城獨有科技，提升中央 Boss，開啟中央城該城市對應隱藏區。
- 六位城主全部流亡後，神機錯亂者陣營公會才可組織反攻。
- 反攻時該城原城主 Boss NPC 會親自在神機錯亂者攻擊側作戰，不是寵物或玩家控制單位。
- 反攻失敗，原城主退回中央城；成功則同一位原城主回城恢復城主／Boss NPC 身分。
- 城市成功奪回後淨 CRED 由所有合資格神機錯亂者帳號平均分配，不只勝利公會；整數餘額結轉，分配冪等。
- 目前只有 Java 規則模型／JVM tests，尚無多人攻城畫面、Boss AI、Canister 或收益 UI。

## 7. 瑪奇式生活世界 — 新增的核心體驗

NEON EDEN 應讓玩家可以只做生活和探索而長期投入：
- **採集：** 採礦、拆解、打撈、拾荒、釣魚、植物採集。
- **園藝：** 種植普通植物、季節作物、照護生態缸與共生花圃；住宅不是稀有戰鬥資源的印鈔機。
- **製作：** 料理、藥劑、鍛造、縫製／染色、木作家具、電子工具。
- **文化：** 原創旋律演奏、舞蹈／表情、坐下休息、攝影與旅行日誌。
- **社群：** 營火聚會、分享料理、玩家擺攤、公會後勤、節慶活動。
- **經營：** 商隊、貨運、鑑價、加工、供需與已探索路線；需親自走路線，不一鍵瞬移套利。
- **寵物：** 賽博寵物照護、餵食、互動、陪伴、外觀與拍照。
- **NPC：** 工作／休息日程、關係、記憶、不同天候和城市事件下的反應。
- 所有角色都能學生活技能；職業只提供專精。24 小時派工是輕量補充，不替代手動操作。
- 公共旅舍、溫室、營火和工作台保證未購屋玩家也能玩完整生活系統。
詳見 `docs/NEON_EDEN_H32_LIVING_WORLD_LIFE.md`。

## 8. 全球／ICP 實際狀態
完整 Git tree 盤點為 7,856 paths（遞迴未截斷）。未找到 dfx.json、Motoko／Rust Canister、.did、NEON EDEN website、web frontend 或全球帳號 API。不能宣稱 ICP 世界已部署或玩家已可付款／交易。

## 9. CI 與測試證據
- H29 Full Native #63 成功，source 0ea848a；只代表 H29 完整 APK build。
- H30/H31 quick validation #363 成功，source 71352b9；只證明快速 JVM／Android 驗證。
- 同 source Full Native #78 失敗，在「Validate TANK 5 hardware and NEON EDEN world rules」步驟失敗。
- H31 docs Android debug #369 成功，source 78e96bc；只證明 Android ARM64 debug APK build/upload，不是 Full Native Prepare，也不是 TANK5 真機。
- H32 新規格提交後需重新查 Actions；不能將任何舊 run 當成最新 H32 全功能 build。
- 尚無 Emulator 實際啟動畫面／PNG artifact，無 TANK5 真機截圖和操作驗收。

## 10. 下一階段建議順序
1. 精簡 Canvas HUD，保留操作和原有玩法，不刪除商店／支線／派工。
2. 建立純 2D tilemap／sprite pipeline，先雨港單一街區，包含圖層遮擋、行走方向動畫、NPC 與一種敵人。
3. 做出至少 5 位有日程 NPC、可操作釣魚、採集／打撈、種植、料理、生活工藝、營火分享的雨港生活切片。
4. 讓一條生活支線實際改變「第七分鐘失蹤」主線線索或捷徑。
5. Emulator 自動啟動／截圖 artifact 和 JVM／instrumentation tests；再進行 TANK5 真機測試。
6. 再做六城、中央城、職業技能動畫、Boss、多人反攻和 ICP Canister。
7. 每次聊天結束前更新 README 首頁、Progress、Master Prompt、Next Chat Prompt、Handover、Worklog、Screenshot Log；README 首頁要一眼顯示「本次完成／尚未完成／下一步」。

