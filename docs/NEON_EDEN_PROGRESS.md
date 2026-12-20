# TANK5 × NEON EDEN — 可驗證進度看板
> 更新：2026-12-20。企劃文件、程式實作、CI 和真機驗收必須分開。

## 既有 TANK5 原生 App
| 項目 | 狀態 | 證據／限制 |
|---|---|---|
| Android package dev.nxnative.android.tank5 | 原始碼已有 | 只做 Android |
| Valhall Native／Peanuts Native 原生底層 | 原始碼已有 | 不代表所有遊戲可玩 |
| 原生 Prepare engine | 完整 APK workflow 成功 | Run #23 成功；雲端編譯不等於真機 |
| XCI／NSP／NSZ／XCZ JNI 底層 | API 已有 | 首頁單一 XCI 選檔流程仍未完成 |
| 首頁新增遊戲 zh-TW 第一批 | 程式已提交 | 不是全 App 翻譯 |
| Controller AutoHide | 舊版完整 CI 成功 | USB-C／Bluetooth 真機驗收待做 |
| TANK5 Vulkan／硬體診斷 | 原生頁與資料收集已有 | MC12 需 renderer／driver 證據 |
| 全 App zh-TW／en | 未完成 | 多頁仍有英文 |
| XCI 單檔 SAF Wizard | 未完成 | 選檔、keys、空間、random access、進度、取消、重試 |
| TANK5 逐款遊戲實測 | 未完成 | 不宣稱相容率 |

## 最近一次完整 APK CI
- Run #23：https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50593888676
- Source commit：\`1a31dcf04648fe9c4e2574aaac2420df4d3ebe5d\`
- Artifact ID：\`17353201880\`
- ZIP 大小：118,988,128 bytes
- ZIP digest：\`sha256:99bc08ab27bdcd1c9ecc05994805dcfdeecc25748cd06c109fe53d07ca04bce9\`
- 這是原生 App debug CI artifact，不是 Release；未有 APK 個別 SHA-256，也未做 TANK5 真機遊戲測試。

## NEON EDEN RPG 真實進度
| 功能 | 狀態 |
|---|---|
| 世界、城市區域、主線／支線藍圖 | G0 文件已建立 |
| Steam 高評價作品研究 | G0 研究文件已建立 |
| 角色職業、等級、進化、裝備方向 | G0 規格已建立 |
| NPC、房間、生活、夥伴、城市事件方向 | G0 規格已建立 |
| 完整 UI 資訊架構 | G0 規格已建立 |
| ICP／DFINITY 架構與收益方案 | G0 規格已建立 |
| RPG Activity／Renderer／可玩場景 | 尚未實作 |
| 角色移動／碰撞／怪物 AI／戰鬥 | 尚未實作 |
| 掉落／升級／Boss／本機存檔 | 尚未實作 |
| 正式 sprite／動畫／音樂／音效 | 尚未實作 |
| Internet Identity／Canister／好友／公會 | 尚未實作 |
| ICP Ledger 商城／收款／收益 | 尚未實作，無收入紀錄 |
| TANK5 真機 RPG 測試 | 尚未執行 |

## G0 文件交付
- 完整產品主提示詞、Steam 研究、ICP 架構、進度看板。
- 首頁架構／遊戲循環 SVG 圖。
- UI spec、worklog、handover 已更新。
## 下一個 G1 可玩切片驗收
1. 首頁新增 NEON EDEN 入口，原本 Switch 遊戲庫不受影響。
2. 角色移動、地圖碰撞、camera 跟隨。
3. 一種怪物有巡邏、發現玩家、攻擊預警和受擊行為。
4. 普攻、閃避、一個技能、HP／能量、死亡／重試。
5. 掉落、EXP、升級。
6. 一個至少三招式的 Boss。
7. 本機版本化原子存檔，重開可還原。
8. 觸控搖桿和實體控制器都可操作。
9. JVM／instrumentation 和完整 ARM64 APK CI 通過。
10. TANK5 真機驗收另列，不可用 CI 取代。
