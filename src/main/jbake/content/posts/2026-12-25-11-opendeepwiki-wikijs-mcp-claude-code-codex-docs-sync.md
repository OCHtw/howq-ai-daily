title=自架 OpenDeepWiki / Wiki.js 連動 Claude Code 與 Codex
date=2026-12-25
dateModified=2026-12-25
type=post
status=published
category=隨筆
cover=
tags=軟體工具,產品策略
summary=**核心原則**：寫入靠 Webhook／排程增量同步；讀取靠 MCP 延遲載入＋工具修剪；`AGENTS.md` 只放索引路由，絕不塞全文。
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

**核心原則**：寫入靠 Webhook／排程增量同步；讀取靠 MCP 延遲載入＋工具修剪；`AGENTS.md` 只放索引路由，絕不塞全文。

### 1. GitHub → Wiki 自動更新

- **OpenDeepWiki（鎖定 `v2.0.7+`，修補 `CVE-2026-158247`）**
  - 內建排程增量更新（LibGit2Sharp）；要 `push main` 即時觸發，在 GitHub Actions 帶認證／Cloudflare Access Token 呼叫增量更新端點（路徑以 `/v1/scalar` 為準）。
  - 部署後確認未帶 Token 呼叫 API 會回傳 `401`／`403`。
- **Wiki.js 2.5.x（鎖定 `2.5.315`，修補 `CVE-2026-120697`）**
  - 後台 `Administration` → `Storage` → `Git`：綁定**獨立專用 Repo**（不支援子目錄／submodule），設 `Bi-directional`、每 `5` 分鐘輪詢；想即時更新可於 PR 合併後呼叫 GraphQL API（需 API Key）。
  - 仍建議掛在內網或 Cloudflare Access 後方，勿單靠 tag 隔離機密頁。

### 2. 架設唯讀 MCP 端點（兩家共用）

- **OpenDeepWiki（原生）**：`MCP_ENABLED=true`，URL 直接限定單一 repo：`http://127.0.0.1:8080/api/mcp/{owner}/{repo}`（公網反代務必加 Google OAuth、Cloudflare Access 或 Tailscale）。
- **Wiki.js 2.5.x（加掛 `jaalbin24/wikijs-mcp`）**：必開 `WIKIJS_READ_ONLY=true` 防誤改與外洩 Key，可驗證 `Cf-Access-Jwt-Assertion`。

**Claude Code CLI**：
```bash
claude mcp add --transport http project-wiki [https://wiki.your-internal.example/api/mcp/your-org/your-repo](https://wiki.your-internal.example/api/mcp/your-org/your-repo)
claude mcp add --transport http docs-wiki [https://wiki-mcp.your-internal.example/mcp](https://wiki-mcp.your-internal.example/mcp)
```
（驗證：`claude mcp list`、`/mcp`、`/context`）

**OpenAI Codex**（`.codex/config.toml` 或 `~/.codex/config.toml`，專案需設為 Trusted）：
```toml
[mcp_servers.project_wiki]
url = "[https://wiki.your-internal.example/api/mcp/your-org/your-repo](https://wiki.your-internal.example/api/mcp/your-org/your-repo)"
bearer_token_env_var = "WIKI_MCP_TOKEN"
tool_timeout_sec = 60
startup_timeout_sec = 30

[mcp_servers.docs_wiki]
url = "[https://wiki-mcp.your-internal.example/mcp](https://wiki-mcp.your-internal.example/mcp)"
bearer_token_env_var = "WIKIJS_MCP_TOKEN"
disabled_tools = ["wiki_upload_asset", "wiki_create_asset_folder", "wiki_rename_asset", "wiki_delete_asset"]
```
（先執行 `/mcp verbose` 確認實際工具名稱，也可用 `enabled_tools` 做白名單）

### 3. 四招防燒光 Context

| 層級 | 關鍵設定 | 效果 |
| :--- | :--- | :--- |
| **延遲載入（Tool Search）** | Claude Code：`ENABLE_TOOL_SEARCH=auto`（預設超 10% 啟用）或 `enable_tool_search: true`；Codex `0.143.0+` 預設啟用 `tool_search` | 只載入索引，最高省約 95% 初始工具 Token |
| **工具修剪** | Wiki.js 開 `WIKIJS_READ_ONLY=true`＋停用寫入工具；OpenDeepWiki URL 鎖定單一 `{owner}/{repo}` | 降低搜尋雜訊與誤叫重試 |
| **Subagent 隔離長文** | 多頁架構查詢交由唯讀子任務執行，只回傳 15 行摘要＋檔案路徑 | 避免長 Markdown 留存主對話重複計費 |
| **分層索引** | `AGENTS.md` 控制在 30～60 行，模組對照另放 `docs/architecture/INDEX.md` | 按需精準查詢，不盲掃整庫 |

### 4. 共用 `AGENTS.md` 範本

Claude Code `v2.1.277+` 在無 `CLAUDE.md` 時會直接讀取 `AGENTS.md`（若需保留 `CLAUDE.md`，第一行寫 `@AGENTS.md` 即可共用）。

```markdown
# AGENTS.md

## 專案與技術棧
- （語言、框架、模組結構、build/test 指令）

## 架構文件查詢路由（省 Context）
- 未涉及該模組時，禁止批次讀取 Wiki 或整份規格書。
- `project_wiki`（OpenDeepWiki）：查既有呼叫鏈、模組邊界、資料表關係（先看目錄，限目標模組）。
- `docs_wiki`（Wiki.js，唯讀）：查業務規則、PRD/SRS、ADR、權限規範。
- 查詢原則：
  1. 一次只查當前關鍵字或章節；過長先摘要並附出處路徑。
  2. 程式碼與 Wiki 衝突時，**以程式碼庫為準**，回覆時列出需回補的文件路徑。
  3. 長文優先派唯讀子任務彙整摘要後再改碼。

## 驗證
- 修改完成後必跑本專案 lint / test。
```

### 5. 常見踩雷速查

- **Codex 讀不到 MCP**：確認專案已設為 Trusted，且終端機已 `export` 對應 `bearer_token_env_var`。
- **OpenDeepWiki SSE 斷線**：反代（Nginx／Cloudflare）需設 `proxy_buffering off` 並拉長 read timeout。
- **Wiki.js 私有 Repo 同步失敗**：Deploy Key 勿設 passphrase、勾選 `Allow write access`，並確認私鑰目錄權限屬 `node`。


