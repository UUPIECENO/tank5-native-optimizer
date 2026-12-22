# NEON EDEN — H29 本地生活台與 24 小時派工實作

> 2026-12-20｜工作分支：`tank5/9400e-g720mc12-foundation`  
> 本文件描述新增的 Android 原始碼接線。CI、APK、模擬器與 TANK5 真機結果必須以本文件更新後的 Actions 證據為準。

## 1. H29 交付範圍

H28 原先只有 Java 規則模型；H29 把本地派工接到既有 `NeonEdenCanvas`，並將派工帳本與現有雨港劇情存檔接入 Android Keystore 加密儲存。

### 玩家實際操作

1. 在雨港遊戲 HUD 右上方點「24H 派工」；手把也可按 Start／Menu 開啟。
2. 玩家選擇本輪工作：拆解回收、屋頂共生菜園、街區補給跑腿。
3. 第一次按「開始 24 小時派工」只啟動計時，不立即發獎。
4. 24 小時後，玩家回到遊戲再次點擊，領取上一輪 Local CRED 和素材，並開始下一輪。
5. 玩家可以在倒數中選擇下一輪工作；目前正在執行的工作不會中途更改。
6. 缺席多日仍只領取一輪，不補發多輪。

目前初階收益為每輪 20 Local CRED；基礎素材分別為廢料 4、共生草藥 4、補給印記 2。派工沒有背景常駐服務，也不要求玩家開著 App 掛機。

## 2. 實際程式檔案

| 檔案 | H29 變更 |
|---|---|
| `LocalDispatchLedger.java` | 新增本地派工帳本；保存週期、工作類型、Local CRED、素材與 revision。 |
| `LocalIdleEconomy.java` | 新增經加密資料還原派工週期的 `State.restore`。 |
| `NeonEdenCanvas.java` | HUD 派工入口、觸控與手把操作、倒數、工作卡、素材餘額、領取按鈕。 |
| `AndroidLocalSaveVault.java` | 新增獨立 slot 儲存；不同用途使用不同檔案，仍共用 Android Keystore AES 金鑰。 |
| `HybridEconomyRulesJvmTest.java` | 加入派工帳本序列化還原、24 小時領取、餘額與回撥時鐘測試。 |
| `.github/workflows/tank5-native-apk.yml` | 將 LocalDispatchLedger 納入 Full Native JVM 測試編譯與執行。 |

## 3. 本地存檔

- 雨港劇情存檔 slot：`story_world`。
- 本地派工帳本 slot：`daily_dispatch`。
- 儲存位置：App 私有 `noBackupFilesDir/neon_eden_local/`。
- 加密：Android Keystore 非匯出 AES-256 金鑰 + AES-GCM 驗證標籤。
- 寫入：`AtomicFile` 原子寫入。
- 舊版 `SharedPreferences(neon_eden_local_demo)` 只在新加密存檔成功後才清除；如果加密資料驗證失敗，不會退回讀取舊明文檔案以免覆蓋或重置資料。
- 劇情存檔和派工帳本是不同 slot，互不覆蓋。

## 4. 不能宣稱的事情

- 加密存檔不是反向工程或 Root 防護的絕對保證；它會提高一般檔案修改門檻，但不能阻止記憶體 hook、修改 App 程式、回放有效舊存檔或竄改裝置時間。
- 離線手機沒有可信全球時鐘。派工目前會偵測已記錄時間倒退並拒絕發獎，但不能證明前推裝置時間一定是真實經過 24 小時。
- 上述限制只允許影響 Local World；Local CRED 和素材不能交易、兌 ICP、轉 World CRED、鑄造全球裝備或取得 ICP 權益。
- H28 的 Global → Local progression 規則模型仍未接到真正的 Internet Identity／權威 Canister profile。H29 面板目前明確使用 Starter profile，只有三種新手工作；不得把本地自己填入的全球職業／等級當成有效資料。
- 沒有成功 Actions 結果前，不可宣稱 H29 原生 APK 建置通過；沒有 Android PNG 前，不可宣稱已有模擬器或 TANK5 實機截圖。

## 5. 自動測試範圍

Full Native workflow 會編譯／執行：

- TANK5 hardware identity tests。
- Eclipse Junction world-state tests。
- Hybrid economy tests：24 小時單輪、不補發多輪、帳本序列化還原、Local CRED 和素材領取、時鐘倒退不發獎、損壞 payload 拒絕、AES-GCM 密文篡改及錯誤金鑰拒絕。
- 完整 Android ARM64 Debug APK build、原生 Prepare engine 與原有 package validation（由 Full Native workflow 執行）。

H28 前一輪 quick validation run #317（commit `381cd9d`）成功，**它不是 H29 新程式的測試證據**。H29 Full Native run #62 已確認 JVM rules validation 與真正 on-device Prepare engine step 成功，但 Gradle APK compile 因 `resourceDisplayName(Resource)` 未定義而失敗。已修正為 `dispatchResourceName(Resource)`（commit `0ea848ace13dd740631040017ac58488535cdc69`）；新 Full Native [run #63](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206) 已再次通過 JVM rules validation 與 Prepare engine，最後查詢時 Gradle APK build 仍在執行，不能當成 APK 成功。

## 6. 下一階段

1. 讀取 H29 Full Native Actions 的測試與 APK 結果，失敗就先修正。
2. 加入 Android Emulator UI test／截圖 artifact；截圖必須來自實際執行中的 App。
3. 建立權威 global profile snapshot API，使用服務端簽章或 Canister 查詢資料；失效／離線則退回 Starter profile。
4. 將全球職業、等級、Boss 勝利、裝備精通接到本地工作卡和收益階級。
5. 後續再建 ICP Canister 與全球大世界；任何本地資料不得變更全球資產。


## H29 compile 修正補記

上一輪 Android Java compile 指出 `resourceDisplayName(Resource)` 未定義；現改為該 Canvas 已存在的 `dispatchResourceName(Resource)`。這是單一顯示文字方法名稱修正。Full Native run #63 正在重新執行完整 APK build，結果需以 Actions 最終狀態核對。


## H29 Full Native 最終驗證 — run #63 success

- [Full Native run #63](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206) completed / success；source commit `0ea848ace13dd740631040017ac58488535cdc69`。
- H29 rules tests、Prepare engine、完整 Gradle APK、Prepare 資產驗證、zipalign 16 KiB、apksigner、16 個 ARM64 ELF alignment 與 artifact upload 全部通過。
- [APK Artifact ZIP](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206/artifacts/17358637987)，artifact ID `17358637987`；到期 2027-01-19 09:41:05 UTC。
- ZIP SHA-256 `b77ac7ec357efb0a1642d045d1319e41bd96ecbe1b5495501845fdd3680c7878`；APK SHA-256 `8dcc376d73bef25de100ed7fc216eaa6d32103fef073d727b47d8e46ed479b4d`。
- APK：`dev.nxnative.android.tank5` / 0.1.2 / versionCode 100200 / arm64-v8a / 142,143,026 bytes。
- #62 的單一 `resourceDisplayName` 方法引用錯誤已修正為 `dispatchResourceName`，#63 重新完整建置成功。
- Emulator PNG 與 TANK5 真機驗收仍未完成。


[H29 Debug 簽章與本機存檔安全](TANK5_DEBUG_SIGNING_AND_SAVE_SAFETY.md)；Run #30 與 Run #63 APK 的 signer 憑證不同，若手機已有舊測試版，不得直接解除安裝或清除資料。固定 Release key 尚未配置。


## Transaction invariants and regression coverage (2026-12-23)

A valid claim is applied as one logical transaction. Before changing any member of the ledger, `tap` now computes the next revision and every resulting CRED/material balance. If any checked addition or revision increment overflows, the operation throws and leaves the serialized ledger byte-for-byte unchanged. A restored active cycle is rejected when its start timestamp is later than the last timestamp observed by the ledger.

The JVM regression suite seeds three boundary states (CRED at its cap, the completed resource at its cap, and revision at `Long.MAX_VALUE`). For each, it attempts a completed claim and asserts that the pre-failure and post-failure encoded bytes are identical. It also verifies rejection of an impossible restored clock ordering. The dedicated `neon-eden-invariants.yml` workflow will provide the execution result; source changes alone are not evidence of a passing test.


## Global profession → local job unlock matrix (2026-12-23)

The Android rule calculator implements and the JVM regression suite exhaustively checks this matrix. Three starter activities are available to every profile: Salvage Run, Rooftop Garden and Neighborhood Courier. Profession-specific activities are gated as follows:

| Global profile | Minimum global level | Local job |
|---|---:|---|
| Merchant | 10 | Merchant Caravan |
| Ghost | 10 | Night Relic Survey |
| Signalist | 10 | Signal Calibration |
| Breaker | 20 | Mech Workshop |
| Interface | 20 | Glasshouse Research |
| Glitched | 20 | Anomaly Study |
| Any profile with at least one global Boss-cycle win | — | Boss Memory Research |

No profession unlocks another profession's job. This is content access only: it does not mint World CRED, transferable gear, NFTs or other canonical assets. The regression matrix covers every level from 1 through 100, every profession enum (including the unclassed starter profile), zero/one Boss wins and every job enum; it also checks the derived unlocked-job count and blueprint-tier cap.



## Per-job resource yield contract (2026-12-23)

Every completed 24-hour local activity awards its configured base material plus the current global-level material bonus. The resource belongs to the **completed** activity; selecting a different next activity does not change the previous reward.

| Local job | Material | Base amount |
|---|---|---:|
| Salvage Run | Scrap | 4 |
| Rooftop Garden | Herb | 4 |
| Neighborhood Courier | Courier Stamp | 2 |
| Merchant Caravan | Courier Stamp | 5 |
| Night Relic Survey | Relic Dust | 2 |
| Signal Calibration | Data Shard | 3 |
| Mech Workshop | Mech Part | 5 |
| Glasshouse Research | Bio Sample | 5 |
| Anomaly Study | Anomaly Fragment | 1 |
| Boss Memory Research | Memory Echo | 2 |

The regression suite starts and claims every job independently, verifies its resource ID and quantity, verifies the Lv.80 +4 material bonus, and selects Salvage Run as the next activity to prove reward attribution stays with the completed job. Each cycle grants only one CRED reward; missed days are never banked.

