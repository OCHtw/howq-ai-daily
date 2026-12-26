title=6 間 Coding Agent 綜合比較
date=2026-12-25
dateModified=2026-12-25
type=post
status=published
category=隨筆
cover=
tags=軟體工具,產品策略
summary=隨著開發工具進入 AI 自主代理時代，單靠「一步步對話」雖能大幅加速，但面對大型專案仍容易出現改壞舊模組或方向跑偏的痛點。本文整理截至 2026 年 12 月最強 6 間 Coding Agent（Anthropic Claude Code、OpenAI Codex、SpaceXSI Grok Build、Cognition Devin、GitHub Copilot、Google Antigravity）的核心定位、定價與限制，橫向評比它們在 PM、RA、SA、SD、PG、QA、架構師、DevOps 與資安共 9 大角色的實戰表現，並提出「每家限選 3 角色、每角色配 2 家互補」的 18 格對稱配額表，思考跨入可控的 AI 自主開發流程。
tldr1=沒有單一全能工具：Claude Code 穩坐複雜重構、邏輯推理與後端契約設計天花板；Grok Build（原 Cursor）憑提速 3 倍的 IDE、多層子代理、Mac VM／Android 模擬器與 Apps 一鍵部署領跑日常開發與跨端驗證；GitHub Copilot 則以 Issue／PR／Actions 原生整合與 CodeQL＋AI Scan 稱霸 DevOps 與靜態資安修補。
tldr2=上游規劃、舊系統脈絡與互動原型各自稱王：Google Antigravity（Gemini）靠低幻覺率（Neon xhigh 14%、Carbon high 11%）與商務簡報評測第一（1,884 Elo），成為 PM、RA 與架構規劃首選；Cognition Devin 憑 DeepWiki、工單系統串接與原生紅隊掃描主攻舊系統變更（SA／RA）與資安；OpenAI Codex 則靠高偏好度前端 UI 與桌面 GUI 操作測試拿下 SD 與互動驗證優勢。
tldr3=「分工互補＋守住底線」才敢安心放手：避免把所有任務丟給單一 Agent 導致改壞模組或腦補假規格，可依 18 格配額表混搭互補（如 Antigravity 寫規格、Devin 盤點老系統、Claude Code 壓力測試與重構、Copilot 把關 CI／資安），同時留意關鍵防呆——例如查核需求時避免將 Helium 降檔至 low／minimal、關鍵商業邏輯維持人工複核，並事先評估 Copilot AI Credits、Devin 共用額度與第三方模型另計的成本。
faq1Question=
faq1Answer=
faq2Question=
faq2Answer=
faq3Question=
faq3Answer=
~~~~~~

小編過去一直是透過對話的方式，一步一步跟AI大大喬程式產生，其實速度已經比自己寫快10倍，成果也令小編驚艷。但小編一直沒有放開手，主要是有幾次不太好的體驗，常將寫好的模組改壞或變成自己不想要的方向。只是想想，未來一定是AI自主開發，還是得先試著嘗試。網路那麼多大神提供了寶貴的作法建議，就來學看看吧。


## Top 6 Coding Agent

| 公司／代表產品 | 核心定位與介面 | 代表模型（2026/12） | 個人起始月費（USD） | 團隊／企業方案 | 多模型切換 | 
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Anthropic**<br>Claude Code | 終端機優先、複雜推理與程式碼審查 | Opus 5.6、Sonnet 5.6、Fable | $20（無免費版；年繳約 $17） | Team $20/$100（年繳）；Enterprise $20＋API 用量 | 僅限 Claude 系列 | 
| **OpenAI**<br>OpenAI Codex | CLI＋桌面 App＋雲端非同步與 GUI 操作 | GPT-6.3 Astra、GPT-6.2 Sol、GPT-6 Luna | $0 免費（桌面 Luna）／Plus $20 | Business $20/人（年繳、2 人起）；月繳 $25 | 僅限 GPT 系列 | 
| **SpaceXSI**<br>Grok Build（原 Cursor） | 重寫版 IDE＋整合終端＋雲端 VM 協作 | Grok 4.7、Composer 2.5＋第三方 | $0 免費／Plus $8／Premium $30 | Teams 依席位層級＋Token 費率 | 支援（Premium 起預付 API 另計） | 
| **Cognition**<br>Devin（含 Devin Desktop） | 雲端自主工程 VM＋IDE＋工單與紅隊掃描 | SWE-2＋Fusion 多廠牌路由 | $0 免費／Pro $20／Max $200 | Teams 固定 $80（最多 100 人）＋共用額度 | 支援 OpenAI、Claude、Gemini 等 | 
| **GitHub（Microsoft）**<br>GitHub Copilot | Issue／PR／CI 原生整合＋企業治理 | 多廠牌＋Copilot Fusion 智慧路由 | $0 免費／Pro $10／Pro+ $39 | Business $19/席；Enterprise $39/席 | 支援多模型＋Claude Code／Codex 代理 | 
| **Google**<br>Antigravity（Gemini） | 全端多介面（App／手機／CLI／IDE／SDK）＋平行子代理 | Gemini Helium、Gemini 4 Neon／Carbon | $0 免費（預設 Helium）／AI Pro $19.99 | Team $20/$100（年繳）；Enterprise $30＋（或 PAYG） | 企業／付費可選配第三方（預設關閉、PAYG） | 

*註：*
- *台灣地區參考月費：Google AI Plus 約 NT$165／月、AI Pro 約 NT$650／月；ChatGPT Plus 約 NT$690／月。*
- *GitHub Copilot 自 2026 年 6 月起改為 GitHub AI Credits 用量制，合格的 GitHub Enterprise Cloud 用戶新授權模式下免另購席次費、用量另計。*
- *Cognition Teams 方案為固定月費 $80／月（最多支援 100 名成員，不按席計費），另以共用隨選額度扣抵。*


### RA（需求分析師）能力橫向比較

RA（需求分析師）——核心任務是釐清模糊需求、不腦補規則、寫出無歧義的規格書（PRD／SRS／User Story／驗收標準 AC），並對齊利害關係人與既有系統。

| 排名／產品 | 從零寫 PRD／簡報溝通 | 讀舊系統寫 CR／工單連動 | 抓規格漏洞／邊界條件 | 轉互動原型確認需求 | 主要短板（對 RA） |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Google Antigravity**（Gemini） | ★★★★★（官方主打 PM／TPM，Helium 簡報評測第一） | ★★★★（可多介面讀庫與派子代理） | ★★★★★（Neon／Carbon 高檔位幻覺率明顯更低） | ★★★★（可派代理平行做原型與驗證） | Helium 若切到 low／minimal 幻覺率飆升，易亂補假規格 |
| **2. Cognition Devin**（含 Devin Desktop） | ★★★☆（偏工程語言，非簡報強項） | ★★★★★（DeepWiki＋Ask Devin＋Jira／Linear／Slack／Teams） | ★★★★（會話前互動規劃可提前釐清疑問） | ★★★（能跑雲端環境，但非視覺原型主場） | 偶爾仍會誤判既有程式碼現況，關鍵規則必須人工複核 |
| **3. Anthropic Claude Code** | ★★★☆（純文字邏輯強，無原生商務簡報生態） | ★★★★（深度讀庫與跨模組追影響範圍） | ★★★★★（推理與嚴謹度極強，最擅長找邏輯死角） | ★★★☆（寫得出功能，但偏向終端機工程師視角） | 介面偏終端機，對非技術背景 RA 門檻高；Opus 5.5 基準幻覺率高於 Neon／Carbon |
| **4. OpenAI Codex** | ★★★★（口語／多模態互動順、音訊與動態感知） | ★★★☆（重在任務執行而非工單知識庫治理） | ★★★☆（Astra 幻覺率相對偏高，易過度推論未定義細節） | ★★★★★（前端 UI 偏好度高＋桌面 GUI 實操驗證） | 寫嚴格 SRS／商業規則文件時，須嚴防它自行補完沒確認的假設 |
| **5. GitHub Copilot** | ★★☆（缺乏前端訪談與文件溝通定位） | ★★★★（原生嵌在 GitHub Issue／PR 內拆任務） | ★★★☆（可切換多模型輔助審查） | ★★★（主要靠 IDE 與呼叫外部 Agent） | 高度綁定開發階段的 GitHub 流程，較難覆蓋跨部門需求收斂 |
| **6. SpaceXSI Grok Build**（原 Cursor） | ★★☆（重心不在商務文件或需求管理） | ★★★（偏向把已知規格平行拆分實作） | ★★★（偏向程式碼與環境驗證） | ★★★★（內建 Apps 部署與 VM／模擬器展示） | 優勢集中在開發、QA 與部署端，上游 RA 階段差異化最小 |


#### 依 RA 實際工作場景怎麼選？

* 場景一：從零訪談、寫 PRD／SRS、對老闆與客戶簡報 → 首選 Google Antigravity（Gemini）
RA 最怕「模型自己編出不存在的商業規則」。前一輪提到的 Gemini 4 Neon（xhigh 幻覺率 14%）／Carbon（high 11%） 遠低於 Opus 5.5（50%） 與 Astra（64%），很適合拿來整理互相矛盾的會議紀錄與列出待確認清單（Open Questions）。再加上 Gemini Helium 在 AA-Briefcase 商務簡報評測拿下公開模型第一（1,884 Elo），以及官方涵蓋 App／手機／IDE 的跨裝置形態，從訪談、規格到簡報溝通銜接最順。（實務提醒：撰寫與查核需求時，Helium 務必鎖在 high 以上，避免降檔觸發 30%～59% 幻覺率。）

* 場景二：維護既有大系統、接 Slack／Jira 需求寫變更單（CR） → 首選 Cognition Devin
企業裡多數 RA 不是開新案，而是回答「加這個欄位／改這個退費規則，會不會撞壞舊流程？」。Devin 原生接通 Slack、Teams、Linear、Jira，搭配 DeepWiki 與 Ask Devin，能直接在會話前互動釐清、並追溯既有系統脈絡，這點比單純聊天的規格撰寫工具實用得多。

* 場景三：規格寫完交給 SA／SD／PG 前「挑錯與壓力測試」 → 首選 Anthropic Claude Code
當初稿已經有了，把文件跟既有程式碼庫一起丟給 Claude Code，請它專門扮演「刁鑽 Reviewer」——逐條抓狀態機缺漏、例外流程、權限越界與前後用語不一致——是目前最不容易漏掉工程地雷的做法。

* 場景四：使用者「講不清楚要什麼，看到畫面才會改口」 → 搭 OpenAI Codex
RA 常卡在文字確認完、上線才被說「不是我要的感覺」。Codex 在前端介面生成與桌面 GUI 操作驗證表現突出，適合快速把模糊需求變成可點擊的原型，當場跟需求方拍板定案，再回頭固化成正式 AC。


總結：純 RA 主力選 Google Antigravity；背著舊系統與工單系統的 RA 選 Devin；需要把規格逼到滴水不漏，再補一把 Claude Code 當審稿人。

---

### PM（產品經理）能力橫向比較

PM（產品經理）——核心任務是定義產品方向與優先序、對齊利害關係人與商業目標、撰寫簡報與溝通文件，並快速驗證 MVP 是否值得投入開發。

| 排名／產品 | 商業溝通／簡報產出 | 需求排期／工單脈絡 | 跨裝置協作／資訊可信度 | 原型驗證／MVP 展示 | 主要短板（對 PM） |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Google Antigravity**（Gemini） | ★★★★★（官方主打 PM／TPM，Helium 簡報評測 1,884 Elo 第一） | ★★★★（可派代理整理與拆分多項任務） | ★★★★★（App／手機／IDE 覆蓋，Neon／Carbon 高檔位幻覺率低） | ★★★★（可由 Orchestrator 平行產出並驗證原型） | Helium 若切到 low／minimal 幻覺率升至 30%～59%，查核決策易誤判 |
| **2. OpenAI Codex** | ★★★★（多模態、音訊與動態感知，溝通直覺） | ★★★☆（重在任務委派，非工單知識庫治理） | ★★★☆（支援桌面與雲端，但 Astra 幻覺率 64% 偏高） | ★★★★★（前端介面偏好度高，可快速做出可操作原型） | 商務決策與市場假設須嚴防 Astra 自行補完未查證資訊 |
| **3. Cognition Devin**（含 Devin Desktop） | ★★★☆（輸出偏工程視角，非商務簡報強項） | ★★★★★（原生串接 Slack／Teams／Linear／Jira 與 DeepWiki） | ★★★★（會話前互動規劃，可追溯專案真實進度） | ★★★☆（雲端環境可跑原型，但非視覺呈現主場） | 對非技術背景 PM 較偏向研發團隊協作工具，簡報包裝弱 |
| **4. Anthropic Claude Code** | ★★★☆（邏輯推演強，缺乏原生簡報生態） | ★★★★（適合做優先序取捨與風險分析） | ★★★☆（支援網頁／手機／Slack，但核心體驗偏終端機） | ★★★☆（可快速做出功能，但偏工程師視角） | 無免費方案且介面技術門檻高，Opus 5.5 基準幻覺率高於 Neon／Carbon |
| **5. GitHub Copilot** | ★★☆（缺乏產品簡報與商業溝通定位） | ★★★★（原生嵌在 GitHub Issue／PR 追蹤進度） | ★★★☆（多廠牌模型彈性，但以開發者工作區為主） | ★★★（需透過 IDE 或呼叫外部 Agent 完成） | 視野高度侷限於 GitHub 研發階段，難覆蓋上游商業規劃 |
| **6. SpaceXSI Grok Build**（原 Cursor） | ★★☆（重心不在商務簡報與產品策略） | ★★★（擅長拆解已知任務而非產品路線圖） | ★★★☆（支援手機端遠端接管與多人協作 Projects） | ★★★★☆（Apps 一鍵部署分享網址，方便利害關係人試用） | 優勢集中在開發、QA 與部署端，產品定義階段差異化最小 |


#### 依 PM 實際工作場景怎麼選？

- 場景一：整理競品與會議脈絡、對主管與客戶提案簡報 → 首選 Google Antigravity（Gemini）
Antigravity 是 6 家中唯一在官方定位同時主打 PM／TPM 的平台。Gemini Helium 在 AA-Briefcase 商務簡報評測拿下公開模型第一（1,884 Elo），搭配 Gemini 4 Neon（xhigh 幻覺率 14%）／Carbon（high 11%）整理事實與數據，能降低簡報裡出現假數字或亂編結論的風險。（實務提醒：查核類工作務必鎖在 high 以上，避免降檔觸發幻覺。）

- 場景二：推進既有產品迭代、在群組與工單間同步進度 → 搭 Cognition Devin
若 PM 每天得在 Slack、Teams、Linear、Jira 之間追功能可行性與時程，Devin 的 DeepWiki 與 Ask Devin 能直接從程式碼與歷史脈絡回答「這個需求牽涉多大改動」，減少來回等待工程師估工的時間。

- 場景三：開會前快速做出可點擊 MVP 驗證想法 → 搭 OpenAI Codex 或 Grok Build
要說服利害關係人，「看得到畫面」永遠比文字快。OpenAI Codex 產出的前端介面視覺偏好度高（近五分之四審查者偏好 GPT-6.3 Astra 勝過 6.2 Astra）；若需要直接丟一條網址給大家用手機點開試用，Grok Build 內建的 Apps 一鍵部署也很順手。


總結：提案溝通與跨裝置主控首選 Google Antigravity；追工單評估改動搭 Devin；想快速端出 MVP 原型驗證市場反應則補 OpenAI Codex。

---

### SA（系統分析師）能力橫向比較

SA（系統分析師）——核心任務是盤點既有系統脈絡、承接需求單並轉譯為系統功能與資料流變更、分析跨模組影響範圍，確保改動不會破壞現行業務。

| 排名／產品 | 舊系統盤點／脈絡理解 | 工單與協作工具串接 | 影響範圍／變更分析 | 互動規劃／低幻覺準確度 | 主要短板（對 SA） |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Cognition Devin**（含 Devin Desktop） | ★★★★★（DeepWiki＋Ask Devin 專攻既有專案知識化） | ★★★★★（原生串接 Slack／Teams／Linear／Jira） | ★★★★☆（能追蹤工單上下文與變更影響） | ★★★★（會話前互動規劃，提前對齊規格疑問） | 偶有誤判既有程式碼庫現況，關鍵商業邏輯須人工複核 |
| **2. Google Antigravity**（Gemini） | ★★★★☆（官方鎖定遺留系統遷移與開發者上手場景） | ★★★★（跨介面協作與多代理查核） | ★★★★☆（Orchestrator 拆解並驗證跨區影響） | ★★★★★（Neon／Carbon 高檔位幻覺率 14%／11%，最適合查證） | 缺乏像 DeepWiki／Jira 原生閉環一樣的工單治理深度 |
| **3. Anthropic Claude Code** | ★★★★☆（深度讀庫與跨模組追呼叫鏈極強） | ★★★☆（支援 Slack，但非以工單知識庫為主軸） | ★★★★★（推理嚴謹，最擅長挖隱性耦合與邏輯死角） | ★★★★（可做細緻追問，但 Opus 5.5 基準幻覺率較高） | 介面偏終端機，文件與工單系統整合度不如 Devin |
| **4. OpenAI Codex** | ★★★☆（偏重執行已定義任務與流程驗證） | ★★★☆（重在非同步任務委派，工單治理較弱） | ★★★★（適合把分析結果落地為驗證原型） | ★★★☆（Astra 幻覺率偏高，易過度推論未確認規則） | 維護大型遺留系統時，必須嚴控未經證實的系統假設 |
| **5. GitHub Copilot** | ★★★★（深度結合 repo 脈絡與多編輯器覆蓋） | ★★★★（原生嵌在 GitHub Issue／PR 流程內拆解任務） | ★★★☆（可切換多模型輔助比對 PR 變更） | ★★★☆（依所選模型波動，較無獨立規劃知識庫） | 僅圍繞 GitHub 生態，跨 Jira／Teams／非工程部門受限 |
| **6. SpaceXSI Grok Build**（原 Cursor） | ★★★★（跨會話動態記憶與 fast Agents Window 掃庫） | ★★★（重點在平行實作與 PR 機器人） | ★★★☆（擅長透過多子代理實地跑程式碼驗證） | ★★★（以開發與測試閉環為主，非分析文件主場） | 上游工單串接與系統分析產物（如規格／影響評估）支援較少 |


#### 依 SA 實際工作場景怎麼選？

- 場景一：接手沒文件的大系統、從 Slack／Jira 直接做變更分析 → 首選 Cognition Devin
企業 SA 最常面對「老專案沒人敢動、需求又一直從聊天室與工單湧進來」。Devin 透過 DeepWiki 與 Ask Devin 建立程式碼脈絡，再直接串接 Slack、Teams、Linear、Jira 啟動會話前互動規劃，是從工單走到技術分析最連貫的工具。

- 場景二：遺留系統現代化盤點與高可信度影響報告 → 搭 Google Antigravity（Gemini）
涉及大量規格比對與跨系統遷移評估時，誤差代價極高。Antigravity 官方已主打遺留系統遷移與開發者上手，加上 Gemini 4 Neon（14%）與 Carbon（11%）幻覺率明顯低於競品，非常適合產出給主管簽核的評估表與差異盤點。

- 場景三：針對高風險變更做「最壞情境與邊界推演」 → 補 Anthropic Claude Code
在把系統變更單正式定案前，將相關模組與規格丟給 Claude Code 追查隱性依賴、交易一致性與例外狀態，能幫 SA 提前揪出跨模組改動時最容易漏看的連鎖反應。


總結：背著工單與老系統的日常 SA 首選 Cognition Devin；重視遺留系統遷移盤點與低幻覺準確度搭 Google Antigravity；高風險變更再由 Claude Code 把關細節。

---

### SD（系統設計師）能力橫向比較

SD（系統設計師）——核心任務是把需求與分析轉化為可實作的設計藍圖，涵蓋畫面與互動流程（UI／UX 原型）、模組切分、API 介面契約與資料結構設計。

| 排名／產品 | UI／互動原型與視覺設計 | 模組／API 與資料結構設計 | 設計嚴謹度／邊界一致性 | 設計展示與即時驗證 | 主要短板（對 SD） |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. OpenAI Codex** | ★★★★★（近五分之四審查者偏好 GPT-6.3 Astra 前端設計，含動態與音訊感知） | ★★★★（可同步把流程原型轉為可執行設計骨架） | ★★★☆（Astra 幻覺率較高，嚴格介面契約需人工校對） | ★★★★★（桌面 macOS／Windows Computer Use 直接操作驗證） | 桌面 App 暫無 Linux 版；細緻的跨模組 API 規格仍須鎖定約束 |
| **2. Anthropic Claude Code** | ★★★☆（寫得出介面，但強項在工程邏輯而非視覺美感） | ★★★★★（Opus 5.6 強化空間推理與多步驟工具鏈，邊界定義精準） | ★★★★★（邏輯一致性與例外條件推理為業界標竿） | ★★★★（自我檢查與驗證穩定度極高，偏終端機視角） | 無原生視覺原型體驗，偏重後端與系統契約設計 |
| **3. Google Antigravity**（Gemini） | ★★★★（支援多介面原型製作與跨裝置呈現） | ★★★★☆（Orchestrator 適合先規劃再派子代理落實） | ★★★★☆（Neon／Carbon 高檔位低幻覺，規格文件忠實度高） | ★★★★☆（可派平行 Helium 子代理做 Web／瀏覽器驗證） | 單一前端介面視覺偏好度與桌面 GUI 實操生態不如 Codex |
| **4. Cognition Devin**（含 Devin Desktop） | ★★★☆（非視覺設計主場，重在系統與功能落地） | ★★★★（能依既有程式碼庫風格擴充 API 與資料結構） | ★★★★（會話前互動規劃與 DeepWiki 有利對齊既有慣例） | ★★★☆（雲端沙盒可部署預覽，但非快速視覺迭代工具） | 介面設計靈活度有限，偶有誤判既有結構現況 |
| **5. SpaceXSI Grok Build**（原 Cursor） | ★★★★（結合重寫版 IDE 與多模型切換，前端迭代快） | ★★★★（可利用平行子代理同步實作前後端契約） | ★★★☆（重心偏實作與環境驗證，設計文件嚴謹度次之） | ★★★★★（Mac VM／Android 模擬器＋Apps 一鍵分享展示） | 較偏向「邊寫邊改」，前期抽象設計文件治理並非強項 |
| **6. GitHub Copilot** | ★★★☆（IDE 內可調用 GPT-6.3 Astra 等多模型輔助） | ★★★★（覆蓋多 IDE，適合貼近既有 Repo 設計 PR 切片） | ★★★☆（取決於路由選用的模型與既有審查規則） | ★★★☆（支援雲端沙盒執行與呼叫外部 Agent） | 缺少獨立的視覺設計與互動驗證工作區 |


#### 依 SD 實際工作場景怎麼選？

- 場景一：把規格轉成可操作的前端介面與互動原型 → 首選 OpenAI Codex
OpenAI 在 GPT-6.3 Astra 內部評測中，獲得近五分之四審查者偏好其前端介面設計（相較 GPT-6.2 Astra），再加上原生動態／音訊感知與桌面 Computer Use 實操驗證，非常適合把草圖直接變成可驗證的互動設計。

- 場景二：後端模組切分、狀態機、API 契約與資料表設計 → 首選 Anthropic Claude Code
偏重後端與核心領域模型的 SD，最在意介面語義清楚、例外處理無死角。Claude Opus 5.6（2026/12/22 發布）強化的空間推理與自主檢查能力，搭配嚴謹的結構化輸出，特別適合產出與審查 API／資料結構設計。

- 場景三：跨端展示設計成果（含 iOS／macOS／Android 與網頁） → 搭 SpaceXSI Grok Build
當設計需要同時在行動裝置與桌面驗證呈現時，Grok Build 於 2026/12/17 新增的 Mac VM 與 Android 模擬器，再加上 Apps 一鍵發布預覽連結，能大幅縮短設計師與工程端之間的來回確認週期。


總結：前端與互動流程設計首選 OpenAI Codex；後端模組與 API／資料契約設計首選 Anthropic Claude Code；需要跨行動端模擬器與即時網址展示再搭 Grok Build。

---

### PG（程式設計師）能力橫向比較

PG（程式設計師）——核心任務是高效率、高品質地完成程式碼實作、除錯、重構與單元修復，並在可控成本下兼顧開發流暢度與跨工具整合。

| 排名／產品 | 複雜重構／除錯上限 | 平行多 Agent／自主執行 | IDE 整合／開發流暢度 | 成本效率／多模型彈性 | 主要短板（對 PG） |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Anthropic Claude Code** | ★★★★★（Arena #1／#2，Fable 5.2 Max 1,484 分、FrontierCode 2.0 50.2%） | ★★★★☆（背景多層子 Agent 協作與自我驗證極穩） | ★★★★（終端機核心，另支援 VS Code／JetBrains／桌面） | ★★★☆（無免費版、僅限 Claude 系列，Opus 5.6 API $4／$20） | 無法切換第三方模型，重度平行開發容易受限額與單一廠商價格影響 |
| **2. SpaceXSI Grok Build**（原 Cursor） | ★★★★☆（Composer 2.5＋Grok 4.7＋可切第三方前緣模型） | ★★★★★（Agents Window 快 3 倍、最深 5 層子 Agent 傳訊、數百平行拆分） | ★★★★★（重寫版 IDE＋整合終端＋跨會話動態記憶） | ★★★★（Plus $8 入門便宜，但第三方模型須 Premium $30 起另儲預付） | 舊 Cursor 訂戶一旦轉入 Grok 方案即無法退回，第三方費用另計 |
| **3. OpenAI Codex** | ★★★★☆（GPT-6.3 Astra Arena #3 1,427 分，Terminal-Bench 4.1 領先） | ★★★★★（平行管理多組 Agent，支援最長 24 小時持續執行模式） | ★★★★（CLI＋IDE＋macOS／Windows 桌面 App＋雲端） | ★★★★☆（Astra medium 低單任務成本，日常有 Sol $2／$10 可降本） | 僅限 GPT 系列；官方桌面 App 暫無 Linux 版（Linux 需用 CLI） |
| **4. GitHub Copilot** | ★★★★（多模型切換，Pro 以上可直接呼叫 Claude Code 與 Codex） | ★★★★（隔離沙盒自動跑測試與 linter 再推 PR） | ★★★★★（市占 58.7% 第二，通吃 VS Code／VS／JetBrains／Eclipse／Xcode） | ★★★★★（Pro $10 門檻最低，Copilot Fusion 71.2% 領先 Terminal-Bench 4.1） | 2026/6 起改採 GitHub AI Credits 計費，重度用量須留意點數消耗 |
| **5. Cognition Devin**（含 Devin Desktop） | ★★★★（擅長規格明確、約 3 小時內收斂的修復與升級） | ★★★★★（單人最高 150 個並行雲端 VM 會話＋ACP 調度外部 Agent） | ★★★★（Devin Desktop 保留完整 IDE 與免費版 Tab 補全） | ★★★★（Pro $20 起；Teams 固定 $80／月最多 100 人＋共用額度） | Windsurf 的 JetBrains 外掛已進入維護模式；仍偶有誤判程式碼現況 |
| **6. Google Antigravity**（Gemini） | ★★★★（Neon CursorBench 4.1 65.4% 居冠、Coding Agent Index 59） | ★★★★☆（Orchestrator 指揮大量平行 Helium 子代理） | ★★★★（App／手機／CLI／IDE／SDK 全端覆蓋） | ★★★★★（免費版預設 Helium，API 僅 $1.50／$7.50 每百萬 Token） | 開發者生態採用率尚在追趕前五名；第三方模型預設關閉（PAYG 選配） |


#### 依 PG 實際工作場景怎麼選？

- 場景一：啃硬骨頭、疑難 Bug 與大專案深度重構 → 首選 Anthropic Claude Code
在 Stack Overflow 2026 調查以 65.5% 奪得採用率第一並非偶然：從 Fable 5.2 Max 拿下 Arena Coding Index 榜首（1,484 分）與 FrontierCode 2.0 第一（50.2%），到 Opus 5.6 High 居 Arena 第 2（1,432 分），遇到最棘手的跨檔案除錯與邏輯重構時，Claude Code 依然是品質天花板。

- 場景二：高頻日常寫碼、多開子代理高速迭代 → 首選 SpaceXSI Grok Build（原 Cursor）
重寫後的 Agents Window 脫離舊有 VS Code 底層並提速 3 倍，加上 Grok Build 2.0 整合終端支援最深 5 層子代理互相傳訊與跨會話記憶，寫日常功能與多工拆分的體感流暢度最強。

- 場景三：規格明確的批次修復／遷移，或跨多種 IDE 混編 → 搭 Devin／GitHub Copilot／Codex
想把明確工單（3 小時內可收斂的遷移、相依升級、補測試）丟進雲端大量平行跑，Devin（最多 150 個並行會話）或 OpenAI Codex（最長 24 小時 Persistent 模式，日常可切低價的 GPT-6.2 Sol 壓低成本）最省心力；若是 Eclipse、JetBrains、Visual Studio 等多元 IDE 用戶，或想只付 $10／月入門並彈性呼叫多種模型，GitHub Copilot 最划算。


總結：品質攻堅首選 Anthropic Claude Code；IDE 多代理高頻開發首選 Grok Build；長程背景委派選 Codex／Devin；低門檻多 IDE 整合選 GitHub Copilot。

---

### QA（品質保證／測試工程師）能力橫向比較

QA（品質保證／測試工程師）——核心任務是系統化設計測試案例、大規模探索式抓 Bug、執行跨平台 UI／端對端（E2E）回歸驗證，並形成「發現問題→修復→重測」的閉環。

| 排名／產品 | 平行探索式測試／效率 | 跨平台 GUI／模擬器操作 | 測試腳本／覆蓋率補強 | Bug 重現／修復驗證閉環 | 主要短板（對 QA） |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Google Antigravity**（Gemini） | ★★★★★（官方示範派出 25 個平行 Helium 子代理實測 WebGL2） | ★★★★（支援瀏覽器驗證與低價高併發實測） | ★★★★☆（Neon 規劃測試方向＋Helium 高速低價執行） | ★★★★★（找 Bug 回傳 Neon 修復並重跑瀏覽器驗證的完整閉環） | Helium 降到 low／minimal 時幻覺率飆升，易誤報非真實問題 |
| **2. SpaceXSI Grok Build**（原 Cursor） | ★★★★☆（支援數百個平行子代理拆跑測試任務） | ★★★★★（2026/12/17 新增 Mac VM 與 Android 模擬器＋本機／雲端 Computer Use） | ★★★★（可結合 Agents SDK 自訂審查與測試分派流程） | ★★★★☆（內建截圖 UI 驗證與自動產出總結報告） | 偏向執行端與環境，測試策略的嚴謹度取決於選用模型 |
| **3. OpenAI Codex** | ★★★★（可平行派送多組非同步與排程回歸檢查） | ★★★★★（macOS／Windows Computer Use＋Astra 原生動態與音訊感知） | ★★★★（穩定撰寫與維護 E2E／自動化腳本） | ★★★★（支援長程持續執行直到測試通過） | 官方桌面 App 缺 Linux 版，GUI 操作覆蓋偏向 macOS／Windows |
| **4. Cognition Devin**（含 Devin Desktop） | ★★★★☆（單人最高 150 個並行雲端 VM 會話批次跑驗證） | ★★★★（每項任務配獨立 Linux／Windows／macOS VM 與瀏覽器） | ★★★★★（擅長測試覆蓋率補強、相依升級回歸與批次修復） | ★★★★（可由 Devin Review 串回 PR 檢視結果） | 偶爾仍會誤判程式碼庫預期行為，關鍵斷言（Assertion）須人工確認 |
| **5. GitHub Copilot** | ★★★☆（依 PR／Issue 觸發沙盒自動化） | ★★★☆（雲端工作階段支援電腦操作，但較少強調行動模擬器） | ★★★★（隔離沙盒自動跑測試與 linter 再推 PR） | ★★★★☆（與 GitHub Actions／CI 回歸門檻結合最無縫） | 高度集中在 CI／PR 自動化，探索式 UI 與跨行動裝置驗證較弱 |
| **6. Anthropic Claude Code** | ★★★★（背景子 Agent 可協助排查測試失敗根因） | ★★★（強在程式化測試工具，缺少內建 Mac／Android 雲端模擬器亮點） | ★★★★★（單元／整合測試邏輯與極端邊界案例設計最強） | ★★★★（除錯並驗證修復非常可靠，但視覺截圖回歸非主場） | 無內建視覺化跨平台模擬器集群，重度視覺 QA 需外掛工具 |


#### 依 QA 實際工作場景怎麼選？

- 場景一：低成本、大併發做 Web 探索式測試與「抓錯→修復→重測」閉環 → 首選 Google Antigravity（Gemini）
Gemini Helium（2026/12/18 發表）以 $1.50／$7.50 的低廉 API 單價兼顧速度，官方示範一次派出 25 個平行 Helium 子代理實測 WebGL2 找出 Bug，再回傳 Neon 修復並自動重跑瀏覽器驗證，最適合大面積掃描介面異常。

- 場景二：App／跨裝置 UI 回歸、截圖比對與報告產出 → 首選 SpaceXSI Grok Build
針對需要驗證桌面與行動端的團隊，Grok Build 於 2026/12/17 新增 Mac VM 與 Android 模擬器，支援本機與雲端 VM 的 Computer Use，測完直接截圖驗證並輸出總結報告，省去大量人工架模擬器的成本。

- 場景三：桌面 GUI 操作、音訊／動態互動測試與排程回歸 → 搭 OpenAI Codex
OpenAI Codex 在 macOS／Windows 支援 Computer Use，搭配 GPT-6.3 Astra 原生動態與音訊感知，能直接測試「畫面動畫順不順、提示音對不對、按鈕點了有沒有變化」這類傳統自動化腳本很難寫的案例。


總結：大併發低成本掃雷首選 Google Antigravity；跨 Mac／Android 模擬器與截圖報告首選 Grok Build；桌面 GUI／音訊動態驗證搭 OpenAI Codex；批次補單元測試覆蓋率則搭 Devin 與 Claude Code。

---

### 架構師（軟體／系統架構師）能力橫向比較

架構師（軟體／系統架構師）——核心任務是定義長期可演進的系統邊界與技術選型、主導大規模重構與遺留系統遷移、控管跨團隊規範，並在規劃階段壓低關鍵決策誤判。

| 排名／產品 | 跨模組重構／系統邊界 | 遺留系統遷移／盤點 | 長程規劃／幻覺控制 | 規範治理／架構審查 | 主要短板（對架構師） |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Anthropic Claude Code** | ★★★★★（Opus 5.6 強化空間推理與工具鏈，Fable 5.2 Max 頂級推理） | ★★★★☆（深讀大專案與跨檔案重構品質公認天花板） | ★★★★（推理穩健度高，但 Opus 5.5 基準幻覺率高於 Neon／Carbon） | ★★★★★（細粒度權限／沙盒／Hooks／組織政策） | 單一廠商模型綁定；重度架構探索與驗證成本較高 |
| **2. Google Antigravity**（Gemini） | ★★★★☆（Orchestrator 讓規劃型與執行型模型分工清晰） | ★★★★★（官方明確鎖定企業架構策略與遺留系統遷移） | ★★★★★（Neon xhigh 幻覺率 14%、Carbon high 11%，遠低競品） | ★★★★☆（企業第三方模型預設關閉，治理可控） | 開發者工具生態成熟度與終端重構口碑尚在追趕 Claude Code |
| **3. Cognition Devin**（含 Devin Desktop） | ★★★★（適合把設計好的遷移拆分給多台獨立 VM 執行） | ★★★★★（DeepWiki 脈絡化＋最高 150 個並行沙盒推進遷移） | ★★★★（會話前互動規劃，適合 3 小時內可收斂的子任務） | ★★★☆（適合落地執行，但偶有誤判現況須人工審查） | 架構層面的抽象推演與前沿推理不及 Claude Opus 5.6／Fable |
| **4. OpenAI Codex** | ★★★★☆（GPT-6.3 Astra 擅長多檔工程與 24 小時長任務） | ★★★★（可連續執行大型重構與相依調整） | ★★★☆（Astra 幻覺率達 64%，關鍵架構事實必須嚴格查核） | ★★★★（可搭配持久目標模式反覆驗證收斂） | 寫架構選型與技術債評估時，易因過度推論而產生偏差 |
| **5. GitHub Copilot** | ★★★★（透過多模型與呼叫 Claude Code／Codex 補強上限） | ★★★☆（以 repo 與 PR 變更單位推進為主） | ★★★☆（依 Copilot Fusion 路由與外部代理決定） | ★★★★★（企業級 org／Enterprise Cloud 治理與權限體系完整） | 本體偏開發與 PR 執行層，較缺乏獨立的架構策略規劃工作流 |
| **6. SpaceXSI Grok Build**（原 Cursor） | ★★★★（多子代理高速拆解大型實作與跨會話記憶） | ★★★★（可同時對多服務平行重構與測試） | ★★★☆（偏重快速交付與環境驗證，非正式架構評審主場） | ★★★☆（支援 Grok Origin 託管與自建審查機器人） | 焦點在工程執行速度，較缺乏企業級架構策略與政策治理定位 |


#### 依架構師實際工作場景怎麼選？

- 場景一：核心系統邊界重構、模組解耦與深度技術審查 → 首選 Anthropic Claude Code
架構師最怕改 A 壞 B、或提出理論漂亮但落地崩盤的重構案。Claude Opus 5.6（2026/12/22 發布）強化了空間推理、自主檢查與多步驟工具鏈，搭配 Hooks 與細粒度組織政策，是目前做大規模跨模組重構與架構 Code Review 最可靠的夥伴。

- 場景二：企業架構策略、遺留系統遷移與防幻覺技術選型 → 首選 Google Antigravity（Gemini）
Antigravity 在官方定位直接瞄準企業架構策略與遺留系統遷移。關鍵優勢是 Orchestrator 架構：讓低幻覺的規劃型模型（Gemini 4 Neon xhigh 14%、Carbon high 11%，遠低於 Opus 5.5 的 50% 與 Astra 的 64%）主導方案與查核，再指揮低價高速的 Helium 執行，兼顧決策正確率與遷移成本。

- 場景三：藍圖拍板後，大規模平行推進既有系統升級 → 搭 Cognition Devin 或 GitHub Copilot
一旦遷移規範與邊界已經定案，把 10～50 個獨立服務或相依升級拆成規格明確的子任務，交給 Devin 的並行雲端 VM（最高 150 個）批次消化最省人力；若企業本身高度綁定 GitHub Enterprise Cloud，則適合透過 GitHub Copilot 統一權限、治理與多代理呼叫。


總結：深度重構與架構審查首選 Anthropic Claude Code；企業架構策略與低幻覺遷移規劃首選 Google Antigravity；藍圖完成後的批次遷移執行搭 Devin。

---

### DevOps（開發維運工程師）能力橫向比較

DevOps（開發維運工程師）——核心任務是打通 CI/CD 與 PR 自動化管線、管理部署與遠端常駐任務、維持隔離可重現的執行環境，並控管自動化流程的權限與成本。

| 排名／產品 | CI/CD／PR 自動化整合 | 部署託管／遠端常駐維運 | 環境隔離／批次遷移 | 權限治理／成本控管 | 主要短板（對 DevOps） |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. GitHub Copilot** | ★★★★★（Issue／PR／GitHub Actions 原生連動，沙盒跑測試與 linter） | ★★★★（雲端執行工作階段與 PR 自動化閉環完整） | ★★★★（隔離沙盒執行，並整合 Enterprise Cloud） | ★★★★★（Copilot Fusion 依成本與複雜度選 Fast／Standard／High／Max） | 高度綁定 GitHub 生態，非 GitHub 版控團隊優勢大幅縮水 |
| **2. SpaceXSI Grok Build**（原 Cursor） | ★★★★☆（Agents SDK 可自建分派與 PR 審查機器人） | ★★★★★（內建 Apps 一鍵部署、筆電闔上仍運作的 SSH Agent、Grok Origin 託管） | ★★★★☆（本機／雲端 VM＋Mac VM／Android 模擬器） | ★★★☆（Plus $8 僅自家模型，第三方須 Premium $30 起並另儲預付） | 偏向一體化自家平台（Grok Origin／Apps），與既有企業雲管線銜接仍需整合 |
| **3. Cognition Devin**（含 Devin Desktop） | ★★★★（串接 Slack／Teams／Linear／Jira 與 Devin Review） | ★★★★（雲端常駐自主任務，無須佔用本機算力） | ★★★★★（每任務配獨立 Linux／Windows／macOS VM，專攻相依升級與環境重現） | ★★★★（Teams 固定月費 $80／月最多 100 人＋共用額度） | 偶爾仍會誤判既有專案環境狀態，生產變更須強制人工核准 |
| **4. OpenAI Codex** | ★★★★（支援 CLI 與雲端非同步委派自動化 PR 任務） | ★★★★（支援最長 24 小時持續執行模式處理長程腳本） | ★★★★（支援 Linux CLI 與雲端環境執行） | ★★★★（日常維運腳本可用低價 Sol，重任務切 Astra medium） | 官方桌面 App 暫無 Linux 版（純 Linux 工作站僅能走 CLI） |
| **5. Anthropic Claude Code** | ★★★★（擅長編寫與除錯複雜 CI/CD、IaC 與部署腳本） | ★★★☆（終端與背景任務可靠，但非內建部署託管平台） | ★★★★（支援沙盒與跨環境執行除錯） | ★★★★☆（具備細粒度權限／沙盒／Hooks／組織政策） | 缺少像 GitHub Actions 原生連動或 Grok Build Apps／SSH Agent 的託管整合 |
| **6. Google Antigravity**（Gemini） | ★★★☆（具備 CLI／SDK，可接軌自動化腳本與管線） | ★★★☆（偏向開發與測試代理編排，無原生一鍵部署託管亮點） | ★★★★（多代理可跨介面驗證環境，與 GCP 生態親和度高） | ★★★★☆（Helium 單價低廉 $1.50／$7.50，適合高頻自動化任務） | 較缺少開箱即用的 CI／PR 機器人與託管部署工具鏈 |


#### 依 DevOps 實際工作場景怎麼選？

- 場景一：企業已全面採用 GitHub，要打通 Issue→PR→Actions 全自動管線 → 首選 GitHub Copilot
Copilot 與 GitHub Issues、PR 及 Actions 是原生一體的，雲端 Agent 會在隔離沙盒自動跑完測試與 linter 再開 PR。搭配 Copilot Fusion（Fast／Standard／High／Max）依任務難度自動路由，能避免用最貴模型去跑簡單的 YAML 或相依更新。

- 場景二：小團隊或獨立開發者要「一鍵部署、合上筆電繼續跑、自建 PR 機器人」 → 首選 SpaceXSI Grok Build
Grok Build 把原本分散的維運痛點直接包進產品：Apps 可一鍵部署並產生分享網址、SSH Agent 讓筆電闔上仍持續在遠端執行、Grok Origin 提供代理優先的程式碼託管，還能用 Agents SDK 自建分派與 PR 審查機器人。

- 場景三：跨 OS 的相依升級、環境遷移與 24 小時長程自動化任務 → 搭 Devin 或 OpenAI Codex
需要獨立的 Linux／Windows／macOS 乾淨 VM 來驗證批次升級與環境可重現性時，Devin 的環境隔離度最完整；若偏向 CLI 自動化與長時間持續跑腳本修復，Codex 的 Persistent 模式（最長 24 小時）搭配低價模型檔位也非常合適。


總結：GitHub 生態系首選 GitHub Copilot；想一條龍包辦部署、SSH 常駐與機器人首選 Grok Build；跨 OS 乾淨沙盒遷移搭 Devin；Linux 終端長程維運搭 Codex 或 Claude Code。

---

### 資安（資安工程師）能力橫向比較

資安（資安工程師）——核心任務是主動挖掘漏洞與執行紅隊測試、整合靜態掃描（SAST）與修補閉環、控管測試過程中的機密憑證與沙盒權限，並壓低弱點誤報率。

| 排名／產品 | 主動漏洞掃描／紅隊測試 | 靜態分析／修補流程整合 | 機密管理／權限與沙盒 | 深度弱點分析／誤報控制 | 主要短板（對資安） |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Cognition Devin**（含 Devin Desktop） | ★★★★★（產品線內建 Security Scan 與紅隊測試、獨立觸發器） | ★★★★（可直接在獨立沙盒驗證漏洞重現與修補） | ★★★★★（目標範圍設定、Session Secret 參照取代明文憑證、防火牆／阻擋警告） | ★★★★（能結合實際執行驗證，但複雜誤判仍須人工覆核） | 紅隊掃描必須嚴格設定目標範圍，且偏重應用層與工程整合 |
| **2. GitHub Copilot** | ★★★★（以既有 repo 掃描為主，非獨立滲透紅隊平台） | ★★★★★（GitHub Advanced Security＋AI Scan 補強 CodeQL 跨語言與框架偵測） | ★★★★☆（企業治理完整，直接串接既有安全告警權限） | ★★★★☆（結合 CodeQL 確定性規則＋AI 修復閉環） | 高度綁定 GitHub 倉庫；AI Scan for repositories 仍處公開預覽 |
| **3. Anthropic Claude Code** | ★★★★☆（Cyber Verification Program 中 Opus 5.6 弱點挖掘達甚至超越 Mythos 5.2） | ★★★★☆（內建 /security-review 指令，適合 PR 前深度審查） | ★★★★★（細粒度權限／沙盒／Hooks／組織政策控管嚴格） | ★★★★★（跨模組邏輯漏洞、權限越界與資料流追蹤最強） | 一般消費方案對部分資安／密碼學研究仍有使用限制 |
| **4. Google Antigravity**（Gemini） | ★★★☆（非專攻滲透與紅隊，但可派平行子代理驗證風險情境） | ★★★☆（偏向開發審查與企業架構合規盤點） | ★★★★（企業第三方模型預設關閉，有助資料治理控管） | ★★★★☆（Neon／Carbon 低幻覺率有助減少憑空捏造的假風險） | 缺乏像 Devin 紅隊工具或 Copilot CodeQL 一樣專精的資安產品線 |
| **5. OpenAI Codex** | ★★★☆（可透過 Astra 輔助稽核，但無內建紅隊範圍治理框架） | ★★★★（適合把確認過的漏洞交由持久模式批次修復驗證） | ★★★☆（具備隔離任務執行，企業資安掃描產品化較少） | ★★★☆（Astra 幻覺率達 64%，弱點初篩容易混入假警報） | 若直接拿來寫稽核報告，必須人工逐條重現驗證避免誤報 |
| **6. SpaceXSI Grok Build**（原 Cursor） | ★★★（缺少開箱即用的 AppSec／紅隊掃描模組） | ★★★☆（可藉 Agents SDK 自建 PR 資安審查機器人） | ★★★★（具備隔離雲端 VM 與模擬器測試環境） | ★★★☆（深度弱點分析高度仰賴所切換的第三方模型） | 產品定位重心在開發速度與 UI／部署測試，非資安治理主場 |


#### 依資安實際工作場景怎麼選？

- 場景一：主動紅隊測試、動態範圍掃描與憑證安全管理 → 首選 Cognition Devin
Devin 是 6 家中唯一直接把 Security Scan 與紅隊測試（Red Teaming）做成原生工作流的平台：內建目標範圍設定、以 Session Secret 參照取代明文憑證、目標防火牆／機器人阻擋警告，以及獨立的資安掃描觸發器，實戰防呆做得最完整。

- 場景二：既有開發流程的 SAST 強化、跨框架弱點偵測與批次修補 → 首選 GitHub Copilot
如果你的痛點是「舊掃描規則漏太多、修補排隊修不完」，GitHub Advanced Security 搭配公開預覽中的 AI Scan for repositories，能直接補強 CodeQL 在跨語言與框架上的偵測缺口，並無縫把安全告警導進 AI 修復流程。

- 場景三：PR 合併前深挖商業邏輯漏洞與複雜權限越界 → 首選 Anthropic Claude Code
傳統掃描器抓不到「改了參數就能越權領別人優惠券」這類邏輯漏洞。利用 Claude Code 內建的 /security-review 搭配細粒度權限與沙盒，再加上 Opus 5.6 經 Cyber Verification Program 驗證的弱點挖掘能力（一般方案對部分研究仍有限制），最適合補齊深層邏輯稽核。


總結：主動紅隊與掃描治理首選 Cognition Devin；CodeQL／CI 靜態掃描與修補閉環首選 GitHub Copilot；深層邏輯漏洞與 PR 審查再搭 Anthropic Claude Code。


## 綜合軟體開發角色能力比較

### 6 間 Coding Agent 各自限選 3 個角色（總計 18 格）

| 公司／產品 | 必選 3 個角色（上限 3） | 核心入選理由 | 因上限割愛的候補 |
| :--- | :--- | :--- | :--- |
| **Google Antigravity**（Gemini） | **PM、RA、架構師** | 官方鎖定 PM／TPM 與遺留系統遷移，搭配低幻覺規劃與商務簡報優勢 | QA（`/swarm` 平行子代理極強，讓位給 Grok Build 與 Codex） |
| **Anthropic Claude Code** | **架構師、SD、PG** | 跨模組重構、複雜實作與後端介面／狀態機設計品質居頂尖梯隊 | 資安（`/security-review` 很強，讓位給 Devin 與 Copilot） |
| **OpenAI Codex** | **SD、PM、QA** | 前端 UI 原型視覺偏好度高、多模態互動順，並具 macOS／Windows GUI 操作測試 | PG（長程執行很強，讓位給 Claude Code 與 Grok Build） |
| **SpaceXSI Grok Build**（原 Cursor） | **PG、QA、DevOps** | Agents Window 提速 3 倍＋多層子代理、Mac VM／Android 模擬器、Apps 一鍵部署 | SD（前端迭代快，讓位給 Codex 與 Claude Code） |
| **Cognition Devin**（含 Devin Desktop） | **SA、資安、RA** | DeepWiki＋工單串接最適合舊系統分析與寫 CR，產品線原生內建程式碼掃描與紅隊 | PG（並行雲端會話多，讓位給 Claude Code 與 Grok Build） |
| **GitHub Copilot** | **DevOps、資安、SA** | Actions／PR 原生閉環、CodeQL＋AI Scan 補強偵測，且支援在 Teams／Issue 指派分析 | PG（多 IDE 覆蓋與低門檻優勢，讓位給 Claude Code 與 Grok Build） |

### 9 大工作角色各自限選 2 間 Agent（總計 18 格）

| 工作角色 | 首選 2 間 Agent（上限 2） | 雙選分工與互補邏輯 | 因上限割愛的候補 |
| :--- | :--- | :--- | :--- |
| **PM（產品經理）** | **Google Antigravity、OpenAI Codex** | Antigravity 主導低幻覺規劃與商務簡報；Codex 快速做出可點擊 MVP 驗證想法 | Cognition Devin |
| **RA（需求分析師）** | **Google Antigravity、Cognition Devin** | Antigravity 從零寫 PRD 與抓假規則；Devin 接工單讀舊系統撰寫變更需求（CR） | Anthropic Claude Code |
| **SA（系統分析師）** | **Cognition Devin、GitHub Copilot** | Devin 透過 DeepWiki 與 Slack／Jira／Teams 盤點老系統；Copilot 在 GitHub Issue 與 Teams 內直接銜接分析與脈絡 | Google Antigravity |
| **SD（系統設計師）** | **OpenAI Codex、Anthropic Claude Code** | Codex 主攻前端視覺與互動原型；Claude Code 把關後端模組、API 契約與狀態機 | Google Antigravity |
| **PG（程式設計師）** | **Anthropic Claude Code、SpaceXSI Grok Build** | Claude Code 攻堅疑難重構與高品質實作；Grok Build 主打 IDE 多代理高速日常開發 | OpenAI Codex、GitHub Copilot |
| **QA（品質保證／測試工程師）** | **SpaceXSI Grok Build、OpenAI Codex** | Grok Build 涵蓋 Mac VM 與 Android 模擬器截圖驗證；Codex 負責桌面 GUI 與動態／音訊操作測試 | Google Antigravity |
| **架構師（軟體／系統架構師）** | **Anthropic Claude Code、Google Antigravity** | Claude Code 處理深度邊界重構與技術審查；Antigravity 以 Orchestrator 規劃遺留系統遷移並壓低幻覺 | Cognition Devin |
| **DevOps（開發維運工程師）** | **GitHub Copilot、SpaceXSI Grok Build** | Copilot 打通 GitHub Actions／PR 自動化與 Fusion 控費；Grok Build 包辦 Apps 一鍵部署與 SSH 常駐 | Cognition Devin |
| **資安（資安工程師）** | **Cognition Devin、GitHub Copilot** | Devin 專攻主動掃描、紅隊與憑證隔離；Copilot 以 CodeQL＋AI Scan 補強靜態偵測與修補閉環 | Anthropic Claude Code |







