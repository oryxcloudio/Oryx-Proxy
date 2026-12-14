<div align="center">

<img src="docs/hero-banner.svg" alt="Oryx Proxy v3.3.3 Cosmic Banner" width="100%" />

<br />

<h3>کلاینت اختصاصی، سریع و متن‌باز جمع‌آوری، تست سرعت و اتصال هوشمند به پروکسی‌های MTProto تلگرام</h3>
<p><em>Fast, open-source, cross-platform Telegram MTProto proxy collector with Turbo Scan, Smart Connect, Fake-TLS detection, and real-time speed testing.</em></p>

<p>
  <a href="https://github.com/oryxcloudio/oryx-proxy/releases">
    <img src="https://img.shields.io/badge/DOWNLOAD-v3.3.3%20RELEASE-19E6D2?style=for-the-badge&logo=github&logoColor=040B16" alt="Download v3.3.3" />
  </a>
  <a href="https://t.me/Oryxpln">
    <img src="https://img.shields.io/badge/TELEGRAM-@ORYXPLN-27C8FF?style=for-the-badge&logo=telegram&logoColor=040B16" alt="Telegram" />
  </a>
  <a href="https://www.youtube.com/@OryxCloud">
    <img src="https://img.shields.io/badge/YOUTUBE-@ORYXCLOUD-FF0033?style=for-the-badge&logo=youtube&logoColor=white" alt="YouTube" />
  </a>
  <br />
  <img src="https://img.shields.io/badge/WINDOWS-v3.3.3%20C%2B%2B-0078D6?style=for-the-badge&logo=windows&logoColor=white" alt="Windows v3.3.3" />
  <img src="https://img.shields.io/badge/ANDROID-v3.3.3%20APK-3DDC84?style=for-the-badge&logo=android&logoColor=040B16" alt="Android v3.3.3" />
  <img src="https://img.shields.io/badge/LICENSE-MIT-7A5CFF?style=for-the-badge" alt="MIT License" />
</p>

<p>
  <a href="#راهنمای-فارسی"><strong>فارسی</strong></a> •
  <a href="#english-guide"><strong>English</strong></a> •
  <a href="README_RU.md"><strong>Русский</strong></a>
</p>

<br />

<img src="docs/showcase.svg" alt="Oryx Proxy Interface Showcase" width="100%" />

</div>

---

<div dir="rtl">

<h2 id="راهنمای-فارسی">راهنمای فارسی</h2>

<div align="center">
  <img src="docs/features-grid.svg" alt="Oryx Proxy Features" width="100%" />
</div>

<br />

### ویژگی‌های کلیدی

- **اسکن توربو و اتصال هوشمند (Smart Connect):** دریافت هم‌زمان پروکسی‌ها از چندین منبع زنده، حذف تکراری‌های هم‌سابنت (`/24`) و پینگ موازی با ۱۴ ورکر برای انتخاب سریع‌ترین سرور در کمترین زمان.
- **تشخیص خودکار Fake-TLS و درجه‌بندی سلامت (`A+` / `A` / `B`):** نمایش وضعیت واقعی هر پروکسی، نشانگر `Fake-TLS` و دسته‌بندی پروکسی‌های مناسب دانلود.
- **تست سرعت حرفه‌ای پروکسی (Speed Analyzer):** اندازه‌گیری دقیق میانگین پینگ، جیتر (نوسان)، پکت لاس، پایداری اتصال، نمودار زنده پینگ و **تخمین سرعت واقعی دانلود در تلگرام (MB/s)** به همراه محاسبه‌گر زمان دانلود فایل.
- **طراحی کیهانی و شخصی‌سازی کامل:** پس‌زمینه متحرک کهکشانی کم‌مصرف، ۴ تم نئونی (**Cyan / Violet / Emerald / Crimson**)، حالت تیره/روشن، نمای فشرده (Compact Mode) و پشتیبانی کامل از زبان‌های **فارسی (RTL)**، **انگلیسی** و **روسی**.
- **کد QR، لیست ذخیره‌ها و کش آفلاین:** اشتراک‌گذاری سریع پروکسی با کارت QR، ذخیره پروکسی‌های دلخواه، اسکن خودکار زمان‌بندی‌شده (Auto Scan) و دسترسی به پروکسی‌ها حتی هنگام قطعی منبع.
- **نسخه بومی و فوق‌سبک برای ویندوز و اندروید:** نسخه ویندوز ساخته‌شده با **C++17 / Win32** (با قابلیت اجرا در System Tray و استارتاپ ویندوز) و نسخه اندروید با **Kotlin / Jetpack Compose**.

---

### دانلود آخرین نسخه (`v3.3.3`)

آخرین نسخه **Oryx Proxy v3.3.3** را از صفحه [Releases](https://github.com/oryxcloudio/oryx-proxy/releases) دریافت کنید:

| پلتفرم | فایل نسخه `v3.3.3` | پوشه سورس |
|---|---|---|
| **ویندوز (PC)** | `OryxProxy-Windows-v3.3.3.exe` (پرتابل، بدون نیاز به نصب) | `Windows/` |
| **اندروید (Android 7+)** | `OryxProxy-Android-v3.3.3.apk` | `Android/` |

> **پروژه‌های دیگر Oryx Cloud:** نسخه ویندوز **Oryx VPN** را از [oryxcloudio/oryx-vpn](https://github.com/oryxcloudio/oryx-vpn) و نسخه اندروید آن را از [oryxcloudio/oryx-vpn-Android](https://github.com/oryxcloudio/oryx-vpn-Android) دریافت کنید.

<br />

<div align="center">
  <img src="docs/workflow-pipeline.svg" alt="Oryx Proxy Connection Pipeline" width="100%" />
</div>

<br />

### آموزش استفاده (مرحله به مرحله)

1. **اجرای برنامه:** در ویندوز فایل `OryxProxy-Windows-v3.3.3.exe` را اجرا کنید (یا در اندروید فایل `OryxProxy-Android-v3.3.3.apk` را نصب و باز کنید).
2. **اسکن خودکار پروکسی‌ها:** برنامه به محض اجرا به‌صورت خودکار جدیدترین پروکسی‌ها را دریافت کرده و پینگ آن‌ها را با موتور **Turbo Scan** بررسی می‌کند.
3. **اتصال یک‌کلیکی (Smart Connect):** از کارت بالای صفحه روی **Smart Connect** بزنید تا سریع‌ترین پروکسی (`A+`) مستقیماً در تلگرام شما باز و فعال شود؛ یا با دکمه **Next** به سرعت به پروکسی بعدی سوییچ کنید.
4. **تست سرعت دلخواه و QR:** از بخش تنظیمات وارد **Proxy Speed Test** شوید تا هر لینک `tg://` یا `server:port:secret` را دقیق تست کنید، یا روی دکمه **QR** هر کارت بزنید و پروکسی را با دوستانتان به اشتراک بگذارید.
5. **نکته Windows SmartScreen:** در ویندوز ممکن است در اولین اجرا هشدار SmartScreen نمایش داده شود؛ روی **More info** و سپس **Run anyway** کلیک کنید.

<br />

<div align="center">
  <img src="docs/support-banner.svg" alt="Support Oryx Cloud" width="100%" />
</div>

<br />

### حمایت مالی (Support)

تمام امکانات **Oryx Proxy** رایگان بوده، رایگان هست و رایگان خواهد بود. برای حمایت از توسعه مداوم پروژه می‌توانید از طریق شبکه‌های زیر کمک کنید:

| شبکه (Network) | آدرس کیف پول (Wallet Address) |
|---|---|
| **TRX (TRON / TRC20)** | `TRHTMgUp35azwYKB3HUfYSpUUWUZMeutgf` |
| **TON (GRAM)** | `UQA-cwhNE5ErWmnctjCF0ktdtZMM1PmK5m4v8fehWAkmgjkR` |

</div>

---

<h2 id="english-guide">English Guide</h2>

### Key Features

- **Turbo Scan & Smart Connect:** Fetches fresh MTProto proxies from multiple live feeds, deduplicates `/24` subnets, and runs a 14-worker parallel TCP ping scan to spotlight the fastest server (`A+`) for one-click Telegram connection.
- **Fake-TLS Detection & Health Grading:** Automatically identifies `Fake-TLS` / `DD` secrets, assigns live `A+` / `A` / `B` latency grades, and filters dead endpoints.
- **Built-in Proxy Speed Analyzer:** Measures average latency, jitter, packet loss, DNS lookup, stability percentage, live ping chart, and **estimated real Telegram download speed (MB/s)** with a file download time calculator.
- **Cosmic UI & Personalization:** Lightweight animated galaxy background, 4 neon accents (**Cyan / Violet / Emerald / Crimson**), Dark/Light/System themes, Compact Mode, and full **English, Persian (RTL), and Russian** localization.
- **QR Code Share, Favorites & Offline Cache:** Built-in ISO-18004 QR generator & shareable proxy cards, persistent favorites, configurable Auto Scan, and automatic local cache fallback.
- **Native Windows & Android Clients:** Zero-bloat **C++17 / Win32** Windows executable (with System Tray & Start with Windows) alongside a modern **Kotlin / Jetpack Compose** Android app.

### Download Latest Release (`v3.3.3`)

Grab the latest builds from the [Releases](https://github.com/oryxcloudio/oryx-proxy/releases) page:

| Platform | Release Binary (`v3.3.3`) | Source Directory |
|---|---|---|
| **Windows (PC)** | `OryxProxy-Windows-v3.3.3.exe` (Portable, no installation required) | `Windows/` |
| **Android (7.0+)** | `OryxProxy-Android-v3.3.3.apk` | `Android/` |

> **More from Oryx Cloud:** Check out [Oryx VPN (Windows)](https://github.com/oryxcloudio/oryx-vpn) and [Oryx VPN (Android)](https://github.com/oryxcloudio/oryx-vpn-Android).

### How to Use (Step-by-Step)

1. **Launch:** Run `OryxProxy-Windows-v3.3.3.exe` on Windows or install `OryxProxy-Android-v3.3.3.apk` on Android.
2. **Live Scan:** Oryx Proxy automatically fetches and pings proxies on startup, ranking the lowest-latency servers at the top.
3. **One-Click Connect:** Click **SMART CONNECT** on the top spotlight card to open the fastest proxy directly in Telegram (`tg://proxy`), or use **Next** to cycle through working servers.
4. **Speed Test & Share:** Open **Settings → Proxy Speed Test** to benchmark any `tg://` link or `server:port:secret`, or click **QR** on any card to share.
5. **Windows SmartScreen Note:** If Windows displays a SmartScreen prompt on first launch, click **More info → Run anyway**.

### Building from Source

- **Android:** Open `Android/` in **Android Studio**, allow Gradle to sync, and build via **Build → Generate App Bundles or APKs → Generate APKs** (or run `./gradlew assembleDebug` / `assembleRelease`).
- **Windows (PC):** Run `Windowsuild.bat` inside **Developer Command Prompt for Visual Studio** (or with **MinGW-w64 / MSYS2** in PATH). The compiled binary outputs to `Windowsuild\OryxProxy.exe`.

### License

Released under the [MIT License](LICENSE).
