# H36 工作紀錄：第 09 號月台室內與列車關卡

日期：2026-12-20
分支：`tank5/9400e-g720mc12-foundation`

## 本輪交付

- 新增 `Platform09InteriorPuzzle` 狀態模型：三路電源相位、00:07 時間校準、三段不可重複領取的記憶片段。只有三項全部完成才能解除車門。
- 新增 `Platform09InteriorPuzzleJvmTest`，涵蓋解鎖門檻、正確／錯誤電源狀態、時鐘循環、片段去重、局部進度存讀與損毀資料拒絕。
- `NeonEdenCanvas` 新增獨立 Platform 09 室內繪製與移動範圍、三組解謎互動、車廂封鎖碰撞、可行走列車車廂及深處的記憶核心終端。結局選擇移到列車深處，不再在入口直接跳出。
- 加密存檔升級 v5；保留 v3／v4 的讀取路徑，並保存月台解謎狀態、目前所在場景與離開時的街區位置。
- 控制器語意調整：B 返回／取消，X／肩鍵攻擊，Y 使用醫療包；觸控 B 返回、X 攻擊。月台內按 B 回到雨港。
- 月台車廂碰撞使用整個車體範圍，防止玩家從側面或垂直路徑繞過封鎖。若完整解謎後才可穿越。

## 主要程式檔

- `android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java`
- `android/app/src/main/java/dev/nxnative/android/Platform09InteriorPuzzle.java`
- `android/app/src/jvmtest/java/dev/nxnative/android/Platform09InteriorPuzzleJvmTest.java`
- `.github/workflows/tank5-native-apk.yml`

## 重要提交

- Puzzle 狀態模型：`7540963471568ffe9c06da9659b3507b7b6811c2`
- Canvas v5 存檔／場景狀態：`477b5fdab7ba5eeb015be13445fa76e8b6a594ab`
- 月台室內畫面：`004c23c2ee2c392924bdbbee17bf012f940e2d76`
- 入口、互動與解謎：`28d0a3827f98bc10ce01169d7144ea07c37662f7`
- 可行走列車車廂：`d8e823a8a5ef1e63f8b9f86dc415f5bf557b3c98`
- 車廂碰撞修正：`e2f37205a9de0918669b1536d4d9d950b57c7907`
- B 返回／取消及 X／肩鍵攻擊：`8b76c2f34b72c7a2db96748eddd7d8b6a5ff9515`
- Full CI workflow 更新：`a80ce2ccd138f151cc2730340964b021f87f092e`

## 驗證與限制

- 本機 JVM 解謎測試輸出：`Platform09InteriorPuzzleJvmTest: PASS`。
- Full Native #110 / ID `50618158235` 已完整 success，13 個步驟全部通過；`Platform09InteriorPuzzleJvmTest: PASS`。
- APK artifact ID `17362907938`，GitHub Actions URL：`https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50618158235/artifacts/17362907938`。
- Package `dev.nxnative.android.tank5`，versionName `0.1.2`、versionCode `100200`，ABI `arm64-v8a`；APK bytes `142224946`。
- APK SHA-256：`9ad58808c6eb0e667c83d43a08aa0093899bc77021f09301599e115198914560`；Artifact ZIP SHA-256：`eb883824ea2e75c3b17d55f67fc873b09a3b2e5d09d6f3aa68fdd2bd69e244ed`。
- APK v2 signature verified；16 個 ARM64 native libraries 全部有 16 KB PT_LOAD alignment（`0x4000`）。
- Android validation #476 / ID `50618158142` 在 SDK 階段因 concurrency cancel-in-progress 被取消；不是測試失敗，也不能當成通過。
- 之前 #104/#108 及 #470/#474 同樣因連續推送取消；不能當成通過。
- 尚未有 Emulator／TANK 5 真機畫面證據；Canvas 角色與環境仍為佔位美術。

## 下輪優先順序

1. 先檢查 #110／#476；若失敗讀完整 log 並修正。
2. 最新 APK 成功上傳後，下載、比對 SHA-256、核對 package/version/ABI。
3. 建立 Android 端的 NEON EDEN 啟動與流程測試；若沒有 ARM64 Emulator 或真機，明確記錄缺口。
4. 進行正式純 2D 美術資產管線：角色立繪／行走方向 sprite、分層場景、雨地光影及遮擋。
5. 擴展四種結局的實際街區事件與後續生活系統反應。

固定規則：每次聊天結束更新 README 首頁、進度、下一聊天提示、handover、截圖紀錄與工作紀錄，並回讀確認。


## 使用者指定的美術方向更新（2026-12-20）

- 使用者提供新的遊戲畫面參考圖，要求遊戲美術以該圖方向為準。
- 已建立 `docs/NEON_EDEN_ART_DIRECTION_REFERENCE.md`，將該圖列為主美術的最高優先級參照，涵蓋鏡頭構圖、調色、細節密度、材質處理、角色比例、2D 場景分層、UI 與資產驗收標準。
- 後續不得只泛用地套用「賽博龐克」預設配色或自行混搭不同素材畫風；所有正式資產必須統一在該參考圖的視覺語言內，仍維持純 2D 與原創內容。
- 目前仍未整合正式美術資產；幾何佔位尚待替換。使用者參考圖本身尚未進入 GitHub 素材目錄，因此後續聊天若無法讀取原附件，不得杜撰圖片細節。


## H36.1 建置完成與使用者美術方向

- Full Native #110 完整成功，APK artifact #17362907938；APK SHA-256 與 ZIP SHA-256 已由本地下載檔核對。
- 使用者已指定新的遊戲畫面參考圖為正式美術方向。建立 `docs/NEON_EDEN_ART_DIRECTION_REFERENCE.md`，規定所有正式 2D 角色、場景、物件、光影和 UI 遵守相同視覺語言；不再自行套用泛用 cyberpunk 預設畫風。
- 原始圖像尚未存入 GitHub repo；之後若聊天無法讀取原始附件，必須重新取得圖像，不可杜撰它的顏色、鏡頭或輪廓特徵。
- 本機沒有 Android Emulator／adb，沒有做 APK 安裝、啟動畫面或完整走關測試；8849 TANK 5 真機也未驗證。


## H36.2 小型操作修正（2026-12-20）

- 程式提交：`723ddd7a38087bc75d7f37ae053c3ca26d2b38b6`。
- 將 Platform 09 進入出生點從 `(250,780)` 移至 `(400,780)`，超出出口互動半徑，避免玩家第一次按 A 就回到街區。
- 觸控模式增加 Y 醫療包按鈕，與實體手把 Y 使用醫療包一致；觸控 B 返回、X 攻擊保留。
- Full Native #111 / ID `50619130863`：第 9 步世界規則驗證 success，第 10 步原生 Prepare 引擎 success，第 11 步完整 APK 打包仍 in_progress。Android validation #506 / ID `50619130842` 因同組 workflow concurrency 在 SDK 階段被取消（不是測試失敗）。
- H36.1 artifact #17362907938 不包含上述兩項修正；應等 #111 成功後使用新 artifact。H36.1 的 APK 仍保留為先前版本與回退參照。


## H36.2 最終建置與交付（2026-12-20）

- Full Native #111 / ID `50619130863` 已完整成功；13 個步驟全數通過。
- 新增操作修正程式 commit：`723ddd7a38087bc75d7f37ae053c3ca26d2b38b6`。出生點改為 `(400,780)`，離開口互動距離；觸控 Y 鍵可使用醫療包。
- 新 Artifact ID：`17362949876`；URL：`https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50619130863/artifacts/17362949876`。
- APK package `dev.nxnative.android.tank5`，versionName `0.1.2`，versionCode `100200`，ABI `arm64-v8a`，APK 大小 `142224946` bytes。
- APK SHA-256：`f2b9001e24270cf7e9f6c5bea109209056558495b68f162c76244f147dd3b255`。
- Artifact ZIP SHA-256：`718502c7bc4590e743e5b322215b5f72c550effa423a6bacbadeecb6a7777fb6`。
- 本地下載 ZIP 後核對 APK sidecar SHA-256，與 APK 實際 SHA 一致；ZIP SHA 亦與 GitHub artifact digest 一致。
- CI 再次確認 `Platform09InteriorPuzzleJvmTest: PASS`、APK v2 signature verified、16 個 ARM64 native libraries 的 PT_LOAD alignment 全部 `0x4000`，package/version/ABI 核對成功。
- Android validation #506 / ID `50619130842` 因 concurrency cancel-in-progress 在 SDK 階段取消，不是測試失敗。Full Native #111 已完成主要完整驗證。
- 沒有 Android Emulator／adb，也沒有 8849 TANK 5 實機畫面／手把驗收；不可宣稱遊戲已在真機完整跑通。


## H36.3 使用者實際畫面驗收失敗（2026-12-20）

- 使用者安裝 H36.2 APK 後回傳實際 1080×498 遊戲畫面。人物為簡單圓形／長方形，背景只有深色底、雨線與水平線，沒有高細節城市環境和正式角色 sprite。
- 使用者明確表達不接受目前美術與內容。此截圖被記錄為品質驗收失敗，不能作為概念藝術或合格遊戲畫面。
- 承認先前把 Debug 技術原型描述成完整可玩遊戲是不準確的。CI 的編譯和 JVM 測試成功不等同實際遊戲品質通過。
- 新增 `docs/NEON_EDEN_H36_VISUAL_ACCEPTANCE_FAILURE.md`，列出不合格原因和重新驗收條件；`docs/NEON_EDEN_ART_DIRECTION_REFERENCE.md` 加入高細節純 2D 像素街區、正式角色 sprite、完整環境及場景遮擋的硬性門檻。
- README、Progress、Next Chat Prompt、Handover、Screenshot Log、UI Spec 及 main README 已更新 H36.3，將 H36.2 降級標示為「Android 操作骨架／規則驗證技術原型」，不再作為完成遊戲交付。
- 下一階段停止只擴充資料模型的進度展示；優先交付一個真正有細節的雨港街區和正式玩家／NPC sprite，並在真實 APK 畫面驗收後再擴展。
