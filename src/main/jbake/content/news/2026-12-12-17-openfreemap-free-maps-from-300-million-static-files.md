title=OpenFreeMap：把「3 億個小檔案」變成免費地圖服務，一個拆掉 Tile Server 的瘋狂工程
date=2026-12-12
dateModified=2026-12-12
source_date=2026-06-01
type=news
status=published
category=系統開發
tags=Tip,三方好
source_name=RepoInside
source_url=https://repoinside.com/hyperknot/openfreemap
image=https://repoinside.com/api/og?title=OpenFreeMap%EF%BC%9A%E6%8A%8A%E3%80%8C3%20%E5%84%84%E5%80%8B%E5%B0%8F%E6%AA%94%E6%A1%88%E3%80%8D%E8%AE%8A%E6%88%90%E5%85%8D%E8%B2%BB%E5%9C%B0%E5%9C%96%E6%9C%8D%E5%8B%99%EF%BC%8C%E4%B8%80%E5%80%8B%E6%8B%86%E6%8E%89%20Tile%20Server%20%E7%9A%84%E7%98%8B%E7%8B%82%E5%B7%A5%E7%A8%8B&tags=
summary=地圖資料全部來自 OpenStreetMap，而且整個專案 100% 開源——連正式環境（production）的部署腳本都公開，沒有那種「核心藏起來收費」的 open-core 把戲。OpenFreeMap 用一個瘋狂點子顛覆地圖服務：不跑 tile server，直接讓 nginx 從 Btrfs 映像吐出 3 億個硬連結小檔案，打造完全免費、不限流量、零追蹤的開源地圖託管。
tldr1=
tldr2=
tldr3=
faq1Question=OpenStreetMap專案技術特色？
faq1Answer=捨棄傳統耗資源的動態圖磚伺服器（Tile Server），改以 Planetiler 預先生成資料，並利用 Nginx 直接讀取 Btrfs 磁碟映像檔中透過硬連結（Hard Link）建立的數億個靜態小檔案，單機即可承受極高併發流量。
faq2Question=
faq2Answer=
faq3Question=
faq3Answer=
preview=OpenFreeMap 用一個瘋狂點子顛覆地圖服務：不跑 tile server，直接讓 nginx 從 Btrfs 映像吐出 3 億個硬連結小檔案，打造完全免費、不限流量、零追蹤的開源地圖託管。
~~~~~~

> 能事前運算的，就不要即時運算。
> 能靜態化的，就不要動態化。
> 能交給作業系統處理的，就不要額外建立一個應用服務。

這樣架起來的系統，透過商業CDN的加持，可以低成本高效率的服務高併發場景。
只是有個明顯缺點就是很簡單就被複製完整內容，整🥣被捧走。


<a href="hhttps://github.com/hyperknot/openfreemap?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer">Githu OpenFreeMap ↗</a>

<a href="https://www.reddit.com/r/selfhosted/comments/1fl8n8r/openfreemap_opensource_openstreetmap_vector_tile/?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer">Reddit OpenFreeMap ↗</a>

<a href="https://openfreemap.org/?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer">OpenFreeMap Blog ↗</a>


## 把原本需要伺服器即時處理的地圖服務，變成單純的靜態檔案下載服務

### 傳統圖磚伺服器與 OpenFreeMap 的差異

就是用儲存空間與事前運算，換取極低的 CPU、記憶體消耗，以及很高的併發處理能力。

![傳統圖磚伺服器與 OpenFreeMap 的差異](/images/2026-12-12/OpenFreeMap-1-traditional-tile-servers-versus-openfreemap-architecture-comparison.webp)

### 事先把全世界地圖切好

地圖不是一張完整的大圖，而是依照縮放層級與地理位置，切成大量的小區塊（Tile，圖磚）。OpenFreeMap 的全球圖磚目前採每週批次生成與發布，而不是收到使用者請求才開始運算。

![事先把全世界地圖切好](/images/2026-12-12/OpenFreeMap-2-pre-generating-planet-scale-map-tiles-for-static-hosting.webp)

### Hard Link（硬連結）

假設全球有大量海洋區域，這些區域在同一縮放層級下，可能產生完全相同的圖磚內容。傳統做法是儲存 10 萬份相同的檔案；硬連結則是建立 10 萬個檔案名稱，但讓它們指向同一個 inode（檔案索引節點）及資料內容。

![Hard Link（硬連結）](/images/2026-12-12/OpenFreeMap-3-hard-link.webp)

### 使用 Btrfs 磁碟映像檔

運用Linux成熟技術，OpenFreeMap 把約 3 億個圖磚檔案放進一個 Btrfs 磁碟映像檔。將它掛載（mount）之後，就像一般磁碟目錄，這樣做的好處：

- 不必逐一傳輸、部署數億個小檔案。
- 保留 Hard Link 的去重效果。
- 可以直接掛載新版映像檔，切換地圖版本。
- 利用 Linux Kernel 原生的檔案快取機制。
- 不需要額外維護圖磚資料庫服務。
