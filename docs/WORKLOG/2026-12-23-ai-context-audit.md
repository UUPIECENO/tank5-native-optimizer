# AI context inventory and executable policy audit

日期：2026-12-23  
稽核分支：`audit/agent-context-contract-2026-12-23`  
原始基準：`d9bcb2c4d5a35e7bf01a7adc79a3273efcf27884`  
本階段驗證 HEAD：`dc00eaef4ec9990f2ab0f8be8e8228ab7531c74d`  
成功 CI：Actions #7 / Run ID `51197009276`  

## 全庫盤點

CI 稽核器掃描到 472 份 Markdown／MDX，內容合計 12,027,049 bytes，並逐檔記錄路徑、大小與載入層級。完整清單以 JSON 附件上傳，Artifact ID `17605427731`，名稱 `ai-context-inventory`。這是逐檔盤點，不是只抽查文件名稱。

倉庫目前只有兩個專用啟動指令檔：`AGENTS.md` 和 `CLAUDE.md`；後者是前者的相容別名，不是第二份獨立規則。掃描器亦涵蓋 Cursor、Windsurf、Cline、Roo、Continue、Amazon Q、Kiro、Junie、Copilot 指令位置及 Skills。此次盤點沒有找到這些額外指令檔。

## 上下文窗口實證

| 載入方式 | bytes | 約略 token（4 bytes/token） |
|---|---:|---:|
| 全部 Markdown／MDX | 12,027,049 | 3,006,762 |
| 唯一啟動規則 `AGENTS.md` | 10,151 | 2,538 |
| Peanuts 任務路由 | 1,667 | 417 |
| 一份任務指南 | 3,705 至 39,584 | 926 至 9,896 |
| 啟動規則＋路由＋一份指南 | 15,523 至 51,402 | 3,881 至 12,851 |

bytes／4 是粗略估算，不是模型 tokenizer 的實際 token 數。與「把全部 472 份文件都載入」這個極端上限相比，只載入唯一啟動規則少 99.916% 的文字量。實際任務再加入一份對應指南及真正用到的程式碼／測試即可。

## 重要發現與修正

- 原 `peanuts-docs/development/development.md` 指向不存在的 `peanuts-docs/agents/README.md`。已新增 Peanuts Android／Vulkan 任務路由，導向 01–08 任務指南；舊 `docs/agents/` 保留為 nxnative／Apple／Metal 歷史參考。
- `PEANUTS.md`、`CONTRIBUTING.md`、兩份 rolling handover、產生式大索引、技術參考及每款遊戲的 README 均改為按任務／按標題查閱，不應每次全部載入。
- 原 `docs/TANK5_CYBERPUNK_UI_SPEC.md` 混入 NEON EDEN H32–H37 歷史及 RPG／經濟規格。現已拆成 576 行純 TANK5 規格；原本跨產品內容 537 行另存於 `docs/NEON_EDEN_CONTEXT_ARCHIVE_FROM_TANK5_SPEC.md`，完整保留而不再污染 TANK5 需求。TANK5 文件目前不含 `NEON EDEN`、`NEON_EDEN`、`AFTERLIGHT`、`GODOT` 標記，CI 會持續攔截回流。
- `peanuts-docs/project/ARCHITECTURE.md` 曾引用不存在的 `peanuts/tests/test_game_ids.py`。已新增 5 個合成資料測試，覆蓋共享決策程式掃描範圍、C／Python 註解排除、profile Build ID 對應、指定路徑掃描。
- 找到 4 組 Markdown 內容完全相同的路徑群組，其中一組為 AGENTS／CLAUDE 別名，另有跨目錄重複參考文件。未盲目刪除，避免破壞來源歸屬和既有連結。

## 已連接程式與測試的規則

1. AI 作者／署名與私密資料發布限制：`check-publish.sh`。
2. 遊戲資料／建置二進位及 engine／profile PR 分離：`pr_ready.py`。
3. Profile schema、產生式文件與文件樣式：既有 profile、`docs_patches.py`、`docs_symptoms.py`、`docs_style.py` 檢查。
4. 共享程式不得硬編碼遊戲／Build ID：`check_game_ids.py`，新增 `test_game_ids.py`。
5. Observation gate 編號一致、Pack 向後相容、Profile patch API、Rewriter output equivalence：既有對應測試。
6. Agent 指令檔清點、CLAUDE alias、上下文大小預算、壞連結、規則登錄缺漏、跨產品規格污染：新增 `agent_context_audit.py`、registry、9 個回歸測試及 GitHub Actions。

## 必須保留為人類判斷

真機是否成功啟動、使用哪版 driver、跨遊戲 A/B 有無退化、某個 workaround 是否真的可退休、畫面品質、遊戲樂趣、使用者同意、安全風險與產品取捨不能由靜態文字檢查偽裝成已證明。`game_levels.py` 目前能計算 core-gap repair 數量，但 target-zero 尚不是強制 CI gate；必須有真正根因修復與真機證據後才能逐項退休。

## CI 實證

- GitHub Actions #7：`51197009276`，結論 `success`。
- Context audit：472 Markdown／MDX、12,027,049 bytes、4 組完全重複內容，結果 `clean`。
- Context audit regression：9 tests passed。
- Shared Game ID architecture regression：5 tests passed。
- JSON inventory artifact：`ai-context-inventory`，ID `17605427731`，8,419 bytes。

下一階段應逐章檢查架構／需求文件，把確定性約束持續轉成程式、Lint 和屬性測試；不要刪除產品意圖、設計取捨或真機驗收要求。


---

## Phase 2：文件規格對照程式與可執行不變量（2026-12-23）

**本階段仍只在稽核分支工作；未修改 `tank5/9400e-g720mc12-foundation`、未合併 main、未開 PR。**

### 先前 Phase 1 inventory 數字更正

本文件較早段落中的「472 份／12,027,049 bytes／Artifact 17605427731」是早期 workflow snapshot，已被後續完整稽核取代。後續 AI context CI #8（Run `51197457828`，HEAD `32e9e0d02e69705fe75d64820520473e480a98be`）實際掃描 **473 份 Markdown／MDX、12,033,835 bytes、4 組完全重複內容群**；完整逐檔 JSON Artifact ID `17606850503`。不可再引用較早 472 份 snapshot 當作最終數字。

### 本輪新增的可執行規則

1. **Android Local Dispatch 交易原子性**
   - `LocalDispatchLedger.tap` 先計算 revision、CRED、材料與時鐘新值，再一次提交。
   - CRED 上限、材料上限或 revision 溢位時，整份 encoded ledger 必須逐 byte 不變。
   - decode 拒絕活動週期開始時間晚於最後觀察時間。
   - 測試：`HybridEconomyRulesJvmTest`。
   - CI #：Run `51198678307`，**SUCCESS**，HEAD `2b0dfd1b72dd09760d86a853398b8f7400bdf21f`。

2. **NEON EDEN Godot 劇情與本地經濟規則**
   - 新增 `rules_property_test.gd`：線索六種排列、兩種結局、重複／未知證據拒絕、100 種釣魚 roll 分布、能量與物品守恆、修復／商店／出售邊界、失敗輸入不改原 Dictionary。
   - CI #：Run `51199052681`，**SUCCESS**，HEAD `67ce218ebfe3d38b5f0f6cf362df4c2264f6e6a4`；原 Smoke Test、規則測試及 Rainport／Combat／Main Street 截圖上傳全成功。
   - 證據 Artifacts：Rainport `17607296820`；Combat `17607715711`；Main Street `17607042648`。這些是 Godot CI 執行畫面，不是 Android 真機截圖。

3. **Godot 本地存檔 schema 驗證**
   - schema 3 嚴格驗證日期、時間、HP、等級、XP、貨幣、材料、能量、證據唯一性、案件階段一致性、NPC relationship／flags／companion 型別。
   - 只遷移支援的舊版 schema；以預設值補欄位但保留舊進度。未知未來版本與損壞存檔拒絕載入，且不得覆蓋 live state。
   - CI #：Run `51199832790`，**SUCCESS**，HEAD `3f85e09cd7ee4020ecb18332687dfb98d66f19c8`。

4. **Godot 時鐘固定時間算法**
   - `GameState._advance_time` 從逐日 while loop 改為商數／餘數計算；跨日數量不再決定迴圈次數。
   - Energy 上限 100、每天 +55，最多兩次回復可影響最終值。
   - 新測試與舊逐日算法比對一般時間區間，另測 `1,000,000,000,000` 分鐘跳時。
   - 先前 #51200431645 的程式型別錯誤、#51200825914 的 property 測試型別錯誤均已記錄並修正；最新 Godot Run `51201119391`（HEAD `69d87927f3b7c0460b0df63b1c4d4c9400d7007a`）在本 worklog 更新時仍需確認最終結果。不得把上述失敗 run 當成功證據。

5. **Global → Local progression 整數邊界**
   - `LocalProgressionBenefits.getLocalResourceAmount` 改用 `Math.addExact`，避免 `Integer.MAX_VALUE + bonus` wrap 成負數。
   - 對 level 1–100 全部檢查四個門檻（10／25／50／80）；負數基礎材料和整數溢位均拒絕。
   - CI：Run `51200279844`，**SUCCESS**，HEAD `a1d749bc0daf761301d0294a7cf397c0b862badf`。

6. **Android Local Save Vault 尺寸與刪除**
   - AES-GCM envelope 固定 overhead 48 bytes（32-byte header + 16-byte auth tag），計算採 long。
   - Save 寫入前檢查加密後 envelope 不超過 load 同一個 64 MiB 上限。
   - 刪除改用 `AtomicFile.delete()`，不再只刪 base file；source guard 檢查刪除與 size-guard 接線。
   - JVM CI：Run `51200882029`，**SUCCESS**，HEAD `9f3681c746f88189460d92dc2f922fb9d3f1c816`。
   - **驗證界線：** 尺寸 helper 是 JVM 直接測試；AndroidLocalSaveVault 的整合目前由 JVM 原始碼契約檢查保護，還不是 Android instrumentation／TANK5 真機測試。

### Context policy／registry CI

上述 deterministic rules 均已登錄 `docs/AI_CONTEXT_REGISTRY.json`，其人類驗收界線同步在 `docs/AI_CONTEXT_POLICY.md`。最近的 context contract runs：
- `51200950692`：SUCCESS，驗證 registry update。
- `51200959914`：SUCCESS，驗證 policy update。

### 尚未完成／不能宣稱已證明

- 本輪只處理已讀取且可對照的 NEON EDEN 派工、經濟、劇情規則、存檔與時鐘部分，不代表 473 份 Markdown 全部已消除或轉換完成。
- 視覺美感、手感、真機效能、Root／hook／離線時間可信度、加密存檔舊版回放、全球權威服務、多人交易／市場，仍要各自驗收；不能用 JVM／headless CI 取代。
- NEON EDEN G1 完整可玩垂直切片、六城、職業、Boss、市場、ICP 等大系統仍以原規格及其程式成熟度為準；未因本輪單元測試而完成。
- 不做 merge／PR，不把稽核分支提交當作原始產品分支已交付。


### Final validation update

- Godot Core Run `51201119391`: **SUCCESS**, HEAD `69d87927f3b7c0460b0df63b1c4d4c9400d7007a`. Import、原 Smoke Test、完整規則 properties、Rainport／Combat／Main Street Vulkan capture 與三份 artifact upload 全部通過。
- Property log 包含 `PROPERTY_TIME_ADVANCE_PASS`、`PROPERTY_SAVE_VALIDATION_PASS` 與 `NEON_EDEN_RULE_PROPERTIES_PASS`；一兆分鐘跳時測試通過。
- 最終 Godot artifacts：Rainport `17608256375`（SHA-256 `1a8130598aece25eae36e9c336c0c961a861b560921e13ea28a89ee4f2bf3c16`）；Combat `17607383983`（SHA-256 `2482da6da007a80579b72672353f2699408afd22d74bcaddcd67939a98882163`）；Main Street `17607941316`（SHA-256 `97240e4acbe71d874f3380c8b9f8e71580e08e29a4e0a09fea6fc2be30d0d300`）。
- Android save-vault JVM + source-contract guard Run `51200882029`: **SUCCESS**, HEAD `9f3681c746f88189460d92dc2f922fb9d3f1c816`。
- Latest context contract validation after registry/policy updates: Runs `51200950692` and `51200959914`: **SUCCESS**.
- 交接時仍須注意：Godot 截圖是 CI 上的 Godot Vulkan renderer 證據，不等於 TANK5 Android 真機效能／畫面驗收；Android Vault 的刪除接線仍需 Android Instrumentation 或真機覆核。

---

## Phase 2 addendum：完整職業矩陣、存檔復原與並行安全（2026-12-23）

此 addendum 的結論優先於本文件前段較早的「Android Vault source guard」描述；目前 JVM workflow 已直接編譯並執行 production `AndroidLocalSaveVault.java`。

### 追加程式／測試

1. **Global → Local 職業與派工完整矩陣**
   - 以 7 種 `GlobalProfession`（6 種職業＋NONE）× 全球等級 1–100 × Boss 勝場 0／1 × 全部 10 種 `JobType`，逐項驗證 **14,000 組**職業／等級／Boss／派工解鎖結果。
   - 每個組合另驗證解鎖工作數、Blueprint tier 上限，以及不可能產生 World asset／World CRED／可交易物品。
   - H28 文件現已寫清楚每種職業最低等級與本地工作映射，避免需求文案只有敘述而無明確門檻。
2. **所有十種派工的材料歸屬與數量**
   - 十種工作分別 start／claim；領獎時故意選擇 Salvage Run 作為下一輪，確認獎勵屬於剛完成的工作，不會被下一項工作覆蓋。
   - 逐項檢查材料 enum、基礎數量及 Level 80 的 +4 材料加成；工作基礎產量已寫入 `NEON_EDEN_LOCAL_DISPATCH_IMPLEMENTATION.md`。
   - 全矩陣及派工材料測試在 Java CI #51203194246（HEAD `a022c3948700b4a0884fa30722c752bd33477438`）及後續 run #51203890146 持續通過。
3. **HybridWorldBoundary 全 enum 信任邊界**
   - 遍歷每個 `DataType`，檢查資料域、同步權限、是否需要 canonical World service；唯一允許本地同步的是 `COSMETIC_PREFERENCE`；所有類型都不得由本地資料鑄造 World asset；null 必須拒絕。
   - 此測試已包含在後續 Java CI #51203194246／#51203890146。
4. **AES-GCM metadata／nonce 完整性**
   - 測試竄改 ciphertext、sequence header、nonce、encrypted-length 及使用錯誤金鑰，均必須使 decrypt 失敗。
   - `readSequence()` 已明確註記只是讀取未驗證 header；只有 `decrypt()` 成功後，sequence 才可視為通過認證。此完整性保護不防止舊版有效密文 replay。
5. **AndroidLocalSaveVault 實際類別 JVM 整合測試**
   - Workflow 直接 `javac` 編譯 production `AndroidLocalSaveVault.java`，搭配最小 `Context`、`AtomicFile`、Keystore test doubles，呼叫真實 Vault class。
   - 驗證 save/load round-trip、缺 base 時以 `.bak` 復原、有效 base + 未完成 `.new` 時保留 base 並丟棄 `.new`、只有 orphan `.new` 時 fail-closed、delete 同時清除 base／`.new`／`.bak`、64 MiB 上限在寫入前拒絕、slot path traversal 拒絕。
   - `AndroidLocalSaveVault` 新增程序內 `IO_LOCK` 將 save/load/delete 串行化；另有 writer／reader／deleter 三個執行緒對同一 slot 各 80 次並行操作，確認讀取只取得完整有效 payload。
   - AOSP `AtomicFile` 明確聲明本身不提供 file-locking semantics，呼叫端必須自行保護並行存取；官方實作也定義 `.new`、legacy `.bak` 的復原以及刪除行為。來源：[AOSP AtomicFile.java](https://android.googlesource.com/platform/frameworks/base/+/HEAD/core/java/android/util/AtomicFile.java)。
   - Java contract CI #51203890146 **SUCCESS**，HEAD `3efa70c2734cd23b51819b50df8ff5be0939374b`；執行日誌最後輸出 `ok`。

### 最新驗證狀態與界線

- Godot 4.8：Run #51201119391 **SUCCESS**，測試 HEAD `69d87927f3b7c0460b0df63b1c4d4c9400d7007a`；包含規則 properties、存檔 schema、1 兆分鐘 O(1) 時鐘跳時、Smoke Test 及 3 組 Vulkan captures。
- Android local rules／Vault JVM contracts：Run #51203890146 **SUCCESS**，測試 HEAD `3efa70c2734cd23b51819b50df8ff5be0939374b`。
- AI context registry／policy：Run #51204040210 **SUCCESS**，驗證 HEAD `786486e2bc528c019a1c79a80162f792051c8509`。
- 完整 TANK5 Android ARM64 Debug APK Gradle run #51203890127 在這次 addendum 建立時仍為 `in_progress`，測試 HEAD `3efa70c2734cd23b51819b50df8ff5be0939374b`；不能宣稱 APK 建置已通過，必須查最後狀態。
- JVM `AtomicFile` test double 只模擬 AOSP 的可觀察檔案生命週期，不是 Android Framework 原始實作；正式 Android Keystore、檔案系統斷電復原及多程序互斥仍須 Android Instrumentation／真機驗收。`IO_LOCK` 只保護同一 App process。
- 這些修改仍只在 `audit/agent-context-contract-2026-12-23`；沒有 merge、PR 或改寫原 TANK5 開發分支。

---
