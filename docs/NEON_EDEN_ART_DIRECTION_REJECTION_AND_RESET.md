# H41.1｜雨港美術重做版已執行並產生真實截圖（2026-12-20）

**上一版美術已被使用者退回；本輪已實際修改，而不是只補企劃文件。**

- Godot Core CI #22 / [50630934200](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50630934200)：**success**，專案解析、smoke tests、Xvfb/OpenGL 啟動、runtime screenshot 擷取與上傳全部成功。
- Source commit：`e77d5ff9a21571d21c759dfa207969108bae3d9b`。
- Screenshot artifact：[`NEON-EDEN-Rainport-Runtime-Screenshot` #17367737480](https://github.com/UUPIECENO/tank5-native-optimizer/actions/runs/50630934200/artifacts/17367737480)。
- 原始 PNG：320×180，SHA-256 `5ac8bc39aa5022b1ea4ee2652de9b91fa990d34c907fa331455a2b890cdf963e`。
- 本輪視覺改動：四名角色改成 26×38 像素、四格步行姿態與角色獨立色盤；角色以快取貼圖加堆疊切片渲染；雨港店面增加側牆透視、屋頂、窗框、窗光、雨棚、招牌、工具／貨架／貨櫃細節；HUD 收斂；Dual-Grid 路面恢復。
- **視覺狀態：明顯改善中的原型，仍未取得使用者最終美術驗收。** 目前仍需四／八方向專屬角色原畫、更多動作、建築模組化、室內／巷弄、材質細節和氛圍 polish。禁止稱為最終商業品質。
- 下一輪截圖流程已升級，會同時保存原始 PNG 與 4× nearest-neighbor 預覽。
- 不使用 ImageGen，不消耗生圖額度。


# NEON EDEN 美術退回與品質重設｜H41

## 被退回的畫面
H40.2 雨港截圖 artifact #17368105294 已被使用者判定「美術不行」，不得再稱為可接受美術成果。問題：店面過度矩形化、角色輪廓與細節不足、地面缺少材質層次、HUD 遮擋主要場景。

## H41 新品質方向
- 保持純程式／手工矩陣原創像素美術，不使用 AI 生成。
- 角色是場景視覺焦點，初步目標至少 26×38 像素，需有髮型、五官、服裝層、鞋靴、裝備和角色專屬輪廓。
- 四／八方向必須有真正不同的原畫；禁止旋轉正面圖冒充側面或背面。
- 建築必須具備正面和側面、屋頂／雨棚、門窗、窗光、招牌、材質、使用痕跡和功能性道具。
- 世界需要遠景／中景／近景；地面要有鋪面、排水、積水、反射與街道物件。
- HUD 只保留必要資訊，不得遮住主場景；常駐探索畫面以世界為主。
- 用真實 Godot runtime screenshot 做檢查，使用者接受才算美術通過。

## H41 已實作但未驗收
- games/neon_eden_steam/scripts/pixel_character_atlas.gd：四名角色 26×38 高密度像素及四格姿態。
- games/neon_eden_steam/scripts/rainport_world.gd：雨港店面／街道細節重畫、精簡 HUD、角色貼圖快取。
- CI #22 / 50630934200 解析與 smoke tests 已通過，runtime screenshot 正在產生；目前尚未有新版本視覺驗收結論。
