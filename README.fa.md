<p align="center">
  <img src="docs/images/logo.png" alt="لوگوی TvEasy" width="96" />
</p>

<h1 align="center">TvEasy</h1>

<p align="center">
  <strong>نسخه v0.9</strong> — اپلیکیشن سبک، رایگان و بدون تبلیغ برای تماشای تلویزیون زنده، ورزش، کارتون، انیمه و فیلم روی <strong>اندروید تیوی</strong>، <strong>گوشی اندروید</strong>، <strong>ویندوز</strong>، <strong>Microsoft Store</strong> و <strong>تلویزیون هوشمند سامسونگ (Tizen)</strong>.
</p>

<p align="center">
  <strong>فارسی</strong> | <a href="README.md">English</a> | <a href="CHANGELOG.md">تغییرات نسخه‌ها (Patch Notes)</a>
</p>

<p align="center">
  <img src="docs/images/promo-hero.png" alt="بنر معرفی TvEasy" width="100%" />
</p>

---

<div dir="rtl">

## معرفی تصویری

</div>

<p align="center">
  <img src="docs/images/promo-live-tv.png" alt="پخش زنده چندسروره TvEasy" width="100%" />
</p>

<p align="center">
  <img src="docs/images/promo-android.png" alt="نسخه اندروید TvEasy" width="100%" />
</p>

<div dir="rtl">

## تصاویر برنامه (ویندوز و اندروید)

### دسکتاپ ویندوز
</div>

| تلویزیون زنده (فارسی — ۳ستونه) | فیلم و سریال (سوییچ `همه / ایرانی / خارجی`) |
| :---: | :---: |
| <img src="docs/images/desktop-tv-fa.png" alt="تلویزیون زنده ویندوز" width="100%" /> | <img src="docs/images/desktop-movies-en.png" alt="فیلم و سریال ویندوز" width="100%" /> |
| **ورزش زنده و فیلتر رشته** | **پلیر داخلی فیلم (`MovieLand` / نیم‌بها)** |
| <img src="docs/images/desktop-sports-en.png" alt="ورزش ویندوز" width="100%" /> | <img src="docs/images/desktop-vod-fa.png" alt="پلیر فیلم ویندوز" width="100%" /> |

<div dir="rtl">

### اندروید (گوشی و تیوی)
</div>

| تلویزیون زنده (فارسی) | تلویزیون زنده (انگلیسی) | فیلم و سریال | انتخاب سرور (`ایران *` / خارج) |
| :---: | :---: | :---: | :---: |
| <img src="docs/images/android-tv-list-fa.jpg" alt="تلویزیون اندروید فارسی" width="190" /> | <img src="docs/images/android-tv-list-en.jpg" alt="تلویزیون اندروید انگلیسی" width="190" /> | <img src="docs/images/android-movies-en.jpg" alt="فیلم اندروید" width="190" /> | <img src="docs/images/android-server-picker-fa.jpg" alt="انتخاب سرور فارسی" width="190" /> |

| پخش زنده ورزش (اندروید) | تغییر صدا و زیرنویس (پلیر VOD اندروید) |
| :---: | :---: |
| <img src="docs/images/android-player-live.jpg" alt="پخش زنده ورزش اندروید" width="420" /> | <img src="docs/images/android-player-vod.jpg" alt="صدا و زیرنویس اندروید" width="420" /> |

---

<div dir="rtl">

## امکانات کلیدی (`v0.8`)

- **اندروید تیوی، گوشی اندروید و ویندوز (`Setup`، `Portable` و `Microsoft Store .appx`)**
  - **اندروید تیوی (`tv`):** چیدمان آرام ۳ستونه مخصوص ریموت، انتقال **اندازه فونت به بالای تنظیمات** (رفع باگ `fontScale` اندروید ۸ + گزینه جدید **درشت ویژه تلویزیون ۱۴۵٪**)، موتور داخلی **`LibVLC 3.6.5`** و **تمام‌صفحه واقعی + نوار کنترل ویدیو** در پورتال‌های فیلم، ورزش و کارتون (`-10s`/`+10s`، پخش/توقف، بی‌صدا، انتخاب سرور و ارسال به پلیر داخلی).
  - **گوشی اندروید (`phone`):** رابط لمسی تمیز با رفع هم‌پوشانی نوار ناوبری سه‌دکمه‌ای و **حفظ حالت سایلنت گوشی** (وقتی گوشی بی‌صداست، هنگام باز کردن کانال یا فیلم صدای گوشی خودکار بالا نمی‌رود).
  - **ویندوز (`windows/`):** چیدمان مات ۳ستونه، لوگوی شفاف بدون پس‌زمینه، پرچم دایره‌ای تمام ۲۸ کشور، دراپ‌داون پرچم برای زبان، مینی‌پلیر شناور، دکمه تمام‌صفحه پورتال، تم تیره/روشن و عرضه در ۳ قالب: **نصبی (`Setup`)**، **پرتابل (`Portable`)** و **بسته مایکروسافت استور (`.appx`)**.
- **بهبود اتصال کانال‌های ماهواره‌ای روی اینترنت ایران**
  - پشتیبانی از **Multi-DoH** زنجیره‌ای (**Cloudflare ← Google ← Quad9**)، دور زدن DNS فیلترینگ ایران (`10.10.34.*`) و ترکیه (`195.175.254.2`).
  - بازگشت خودکار از `LibVLC` به `ExoPlayer` مجهز به DoH در صورت خطای همه سرورها، به‌روزرسانی میرورهای زنده **BBC Persian، ایران اینترنشنال، VOA، MBC Persia، Persiana Sport و GEM** (`329` سرور در `113` کانال) و نمایش راهنمای VPN/پروکسی در صورت فیلتر بودن سرور.
- **آرشیو `MovieLand` + `SweetFox`، سوییچ «همه / ایرانی / خارجی» و پخش تک‌استریم**
  - دکمه سه‌حالته **«همه / ایرانی / خارجی»** (پیش‌فرض: **همه**) پایین «باز کردن در مرورگر» در همه دسته‌بندی‌ها، ژانرها، جستجو و انیمیشن‌ها؛ ادغام بدون تکرار، نام فارسی + جستجوی دوزبانه، انتخاب سرور ایران (نیم‌بها `*`) یا خارج، و **توقف خودکار استریم قبلی** برای جلوگیری از دو صدای همزمان.
  - کنترل‌های کامل VOD: نوار جستجو (`Seekbar`)، `-10s`/`+10s`، توقف کامل، کیفیت واقعی (`Auto` و `240p` تا `1080p`)، سرعت پخش (`0.75x` تا `2x`)، تغییر صدا (دوبله فارسی / زبان اصلی) و زیرنویس HLS + `.srt`/`.vtt` محلی (ویندوز).
- **ورزش، کارتون، تب شخصی (`+`) و دانلود آفلاین**
  - آیکون توپ فوتبال برای ورزش، تب مجزای **کارتون** (زنده ۲۴/۷، کانال‌های کارتون، انیمیشن‌ها)، تب **`+` کانال‌های شخصی**، دانلود مستقیم/HLS (AES-128)، پشتیبانی از `IDM`/`FDM`/`ADM`/`1DM` و انتخاب پوشه دانلود.

## دانلود و انتشار نسخه‌ها (`v0.9` — ۱۲ فایل)

در بخش **Releases** گیتهاب، هر **۱۲ فایل** زیر را آپلود کنید:

- `releases/windows/TvEasy-Windows-v0.9-Setup.exe` ← **ویندوز ۶۴بیتی (نسخه نصبی Setup)**
- `releases/windows/TvEasy-Windows-v0.9-Portable.exe` ← **ویندوز ۶۴بیتی (پرتابل بدون نصب)**
- `releases/windows/TvEasy-Windows-v0.9-Portable.zip` ← **ویندوز پرتابل ZIP (مناسب Windows Defender)**
- `releases/windows/TvEasy-Windows-v0.9-Store.appx` ← **بسته مایکروسافت استور (`.appx` نسخه `0.9.0.0` شامل شبکه‌های رسمی رایگان FTA بدون ریسک کپی‌رایت)**
- `releases/windows/SHA256SUMS.txt` ← چک‌سام SHA-256 فایل‌های ویندوز
- `releases/samsung-tizen/TvEasy-Tizen-v0.9.wgt` ← **تلویزیون هوشمند سامسونگ (`Tizen 3.0–8.0+`)**
- `releases/android-tv/TvEasy-TV-v0.9.apk` ← **اندروید تیوی یونیورسال** (`arm64-v8a` + `armeabi-v7a`، بدون `x86`)
- `releases/android-tv/TvEasy-TV-v0.9_arm64.apk` ← **اندروید تیوی ۶۴بیتی** (`arm64-v8a`)
- `releases/android-tv/TvEasy-TV-v0.9_arm32.apk` ← **اندروید تیوی ۳۲بیتی** (`armeabi-v7a`)
- `releases/android-phone/TvEasy-Phone-v0.9.apk` ← **گوشی اندروید یونیورسال** (`arm64-v8a` + `armeabi-v7a`، بدون `x86`)
- `releases/android-phone/TvEasy-Phone-v0.9_arm64.apk` ← **گوشی اندروید ۶۴بیتی** (`arm64-v8a`)
- `releases/android-phone/TvEasy-Phone-v0.9_arm32.apk` ← **گوشی اندروید ۳۲بیتی** (`armeabi-v7a`)

## بیلد از سورس

### اندروید (JDK 21 و SDK 35)
</div>

```bash
./gradlew testTvDebugUnitTest testPhoneDebugUnitTest assembleTvRelease assemblePhoneRelease
```

<div dir="rtl">

### ویندوز و مایکروسافت استور (`windows/` — Node.js 20+)
</div>

```bash
cd windows
npm install
npm test
npm run build:win    # خروجی Setup و Portable
npm run build:store  # خروجی بسته .appx برای Microsoft Store
```

<div dir="rtl">

> **نکته انتشار در Microsoft Store:** پیش از آپلود فایل `.appx` در **Microsoft Partner Center**، مقادیر `build.appx.identityName`، `build.appx.publisher` و `build.appx.publisherDisplayName` را در فایل `windows/package.json` با مشخصات اختصاصی حساب خود جایگزین و بسته را با گواهی فروشگاه امضا کنید.

</div>
