title=開源AI程式開發工具OpenCode捨棄Electron，改採Rust原生介面框架
date=2026-12-26
dateModified=2026-12-26
source_date=2026-12-21
type=news
status=published
category=系統開發
tags=工具軟體,Tip
source_name=iThome
source_url=https://www.ithome.com.tw/news/181482
image=https://www.ithome.com.tw/sites/default/files/field/image/opencode-rust-rune-1440x630-v2.png
summary=開源AI程式開發工具OpenCode 2.6捨棄Electron，改用Rust原生介面框架Rune，桌面版安裝檔最多縮小40%，系統記憶體用量最低僅40 MB
tldr1=
tldr2=
tldr3=
faq1Question=
faq1Answer=
faq2Question=
faq2Answer=
faq3Question=
faq3Answer=
preview=開源AI程式開發工具OpenCode 2.6捨棄Electron，改用Rust原生介面框架Rune，桌面版安裝檔最多縮小40%，系統記憶體用量最低僅40 MB
~~~~~~

## OpenCode vs Claude Code vs Codex 比較表

| 比較維度 | OpenCode | Claude Code | OpenAI Codex |
| :--- | :--- | :--- | :--- |
| **授權與定位** | MIT 開源、模型無關的本地執行框架 | Anthropic 官方代理，重企業治理 | OpenAI 代理體系（CLI 開源、雲端與 IDE 共用額度） |
| **核心架構** | **Client-Server 分離**（TUI / HTTP Server 分離、支援無頭模式） | **Harness + 生命週期事件環**（Subagent 隔離） | **Responses API 驅動環**（SSE 串流、支援本機與 Cloud） |
| **模型支援** | 高度中立（200+ 供應商、Ollama 本機、BYOK） | 以 Claude 為主 | 以 OpenAI 為主（重前綴快取穩定性） |
| **權限控制** | **順序式 Permission Ruleset** + `build` / `plan` 模式 | **分層權限 + auto mode + 企業 Managed Settings** | **`sandbox_mode`**（禁網/限路徑）+ **`approval_policy`** |
| **隔離與回滾** | 依賴本機權限與 Git 快照（`/undo`、`/redo`、`/share`） | Session 檢查點、Subagent 隔離、Hook 白名單 | **預設沙盒化指令執行**（`workspace-write`）+ 遠端 Cloud |
| **規則檔** | `AGENTS.md`、`SKILL.md`、自訂 Agent | `CLAUDE.md`、`.claude/rules/`、Skills | `AGENTS.md` / `AGENTS.override.md`、`config.toml` |
| **自動化與 Hook** | 插件事件掛載與工具委派（`task`） | **細粒度 Lifecycle Hooks**（`PreToolUse`、`PostToolUse` 等） | Skills / Plugins + MCP |
| **編輯與工具鏈** | 原生 LSP 回饋、**9 層容錯 `edit`**、`apply_patch` | 內建檔案/指令工具、MCP、驗證迴圈 | 沙盒 Shell、Patch 編輯、`/diff` 與 `/review` |

### 選型重點
- **多模型 / 本機需求** → 選 **OpenCode**
- **組織級治理 / 細粒度 Hook** → 選 **Claude Code**
- **OS 層沙盒隔離 / 雲端雙軌** → 選 **Codex**


## AGENTS.md 與 CLAUDE.md 共存規範

核心原則：**單一事實來源（SSOT）＋ 輕量入口**，避免雙寫衝突與上下文膨脹。

### 目錄分工
- `AGENTS.md`（主規範）：建置/測試指令、模組邊界、編碼與安全底線（建議 150–250 行內）。
- `CLAUDE.md`（薄入口）：僅寫 `@AGENTS.md` 引用與 Claude 專屬覆蓋（控制在 30–80 行內）。
- `.claude/rules/*.md`：依路徑/語境按需載入的 Claude 規則。
- 子目錄 `AGENTS.md`：僅在有獨立建置或嚴格約束的子模組放局部覆蓋。

```text
repo/
├── AGENTS.md                 # 跨代理 SSOT
├── CLAUDE.md                 # 薄入口（@AGENTS.md + 專屬補充）
├── .claude/rules/            # 條件載入規則
└── services/billing/
    └── AGENTS.md             # 局部覆蓋（按需）


