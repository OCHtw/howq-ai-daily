title=亞馬遜用 AI 把 Java 改寫成 Rust！部分服務記憶體與 CPU 降幅達 90%
date=2026-12-13
dateModified=2026-12-13
source_date=2026-12-09
type=news
status=published
category=系統開發
tags=效能,Tip
source_name=動區動趨-最具影響力的區塊鏈新聞媒體
source_url=https://www.blocktempo.com/amazon-ai-rewrites-java-to-rust-memory-cpu-cut-90-percent/
image=https://image.blocktempo.com/2026/12/a3304711c65000365963050a44d331ef54529fa0daa5eccb5539d8f62dd610fd.jpg
summary=亞馬遜正借助 AI 工具，把長期以 Java 寫成的大量服務改寫成更省資源的 Rust；AWS 高管 Dave Treadwell 在 re:Invent 期間受訪指出，僅語言轉換就可節省約 10% 至 30% 記憶體，疊加演算法與資料結構優化後，部分已上線服務的 DRAM 與 CPU 占用降幅最高達 90%，並預期未來一至兩年內多數服務可能完成改造。
tldr1=
tldr2=
tldr3=
faq1Question=
faq1Answer=
faq2Question=
faq2Answer=
faq3Question=
faq3Answer=
preview=亞馬遜正借助 AI 工具，把長期以 Java 寫成的大量服務改寫成更省資源的 Rust。
~~~~~~

Rust 是一種注重記憶體安全、執行效能與並行處理的系統程式語言。擁有接近 C/C++ 的效能，又能在不使用 GC（垃圾回收機制）的情況下保障記憶體安全。且跨平台：Linux、Windows、macOS、ARM、WebAssembly。

> 雖然小編是Java流，但也想找一套更高效與低耗能的語言，感覺Rust很合適。特別是AI年代，不用自己寫程式，甚至能審查code的能力也不跟不上產出速度。乾脆給他用新語言放飛。


## 整理幾個Rust開發出來的軟體，要來試用看看

### TiKV：Key-Value Database

分散式、高可靠性的 Key-Value Database，也是 TiDB 的底層儲存引擎。更著重持久化、分散式交易及大量資料儲存。

- 支援 ACID 分散式交易。
- 使用 Raft 協議維持多節點資料一致性。
- 底層使用 RocksDB。
- 支援水平擴充與資料自動分布。
- 適合 TB 級以上的大規模資料儲存。

![TiKV](/images/2026-12-13/Rust-1-TiKV.webp)


### SurrealDB：Multi-model Database多模型資料庫(文件、關聯、JSON、Graph圖譜、向量資料、地理空間)

透過單一資料庫解決多種資料儲存需求。它具備自己的查詢語言 SurrealQL，可以混合操作不同模型的資料。

![TiKV](/images/2026-12-13/Rust-2-SurrealDB.webp)


### Polars：資料處理引擎(ETL、資料清洗、分析、轉換)

- 多執行緒平行處理。
- 欄式資料結構。
- Lazy Evaluation（延遲運算）。
- Query Optimization（查詢最佳化）。
- Streaming Processing（串流處理）。
- 部分運算可處理超過實體記憶體容量的資料。
- 支援 SQL 查詢介面。

![TiKV](/images/2026-12-13/Rust-3-Polars.webp)


### Meilisearch：獨立搜尋引擎(全文搜尋、模糊搜尋、語意搜尋)

可以獨立部署、透過 REST API 存取的搜尋引擎。相較於自行打造搜尋功能，它提供許多現成的搜尋能力。

![TiKV](/images/2026-12-13/Rust-4-Meilisearch.webp)


## Rust 的開發工具對照

以 Java 開發者的角度來看。

| Java | Rust | 用途 |
| :--- | :--- | :--- |
| JDK | Rust Toolchain | 語言開發工具組 |
| Maven / Gradle | Cargo | 套件管理與專案建置 |
| pom.xml | Cargo.toml | 專案與相依套件設定 |
| Maven Central | crates.io | 套件儲存庫 |
| Spring Boot Web | Axum / Actix Web | Web 應用程式框架 |
| Spring Data JPA | SeaORM / Diesel | ORM 資料庫存取 |
| Jackson | Serde | 資料序列化與反序列化 |
| JUnit | Built-in Test Framework | 單元測試 |
| Spring WebFlux | Tokio + Axum | 非同步 Web 應用 |
| SLF4J / Logback | tracing / log | 日誌與事件追蹤 |
| Micrometer | metrics | 效能指標收集 |
| HikariCP | deadpool / bb8 | 連線池管理 |
| Checkstyle / SpotBugs | Clippy | 程式碼靜態分析 |
| Java Formatter | rustfmt | 程式碼格式化 |
| STS / Eclipse / IntelliJ IDEA | VS Code + rust-analyzer / RustRover | 整合開發環境 |
