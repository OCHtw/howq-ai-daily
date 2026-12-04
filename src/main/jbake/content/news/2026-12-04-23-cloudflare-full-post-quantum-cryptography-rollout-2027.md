title=Cloudflare 宣佈 2027 年全面轉用後量子密碼
date=2026-12-04
dateModified=2026-12-04
source_date=2026-12-03
type=news
status=published
category=AI影響
tags=資安
source_name=Yahoo News
source_url=https://hk.news.yahoo.com/cloudflare-%E5%AE%A3%E4%BD%88-2027-%E5%B9%B4%E5%85%A8%E9%9D%A2%E8%BD%89%E7%94%A8%E5%BE%8C%E9%87%8F%E5%AD%90%E5%AF%86%E7%A2%BC-153922900.html
image=https://s.yimg.com/lo/mysterio/api/71632f2d43535547d53612e00d45f2f7450e8c312aa3839de4b98b37a6f7f7e3/lightyear_networkapi/resizefill_w1200%3Bquality_80%3Bformat_jpg/https%3A%2F%2Fmedia.zenfs.com%2Fen%2Fnewmobilelife_722%2F5fad9f3c0d52df790ea1bb7de0954169.png_up.jpg
summary=Cloudflare 網誌宣佈，將全面轉用後量子密碼學的目標由 2029 年提前至 2027 年，較原定計劃早兩年。公司將分階段升級內部系統及產品，並要求關鍵供應商採用後量子密碼學。 為何提前兩年 Cloudflare 表示，量子電腦及 AI 加速的研究是加快轉型的兩大原因。美國國家安全局（NSA）、網絡安全及基礎設施安全局（CISA）與國家網絡總監辦公室（ONCD）的聯合聲明，亦促使公司提前完成日期。 聯合聲明指出，新發現影響部分現行密碼學的安全性，但目前評估認為近期進展未構成即時而廣泛的威脅。聲明同時要求業界與政府迅速升級數碼基礎設施。 先加密後認證 目前 Cloudflare 網絡上由瀏覽器產生的人類連線，已有 73% 使用後量子加密。公司先升級加密，是因為加密流量今日可以被錄下，留待日後破解；需要長期保持私密的流量，因此現時便需要後量子加密。 認證則用來確認通訊對象的身份，即使日後被破解，也不會洩露已發生的對話，因此原本可以稍後處理。不過，AI 加速研究改變了公司的判斷。Cloudflare 與 Chrome 合作的後量子 Merkle Tree Certificates（MTC）試點，亦已於今年成功完成。
tldr1=2026 年底前支援後量子密碼學；2027 年第一季準備好簽發 MTC，首批預計於年初簽發
tldr2=2027 年第二季內部及客戶介面將全面支援後量子 JWT，以及後量子加密與認證的 TLS 和 SSH；2027 年內所有產品及內部基建全面轉用，關鍵供應商亦須採用。
tldr3=MTC 背後的核心理念是「不要記錄你核發的內容，而是透過記錄來核發」。將核發與記錄相結合，透明度便成為營運的必要條件而非附加功能。
faq1Question=為何需要後量子 Merkle Tree Certificates（MTC）的 TLS 數位憑證架構？
faq1Answer=因為典型Web PKI交握要是全面替換下一代PQC，單次TLS交握資料量可能超過10KB（約是傳統簽章的 40 倍大），將影響連線成功率與延遲。且傳統憑證還需額外帶入憑證透明度（CT）證明，進一步放大封包大小。
faq2Question=在PQC時代MTC被看重的關鍵設計?
faq2Answer=MTC 讓瀏覽器預先取得樹根信任，連線時只驗證幾組 SHA-256 雜湊路徑即可。並從「主動封鎖」轉向「短效自然過期」。
faq3Question=MTC與區塊鏈技術的差異?
faq3Answer=技術上同樣採用「雜湊樹（Merkle Tree）」與「公開透明帳本」機制，但MT採用中心化架構依然由受信任的憑證機構（CA）來認證與發行。且憑證採用極短的有效期並隨批次更新，不像傳統區塊鏈強調永久不可變的歷史狀態保存。
preview=Cloudflare 網誌宣佈，將全面轉用後量子密碼學的目標由 2029 年提前至 2027 年，較原定計劃早兩年。公司將分階段升級內部系統及產品，並要求關鍵供應商採用後量子密碼學。 為何提前兩年 Cloudflare 表示，量子電腦及 AI 加速的研究是加快轉型的兩大原因。美國國家安全局（NSA）、網絡安全及基礎設施安全局（CISA）與國家網絡總監辦公室（ONCD）的聯合聲明，亦促使公司提前完成日期。 聯合聲明指出，新發現影響部分現行密碼學的安全性，但目前評估認為近期進展未構成即時而廣泛的威脅。聲明同時要求業界與政府迅速升級數碼基礎設施。 先加密後認證 目前 Cloudflare 網絡上由瀏覽器產生的人類連線，已有 73% 使用後量子加密。公司先升級加密，是因為加密流量今日可以被錄下，留待日後破解；需要長期保持私密的流量，因此現時便需要後量子加密。 認證則用來確認通訊對象的身份，即使日後被破解，也不會洩露已發生的對話，因此原本可以稍後處理。不過，AI 加速研究改變了公司的判斷。Cloudflare 與 Chrome 合作的後量子 Merkle Tree Certificates（MT
~~~~~~

> 小編越來越欣賞Cloudflare 反正是靠著他繼續前進，主機靠AWS，網路安全則仰賴Cloudflare做第一層防線。

許多後量子數位簽章演算法的金鑰與簽章長度遠大於傳統 RSA 或 ECC。若直接塞進傳統 X.509 憑證鏈，會大幅增加 TLS 交握的傳輸量與延遲。以ML-DSA-44為例，簽章約2,420位元組，公開金鑰約1,312位元組，高於RSA-2048與ECDSA-P256。典型Web PKI交握要是全面替換為ML-DSA，單次TLS交握資料量可能超過10KB（約是傳統簽章的 40 倍大），將影響連線成功率與延遲。且傳統憑證還需額外帶入憑證透明度（CT）證明，進一步放大封包大小。

後量子 Merkle Tree Certificates（MTC，默克爾樹憑證）是一種新一代的 TLS 數位憑證架構，旨在解決後量子簽章體積過大、拖慢 HTTPS 交握效能的問題，同時將憑證透明度（Certificate Transparency）內建為核心機制。它是 IETF PLANTS 工作組推動的草案規範。

導入MTC需要調整簽發基礎架構、ACME協定、撤銷與營運工具，以及原本由透明度紀錄承擔的相關基礎設施。

Cloudflare表示一貫免費提供最強加密技術的傳統，將繼續免費提供標準 MTC 核發服務。會是擁有同時支援傳統憑證與 MTC 核發的 CA，成為順暢且高效能的 PQ 升級途徑。



### MTC 怎麼運作

1. 批次放進 Merkle Tree：憑證授權中心（CA）把大量憑證放進僅附加（append-only）的 Merkle 樹中，葉節點（Leaf）憑證本身不需要逐一加上 CA 簽章。

2. 單一根節點簽章：CA 只需對整棵樹的根節點（Root Hash）做一次後量子簽章（或透過批次簽章／Landmarks 機制同步給客戶端）。

3. 輕量包含證明：伺服器在 TLS 交握時，只要提供簡短的雜湊包含證明（Inclusion Proof），瀏覽器就能驗證憑證有效且已公開登錄，不用在每次交握傳送龐大的後量子簽章鏈。


### 核心差異比較表


MTC（Merkle Tree Certificates）將憑證簽發、透明度日誌與撤銷機制整合進單一 Merkle 樹結構，藉此消除傳統 X.509 在後量子時代產生的龐大簽章體積與額外検証負擔。


| 比較維度 | 傳統 X.509 + 憑證透明度（CT） | 後量子 Merkle Tree Certificates（MTC） |
| :--- | :--- | :--- |
| **簽章與結構** | 每張葉憑證與中繼憑證都各自帶有 CA 數位簽章，形成多層憑證鏈。 | CA 將大量憑證彙整進 Merkle 樹，僅對樹根（Tree Head / Landmark）進行一次後量子簽章。 |
| **TLS 交握大小** | 後量子化後體積暴增（通常達數 KB 至 10 KB 以上），需傳送多個後量子公鑰、簽章與多份 SCT。 | 極度精簡（約數百 Bytes 至 1 KB 左右），交握時僅需傳送輕量的 Merkle 包含證明，無需傳送大型簽章鏈。 |
| **憑證透明度（CT）** | 屬於外掛機制，CA 需額外向多個 CT 日誌提交憑證並取得簽名時間戳（SCT）再嵌入憑證。 | 內建於核心架構，憑證必須先寫入公開的 Merkle 樹日誌才能產生有效的包含證明，天然具備透明度。 |
| **憑證更新方式** | 憑證有效期間不變，到期前由伺服器透過 ACME 等協定重新向 CA 申請並換發新憑證。 | 憑證有效期大幅縮短（如數天至兩週），CA 定期產生新的樹快照（Landmark）並由伺服器自動輪換包含證明。 |
| **憑證撤銷機制** | 依賴 CRL（憑證撤銷清單）或 OCSP，存在資料膨脹、快取延遲與隱私洩漏等問題。 | 採「短效期＋停止續發」模式，若憑證遭撤銷或出問題，CA 只需在下一輪樹快照停止更新證明，舊憑證即自然失效。 |
| **客戶端儲存需求** | 僅需內建根憑證公鑰，無需定期同步大量日誌狀態。 | 客戶端（如瀏覽器）需透過安全通道定期同步最新的已簽章樹根（Landmarks），對離線或舊裝置較不友善。 |
```[cite: 4]


### 關鍵設計解析

- 為何能省下交握頻寬：後量子演算法（如 ML-DSA 或 SLH-DSA）的簽章動輒數 KB。X.509 鏈結兩到三層後會讓 TLS 交握超過單一 TCP 初始壅塞視窗，引發額外網路往返延遲；MTC 讓瀏覽器預先取得樹根信任，連線時只驗證幾組 SHA-256 雜湊路徑即可。

- 從「主動封鎖」轉向「短效自然過期」：傳統撤銷機制在網路規模擴大後難以即時生效。MTC 借鏡短效憑證思路，一旦私鑰外洩，CA 不再為該憑證納入後續樹快照，整個生態系就能在極短時間內自動排除風險。

- 雙軌過渡的必要性：由於 MTC 要求客戶端能持續接收樹根更新，無法頻繁連網更新的物聯網（IoT）或嵌入式設備仍需保留傳統 X.509 憑證作為後備方案。


### Cloudflare MTC 的實戰成果


![MTC的CA架構](https://blog.cloudflare.com/_image?href=https%3A%2F%2Fblog.cloudflare.com%2F_emdash%2Fapi%2Fmedia%2Ffile%2F01M3MX1H8EDNF1CP2D784KW8FR.png&w=1080&h=634&f=webp&fit=cover&position=center)

![CA將資料序列化並新增至僅附加記錄中](https://blog.cloudflare.com/_image?href=https%3A%2F%2Fblog.cloudflare.com%2F_emdash%2Fapi%2Fmedia%2Ffile%2F01M3MX1PSVH1CJ1PY7H7PKPQX4.png&w=1080&h=352&f=webp&fit=cover&position=center)

![CA 隨後將更新的記錄狀態與新檢查點發送給受信任的共同簽署方](https://blog.cloudflare.com/_image?href=https%3A%2F%2Fblog.cloudflare.com%2F_emdash%2Fapi%2Fmedia%2Ffile%2F01M3MX1R818H67HP9AJS1QNAND.png&w=1080&h=634&f=webp&fit=cover&position=center)

![CA高效分發 PQ 簽章：landmark 最佳化](https://blog.cloudflare.com/_image?href=https%3A%2F%2Fblog.cloudflare.com%2F_emdash%2Fapi%2Fmedia%2Ffile%2F01M3MX1M0Z4J12THF1PT2M52CZ.png&w=1080&h=683&f=webp&fit=cover&position=center)


<small>
圖片來源：
<a href="https://blog.cloudflare.com/zh-tw/pq-ca-with-mtcs"
   target="_blank"
   rel="noopener noreferrer">以上圖片均來自 Cloudflare 官方Blog</a>
</small>


### 與區塊鏈技術的差異

- MTC 借用了類似區塊鏈的「雜湊樹（Merkle Tree）」• 區塊鏈用 Merkle Tree 把大量交易壓縮成一個 Root Hash 放進區塊標頭，MTC 則把同一批發行的憑證壓縮成一個 Tree Head（樹根雜湊），只對這個樹根做一次後量子簽章。

- 也透過「公開透明帳本」機制，防竄改• MTC 的憑證批次會被公開記錄在類似憑證透明度（CT）的日誌中，任何人都可審計，防止 CA 偷偷簽發惡意憑證。

- 這樣的好處是可以輕量驗證（Inclusion Proof），只需下載少數雜湊路徑就能驗證某筆交易存在，瀏覽器在 TLS 握手時也只需驗證一小段 Merkle Proof，不必下載整棵樹或龐大的 PQC 簽章。

- 但它並沒有去中心化共識。這是因為MTC是為了毫秒級的網頁連線效能，透過定期將批次樹根同步給瀏覽器來省去即時傳輸簽章的成本。所以MTC 依然由受信任的憑證機構（CA）與瀏覽器生態主導。另外最重要的是MTC 憑證通常採用極短的有效期並隨批次更新，不像傳統區塊鏈強調永久不可變的歷史狀態保存。



