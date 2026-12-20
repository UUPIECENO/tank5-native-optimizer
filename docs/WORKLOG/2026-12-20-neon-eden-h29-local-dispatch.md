# H29 工作紀錄 — 本地生活台與加密派工接入雨港遊戲

## 使用者既定方向
- 本地世界可以有每日一次派工，像 Pi 一樣 24 小時點一次即可。
- 全球大世界的職業、等級、裝備與 Boss 成長會解鎖本地生活活動和收益。
- 本地進度不得透過修改手機存檔而改變鏈上資產；本地 CRED 不得兌換 ICP 或 World CRED。

## H29 實作
- 在 NeonEdenCanvas HUD 加入 24H 派工入口，觸控可開啟，手把 Start／Menu 也可開啟。
- 新增三個初階本地工作：拆解回收、屋頂共生菜園、街區補給跑腿。
- 一個全帳號派工槽，首次點擊啟動 24 小時；到期再次點擊領取一輪並啟動下一輪；缺席多日只領一次。
- 面板顯示剩餘時間、當前工作、下一輪選擇、本地 CRED 與素材數量。
- 新增 LocalDispatchLedger；本地派工餘額與素材在獨立 `daily_dispatch` slot 中序列化保存。
- AndroidLocalSaveVault 擴充獨立 slot，使用同一 Android Keystore AES-GCM 金鑰與 AtomicFile。
- 現有 NeonEdenCanvas 劇情存檔從 SharedPreferences 改接加密 `story_world` slot；舊明文資料只在加密寫入成功後才刪除。

## 防作弊與事實邊界
- 本地資料不會進入全球 Asset Ledger、World CRED、ICP、住宅權益或玩家市場。
- Android Keystore + AES-GCM + noBackupFilesDir + AtomicFile 只提升本地檔案安全，不能宣稱 Root／Hook／記憶體修改／系統時間修改都無法做到。
- 24 小時判斷使用本機 wall clock；偵測時間倒退，但無法證明離線手機的前推時間真實。因派工報酬完全本地化，這些風險不會污染全球經濟。
- Global profile API／Canister 尚未完成；目前 Canvas 使用 Starter profile，不會信任本機自行填的全球等級／職業。

## 測試
- 更新 HybridEconomyRulesJvmTest：派工帳本保存／還原、恰滿 24 小時領取、Local CRED 與素材增加、回撥系統時間不發獎、破損資料拒絕。
- 更新 Full Native workflow，將 LocalDispatchLedger.java 加入 javac/JVM 測試。
- H28 前一輪 quick validation #317 是舊 commit `381cd9df` 的成功結果，不代表 H29 已通過。
- H29 完整 Actions、APK build、emulator screenshot、TANK5 真機測試尚待新 commit 觸發後確認。

## 檔案
- `android/app/src/main/java/dev/nxnative/android/LocalDispatchLedger.java`（新增）
- `android/app/src/main/java/dev/nxnative/android/LocalIdleEconomy.java`
- `android/app/src/main/java/dev/nxnative/android/AndroidLocalSaveVault.java`
- `android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java`
- `android/app/src/jvmtest/java/dev/nxnative/android/HybridEconomyRulesJvmTest.java`
- `.github/workflows/tank5-native-apk.yml`
- `docs/NEON_EDEN_LOCAL_DISPATCH_IMPLEMENTATION.md`
- `assets/neon-eden-local-dispatch-panel.svg`

## 下一階段
CI → Emulator／PNG → Global profile API／Canister integration → 職業生活內容。


## H29 CI 編譯修正
- Full Native run #62 的 JVM tests 與 Prepare engine 成功，但 Gradle Java compile 在 `NeonEdenCanvas.java:957` 失敗：呼叫未定義 `resourceDisplayName(Resource)`。
- 修正為 Canvas 內已存在的 `dispatchResourceName(Resource)`，source commit `0ea848ace13dd740631040017ac58488535cdc69`。
- Full Native run #63：H29 JVM rules tests 與 Prepare engine 已再次成功；最後查詢時 Gradle APK build 正執行，沒有 artifact。
- 無 Android Emulator PNG、無 8849 TANK5 真機驗收。


## H29 Full Native 最終驗證 — run #63 success

- [Full Native run #63](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206) completed / success；source commit `0ea848ace13dd740631040017ac58488535cdc69`。
- H29 rules tests、Prepare engine、完整 Gradle APK、Prepare 資產驗證、zipalign 16 KiB、apksigner、16 個 ARM64 ELF alignment 與 artifact upload 全部通過。
- [APK Artifact ZIP](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206/artifacts/17358637987)，artifact ID `17358637987`；到期 2027-01-19 09:41:05 UTC。
- ZIP SHA-256 `b77ac7ec357efb0a1642d045d1319e41bd96ecbe1b5495501845fdd3680c7878`；APK SHA-256 `8dcc376d73bef25de100ed7fc216eaa6d32103fef073d727b47d8e46ed479b4d`。
- APK：`dev.nxnative.android.tank5` / 0.1.2 / versionCode 100200 / arm64-v8a / 142,143,026 bytes。
- #62 的單一 `resourceDisplayName` 方法引用錯誤已修正為 `dispatchResourceName`，#63 重新完整建置成功。
- Emulator PNG 與 TANK5 真機驗收仍未完成。


H30 新階段細節請見 `WORKLOG/2026-12-20-neon-eden-h30-city-lord-return-revolt.md`；該檔案記錄六城 Boss 流亡、隨軍反攻、返城和全陣營均分規則。
