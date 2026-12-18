title=TailRemote 免費開源遠端桌面工具，僅 0.5MB、最高支援 120fps，打開瀏覽器就能遠端操控電腦
date=2026-12-16
dateModified=2026-12-19
source_date=2026-12-15
type=news
status=published
category=系統開發
tags=Tip,工具軟體
source_name=電腦王阿達
source_url=https://www.kocpc.com.tw/archives/707346
image=https://www.kocpc.com.tw/wp-content/uploads/2026/12/20261215152951_0_35c8e1.jpg
summary=現在遠端桌面工具很多，像是 Chrome 遠端桌面、AnyDesk、TeamViewer、RustDesk 等等，不過這些都是要經過官方的伺服器，兩邊也必須裝 App 才行。如果你本身就有在用 Tailscale，最近在 GitHub 發現一款 TailRemote 的開源工具，主機程式只有 0.5 MB
tldr1=TailRemote 透過 Tailscale 點對點連線來實現遠端操作。如果底層 Tailscale 無法完成 P2P 直連，可能透過 DERP 傳輸完整的影音資料，而不只是信令。
tldr2=Tailscale 將控制平面（Control Plane）與資料平面（Data Plane）分離。官方代管的 Control Plane 並未完整開源。所以使用Tailscale 就是整個網路拓撲都在別人手上。
tldr3=Headscale 是 Tailscale 控制平面（Control Plane）的開源自架替代方案，解決了第三方控制平面的信任與自主性問題。
faq1Question=為什麼很難做到「100% 純 P2P」的遠端桌面？
faq1Answer=NAT 與防火牆限制：家用或企業網路多半在雙重 NAT、對稱型 NAT 後面，沒有外部信令/打洞協助，兩端很難直接找到彼此。打洞失敗時若沒有 Relay（中繼），連線就會直接斷掉，所以多數工具會採「P2P 優先、失敗轉中繼」。而Relay包括信令或內容兩種。
faq2Question=
faq2Answer=
faq3Question=
faq3Answer=
preview=現在遠端桌面工具很多，像是 Chrome 遠端桌面、AnyDesk、TeamViewer、RustDesk 等等，不過這些都是要經過官方的伺服器，兩邊也必須裝 App 才行。如果你本身就有在用 Tailscale，最近在 GitHub 發現一款 TailRemote 的開源工具，主機程式只有 0.5 MB
~~~~~~

> 小編因為常在不同地點工作，有時想連回家中的工作機台看一下AI大大的工作情況，想說找一下好用的遠端桌面。最好開源、不透過中央主機的p2p。將來也可以用來管理客戶端的主機。

### TailRemote (<a href="https://github.com/LewisOrton/tailremote?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer"> Github ↗</a>)

TailRemote 是一套極輕量、開源的遠端桌面工具，結合 Tailscale、WireGuard、WebRTC 與瀏覽器，不需要自行架設遠端桌面中繼伺服器，也不需要安裝專用的觀看端軟體。

| 特色 | 說明 |
| :--- | :--- |
| **極輕量化** | 安裝檔僅約 0.5 MB |
| **瀏覽器操作** | 手機、平板、電腦皆可透過瀏覽器控制 |
| **P2P 優先** | 由底層虛擬網路處理點對點連線 |
| **硬體影像編碼** | HEVC（H.265）、H.264 |
| **高更新率** | 官方宣稱最高 120 FPS |
| **端對端加密** | WireGuard、TLS、DTLS-SRTP |
| **無自有雲端服務** | 不需要 TailRemote 帳號 |
| **虛擬螢幕** | 支援無實體螢幕的遠端主機 |
| **檔案傳輸** | 支援拖放操作 |
| **AI Agent 整合** | 提供 CLI、JSON 輸出及 SKILL.md |
| **開源** | AGPL-3.0 **商業不友善** |
| **跨平台** | macOS、Windows、Omarchy Linux |

> 蠻優秀的！！看文章內容以為找到了，結果不是！？ 因為要透過 Tailscale 才能運作

如果底層 Tailscale 無法完成 P2P 直連，可能透過 DERP 傳輸完整的影音資料，而不只是信令。雖然 DERP 所轉送的是已加密的 WireGuard 封包，正常情況下無法解密觀看內容。

另一個問題是AGPL-3.0。自用ok，但用於商業有風險。

---

### Tailscale (<a href="https://github.com/tailscale/tailscale?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer"> Github ↗</a>)

Tailscale 是一套基於 WireGuard 協定的零設定網狀 VPN（Mesh VPN）與零信任網路連線服務。讓分散在不同地區、雲端平台及區域網路的設備，建立經過身分驗證與加密的私有網路。最大的優點是，不必像傳統 VPN 一樣自行架設中央流量轉發伺服器，也通常不需要對外開放服務連接埠。

| 特色 | 說明 |
| :--- | :--- |
| **WireGuard** | 高效能的加密通訊協定 |
| **Mesh VPN** | 設備之間可建立點對點連線 |
| **NAT Traversal** | 自動處理 NAT 穿透 |
| **Private IP** | 每台設備擁有自己的虛擬 IP |
| **MagicDNS** | 透過主機名稱取代 IP 連線 |
| **Grants / ACL** | 控制設備與服務連接埠的存取權限 |
| **Subnet Router** | 存取未安裝 Tailscale 的區域網路設備 |
| **Exit Node** | 透過指定設備對外連網 |
| **Tailscale SSH** | 整合身分驗證與 SSH 存取政策 |
| **雲端跨區域** | 串接 AWS、GCP、Azure 與地端主機 |
| **跨平台** | Linux、Windows、macOS、iOS、Android 等 |
| **開源** | BSD-3-Clause 商業友善（底層程式碼） |


Tailscale 將控制平面（Control Plane）與資料平面（Data Plane）分離。GitHub 上主要開源的是資料平面（Data Plane）如WireGuard 網路相關實作、多數客戶端核心程式、tailscale CLI、tailscaled Daemon。但是官方代管的 Control Plane 並未完整開源。

* <a href="https://tailscale.tw/?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer">tailscale.tw 社群筆記 ↗</a>

> 很厲害的開源，但整個網路拓撲都在別人手上，也是通不過很多企業內部的資安與法務那關。

---

### Headscale (<a href="https://github.com/juanfont/headscale?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer"> Github ↗</a>)

Headscale 負責節點註冊、身分驗證、公鑰分發、路由及存取控制。是 Tailscale 控制平面（Control Plane）的開源自架替代方案，使用 Tailscale Client 建立以 WireGuard 為基礎的加密網路。解決了第三方控制平面的信任與自主性問題。

最大的優勢是自主掌握網路控制權，最大的缺點也是所有網路控制權集中在自己維護的伺服器。
另外是對接Tailscale版本，且持續升級部分社群回饋門檻較高。

![Headscale ＋ Tailscale 基本安全架構](/images/2026-12-16/Headscale_Tailscale.webp)


| 特色 | 說明 |
| :--- | :--- |
| **完全開源** | Headscale 伺服器原始碼公開 |
| **自主部署** | 不必依賴 Tailscale 官方控制伺服器 |
| **P2P 連線** | 透過 NAT 穿透，優先建立端點直連 |
| **端對端加密** | 採用 WireGuard 加密通訊 |
| **自建 DERP** | 可自行部署流量中繼伺服器 |
| **ACL / Grants** | 控制裝置與使用者之間的存取權限 |
| **MagicDNS** | 透過裝置名稱存取，不必記住 IP |
| **Subnet Router** | 存取遠端區域網路 |
| **Exit Node** | 指定裝置作為網際網路出口 |
| **OIDC** | 整合外部身分驗證服務 |
| **REST / gRPC API** | 可整合自建管理系統 |
| **跨平台** | 搭配 Windows、macOS、Linux、Android、iOS 客戶端 |
| **開源** | BSD-3-Clause 商業友善 |