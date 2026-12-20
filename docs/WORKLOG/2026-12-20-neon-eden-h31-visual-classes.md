# H31 Worklog — NEON EDEN 視覺方向與六城職業

日期：2026-12-20

## 本階段目標
把使用者近期確認的創角肉身人類、六城特色職業、職業義肢、跨城偷渡轉職、神機錯亂者肉身接取與瘋狂風險，整合成可跨聊天接手的單一規格。

## 完成
- 新增 docs/NEON_EDEN_VISUAL_DIRECTION_SIX_CLASSES.md。
- 定義 2D 斜俯視／等角 2.5D 手繪像素細節與高品質 2D 光影融合方向。
- 定義六城色彩、建築、環境與視覺符號。
- 定義六個城邦特色職業，每職業三條技能樹、職業義肢和生活專長。
- 定義跨城偷渡與特殊轉職任務規則。
- 重申神機錯亂者只能由未轉職、未改造肉身人類在中央 ZEROHEART 接取。
- 重申過載／神經失序、既定死亡懲罰與鏈上資產權威規則。
- 同步 NEXT_CHAT_PROMPT、NEON_EDEN_PROGRESS、CHATGPT_HANDOVER。

## Commit
- Spec: ba9c4bb98d23f0c954c006f26ccd58ccae3ada46
- Next prompt: d81643e1193dd1c31ac6fd48200c90f3e49b290d
- Progress: 706adb8180183499632322683949ecb82711ef2d
- Handover: 451a49f159657f8a09109d7450d8144e0dfc1e9c

## 真實狀態與限制
- 本階段新增的是規格文件，沒有新增遊戲玩法原始碼。
- 已生成一張視覺概念圖，僅供美術方向參考，非遊戲實機截圖。
- 尚無 H31 Android Emulator／TANK5 真機截圖。
- 尚未完成六城素材、六職業技能、義肢動畫、中央城場景、Boss AI 或多人公會反攻。
- H29 APK 的既有 CI 成功不能當成 H31 commit 的驗證；新 commit 需另查 workflow。

## 下一步
1. 查目前分支 HEAD 與 H30/H31 workflow。
2. 盤點 NeonEdenCanvas、NeonEdenActivity、現有 sprites/assets 與派工 UI。
3. 以雨港完成一個可操作 G1-b 垂直切片，不先做六套空殼職業頁。
4. 新增角色肉身、轉職試煉與第一個義肢模組的可測試狀態流程。
5. 完成 Emulator 啟動與真實截圖 artifact；再安排 TANK5 真機測試。
