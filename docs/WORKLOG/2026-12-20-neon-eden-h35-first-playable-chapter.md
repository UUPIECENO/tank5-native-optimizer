# H35.3 最新建置進度（2026-12-20）

- Full Native run **#97 / ID `50616177424`**：規則驗證 step 9 **success**；Native Prepare engine step 10 **success**；完整 TANK5 APK 打包 step 11 **in_progress**；APK 內容驗證 step 12、上傳 step 13 尚未開始。
- CityLord／CareerMorphology／HybridEconomy／EclipseJunction／RainportMissingSeven 等規則與 JVM 測試已在 step 9 一起通過。
- 新版 APK 尚未產生或上傳；只有 step 13 完成並查到 artifact 後才能交付下載。
- Android validation run #440 cancelled，並行取消；不覆蓋 Full Native #97 已成功的 step 9 測試證據。
- 最新功能修正 commit `68818fe08349738a4848cf16c59af51c14c4a558`；最新文件分支 HEAD 請新聊天重新查詢。
- Emulator 走關截圖／錄影、TANK5 USB-C／Bluetooth 實機測試、高精度 2D sprite／tilemap 仍未完成。
- 第 09 號月台目前只有外部入口與四結局面板；室內探索／車廂／環境謎題仍待製作。


# H35.2 最新驗證更新（2026-12-20）

- 最新遊戲程式修正提交：`68818fe08349738a4848cf16c59af51c14c4a558`；本次文件更新後的 branch HEAD 會再往前推進，接手時請重新查。
- Full Native run **#97 / 50616177424**：硬體身分與 NEON EDEN 世界規則驗證 step 9 **success**；包括 CareerMorphology、CityLordExile、HybridEconomy、EclipseJunction 與 RainportMissingSeven 任務 JVM 測試。現在正在執行 **Build the real Android Prepare engine**（step 10）；APK build／verify／upload 尚未開始。
- Android validation run #440 / 50616177538：因並行工作流程取消（cancelled），不是測試失敗；目前可用的規則驗證證據以 Full Native #97 的 step 9 success 為準。
- **目前還沒有新版 APK artifact**；必須等 #97 後續 APK 打包、內容驗證及上傳完成，才能提供下載。
- 尚無 Emulator 實際遊戲截圖／錄影及 8849 TANK5 真機驗收。
- 第 09 號月台僅外部入口和四種結局選擇面板；獨立室內探索場景／車廂／環境謎題未完成。
- Canvas 人物、NPC、建築尚有幾何佔位；正式高精細純 2D sprite／tilemap／動畫未完成。

## H35.2 規則驗證
- Full Native #97 step 9（Validate TANK5 hardware and NEON EDEN world rules）已成功；Rainport mission test、CareerMorphology、CityLordExile、EclipseJunction 和 HybridEconomy 等測試均在此步驟通過。
- Native Prepare engine step 10 執行中；APK build／verification／upload 未完成。
- #440 validation cancelled，因平行 workflow 取消，不作為失敗或成功結果。
- 沒有新版 APK artifact、Emulator screenshot 或真機驗收。

## H35.1 驗證修正
- Run #95 失敗的根因不是新增任務狀態，而是職業測試把「到 Ashenwake 診所」錯誤地用 `beginSmugglingRoute` 模擬；該方法正確阻止 Glitched 角色使用普通職業走私轉職路線。
- 新增 `CareerMorphologyProgression.travelToCity()` 來代表已驗證的一般旅行事件，只更新目前城市，不給職業、不計入走私階段；更新神經疤痕治療測試並增加「一般旅行無法繞過跨城職業走私要求」回歸測試。
- 修正 commit：`c6dbbe4500387021750ce7e0b82014d8ff66f470`；測試 commit：`68818fe08349738a4848cf16c59af51c14c4a558`。
- 新版 CI #97／#440 最後查詢 in_progress。不可宣稱通過或產生 APK。
- 第 09 號月台目前僅入口與四結局選擇面板，尚無獨立室內場景／車廂／環境謎題。

# 2026-12-20 — H35 雨港第一章可操作原型與專案首頁交接

## 新增／修改
- `NeonEdenCanvas.java`：極簡 HUD、物理控制器偵測、主選單、選單期間暫停移動、釣魚流程、釣點水面與碼頭繪製、第 09 號月台入口、四結局選擇與 NPC 對話後果。
- `RainportMissingSevenMission.java`：證據狀態、事件去重、核心線索解鎖、四結局、binary save model。
- `RainportMissingSevenMissionJvmTest.java`：任務狀態、線索重複、序列化、結局、損壞存檔測試。
- `tank5-native-apk.yml`：加入 Rainport mission Java/JVM test。
- `CareerMorphologyProgression.java`：神機錯亂崩潰後負荷至少保留 FRACTURE 等級，避免低於測試／玩法設定。
- City lord test expectation targeted fix retained; no world rules weakened.

## 雨港玩家流程
- 技術：霧雀開啟主線後走到終端，獲得 RELAY_LOG。
- 診所：先取得補給支線、購買醫療包並交付，再取得 PATIENT_RECORD。
- 商業：主線開啟後向季衡購買轉運票，獲得 CARGO_MANIFEST。
- 生活：走到港邊釣點，拋竿、等魚訊、在窗口內按互動收竿，可能獲得 FISHING_ID。
- 月台：至少一條核心證據使 09 入口亮起；走到入口互動，選擇 broadcast／clinic／archivist／sealed；任務結局寫入 save 並影響 NPC 對話。
- v4 save 保存任務模型；舊 v3 可以讀取和遷移。

## CI 最後查詢狀態
- Full Native APK #95 / ID `50615919199`: in_progress；job 在 .NET SDK setup。
- Validation #429 / ID `50615919169`: in_progress；job 在 checkout。
- 不是成功結論；下一個聊天必須重查 run 和 logs。

## 尚未做完
- Canvas 任務串接未經 Android Emulator 完整通關驗證。
- 沒有新版 APK artifact、沒有真實 emulator screenshot、沒有 TANK5 實機驗收。
- 畫面人物／建築仍然是幾何佔位；需要高精度 2D sprite／tilemap／動畫。
- 釣魚目前是初版 timed interaction，還需要視覺魚訊、動畫和多種漁獲。
- 種植、料理、工作台製作、NPC 作息、旅居生活等更完整生活系統待擴展。

## 下一階段
1. CI 完成／修復。
2. Emulator 完整走第一章與存檔重載。
3. 搖桿真機與觸控切換。
4. 純 2D 高精度角色與場景資產。
5. 更多生活互動、NPC 日程和主線延伸。
6. 本次與未來每次聊天都要把進度寫回專案首頁，更新所有接手文件並 readback。

