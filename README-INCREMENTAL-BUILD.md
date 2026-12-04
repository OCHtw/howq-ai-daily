# howq-ai-daily — Incremental Build

## 安裝

1. 本包刻意將兩個程式檔放在可見目錄。將 `pages.yml` 複製到原專案 `.github/workflows/pages.yml`（覆蓋），將 `jbake_ci.py` 複製到 `.github/scripts/jbake_ci.py`（新增 scripts 目錄）。macOS Finder 按 `Command + Shift + .` 可顯示隱藏的 `.github` 目錄。不用覆蓋 `src`、`pom.xml` 或既有 `README.md`。
2. 以 GitHub Desktop Commit、Push 至 `master`。
3. 第一次 Actions 會顯示 `JBake plan: full`，建立 JBake 持久化資料庫與完整網站快取。
4. 新增一篇正常發布的新聞或日誌後再 Commit、Push。查看 Actions 的 `Build JBake site`，預期出現 `JBake plan: incremental` 及舊文章不再 Rendering 的紀錄。
5. 檢查文章、新聞清單、首頁、標籤、`search.json`、`sitemap.xml`、`llms.txt`。比較第二次與第一次的實際 Build 時間。
6. 若需強制完整重建，在 Actions 選 `Deploy JBake site to GitHub Pages` → `Run workflow`，保留 `full_build` 勾選後執行。

## 運作方式

- Maven 原本的 `cache: maven` 保留；新增獨立 Actions cache 保存 `target/website`、`target/jbake-ci-state`。
- 在 `target/jbake-ci-source` 建立 CI 專用來源副本，僅副本設定 `db.store=plocal`、`db.path=cache`；不修改本機 JBake 設定，不需要 Git 追蹤資料庫或 HTML。
- 以目前完整來源檔案的 SHA-256 和還原快取的 manifest 比對，不依賴 `HEAD~1` 或 `git diff`，即使前一個 workflow 未執行也可判斷。
- 正常發布的文章新增、正文及一般顯示欄位修改、靜態資源新增修改：增量建置。文章標籤、日期、類型、發布狀態、未知 metadata 修改，來源刪除、改名、共用模板／JBake 設定／pom 或建置程式變更：完整建置。
- 使用 JBake 2.7.0 原生內容 SHA 比對，只重新渲染變更的文章；首頁、標籤、Sitemap 由 JBake 原生 renderer 重建。新聞清單、搜尋索引、llms.txt 在 CI 副本的 metadata 中加入內容版本值，讓它們在內容變動時重建。
- Maven 改用 `generate-resources`（原 pom 的 JBake 執行階段），不再為發布網站編譯、測試及打包 Java NewsImporter。原本本機 Maven 使用方式不受影響。
- 檢查必要輸出、JSON/XML 語法與已發布的一般文章是否出現在搜尋索引和 Sitemap；若增量失敗，清除快取及輸出，改用完整持久化 build；若仍失敗，嘗試原本的 memory 模式完整 build。全部失敗則不部署，維持已上線網站。
- 每週日台灣時間 00:00 觸發完整建置（GitHub schedule 可能延後）。手動完整建置也會略過還原。
- 最終仍上傳完整的 `target/website`，並維持原 GitHub Pages 部署方式。

## 限制與驗證

- JBake 原生仍重新產生所有標籤頁，文章增量並不代表標籤頁增量。實際節省時間需以 Actions 第二次及後續執行為準。
- Actions cache 可能因容量或保留期限被清除；此時會自動完整建置。
- Python 判斷、來源副本、基本輸出驗證可獨立測試；此交付環境無 Maven／Java 25 或 GitHub runner，未執行完整真實 JBake build，尚未證實 OrientDB 快取跨 runner 可用。若持久化模式不能用，備援會退回 memory 全站 build；請以兩次 GitHub Actions 實跑確認。
- 參考：https://jbake.org/docs/latest/#persistent-content-store
