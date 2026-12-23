## 2026-12-23 後續補強：AtomicFile 並行存取與實際流程測試

- 目前 AOSP `android.util.AtomicFile` 原始碼指出此類別本身不提供 file-locking semantics，呼叫端必須自行確保互斥；目前實作可參考 [AOSP AtomicFile.java](https://android.googlesource.com/platform/frameworks/base/+/HEAD/core/java/android/util/AtomicFile.java)。
- `AndroidLocalSaveVault` 新增單一 `IO_LOCK`，將 save/load/delete 串行化，避免不同執行緒同時操作相同或不同槽時造成 AtomicFile 寫入交錯。這是程序內互斥，不處理跨程序寫入；目前 Android App 應保持單一程序持有此 Vault。
- JVM 測試替身的 `openRead()` 對照目前 AOSP 流程：先復原 legacy `.bak`；若有效 base 與未完成 `.new` 同時存在，丟棄未完成 `.new`、保留已提交 base；若只有 orphan `.new` 且沒有 base，載入失敗而不是回報空槽。
- 直接編譯並執行 production `AndroidLocalSaveVault.java` 的 JVM 測試再增加 3 個執行緒並行壓力測試：同一 slot 以 writer／reader／deleter 各 80 次交錯操作；讀取只能取得完整已提交的有效資料。
- 最新 Android Vault + 本地經濟 JVM CI：Run [#51203890146](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51203890146)，**SUCCESS**，HEAD `3efa70c2734cd23b51819b50df8ff5be0939374b`。
- **驗收界線：** JVM AtomicFile 是用來測試 Vault 呼叫順序與狀態處理的最小替身；真正 Android Framework `AtomicFile`／Keystore 在 Android 裝置上的中斷恢復仍需 Instrumentation／真機測試。完整 Android Gradle APK run [#51203890127](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51203890127) 在記錄此節時尚未完成，不能先寫成通過。

---

## 2026-12-23 稽核補強：存檔復原與信任邊界

本節是獨立稽核分支的後續實作，不代表已合併至 TANK5 開發分支。

- AES-GCM 固定 envelope overhead 為 48 bytes（32-byte header + 16-byte tag）；寫入前以 long 算術保證加密後資料不超過讀取端同一個 64 MiB 限制。
- 載入先檢查 base、`.bak`、`.new` 是否任一存在，再呼叫 `AtomicFile.openRead()`；避免主檔缺失但 `.bak` 尚可復原時，被誤判為沒有存檔。
- 刪除透過 `AtomicFile.delete()` 清除 base 與中斷寫入 sidecar，並確認 base／`.new`／`.bak` 均已消失。
- JVM contract workflow 現在會編譯真正的 `AndroidLocalSaveVault.java`，以最小 `Context`、`AtomicFile`、Keystore test double 執行成功儲存／讀取、`.bak` 復原、孤立 `.new` fail-closed、完整刪除及超限拒絕。這是平台契約模擬，不等於 Android Framework／Keystore 真機測試。
- 最新測試 run [#51202811079](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51202811079) **SUCCESS**；完整 Android APK build run [#51202777217](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/51202777217) 在這次更新時仍進行中，結果未出前不得宣稱 APK build passed。

### 本地資料域逐項規則

| 資料型別 | 資料域 | 可由本地存檔同步？ |
|---|---|---|
| Local CRED／普通材料／本地裝備／本地故事 | LOCAL_ONLY | 否 |
| Non-tradeable title | ACCOUNT_COSMETIC | 否（仍須權威服務授權） |
| Cosmetic preference | ACCOUNT_COSMETIC | **唯一允許** |
| World CRED／可交易裝備／Boss reward／World housing | WORLD_CANONICAL | 否；只能由權威 World service 產生 |

此矩陣由 `HybridWorldBoundary` 的 enum 完整覆蓋測試，不以手動挑選幾個例子代替全量驗證。

---

# NEON EDEN — 本地存檔加密、雙世界帳本與跨進度安全

> H29 技術狀態｜2026-12-20

## 已新增程式
- LocalIdleEconomy.java：單一 24 小時週期，完成才領取一次；缺席不累積。
- LocalProgressionBenefits.java：根據經 canonical online account 驗證的全球 profile，解鎖本地活動、工作收益和圖樣 tier。
- HybridWorldBoundary.java：Local-to-Global 僅允許純外觀偏好；Local CRED、材料、裝備、故事、稱號和 Boss 結果不許同步。
- LocalSaveCrypto.java：AES/GCM/NoPadding、128-bit authentication tag。
- AndroidLocalSaveKeyStore.java：Android Keystore AES-256 non-exportable key，支援 StrongBox 時優先。
- AndroidLocalSaveVault.java：noBackupFilesDir、AtomicFile，限制 64 MiB。
- HybridEconomyRulesJvmTest.java：測試派工、跨進度解鎖、本地收益上限、帳本隔離和 AES-GCM。

## Global → Local 規則
- 全球職業解鎖其專屬本地派工。
- 全球等級 10／25／50／80 時，本地每日派工收入從 20 提高到 22／24／26／28 Local CRED。
- 普通材料每一級提高一個單位，最高 +4。
- 全球 Boss 勝利至少一次，解鎖本地 Boss 記憶研究。
- 全球裝備精通 tier 1–4 解鎖本地圖樣和展示內容；不複製鏈上裝備或 asset_id。
- 角色等級和活動只影響 Local World，不增加全球戰鬥力、Boss 掉率或 World CRED。

## Local → Global 限制
本地貨幣、材料、裝備、卡片、寵物、等級、技能、任務、探索紀錄、稱號、Boss 擊殺和掛機結果不能上鏈或同步成全球權益。只有純外觀偏好可以同步。

## 加密限制
AES-GCM 能偵測普通存檔修改，Android Keystore 降低金鑰被直接取出的風險，noBackupFilesDir 排除一般雲端備份，AtomicFile 防止寫入中斷。這不能保證 Root 裝置無法 hook、改時間、記憶體修改或重播舊存檔；這些影響只能留在 Local World，不能改變全球資產。

## 驗收
- Global Lv.1 派工 20 Local CRED；Lv.10 22；Lv.25 24；Lv.50 26；Lv.80 28。
- 各職業可用正確工作，不能使用其他職業鎖定工作。
- Boss 勝利解鎖零心記憶研究。
- 每 24 小時只領一輪，缺席數天也不累積。
- Local CRED、裝備、稱號、探索和 Boss 進度不能成為全球資料。
- 修改 AES-GCM 存檔密文或使用錯誤金鑰必須驗證失敗。

## 邊界
LocalProgressionBenefits 是規則計算器，不是登入簽章驗證器；只有後端／ICP 端完成驗證的 global snapshot 才可作為來源。任何以本地值自己填入的 global level 均不得在正式環境信任。


---

## H29：存檔已接入現有雨港 Canvas（原始碼狀態）

- `AndroidLocalSaveVault` 現在支援 slot：`story_world` 和 `daily_dispatch`，各自保存，避免派工覆蓋劇情進度。
- `NeonEdenCanvas.loadProgress/saveProgress` 已改接 `story_world` 加密 slot；舊 `SharedPreferences(neon_eden_local_demo)` 只在新 encrypted write 成功後清除。
- 派工 UI 使用 `LocalDispatchLedger`，透過 `daily_dispatch` slot 保存本地派工週期、工作、Local CRED、普通素材和 revision。
- 如果已有加密存檔但驗證或解析失敗，遊戲不退回舊明文存檔，採 fail-closed；避免用舊資料覆寫新資料。
- H29 Full Native workflow 的 JVM 測試已成功（run #62 的 Validate step）；同 run 的 on-device Prepare engine 與 APK 打包仍在執行中，不能稱 APK 成功。

### H29 需要保留的風險說明
AES-GCM 只可偵測一般檔案篡改，Android Keystore 提高金鑰取得門檻；不能阻止 Root／Frida／App patch／記憶體修改／舊存檔回放，也不能讓離線 wall clock 變成可信時間。所有可交易價值都必須留在全球權威服務端；本地派工貨幣與素材永不轉成 Global assets。
