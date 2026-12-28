<div dir="rtl">

# TvEasy (`v0.6`)

**فارسی** | [English](README.md) | [تغییرات نسخه‌ها (Patch Notes)](CHANGELOG.md)

اپلیکیشن سبک، بدون تبلیغ و متن‌باز برای **اندروید تیوی**، **گوشی اندروید** و **ویندوز (Liquid Glass)**. نسخه اندروید با **Kotlin، XML Views، Media3 ExoPlayer و LibVLC 3.6.5 داخلی** مخصوص تلویزیون‌های اندروید ۸ با رم پایین (**TELENOVA 40S8001 / TTX-V033**) و گوشی‌ها طراحی شده و نسخه ویندوز با **Electron و `hls.js`** و رابط شیشه‌ای **Liquid Glass** (حالت تیره و روشن) ساخته شده است.

## امکانات اصلی

- **سه پلتفرم کامل: اندروید تیوی، گوشی اندروید و ویندوز Liquid Glass (`v0.6`)**
  - **اندروید تیوی (`tv`):** چیدمان آرام ۳ستونه مخصوص ریموت D-Pad و موس مجازی کنترل.
  - **گوشی اندروید (`phone`):** رابط لمسی تمیز با رفع کامل هم‌پوشانی نوار ناوبری سه‌دکمه‌ای و بریدگی صفحه در اندروید ۱۵ (`v0.6`).
  - **ویندوز (`windows/`):** رابط بدون قاب **Liquid Glass** (شفافیت Acrylic در ویندوز ۱۱، هاله‌های نوری ملایم، `backdrop-filter: blur(28px)`)، تم تیره/روشن، دوزبانه فارسی (RTL) و انگلیسی (LTR)، پخش زنده با `hls.js`، بخش ورزش `PPV.ST`، بخش فیلم `SweetFox` با ۱۱ سرور، حالت مینی‌پلیر و مدیریت دانلود.
- **دانلود فیلم از وبسایت‌ها (`v0.6`)**
  - **اندروید:** دانلود مستقیم `.mp4` / `.mkv` / `.webm` با `DownloadManager` (بدون نیاز به دسترسی اضافی در اندروید ۸ و انتقال به `MediaStore` در اندروید ۱۰+) و دانلودر داخلی **HLS (`.m3u8`) با رمزگشایی AES-128**؛ پخش آفلاین از **فیلم و سریال ← دانلودها**.
  - **ویندوز:** رهگیری خودکار لینک‌های دانلود مرورگر (`will-download`) و دانلود استریم‌های `.m3u8` (تبدیل بی‌افت به `.mp4` با `ffmpeg` در صورت وجود)، نمایش سرعت و پیشرفت، لغو، باز کردن پوشه و پخش آفلاین.
- **موتور پخش `LibVLC 3.6.5` و رفع مشکل صدای تلویزیون (`v0.5`)**
  - ۵ موتور پخش قابل انتخاب (`LibVLC OpenSL ES` پیش‌فرض تلویزیون، `LibVLC AudioTrack`، `ExoPlayer TV PCM`، `ExoPlayer استاندارد` و `MediaPlayer سیستم`)، `AudioRouteFixer`، تست بوق ۴۴۰Hz و بهینه‌سازی WebView قدیمی (`Chrome 61`).
- **جداسازی ماهواره ایران و کانال‌های ملی + ۲۵ کانال اصلی**
  - نمایش جداگانه **ماهواره ایران (`IR_SAT`)** و **ایران ملی (`IR`)** با پرچم اصلی **شیر و خورشید**، ۲۵ کانال پرطرفدار در بالای لیست، سقف ۱۵ سرور و **۲۴ سرور زاپاس Filbox** بدون خطای لایسنس برای کانال‌های ترکیه.
- **آپدیت خودکار هوشمند**
  - نسخه اندروید هر ۶ ساعت `releases/latest` را بررسی می‌کند، فایل `.exe` ویندوز را نادیده می‌گیرد، در `v0.5+` فایل سبک‌تر `_arm64` / `_arm32` را انتخاب می‌کند و برای سازگاری با `v0.4.1` فایل Universal در ترتیب الفبایی GitHub همیشه اول است.

## دانلود و انتشار نسخه‌ها (`v0.6` — ۷ فایل)

در بخش **Releases** گیتهاب، هر **۷ فایل** زیر را آپلود کنید:

- `releases/android-tv/TvEasy-TV-v0.6.apk` ← **اندروید تیوی یونیورسال** (`arm64-v8a` + `armeabi-v7a`، بدون `x86` — **91.91 MB**)
- `releases/android-tv/TvEasy-TV-v0.6_arm64.apk` ← **اندروید تیوی ۶۴بیتی** (`arm64-v8a` — **54.01 MB**)
- `releases/android-tv/TvEasy-TV-v0.6_arm32.apk` ← **اندروید تیوی ۳۲بیتی** (`armeabi-v7a` — **41.91 MB**)
- `releases/android-phone/TvEasy-Phone-v0.6.apk` ← **گوشی اندروید یونیورسال** (`arm64-v8a` + `armeabi-v7a`، بدون `x86` — **91.91 MB**)
- `releases/android-phone/TvEasy-Phone-v0.6_arm64.apk` ← **گوشی اندروید ۶۴بیتی** (`arm64-v8a` — **54.01 MB**)
- `releases/android-phone/TvEasy-Phone-v0.6_arm32.apk` ← **گوشی اندروید ۳۲بیتی** (`armeabi-v7a` — **41.91 MB**)
- `releases/windows/TvEasy-Windows-v0.6-Portable.exe` ← **ویندوز ۶۴بیتی پرتابل (Liquid Glass)** (**77.09 MB**)

نام‌گذاری با زیرخط (`_arm64` / `_arm32`) باعث می‌شود کاراکتر `.` (کد 46) همیشه **قبل** از `_` (کد 95) مرتب شود تا آپدیتر `v0.4.1` همیشه نسخه امن یونیورسال را دانلود کند.

## بیلد از سورس

### اندروید (JDK 21 و SDK 35)
</div>

```bash
./gradlew testTvDebugUnitTest testPhoneDebugUnitTest assembleTvRelease assemblePhoneRelease
```

<div dir="rtl">

### ویندوز (`windows/` — Node.js 20+)
</div>

```bash
cd windows
npm install
npm test
npm run build:win
```

<div dir="rtl">
خروجی نهایی در مسیر `windows/dist/TvEasy-Windows-v0.6-Portable.exe` ایجاد می‌شود.
</div>
