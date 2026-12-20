# H37 工作紀錄：遊戲優先與生活技能工具箱

日期：2026-12-20
分支：`tank5/9400e-g720mc12-foundation`

## 使用者決定
遊戲本身是產品主體。XCI／NSP 等實用工具要歸類在遊戲的「生活技能」中；未來可以新增其他實用工具，不得讓 Switch 工具本身搶走遊戲首頁位置。

## 本輪程式修改
- `MainActivity.buildHome()`：將 NEON EDEN 主遊戲入口放在首頁第一順位；新增「生活技能・實用工具」分類，集中 Switch 工具、控制器設定、TANK5 診斷、儲存空間管理；Switch 遊戲庫降至次要工具區。
- `MainActivity.onNewIntent()`：新增 `open_life_tools` 導航，讓遊戲內工具入口能返回並定位在 Switch 工具區。
- `NeonEdenCanvas`：Start／Menu 選單增加二層導覽：生活與城市 → 生活技能 → 24 小時工作委託／Switch 遊戲工具箱／返回上層。
- `NeonEdenCanvas.openPracticalTools()`：透過 singleTask MainActivity 帶入 `open_life_tools`，返回工具箱並關閉遊戲 Activity，觸發既有存檔流程。
- 生活技能工具分類包括 Switch 遊戲庫／匯入／Prepare、控制器與虛擬按鍵、TANK5 設備診斷、儲存空間管理。

## 準確性
目前的 Switch 工具是把支援的使用者 Switch 備份匯入／整理為內部封裝或走 direct path，再由 TANK5 原生執行環境 Prepare／啟動；**不是每個 XCI 轉成獨立 Android APK**。MainActivity 單一 XCI 選檔 UI 尚未完成，README 與 UI 說明都不得宣稱該功能已可用。

## 新文件
- `docs/NEON_EDEN_LIFE_SKILLS_AND_TOOLBOX.md`：產品定位、導覽、工具目錄、實際能力界線與驗收規則。

## 驗證
本輪 source commit：
- MainActivity 首頁與工具區：`dc9758e58d1d6b5248d71f5f9b9013f7ff75f84a`
- Canvas 生活技能選單：`329504c21fcda36a93cc85e38c92799f7eed99f7`
- Canvas 小螢幕選單版面：`e2bfa078de8471149d989387951a3d0027671a17`

雲端 build 尚待本輪最新提交的 Full Native CI／Android validation。沒有宣稱已在 Emulator 或 TANK5 真機完成互動測試。

## 下一步
1. 觸發並檢查完整 Android build／CI。
2. Emulator 驗證首頁和遊戲內工具導航、返回及存檔。
3. 補齊單一 XCI 選檔流程；逐款測試匯入／Prepare／啟動。
4. 先完成符合使用者美術參考的正式角色與完整雨港街區，再延伸更多生活技能及工具。

固定規則：每次聊天結束更新 README 首頁、Progress、Next Chat Prompt、Handover、Screenshot Log 與 Worklog，並回讀確認。
