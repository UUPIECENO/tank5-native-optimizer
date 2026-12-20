## H34.2 CI 根因與修正
- Run #83 失敗在 `CityLordExileProgressionJvmTest`：非法流程狀態沒有 active counter-siege 時，領域模型拋出 `IllegalStateException`，測試卻期待 `IllegalArgumentException`。
- 已修正測試斷言為 `expectIllegalState`，commit `a2454dd5619af603a81d60a169c3cee946471f3a`；未修改領域邏輯、未降低驗收標準。
- 新提交的 workflow 執行結果尚未核實；不能宣稱測試成功。
- 雨港 G1-b 主線規格已新增，但只是設計文件。

## H34.1 本次補充
- 新增 `docs/NEON_EDEN_RAINPORT_G1B_MISSION_DESIGN.md`，完成「第七分鐘失蹤」第一章關卡規格：三條可選調查、生活技能支線、月台探索、四種結局和可驗收的程式切分。
- Actions 校正：Full Native #83 仍 in_progress；validation #389 已 completed/cancelled，未完成規則測試。
- 新任務仍是設計狀態，尚未進入 Android source。

# 2026-12-20 — NEON EDEN H34 極簡 HUD 原始碼實作

## 目標
把使用者要求的「畫面少、簡單直觀、控制器優先、不堆滿提示」從設計規格推進到 Android 原始碼。

## 實際修改
- Source：`android/app/src/main/java/dev/nxnative/android/NeonEdenCanvas.java`
- Commit：`d8cefea1c10fdd2e0eefd55dafb9aa2ac18ef5b2`
- `drawHud()` 改為小型生命值讀數；移除標題橫幅、任務卡、CRED／藥劑／彈藥／轉運票清單、派工大入口與操作說明。
- 觸控模式改為低透明度移動圓盤＋A／B／X 圖示和單一小型選單圖示；按鈕觸控 hitbox 配合新位置。
- 新增 `hasPhysicalController()`，以 Android InputDevice 遍歷實體來源，忽略 virtual device，檢查 SOURCE_GAMEPAD／SOURCE_JOYSTICK。連接後隱藏虛擬控制；觸控不再同時與外接控制器爭用一般世界操作。
- 原有 KeyEvent／MotionEvent、互動、射擊、醫療包、商店與派工功能保留；未更動 SAVE_VERSION 或本機帳本格式。
- Start／Menu 暫時仍打開 24H 派工，下一階段需建立真正主選單，將派工收進「生活」分頁。

## CI 狀態
- 完整 ARM64 APK run #83：ID `50614475295`，最後確認 in_progress。
- NEON EDEN rule validation run #389：ID `50614475380`，最後確認 pending。
- 目前沒有成功結果可宣稱；接手需重查 workflow 與失敗日誌。
- 尚無 emulator screenshot 或 TANK5 真機驗收。

## 美術設計補充
- 使用者不滿意先前生成圖，正式美術品質提高至成熟賽博龐克氣質的原創純 2D 手繪／數位繪製 sprite。
- 人物：成人比例、精細五官、髮型、衣料與義體機械細節；小尺寸 sprite 與角色立繪共用設計。
- 場景：細緻等角／斜俯視 2D 分層，建築遮擋、雨地反射、霓虹冷暖光、店面與居民生活敘事。
- 不用粗糙低解析像素人或 Canvas 幾何人當最終畫面；不使用 3D／2.5D。
- 還沒建立正式 sprite／tilemap，也未產生新的概念圖（圖像生成此次受額度限制）。

## 下一步
1. 查驗 #83／#389 最終狀態並修復 CI。
2. 建立 emulator 實際截圖與觸控／控制器自動化測試。
3. Start/Menu 改為主選單；生活派工移到生活頁。
4. 建立純 2D 高精度 sprite atlas／manifest／tilemap 管線，先替換玩家與核心 NPC。
5. 確認不影響既有 Switch Native 主程式與 G1-a／H29 存檔。

