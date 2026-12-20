# TANK5 Debug 簽章與本機存檔安全注意事項

> H29／2026-12-20。這份文件是安裝前的重要警告，避免測試 APK 的簽章差異導致使用者誤刪本機資料。

## 1. H29 APK 已成功建置

- Full Native [run #63](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50608378206)：completed / success。
- H29 APK：`dev.nxnative.android.tank5`、versionName `0.1.2`、versionCode `100200`、ARM64。
- Artifact ID：`17358637987`。
- APK SHA-256：`8dcc376d73bef25de100ed7fc216eaa6d32103fef073d727b47d8e46ed479b4d`。
- Debug ZIP SHA-256：`b77ac7ec357efb0a1642d045d1319e41bd96ecbe1b5495501845fdd3680c7878`。

## 2. 已實際確認：Run #30 與 H29 簽章不同

我們從兩個已建置 APK 的 APK Signature Scheme v2 區塊取出簽署憑證，計算 DER certificate SHA-256：

| APK | 憑證 SHA-256 |
|---|---|
| 舊 Full Native Run #30 | `572d931622595501dce7fb0dc717aebbe4a59eeddfac87d1c17fd2f20c36e56e` |
| H29 Full Native Run #63 | `c9e4116cef8fe821a8358467f42c96e4721e296dafa97588b4e4f1538196d4a9` |

憑證不同，Android 可能拒絕將新 APK 覆蓋安裝到舊 package。這不是 APK 壞掉，而是簽署身分不同。

**重要：如果 TANK5 已安裝舊 Run #30／其他簽章的 `dev.nxnative.android.tank5`：**
- 不要直接解除安裝。
- 不要清除 App 資料。
- 不要為了安裝 H29 而刪除舊 App。
- 先保留舊安裝與資料；目前沒有完成跨簽章的存檔匯出／還原工具。

若手機尚未安裝舊測試 APK，H29 可以作為新安裝的 Debug build。

## 3. 為什麼不把 Debug APK 當 Release

GitHub Actions 每次執行所產生的 Debug signer 不是可長期保證不變的產品簽章。Debug APK 適合測試，不應作為正式更新鏈。

正式發佈前需要建立固定、受保護的 Release signing key，並讓所有後續 Release build 使用同一把金鑰。私鑰與密碼不能放進 Public repository、原始碼、APK、普通 Worklog 或聊天文字。

專案 Gradle 已有 Release signing 的環境變數入口：
- `NX_SIGN_STORE`
- `NX_SIGN_ALIAS`
- `NX_SIGN_PASS`

但目前尚未配置持久 Release key、GitHub Actions Secrets 或正式 Release workflow。這是後續發佈工作，不可假裝已完成。

## 4. 本機存檔限制

H29 的 `story_world` 和 `daily_dispatch` 使用 Android Keystore AES-GCM、AtomicFile、noBackupFilesDir。這可以偵測一般密文修改，但不是跨簽章備份／移轉功能。Keystore 金鑰與 App 安裝身分綁定；解除安裝或清除資料可能使本機加密資料無法恢復。

因此在提供正式存檔匯出／還原之前，任何簽章衝突都應先停止安裝操作，不要讓使用者冒險刪除舊資料。

## 5. 不能宣稱

- H29 APK 已通過 GitHub CI，不代表已在 8849 TANK 5 真機安裝或驗收。
- 目前沒有 H29 Emulator screenshot 或 TANK5 真機 screenshot。
- Debug APK 不是 Release，也不是 Google Play 發行包。
