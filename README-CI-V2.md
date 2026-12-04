# howq-ai-daily — GitHub Incremental Build v2

## 安裝（STS4）

ZIP 使用可見目錄 `workflows/` 和 `scripts/`，這兩個目錄的**內容**請放入現有專案的 `.github/` 內，而不是專案根目錄。

```text
bio-howq-ai-daily/
  .github/
    workflows/
      pages.yml                 # 覆蓋
    scripts/
      jbake_ci.py               # 覆蓋
      JBakeCiRunner.java         # 新增
      jbake-runner-pom.xml       # 新增
  pom.xml                        # 不變
  src/                           # 不變
  tools/local-preview/           # 不變
```

1. 停止或不停止本機預覽均可；這次僅修改 GitHub Actions。
2. 依上圖覆蓋及新增四個檔案。
3. STS4 對專案 Refresh (F5)，Team → Commit...；Git Staging 加入四個檔案，Commit and Push 至 master。
4. GitHub Actions 第一次會完整建置，建立新的 v2 快取；v1 快取不會混用。
5. 第二次請只新增或修改一篇已發布的新聞／日誌，不要同時改 POM、模板、標籤或日期。到 Actions 的 Build JBake site log 檢查下列結果。

## 如何確認增量真的生效

例如新增一篇含 AI、Java 兩個標籤的新聞（以下是預期示例，不是實測 Log）：

```text
JBake plan: incremental; 1 changed/added source file(s)
CI template signature: verified by SHA-256 manifest; retain documents
CI rendered tag: AI
CI rendered tag: Java
CI rendered tag: [index]
CI_RENDER_COUNTS articles=1 other=3 tags=2 tag_index=1
JBake result: incremental; ...; cacheable=True
```

`other=3` 代表新聞列表、search.json、llms.txt 這三個自訂聚合文件；首頁及 Sitemap 仍由 JBake 原生 renderer 產生，不計入上述 document 計數。`tags=2` 不含標籤總覽。如果文章沒有標籤，`tags=0`。各標籤名稱以 JBake 正規化後的實際名稱為準。

只要實際重建了預期以外的文章、缺少預期文章、標籤頁／索引不存在或偵測到 Java 背景異常，就拒絕增量成功，並嘗試完整建置。舊的已上線網站不會因失敗的 build 而被部署覆蓋。

## 修正一：文章增量渲染

- JBake 2.7.0 的模板雜湊使用未排序的目錄遍歷；跨 Runner 後可能產生不同簽章，這是觀察到所有文件重建的可疑原因之一，不是已獨立實驗證實的唯一原因。
- Python 先用排序後的 SHA-256 manifest 比對完整來源、模板、工作流程、程式、網站輸出與 DB 檔案。只有通過判斷的增量建置才由 `VerifiedStore` 跳過 JBake 原生模板快取清空判斷。模板有變更依然完整建置。
- Java adapter 在獨立 JVM 執行，避免 Maven plugin classloader 卸載影響 OrientDB shutdown 的可能性；背景異常仍會觸發備援。
- 實際渲染的 document 集合必須完全等於本次預期集合，而非只看 Python 計畫名稱。

## 修正二：標籤增量渲染

- 單一標籤頁用現有 tags.ftl 與 JBake 的實際標籤資料渲染，僅處理已變更文章涉及的標籤；全站標籤總覽仍重新產生。
- 仍提供完整全站標籤資料給 FreeMarker；不會讓相關標籤連結或標籤雲只看到部分資料。
- 修改既有文章標籤、刪除、改名、改發布日期、改模板或設定時維持完整建置；避免殘留舊標籤頁。
- 此策略針對目前模板的相依關係。未來若單一文章／單一標籤頁開始顯示全站動態數據，需同步調整增量失效規則。

## 排程與備援

保留每週一、四台灣時間 03:00 完整建置（UTC cron `0 19 * * 0,3`），以及手動 full_build。

備援順序：增量 → 新的持久化完整建置 → 原 Maven JBake memory 完整建置。memory 備援不保存成增量快取。GitHub Pages 仍上傳整個網站 artifact。

## 本次驗證狀態

已在交付環境完成 Python 語法、10 個模式／預期渲染集合判斷案例、runner POM XML 檢查，以及 Java 21 搭配根據 JBake 2.7.0 API 建立的測試替身（文章選擇、標籤選擇、拒絕額外／缺少的渲染）。ZIP 完整性另行驗證。此環境沒有 Maven、JDK 25 或 JBake 依賴且無法連到 Maven Central，因此**未完成真實 JBake 與跨 GitHub Runner 測試**，不保證實際耗時或已修復 OrientDB 異常。請依上述第二次 Actions Log 驗收。
