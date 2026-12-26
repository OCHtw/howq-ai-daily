title=開發端 AI 自動化與開源品質管線架構
date=2026-12-25
dateModified=2026-12-25
type=post
status=published
category=隨筆
cover=
tags=軟體工具,產品策略
summary=**核心設計哲學**：以 **Claude Max＋ChatGPT Pro 100** 作為雙池自動化主力、**Gemini Pro** 專責上游手動低幻覺規劃、**Headroom** 僅在排查系統錯誤／巨量 Log 時手動觸發壓縮；所有規範與掃描全交給**確定性開源工具**當硬護欄，並將**主機與執行期資安防禦**徹底抽離另案管理。
tldr1=
tldr2=
tldr3=
faq1Question=
faq1Answer=
faq2Question=
faq2Answer=
faq3Question=
faq3Answer=
~~~~~~

> 這樣搞起來不知會不會太複雜，先試看看！！

**核心設計哲學**：以 **Claude Max＋ChatGPT Pro 100** 作為雙池自動化主力、**Gemini Pro** 專責上游手動低幻覺規劃、**Headroom** 僅在排查系統錯誤／巨量 Log 時手動觸發壓縮；所有規範與掃描全交給**確定性開源工具**當硬護欄，並將**主機與執行期資安防禦**徹底抽離另案管理。

### 1. 架構總覽與常駐月費（USD／TWD）

| 層級 | 定案工具／方案 | 月費（USD） | 台灣參考月費（TWD） | 職責邊界與重點 |
| :--- | :--- | :--- | :--- | :--- |
| **開發主力（自動）** | Claude Max ＋ ChatGPT Pro 100 | $200.00 | NT$6,500（NT$3,200＋NT$3,300） | 雙獨立額度池互審、共用 `@AGENTS.md` |
| **上游規劃（手動）** | Google AI Pro | $19.99 | NT$650 | 低幻覺 PM／RA 查核、架構策略、簡報（Neon／Carbon） |
| **除錯濾網（手動）** | Headroom | 依實際版本／授權 | 另計 | 僅在排查系統執行錯誤／巨量 Log 時手動觸發 |
| **Wiki／CI/CD（開源）** | Wiki.js `2.5.315`（± OpenDeepWiki `v2.0.7+`）＋ Actions 自架 Runner／Woodpecker CI | $0 | $0 | 知識庫同步與確定性 CI 閘門（鎖內網／Zero Trust） |
| **源碼掃描 5 件套（開源）** | SpotBugs + Find Security Bugs／Opengrep／OSV-Scanner／Gitleaks | $0 | $0 | Java Bytecode SAST、多語言＋跨檔 SAST、SCA、Secrets |
| **開發規範 Lint（開源）** | Checkstyle／PMD（含 CPD）／ArchUnit（± Spring Modulith）／Opengrep 自訂規則 | $0 | $0 | 硬性鎖死寫碼風格、禁用語法與模組邊界 |
| **常駐 AI 合計（不含 Headroom）** | — | **$219.99／月** | **NT$7,150／月** | App 雲端模擬器當月另開 Grok Build Premium ＋$30 |

> **邊界原則**：本架構管線終點為「通過全部規範、掃描與架構測試的可信建置產物（`.jar`／映像）」；主機端檔案完整性監控（FIM）、WAF、入侵偵測與執行期防護工具另外獨立規劃，不耦合進 CI 開發管線。

---

### 2. 手動使用 Headroom 排除系統執行錯誤 SOP

採**手動觸發**而非全域常駐代理，避免破壞 Prompt Caching 或壓壞核心程式碼。

- **適用情境（髒、長、重複的執行期資料）**：
    - Spring Boot 啟動失敗／OOM／Deadlock 的數千行 Stack Trace
    - Docker／Nginx 錯誤日誌
    - 批次排程（ETL）異常報表、大型 SQL／JSON 樣本
  
- **禁止過 Headroom 的內容**：
   - 正在重構的 `.java` 原始碼、`AGENTS.md`、Lint 設定檔
   - OSV-Scanner／SpotBugs／Opengrep 的結構化 SARIF／JSON 報告（應直接以程式擷取 `file:line:rule`）
  
- **進對話前快速確認 4 個錨點未遺失**：
    1. 例外類別名（Exception Class）
    2. 最內層自家套件（如 `com.howqpon...`）的檔案與行號
    3. 時間戳記與請求 ID
    4. 失敗前的關鍵 SQL／狀態碼
  
- **修復原則**：貼入精華 Log 後，要求 Claude Max 或 Codex Pro 100 先給「根因推論＋最小修改範圍」，確認無誤再改檔。

---

### 3. 開源 Wiki／CI/CD 與 5 件套源碼掃描分工

- **Wiki.js `2.5.315`**：修補 `CVE-2026-120697`，綁定獨立 GitHub Repo 雙向同步 PRD／SRS／ADR（加掛 `jaalbin24/wikijs-mcp` 並開 `WIKIJS_READ_ONLY=true`）。

- **OpenDeepWiki `v2.0.7+`**：修補 `CVE-2026-158247`，原生 MCP 路徑限定單一 `{owner}/{repo}`，與 Wiki.js 一律鎖在內網／Tailscale 或 Cloudflare Access 後方。

- **CI/CD**：優先採 **GitHub Actions＋自架 Runner**（勿掛在公開 Repo 接外部 PR）或 **Woodpecker CI**（Apache-2.0、輕量容器化）。

- **源碼掃描 5 件套**：
    - **Gitleaks `v8.30.1`**：Secrets 掃描（Org Repo 改用 CLI 二進位檔或容器執行，免 `GITLEAKS_LICENSE`）。
    - **OSV-Scanner `v2.5.1`**：SCA 相依套件與容器漏洞（Java 建議搭配解析後的完整鎖定檔或 CycloneDX SBOM）。
    - **SpotBugs `4.10.2` + Find Security Bugs `1.14.0`**：Java Bytecode SAST，必排在編譯之後，舊專案先建 Baseline 只擋新增 High。
    - **Opengrep `v2.0.0`／`2.1.0`**：多語言 SAST（補齊 Thymeleaf／HTML／JS／YAML／Dockerfile），加 `--enable-interfile` 啟用跨檔污點追蹤。
    - **雙主力邏輯補充層**：PR 前手動執行 Claude `/security-review`＋Codex `/codex:adversarial-review`，補抓越權與狀態機跳關等商業邏輯漏洞。

---

### 4. 大量 Lint 開發規範與分層 Hooks 防護

| 層次 | 工具 | 鎖死規範 |
| :--- | :--- | :--- |
| **風格與語法紅線** | Checkstyle `14.5.0` | 禁 `.*` 匯入、禁 `var`、禁 Java 25 module import、命名與長度上限 |
| **設計缺陷與重複碼** | PMD `7.30.0`（含 CPD） | 強制明確型別、禁 `java.util.Date`／空 `catch`、抓重複程式碼 |
| **架構邊界驗證** | ArchUnit `1.5.1` ± Spring Modulith | 鎖死分層依賴方向、禁跨模組存取內部套件 |
| **語意禁忌與防作弊** | Opengrep 自訂 YAML | 禁 `System.out.println`、明文密碼、`TODO` 佔位符與偷加壓制註解 |

- **三段式觸發節奏**：
    1. `PostToolUse`（寫檔瞬間）：僅掃單檔 Gitleaks／輕量排版，不跑整套編譯。
    2. `Stop` Hook（回合結束前）：只掃 `git diff` 變更檔的 Checkstyle／PMD／相關測試；Claude 須回傳 `exit 2` 才阻擋並回饋精簡 `file:line:rule`（設重試上限 2～3 輪，防空燒額度）。
    3. **CI 權威閘門（最終防線）**：全專案依序跑 `Gitleaks` → `OSV-Scanner` → 編譯測試 → `ArchUnit` → `SpotBugs + FSB` → `Opengrep`；分支保護以 CI 綠燈為準。

- **防 AI 偷改標準的硬護欄**：
    - `PreToolUse` Hook 將 `checkstyle.xml`、`pmd-ruleset.xml`、`.gitleaks.toml`、`opengrep/` 與 `.github/workflows/` 設為唯讀受保護路徑。
    - CI `git diff` 與 Opengrep 規則攔截 PR 新增的 `@SuppressWarnings`、`CHECKSTYLE:OFF`、`NOPMD`、`nosemgrep`／`opengrep:ignore`。

---

### 5. 全流程端對端閉環

1. **規劃與規格（手動）**：Google AI Pro（Neon／Carbon 高檔位）產出無歧義 PRD／AC → 寫入 Wiki.js `2.5.315` 與 Git 同步。
2. **開發與查架構（雙主力）**：透過精簡 `AGENTS.md`（約 30～60 行路由）＋唯讀 MCP（Tool Search 延遲載入）查詢；遇系統異常或巨量 Log 時，手動經 Headroom 濾噪再除錯。
3. **本機 Hooks 即時攔截**：只掃變更檔並鎖死 Lint 設定檔，避免破壞既有規範。
4. **CI 確定性閘門**：全專案通過 5 件套源碼掃描、Lint 與 ArchUnit 驗證。
5. **邏輯審查與移交**：PR 合併前手動執行 Claude `/security-review` 與 Codex `/codex:adversarial-review` → 產出可信建置產物 → 移交獨立的主機資安防禦管線部署與監控。

