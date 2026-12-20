# 2026-12-20 — NEON EDEN H33 極簡 HUD 與控制器優先

## 使用者最新決策
1. 人物美術：以《Cyberpunk 2077》的成熟賽博龐克角色氣質為參考，重新設計成純 2D；成人比例、細緻五官、服裝剪裁、義體和材質細節。不得 3D／2.5D，不做 Q 版。
2. UI：更少、更簡單直觀，不要一堆提示常駐畫面。
3. 控制：必須可用實體 USB-C／Bluetooth 搖桿；控制器連線後預設隱藏虛擬觸控控制。

## 已完成
- 產生一張 2D 霓虹商業街視覺概念稿，用於美術方向討論。
- 將概念與正式畫面證據分開，明確註記生成圖不是實機截圖、正式遊戲資產或已實作 UI。
- 把探索 HUD 收斂為至少 90% 畫面留給世界；小地圖預設收起；技能列僅戰鬥／主動開啟才顯示；互動提示最多一個、只在近距離出現。
- 把控制器體驗定義為優先：左搖桿移動、A 互動／確認、B 返回、Start／Menu 選單；攻擊與技能可自訂；搖桿焦點導覽；連線隱藏虛擬控制、斷線恢復觸控。

## 尚未完成／不能宣稱
- 尚未編輯 NeonEdenCanvas 或其他 Android UI 程式碼。
- 尚未執行 JVM／Android 測試或建立新 APK。
- 尚未 Emulator 實際畫面、控制器測試或 TANK5 真機驗收。
- 尚未建立正式 2D sprite／tilemap／方向動畫。

## 下一階段
1. 檢查 NeonEdenCanvas 的 draw order、HUD 繪製和 hitboxes。
2. 檢查 NeonEdenActivity／controller routing：USB-C、Bluetooth、按鍵分配、斷線恢復、焦點導覽。
3. 在不破壞 G1-a NPC／任務／商店／本機存檔及 H29 派工的前提下，實作極簡 HUD 和 controller-first overlay。
4. 加入測試與 Emulator 截圖證據。
5. 開始純 2D 角色 sprite／tilemap pipeline。

