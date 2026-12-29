# Changelog / تاریخچه تغییرات — TvEasy

[English README](README.md) | [راهنمای فارسی](README.fa.md)

---

## v0.9 (2026-12-29)

<div dir="rtl">

### فارسی (Patch Notes)
- **ادغام ۶۶ شبکه رسمی رایگان (FTA) در تمام نسخه‌ها + پنجره شبکه‌ای «+ افزودن کشور»:**
  - ادغام **۶۶ شبکه رسمی و رایگان عمومی** (`72` سرور از `22` کشور) نسخه Store در **ویندوز دسکتاپ، اندروید و سامسونگ تایزن** (`185` شبکه و `417` سرور در `24` کشور پیش‌بارگذاری‌شده).
  - جایگزینی گزینه **`شخصی`** در لیست کشورهای تلویزیون زنده با دکمه **`+ افزودن کشور`** که یک **پنجره شبکه‌ای قابل جستجو (تک‌انتخابی یا چندانتخابی)** باز می‌کند (`43` کشور در ویندوز/اندروید/تایزن و `16` کشور پیش‌فرض + `6` کشور رسمی قابل افزودن در نسخه Microsoft Store). در نسخه‌های غیراستور، کانال‌های کشورهای جدید خودکار همگام‌سازی می‌شوند.
- **بازگردانی فیلترها و مرتب‌سازی + ۱۰ قفسه طولانی و کارت پایان صف «مشاهده همه»:**
  - نمایش دائمی فیلتر **ژانر/دسته‌بندی**، منوی **مرتب‌سازی (`محبوب‌ترین` / `جدیدترین` / `برترین امتیاز`)** و سوئیچ **مبدا (`همه` / `ایرانی` / `خارجی`)** روی هر دو بخش **فیلم و سریال** و **کارتون/انیمه** با اعمال زنده روی قفسه‌ها.
  - گسترش هر دو بخش به **۱۰ قفسه عمودی** (`۱۰ تا ۱۲` پوستر در هر ردیف) همراه با کارت **«مشاهده همه»** در انتهای هر ردیف افقی که با نزدیک شدن به پایان اسکرول، هم‌زمان با محو شدن دکمه گوشه بالای سکشن، نرم و روان ظاهر می‌شود.
- **اصلاح بارگذاری پوسترها و بنر فیلم/سریال (ویندوز و اندروید) + رفع ایراد چیدمان:**
  - رفع مشکل خطای `404` دامنه‌های `cdn*.movieland.af` با اولویت‌دهی به تصاویر سالم **`TMDB` / `Kitsu`** در ادغام کاتالوگ و **غنی‌سازی خودکار پوستر و بنر پس‌زمینه از TMDB** (شامل جستجوی فارسی `fa-IR` با فیلتر سخت‌گیرانه `original_language=fa` و نرمال‌سازی حروف فارسی/عربی برای عناوین ایرانی؛ رفع نمایش پوسترهای نامربوط خارجی مانند `استخر`، `تاکسی` و `خواب نما`)، همراه با کارت جایگزین شیک برای عناوین بدون تصویر در TMDB.
  - اصلاح باگ کش‌آمدگی عرض کارت‌های دارای عنوان طولانی در قفسه‌های ویندوز (`148px` ثابت)، مخفی‌سازی فلش‌های اسکرول در ردیف‌های کم‌تعداد و دو‌ردیفه کردن نوار فیلتر/مرتب‌سازی بخش فیلم در گوشی اندروید تا دکمه `فیلم` بریده نشود.
- **منوی پایین مات گوشی اندروید و فیلترهای تک‌ردیفه کپسولی:**
  - تغییر رنگ کپسول پایین گوشی اندروید از بنفش به **رنگ مات هماهنگ با تم تیره (`#161C28`) و روشن (`#FFFFFF`) اپ** (فقط آیکون، بدون متن) با **نقطه آبی دقیقاً وسط زیر آیکون فعال** (ریل کناری تلویزیون دست‌نخورده).
  - جایگزینی ردیف‌های شلوغ فیلتر در بخش **فیلم** و **کارتون/انیمه** اندروید با **یک ردیف فشرده و مرتب از دکمه‌های کشویی مات (`▾`)** (`نوع` / `مرتب‌سازی` / `ژانر` / `مبدا`).
- **بازطراحی لیست تک‌ستونه تنظیمات (ویندوز، استور، اندروید و تایزن):**
  - تبدیل صفحه تنظیمات از حالت شبکه‌ای به **منوی کناری دسته‌بندی‌شده + لیست تک‌ستونه منظم** با جداکننده‌های ظریف و دراپ‌داون‌ها، فیلدها، دکمه‌ها و سوئیچ‌های کپسولی مدرن (به‌همراه به‌روزرسانی **`TvEasy-Tizen-v0.9.wgt`** با همین طراحی، پنجره شبکه‌ای `+ افزودن کشور` و ۱۸۵ شبکه ادغام‌شده).
- **بازطراحی سینمایی بخش ورزش (Desktop & Android):**
  - افزودن **بنر اسلایدشو مسابقات ورزشی (Sports Hero Banner Carousel)** با لوگوی رسمی تیم‌ها، نشان لیگ، ساعت شروع/برچسب `• زنده`، نتیجه و دکمه‌های قابل کلیک شبکه‌های پخش‌کننده.
  - افزودن **قفسه‌های افقی ورزشی** در دسکتاپ (`مسابقات ویژه فوتبال`، `رویدادهای زنده ورزشی`، `آپارات اسپرت و آنتن نیم‌بها` با تصویر پیش‌نمایش و فیلتر دقیق‌تر، `کانال‌های زنده ورزشی` و `بسکتبال NBA و UFC`) به‌همراه وضعیت خالی هوشمند در حالت `زنده` با دکمه‌های سریع نمایش همه مسابقات یا رفتن به کانال‌های ورزشی.
- **طراحی ترکیبی یکپارچه Filimo × TvEasy و قفسه‌های طولانی شبیه Netflix:**
  - گسترش ویترین فیلم و سریال به **۹ تا ۱۰ قفسه افقی** (`ادامه تماشا`، `ترندهای روز`، `فیلم‌های برگزیده`، `سریال‌های برگزیده`، `سینما و سریال ایرانی`، `دوبله فارسی`، `اکشن و هیجان‌انگیز`، `کمدی و خانوادگی`، `علمی‌تخیلی و درام`، `برترین امتیازها`) و بخش کارتون/انیمه به **۵ قفسه** با فلش‌های اسکرول **`‹` / `›`** روی هاور و کارت جایگزین شیک برای پوسترهای ناموجود.
  - نوار ابزار نیمه‌شفاف و یکپارچه با تب‌ها و چیپ‌های کپسولی (با حفظ کامل ساختار نوارهای جستجو) و بهینه‌سازی کنتراست تم روشن و تیره.
- **بازطراحی گوشی اندروید (الهام‌گرفته از Netflix App Redesign):**
  - تبدیل منوی پایین گوشی به **نوار کپسولی شناور و گرد با پس‌زمینه نیمه‌شفاف شیشه‌ای** (با رعایت کامل حاشیه دکمه‌های ناوبری سیستم و بدون تغییر در ریل کناری تلویزیون) و فاصله امن `96dp` در انتهای تمام لیست‌ها.
  - افزودن **بنر سینمایی بلند + قفسه‌های افقی پوستر** در بخش فیلم، کارتون و انیمه و **کارت ویژه مسابقه با لوگوی تیم‌ها** در بخش ورزش گوشی.
- **طراحی سینمایی جدید برای فیلم، سریال، کارتون و انیمه (الهام‌گرفته از Stremio):**
  - افزودن **بنر اسلایدشو (Hero Banner Carousel)** با دکمه پخش، دانلود، نقطه‌های ناوبری، مکث و جابجایی خودکار، همراه با **قفسه‌های افقی پوستر** (`ادامه تماشا`، `فیلم‌های برگزیده`، `سریال‌های برگزیده`، `سینمای ایران` و `دوبله فارسی`) در دسکتاپ و هدر سینمایی در اندروید.
  - اصلاح تداخل کنترل‌های اسلایدر در حالت فارسی (RTL) و انتقال کامل دکمه‌های ناوبری بنر به سمت مقابل دکمه پخش.
- **جستجوی سریع با ضربدر پاک‌کردن (`✕`) و رفرش خودکار زنده:**
  - افزودن دکمه **`✕`** به تمام نوارهای جستجو در دسکتاپ و اندروید؛ با تایپ به‌صورت خودکار (Debounce) نتایج بروز می‌شوند و با پاک کردن کامل، صفحه خودکار به ویترین خانه برمی‌گردد.
- **تقویت مسدودکننده تبلیغات (Ad-Blocker) و کاهش حساسیت Windows Defender:**
  - گسترش لیست دامنه‌های تبلیغاتی، پاپ‌آندر و تله‌های کلیک شفاف در اندروید و ویندوز + افزودن نسخه **`TvEasy-Windows-v0.9-Portable.zip`** (بدون پکر SFX) و **`SHA256SUMS.txt`** در کنار `Setup.exe`، `Portable.exe` و نسخه امضاشده **Microsoft Store (`.appx` v0.9.0.0)**.
- **انتخابگر و سوییچر فصل و قسمت داخل پلیر سریال (اندروید و ویندوز):**
  - افزودن کنترل‌های فشرده **`‹  [S1 ▾]  [E2 ▾]  ›`** داخل پلیر ویدیو (`#vodOverlay` و `#portalOverlay` در ویندوز، و `PlayerActivity` / `WebPortalActivity` در اندروید) برای تعویض مستقیم فصل و قسمت بدون بستن و باز کردن مجدد سریال.
- **افزایش سرعت بازشدن تب‌ها (TTL Cache و Prefetch پس‌زمینه):**
  - افزودن کش حافظه ۵ تا ۱۰ دقیقه‌ای و تایم‌اوت کوتاه‌تر (`4.5s`) در ویندوز و اندروید برای **برنامه ورزشی (ESPN)**، **انیمه (Kitsu)**، **آپارات/آنتن** و **کاتالوگ فیلم**، به‌همراه Prefetch غیرمسدودکننده پس از بالا آمدن برنامه دسکتاپ تا تب‌ها تقریباً آنی باز شوند، و رمزگشایی کاراکترهای HTML (`&ndash;` / `&zwnj;`) در عناوین آپارات.
- **افزودن شبکه‌های رسمی و رایگان (FTA) به نسخه Microsoft Store بدون ریسک DMCA:**
  - افزودن **`store_channels.json`** شامل **۶۶ شبکه رسمی و رایگان عمومی** از **۲۲ کشور** (از جمله **IRIB TV1–5، ورزش، پویا، نسیم، نمایش، مستند، خبر، iFilm، Press TV، ایران اینترنشنال، VOA Persian و شبکه‌های رسمی Persiana** به‌همراه `TRT`، `NASA TV`، `ABC News Live`، `DW`، `France 24`، `Sky News Arabia`، `Al Jazeera AR`، `Rai 1`، `NHK World`، `Arirang`، `TV Brasil`، `WION`، `Rudaw`، `RTA Afghanistan` و...) بدون هیچ لینک فیلم/سریال کپی‌رایت‌شده یا ری‌استریم غیرمجاز (`BAD_FILES=0`، `BAD_DOMAINS=0`).
- **پولیش دکمه‌ها و راستی‌آزمایی ۴حالته (`Dark/Light × EN/FA`):**
  - هماهنگ‌سازی فونت، حاشیه، فوکوس و کنتراست تمام دکمه‌ها و چیپ‌ها در تم تیره و روشن و هر دو جهت `RTL`/`LTR` به‌همراه بروزرسانی آنی بنر و قفسه‌ها هنگام تغییر زبان.
- **اسلایدر اندازه فونت دلخواه و پریست‌های ۲۵ درصدی:**
  - افزودن پریست‌های **`75%`، `100%`، `125%`، `150%` و `175%`** همراه با **اسلایدر دقیق `60%` تا `200%` (گام ۵٪)** در دسکتاپ، نسخه Store و اندروید.
- **برنامه زنده مسابقات ورزشی (ESPN)، آپارات اسپرت و آنتن، و سرورهای جدید:**
  - افزودن تب **«برنامه بازی‌ها»** در بخش ورزش با دریافت آنلاین جدول بازی‌ها و نتایج زنده از **ESPN** (لیگ برتر، لالیگا، سری آ، بوندسلیگا، لیگ ۱، لیگ قهرمانان، سوپرلیگ ترکیه، عربستان، NBA و UFC) همراه با دکمه‌های قابل کلیک شبکه‌های پخش‌کننده.
  - افزودن تب **«آپارات و آنتن»** شامل پورتال **انتخاب گزارشگر** و استریم‌های زنده آپارات (نیم‌بها `*` داخل ایران) به همراه اعلان شفاف محدودیت IP آپارات اسپرت از خارج ایران و دکمه‌های جایگزین (`IRIB TV3`، `IRIB Varzesh`، `Persiana Sport`، `beIN SPORTS`).
  - افزودن سرورهای پشتیبان جدید برای **آمریکا، بریتانیا، آلمان، فرانسه، ایتالیا، اسپانیا، کانادا، ورزش جهانی** (`beIN SPORTS XTRA`، `CBS Sports`، `DAZN`، `A Spor`، `A Sports`، `Al Iraqia Sport`، `ESPN 2`) و **ورزش/کودک نیم‌بها ایران** (`185` کانال / `417` سرور).
- **انیمه (`Kitsu API`)، پاک‌سازی کانال‌های کارتون و یادداشت کشورهای ثالث:**
  - افزودن تب **«انیمه»** در بخش کارتون با لیست‌های `Trending` و `Top Airing` از **Kitsu API** و پالایش کانال‌های کارتون از لینک‌های غیرقابل‌پخش.
  - افزودن یادداشت `*` برای کشورهای ثالث غیرپیش‌بارگذاری‌شده جهت رفرش دستی توسط کاربر.
- **تغییر اندازه ستون‌های خانه (دسکتاپ)، پرچم‌های اصلاح‌شده و GitHub M3U:**
  - قابلیت **تغییر اندازه با درگ (Resize)** ستون‌های تلویزیون زنده در دسکتاپ و نسخه Store (ذخیره در حافظه + دابل‌کلیک برای بازنشانی).
  - طراحی مجدد پرچم **عراق (`IQ`)**، **عربستان (`SA`)** و **افغانستان (`AF`)** بر اساس پرچم اصلی در تمام پلتفرم‌ها.
  - بازطراحی تب **کانال‌های شخصی (`+`)** با چیدمان مشابه خانه + **پشتیبانی خودکار از لینک‌های GitHub** (`blob` ← `raw` و کشف خودکار `.m3u/.m3u8` از ریپوها).
- **نسخه جدید تلویزیون هوشمند سامسونگ (`Samsung Tizen .wgt`):**
  - انتشار **`TvEasy-Tizen-v0.9.wgt`** سازگار با Tizen 3.0 تا 8.0+ (کدنویسی ES5، دیکودر سخت‌افزاری `AVPlay` + جایگزین `hls.js`، پشتیبانی کامل از کنترل سامسونگ، برنامه بازی‌ها و لینک GitHub / M3U).

</div>

<div dir="ltr">

### English (Patch Notes)
- **Merged 66 Official FTA Channels Across All Platforms + Searchable `+ Add Country` Grid Modal:**
  - Merged all **66 official free-to-air channels** (`72` servers across `22` countries) from the Store catalog into **Windows Desktop, Android, and Samsung Tizen** (`185` starter channels / `417` servers across `24` preloaded countries).
  - Replaced `Custom` (`شخصی`) in the Live TV country strip with **`+ Add Country`**, opening a **searchable single/multi-select Grid modal** (`43` countries on Desktop/Android/Tizen; `16` pinned default + `6` optional official FTA countries in Microsoft Store). Non-Store editions auto-sync channels for newly enabled countries.
- **Restored Filters & Sorting + 10 Vertical Shelves & Morphing `Show All` End Card:**
  - Restored always-visible **Genre/Category**, **Sort (`Popular / Newest / Top Rated`)**, and **Origin (`All / Iranian / Foreign`)** controls on BOTH **Movies & Series** and **Cartoons/Anime**, live-filtering and sorting shelves.
  - Expanded both showcases to **10 vertical shelves** (`10–12` posters per row) with a trailing **`Show All` placeholder card** that smoothly transitions into focus as the header opposite-corner `Show All ›` fades and slides out near the end of horizontal scroll.
- **Fixed Broken Movie/Series Posters & Hero Banners (Windows & Android) + Layout Fixes:**
  - Fixed HTTP `404` poster failures from `cdn*.movieland.af` by prioritizing reliable **`TMDB` / `Kitsu`** artwork during catalog merging and adding **automatic cached TMDB poster/backdrop enrichment** (using Persian `fa-IR` search with strict `original_language=fa` filtering and Persian/Arabic normalization for Iranian titles, eliminating wrong foreign posters like `Swimming Pool`, `Taxi`, and `The Dreamer`), with clean styled title fallbacks for titles absent from TMDB.
  - Fixed wide-title shelf card expansion on Windows (`148px` fixed width), hid shelf scroll arrows when rows don't overflow, and split the Android Phone Movies filter/sort bar into 2 compact rows so chips never clip.
- **Matte Theme-Matched Android Phone Bottom Pill & Compact Dropdown Filters:**
  - Updated the unified icon-only Android Phone bottom pill from purple to **matte colors matching TvEasy's Dark (`#161C28`) and Light (`#FFFFFF`) themes** with zero text labels and a precisely centered **accent dot** beneath the active icon (Android TV left rail untouched).
  - Replaced multi-row chip filters in Android **Movies** and **Cartoons/Anime** with a **single compact row of matte dropdown pills (`▾`)** (`Type` / `Sort` / `Genre` / `Origin`).
- **Single-Column Categorized Settings Overhaul (All Platforms incl. Tizen):**
  - Replaced the 2-column Settings grid with a clean **vertical category sidebar + single-column hairline-divided list** featuring rounded pill dropdowns, inputs, buttons, and modern switches across **Windows Desktop, Microsoft Store, Android, and Samsung Tizen** (`TvEasy-Tizen-v0.9.wgt` rebuilt with the new Settings, `+ Add Country` Grid modal, and 185 starter channels).
- **Cinematic Sports Redesign (Windows Desktop & Android):**
  - Added a **Sports Hero Banner Carousel** featuring team crests inside crisp high-contrast emblem badges, league pill, kickoff / `• LIVE` badge, live score, and clickable broadcaster CTAs.
  - Added **5 horizontal Sports shelves** on Desktop (`Featured Football Matches`, `Live Sports Events`, `Aparat Sport & Anten` with tighter sport keyword filtering & studio thumbnails, `Live Sports TV Channels`, and `NBA & UFC / Combat`) plus a helpful empty `LIVE` state with 1-click **Show All Matches** and **Sports TV Channels** actions.
- **Seamless Filimo × TvEasy UI & Longer Netflix-Style Shelves:**
  - Expanded Movies & Series Showcase to **9–10 horizontal shelves** (`Continue Watching`, `Trending Now`, `Featured Movies`, `Featured Series`, `Iranian Cinema & Series`, `Persian Dubbed`, `Action & Thriller`, `Comedy & Family`, `Sci-Fi & Drama`, `Top Rated`) and Cartoons/Anime to **5 shelves** with hover **`‹` / `›`** carousel scroll arrows and styled fallback cards for missing posters.
  - Updated toolbars, segmented tabs, and filter pills to a seamless translucent Filimo × TvEasy hybrid style (**keeping all search bars untouched**) verified across Dark/Light × EN/FA (`0` errors).
- **Android Phone Redesign (Netflix App Redesign Inspired):**
  - Replaced the docked phone bottom bar with a **floating, rounded, frosted translucent pill navigation bar** (respecting system bar insets, leaving Android TV's left rail untouched) with `96dp` bottom scroll clearance across all tabs.
  - Added a **tall cinematic Hero banner + horizontal poster shelves** for Movies, Cartoons & Anime on Phone, plus a **featured matchup Hero card with team crests** and upgraded match cards on Sports.
- **Cinematic Hero Carousel & Poster Shelves (Movies, Series, Cartoons & Anime):**
  - Added a **Stremio-style Hero Banner Carousel** (Watch, Download, dots, Prev/Next, Pause, auto-advance) and **horizontal poster shelves** (`Continue Watching`, `Featured Movies`, `Featured Series`, `Iranian Cinema`, `Persian Dubbed`) on Windows Desktop, plus a featured Hero banner on Android.
  - Fixed RTL hero carousel controls overlapping the Watch button by explicitly anchoring `.hero-controls` to the opposite inline edge.
- **Search Clear (`✕`) + Debounced Live Auto-Refresh:**
  - Added `✕` clear buttons across Desktop and Android search inputs with debounced live filtering and automatic return to Home/Showcase when cleared.
- **Stronger Ad-Blocker & Windows Defender Mitigation:**
  - Expanded blocked ad/popunder/gambling hosts & cosmetic click-trap removal on Android and Windows portals, switched Windows builds to `asInvoker`, and added **`TvEasy-Windows-v0.9-Portable.zip`** + **`SHA256SUMS.txt`** alongside `Setup.exe`, `Portable.exe`, and the DMCA-safe **Microsoft Store (`.appx` v0.9.0.0)**.
- **In-Player Season & Episode Selector / Switcher (Windows & Android):**
  - Added compact inline **`‹  [S1 ▾]  [E2 ▾]  ›`** controls inside both Windows players (`#vodOverlay` & `#portalOverlay`) and Android players (`PlayerActivity` & `WebPortalActivity`) so users can switch seasons/episodes seamlessly without closing and reopening a series.
- **Faster Tab Loading (TTL Caching & Background Prefetch):**
  - Added 5–10 minute in-memory TTL caches and tighter timeouts (`4.5s`) across Windows & Android for **ESPN Schedule**, **Kitsu Anime**, **Aparat/Anten**, and **Movies Catalog**, plus non-blocking background prefetch on Desktop startup and HTML entity decoding (`&ndash;`, `&zwnj;`) on Aparat titles.
- **Official DMCA-Safe Free-to-Air (FTA) Channels in Microsoft Store Edition:**
  - Bundled **`store_channels.json`** with verified official first-party/public broadcasters across **22 countries** (66 channels total, including **Iran** `IRIB TV1–5`, `Varzesh`, `Pooya`, `iFilm`, `Press TV`, `Iran International`, `VOA Persian`, official `Persiana`, plus `TRT`, `NASA TV`, `ABC News Live`, `DW`, `France 24`, `Al Jazeera AR`, `Sky News Arabia`, `Rai 1`, `NHK World`, `Arirang`, `TV Brasil`, `WION`, `Rudaw`, `RTA Afghanistan`, etc.) — strictly zero pirated restreams, movies, or PPV embeds (`BAD_FILES=0`, `BAD_DOMAINS=0`).
- **Button Polish & 4-Matrix Theme × Language Verification:**
  - Unified button heights, focus-visible rings, disabled states, Light Mode shadows/contrast, and instant dynamic tab re-rendering when switching between Dark/Light and English/Persian (`RTL`/`LTR`).
- **25% Font Presets + Custom `60%–200%` Slider:**
  - Added `75%`, `100%`, `125%`, `150%`, and `175%` presets plus a smooth **5%-step custom slider (`60%–200%`)** on Desktop, Store, and Android.
- **Live ESPN Sports Schedule, Aparat Sport / Anten & Expanded Servers:**
  - Added **Schedule & TV** sub-tab pulling live fixtures, scores, and clickable broadcaster pills from ESPN (`Premier League`, `La Liga`, `Serie A`, `Bundesliga`, `Ligue 1`, `Champions League`, `Süper Lig`, `Saudi Pro League`, `NBA`, `UFC`).
  - Added **Aparat & Anten** sub-tab with commentator-selection portals and live Aparat sport streams (Iran half-price `*`), plus honest geo-block notice outside Iran with one-click fallback buttons (`IRIB TV3`, `IRIB Varzesh`, `Persiana Sport`, `beIN SPORTS`).
  - Expanded backup servers across `US`, `UK`, `DE`, `FR`, `IT`, `ES`, `CA`, global sports, and Iran domestic sports/kids (**185 channels / 417 servers**).
- **Kitsu Anime Tab, Curated Cartoons & Third-Country Note:**
  - Added **Anime** (`Trending` + `Top Airing`) powered by **Kitsu API**, filtered broken Cartoon TV clutter, and added a `*Note` prompt on non-preloaded third-country lists.
- **Resizable Live TV Columns (Desktop), Fixed Flags & GitHub M3U Auto-Importer:**
  - Added draggable RTL/LTR-aware Live TV column resizers (`localStorage` + double-click reset) on Desktop & Store.
  - Replaced `IQ`, `SA`, and `AF` flags with authentic designs across all platforms.
  - Redesigned the **`+` Custom Channels** tab into a Home-style layout with **automatic GitHub M3U discovery & `blob`→`raw` rewriting**.
- **New Samsung Smart TV Edition (`Tizen .wgt`):**
  - Added ES5-compatible **`TvEasy-Tizen-v0.9.wgt`** (`Tizen 3.0–8.0+`) featuring `webapis.avplay` hardware playback + `hls.js` fallback, Samsung remote keys, ESPN sports schedule, GitHub/M3U support, and bilingual settings.

</div>

---

## v0.8 (2026-12-29)

<div dir="rtl">

### فارسی (Patch Notes)
- **بهبود اتصال کانال‌های ماهواره‌ای روی اینترنت ایران:**
  - افزودن **Multi-DoH زنجیره‌ای** (**Cloudflare ← Google ← Quad9**) و شناسایی/دور زدن DNS فیلترینگ ایران (`10.10.34.*`).
  - بازگشت خودکار از `LibVLC` به **`ExoPlayer` مجهز به DoH** در صورت خطای همه سرورها و ارسال `:http-proxy` به `LibVLC` در صورت تنظیم پروکسی HTTP.
  - به‌روزرسانی و افزودن میرورهای تازه تست‌شده (`329` سرور در `113` کانال) برای **BBC Persian** (اولویت‌بندی ۴ لینک HLS پیش از MPD)، **Iran International** (CloudFront و CDN77)، **VOA Persian** (WNS)، **MBC Persia**، **Persiana Sport** و **۸ شبکه GEM** روی `adabmedia.com`؛ همراه با پیام راهنمای واضح برای شبکه‌های فیلترشده توسط ISP (نیاز به VPN/پروکسی در صورت مسدودی DPI).
- **تمام‌صفحه واقعی و نوار کنترل ویدیوی تلویزیون برای فیلم، ورزش و کارتون (`WebPortalActivity` و ویندوز):**
  - افزودن دکمه **تمام‌صفحه (`⛶`)**، ورود خودکار به تمام‌صفحه روی تلویزیون در صفحات iframe، و **نوار کنترل کامل سازگار با ریموت TV** (پخش/توقف، `-10s`/`+10s` در حالت VOD، قطع/وصل صدا، **منوی انتخاب سرور**، انتقال به پلیر داخلی با حفظ `EXTRA_IS_VOD`، دانلود و خروج از تمام‌صفحه با دکمه `Back`).
  - افزودن دکمه **تمام‌صفحه** به پنجره پورتال ویندوز (`#portalFullscreen`).
- **اصلاح و برجسته‌سازی تنظیم اندازه فونت در تلویزیون (و اندروید ۸):**
  - انتقال بخش **ظاهر و زبان (اندازه فونت، تم و زبان)** به **بالاترین ردیف تنظیمات** برای دسترسی سریع با ۱ تا ۲ دکمه ریموت.
  - رفع باگ بازنشانی `fontScale` در AppCompat روی **اندروید ۸** با پیاده‌سازی `applyOverrideConfiguration` در `BaseActivity` و افزودن گزینه جدید **«درشت ویژه تلویزیون (۱۴۵٪)»**.
- **حفظ حالت سایلنت گوشی و اصلاح برچسب زیرنویس:**
  - در نسخه گوشی اندروید، دیگر با باز کردن کانال یا فیلم در حالت بی‌صدا (`Mute/Silent`)، برنامه به‌صورت خودکار صدای دستگاه را وصل یا زیاد نمی‌کند (منطق رفع سکوت فقط برای تلویزیون حفظ شد).
  - نمایش برچسب **«فارسی» / «Persian»** برای زیرنویس به‌جای «Persian (Dub)».
- **بسته نصب Microsoft Store (`.appx`) و ویترین گرافیکی جدید گیتهاب:**
  - افزودن پیکربندی و اسکریپت `npm run build:store` همراه با ۵ آیکون استاندارد Tile برای تولید بسته `TvEasy-Windows-v0.8-Store.appx`.
  - افزودن **لوگوی شفاف `TvEasy`** به ابتدای ریپو، **۳ بنر تبلیغاتی حرفه‌ای `1920×1080`** و **گالری اسکرین‌شات‌های واقعی ویندوز و اندروید** در `docs/images/`، `README.md` و `README.fa.md`.

</div>

<div dir="ltr">

### English (Patch Notes)
- **Iran IP Satellite Connectivity Fixes:**
  - Added chained **Multi-DoH** DNS fallback (**Cloudflare → Google → Quad9**) and automatic **Iran ISP DNS sinkhole bypass (`10.10.34.*`)**.
  - Added automatic **LibVLC → DoH-protected ExoPlayer** fallback when all servers fail, HTTP proxy forwarding (`:http-proxy`) into LibVLC, and clearer ISP-filtering guidance when satellite channels are blocked by DPI/SNI inside Iran.
  - Refreshed verified HTTP-200 mirrors (`113` channels, **`329` servers**): **BBC Persian** (4 HLS streams prioritized ahead of `.mpd`), **Iran International** (CloudFront + CDN77), **VOA Persian** (WNS + Akamai master), **MBC Persia**, **Persiana Sport**, and **8 GEM channels** (`adabmedia.com`).
- **True Fullscreen & TV Remote Video Controls for Movies, Sports & Cartoons:**
  - Added **Fullscreen toggle (`⛶`)**, TV auto-fullscreen for embedded portals, and a full **D-Pad video control HUD** in `WebPortalActivity` (Play/Pause, `-10s`/`+10s` in VOD mode, Mute with system fallback, Server Picker dialog, Native Player handoff preserving `EXTRA_IS_VOD`, Download, External Player, and clean `Back` exit).
  - Added **Fullscreen** button (`#portalFullscreen`) to the Windows Desktop web portal bar.
- **TV Font Size Promoted & Android 8 `fontScale` Fix:**
  - Moved **Appearance & Language (`Font Size`, `Theme`, `Language`)** to the **very top of Settings** for immediate TV D-Pad access.
  - Fixed Android 8 AppCompat resetting `fontScale` by overriding `applyOverrideConfiguration` in `BaseActivity`, widened scale support to `1.50f`, and added the **TV Jumbo (145%)** preset.
- **Silent-Phone Volume Protection & Subtitle Label Fix:**
  - `AudioRouteFixer` now restricts automatic unmute / volume raise strictly to **Android TV** — opening channels or movies on a muted/silent **phone** no longer turns volume up automatically.
  - Fixed subtitle track labels to display **Persian** / **فارسی** instead of **Persian (Dub)**.
- **Microsoft Store `.appx` Package & New GitHub Showcase Gallery:**
  - Added `build.appx` config, 5 Store tile PNGs (`windows/build/appx/`), and `npm run build:store` producing `TvEasy-Windows-v0.8-Store.appx`.
  - Added transparent **TvEasy logo**, **3 studio 1920×1080 promo banners**, and **real Windows + Android screenshot galleries** inside `docs/images/`, `README.md`, and `README.fa.md`.

</div>

---

## v0.7 (2026-12-29)

<div dir="rtl">

### فارسی (Patch Notes)
- **لوگو و هویت بصری جدید (`TvEasy` V-Antenna):**
  - جایگزینی آیکون و بنرهای قبلی با لوگوی جدید تلویزیون آنتن‌دار V و دکمه پخش آبی با پس‌زمینه کاملاً شفاف در **اندروید تیوی، گوشی اندروید، ویندوز و وب‌سایت** (همراه با آیکون ۶سایزه `icon.ico`، بنر Leanback تلویزیون و پس‌زمینه موجی مات).
- **یکپارچه‌سازی `movieland.af`، آرشیو ایرانی، دوبله فارسی و تغییر صدا/زیرنویس (اندروید و ویندوز):**
  - جایگزینی تب مجزای «ایرانی» با **دکمه سه‌حالته «همه / ایرانی / خارجی»** (پیش‌فرض: **همه**) در سمت چپ نوار فیلتر و پایین «باز کردن در مرورگر» در بخش‌های فیلم/سریال و انیمیشن‌ها (کاربردی روی همه دسته‌بندی‌ها، ژانرها و جستجو) و **ادغام بدون تکرار (`0 duplicate`)** بین `movieland.af` و `sweetfox.st`.
  - نمایش **نام فارسی فیلم و سریال‌ها** در حالت زبان فارسی (`fa`) همراه با کارکرد همزمان **جستجوی انگلیسی و فارسی** (مثلاً جستجوی `inception` نمایش «تلقین» و جستجوی «زخم کاری» نمایش سریال).
  - هنگام انتخاب پخش یا دانلود، کاربر بین **«سرور ایران (MovieLand)»** (دارای پرچم ایران و نشان نیم‌بها `*`) و **«سرور خارج (SweetFox)»** انتخاب می‌کند.
  - پخش مستقیم استریم‌های HLS دوزبانه از `cdn1.movieland.af` همراه با **منوی تغییر صدا (دوبله فارسی / زبان اصلی)** و **زیرنویس** در ویندوز و اندروید (`ExoPlayer` و `LibVLC`).
  - افزودن نشان `DUAL` / `DUB` / `IR` روی پوستر فیلم و سریال‌ها و اصلاح برچسب پلیر ویندوز به `MOVIE` در زمان پخش فیلم.
- **سرورهای پشتیبان جدید برای همه کانال‌ها و همه ۲۸ کشور:**
  - گسترش فایل داخلی `starter_channels.json` از `129` به **`305` سرور** (`+176` آینه پشتیبان زنده و سرورهای داخلی نیم‌بها) در `105` کانال.
  - افزودن منابع پشتیبان جدید (`shayanline/iptv-iran`، `McRizzz/German-Turkish-iptv-playlist` و `Free-TV/IPTV`) به لیست منابع همه ۲۸ کشور و ورزش جهانی.
- **اولویت‌بندی و نمایش سرورهای نیم‌بها (پرچم ایران `*`) در تمام بخش‌ها:**
  - افزودن گزینه **«اولویت با سرورهای نیم‌بها (ایران)»** در تنظیمات (اندروید، ویندوز و وب‌سایت) برای قرار دادن سرورهای داخلی در ابتدای لیست.
  - نمایش **پرچم ایران** روی تمام سرورهای نیم‌بها همراه با **یادداشت `*`** در تلویزیون زنده، ورزش و انتخاب سرور فیلم و سریال (که اعلام می‌کند سرورهای دارای پرچم ایران از داخل کشور نیم‌بها محسوب می‌شوند).
- **بخش جدید کارتون (`کارتون`)، آیکون توپ فوتبال و پاک‌سازی تب ورزش:**
  - تغییر آیکون تب ورزش به **توپ فوتبال** در اندروید، ویندوز و وب‌سایت.
  - حذف لایوهای نامرتبط (`CNN`، `Fox News`، `24/7 COWS`، `Kill Tony` و غیره) از بخش ورزش و **انتقال کارتون‌های ۲۴/۷ (`South Park`، `Family Guy`، `The Simpsons`، `SpongeBob`)** به تب جدید **کارتون**.
  - تب جدید **کارتون** شامل ۳ زیربخش: **زنده ۲۴/۷**، **کانال‌های کارتون** (`IRIB Pooya`، `IRIB Omid`، `Persiana Junior`، `TRT Cocuk` + همگام‌سازی `kids`/`animation` حدود ۴۹۸ کانال در ویندوز) و **انیمیشن‌ها** (فیلم/سریال‌های انیمیشن از `MovieLand` + `SweetFox` با فیلتر دوبله فارسی و ایرانی).
- **تب مجزای جدید `+` برای کانال‌های شخصی (`Custom`):**
  - افزودن تب مجزا با آیکون **`+`** در اندروید تیوی، گوشی اندروید، ویندوز و وب‌سایت برای **افزودن، جستجو، پخش و حذف کانال‌های شخصی (چندسروره) و لیست‌های M3U**.
- **رفع تداخل پخش همزمان، پلیر اختصاصی فیلم/کارتون و کنترل‌های کامل VOD:**
  - **تضمین پخش تک‌استریم:** انتخاب فیلم، سریال، انیمیشن، پورتال خارجی یا دانلود آفلاین هنگام فعال بودن مینی‌پلیر تلویزیون زنده، استریم قبلی را کاملاً متوقف می‌کند تا هرگز دو صدا همزمان پخش نشود.
  - **پخش داخلی (`vodOverlay`) در ویندوز:** فیلم‌ها، سریال‌ها و کارتون‌های سرور ایران (`MovieLand`) و فایل‌های دانلودشده دیگر کاربر را به تب تلویزیون زنده برنمی‌گردانند و داخل همان بخش پخش می‌شوند.
  - **کنترل‌های کامل VOD برای سرورهای نیم‌بها/ایران (ویندوز و اندروید):** نوار جستجو (`Seekbar`)، عقب/جلو ۱۰ ثانیه، توقف کامل (`Stop`)، انتخاب کیفیت واقعی (`240p` تا `1080p` + `Auto`)، سرعت پخش (`0.75x` تا `2x`)، انتخاب ترک صوتی (دوبله فارسی / زبان اصلی)، زیرنویس HLS و **بارگذاری فایل زیرنویس محلی (`.srt` / `.vtt`)** در ویندوز، به‌همراه ارسال هدر `Origin` برای رفع خطای `403 Forbidden` روی `cdn1.movieland.af`.
- **بهبود چیدمان و مرتب‌سازی دسته‌بندی‌ها:**
  - چیدمان دوخطی چیپ‌های دسته‌بندی در تلویزیون زنده (حذف بریدگی «مو...»)، فارسی‌سازی برچسب دسته‌بندی و کلمه «سرور» روی کارت‌های کانال، مرتب‌سازی **محبوب‌ترین / جدیدترین / بالاترین امتیاز** در فیلم و انیمیشن‌ها، قرارگیری `24/7 Streams` در انتهای لیست ورزش، مرتب‌سازی اولویت‌دار کانال‌های کودک/کارتون (علاقه‌مندی‌ها سپس ایران و ترکیه) در ویندوز و وب‌سایت، و نمایش آیکون جایگزین شیک روی پوسترهای ناموجود کارتون‌های ۲۴/۷ و حذف هم‌پوشانی پانویس نیم‌بها در حالت مینی‌پلیر شناور.

</div>

<div dir="ltr">

### English (Patch Notes)
- **New `TvEasy` V-Antenna Brand Identity:**
  - Replaced legacy icons and banners with the new transparent V-antenna TV logo across **Android TV, Android Phone, Windows Desktop, and Web** (including 6-size `icon.ico`, Leanback TV banner, and matte wave background).
- **MovieLand (`movieland.af`) Integration, Persian Dubs & Dual-Audio Switching (Android & Windows):**
  - Replaced the standalone **Iranian** tab with a composable **All / Iranian / Foreign** 3-way origin toggle (default: **All**) placed on the end side (below **Open in Browser** in RTL) across Movies, Series, Persian Dub, all Genres, Search, and Cartoon Animations, with **zero-duplicate cross-source merging** between `movieland.af` and `sweetfox.st`.
  - Localized **Persian titles** when the app language is `fa`, while keeping both **English search and Persian search** working together (e.g., `inception` finds «تلقین», `زخم کاری` finds Mortal Wound).
  - Watching or downloading now lets users pick **Iran Server (MovieLand)** (marked with the Iran flag and `*` half-price indicator) vs **Foreign Server (SweetFox)**.
  - Direct HLS playback from `cdn1.movieland.af` with live **Audio Track switching (Persian Dub / Original English)** and **Subtitle selector** on Windows and Android (`ExoPlayer` & `LibVLC`).
  - Added `DUAL` / `DUB` / `IR` badges on movie cards and changed Windows VOD playback badge to `MOVIE`.
- **Expanded Backup Servers Across All Channels & All 28 Countries:**
  - Expanded bundled `starter_channels.json` from `129` to **`305` servers** (`+176` backup mirrors and domestic Iran feeds) across `105` channels.
  - Added `shayanline/iptv-iran`, `McRizzz/German-Turkish-iptv-playlist`, and `Free-TV/IPTV` playlist sources across all 28 countries and World Sports.
- **Iran Half-Price Traffic Option & Marking Across All Sections:**
  - Added **Prioritize Iran half-price servers** toggle in Settings (Android, Windows, and Web) to automatically rank domestic servers first.
  - Marked all half-price servers with the **Iran flag** plus a **`*` footnote** explaining they count as half-price domestic traffic inside Iran across Live TV, Sports, and Movies.
- **New Cartoons Tab, Soccer Ball Sports Icon & Cleaned-Up Sports Feed:**
  - Updated the Sports navigation icon to a crisp **soccer ball** across Android, Windows, and Web.
  - Filtered out unrelated streams (`CNN`, `Fox News`, `24/7 COWS`, `Kill Tony`, etc.) from Sports and **moved 24/7 cartoon streams (`South Park`, `Family Guy`, `The Simpsons`, `SpongeBob`)** into the new **Cartoons** tab.
  - New **Cartoons** tab offers 3 sub-views: **Live 24/7**, **Cartoon TV** (`IRIB Pooya`, `IRIB Omid`, `Persiana Junior`, `TRT Cocuk` + `iptv-org` kids/animation sync), and **Animations** (`MovieLand` + `SweetFox` genre `16` with Dubbed/Iranian filters).
- **New Dedicated `+` Custom Channels Tab:**
  - Added a dedicated **`+`** tab across Android TV, Android Phone, Windows, and Web to **add, search, play, and delete custom multi-server channels and M3U playlists**.
- **Single-Stream Playback Fix, Dedicated In-Place VOD Player & Full Controls:**
  - **Strict single-stream invariant:** Launching a MovieLand movie/series, foreign portal, or offline download while Live TV plays in the floating mini-player now cleanly stops and unloads the previous stream — eliminating overlapping double audio.
  - **In-place VOD overlay (`#vodOverlay`) on Windows:** MovieLand films, episodes, animations, and offline downloads now play inside the active section instead of redirecting back to Live TV.
  - **Full VOD controls on Iran/half-price MovieLand servers (Windows & Android):** Seekbar, `-10s`/`+10s`, Stop button, real HLS quality selector (`Auto`, `240p`–`1080p`), playback speed (`0.75x`–`2x`), dual-audio track switcher (Persian Dub / Original), HLS subtitles + **local `.srt`/`.vtt` loader** on Windows, and **`Origin` header injection** fixing `403 Forbidden` responses from `cdn1.movieland.af`.
- **Layout & Category Sorting Polish:**
  - Wrapped Live TV category chips in Windows so all 8 categories stay visible with zero clipping, localized Persian category tags and server suffixes, added **Popular / Newest / Top Rated** sort dropdowns to Movies and Cartoon Animations, moved `24/7 Streams` to the end of Sports ordering, prioritized Cartoon TV channels (favorites -> IR/IR_SAT/TR/KIDS) on Windows & Web, added cohesive fallback emblems behind unreachable `ppv.st` cartoon posters, fixed RTL bidi alignment in player popovers, and hid the Live TV footnote inside floating mini-player mode.

</div>

---

## v0.6 (2026-12-28)

<div dir="rtl">

### فارسی (Patch Notes)
- **بازطراحی کامل نسخه ویندوز (مات و ۳ستونه مشابه تلویزیون + نسخه نصبی `Setup`):**
  - حذف کامل نام و افکت‌های شیشه‌ای/نئونی/براق و جایگزینی با رابط **مات، فشرده و تمیز** با گوشه‌های متعادل (`4px–8px`) و انیمیشن‌های روان.
  - طراحی **۳ستونه مشابه اندروید تیوی** در بخش تلویزیون زنده (نوار آیکون باریک ۵۴ پیکسلی، لیست عمودی کشورها با **پرچم دایره‌ای تمام ۲۸ کشور**، لیست کانال‌ها و پلیر سینمایی).
  - لوگوی **شفاف و بدون پس‌زمینه** روی هدر، حذف حباب دور آیکون‌های هدر و تبدیل دکمه `FA/EN` به **دراپ‌داون پرچم‌دار زبان**.
  - بازطراحی کامل **کنترل ویدیو** با آیکون‌های یکدست SVG و منوی بازشونده سرور/کیفیت، سوئیچ‌های هماهنگ با تم و انتقال پیام کوچک سوییچ سرور به **بالا-وسط صفحه** (در همه پلتفرم‌ها).
  - عرضه هر دو نسخه **پرتابل (`TvEasy-Windows-v0.6-Portable.exe`)** و **نصبی (`TvEasy-Windows-v0.6-Setup.exe`)** برای ویندوز ۶۴بیتی.
- **فیلتر فیلم و سریال، فیلتر ورزش و اسکرول بی‌نهایت (همه پلتفرم‌ها):**
  - حذف عنوان «PPV» از تب ورزش (تغییر نام به **«ورزش»**) و تغییر دکمه‌های باز کردن سایت به **«باز کردن در مرورگر»** در همه پلتفرم‌ها.
  - افزودن **فیلتر رشته ورزشی** (**فوتبال، بسکتبال، UFC و مبارزه، کشتی کج، تنیس، موتوراسپورت، هاکی و سایر**).
  - افزودن **فیلتر نوع (همه / فیلم / سریال)** و **فیلتر ژانر** (**اکشن، کمدی، درام، علمی‌تخیلی، هیجان‌انگیز، ترسناک، جنایی، عاشقانه، انیمیشن، مستند، خانوادگی**)، افزودن سریال‌های بیشتر به لیست اولیه، **اسکرول بی‌نهایت** و **نمایش نام فیلم/سریال با Hover** در ویندوز.
- **دانلود فیلم، دانلود منیجر خارجی، تغییر پوشه دانلود و اندازه فونت:**
  - دانلود مستقیم (`.mp4`/`.mkv`/`.webm`) و **HLS (`.m3u8`) با رمزگشایی AES-128**، پخش آفلاین، انتخاب **دانلود منیجر خارجی (`IDM` / `FDM` در ویندوز و `ADM` / `1DM` در اندروید)** و کپی لینک دانلود.
  - امکان **تغییر پوشه دانلودها** از داخل برنامه و تنظیم **اندازه فونت** (`کوچک / متوسط / بزرگ / خیلی بزرگ`) در هر دو نسخه اندروید و ویندوز.
- **رفع هم‌پوشانی نوار ناوبری سه‌دکمه‌ای و نوار وضعیت در اندروید (`MainActivity`، `WebPortalActivity` و `PlayerActivity`).**
- **به‌روزرسانی سرورهای `Star TV` (`starterVersion = 7`):** حذف لینک خراب Filbox (403) و افزودن ۳ آدرس زنده با `Referer: https://www.startv.com.tr/` و ۲ منبع جدید ترکیه. *(یادداشت: در زمان پخش برخی برنامه‌ها/مسابقات دارای حق پخش، خود سرور رسمی Doğuş پیام محدودیت منطقه‌ای نمایش می‌دهد.)*

</div>

<div dir="ltr">

### English (Patch Notes)
- **Redesigned Windows Desktop App (Matte TV-Style 3-Column UI + NSIS Installer):**
  - Removed all neon/shiny/glass branding and styling in favor of a **compact, matte, tight-cornered (`4px–8px`)** desktop UI with smooth animations.
  - **TV-style 3-column Live TV layout** (slim 54px icon rail, vertical country selector with **crisp circular vector flags for all 28+ countries**, channel list, and cinema player).
  - Bare transparent header logo, borderless ghost header icons, **flag-based language dropdown**, redesigned SVG video player controls with custom Server/Quality popovers, custom toggle switches, and compact **top-center server-switching pill** across all platforms.
  - Ships BOTH **`TvEasy-Windows-v0.6-Portable.exe`** and **`TvEasy-Windows-v0.6-Setup.exe`** (NSIS installer).
- **Movies/Series & Sports Filters + Infinite Scroll (All Platforms):**
  - Removed `PPV` branding from nav/tab labels (**Sports**), replaced site buttons with **Open in Browser** across Android TV, Android Phone, and Windows.
  - Added **Sport Category Filters** (Football, Basketball, UFC & Combat, Wrestling, Tennis, Motorsport, Hockey & Other).
  - Added **Type (`All / Movies / Series`)** and **Genre filters** (Action, Comedy, Drama, Sci-Fi, Thriller, Horror, Crime, Romance, Animation, Documentary, Family), interleaved popular TV series discovery, **infinite scroll**, and **hover title overlays** on Windows posters.
- **Movie Downloads, External Download Managers, Custom Folder & Font Size:**
  - Direct `.mp4`/`.mkv`/`.webm` + native **HLS `.m3u8` (AES-128)** downloader, offline playback, **IDM / FDM** (Windows) & **ADM / 1DM** (Android) handoff, and Copy Link.
  - Added **Change Download Folder** (SAF on Android, folder dialog on Windows) and **Font Size** selector (`Small / Medium / Large / Extra Large`) on all platforms.
- **Fixed Android 3-Button Navigation Bar & Status Bar Overlap (`MainActivity`, `WebPortalActivity`, `PlayerActivity`).**
- **Refreshed `Star TV` Mirrors (`starterVersion = 7`):** Replaced dead HTTP 403 Filbox link with 3 live `startv.com.tr`-referred streams and 2 active Turkish M3U repositories. *(Note: During copyrighted broadcasts, Doğuş's official CDN still displays its own regional licensing slate.)*

</div>

---

## v0.5 (2026-12-28)

### فارسی (Patch Notes)
- **حل ریشه‌ای مشکل قطع صدا روی تلویزیون‌های قدیمی MStar (`TELENOVA 40S8001` / `CV358H-T42` / اندروید ۸):**
  - افزودن موتور پخش داخلی **`LibVLC 3.6.5`** در قالب ۶ فایل ARM (۲ فایل یونیورسال `TvEasy-*-v0.5.apk` بدون `x86` برای سازگاری با آپدیتر `v0.4.1` و قبل‌تر + ۴ فایل سبک `_arm64.apk` و `_arm32.apk` برای دانلود هوشمند در `v0.5+` با نام‌گذاری زیرخط تا فایل یونیورسال همیشه در ترتیب الفبایی GitHub اول باشد) با دیکود نرم‌افزاری صوتی FFmpeg و خروجی مستقیم **OpenSL ES** (موتور پیش‌فرض جدید تلویزیون!) و **AudioTrack** — عبور کامل از دیکودر سخت‌افزاری و مسیر صوتی معیوب چیپ MStar.
  - افزودن `AudioRouteFixer`: خروج صریح `STREAM_MUSIC` از حالت Mute، تنظیم `CONTENT_TYPE_MUSIC` به‌جای `CONTENT_TYPE_MOVIE` (برای جلوگیری از ارسال صدا به خروجی بی‌صدای Dolby/Cinema در HAL تلویزیون) و مدیریت صحیح `AudioFocusRequest` در اندروید ۸.
  - ۵ موتور پخش قابل انتخاب از تنظیمات یا داخل پلیر: **`LibVLC (OpenSL ES)`**، **`LibVLC (AudioTrack)`**، **`ExoPlayer (TV PCM)`**، **`ExoPlayer (استاندارد)`** و **`پلیر سیستم (MediaPlayer)`** + پشتیبانی انتخاب ترک صوتی در `LibVLC`.
  - افزودن ابزار **«تست صدا و تشخیص مشکل تلویزیون»** در تنظیمات (نمایش مدل، رم، نسخه WebView، وضعیت Mute و پخش بوق تست ۴۴۰Hz با ۳ روش مختلف).
- **بهینه‌سازی ویژه WebView قدیمی (`Chrome 61`) و تلویزیون‌های ۱ گیگ رم:**
  - حذف اسکریپت سنگین تبلیغاتی ۲۶۸ کیلوبایتی `streamer.st` (حاوی سینتکس `#privateField` ناسازگار با Chrome 61) پیش از لود صفحه و اصلاح `inset:0` به `top/left/right/bottom:0`.
  - **انتقال خودکار استریم وب به پلیر داخلی (`LibVLC` / `ExoPlayer`)** به محض شناسایی لینک `.m3u8`/`.mpd`/`.mp4` (قابل تنظیم در تنظیمات).
  - روی تلویزیون‌های دارای WebView < 80: اولویت‌دهی سرورهای سبک‌تر در **SweetFox** (`VsEmbed`, `Vidora`, `VidRift`, ...)، نمایش پیش‌فرض تب **کانال‌های ورزشی TV** در بخش ورزش و نمایش راهنمای واضح در نوار بالا.
  - کاهش مصرف رم تصاویر و لیست‌ها (`4%` کش رم Coil، `12MB` کش دیسک، غیرفعال کردن `itemPrefetch` و `itemViewCacheSize=2`).
- **افزودن انبوه سرورهای زاپاس بدون لایسنس برای تمام کانال‌های ایران (ملی و ماهواره) و ترکیه:**
  - افزودن ۲۴ سرور زاپاس **Filbox** بدون صفحه کپی‌رایت برای `Star TV`، `Kanal D`، `ATV`، `TV8`، `NOW`، `CNN Turk`، `Haberturk TV`، `NTV`، `Kanal 7`، `Sozcu TV`، `Halk TV`، `A2TV`، `A Haber`، `A Spor`، `Beyaz TV`، `TLC`، `DMAX`، `TV100`، `Ulke TV`، `TGRT Haber`، `Tivibu Spor`، `TRT 1`، `TRT Haber` و `TRT Cocuk`.
  - افزودن منابع جدید **`Samhouston010/persiana-tv-epg`** (`persiana.m3u`, `persian_all.m3u`, `irib.m3u`, `stable.m3u`, `all.m3u`) و سرورهای زاپاس تأییدشده برای شبکه‌های ملی ایران (`iFilm`, `IRINN`, `Tamasha`, `Ofogh`, `Salamat`, `Quran`, `Amouzesh`, `Omid`, `Faratar UHD`) و ماهواره ایران (`BBC Persian`, `VOA Persian`, `Iran International`, `MBC Persia`, `PMC`, `PMC Royale`, `AVA Series/Family`, `Persiana+/Korea`, `Cafe Film`, `MetaFilm`, `ITN`).
  - ارتقای ادغام نام‌های فارسی و ترکی در `ChannelAggregator` و افزایش سقف سرورهای هر کانال به **۱۵ سرور** (`starterVersion = 6`).
- **افزودن بخش Credit در پایین تنظیمات** با لینک مستقیم و قابل کلیک به مخزن گیتهاب: `github.com/arshiatxd/TVZ---TvEasy`.

### English (Patch Notes)
- **Definitive Audio Fix for Legacy MStar Smart TVs (`TELENOVA 40S8001` / `CV358H-T42` / Android 8.0):**
  - Embedded **`LibVLC 3.6.5`** packaged as 6 ARM-only release APKs (2 Universal `TvEasy-*-v0.5.apk` builds excluding `x86`/`x86_64` so `v0.4.1` and older updaters stay compatible + 4 smaller `_arm64.apk` / `_arm32.apk` splits chosen automatically by `v0.5+`; underscore naming keeps `.` before `_` alphabetically in GitHub Releases) with FFmpeg software audio decoding and native **OpenSL ES** (new TV default!) & **AudioTrack** outputs — bypassing broken MStar `MediaCodec`/Java audio routing.
  - Added `AudioRouteFixer`: explicitly unmutes `STREAM_MUSIC`, switches playback attributes to `CONTENT_TYPE_MUSIC` (avoiding silent Dolby cinema HAL routing), and properly requests/abandons `AudioFocusRequest`.
  - Added **5 selectable player engines** (`LibVLC OpenSL ES`, `LibVLC AudioTrack`, `ExoPlayer TV PCM`, `ExoPlayer Standard`, `System MediaPlayer`) with audio-track switching for both LibVLC and ExoPlayer.
  - Added **TV Audio Diagnostic & Test Beep** tool in Settings (reports model, RAM, WebView version, mute state, and plays a 440Hz beep via 3 audio paths).
- **Legacy WebView (`Chrome 61`) & 1 GB RAM Smart TV Optimization:**
  - Strips `streamer.st`'s 268 KB ad script (`#privateField` syntax error in Chrome 61) inside the proxy bridge and replaces `inset:0` with `top/left/right/bottom:0`.
  - **Auto-handoff** detected `.m3u8`/`.mpd`/`.mp4` streams straight into native `LibVLC`/`ExoPlayer` (toggleable in Settings).
  - On WebView < 80: prioritizes lightweight SweetFox embeds (`VsEmbed`, `Vidora`, `VidRift`, ...), defaults the Sports tab to native **Sports TV Channels**, and displays a legacy WebView hint.
  - Tightened low-RAM memory footprint (`4%` Coil RAM cache, `12MB` disk cache, disabled `RecyclerView` prefetch, `itemViewCacheSize=2`).
- **Expanded Non-License-Blocked Backup Servers for ALL Iranian & Turkish Channels:**
  - Added 24 verified **Filbox** backup mirrors ahead of copyright-slated `daioncdn` streams for major Turkish channels (`Star TV`, `Kanal D`, `ATV`, `TV8`, `NOW`, `CNN Turk`, `Haberturk`, `NTV`, `Kanal 7`, `Sozcu`, `Halk TV`, `A2TV`, `A Haber`, `A Spor`, `Beyaz TV`, `TLC`, `DMAX`, `TV100`, `Ulke TV`, `TGRT Haber`, `Tivibu Spor`, `TRT 1/Haber/Cocuk`).
  - Integrated **`Samhouston010/persiana-tv-epg`** feeds plus verified backups for Iran National (`iFilm`, `IRINN`, `Tamasha`, `Ofogh`, `Salamat`, `Quran`, `Amouzesh`, `Omid`, `Faratar UHD`) and Iran Satellite (`BBC Persian`, `VOA Persian`, `Iran International`, `MBC Persia`, `PMC`, `PMC Royale`, `AVA Series/Family`, `Persiana+/Korea`, `Cafe Film`, `MetaFilm`, `ITN`).
  - Expanded Persian/Turkish alias merging and raised per-channel server cap to **15 servers** (`starterVersion = 6`).
- **Added Open-Source Credit Footer** at the bottom of Settings linking directly to `github.com/arshiatxd/TVZ---TvEasy`.

---

## v0.4.1 (2026-12-28)

### فارسی (Patch Notes)
- **جایگزینی پرچم شیر و خورشید ایران (`ic_flag_ir.png`):** استفاده از پرچم اصلی و دقیق شیر و خورشید (با تاج و شمشیر) در قالب PNG شفاف `256×256` داخل برش دایره‌ای.
- **طراحی جدید بدون رنگ‌های نئونی + پشتیبانی کامل از حالت روشن و تیره (Light / Dark / System):**
  - خروج کامل از رنگ‌های نئونی سبز-فیروزه‌ای و جایگزینی با پالت شیک و مدرن Slate & Sapphire.
  - افزودن گزینه **ظاهر برنامه** در تنظیمات (`تیره` / `روشن` / `مطابق سیستم`) با `Theme.Material3.DayNight.NoActionBar`.
- **پاپ‌آپ‌های شیشه‌ای الهام‌گرفته از iOS:**
  - بازطراحی دیالوگ آپدیت و پیشرفت دانلود با پس‌زمینه شیشه‌ای مات (`bg_glass_dialog`)، حاشیه درخشان، دکمه‌های کپسولی و افکت تار پشت پنجره (`FLAG_BLUR_BEHIND`) در اندروید ۱۲ به بالا.
- **آپدیت هوشمندتر و یکپارچه‌تر (Seamless Update):**
  - فایل APK دانلودشده در صورت عدم نصب حفظ می‌شود تا کاربر مجبور به دانلود مجدد نشود؛ در این حالت دکمه **«دانلود و نصب»** به‌طور خودکار به **«نصب»** تغییر می‌کند.
  - پس از نصب نسخه جدید (یا وجود فایل قدیمی/ناقص)، فایل کش اینستالر به‌صورت خودکار در شروع بعدی پاک می‌شود تا حافظه دستگاه آزاد بماند.

### English (Patch Notes)
- **Authentic Iran Lion & Sun Flag (`ic_flag_ir.png`):** Replaced the rough vector with the crisp `256×256` PNG Lion & Sun flag (with crown and sword), centered cleanly for circular clips.
- **Refined Non-Neon Palette + Full Light / Dark / System Mode:**
  - Removed all neon teal accents in favor of a calm, modern Slate & Sapphire DayNight palette.
  - Added **Appearance** selector in Settings (`Dark` / `Light` / `System`) powered by `Theme.Material3.DayNight.NoActionBar`.
- **iOS-Inspired Frosted Glass Dialogs:**
  - Redesigned update and progress popups with translucent frosted glass cards, crisp luminous borders, pill buttons, and `FLAG_BLUR_BEHIND` blur on Android 12+.
- **Seamless Update Caching & Auto-Cleanup:**
  - Preserves a downloaded update APK if the user dismisses installation so it never re-downloads; the action button automatically switches from **Download & Install** to **Install**.
  - Automatically deletes the cached installer APK after installation (or when outdated/incomplete) to keep storage clean.

---

## v0.4 (2026-12-28)

### فارسی (Patch Notes)
- **رفع سه‌لایه مشکل قطع صدا در تلویزیون (`TELENOVA TTX-V033` / اندروید ۸):**
  - افزودن `TvSafeRenderersFactory`: اولویت دادن به دیکودرهای صوتی نرم‌افزاری داخلی اندروید (`OMX.google.*` / `c2.android.*` / `softwareOnly`) برای عبور از دیکودر سخت‌افزاری بی‌صدای سازنده تلویزیون (در حالی که ویدیو همچنان سخت‌افزاری دیکد می‌شود).
  - اجبار خروجی استریوی استاندارد ۱۶ بیت PCM (`AudioCapabilities.DEFAULT_AUDIO_CAPABILITIES` و `setEnableFloatOutput(false)`) و غیرفعال کردن تداخل Audio Focus سرویس تیونر تلویزیون در حالت پیش‌فرض TV.
  - افزودن **موتور پخش جایگزین داخلی (`System MediaPlayer`)** قابل تغییر از تنظیمات برنامه یا منوی داخل پلیر (**تنظیمات پخش**): `ExoPlayer (حالت صدای تلویزیون)`، `ExoPlayer (استاندارد)` و `پلیر سیستم (MediaPlayer)`.
- **رفع لگ، فریز و قطع‌وصلی روی تلویزیون‌های ضعیف (۱ گیگ رم، Cortex-A35):**
  - محدود کردن هوشمند کیفیت `AUTO` روی تلویزیون/رم پایین به **720p حداکثر 2.8 Mbps و 30fps** (و افزودن گزینه **480p** دستی در تنظیمات).
  - تنظیم مجدد بافر ExoPlayer به `10s / 24s` با `prioritizeTimeOverSizeThresholds = true` و فعال‌سازی `HlsMediaSource.setAllowChunklessPreparation(true)` برای شروع سریع‌تر و پردازش سبک‌تر.
  - جایگزینی DoH همیشگی با **`SmartFallbackDns`** (کش ۵ دقیقه‌ای): کانال‌های عادی ابتدا با DNS محلی سریع ترکیه باز می‌شوند و تنها در صورت خطا یا مسدودی (`195.175.254.2` / `0.0.0.0`) به‌صورت خودکار به Cloudflare DoH (`1.1.1.1`) سوییچ می‌شوند؛ دامنه‌های `sweetfox.st`، `ppv.st`، `streamer.st` و ۱۱ سرور فیلم مستقیماً از DoH حل می‌شوند.
- **بازطراحی کامل پخش `SweetFox` و `PPV.ST` روی هر دو نسخه تلویزیون و گوشی:**
  - دریافت لیست ترند و **جستجوی زنده فیلم و سریال** مستقیم از `sweetfox.st/tmdb/*` (همراه با انتخابگر **فصل و قسمت** برای سریال‌ها) و اتصال مستقیم به **۱۱ سرور رسمی SweetFox** (`VidQueen`, `VidGold`, `VidRift`, `Cinezo`, `VidCine`, `VidMario`, `VidBolt`, `Vidora`, `VidLink Pro`, `VidUp`, `VsEmbed`).
  - افزودن حالت **Iframe Wrapper** در `WebPortalActivity` تا `streamer.st` (PPV.ST) و سرورهای فیلم با `Referer` صحیح و وضعیت داخل فریم اجرا شوند + افزودن گزینه **Clappr** به‌عنوان سرور جایگزین خودکار برای پخش‌کننده‌های JWPlayer در `PPV.ST`.
  - افزودن **پل DoH/Proxy برای WebView** (قابل تنظیم از منوی تنظیمات)، حذف هدرهای `X-Requested-With` و `X-Frame-Options`، همگام‌سازی `Set-Cookie`، تشخیص استریم از روی `Content-Type`، سازگاری SSL اندروید ۸ و مسدودسازی بی‌سروصدای پاپ‌آپ‌ها (`window.open` و `onCreateWindow`) بدون خراب شدن دکمه Play.
- **رفع باگ حرکت به دکمه تنظیمات در منوی کناری تلویزیون:**
  - زنجیره‌سازی صریح `nextFocusDown` / `nextFocusUp` بین `railTv ↔ railSports ↔ railMovies ↔ railSettings`؛ با زدن دکمه پایین روی آیکون فیلم، فوکوس مستقیماً روی تنظیمات می‌رود و به لیست کانال‌ها نمی‌پرد.
- **افزودن مینی‌پلیر (Picture-in-Picture) برای گوشی و «باز کردن در پلیر خارجی»:**
  - دکمه **PiP / مینی‌پلیر** در پلیر پخش زنده و صفحه فیلم/ورزش (فقط در نسخه گوشی) + ورود خودکار به PiP با خروج از اپ هنگام پخش، همراه با دکمه‌های کنترل Play/Pause و کانال بعدی روی پنجره مینی‌پلیر.
  - دکمه **باز کردن در پلیر خارجی** (`VLC` / `MX Player` / `Nova` / ...) با ارسال هدرهای `User-Agent`، `Referer` و `Cookie` در هر دو نسخه تلویزیون و گوشی.
- **افزایش تایم‌اوت پیش‌فرض سوییچ سرور** از ۸ به ۱۲ ثانیه برای شبکه‌های کندتر.

### English (Patch Notes)
- **3-Layer TV Audio Fix (`TELENOVA TTX-V033` / Android 8.0):**
  - Added `TvSafeRenderersFactory`: prioritizes Android's built-in software audio decoders (`OMX.google.*` / `c2.android.*` / `softwareOnly`) to bypass silent vendor hardware AAC decoders while keeping video hardware-decoded.
  - Forces stereo 16-bit PCM output (`AudioCapabilities.DEFAULT_AUDIO_CAPABILITIES`, `setEnableFloatOutput(false)`) and disables TV tuner audio focus preemption (`handleAudioFocus = false`) in TV-safe mode.
  - Added a built-in **`System MediaPlayer`** fallback engine selectable in Settings or inside the live player (**Playback Settings**): `ExoPlayer (TV Audio Fix)`, `ExoPlayer (Standard)`, and `System MediaPlayer`.
- **TV Anti-Lag & Smooth Playback (1 GB RAM, Cortex-A35):**
  - Capped `AUTO` quality on TV/Low-RAM devices to **720p @ 2.8 Mbps / 30fps** (plus a new manual **480p** option).
  - Re-tuned Low-RAM ExoPlayer buffering to `10s / 24s` (`prioritizeTimeOverSizeThresholds = true`) and enabled `HlsMediaSource.setAllowChunklessPreparation(true)`.
  - Replaced always-on DoH with **`SmartFallbackDns`** (5-minute TTL cache): regular IPTV hosts use fast local DNS first and fall back to Cloudflare DoH (`1.1.1.1`) only on failure or Turkish ISP sinkhole IPs (`195.175.254.2` / `0.0.0.0`), while SweetFox/PPV/embed domains resolve directly via DoH.
- **SweetFox & PPV.ST Playback Overhaul (TV & Phone):**
  - Live trending and **real-time search** via `sweetfox.st/tmdb/*` (plus **Season/Episode picker** for TV series) wired directly to all **11 official SweetFox embed servers** (`VidQueen`, `VidGold`, `VidRift`, `Cinezo`, `VidCine`, `VidMario`, `VidBolt`, `Vidora`, `VidLink Pro`, `VidUp`, `VsEmbed`).
  - Added **Iframe Wrapper** mode in `WebPortalActivity` so `streamer.st` (PPV.ST) and movie embeds receive proper framing and `Referer`, plus automatic **Clappr** fallback variants alongside JWPlayer streams for PPV.ST.
  - Added an OkHttp **WebView DoH/Proxy Bridge** (toggleable in Settings) that strips `X-Requested-With` and `X-Frame-Options`, syncs `Set-Cookie`, sniffs streams by MIME `Content-Type`, handles Android 8.0 SSL roots, and suppresses popunders cleanly (`window.open` stub + `onCreateWindow -> false`) without breaking Play clicks.
- **Fixed TV Left Navigation Rail Focus Bug:**
  - Chained `nextFocusDown` / `nextFocusUp` explicitly across `railTv ↔ railSports ↔ railMovies ↔ railSettings` so pressing Down from Movies jumps directly to Settings instead of drifting into the channel list.
- **Phone Mini-Player (Picture-in-Picture) & External Player Launcher:**
  - Added a **PiP / Mini-Player** button in `PlayerActivity` and `WebPortalActivity` on phones (plus auto-PiP on `onUserLeaveHint`), with Play/Pause and Next Channel `RemoteAction` controls.
  - Added **Open in External Player** (`VLC` / `MX Player` / etc.) passing `User-Agent`, `Referer`, and `Cookie` headers on both TV and Phone.
- **Default failover timeout** increased from 8s to 12s for slower mirrors.

---

## v0.3 (2026-12-28)

### فارسی (Patch Notes)
- **اصلاح پرچم ترکیه (`ic_flag_tr.xml`):** رسم دقیق هلال سفید و ستاره روی زمینه قرمز (قبلاً هلال در Android VectorDrawable نمایش داده نمی‌شد).
- **رفع کامل مشکل قطع صدا در کانال‌ها:**
  - افزودن `DefaultRenderersFactory` با `setEnableDecoderFallback(true)` و `EXTENSION_RENDERER_MODE_PREFER` برای پخش روان کدک‌های AAC/HE-AAC/AC3 روی اندروید ۸ و پردازنده Cortex-A35.
  - تنظیم صریح `AudioAttributes` (`USAGE_MEDIA` / `AUDIO_CONTENT_TYPE_MOVIE`)، `handleAudioFocus = true` و انتخابگر صوتی منعطف در `DefaultTrackSelector`.
  - افزودن دکمه **قطع/وصل صدا** (`🔊 / 🔇`) و امکان انتخاب **ترک صوتی (Audio Track)** داخل منوی تنظیمات پلیر.
- **طراحی جدید پلیر پخش زنده به سبک YouTube (بدون تایم و نوار زمان):**
  - نوار قرمز باریک `LIVE`، دکمه‌های `<` (کانال قبلی)، `⏸ / ▶` (توقف/پخش زنده)، `>` (کانال بعدی)، `🔊 / 🔇` (صدا)، نشانگر `● LIVE`، دکمه انتخاب **سرورها**، **کیفیت و ترک صوتی**، **نسبت تصویر**، **علاقه‌مندی** و **بارگذاری مجدد**.
  - فوکوس خودکار روی دکمه‌ها و حرکت روان بین تمام کنترل‌ها با دکمه‌های چپ/راست ریموت تلویزیون.
- **اصلاح رنگ‌بندی و هایلایت فوکوس در کل برنامه:**
  - جایگزینی تمام `<Button>`ها با `AppCompatButton` تا Material3 پس‌زمینه فوکوس را خنثی نکند.
  - رنگ فوکوس واضح سبز-فیروزه‌ای (`#00E5B8`) با حاشیه سفید، متن/آیکون تیره روی دکمه فعال، بزرگ‌نمایی ملایم کارت کانال و تفکیک شفاف بین حالت عادی، انتخاب‌شده و فوکوس‌شده.
- **افزودن جستجو به PPV.ST و SweetFox:**
  - جستجوی لحظه‌ای در **مسابقات زنده PPV.ST** و کانال‌های ورزشی در تب ورزش.
  - جستجو در لیست ترند **SweetFox** + دکمه **«جستجو»** برای جستجوی مستقیم هر فیلم و سریال در سایت `sweetfox.st/search/...`.
- **افزایش سرورها و منابع پشتیبان کانال‌ها:**
  - حذف پسوند کشور (`.tr`, `.ir`, ...) و همسان‌سازی نام‌های معادل (`IRIB TV1`/`IRIB1`، `Varzesh TV`/`IRIB Varzesh`، `TRT Spor 1`/`TRT Spor` و غیره) در `ChannelAggregator` برای ادغام واقعی تمام سرورهای یک کانال.
  - افزودن لیست‌های کمکی `iptv-org/streams/*`، `languages/tur.m3u` و `Free-TV` برای ایران، ترکیه، ورزش، آمریکا، انگلیس، آلمان، فرانسه، امارات، اسپانیا و ایتالیا.

### English (Patch Notes)
- **Fixed Turkey Flag (`ic_flag_tr.xml`):** Corrected crescent geometry using centered outer white and inner red circles so the full crescent & star render properly inside circular clips.
- **Fixed Missing Audio on Live Channels:**
  - Configured `DefaultRenderersFactory` with `setEnableDecoderFallback(true)` and `EXTENSION_RENDERER_MODE_PREFER` for reliable AAC/HE-AAC/AC3 decoding on Android 8.0 Cortex-A35 TVs.
  - Added explicit `AudioAttributes` (`USAGE_MEDIA` / `AUDIO_CONTENT_TYPE_MOVIE`) with audio focus handling, permissive audio track constraints, a **Mute/Unmute** button, and an **Audio Track** picker inside Player Settings.
- **YouTube-Style Live Player UI (No Timestamp / No Seekbar):**
  - Crisp red `LIVE` bar, `<` (previous channel), `⏸ / ▶` (pause/resume live), `>` (next channel), `🔊 / 🔇` (mute), `● LIVE` badge, **Servers**, **Quality & Audio**, **Aspect Ratio**, **Favorite**, and **Reload** controls.
  - Automatic D-Pad focus with clear left/right navigation across every control.
- **High-Contrast Focus & Selection Fixes Across App:**
  - Replaced `<Button>` with `AppCompatButton` so Material3 no longer overrides focusable selector drawables.
  - Applied unmistakable `#00E5B8` focus highlights, white borders, dark-on-accent text/icon ColorStateLists, and clear visual separation between idle, selected, and focused states.
- **Added Search for PPV.ST & SweetFox:**
  - Live search bar filtering both **PPV.ST events** and Sports TV channels.
  - SweetFox search bar filtering trending titles locally plus a **Search** button opening `sweetfox.st/search/<query>` directly.
- **Expanded Multi-Server Merging & Backup Sources:**
  - Normalized `tvg-id` country TLDs (`.tr`, `.ir`, etc.) and canonical channel aliases so streams from multiple playlists merge into single multi-server channels.
  - Added extra verified backup M3U feeds (`iptv-org/streams/*`, `languages/tur.m3u`, and `Free-TV` country/global playlists).

---

## v0.2 (2026-12-28)

### فارسی (Patch Notes)
- **افزودن سیستم آپدیت خودکار از GitHub Releases:**
  - بررسی خودکار نسخه جدید هنگام اجرای برنامه (هر ۶ ساعت یک‌بار به‌صورت بی‌صدا) و دکمه **«بررسی آپدیت»** در تنظیمات.
  - انتخاب هوشمند فایل APK متناسب با نسخه دستگاه شما (`TvEasy-TV-*.apk` برای اندروید تیوی و `TvEasy-Phone-*.apk` برای گوشی).
  - دانلود مستقیم با نوار پیشرفت، پشتیبانی از مجوز نصب اندروید ۸+ (`REQUEST_INSTALL_PACKAGES`)، نصب از طریق `FileProvider` و پاک‌سازی خودکار فایل موقت پس از نصب برای آزاد نگه داشتن حافظه ۸ گیگ تلویزیون.
- **دوزبانه‌سازی کامل مخزن GitHub:** افزودن [README.fa.md](README.fa.md) و تاریخچه تغییرات دوزبانه ([CHANGELOG.md](CHANGELOG.md)).
- **حفظ امضای یکسان با `v0.1`:** نصب مستقیم `v0.2` روی `v0.1` بدون حذف علاقه‌مندی‌ها و تنظیمات.

### English (Patch Notes)
- **Added GitHub Releases Auto-Updater:**
  - Silently checks `releases/latest` every 6 hours on launch plus a manual **Check for Updates** button in Settings.
  - Automatically picks the matching flavor asset (`TvEasy-TV-*.apk` vs `TvEasy-Phone-*.apk`).
  - Streaming low-RAM download with progress dialog, Android 8+ `REQUEST_INSTALL_PACKAGES` handling, `FileProvider` package installation, and automatic cleanup of cached APKs on startup.
- **Bilingual GitHub Repository:** Added Persian documentation ([README.fa.md](README.fa.md)) and bilingual patch notes ([CHANGELOG.md](CHANGELOG.md)).
- **Same Signing Key as `v0.1`:** Supports seamless in-place upgrade from `v0.1` preserving favorites and settings.

---

## v0.1 (2026-12-28)

### فارسی
- طراحی ساده و تمیز **۳ستونه مخصوص تلویزیون** و رابط لمسی تمیز مخصوص **گوشی** (دو APK مجزا در `releases/android-tv/` و `releases/android-phone/`).
- **لوگوی فلت ساده جدید** ساخته‌شده با Nano Banana (بدون افکت اضافه) و بنر اندروید تیوی.
- **جداسازی ماهواره ایران (`IR_SAT`) از کانال‌های ملی ایران (`IR`)** — هر دو با پرچم دایره‌ای **شیر و خورشید**.
- **اولویت‌بندی ۲۵ کانال اصلی هر کشور** در بالای لیست + اصلاح دقیق فیلترهای **موسیقی** و **فیلم و سریال**.
- **رفع مشکل `sweetfox.st` و `ppv.st` روی اندروید ۸:** سازگاری TLS/Let's Encrypt، User-Agent استاندارد، polyfillهای ES2022، دریافت مستقیم مسابقات زنده از `api.ppv.st`، کاتالوگ ترند از `sweetfox.st/catalog.js` و بلاک تبلیغات `streamer.st`.
- افزودن **Persiana Sport / Fight** و کانال‌های فوتبالی/ورزشی (`IRIB Varzesh`, `IRIB TV3`, `TRT Spor`, `TRT Spor Yildiz`, `A Spor`, `HT Spor`, `Tivibu Spor`, `beIN SPORTS XTRA`, `CBS Sports Golazo`, `FIFA+`, `Real Madrid TV HD`, `Eurosport 1 & 2`, و غیره).
- پلیر چندسروره ExoPlayer با سوییچ خودکار/دستی، حالت Low-RAM مخصوص رم ۱ گیگ، Cloudflare DoH (`1.1.1.1`) و Proxy اختیاری برای آی‌پی ترکیه.

### English
- Clean **3-column D-Pad TV UI** and **touch Phone UI** packaged as dedicated `tv` and `phone` Gradle flavors under `releases/android-tv/` and `releases/android-phone/`.
- New ultra-minimalist flat Nano Banana logo and Android TV banner.
- Split **Iran (Satellite) (`IR_SAT`)** vs **Iran (National) (`IR`)** — both featuring the **Lion & Sun** circular vector flag.
- **Top-25 priority ranking** per country + accurate 3-tier **Music** and **Movies & Series** category classification.
- **Fixed `sweetfox.st` & `ppv.st` on Android 8.0:** Let's Encrypt TLS compatibility, standard Chrome User-Agent, ES2022 polyfills, native `api.ppv.st` live events feed, native `sweetfox.st/catalog.js` trending grid, and `streamer.st` ad-domain blocking.
- Added **Persiana Sport / Fight** and major Turkish/global football channels (`IRIB Varzesh`, `TRT Spor`, `A Spor`, `HT Spor`, `Tivibu Spor`, `beIN SPORTS XTRA`, `CBS Sports Golazo`, `FIFA+`, `Real Madrid TV HD`, `Eurosport 1 & 2`, etc.).
- Multi-server ExoPlayer with auto/manual failover, 1 GB Low-RAM mode, optional Cloudflare DoH (`1.1.1.1`), and optional HTTP/SOCKS proxy.
