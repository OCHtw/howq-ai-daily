# JBake 本機自動增量預覽

適用 bio-howq-ai-daily（JBake 2.7.0、Java 25、STS4）。本機專用，不變更 GitHub Actions、既有 `serve` profile 或 Markdown 格式。

## 安裝（一次）

1. 停止原本在 STS4 Console 執行的 JBake 預覽（Terminate 紅色方塊）。
2. 將本包 `pom.xml` 覆蓋專案根目錄的 `pom.xml`（先確認沒有自己新增、尚未合併的 POM 設定）。將 `tools` 資料夾複製到專案根目錄。`src`、`.github` 完全不需更改。
3. 專案右鍵 > Refresh（F5）。必要時 Maven > Update Project。
4. 在 Run > Run Configurations... > Maven Build 建立一個新的設定。Base directory 選專案根目錄；Goals 填 `exec:exec`，Profiles 填 `local-preview`（也可 Goals 填 `exec:exec -Plocal-preview`，Profiles 留空）。JRE 選 JDK 25。不要加 `clean`、`package` 或 `-Pserve`。
5. Run。等待 Console 出現 `[preview] Ready (...)`，再開 `http://localhost:8820/`。之後在 STS4 Save Markdown，等待約 2 秒無新變更後就會自動建置；重新整理瀏覽器即可。停止使用 STS4 Terminate。若原本的預覽仍占用 8820，先停止它。

命令列等價方式（已安裝 Maven 才需要使用）：

```sh
mvn -Plocal-preview exec:exec
```

## 行為

- 首次啟動：完整建置；每次重新啟動預覽也會重新建立本機資料庫。
- 修改/新增已發布的一般新聞或日誌：使用 JBake 持久化內容庫增量處理文章；強制刷新 `news/index.html`、`search.json`、`llms.txt`，JBake 也會重新產生首頁、Sitemap、標籤頁與標籤索引。
- 單獨新增/修改一般 CSS、JS、圖片、字型：直接同步資源，不啟動 JBake；刪除任何來源檔、改名、修改模板、設定、文章標籤、日期、發布狀態等採完整建置。
- 短時間連續存檔：合併為一次。內容相同的存檔直接略過。
- 持久化增量建置失敗：重試完整建置；持久化完整建置再失敗時，退回記憶體完整建置。本次 session 此後文章變更採完整建置，避免不完整快取。若仍失敗，Console 顯示錯誤，預覽回傳 503，修正檔案再 Save。
- 只監控 `src/main/jbake`；修改 pom.xml 或 LocalPreview.java 必須重新啟動預覽。
- 本機網站與暫存：`target/howq-local-preview/website`、`target/howq-local-preview/source`、`target/howq-local-preview-db`。不使用正式建置的 `target/website`、不修改原始 Markdown，也不將快取放入 Git。
- 服務僅綁定 127.0.0.1，port 8820。頁面不快取，重新整理即可看新內容；沒有自動刷新瀏覽器功能。

## 如何確認

Console 應依變更顯示：

```text
[preview] FULL
[preview] Ready (...s)
[preview] INCREMENTAL
[preview] Ready (...s)
[preview] ASSETS
[preview] Ready (...s)
[preview] Unchanged; skip build
```

`INCREMENTAL` 表示已選用增量方式，仍需看是否出現 fallback；JBake 的 `Processing ... : unchanged` 或類似紀錄及 `Rendering` 篇數可以用來確認實際命中。不要預期標籤頁成本完全消失。若發生問題，停止新預覽，仍可用原本 `clean package -Pserve`（或 `jbake:inline`）預覽。修改包不需要 Python。

## 驗證限制

以 JDK 21 搭配依 JBake 2.7.0 原始碼簽名製作的 API 測試替身，編譯 Java 並執行 8 個建置模式判斷測試；POM XML 語法已驗證。尚未在實際 Maven + JDK 25 + JBake 2.7.0 環境執行，因此持久化快取、實際網頁產物及 STS4 啟停行為仍需在本機驗證。新增 Maven profile 可能在第一次啟動時下載 JBake 依賴。
