# NEON EDEN: AFTERLIGHT — Steam 發行與收入路線

更新：2026-12-20  
狀態：商業策略與發行檢查表；尚未註冊 Steamworks、支付 App Fee、建立商店頁或取得收入。

## 最終產品決策

1. **先把 NEON EDEN 做成獨立 PC 2D RPG，再上 Steam。** 不把 TANK5 原生工具或 XCI／NSP 工作流程塞入 Steam 遊戲；它們仍是 Android 版生活技能工具箱的功能。
2. **本體採一次性買斷。** 主線、探索、角色關係、裝備、製作和遊戲幣經濟不靠訂閱才能使用。
3. **免費 Demo 先行。** 用一段完整雨港序章讓玩家理解移動、調查、NPC、支線和分支選擇；Demo 與正式版存檔相容性需在發行前測試。
4. **後續收入再擴充。** 完成本體後可評估大型資料片／劇情章節、可選原聲帶或美術設定集；不先承諾未完成的 AI 雲端服務。
5. **AI 夥伴是後續選配延伸。** 第一版遊戲不依賴雲端推理、API 費或訂閱。日後若加入即時生成內容，必須先評估 Steam AI 內容調查與生成護欄要求。
6. **不做付費抽卡或 Pay-to-Win。** 城市商城的轉蛋只消耗正常遊玩可取得的遊戲幣，獎勵以地區特色外觀為主；強化風險與裝備爆炸只使用遊戲內資源，不賣抽卡券、不用真錢補抽、不讓付費取得戰力優勢。這保留原先已定的 RO 式強化玩法，同時避免把玩家推向付費賭博。

## Steam 成本與時間要求（以官方文件為準）

- 每個新 App 的 Steam Direct Fee 為 **US$100**；不可退款，但當該產品在 Steam Store／遊戲內購買達到至少 **US$1,000 Adjusted Gross Revenue** 後，會在後續付款中回收該費用。Steam Wallet 不能用來支付此費用。官方：[Steam Direct Fee](https://partner.steamgames.com/doc/gettingstarted/appfee)。
- 新合作夥伴首款遊戲有 **21 天等待期**；商店 Coming Soon 頁至少公開 **14 天（兩週）** 才可發行。官方：[Steamworks Partner Program](https://partner.steamgames.com/steamdirect)、[Release Options](https://partner.steamgames.com/doc/store/types)。
- 發行前需完成 Steamworks 的身分／法律資料、稅務訪談及有效銀行資料；Steam 說明未提供有效銀行與稅務資料前不能發行。官方：[Onboarding FAQ](https://partner.steamgames.com/doc/gettingstarted/faq)。
- 商店頁與遊戲 build 都需通過 Valve 審查；Steam 說明通常需預留審查時間。官方：[Release Process](https://partner.steamgames.com/doc/store/releasing)。
- 目前不支付費用、不建立虛假的發行日期。等可對外展示的 Demo／商店素材成熟，再由產品所有人親自完成帳戶、稅務、銀行資料與付款。

## 收入模型與驗證方式

- 基礎收入：一次性遊戲銷售。
- 追加收入：品質足夠且內容完整後才考慮資料片、原聲帶或設定集；不把尚不存在的 DLC 寫入商店承諾。
- 社群成長：先有免費 Demo，再上 Coming Soon 頁收集願望清單和回饋，定期發布真正可見的更新。
- 產品數據：Demo 開始／完成率、章節完成率、玩家退出位置、願望清單轉換、退款率、評論主題、手把使用率和 Steam Deck 相容性。
- 價格策略：**尚不定價**。完成可玩的垂直切片後，研究同類獨立 2D RPG 的內容量、售價、地區定價和玩家評論，再決定台灣／全球價格；不憑空預測收入。

## 里程碑順序

1. **可玩的雨港垂直切片：** 2D 場景、美術、移動／碰撞、調查三項證據、NPC 關係、釣魚／修理／熱湯、兩種結局、本機存檔。
2. **Steam 控制器與 PC 體驗：** Xbox／PlayStation 手把通用映射、重綁鍵、視窗／全螢幕、解析度、Steam Deck 文字可讀性和效能。
3. **免費 Demo：** 開場至第一案結束的完整體驗；存檔匯入正式版；隱私與錯誤回報。
4. **商店準備：** 遊戲標題／描述、真實遊戲截圖、預告片、功能標籤、語言、無障礙資訊、版權與素材來源紀錄。
5. **Steamworks 上線：** 產品達到品質門檻後再付 App Fee，完成稅務／銀行／身分資料、商店與 build 審查、Coming Soon 至少兩週、等待期後再正式發行。
6. **上市維護：** 修正玩家回報、內容更新、擴充章節及跨平台版本；不以「上架」代替長期品質和銷售驗證。

## AI 內容揭露

Steam 的 Content Survey 區分開發時製作並隨遊戲交付的 Pre-Generated AI Content，以及遊戲執行時生成的 Live-Generated AI Content；Live-Generated 還需說明防止違法內容的護欄。官方：[Steam Content Survey](https://partner.steamgames.com/doc/gettingstarted/contentsurvey)。

本專案的第一版採離線、確定性程式化像素美術，沒有遊戲內即時 AI 生成服務。美術程式／素材若在開發時使用 AI 協助，正式填表前仍須依當時 Steam 的問卷定義逐項盤點，誠實申報，不隱瞞。日後若加上即時 AI 內容，必須另外加入內容護欄、家長／玩家控制、內容稽核和成本預算。

## 重要連結

- Steam Direct Fee：https://partner.steamgames.com/doc/gettingstarted/appfee
- Steamworks onboarding：https://partner.steamgames.com/steamdirect
- Coming Soon / Release Options：https://partner.steamgames.com/doc/store/types
- Steam release process：https://partner.steamgames.com/doc/store/releasing
- Content Survey：https://partner.steamgames.com/doc/gettingstarted/contentsurvey
- Godot 4.8 stable：https://godotengine.org/download/archive/4.8-stable/
