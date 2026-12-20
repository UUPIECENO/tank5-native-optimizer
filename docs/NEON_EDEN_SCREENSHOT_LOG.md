# H36 最新進度｜第 09 號月台室內與列車關卡（2026-12-20）

- **最新完整建置：** Full Native #110 / ID `50618158235`：第 9 步「遊戲規則與 NEON EDEN 世界驗證」已 **success**；第 10 步「原生 Prepare 引擎」仍在 `in_progress`；完整 ARM64 APK、內容驗證及 artifact 上傳尚未完成。
- **最新 Android validation：** #476 / ID `50618158142` 在 Android SDK 安裝階段被取消（concurrency cancel-in-progress），不是測試失敗，但也不算通過；目前以 Full Native #110 第 9 步成功作為規則驗證證據。前面的 #104／#108 與 #470／#474 同樣是併行工作流程取消。
- **上一個成功 APK：** Full Native #97 / artifact `17362606013`（App version 0.1.2）。它早於 H36 月台更新，不能當成包含本輪新內容的 APK。
- **第 09 號月台新增：** 入口後可進入獨立室內；A/C 電源接通、B 電源斷開；時鐘校準至 00:07；取回三段記憶片段；三項完成才可打開車門，並實際步行穿過列車車廂，到深處記憶核心選擇四種結局。入口不會直接跳出結局面板。
- **防繞關卡：** 車廂未解鎖前使用完整車體碰撞，阻擋側面、垂直或斜向繞過封鎖。
- **存檔：** 加密存檔升級 v5；保留 v3／v4 讀取與遷移，保存解謎狀態、月台所在區域及離開時的雨港位置。
- **控制器：** A 互動／確認；B 返回／取消（在月台內返回雨港）；X／肩鍵攻擊；Y 使用醫療包；Start／Menu 開啟主選單。觸控 B 返回、X 攻擊。
- **新增驗證：** `Platform09InteriorPuzzleJvmTest` 測試門檻、開關邏輯、時鐘循環、記憶片段去重、存檔往返及損毀資料拒絕。本機 JVM 測試已輸出 PASS；#110 仍需完成雲端完整建置。
- **玩家導覽：** [雨港第一章](NEON_EDEN_H35_RAINPORT_PLAYABLE_CHAPTER.md)；[第 09 號月台完整玩法與限制](NEON_EDEN_PLATFORM09_INTERIOR.md)。
- **本輪程式提交：** 月台／車廂與解謎模型提交分別見 `7540963`、`477b5fd`、`004c23c`、`28d0a38`、`d8e823a`、`e2f3720`、控制器修正 `8b76c2f`；CI workflow 更新 `a80ce2c`。
- **尚未完成的證據／品質：** 尚無 Android Emulator 實際走關 PNG／影片、尚無 8849 TANK 5 USB-C／Bluetooth 手把真機驗收；人物、NPC、建築與月台仍使用 Canvas 幾何佔位，正式高精度純 2D sprite／tilemap／分層遮擋／逐方向動畫仍待完成。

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
