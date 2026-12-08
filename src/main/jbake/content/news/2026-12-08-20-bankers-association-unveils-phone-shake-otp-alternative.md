title=沒有生物辨識也能讓OTP退場 銀行公會找到「手機搖一搖」解方
date=2026-12-08
dateModified=2026-12-08
source_date=2026-12-07
type=news
status=published
category=AI影響
tags=資安
source_name=聯合新聞網
source_url=https://udn.com/news/story/7239/9926056
image=https://pgw.udn.com.tw/gw/photo.php?u=https://uc.udn.com.tw/photo/t3/2026/12/07/35590369.jpg&M=1&s=Y&x=0&y=0&sw=1280&sh=853&exp=3600
summary=金管會希望金融業現在用OTP驗證轉帳匯款等金融服務的方式，能逐漸退場，但最大的障礙在於並非每位民眾的手機裝置都有生物辨識功能，如今終於找到解方。據知情人士透露，銀行公會已在11月30日開過會，提出解套方案，將透過「搖動手機」的功能來彌補不少安卓系統手機未支援生物辨識功能的缺陷，據悉，已有多家銀行準備在本月份上線該新功能，亦即和生物辨識功能並行，來讓OTP驗證非約定轉帳的方式退場。
tldr1=
tldr2=
tldr3=
faq1Question=手機感測器資料是否可能被偽造？
faq1Answer=因為需要Root或越獄所以門檻高，一般木馬做不到。要在系統底層注入假的陀螺儀數據（例如使用 Xposed 框架或 Frida 等工具），手機通常必須經過 Root（Android） 或 越獄（iOS），或是運行在電腦的模擬器上。無法不破壞系統底層的情況下遠端搖手機或模擬搖手機。
faq2Question=
faq2Answer=
faq3Question=
faq3Answer=
preview=金管會希望金融業現在用OTP驗證轉帳匯款等金融服務的方式，能逐漸退場，但最大的障礙在於並非每位民眾的手機裝置都有生物辨識功能，如今終於找到解方。據知情人士透露，銀行公會已在11月30日開過會，提出解套方案，將透過「搖動手機」的功能來彌補不少安卓系統手機未支援生物辨識功能的缺陷，據悉，已有多家銀行準備在本月份上線該新功能，亦即和生物辨識功能並行，來讓OTP驗證非約定轉帳的方式退場。
~~~~~~

> 有時候，不用想太複雜就有解決方案。不過小編覺得，之後的問題可能不在客戶端，而是在銀行端就被攻破了。



## 手機搖一搖認證的技術源頭

### 2001｜搖動配對的奠基研究

**Smart-Its Friends: A Technique for Users to Easily Establish Connections between Smart Artefacts**

- 作者：Lars Erik Holmquist 等六位研究者
- 發表：UbiComp 2001
- 貢獻：利用兩台裝置共同搖晃產生的相似加速度訊號，自動建立裝置連線。
- <a href="https://doi.org/10.1007/3-540-45427-6_10?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer">[論文 ↗]</a>

### 2007｜導入密碼學安全認證

**Shake Well Before Use: Authentication Based on Accelerometer Data**

- 作者：René Mayrhofer、Hans Gellersen
- 發表：Pervasive 2007
- 貢獻：利用加速度訊號進行特徵擷取、量化比對、金鑰建立與安全認證。
- <a href="https://doi.org/10.1007/978-3-540-72037-9_9?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer">[論文 ↗]</a>

### 2009｜完整的安全配對研究

**Shake Well Before Use: Intuitive and Secure Pairing of Mobile Devices**

- 作者：René Mayrhofer、Hans Gellersen
- 發表：IEEE Transactions on Mobile Computing
- 貢獻：延伸 2007 年研究，完整分析密碼學協定、安全性與實驗結果。
- <a href="https://doi.org/10.1109/TMC.2009.51?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer">[論文 ↗]</a>


![ShaVe 與 ShaCK](/images/2026-12-08/how-shake-to-pair-security-authentication-works.webp)



### 2009｜Visa 金融交易專利

**Transaction Using a Mobile Device with an Accelerometer**

- 申請者：Visa
- 專利編號：US8761809B2
- 貢獻：將行動裝置的動作感測資料應用於金融交易認證。
- <a href="https://patents.google.com/patent/US8761809B2/en?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer">[專利 ↗]</a>

### 2017｜行為生物辨識

**ShakeIn: Secure User Authentication of Smartphones with Single-Handed Shakes**

- 發表：IEEE Transactions on Mobile Computing
- 貢獻：利用個人搖動手機的行為特徵辨識使用者身分。
- <a href="https://doi.org/10.1109/TMC.2017.2651820?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer">[論文 ↗]</a>


### 2021｜金融交易實體在場驗證

**PoPL: Proof-of-Presence and Locality, or How to Secure Financial Transactions on Your Smartphone**

- 發表：IEEE Access
- 貢獻：利用手機感測器與挑戰回應機制，降低惡意程式遠端操控金融交易的風險。
- <a href="https://www.um.edu.mt/library/oar/handle/123456789/90836?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer">[論文 ↗]</a>

### 2021｜FIDO 使用者在場確認

FIDO Alliance 將搖動裝置列為使用者在場確認（User Presence）的方式之一，但明確區分在場確認與身分驗證（User Verification）。

<a href="https://fidoalliance.org/wp-content/uploads/2021/09/FIDO-White-Paper-Choosing-FIDO-Authenticators-for-Enterprise-Use-Cases.pdf?utm_source=howqpon.com" target="_blank" rel="noopener noreferrer">[FIDO 官方白皮書] ↗</a>

## 技術演進

| 年份 | 技術發展 |
| --- | --- |
| 2001 | 搖動裝置配對 |
| 2007 | 密碼學安全認證 |
| 2009 | 安全配對研究與金融交易專利 |
| 2017 | 行為生物辨識 |
| 2021 | 金融交易實體在場驗證 |
| 2026 | 台灣銀行公會提出替代 OTP 方案 |

## 值得關注的問題

- 搖動手機只能確認有人操作，還是能確認本人操作？
- 手機感測器資料是否可能被偽造？
- 搖動驗證是否與交易金額、收款帳號及數位簽章綁定？
- 是否涉及尚未失效的相關專利？





