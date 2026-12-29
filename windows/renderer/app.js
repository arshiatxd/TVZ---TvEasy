'use strict';

const I18N = {
  fa: {
    nav_tv: 'تلویزیون زنده',
    nav_sports: 'ورزش',
    nav_cartoons: 'کارتون',
    nav_movies: 'فیلم و سریال',
    nav_custom: 'شخصی',
    nav_downloads: 'دانلودها',
    nav_settings: 'تنظیمات',
    search_channels: 'جستجوی کانال…',
    search_sports: 'جستجوی مسابقه یا کانال…',
    search_movies: 'جستجوی فیلم یا سریال…',
    select_channel_hint: 'یک کانال را برای پخش انتخاب کنید',
    live_matches: 'مسابقات زنده',
    sports_channels: 'کانال‌های ورزشی',
    refresh: 'بروزرسانی',
    open_in_browser: 'باز کردن در مرورگر',
    search: 'جستجو',
    add_site: '+ افزودن سایت',
    downloads_title: 'مدیریت دانلود فیلم‌ها',
    open_folder: 'باز کردن پوشه',
    change_folder: 'تغییر پوشه',
    set_appearance: 'ظاهر و زبان',
    set_language: 'زبان برنامه',
    set_theme: 'تم برنامه',
    set_font_size: 'اندازه فونت',
    set_playback: 'پخش و دانلود',
    set_playback_store: 'پخش',
    set_auto_failover: 'سوییچ خودکار سرور خراب',
    set_timeout: 'تایم‌اوت سرور (ثانیه)',
    set_dl_folder: 'پوشه دانلودها',
    set_portals: 'آدرس منابع',
    movies_source_url: 'آدرس منبع فیلم',
    sports_source_url: 'آدرس منبع ورزش',
    set_playlists: 'لیست‌های M3U شخصی',
    playlist_name: 'نام لیست',
    save: 'ذخیره',
    credit_sub: 'پروژه متن‌باز برای تماشای بدون تبلیغ تلویزیون، ورزش و فیلم',
    check_update: 'بررسی آپدیت',
    play_native: 'پخش در پلیر',
    download_video: 'دانلود ویدیو',
    watch: 'پخش',
    download: 'دانلود',
    fav_label: 'علاقه‌مندی‌ها',
    recent_label: 'اخیر',
    custom_label: 'شخصی',
    media_all: 'همه',
    media_movies: 'فیلم',
    media_series: 'سریال',
    empty_channels: 'کانالی پیدا نشد.',
    empty_downloads: 'هنوز فیلمی دانلود نشده است.',
    play_offline: 'پخش آفلاین',
    show_folder: 'نمایش در پوشه',
    cancel: 'لغو',
    delete: 'حذف',
    completed: 'تکمیل شد',
    downloading: 'در حال دانلود…',
    failed: 'ناموفق',
    cancelled: 'لغو شد',
    dl_started: 'دانلود آغاز شد:',
    saved: 'ذخیره شد',
    select_season: 'انتخاب فصل',
    select_episode: 'انتخاب قسمت',
    season_n: 'فصل',
    episode_n: 'قسمت',
    update_available: 'نسخه جدید موجود است:',
    up_to_date: 'شما روی آخرین نسخه هستید',
    site_name: 'نام سایت',
    site_url: 'آدرس https://',
    blocked_ads: 'تبلیغ مسدودشده:',
    dl_builtin: 'دانلود با برنامه',
    dl_copy: 'کپی لینک دانلود',
    link_copied: 'لینک کپی شد',
    loading_more: 'در حال بارگذاری موارد بیشتر…',
    live_badge: 'زنده',
    starts_at: 'شروع',
    media_iranian: 'ایرانی',
    media_dubbed: 'دوبله فارسی',
    dub_badge: 'دوبله',
    dual_badge: 'دوزبانه',
    choose_server_title: 'انتخاب سرور پخش',
    server_iran_title: 'سرور ایران — MovieLand',
    server_iran_sub: 'آرشیو فیلم/سریال ایرانی، دوبله فارسی و تغییر زبان صدا *',
    server_foreign_title: 'سرور خارج — SweetFox',
    server_foreign_sub: 'سرورهای بین‌المللی با زیرنویس و چند میرور پشتیبان',
    iran_hp_note: '* سرورهایی که با پرچم ایران مشخص شده‌اند، از داخل کشور با ترافیک نیم‌بها محاسبه می‌شوند.',
    set_iran_half_price: 'اولویت سرورهای نیم‌بها (داخل ایران)',
    audio_orig: 'زبان اصلی',
    audio_persian: 'دوبله فارسی',
    sub_off: 'خاموش',
    not_on_iran_srv: 'روی سرور ایران پیدا نشد — باز کردن روی سرور خارج…',
    cartoons_live: 'زنده ۲۴/۷',
    cartoons_channels: 'کانال‌های کارتون',
    cartoons_animations: 'انیمیشن‌ها',
    search_cartoons: 'جستجوی کارتون یا انیمیشن…',
    custom_title: 'کانال‌های شخصی',
    custom_add_channel: '+ افزودن کانال',
    custom_add_m3u: '+ افزودن M3U',
    custom_empty: 'هنوز کانال شخصی اضافه نکرده‌اید. روی «+ افزودن کانال» یا «+ افزودن M3U» بزنید.',
    channel_name: 'نام کانال',
    channel_urls: 'آدرس استریم (هر خط یک سرور)',
    logo_optional: 'آدرس لوگو (اختیاری)',
    category_label: 'دسته‌بندی',
    vod_load_sub: '+ افزودن زیرنویس (.srt / .vtt)',
    vod_speed: 'سرعت',
    vod_quality: 'کیفیت',
    vod_stop: 'توقف کامل',
    vod_rew: '۱۰ ثانیه قبل',
    vod_fwd: '۱۰ ثانیه بعد',
    iran_hp_badge: 'نیم‌بها *',
    sort_popular: 'محبوب‌ترین',
    sort_newest: 'جدیدترین',
    sort_rating: 'بالاترین امتیاز',
    server_suffix: 'سرور',
    origin_all: 'همه',
    origin_iranian: 'ایرانی',
    origin_foreign: 'خارجی',
    import_m3u_file: '+ فایل M3U',
    open_local_video: 'باز کردن ویدیوی لوکال',
    store_all_channels: 'همه کانال‌های من',
    store_edition_title: 'TvEasy v0.9 — نسخه Microsoft Store',
    sport_schedule: 'برنامه بازی‌ها',
    sport_iran_live: 'آپارات و آنتن',
    cartoons_anime: 'انیمه',
    custom_sources: 'لیست‌ها و منابع',
    third_country_note: '* کانال‌های این کشور از پیش بارگذاری نشده‌اند. برای دریافت جدیدترین لینک‌ها روی دکمه «بروزرسانی» بزنید.',
    see_all: 'مشاهده همه',
    continue_watching: 'ادامه تماشا',
    trending_now: 'ترندهای روز',
    featured_movies: 'فیلم‌های برگزیده',
    featured_series: 'سریال‌های برگزیده',
    iranian_cinema: 'سینما و سریال ایرانی',
    persian_dubbed: 'دوبله فارسی',
    action_thriller: 'اکشن و هیجان‌انگیز',
    comedy_family: 'کمدی و خانوادگی',
    scifi_drama: 'علمی‌تخیلی و درام',
    top_rated: 'برترین امتیازها',
    kitsu_trending: 'انیمه‌های ترند — Kitsu',
    kitsu_airing: 'در حال پخش — Kitsu',
    set_general: 'عمومی',
    set_font_custom: 'مقیاس دقیق فونت',
    set_sources_nav: 'منابع و لیست‌ها',
    set_about: 'درباره و آپدیت',
    add_country: '+ افزودن کشور',
    add_country_title: 'افزودن یا مدیریت کشورها',
    search_countries: 'جستجوی کشور…',
    apply: 'اعمال',
    selected_count: 'انتخاب شده',
    kitsu_popular: 'محبوب‌ترین انیمه‌ها — Kitsu',
    kitsu_top_rated: 'برترین امتیاز انیمه — Kitsu',
    anime_action: 'انیمه اکشن',
    anime_adventure: 'انیمه ماجراجویی',
    anime_comedy: 'انیمه کمدی',
    anime_fantasy: 'انیمه فانتزی',
    drama_crime: 'درام و جنایی',
    scifi_cat: 'علمی‌تخیلی',
    featured_animations: 'انیمیشن‌های برگزیده',
    cartoons_tv_channels: 'کانال‌های کارتون و کودک',
    cartoons_live_247: 'پخش زنده ۲۴/۷ کارتون',
    sports_featured_football: 'مسابقات ویژه فوتبال',
    sports_live_ppv: 'رویدادهای زنده ورزشی',
    sports_aparat_anten: 'آپارات اسپرت و آنتن (نیم‌بها)',
    sports_tv_channels: 'کانال‌های زنده ورزشی',
    sports_nba_ufc: 'بسکتبال NBA و مبارزات UFC',
    sports_no_live_title: 'هم‌اکنون مسابقه زنده‌ای در حال پخش نیست',
    sports_no_live_desc: 'می‌توانید برنامه بازی‌های پیش‌رو را ببینید یا کانال‌های زنده ورزشی را پخش کنید.',
    sports_show_all_matches: 'نمایش همه مسابقات',
    sports_watch_tv: 'کانال‌های ورزشی زنده',
    watch_match: 'تماشای مسابقه',
    github_m3u_hint: 'لینک مستقیم .m3u یا لینک ریپو/پوشه GitHub را وارد کنید',
    import_all: 'افزودن همه',
    aparat_geoblock_note: '* آپارات اسپرت از خارج ایران ممکن است محدودیت IP (خطای VPN) داشته باشد. کاربران خارج کشور می‌توانند از کانال‌های جایگزین زیر استفاده کنند:',
    open_with_commentator: 'باز کردن (انتخاب گزارشگر)',
    upcoming_badge: 'پیش‌رو',
    ft_badge: 'پایان',
    back_to_home: 'بازگشت به ویترین',
    store_credit_sub: 'پخش‌کننده مستقل لیست‌های M3U، استریم‌های HLS و فایل‌های ویدیویی لوکال',
    store_onboarding_title: 'پلیر M3U و رسانه لوکال شما آماده است',
    store_onboarding_body: 'برای شروع، یک فایل .m3u/.m3u8 از سیستم وارد کنید، لینک لیست پخش یا استریم شخصی خود را اضافه کنید یا یک ویدیوی لوکال باز نمایید.',
    store_dmca_disclaimer: 'نسخه Microsoft Store شامل شبکه‌های رسمی و رایگان تلویزیونی (FTA) به همراه پشتیبانی از لیست‌های پخش M3U و فایل‌های ویدیویی شخصی شماست و هیچ محتوای فیلم/سریال دارای حق نشر یا لینک شخص ثالث میزبانی نمی‌کند.',
    discover_title: 'در حال جستجوی سرور جدید…',
    find_new_servers: 'سرور جدید',
    no_new_servers: 'سرور فعال جدیدی پیدا نشد',
    servers_added_count: 'سرور جدید اضافه شد',
    resolving_stream: 'در حال دریافت لینک مستقیم دانلود…',
    resolving_server_step: 'بررسی سرور',
    syncing_country: 'در حال همگام‌سازی کانال‌های',
    iranian_animations: 'انیمیشن و کارتون‌های ایرانی',
    dubbed_cartoons: 'انیمه و انیمیشن‌های دوبله فارسی',
    channel_name_label: 'نام کانال',
    channel_urls_label: 'آدرس استریم (هر خط یک سرور)',
    logo_label: 'آدرس لوگو (اختیاری)',
    category_label: 'دسته‌بندی',
    playlist_name_label: 'نام لیست پخش',
    playlist_url_label: 'لینک M3U یا GitHub',
    cat_general: 'عمومی',
    cat_movies: 'فیلم و سریال',
    cat_sports: 'ورزشی',
    cat_kids: 'کودک و کارتون',
    cat_news: 'خبری',
    cat_music: 'موسیقی',
    cat_entertainment: 'سرگرمی',
    cat_documentary: 'مستند',
    discover_searching: 'جستجو در منابع برای',
    discover_btn_hint: 'جستجوی خودکار سرورهای جدید'
  },
  en: {
    nav_tv: 'Live TV',
    nav_sports: 'Sports',
    nav_cartoons: 'Cartoons',
    nav_movies: 'Movies & Series',
    nav_custom: 'Custom',
    nav_downloads: 'Downloads',
    nav_settings: 'Settings',
    search_channels: 'Search channels…',
    search_sports: 'Search matches or channels…',
    search_movies: 'Search movies or series…',
    select_channel_hint: 'Pick a channel to start watching',
    live_matches: 'Live Matches',
    sports_channels: 'Sports Channels',
    refresh: 'Refresh',
    open_in_browser: 'Open in Browser',
    search: 'Search',
    add_site: '+ Add Site',
    downloads_title: 'Downloads',
    open_folder: 'Open Folder',
    change_folder: 'Change Folder',
    set_appearance: 'Appearance & Language',
    set_language: 'App Language',
    set_theme: 'Theme',
    set_font_size: 'Font Size',
    set_playback: 'Playback & Downloads',
    set_playback_store: 'Playback',
    set_auto_failover: 'Auto-switch failing servers',
    set_timeout: 'Server timeout (sec)',
    set_dl_folder: 'Download Folder',
    set_portals: 'Source URLs',
    movies_source_url: 'Movies source URL',
    sports_source_url: 'Sports source URL',
    set_playlists: 'Custom M3U Playlists',
    playlist_name: 'Playlist name',
    save: 'Save',
    credit_sub: 'Open-source ad-free IPTV, sports & movie desktop player',
    check_update: 'Check for Updates',
    play_native: 'Play in Player',
    download_video: 'Download Video',
    watch: 'Watch',
    download: 'Download',
    fav_label: 'Favorites',
    recent_label: 'Recent',
    custom_label: 'Custom',
    media_all: 'All',
    media_movies: 'Movies',
    media_series: 'Series',
    empty_channels: 'No channels found.',
    empty_downloads: 'No downloaded movies yet.',
    play_offline: 'Play Offline',
    show_folder: 'Show in Folder',
    cancel: 'Cancel',
    delete: 'Delete',
    completed: 'Completed',
    downloading: 'Downloading…',
    failed: 'Failed',
    cancelled: 'Cancelled',
    dl_started: 'Download queued:',
    saved: 'Saved',
    select_season: 'Select Season',
    select_episode: 'Select Episode',
    season_n: 'Season',
    episode_n: 'Episode',
    update_available: 'New version available:',
    up_to_date: 'You are on the latest version',
    site_name: 'Site name',
    site_url: 'URL https://',
    blocked_ads: 'Ads blocked:',
    dl_builtin: 'Built-in Downloader',
    dl_copy: 'Copy Download Link',
    link_copied: 'Link copied',
    loading_more: 'Loading more…',
    live_badge: 'LIVE',
    starts_at: 'Starts',
    media_iranian: 'Iranian',
    media_dubbed: 'Persian Dub',
    dub_badge: 'DUB',
    dual_badge: 'DUAL',
    choose_server_title: 'Choose Playback Server',
    server_iran_title: 'Iran Server — MovieLand',
    server_iran_sub: 'Iranian archive, Persian dub & dual audio switching *',
    server_foreign_title: 'Foreign Server — SweetFox',
    server_foreign_sub: 'Global multi-mirror streaming servers',
    iran_hp_note: '* Servers marked with the Iran flag use half-price domestic traffic from inside Iran.',
    set_iran_half_price: 'Prioritize Iran half-price servers',
    audio_orig: 'Original Audio',
    audio_persian: 'Persian Dub',
    sub_off: 'Off',
    not_on_iran_srv: 'Not found on Iran server — opening Foreign server…',
    cartoons_live: 'Live 24/7',
    cartoons_channels: 'Cartoon TV',
    cartoons_animations: 'Animations',
    search_cartoons: 'Search cartoons or animations…',
    custom_title: 'Custom Channels',
    custom_add_channel: '+ Add Channel',
    custom_add_m3u: '+ Add M3U',
    custom_empty: 'No custom channels yet. Click "+ Add Channel" or "+ Add M3U".',
    channel_name: 'Channel name',
    channel_urls: 'Stream URLs (one per line for multi-server)',
    logo_optional: 'Logo URL (optional)',
    category_label: 'Category',
    vod_load_sub: '+ Load .srt / .vtt',
    vod_speed: 'Speed',
    vod_quality: 'Quality',
    vod_stop: 'Stop',
    vod_rew: 'Back 10s',
    vod_fwd: 'Forward 10s',
    iran_hp_badge: 'Half-price *',
    sort_popular: 'Popular',
    sort_newest: 'Newest',
    sort_rating: 'Top Rated',
    server_suffix: 'srv',
    origin_all: 'All',
    origin_iranian: 'Iranian',
    origin_foreign: 'Foreign',
    import_m3u_file: '+ Import M3U File',
    open_local_video: 'Open Local Video',
    store_all_channels: 'All My Channels',
    store_edition_title: 'TvEasy v0.9 — Microsoft Store Edition',
    sport_schedule: 'Match Schedule',
    sport_iran_live: 'Aparat & Anten',
    cartoons_anime: 'Anime',
    custom_sources: 'Playlists & Sources',
    third_country_note: '* Channels for this country are not preloaded. Click "Refresh" to fetch the latest playlist.',
    see_all: 'See All',
    continue_watching: 'Continue Watching',
    trending_now: 'Trending Now',
    featured_movies: 'Featured - Movie',
    featured_series: 'Featured - Series',
    iranian_cinema: 'Iranian Cinema & Series',
    persian_dubbed: 'Persian Dubbed',
    action_thriller: 'Action & Thriller',
    comedy_family: 'Comedy & Family',
    scifi_drama: 'Sci-Fi & Drama',
    top_rated: 'Top Rated',
    kitsu_trending: 'Kitsu Trending - Anime',
    kitsu_airing: 'Kitsu Top Airing - Anime',
    set_general: 'General',
    set_font_custom: 'Custom Font Scale',
    set_sources_nav: 'Sources & Lists',
    set_about: 'About & Updates',
    add_country: '+ Add Country',
    add_country_title: 'Add or Manage Countries',
    search_countries: 'Search countries…',
    apply: 'Apply',
    selected_count: 'selected',
    kitsu_popular: 'Kitsu Most Popular - Anime',
    kitsu_top_rated: 'Top Rated Anime',
    anime_action: 'Action Anime',
    anime_adventure: 'Adventure Anime',
    anime_comedy: 'Comedy Anime',
    anime_fantasy: 'Fantasy Anime',
    drama_crime: 'Drama & Thriller',
    scifi_cat: 'Sci-Fi',
    featured_animations: 'Featured - Animations',
    cartoons_tv_channels: 'Live Cartoon TV Channels',
    cartoons_live_247: 'Live 24/7 Cartoons',
    sports_featured_football: 'Featured Football Matches',
    sports_live_ppv: 'Live Sports Events',
    sports_aparat_anten: 'Aparat Sport & Anten (Iran Half-Price)',
    sports_tv_channels: 'Live Sports TV Channels',
    sports_nba_ufc: 'NBA & UFC / Combat',
    sports_no_live_title: 'No live matches right now',
    sports_no_live_desc: 'Browse upcoming scheduled matches or jump straight into live Sports TV channels.',
    sports_show_all_matches: 'Show All Matches',
    sports_watch_tv: 'Sports TV Channels',
    watch_match: 'Watch Match',
    github_m3u_hint: 'Paste a direct .m3u URL or any GitHub repo/folder/blob link',
    import_all: 'Import All',
    aparat_geoblock_note: '* Aparat Sport may restrict non-Iran IPs (VPN Error). Outside Iran, use the live fallback sports channels below:',
    open_with_commentator: 'Open (Commentator Picker)',
    upcoming_badge: 'UPCOMING',
    ft_badge: 'FT',
    back_to_home: 'Back to Showcase',
    store_credit_sub: 'Standalone M3U playlist, HLS stream, and local video player',
    store_onboarding_title: 'Your M3U & Local Media Player Is Ready',
    store_onboarding_body: 'Import a .m3u/.m3u8 file from your PC, add your own M3U playlist URL or stream link, or open a local video file to begin.',
    store_dmca_disclaimer: 'This Microsoft Store edition includes official free-to-air public broadcasters alongside user-supplied M3U playlists and local media playback. No copyrighted movies, PPV events, or unauthorized third-party restreams are hosted or included.',
    discover_title: 'Searching for new servers…',
    find_new_servers: 'Find Servers',
    no_new_servers: 'No new working servers found',
    servers_added_count: 'new server(s) added',
    resolving_stream: 'Fetching direct download link…',
    resolving_server_step: 'Checking server',
    syncing_country: 'Syncing channels for',
    iranian_animations: 'Iranian Animations & Cartoons',
    dubbed_cartoons: 'Persian-Dubbed Anime & Animations',
    channel_name_label: 'Channel Name',
    channel_urls_label: 'Stream URL(s) (one per line)',
    logo_label: 'Logo URL (optional)',
    category_label: 'Category',
    playlist_name_label: 'Playlist Name',
    playlist_url_label: 'M3U or GitHub URL',
    cat_general: 'General',
    cat_movies: 'Movies & Series',
    cat_sports: 'Sports',
    cat_kids: 'Kids & Cartoons',
    cat_news: 'News',
    cat_music: 'Music',
    cat_entertainment: 'Entertainment',
    cat_documentary: 'Documentary',
    discover_searching: 'Searching playlists for',
    discover_btn_hint: 'Auto-discover working mirrors'
  }
};

const CATEGORIES = [
  { key: 'ALL', fa: 'همه', en: 'All' },
  { key: 'MOVIES', fa: 'فیلم و سریال', en: 'Movies' },
  { key: 'SPORTS', fa: 'ورزشی', en: 'Sports' },
  { key: 'NEWS', fa: 'خبری', en: 'News' },
  { key: 'MUSIC', fa: 'موسیقی', en: 'Music' },
  { key: 'ENTERTAINMENT', fa: 'سرگرمی', en: 'Entertainment' },
  { key: 'KIDS', fa: 'کودک', en: 'Kids' },
  { key: 'DOCUMENTARY', fa: 'مستند', en: 'Documentary' }
];

const MOVIE_GENRES = [
  { id: null, fa: 'همه ژانرها', en: 'All Genres' },
  { id: 28, fa: 'اکشن', en: 'Action' },
  { id: 35, fa: 'کمدی', en: 'Comedy' },
  { id: 18, fa: 'درام', en: 'Drama' },
  { id: 878, fa: 'علمی‌تخیلی', en: 'Sci-Fi' },
  { id: 53, fa: 'هیجان‌انگیز', en: 'Thriller' },
  { id: 27, fa: 'ترسناک', en: 'Horror' },
  { id: 80, fa: 'جنایی', en: 'Crime' },
  { id: 10749, fa: 'عاشقانه', en: 'Romance' },
  { id: 16, fa: 'انیمیشن', en: 'Animation' },
  { id: 99, fa: 'مستند', en: 'Documentary' },
  { id: 10751, fa: 'خانوادگی', en: 'Family' }
];

const SPORT_FILTERS = [
  { key: 'ALL', fa: 'همه', en: 'All' },
  { key: 'FOOTBALL', fa: 'فوتبال', en: 'Football' },
  { key: 'BASKETBALL', fa: 'بسکتبال', en: 'Basketball' },
  { key: 'UFC', fa: 'UFC و مبارزه', en: 'UFC & Combat' },
  { key: 'WRESTLING', fa: 'کشتی کج', en: 'Wrestling' },
  { key: 'TENNIS', fa: 'تنیس', en: 'Tennis' },
  { key: 'MOTORSPORT', fa: 'موتوراسپورت', en: 'Motorsport' },
  { key: 'OTHER', fa: 'هاکی و سایر', en: 'Hockey & Other' }
];

const state = {
  version: '0.9',
  storeEdition: false,
  settings: { language: 'fa', theme: 'dark', fontScale: 1.0, autoFailover: true, failoverTimeoutSeconds: 12, preferIranHalfPrice: false },
  countries: [],
  enabledCountries: [],
  bookmarks: [],
  customPlaylists: [],
  downloads: [],
  downloadsDir: '',
  downloadManagers: [],
  activeTab: 'tv',
  activeCountry: 'IR_SAT',
  activeCategory: 'ALL',
  channels: [],
  currentChannel: null,
  currentServerIdx: 0,
  isOfflinePlayback: false,
  isMiniMode: false,
  hls: null,
  vodHls: null,
  vodStream: null,
  vodSeeking: false,
  vodSubBlobUrl: null,
  failoverTimer: null,
  sportSubTab: 'schedule',
  activeSportFilter: 'ALL',
  sportLiveOnly: false,
  ppvEvents: [],
  sportsSchedule: [],
  iranLiveSports: null,
  sportsChannels: [],
  cartoonSubTab: 'all',
  cartoonLiveOnly: false,
  failedServerCount: 0,
  discoverTriedForChannelId: null,
  discoverRunning: false,
  cartoonAnimFilter: 'all',
  cartoonAnimOrigin: 'all',
  cartoonCategory: 'ALL',
  cartoonChannels: [],
  cartoonAnims: [],
  cartoonsShowcase: null,
  animeTrending: [],
  animeAiring: [],
  animePopular: [],
  customChannels: [],
  customSourceFilter: 'CUSTOM',
  customCategoryFilter: 'ALL',
  movies: [],
  moviesShowcase: null,
  moviesMediaFilter: 'all',
  moviesOriginFilter: 'all',
  moviesGenreId: null,
  moviesSort: 'popular',
  cartoonAnimSort: 'popular',
  moviesPage: 1,
  moviesLoading: false,
  moviesHasMore: true,
  moviesSearchMode: false,
  moviesShowFullGrid: false,
  cartoonsShowFullGrid: false,
  heroIndexMovies: 0,
  heroIndexCartoons: 0,
  heroIndexSports: 0,
  heroPaused: false,
  heroTimer: null,
  portalServers: [],
  portalTitle: '',
  portalDetectedStream: null,
  portalAutoDownload: false,
  portalBlockedCount: 0
};

const $ = (id) => document.getElementById(id);
const t = (key) => (I18N[state.settings.language] || I18N.fa)[key] || key;
const flagMarkup = (code) => window.TVEASY_FLAGS(code);

function toast(msg) {
  const el = document.createElement('div');
  el.className = 'toast';
  el.textContent = msg;
  $('toastHost').appendChild(el);
  setTimeout(() => el.remove(), 3000);
}

const escapeHtml = (s) =>
  String(s || '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

function categoryLabel(cat) {
  const isFa = state.settings.language !== 'en';
  const upper = String(cat || 'GENERAL').toUpperCase();
  const hit = CATEGORIES.find((c) => c.key === upper);
  if (hit) return isFa ? hit.fa : hit.en;
  if (upper === 'GENERAL') return isFa ? 'عمومی' : 'General';
  if (upper === 'OFFLINE') return isFa ? 'آفلاین' : 'Offline';
  if (upper === 'STREAM') return isFa ? 'استریم' : 'Stream';
  return cat || (isFa ? 'عمومی' : 'General');
}

function sortMediaList(list, sortKey) {
  const arr = [...(list || [])];
  if (sortKey === 'newest') {
    arr.sort((a, b) => (parseInt(b.year, 10) || 0) - (parseInt(a.year, 10) || 0));
  } else if (sortKey === 'rating') {
    arr.sort((a, b) => (parseFloat(b.rating) || 0) - (parseFloat(a.rating) || 0));
  }
  return arr;
}

function posterFallbackHtml(label, iconType = 'sports') {
  const svg = iconType === 'cartoons'
    ? '<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9" fill="none" stroke="currentColor" stroke-width="1.8"/><circle cx="9" cy="10" r="1.2" fill="currentColor"/><circle cx="15" cy="10" r="1.2" fill="currentColor"/><path d="M8 14.3c1.1 1.9 2.5 2.7 4 2.7s2.9-.8 4-2.7" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>'
    : '<svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 2c1.38 0 2.67.35 3.8.97L14.5 7.2h-5L8.2 4.97C9.33 4.35 10.62 4 12 4zm0 16c-1.56 0-3.02-.45-4.25-1.22l1.86-1.62h4.78l1.86 1.62C15.02 19.55 13.56 20 12 20zm3.1-4.5H8.9l-1.9-3.84L10.1 8.5h3.8l3.1 3.16-1.9 3.84z" fill="currentColor"/></svg>';
  const short = String(label || '').trim().slice(0, 22);
  return `<div class="event-poster-fallback">${svg}<span>${escapeHtml(short)}</span></div>`;
}

function matchesSport(text, key) {
  if (key === 'ALL') return true;
  const hay = String(text || '').toLowerCase();
  if (key === 'FOOTBALL') return (hay.includes('football') && !hay.includes('american football')) || /soccer|liga|premier|champions|serie a|bundesliga|varzesh|bein|madrid|fifa/.test(hay);
  if (key === 'BASKETBALL') return /basket|nba|euroleague/.test(hay);
  if (key === 'UFC') return /ufc|mma|fight|box|combat/.test(hay);
  if (key === 'WRESTLING') return /wrestl|wwe|aew/.test(hay);
  if (key === 'TENNIS') return /tennis|atp|wta/.test(hay);
  if (key === 'MOTORSPORT') return /f1|formula|moto|nascar|racing|rally/.test(hay);
  if (key === 'OTHER') return /hockey|nhl|cricket|american football|nfl|rugby|baseball|darts|footy|australian football|golf|volleyball/.test(hay);
  return true;
}

function applyLocaleAndTheme() {
  const lang = state.settings.language === 'en' ? 'en' : 'fa';
  const scale = Math.max(0.60, Math.min(2.00, Number(state.settings.fontScale) || 1));
  document.documentElement.lang = lang;
  document.documentElement.dir = lang === 'fa' ? 'rtl' : 'ltr';
  document.documentElement.dataset.theme = state.settings.theme === 'light' ? 'light' : 'dark';
  document.documentElement.style.setProperty('--font-scale', String(scale));

  $('langTriggerFlag').innerHTML = flagMarkup(lang === 'fa' ? 'FA' : 'EN');
  $('langTriggerLabel').textContent = lang === 'fa' ? 'فارسی' : 'English';
  $('optFlagFa').innerHTML = flagMarkup('FA');
  $('optFlagEn').innerHTML = flagMarkup('EN');

  $('settingLanguage').value = lang;
  $('settingTheme').value = state.settings.theme === 'light' ? 'light' : 'dark';
  const pct = Math.round(scale * 100);
  if ($('settingFontSlider')) $('settingFontSlider').value = String(pct);
  if ($('fontScaleReadout')) $('fontScaleReadout').textContent = `${pct}%`;
  const presetValues = ['0.75', '1', '1.25', '1.5', '1.75'];
  $('settingFontSize').value = presetValues.find((v) => Math.abs(Number(v) - scale) < 0.03) || '1';
  $('settingAutoFailover').checked = Boolean(state.settings.autoFailover);
  $('settingPreferIranHalfPrice').checked = Boolean(state.settings.preferIranHalfPrice);
  $('settingTimeout').value = state.settings.failoverTimeoutSeconds || 12;
  $('settingSweetfoxUrl').value = state.settings.sweetfoxUrl || '';
  $('settingPpvUrl').value = state.settings.ppvUrl || '';
  $('settingDownloadFolder').value = state.downloadsDir;

  document.querySelectorAll('[data-i18n]').forEach((el) => { el.textContent = t(el.dataset.i18n); });
  document.querySelectorAll('[data-i18n-placeholder]').forEach((el) => { el.placeholder = t(el.dataset.i18nPlaceholder); });
  document.querySelectorAll('[data-i18n-title]').forEach((el) => { el.title = t(el.dataset.i18nTitle); });

  if (state.storeEdition) {
    const ct = $('creditTitle');
    const cs = $('updateStatusText');
    const dm = $('storeDmcaNote');
    const pbHeading = document.querySelector('h3[data-i18n="set_playback"]');
    if (ct) ct.textContent = t('store_edition_title');
    if (cs) cs.textContent = t('store_credit_sub');
    if (pbHeading) pbHeading.textContent = t('set_playback_store');
    if (dm) { dm.textContent = t('store_dmca_disclaimer'); dm.classList.remove('hidden'); }
  }

  renderCountries();
  renderCategoryChips();
  renderSportFilterChips();
  renderMovieGenreChips();
  renderDownloads();
  if ($('movieSortSelect')) $('movieSortSelect').value = state.moviesSort;
  if ($('cartoonAnimSortSelect')) $('cartoonAnimSortSelect').value = state.cartoonAnimSort;
  if (state.channels.length) renderChannels();
  if (state.customChannels.length) renderCustomTab();
  if (!state.storeEdition) {
    if (state.movies && state.movies.length && typeof window.renderMovies === 'function') window.renderMovies();
    if ((state.sportsSchedule.length || state.ppvEvents.length || state.iranLiveSports) && typeof window.renderSports === 'function') window.renderSports();
    if ((state.animeTrending.length || state.cartoonAnims.length) && typeof window.renderCartoons === 'function') window.renderCartoons();
  }
}

function switchTab(tab) {
  state.activeTab = tab;
  document.querySelectorAll('.rail-btn[data-tab]').forEach((b) => b.classList.toggle('active', b.dataset.tab === tab));
  document.querySelectorAll('.tab-view').forEach((v) => v.classList.toggle('active', v.id === `tab-${tab}`));
  const video = $('videoPlayer');
  const hasPlayingVideo = Boolean(state.currentChannel && video && !video.paused && !video.ended);
  if (tab === 'tv') {
    document.body.classList.remove('floating-pip');
  } else if (hasPlayingVideo && !state.isMiniMode && !document.body.classList.contains('portal-open') && !document.body.classList.contains('vod-open')) {
    document.body.classList.add('floating-pip');
  } else if (!hasPlayingVideo) {
    document.body.classList.remove('floating-pip');
  }
  if (tab === 'sports') {
    if (!state.sportsSchedule.length) loadSportsSchedule();
    if (!state.ppvEvents.length) loadPpvEvents();
    if (!state.iranLiveSports) loadIranLiveSports();
    if (!state.sportsChannels.length) loadSportsChannels();
    renderSports();
  }
  if (tab === 'cartoons') {
    renderCartoonFilterChips();
    if (!state.cartoonsShowcase && typeof window.loadCartoonsShowcase === 'function') window.loadCartoonsShowcase();
    if (!state.animeTrending.length) loadKitsuAnimeHome();
    if (!state.cartoonAnims.length) loadCartoonAnims();
    if (!state.cartoonChannels.length) loadCartoonChannels();
    if (state.cartoonSubTab === 'live' && !state.ppvEvents.length) loadPpvEvents().then(() => renderCartoons());
    else renderCartoons();
  }
  if (tab === 'custom') loadCustomChannels();
  if (tab === 'movies') {
    if (!state.movies.length) loadMoviesPage(true);
    if (!state.moviesShowcase && typeof window.loadMoviesShowcase === 'function') window.loadMoviesShowcase();
  }
  if (tab === 'downloads') renderDownloads();
}

function renderCountries() {
  const isFa = state.settings.language !== 'en';
  const enabledList = Array.isArray(state.enabledCountries) && state.enabledCountries.length
    ? state.enabledCountries
    : (state.countries || []).slice(0, 14).map((c) => c.code);
  const byCode = new Map((state.countries || []).map((c) => [c.code, c]));
  const enabledItems = [];
  for (const code of enabledList) {
    const def = byCode.get(code);
    if (def) enabledItems.push({ code: def.code, label: isFa ? def.nameFa : def.nameEn });
  }
  const items = [
    { code: 'FAV', label: t('fav_label') },
    { code: 'RECENT', label: t('recent_label') },
    ...enabledItems,
    ...(state.storeEdition ? (state.customPlaylists || []).map((pl) => ({ code: `PL_${pl.id}`, label: pl.name, flagCode: 'CUSTOM' })) : [])
  ];

  const strip = $('countryStrip');
  strip.innerHTML = '';
  for (const item of items) {
    const btn = document.createElement('button');
    btn.className = `country-item${state.activeCountry === item.code ? ' active' : ''}`;
    btn.type = 'button';
    btn.innerHTML = `<span class="flag-circle">${flagMarkup(item.flagCode || item.code)}</span><span>${escapeHtml(item.label)}</span>`;
    btn.onclick = () => {
      state.activeCountry = item.code;
      $('tvCountryTitle').textContent = item.label;
      renderCountries();
      loadChannels();
    };
    strip.appendChild(btn);
  }

  const addBtn = document.createElement('button');
  addBtn.className = 'country-item add-country-btn';
  addBtn.type = 'button';
  addBtn.id = 'btnOpenAddCountry';
  addBtn.innerHTML = `<span class="flag-circle">${flagMarkup('CUSTOM')}</span><span>${escapeHtml(t('add_country'))}</span>`;
  addBtn.onclick = openAddCountryModal;
  strip.appendChild(addBtn);

  const activeItem = items.find((i) => i.code === state.activeCountry);
  if (activeItem) $('tvCountryTitle').textContent = activeItem.label;
}

function openAddCountryModal() {
  const isFa = state.settings.language !== 'en';
  const prevSet = new Set(state.enabledCountries || []);
  const workingSet = new Set(prevSet);

  openModal(t('add_country_title'), (body) => {
    const modalCard = body.closest('.modal-card');
    if (modalCard) modalCard.classList.add('wide');

    body.innerHTML = `
      <input id="cpSearch" class="st-input" placeholder="${escapeHtml(t('search_countries'))}" />
      <div class="country-picker-grid" id="cpGrid"></div>
      <div class="cp-footer">
        <span class="muted" id="cpCount"></span>
        <div class="btn-group">
          <button type="button" class="st-btn" id="cpCancel">${escapeHtml(t('cancel'))}</button>
          <button type="button" class="st-btn primary" id="cpApply">${escapeHtml(t('apply'))}</button>
        </div>
      </div>
    `;

    const grid = body.querySelector('#cpGrid');
    const countEl = body.querySelector('#cpCount');
    const searchEl = body.querySelector('#cpSearch');

    const renderGrid = () => {
      const q = searchEl.value.trim().toLowerCase();
      countEl.textContent = `${workingSet.size} ${t('selected_count')}`;
      grid.innerHTML = '';
      for (const c of state.countries || []) {
        const label = isFa ? c.nameFa : c.nameEn;
        if (q && !`${c.nameEn} ${c.nameFa} ${c.code}`.toLowerCase().includes(q)) continue;
        const selected = workingSet.has(c.code);
        const tile = document.createElement('button');
        tile.type = 'button';
        tile.className = `country-pick-tile${selected ? ' selected' : ''}`;
        tile.innerHTML = `
          <span class="flag-circle">${flagMarkup(c.code)}</span>
          <span class="cp-name">${escapeHtml(label)}</span>
          <span class="cp-check">${selected ? '✓' : '+'}</span>
        `;
        tile.onclick = () => {
          if (workingSet.has(c.code)) workingSet.delete(c.code);
          else workingSet.add(c.code);
          renderGrid();
        };
        grid.appendChild(tile);
      }
    };
    searchEl.oninput = renderGrid;
    body.querySelector('#cpCancel').onclick = () => {
      if (modalCard) modalCard.classList.remove('wide');
      closeModal();
    };
    body.querySelector('#cpApply').onclick = async () => {
      const nextCodes = Array.from(workingSet);
      const newlyAdded = nextCodes.find((c) => !prevSet.has(c));
      try {
        const res = await window.tveasy.setEnabledCountries(nextCodes);
        state.enabledCountries = res.enabledCountries || nextCodes;
        if (newlyAdded) state.activeCountry = newlyAdded;
        else if (!state.enabledCountries.includes(state.activeCountry) && !['FAV', 'RECENT'].includes(state.activeCountry)) {
          state.activeCountry = state.enabledCountries[0] || 'FAV';
        }
        if (modalCard) modalCard.classList.remove('wide');
        closeModal();
        renderCountries();
        await loadChannels();
      } catch (e) { toast(e.message); }
    };
    renderGrid();
  });
}

function renderCategoryChips() {
  const isFa = state.settings.language !== 'en';
  const box = $('categoryChips');
  box.innerHTML = '';
  for (const c of CATEGORIES) {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = `chip${state.activeCategory === c.key ? ' active' : ''}`;
    btn.textContent = isFa ? c.fa : c.en;
    btn.onclick = () => {
      state.activeCategory = c.key;
      renderCategoryChips();
      loadChannels();
    };
    box.appendChild(btn);
  }
}

async function loadChannels() {
  const query = $('tvSearchInput').value.trim();
  state.channels = await window.tveasy.listChannels({
    countryCode: state.activeCountry,
    category: state.activeCategory,
    query
  });
  renderChannels();
}

function renderChannels() {
  const box = $('channelList');
  box.innerHTML = '';
  if (!state.channels.length) {
    if (state.storeEdition) {
      const card = document.createElement('div');
      card.className = 'store-onboarding-card';
      card.innerHTML = `
        <h4>${escapeHtml(t('store_onboarding_title'))}</h4>
        <p>${escapeHtml(t('store_onboarding_body'))}</p>
        <div class="store-onboarding-actions">
          <button type="button" class="btn primary" id="onbImportFile">${escapeHtml(t('import_m3u_file'))}</button>
          <button type="button" class="btn" id="onbAddM3uUrl">${escapeHtml(t('custom_add_m3u'))}</button>
          <button type="button" class="btn" id="onbAddStream">${escapeHtml(t('custom_add_channel'))}</button>
          <button type="button" class="btn" id="onbOpenLocal">${escapeHtml(t('open_local_video'))}</button>
        </div>
        <div class="dmca-note">${escapeHtml(t('store_dmca_disclaimer'))}</div>
      `;
      card.querySelector('#onbImportFile').onclick = handleImportPlaylistFile;
      card.querySelector('#onbAddM3uUrl').onclick = openAddCustomM3uModal;
      card.querySelector('#onbAddStream').onclick = openAddCustomChannelModal;
      card.querySelector('#onbOpenLocal').onclick = handleOpenLocalVideo;
      box.appendChild(card);
    } else {
      const preloaded = new Set(['FAV', 'RECENT', 'CUSTOM', 'IR_SAT', 'IR', 'TR', 'SPORTS', 'US', 'UK', 'DE', 'FR', 'IT', 'ES', 'CA']);
      const isThird = !preloaded.has(state.activeCountry) && !String(state.activeCountry).startsWith('PL_');
      if (isThird && !$('tvSearchInput').value.trim()) {
        const note = document.createElement('div');
        note.className = 'third-country-note';
        note.innerHTML = `<span>${escapeHtml(t('third_country_note'))}</span><button type="button" class="btn primary" id="btnThirdSyncNow">↻ ${escapeHtml(t('refresh'))}</button>`;
        note.querySelector('#btnThirdSyncNow').onclick = () => $('btnSyncCountry').click();
        box.appendChild(note);
      } else {
        box.innerHTML = `<p class="muted" style="padding:14px;text-align:center">${escapeHtml(t('empty_channels'))}</p>`;
      }
    }
    return;
  }
  for (const ch of state.channels) {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = `channel-card${state.currentChannel && state.currentChannel.id === ch.id ? ' active' : ''}`;
    const initials = String(ch.name || 'TV').slice(0, 2).toUpperCase();
    const logoHtml = ch.logoUrl
      ? `<img src="${escapeHtml(ch.logoUrl)}" alt="" onerror="const p=this.parentNode;this.remove();if(p)p.textContent='${escapeHtml(initials)}';" />`
      : escapeHtml(initials);
    btn.innerHTML = `
      <div class="ch-logo">${logoHtml}</div>
      <div class="ch-info">
        <div class="ch-name">${ch.isFavorite ? '★ ' : ''}${escapeHtml(ch.name)}</div>
        <div class="ch-meta">
          <span class="mini-tag">${escapeHtml(categoryLabel(ch.category))}</span>
          <span>${ch.servers.length} ${escapeHtml(t('server_suffix'))}</span>
        </div>
      </div>
    `;
    btn.onclick = () => playChannel(ch, ch.lastWorkingServerIndex || 0);
    box.appendChild(btn);
  }
}

function destroyHls() {
  if (state.failoverTimer) {
    clearTimeout(state.failoverTimer);
    state.failoverTimer = null;
  }
  if (state.hls) {
    state.hls.destroy();
    state.hls = null;
  }
}

function stopCinemaPlayback() {
  destroyHls();
  const v = $('videoPlayer');
  if (v) {
    try { v.pause(); } catch (_) {}
    v.removeAttribute('src');
    try { v.load(); } catch (_) {}
  }
  state.currentChannel = null;
  state.isOfflinePlayback = false;
  document.body.classList.remove('floating-pip');
  $('videoPlaceholder')?.classList.remove('hidden');
}

function formatVodTime(sec) {
  const s = Math.max(0, Math.floor(Number(sec) || 0));
  const h = Math.floor(s / 3600);
  const m = Math.floor((s % 3600) / 60);
  const r = s % 60;
  const pad = (n) => String(n).padStart(2, '0');
  return h > 0 ? `${h}:${pad(m)}:${pad(r)}` : `${pad(m)}:${pad(r)}`;
}

function closeVodPopovers() {
  $('vodAudioPopover')?.classList.add('hidden');
  $('vodSubPopover')?.classList.add('hidden');
  $('vodQualityPopover')?.classList.add('hidden');
  $('vodSpeedPopover')?.classList.add('hidden');
}

function updateVodPlayPauseIcon(paused) {
  const svg = $('vodPlayPauseSvg');
  if (!svg) return;
  svg.innerHTML = paused
    ? '<path d="M8 5v14l11-7z" fill="currentColor"/>'
    : '<path d="M6 19h4V5H6v14zm8-14v14h4V5h-4z" fill="currentColor"/>';
}

function updateVodMuteIcon(muted) {
  const svg = $('vodMuteSvg');
  if (!svg) return;
  svg.innerHTML = muted
    ? '<path d="M16.5 12c0-1.77-1.02-3.29-2.5-4.03v2.21l2.45 2.45c.03-.2.05-.41.05-.63zm2.5 0c0 .94-.2 1.82-.54 2.64l1.51 1.51C20.63 14.91 21 13.5 21 12c0-4.28-2.99-7.86-7-8.77v2.06c2.89.86 5 3.54 5 6.71zM4.27 3L3 4.27 7.73 9H3v6h4l5 5v-6.73l4.25 4.25c-.67.52-1.42.93-2.25 1.18v2.06c1.38-.31 2.63-.95 3.69-1.81L19.73 21 21 19.73l-9-9L4.27 3z" fill="currentColor"/>'
    : '<path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z" fill="currentColor"/>';
}

function showVodStatus(msg, persistMs = 2400) {
  const el = $('vodStatusPill');
  if (!el) return;
  el.textContent = msg;
  el.classList.remove('hidden');
  clearTimeout(el._t);
  if (persistMs > 0) el._t = setTimeout(() => el.classList.add('hidden'), persistMs);
}

function clearLocalVodTracks() {
  const v = $('vodVideo');
  if (v) v.querySelectorAll('track[data-local="1"]').forEach((n) => n.remove());
  if (state.vodSubBlobUrl) {
    try { URL.revokeObjectURL(state.vodSubBlobUrl); } catch (_) {}
    state.vodSubBlobUrl = null;
  }
}

function closeVodPlayer() {
  closeVodPopovers();
  if (state.vodHls) {
    state.vodHls.destroy();
    state.vodHls = null;
  }
  const v = $('vodVideo');
  if (v) {
    try { v.pause(); } catch (_) {}
    clearLocalVodTracks();
    v.removeAttribute('src');
    try { v.load(); } catch (_) {}
  }
  state.vodStream = null;
  state.vodSeeking = false;
  document.body.classList.remove('vod-open', 'vod-pip');
  $('vodOverlay')?.classList.add('hidden');
  $('vodStatusPill')?.classList.add('hidden');
}

function refreshVodMenus(hls) {
  if (!hls || state.vodHls !== hls) return;
  const levels = (hls.levels || []).map((lv, idx) => ({ idx, height: lv.height || 0 }));
  const qPop = $('vodQualityPopover');
  if (qPop && levels.length > 0) {
    qPop.innerHTML = '';
    const addQ = (lvl, label) => {
      const b = document.createElement('button');
      b.type = 'button';
      b.className = `hud-pop-item${hls.currentLevel === lvl ? ' active' : ''}`;
      b.textContent = label;
      b.onclick = () => {
        if (state.vodHls) state.vodHls.currentLevel = lvl;
        $('btnVodQuality').textContent = label;
        qPop.querySelectorAll('.hud-pop-item').forEach((n) => n.classList.remove('active'));
        b.classList.add('active');
        closeVodPopovers();
      };
      qPop.appendChild(b);
    };
    addQ(-1, 'Auto');
    levels.sort((a, b) => b.height - a.height).forEach((lv) => {
      addQ(lv.idx, lv.height ? `${lv.height}p` : `L${lv.idx + 1}`);
    });
    $('btnVodQuality').textContent = hls.currentLevel >= 0
      ? `${(hls.levels[hls.currentLevel]?.height || '?')}p`
      : 'Auto';
    $('vodQualityAnchor').classList.remove('hidden');
  }

  const aTracks = hls.audioTracks || [];
  if (aTracks.length > 1) {
    const aPop = $('vodAudioPopover');
    aPop.innerHTML = '';
    const activeIdx = hls.audioTrack >= 0 ? hls.audioTrack : 0;
    aTracks.forEach((tr, ti) => {
      const b = document.createElement('button');
      b.type = 'button';
      b.className = `hud-pop-item${ti === activeIdx ? ' active' : ''}`;
      b.textContent = formatAudioTrackLabel(tr, ti);
      b.onclick = () => {
        hls.audioTrack = ti;
        $('btnVodAudio').textContent = /persian|farsi|\bfa\b/i.test(`${tr.lang} ${tr.name}`) ? t('audio_persian') : t('audio_orig');
        aPop.querySelectorAll('.hud-pop-item').forEach((n) => n.classList.remove('active'));
        b.classList.add('active');
        closeVodPopovers();
      };
      aPop.appendChild(b);
    });
    const curTr = aTracks[activeIdx];
    $('btnVodAudio').textContent = curTr && /persian|farsi|\bfa\b/i.test(`${curTr.lang} ${curTr.name}`) ? t('audio_persian') : t('audio_orig');
    $('vodAudioAnchor').classList.remove('hidden');
  } else {
    $('vodAudioAnchor').classList.add('hidden');
  }

  renderVodSubMenu(hls);
}

function renderVodSubMenu(hls) {
  const sPop = $('vodSubPopover');
  if (!sPop) return;
  sPop.innerHTML = '';
  const v = $('vodVideo');
  const addSub = (active, label, onClick) => {
    const b = document.createElement('button');
    b.type = 'button';
    b.className = `hud-pop-item${active ? ' active' : ''}`;
    b.textContent = label;
    b.onclick = () => { onClick(); closeVodPopovers(); };
    sPop.appendChild(b);
  };
  const hlsSubs = (hls && hls.subtitleTracks) || [];
  const hasLocal = Boolean(state.vodSubBlobUrl);
  addSub(!hasLocal && (!hls || hls.subtitleTrack === -1), t('sub_off'), () => {
    if (hls) { hls.subtitleTrack = -1; hls.subtitleDisplay = false; }
    if (v) Array.from(v.textTracks || []).forEach((tr) => { tr.mode = 'disabled'; });
    renderVodSubMenu(hls);
  });
  hlsSubs.forEach((tr, si) => {
    addSub(hls.subtitleTrack === si, tr.name || tr.lang || `Sub ${si + 1}`, () => {
      if (v) Array.from(v.textTracks || []).forEach((tt) => { tt.mode = 'disabled'; });
      hls.subtitleTrack = si;
      hls.subtitleDisplay = true;
      renderVodSubMenu(hls);
    });
  });
  const loadBtn = document.createElement('button');
  loadBtn.type = 'button';
  loadBtn.className = 'hud-pop-item';
  loadBtn.textContent = t('vod_load_sub');
  loadBtn.onclick = () => {
    closeVodPopovers();
    $('vodSubFileInput')?.click();
  };
  sPop.appendChild(loadBtn);
}

function renderVodSpeedMenu() {
  const pop = $('vodSpeedPopover');
  if (!pop) return;
  pop.innerHTML = '';
  const v = $('vodVideo');
  const cur = v ? v.playbackRate : 1;
  [0.75, 1, 1.25, 1.5, 2].forEach((rate) => {
    const b = document.createElement('button');
    b.type = 'button';
    b.className = `hud-pop-item${Math.abs(cur - rate) < 0.01 ? ' active' : ''}`;
    b.textContent = `${rate}x`;
    b.onclick = () => {
      if (v) v.playbackRate = rate;
      $('btnVodSpeed').textContent = `${rate}x`;
      renderVodSpeedMenu();
      closeVodPopovers();
    };
    pop.appendChild(b);
  });
}

async function openVodPlayer({ title, url, referer = '', userAgent = '', cookie = '', offline = false, isIranHalfPrice = false, seriesCtx = null }) {
  stopCinemaPlayback();
  window.closeSportsInlinePlayer?.();
  closePortal();
  closeVodPlayer();

  const ir = Boolean(isIranHalfPrice);
  state.vodStream = { title, url, referer, userAgent, cookie, offline, isIranHalfPrice: ir };
  state.vodSeriesCtx = seriesCtx || null;
  renderSeriesNav('vod', seriesCtx);

  $('vodTitle').textContent = title || 'TvEasy';
  $('vodTimeCur').textContent = '00:00';
  $('vodTimeDur').textContent = '00:00';
  $('vodSeekBar').value = '0';
  $('vodIranBadge').classList.toggle('hidden', !ir);
  $('vodIranNote').textContent = t('iran_hp_note');
  $('vodIranNote').classList.toggle('hidden', !ir);
  $('vodDownloadBtn').classList.toggle('hidden', state.storeEdition || Boolean(offline));
  $('vodAudioAnchor').classList.add('hidden');
  $('vodQualityAnchor').classList.add('hidden');
  $('btnVodSpeed').textContent = '1x';
  renderVodSubMenu(null);
  renderVodSpeedMenu();

  document.body.classList.add('vod-open');
  document.body.classList.remove('floating-pip');
  $('vodOverlay').classList.remove('hidden');

  await window.tveasy.setStreamHeaders(offline ? { url: '' } : { url, referer, userAgent });

  const v = $('vodVideo');
  v.playbackRate = 1;
  const isHls = !offline && (/\.m3u8/i.test(url) || /\/hls\//i.test(url));
  if (isHls && window.Hls && window.Hls.isSupported()) {
    const hls = new window.Hls({ enableWorker: true, lowLatencyMode: false, maxBufferLength: 30 });
    state.vodHls = hls;
    hls.loadSource(url);
    hls.attachMedia(v);
    hls.on(window.Hls.Events.MANIFEST_PARSED, () => {
      v.play().catch(() => {});
      refreshVodMenus(hls);
    });
    hls.on(window.Hls.Events.AUDIO_TRACKS_UPDATED, () => refreshVodMenus(hls));
    hls.on(window.Hls.Events.SUBTITLE_TRACKS_UPDATED, () => refreshVodMenus(hls));
    hls.on(window.Hls.Events.ERROR, (_e, data) => {
      if (data && data.fatal) showVodStatus('Playback error', 4000);
    });
  } else {
    v.src = url;
    v.play().catch(() => {});
  }
}

function showPlayerStatus(msg, persistMs = 2400) {
  const el = $('playerStatusToast');
  el.textContent = msg;
  el.classList.remove('hidden');
  clearTimeout(el._t);
  if (persistMs > 0) el._t = setTimeout(() => el.classList.add('hidden'), persistMs);
}

function closeHudPopovers() {
  $('serverPopover').classList.add('hidden');
  $('qualityPopover').classList.add('hidden');
  $('audioPopover').classList.add('hidden');
  $('subPopover').classList.add('hidden');
}

function formatAudioTrackLabel(track, idx) {
  const raw = `${track.lang || ''} ${track.name || ''}`.toLowerCase();
  if (/persian|farsi|\bfa\b|\bper\b|\bfas\b/.test(raw)) return `${t('audio_persian')} (${track.name || 'FA'})`;
  if (/english|\ben\b|\beng\b/.test(raw)) return `${t('audio_orig')} (${track.name || 'EN'})`;
  return track.name || track.lang || `Track ${idx + 1}`;
}

function localizedMovieTitle(item) {
  if (!item) return '';
  const hasFa = /[\u0600-\u06FF]/.test(String(item.titleFa || ''));
  if (state.settings.language !== 'en' && hasFa) return item.titleFa;
  return item.titleEn || item.title || item.titleFa || '';
}

function updatePlayPauseIcon(paused) {
  $('playPauseSvg').innerHTML = paused
    ? '<path d="M8 5v14l11-7z" fill="currentColor"/>'
    : '<path d="M6 19h4V5H6v14zm8-14v14h4V5h-4z" fill="currentColor"/>';
}

function updateMuteIcon(muted) {
  $('muteSvg').innerHTML = muted
    ? '<path d="M16.5 12c0-1.77-1.02-3.29-2.5-4.03v2.21l2.45 2.45c.03-.2.05-.41.05-.63zm2.5 0c0 .94-.2 1.82-.54 2.64l1.51 1.51C20.63 14.91 21 13.5 21 12c0-4.28-2.99-7.86-7-8.77v2.06c2.89.86 5 3.54 5 6.71zM4.27 3L3 4.27 7.73 9H3v6h4l5 5v-6.73l4.25 4.25c-.67.52-1.42.93-2.25 1.18v2.06c1.38-.31 2.63-.95 3.69-1.81L19.73 21 21 19.73l-9-9L4.27 3z" fill="currentColor"/>'
    : '<path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z" fill="currentColor"/>';
}

function updateFavIcon(isFav) {
  $('favSvg').innerHTML = isFav
    ? '<path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z" fill="#fbbf24"/>'
    : '<path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z" fill="none" stroke="currentColor" stroke-width="1.9"/>';
}

async function playDirectStream({ title, url, referer = '', userAgent = '', cookie = '', offline = false, isVod = false, isIranHalfPrice = false }) {
  if (isVod || offline || isIranHalfPrice) {
    return openVodPlayer({ title, url, referer, userAgent, cookie, offline, isIranHalfPrice });
  }
  closeVodPlayer();
  closePortal();
  state.isOfflinePlayback = offline;
  state.currentChannel = {
    id: `DIRECT:${url}`,
    name: title,
    category: offline ? 'OFFLINE' : 'STREAM',
    isFavorite: false,
    servers: [{ url, label: offline ? 'Local File' : 'Stream', referer, userAgent, cookie, isIranHalfPrice: false }]
  };
  state.currentServerIdx = 0;
  switchTab('tv');
  await startStreamAt(0);
}

async function playChannel(ch, serverIdx = 0) {
  window.closeSportsInlinePlayer?.();
  closeVodPlayer();
  closePortal();
  state.isOfflinePlayback = false;
  state.currentChannel = ch;
  state.failedServerCount = 0;
  state.discoverTriedForChannelId = null;
  hideDiscoverOverlay();
  state.currentServerIdx = Math.max(0, Math.min(serverIdx, ch.servers.length - 1));
  if (!String(ch.id).startsWith('DIRECT:')) window.tveasy.recordWatch(ch.id);
  renderChannels();
  await startStreamAt(state.currentServerIdx);
}

function hideDiscoverOverlay() {
  $('discoverOverlay')?.classList.add('hidden');
  state.discoverRunning = false;
}

async function triggerDiscoverServers(ch = state.currentChannel) {
  if (!ch || state.storeEdition || state.discoverRunning || !window.tveasy.discoverServers) return;
  state.discoverRunning = true;
  state.discoverTriedForChannelId = ch.id;
  const ov = $('discoverOverlay');
  const txt = $('discoverProgressText');
  if (txt) txt.textContent = `${t('discover_searching')} ${ch.name}…`;
  ov?.classList.remove('hidden');
  try {
    const res = await window.tveasy.discoverServers({
      channelId: ch.id,
      channelName: ch.name,
      countryCode: ch.countryCode || 'SPORTS',
      existingUrls: (ch.servers || []).map((s) => s.url)
    });
    hideDiscoverOverlay();
    if (res && res.cancelled) return;
    if (res && res.ok && res.addedServers && res.addedServers.length) {
      if (res.channel) state.currentChannel = res.channel;
      else ch.servers = [...(ch.servers || []), ...res.addedServers];
      const newIdx = Math.max(0, state.currentChannel.servers.length - res.addedServers.length);
      state.failedServerCount = 0;
      toast(`${res.addedServers.length} ${t('servers_added_count')}`);
      showPlayerStatus(`S${newIdx + 1} / ${state.currentChannel.servers.length}`, 2200);
      await startStreamAt(newIdx);
    } else {
      showPlayerStatus(t('no_new_servers'), 3500);
    }
  } catch (_) {
    hideDiscoverOverlay();
    showPlayerStatus(t('no_new_servers'), 3000);
  }
}

async function startStreamAt(idx) {
  const ch = state.currentChannel;
  if (!ch || !ch.servers || !ch.servers.length) return;
  state.currentServerIdx = idx;
  const srv = ch.servers[idx];

  closeHudPopovers();
  destroyHls();
  const video = $('videoPlayer');
  $('videoPlaceholder').classList.add('hidden');
  $('hudChannelTitle').textContent = ch.name;
  $('nowPlayingName').textContent = ch.name;
  $('nowPlayingMeta').textContent = srv.label ? `• ${srv.label}` : '';
  $('hudBadgeLabel').textContent = state.isOfflinePlayback ? 'OFFLINE' : (ch.category === 'MOVIE' ? 'MOVIE' : 'LIVE');
  $('hudServerBadge').textContent = `${idx + 1} / ${ch.servers.length}`;
  $('btnServerMenu').textContent = `S${idx + 1}`;
  updateFavIcon(Boolean(ch.isFavorite));

  const srvPop = $('serverPopover');
  srvPop.innerHTML = '';
  const pills = $('serverPills');
  pills.innerHTML = '';
  let anyIranSrv = false;
  ch.servers.forEach((s, i) => {
    const isIr = Boolean(s.isIranHalfPrice);
    if (isIr) anyIranSrv = true;
    const irImg = isIr ? '<img src="../assets/ic_flag_ir.png" class="inline-ir-flag" alt="IR" />' : '';
    const item = document.createElement('button');
    item.type = 'button';
    item.className = `hud-pop-item${i === idx ? ' active' : ''}`;
    item.innerHTML = `${irImg}${i + 1}. ${escapeHtml(s.label || 'Server')}`;
    item.onclick = () => { closeHudPopovers(); startStreamAt(i); };
    srvPop.appendChild(item);

    const p = document.createElement('button');
    p.type = 'button';
    p.className = `chip${i === idx ? ' active' : ''}`;
    p.innerHTML = `${irImg}S${i + 1}${isIr ? '*' : ''}`;
    p.title = `${s.label || s.url}${isIr ? ' — نیم‌بها' : ''}`;
    p.onclick = () => startStreamAt(i);
    pills.appendChild(p);
  });
  if (anyIranSrv) {
    const note = document.createElement('div');
    note.className = 'hud-popover-note';
    note.textContent = t('iran_hp_note');
    srvPop.appendChild(note);
  }
  const liveNote = $('liveIranNote');
  if (liveNote) {
    liveNote.textContent = t('iran_hp_note');
    liveNote.classList.toggle('hidden', !anyIranSrv);
  }

  $('qualityAnchor').classList.add('hidden');
  $('audioAnchor').classList.add('hidden');
  $('subAnchor').classList.add('hidden');
  $('btnHudDownload').classList.toggle('hidden', state.storeEdition || state.isOfflinePlayback || !srv.isIranHalfPrice);
  $('btnHudDownload').onclick = () => {
    if (srv.url && !state.storeEdition) showDownloadOptions({ url: srv.url, referer: srv.referer || '' });
  };
  await window.tveasy.setStreamHeaders(state.isOfflinePlayback ? { url: '' } : {
    url: srv.url,
    referer: srv.referer || '',
    userAgent: srv.userAgent || ''
  });

  const scheduleFailover = () => {
    if (state.isOfflinePlayback || !state.settings.autoFailover) return;
    const ms = Math.max(5, Number(state.settings.failoverTimeoutSeconds) || 12) * 1000;
    state.failoverTimer = setTimeout(() => {
      state.failedServerCount = (state.failedServerCount || 0) + 1;
      if (state.failedServerCount >= ch.servers.length && state.discoverTriedForChannelId !== ch.id && !state.storeEdition && !String(ch.id).startsWith('DIRECT:')) {
        triggerDiscoverServers(ch);
        return;
      }
      if (ch.servers.length <= 1) return;
      const next = (state.currentServerIdx + 1) % ch.servers.length;
      showPlayerStatus(`S${next + 1} / ${ch.servers.length}`);
      startStreamAt(next);
    }, ms);
  };

  const isHls = !state.isOfflinePlayback && (/\.m3u8/i.test(srv.url) || /\/hls\//i.test(srv.url));
  if (isHls && window.Hls && window.Hls.isSupported()) {
    const hls = new window.Hls({ enableWorker: true, lowLatencyMode: false, maxBufferLength: 24 });
    state.hls = hls;
    hls.loadSource(srv.url);
    hls.attachMedia(video);
    scheduleFailover();

    hls.on(window.Hls.Events.MANIFEST_PARSED, (_e, data) => {
      clearTimeout(state.failoverTimer);
      state.failedServerCount = 0;
      video.play().catch(() => {});
      if (!String(ch.id).startsWith('DIRECT:')) window.tveasy.saveWorkingServer(ch.id, idx);
      if (data.levels && data.levels.length > 1) {
        const qPop = $('qualityPopover');
        qPop.innerHTML = '';
        const addQ = (lvl, label) => {
          const qb = document.createElement('button');
          qb.type = 'button';
          qb.className = `hud-pop-item${lvl === -1 ? ' active' : ''}`;
          qb.textContent = label;
          qb.onclick = () => {
            if (state.hls) state.hls.currentLevel = lvl;
            $('btnQualityMenu').textContent = label;
            qPop.querySelectorAll('.hud-pop-item').forEach((n) => n.classList.remove('active'));
            qb.classList.add('active');
            closeHudPopovers();
          };
          qPop.appendChild(qb);
        };
        addQ(-1, 'Auto');
        data.levels.forEach((lv, li) => addQ(li, lv.height ? `${lv.height}p` : `L${li + 1}`));
        $('btnQualityMenu').textContent = 'Auto';
        $('qualityAnchor').classList.remove('hidden');
      }
      refreshHlsAudioAndSubMenus(hls);
    });
    hls.on(window.Hls.Events.AUDIO_TRACKS_UPDATED, () => refreshHlsAudioAndSubMenus(hls));
    hls.on(window.Hls.Events.SUBTITLE_TRACKS_UPDATED, () => refreshHlsAudioAndSubMenus(hls));

    hls.on(window.Hls.Events.ERROR, (_e, data) => {
      if (data && data.fatal) {
        clearTimeout(state.failoverTimer);
        state.failedServerCount = (state.failedServerCount || 0) + 1;
        if (state.failedServerCount >= ch.servers.length && state.discoverTriedForChannelId !== ch.id && !state.storeEdition && !String(ch.id).startsWith('DIRECT:')) {
          triggerDiscoverServers(ch);
          return;
        }
        if (ch.servers.length > 1 && state.settings.autoFailover) {
          const next = (state.currentServerIdx + 1) % ch.servers.length;
          showPlayerStatus(`S${next + 1} / ${ch.servers.length}`);
          setTimeout(() => startStreamAt(next), 400);
        } else {
          showPlayerStatus('Stream failed', 3500);
        }
      }
    });
  } else {
    video.src = srv.url;
    video.play().catch(() => {});
    scheduleFailover();
    video.onplaying = () => {
      clearTimeout(state.failoverTimer);
      state.failedServerCount = 0;
      if (!String(ch.id).startsWith('DIRECT:')) window.tveasy.saveWorkingServer(ch.id, idx);
    };
    video.onerror = () => {
      clearTimeout(state.failoverTimer);
      state.failedServerCount = (state.failedServerCount || 0) + 1;
      if (state.failedServerCount >= ch.servers.length && state.discoverTriedForChannelId !== ch.id && !state.storeEdition && !String(ch.id).startsWith('DIRECT:')) {
        triggerDiscoverServers(ch);
        return;
      }
      if (!state.isOfflinePlayback && ch.servers.length > 1 && state.settings.autoFailover) {
        const next = (state.currentServerIdx + 1) % ch.servers.length;
        showPlayerStatus(`S${next + 1} / ${ch.servers.length}`);
        setTimeout(() => startStreamAt(next), 400);
      } else {
        showPlayerStatus('Playback error', 3500);
      }
    };
  }
}

/* ===== Sports (with Category Filters & LIVE indicator/filter) ===== */
function formatEventTime(epochSec) {
  const n = Number(epochSec || 0);
  if (!n || n <= 0) return '';
  try {
    return new Date(n * 1000).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  } catch (_) {
    return '';
  }
}

function renderSportFilterChips() {
  const isFa = state.settings.language !== 'en';
  const box = $('sportFilterChips');
  box.innerHTML = '';

  const sportsOnly = state.ppvEvents.filter((e) => !e.bucket || e.bucket === 'SPORTS');
  const liveCount = state.sportSubTab === 'events'
    ? sportsOnly.filter((e) => e.isLive).length
    : state.sportsChannels.length;
  const liveBtn = document.createElement('button');
  liveBtn.type = 'button';
  liveBtn.className = `chip live-chip-btn${state.sportLiveOnly ? ' active' : ''}`;
  liveBtn.innerHTML = `<i></i><span>${escapeHtml(t('live_badge'))}${liveCount > 0 ? ` (${liveCount})` : ''}</span>`;
  liveBtn.onclick = () => {
    state.sportLiveOnly = !state.sportLiveOnly;
    renderSportFilterChips();
    renderSports();
  };
  box.appendChild(liveBtn);

  for (const s of SPORT_FILTERS) {
    const b = document.createElement('button');
    b.type = 'button';
    b.className = `chip${state.activeSportFilter === s.key ? ' active' : ''}`;
    b.textContent = isFa ? s.fa : s.en;
    b.onclick = () => {
      state.activeSportFilter = s.key;
      renderSportFilterChips();
      renderSports();
    };
    box.appendChild(b);
  }
}

function renderSeriesNav(target, ctx) {
  const wrap = $(target === 'vod' ? 'vodSeriesNav' : 'portalSeriesNav');
  const sSel = $(target === 'vod' ? 'vodSeasonSelect' : 'portalSeasonSelect');
  const eSel = $(target === 'vod' ? 'vodEpisodeSelect' : 'portalEpisodeSelect');
  const pBtn = $(target === 'vod' ? 'vodPrevEp' : 'portalPrevEp');
  const nBtn = $(target === 'vod' ? 'vodNextEp' : 'portalNextEp');
  if (!wrap || !sSel || !eSel || !pBtn || !nBtn) return;

  if (!ctx || !Array.isArray(ctx.seasons) || !ctx.seasons.length) {
    wrap.classList.add('hidden');
    return;
  }
  wrap.classList.remove('hidden');

  if (ctx.source === 'movieland') {
    const sIdx = Math.max(0, Math.min(ctx.seasonIdx || 0, ctx.seasons.length - 1));
    const season = ctx.seasons[sIdx];
    const eps = season.episodes || [];
    const eIdx = Math.max(0, Math.min(ctx.epIdx || 0, Math.max(0, eps.length - 1)));
    ctx.seasonIdx = sIdx;
    ctx.epIdx = eIdx;

    sSel.innerHTML = ctx.seasons.map((s, i) => `<option value="${i}"${i === sIdx ? ' selected' : ''}>S${s.seasonNumber}</option>`).join('');
    eSel.innerHTML = eps.map((ep, i) => `<option value="${i}"${i === eIdx ? ' selected' : ''}>E${ep.number}</option>`).join('');

    const hasPrev = eIdx > 0 || sIdx > 0;
    const hasNext = eIdx < eps.length - 1 || sIdx < ctx.seasons.length - 1;
    pBtn.disabled = !hasPrev;
    nBtn.disabled = !hasNext;

    const switchMl = async (ns, ne) => {
      const targetSeason = ctx.seasons[ns];
      const targetEp = targetSeason?.episodes?.[ne];
      if (!targetEp) return;
      showVodStatus('Loading…', 0);
      const stream = await window.tveasy.fetchMovieLandEpisodeStream(targetEp.uid || targetEp.id).catch(() => null);
      if (!stream || !stream.url) { showVodStatus('Stream unavailable', 3000); return; }
      const nextTitle = `${ctx.displayTitle} S${targetSeason.seasonNumber}E${targetEp.number}`;
      openVodPlayer({
        title: nextTitle,
        url: stream.url,
        referer: stream.referer,
        isIranHalfPrice: true,
        seriesCtx: { ...ctx, seasonIdx: ns, epIdx: ne }
      });
    };
    sSel.onchange = () => switchMl(Number(sSel.value), 0);
    eSel.onchange = () => switchMl(sIdx, Number(eSel.value));
    pBtn.onclick = () => {
      if (eIdx > 0) switchMl(sIdx, eIdx - 1);
      else if (sIdx > 0) {
        const prevEps = ctx.seasons[sIdx - 1].episodes || [];
        if (prevEps.length) switchMl(sIdx - 1, prevEps.length - 1);
      }
    };
    nBtn.onclick = () => {
      if (eIdx < eps.length - 1) switchMl(sIdx, eIdx + 1);
      else if (sIdx < ctx.seasons.length - 1) switchMl(sIdx + 1, 0);
    };
    return;
  }

  // SweetFox / TMDB series switcher inside Portal
  const sIdx = Math.max(0, ctx.seasons.findIndex((s) => s.seasonNumber === ctx.seasonNumber));
  const curSeason = ctx.seasons[sIdx];
  const maxEp = Math.max(1, Math.min(200, curSeason.episodeCount || 12));
  const curEp = Math.max(1, Math.min(maxEp, ctx.episodeNumber || 1));
  ctx.seasonNumber = curSeason.seasonNumber;
  ctx.episodeNumber = curEp;

  sSel.innerHTML = ctx.seasons.map((s) => `<option value="${s.seasonNumber}"${s.seasonNumber === curSeason.seasonNumber ? ' selected' : ''}>S${s.seasonNumber}</option>`).join('');
  let epOpts = '';
  for (let i = 1; i <= maxEp; i++) epOpts += `<option value="${i}"${i === curEp ? ' selected' : ''}>E${i}</option>`;
  eSel.innerHTML = epOpts;

  pBtn.disabled = !(curEp > 1 || sIdx > 0);
  nBtn.disabled = !(curEp < maxEp || sIdx < ctx.seasons.length - 1);

  const switchSf = async (sn, en) => {
    const servers = await window.tveasy.buildSweetFoxServers({ mediaType: 'tv', tmdbId: ctx.tmdbId, season: sn, episode: en });
    const nextCtx = { ...ctx, seasonNumber: sn, episodeNumber: en };
    state.portalSeriesCtx = nextCtx;
    state.portalServers = servers;
    state.portalTitle = `${ctx.displayTitle} S${sn}E${en}`;
    state.portalDetectedStream = null;
    $('portalTitle').textContent = state.portalTitle;
    $('portalPlayNative').classList.add('hidden');
    $('portalDownloadBtn').classList.add('hidden');
    const srvSel = $('portalServerSelect');
    srvSel.innerHTML = servers.map((s, i) => `<option value="${i}">${escapeHtml(s.label || `Server ${i + 1}`)}</option>`).join('');
    srvSel.classList.toggle('hidden', servers.length <= 1);
    $('portalWebview').src = servers[0].url;
    renderSeriesNav('portal', nextCtx);
  };
  sSel.onchange = () => switchSf(Number(sSel.value), 1);
  eSel.onchange = () => switchSf(curSeason.seasonNumber, Number(eSel.value));
  pBtn.onclick = () => {
    if (curEp > 1) switchSf(curSeason.seasonNumber, curEp - 1);
    else if (sIdx > 0) switchSf(ctx.seasons[sIdx - 1].seasonNumber, Math.max(1, ctx.seasons[sIdx - 1].episodeCount || 1));
  };
  nBtn.onclick = () => {
    if (curEp < maxEp) switchSf(curSeason.seasonNumber, curEp + 1);
    else if (sIdx < ctx.seasons.length - 1) switchSf(ctx.seasons[sIdx + 1].seasonNumber, 1);
  };
}

async function loadPpvEvents(force = false) {
  if (!force && state.ppvEvents && state.ppvEvents.length) {
    renderSportFilterChips();
    renderSports();
    return;
  }
  $('sportsGrid').innerHTML = `<p class="muted" style="padding:14px">Loading…</p>`;
  try {
    state.ppvEvents = await window.tveasy.fetchPpvEvents({ force });
    renderSportFilterChips();
    renderSports();
  } catch (e) {
    $('sportsGrid').innerHTML = `<p class="muted" style="padding:14px">${escapeHtml(e.message)}</p>`;
  }
}

async function loadSportsChannels() {
  const query = $('sportsSearchInput').value.trim();
  state.sportsChannels = await window.tveasy.listChannels({ countryCode: 'SPORTS_ALL', category: 'ALL', query });
  renderSportFilterChips();
  renderSports();
}

function renderSports() {
  const grid = $('sportsGrid');
  grid.innerHTML = '';
  const q = $('sportsSearchInput').value.trim().toLowerCase();

  if (state.sportSubTab === 'events') {
    const filtered = state.ppvEvents.filter((e) => {
      if (e.bucket && e.bucket !== 'SPORTS') return false;
      const okLive = !state.sportLiveOnly || Boolean(e.isLive);
      const okSport = matchesSport(`${e.category} ${e.name} ${e.tag}`, state.activeSportFilter);
      const okQ = !q || `${e.name} ${e.category}`.toLowerCase().includes(q);
      return okLive && okSport && okQ;
    });
    if (!filtered.length) {
      grid.innerHTML = `<p class="muted" style="padding:14px">${escapeHtml(t('empty_channels'))}</p>`;
      return;
    }
    for (const ev of filtered) {
      const card = document.createElement('div');
      card.className = 'event-card panel';
      const liveBadge = ev.isLive
        ? `<span class="live-pill event-live-overlay"><i></i>${escapeHtml(t('live_badge'))}</span>`
        : '';
      const poster = ev.posterUrl
        ? `<div class="event-poster-wrap">${posterFallbackHtml(ev.name, 'sports')}${liveBadge}<img class="event-poster" src="${escapeHtml(ev.posterUrl)}" alt="" onload="this.style.opacity='1'" onerror="this.remove()" /></div>`
        : `<div class="event-poster-wrap">${posterFallbackHtml(ev.name, 'sports')}${liveBadge}</div>`;
      const startStr = !ev.isLive && ev.startsAt > 0 ? `${t('starts_at')} ${formatEventTime(ev.startsAt)}` : '';
      const rightMeta = ev.viewers && ev.viewers !== '0' ? ev.viewers : startStr;
      card.innerHTML = `
        ${poster}
        <div style="display:flex;justify-content:space-between;align-items:center;gap:6px">
          <div style="display:flex;align-items:center;gap:5px">
            ${!ev.posterUrl && ev.isLive ? `<span class="live-pill"><i></i>${escapeHtml(t('live_badge'))}</span>` : ''}
            <span class="mini-tag">${escapeHtml(ev.category)}</span>
          </div>
          ${rightMeta ? `<span class="muted">${escapeHtml(rightMeta)}</span>` : ''}
        </div>
        <strong style="font-size:12.5px">${escapeHtml(ev.name)}</strong>
      `;
      card.onclick = () => {
        const base = ev.iframeUrl;
        const servers = [
          { label: ev.sourceTag || 'Server 1 (JW)', url: base },
          { label: 'Server 1 (Clappr)', url: `${base.split('#')[0]}#player=clappr` },
          ...(ev.substreams || []).map((s) => ({ label: s.label, url: s.iframeUrl }))
        ];
        openPortal({ title: ev.name, servers });
      };
      grid.appendChild(card);
    }
    return;
  }

  const chFiltered = state.sportsChannels.filter((c) => matchesSport(c.name, state.activeSportFilter));
  for (const ch of chFiltered) {
    const card = document.createElement('div');
    card.className = 'event-card panel';
    card.innerHTML = `
      <div style="display:flex;align-items:center;gap:9px">
        <span class="flag-circle">${flagMarkup(ch.countryCode)}</span>
        <div style="flex:1;min-width:0">
          <strong>${escapeHtml(ch.name)}</strong>
          <div class="muted">${ch.servers.length} ${escapeHtml(t('server_suffix'))}</div>
        </div>
        <span class="live-pill"><i></i>${escapeHtml(t('live_badge'))}</span>
      </div>
    `;
    card.onclick = () => playChannel(ch, ch.lastWorkingServerIndex || 0);
    grid.appendChild(card);
  }
}

/* ===== Cartoons Tab (Moved PPV 24/7 Cartoons + Kids TV + Animations) ===== */
function renderCartoonFilterChips() {
  const row = $('cartoonFilterRow');
  const box = $('cartoonFilterChips');
  const originToggle = $('cartoonOriginToggle');
  if (!box) return;
  const sortEl = $('cartoonAnimSortSelect');
  const isMedia = state.cartoonSubTab === 'all' || state.cartoonSubTab === 'anime' || state.cartoonSubTab === 'animations';
  if (sortEl) sortEl.classList.toggle('hidden', !isMedia);
  if (originToggle) originToggle.classList.toggle('hidden', !isMedia);
  box.innerHTML = '';
  if (state.cartoonSubTab === 'live') {
    const list = state.ppvEvents.filter((e) => e.bucket === 'CARTOONS');
    const b = document.createElement('button');
    b.type = 'button';
    b.className = `chip live-chip-btn${state.cartoonLiveOnly ? ' active' : ''}`;
    b.innerHTML = `<i></i><span>${escapeHtml(t('live_badge'))} (${list.filter((e) => e.isLive).length})</span>`;
    b.onclick = () => { state.cartoonLiveOnly = !state.cartoonLiveOnly; renderCartoonFilterChips(); renderCartoons(); };
    box.appendChild(b);
    box.classList.remove('hidden');
    if (row) row.classList.remove('hidden');
  } else if (isMedia) {
    const isFa = state.settings.language !== 'en';
    const cats = [
      ['ALL', isFa ? 'همه' : 'All'],
      ['action', isFa ? 'اکشن' : 'Action'],
      ['adventure', isFa ? 'ماجراجویی' : 'Adventure'],
      ['comedy', isFa ? 'کمدی' : 'Comedy'],
      ['fantasy', isFa ? 'فانتزی' : 'Fantasy'],
      ['sci-fi', isFa ? 'علمی‌تخیلی' : 'Sci-Fi'],
      ['family', isFa ? 'خانوادگی' : 'Family'],
      ['dubbed', t('media_dubbed')]
    ];
    for (const [key, lbl] of cats) {
      const b = document.createElement('button');
      b.type = 'button';
      const active = key === 'dubbed' ? state.cartoonAnimFilter === 'dubbed' : (state.cartoonAnimFilter !== 'dubbed' && state.cartoonCategory === key);
      b.className = `chip${active ? ' active' : ''}`;
      b.textContent = lbl;
      b.onclick = () => {
        if (key === 'dubbed') {
          state.cartoonAnimFilter = state.cartoonAnimFilter === 'dubbed' ? 'all' : 'dubbed';
          state.cartoonCategory = 'ALL';
        } else {
          state.cartoonAnimFilter = 'all';
          state.cartoonCategory = key;
        }
        renderCartoonFilterChips();
        if (typeof window.renderCartoons === 'function') window.renderCartoons();
      };
      box.appendChild(b);
    }
    box.classList.remove('hidden');
    if (row) row.classList.remove('hidden');
  } else {
    box.classList.add('hidden');
    if (row) row.classList.add('hidden');
  }
}

async function loadCartoonChannels(sync = false) {
  const q = $('cartoonSearchInput').value.trim();
  if (sync) {
    try {
      await window.tveasy.syncKidsChannels();
    } catch (_) {}
  }
  state.cartoonChannels = await window.tveasy.listChannels({ countryCode: 'KIDS_ALL', category: 'ALL', query: q });
  renderCartoons();
}

async function loadCartoonAnims() {
  const q = $('cartoonSearchInput').value.trim();
  $('cartoonAnimsGrid').innerHTML = `<p class="muted" style="padding:14px">Loading…</p>`;
  try {
    state.cartoonAnims = q
      ? await window.tveasy.searchMoviesCombined({ query: q, page: 1 })
      : await window.tveasy.fetchMoviesCatalog({ mediaFilter: 'all', genreId: 16, originFilter: state.cartoonAnimOrigin, page: 1 });
  } catch (_) {
    state.cartoonAnims = [];
  }
  renderCartoons();
}

function renderCartoons() {
  const grid = $('cartoonsGrid');
  const animGrid = $('cartoonAnimsGrid');
  if (!grid || !animGrid) return;
  const q = $('cartoonSearchInput').value.trim().toLowerCase();

  if (state.cartoonSubTab === 'animations') {
    grid.classList.add('hidden');
    animGrid.classList.remove('hidden');
    animGrid.innerHTML = '';
    const filtered = sortMediaList(state.cartoonAnims.filter((item) => {
      if (state.cartoonAnimFilter === 'dubbed' && !item.dubbed && !item.bilingual) return false;
      if (state.cartoonAnimOrigin === 'iranian' && !item.isIranian) return false;
      if (state.cartoonAnimOrigin === 'foreign' && item.isIranian) return false;
      return true;
    }), state.cartoonAnimSort);
    if (!filtered.length) {
      animGrid.innerHTML = `<p class="muted" style="padding:14px">${escapeHtml(t('empty_channels'))}</p>`;
      return;
    }
    for (const item of filtered) {
      const card = document.createElement('div');
      card.className = 'poster-card';
      const displayTitle = localizedMovieTitle(item);
      const dubBadge = item.bilingual
        ? `<span class="poster-dub-badge">${escapeHtml(t('dual_badge'))}</span>`
        : (item.dubbed ? `<span class="poster-dub-badge">${escapeHtml(t('dub_badge'))}</span>` : '');
      card.innerHTML = `
        <img class="poster-img" src="${escapeHtml(item.posterUrl || '')}" alt="${escapeHtml(displayTitle)}" onerror="this.style.opacity='0.2'" />
        <span class="poster-badge">${item.mediaType === 'tv' ? 'SERIES' : 'MOVIE'}</span>
        ${dubBadge}
        <div class="poster-overlay">
          <div class="poster-title">${escapeHtml(displayTitle)}</div>
          <div class="poster-meta">${escapeHtml([item.year, item.rating ? `★ ${item.rating}` : ''].filter(Boolean).join(' • '))}</div>
          <div class="poster-actions">
            <button type="button" class="btn primary btn-watch">${escapeHtml(t('watch'))}</button>
          </div>
        </div>
      `;
      card.onclick = () => handleMovieClick(item, false);
      animGrid.appendChild(card);
    }
    return;
  }

  animGrid.classList.add('hidden');
  grid.classList.remove('hidden');
  grid.innerHTML = '';

  if (state.cartoonSubTab === 'live') {
    const filtered = state.ppvEvents.filter((e) => {
      if (e.bucket !== 'CARTOONS') return false;
      if (state.cartoonLiveOnly && !e.isLive) return false;
      if (q && !`${e.name} ${e.category}`.toLowerCase().includes(q)) return false;
      return true;
    });
    if (!filtered.length) {
      grid.innerHTML = `<p class="muted" style="padding:14px">${escapeHtml(t('empty_channels'))}</p>`;
      return;
    }
    for (const ev of filtered) {
      const card = document.createElement('div');
      card.className = 'event-card panel';
      const liveBadge = ev.isLive ? `<span class="live-pill event-live-overlay"><i></i>${escapeHtml(t('live_badge'))}</span>` : '';
      const poster = ev.posterUrl
        ? `<div class="event-poster-wrap">${posterFallbackHtml(ev.name, 'cartoons')}${liveBadge}<img class="event-poster" src="${escapeHtml(ev.posterUrl)}" alt="" onload="this.style.opacity='1'" onerror="this.remove()" /></div>`
        : `<div class="event-poster-wrap">${posterFallbackHtml(ev.name, 'cartoons')}${liveBadge}</div>`;
      card.innerHTML = `
        ${poster}
        <div style="display:flex;justify-content:space-between;align-items:center;gap:6px">
          <span class="mini-tag">${escapeHtml(t('nav_cartoons'))}</span>
          ${ev.viewers && ev.viewers !== '0' ? `<span class="muted">${escapeHtml(ev.viewers)}</span>` : ''}
        </div>
        <strong style="font-size:12.5px">${escapeHtml(ev.name)}</strong>
      `;
      card.onclick = () => {
        const base = ev.iframeUrl;
        openPortal({
          title: ev.name,
          servers: [
            { label: ev.sourceTag || 'Server 1 (JW)', url: base },
            { label: 'Server 1 (Clappr)', url: `${base.split('#')[0]}#player=clappr` },
            ...(ev.substreams || []).map((s) => ({ label: s.label, url: s.iframeUrl }))
          ]
        });
      };
      grid.appendChild(card);
    }
    return;
  }

  const chFiltered = state.cartoonChannels.filter((c) => !q || c.name.toLowerCase().includes(q));
  if (!chFiltered.length) {
    grid.innerHTML = `<p class="muted" style="padding:14px">${escapeHtml(t('empty_channels'))}</p>`;
    return;
  }
  for (const ch of chFiltered) {
    const card = document.createElement('div');
    card.className = 'event-card panel';
    card.innerHTML = `
      <div style="display:flex;align-items:center;gap:9px">
        <span class="flag-circle">${flagMarkup(ch.countryCode)}</span>
        <div style="flex:1;min-width:0">
          <strong>${escapeHtml(ch.name)}</strong>
          <div class="muted">${ch.servers.length} ${escapeHtml(t('server_suffix'))}</div>
        </div>
        <span class="live-pill"><i></i>${escapeHtml(t('live_badge'))}</span>
      </div>
    `;
    card.onclick = () => playChannel(ch, ch.lastWorkingServerIndex || 0);
    grid.appendChild(card);
  }
}

/* ===== Custom Channels Tab (+) ===== */
async function loadCustomChannels() {
  const query = $('customSearchInput').value.trim();
  state.customChannels = await window.tveasy.listChannels({ countryCode: 'CUSTOM', category: 'ALL', query });
  renderCustomTab();
}

function renderCustomTab() {
  const strip = $('customTabPlaylists');
  strip.innerHTML = '';
  strip.classList.toggle('hidden', !(state.customPlaylists && state.customPlaylists.length));
  for (const pl of state.customPlaylists || []) {
    const el = document.createElement('div');
    el.className = 'bookmark-chip panel';
    el.innerHTML = `<span>${escapeHtml(pl.name)} (${pl.channelCount})</span><button type="button" title="Delete">✕</button>`;
    el.querySelector('button').onclick = async () => {
      state.customPlaylists = await window.tveasy.deletePlaylist(pl.id);
      renderCustomPlaylists();
      renderCountries();
      loadCustomChannels();
    };
    strip.appendChild(el);
  }

  const grid = $('customChannelsGrid');
  grid.innerHTML = '';
  if (!state.customChannels.length) {
    grid.innerHTML = `<p class="muted" style="padding:18px;grid-column:1/-1">${escapeHtml(t('custom_empty'))}</p>`;
    return;
  }
  for (const ch of state.customChannels) {
    const card = document.createElement('div');
    card.className = 'event-card panel';
    card.innerHTML = `
      <div style="display:flex;align-items:center;gap:9px">
        <span class="flag-circle">${flagMarkup('CUSTOM')}</span>
        <div style="flex:1;min-width:0">
          <strong>${escapeHtml(ch.name)}</strong>
          <div class="muted">${escapeHtml(categoryLabel(ch.category || 'GENERAL'))} • ${ch.servers.length} ${escapeHtml(t('server_suffix'))}</div>
        </div>
        ${ch.isCustom ? `<button type="button" class="icon-btn danger btn-del-custom" title="${escapeHtml(t('delete'))}">✕</button>` : ''}
      </div>
    `;
    card.onclick = (e) => {
      if (e.target.closest('.btn-del-custom')) return;
      switchTab('tv');
      playChannel(ch, ch.lastWorkingServerIndex || 0);
    };
    card.querySelector('.btn-del-custom')?.addEventListener('click', async (e) => {
      e.stopPropagation();
      state.customChannels = await window.tveasy.deleteCustomChannel(ch.id);
      renderCustomTab();
      toast(t('delete'));
    });
    grid.appendChild(card);
  }
}

function openAddCustomChannelModal() {
  openModal(t('custom_add_channel'), (body) => {
    body.innerHTML = `
      <div class="form-field-group">
        <label class="form-label" for="ccName">${escapeHtml(t('channel_name_label'))}</label>
        <input id="ccName" class="field" placeholder="${escapeHtml(t('channel_name'))}" />
      </div>
      <div class="form-field-group">
        <label class="form-label" for="ccUrls">${escapeHtml(t('channel_urls_label'))}</label>
        <textarea id="ccUrls" class="field" dir="ltr" rows="3" placeholder="https://.../stream.m3u8"></textarea>
      </div>
      <div class="form-field-group">
        <label class="form-label" for="ccLogo">${escapeHtml(t('logo_label'))}</label>
        <input id="ccLogo" class="field" dir="ltr" placeholder="https://.../logo.png" />
      </div>
      <div class="form-field-group">
        <label class="form-label" for="ccCat">${escapeHtml(t('category_label'))}</label>
        <select id="ccCat" class="field select">
          <option value="GENERAL">${escapeHtml(t('cat_general'))}</option>
          <option value="MOVIES">${escapeHtml(t('cat_movies'))}</option>
          <option value="SPORTS">${escapeHtml(t('cat_sports'))}</option>
          <option value="KIDS">${escapeHtml(t('cat_kids'))}</option>
          <option value="NEWS">${escapeHtml(t('cat_news'))}</option>
          <option value="MUSIC">${escapeHtml(t('cat_music'))}</option>
          <option value="ENTERTAINMENT">${escapeHtml(t('cat_entertainment'))}</option>
          <option value="DOCUMENTARY">${escapeHtml(t('cat_documentary'))}</option>
        </select>
      </div>
      <div class="modal-actions">
        <button id="ccCancel" type="button" class="btn">${escapeHtml(t('cancel'))}</button>
        <button id="ccSave" type="button" class="btn primary">${escapeHtml(t('save'))}</button>
      </div>
    `;
    body.querySelector('#ccCancel').onclick = closeModal;
    body.querySelector('#ccSave').onclick = async () => {
      const name = body.querySelector('#ccName').value.trim();
      const urls = body.querySelector('#ccUrls').value.trim();
      const logoUrl = body.querySelector('#ccLogo').value.trim();
      const category = body.querySelector('#ccCat').value;
      if (!name || !urls) return;
      try {
        state.customChannels = await window.tveasy.addCustomChannel({ name, urls, logoUrl, category });
        closeModal();
        renderCustomTab();
        toast(t('saved'));
      } catch (e) { toast(e.message); }
    };
  });
}

function openAddCustomM3uModal() {
  openModal(t('custom_add_m3u'), (body) => {
    body.innerHTML = `
      <div class="form-field-group">
        <label class="form-label" for="cmName">${escapeHtml(t('playlist_name_label'))}</label>
        <input id="cmName" class="field" placeholder="${escapeHtml(t('playlist_name'))}" />
      </div>
      <div class="form-field-group">
        <label class="form-label" for="cmUrl">${escapeHtml(t('playlist_url_label'))}</label>
        <input id="cmUrl" class="field" dir="ltr" placeholder="https://.../list.m3u" />
      </div>
      <div class="modal-actions">
        <button id="cmCancel" type="button" class="btn">${escapeHtml(t('cancel'))}</button>
        <button id="cmSave" type="button" class="btn primary">${escapeHtml(t('save'))}</button>
      </div>
    `;
    body.querySelector('#cmCancel').onclick = closeModal;
    body.querySelector('#cmSave').onclick = async () => {
      const name = body.querySelector('#cmName').value.trim() || 'M3U';
      const url = body.querySelector('#cmUrl').value.trim();
      if (!url) return;
      try {
        const res = await window.tveasy.addPlaylist(name, url);
        state.customPlaylists = res.playlists;
        closeModal();
        renderCustomPlaylists();
        renderCountries();
        loadCustomChannels();
        toast(`Added (${res.count})`);
      } catch (e) { toast(e.message); }
    };
  });
}

/* ===== Movies & Series (Hover Titles + Genre/Type Filters + Infinite Scroll) ===== */
function renderMovieGenreChips() {
  const isFa = state.settings.language !== 'en';
  const box = $('movieGenreChips');
  box.innerHTML = '';
  for (const g of MOVIE_GENRES) {
    const b = document.createElement('button');
    b.type = 'button';
    b.className = `chip${state.moviesGenreId === g.id ? ' active' : ''}`;
    b.textContent = isFa ? g.fa : g.en;
    b.onclick = () => {
      state.moviesGenreId = g.id;
      renderMovieGenreChips();
      loadMoviesPage(true);
    };
    box.appendChild(b);
  }
}

function renderMovieBookmarks() {
  const strip = $('movieBookmarksStrip');
  strip.innerHTML = '';
  strip.classList.toggle('hidden', !(state.bookmarks && state.bookmarks.length));
  for (const bm of state.bookmarks || []) {
    const el = document.createElement('div');
    el.className = 'bookmark-chip panel';
    el.innerHTML = `<span>${escapeHtml(bm.name)}</span><button type="button" title="Delete">✕</button>`;
    el.querySelector('span').onclick = () => openPortal({ title: bm.name, servers: [{ label: bm.name, url: bm.url }] });
    el.querySelector('button').onclick = async () => {
      state.bookmarks = await window.tveasy.deleteBookmark(bm.id);
      renderMovieBookmarks();
    };
    strip.appendChild(el);
  }
}

function refreshHlsAudioAndSubMenus(hls) {
  if (!hls || state.hls !== hls) return;
  const aTracks = hls.audioTracks || [];
  if (aTracks.length > 1) {
    const aPop = $('audioPopover');
    aPop.innerHTML = '';
    const activeIdx = hls.audioTrack >= 0 ? hls.audioTrack : 0;
    aTracks.forEach((tr, ti) => {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `hud-pop-item${ti === activeIdx ? ' active' : ''}`;
      btn.textContent = formatAudioTrackLabel(tr, ti);
      btn.onclick = () => {
        hls.audioTrack = ti;
        $('btnAudioMenu').textContent = /persian|farsi|\bfa\b/i.test(`${tr.lang} ${tr.name}`) ? t('audio_persian') : t('audio_orig');
        aPop.querySelectorAll('.hud-pop-item').forEach((n) => n.classList.remove('active'));
        btn.classList.add('active');
        closeHudPopovers();
      };
      aPop.appendChild(btn);
    });
    const curTr = aTracks[activeIdx];
    $('btnAudioMenu').textContent = curTr && /persian|farsi|\bfa\b/i.test(`${curTr.lang} ${curTr.name}`) ? t('audio_persian') : t('audio_orig');
    $('audioAnchor').classList.remove('hidden');
  } else {
    $('audioAnchor').classList.add('hidden');
  }

  const sTracks = hls.subtitleTracks || [];
  if (sTracks.length > 0) {
    const sPop = $('subPopover');
    sPop.innerHTML = '';
    const addSub = (idx, label) => {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `hud-pop-item${hls.subtitleTrack === idx ? ' active' : ''}`;
      btn.textContent = label;
      btn.onclick = () => {
        hls.subtitleTrack = idx;
        hls.subtitleDisplay = idx >= 0;
        sPop.querySelectorAll('.hud-pop-item').forEach((n) => n.classList.remove('active'));
        btn.classList.add('active');
        closeHudPopovers();
      };
      sPop.appendChild(btn);
    };
    addSub(-1, t('sub_off'));
    sTracks.forEach((tr, si) => addSub(si, tr.name || tr.lang || `Sub ${si + 1}`));
    $('subAnchor').classList.remove('hidden');
  } else {
    $('subAnchor').classList.add('hidden');
  }
}

async function loadMoviesPage(reset = true) {
  if (state.moviesLoading && !reset) return;
  const nextPage = reset ? 1 : state.moviesPage + 1;
  state.moviesLoading = true;
  if (!reset) {
    $('moviesLoadingMore').textContent = t('loading_more');
    $('moviesLoadingMore').classList.remove('hidden');
  }
  try {
    const query = $('movieSearchInput').value.trim();
    let batch;
    if (query) {
      state.moviesSearchMode = true;
      const raw = await window.tveasy.searchMoviesCombined({ query, page: nextPage });
      batch = raw.filter((item) => {
        const typeOk = state.moviesMediaFilter === 'all' ||
          (state.moviesMediaFilter === 'dubbed' ? Boolean(item.dubbed || item.bilingual) : item.mediaType === state.moviesMediaFilter);
        const originOk = state.moviesOriginFilter === 'all' ||
          (state.moviesOriginFilter === 'iranian' ? Boolean(item.isIranian) : !item.isIranian);
        const genreOk = !state.moviesGenreId || !item.genreIds?.length || item.genreIds.includes(state.moviesGenreId);
        return typeOk && originOk && genreOk;
      });
    } else {
      state.moviesSearchMode = false;
      batch = await window.tveasy.fetchMoviesCatalog({
        mediaFilter: state.moviesMediaFilter,
        genreId: state.moviesGenreId,
        originFilter: state.moviesOriginFilter,
        page: nextPage
      });
    }
    if (reset) {
      state.movies = batch;
      state.moviesPage = 1;
      $('moviesGrid').scrollTop = 0;
    } else {
      const seen = new Set();
      for (const x of state.movies) {
        if (x.tmdbId) seen.add(`tmdb:${x.mediaType}:${x.tmdbId}`);
        if (x.mlSlug) seen.add(`ml:${x.mediaType}:${x.mlSlug}`);
        const kEn = String(x.titleEn || x.title || '').toLowerCase().replace(/[^\p{L}\p{N}]+/gu, '');
        if (kEn) seen.add(`t:${x.mediaType}:${kEn}`);
      }
      for (const item of batch) {
        const kEn = String(item.titleEn || item.title || '').toLowerCase().replace(/[^\p{L}\p{N}]+/gu, '');
        const dup = (item.tmdbId && seen.has(`tmdb:${item.mediaType}:${item.tmdbId}`)) ||
          (item.mlSlug && seen.has(`ml:${item.mediaType}:${item.mlSlug}`)) ||
          (kEn && seen.has(`t:${item.mediaType}:${kEn}`));
        if (!dup) {
          if (item.tmdbId) seen.add(`tmdb:${item.mediaType}:${item.tmdbId}`);
          if (item.mlSlug) seen.add(`ml:${item.mediaType}:${item.mlSlug}`);
          if (kEn) seen.add(`t:${item.mediaType}:${kEn}`);
          state.movies.push(item);
        }
      }
      state.moviesPage = nextPage;
    }
    state.moviesHasMore = batch.length > 0;
    renderMovies();
  } catch (e) {
    if (reset) $('moviesGrid').innerHTML = `<p class="muted" style="padding:14px">${escapeHtml(e.message)}</p>`;
  } finally {
    state.moviesLoading = false;
    $('moviesLoadingMore').classList.add('hidden');
  }
}

function renderMovies() {
  const grid = $('moviesGrid');
  grid.innerHTML = '';
  for (const item of sortMediaList(state.movies, state.moviesSort)) {
    const card = document.createElement('div');
    card.className = 'poster-card';
    const displayTitle = localizedMovieTitle(item);
    const meta = [item.year, item.rating ? `★ ${item.rating}` : ''].filter(Boolean).join(' • ');
    const badge = item.mediaType === 'tv' ? (state.settings.language === 'en' ? 'SERIES' : 'سریال') : (state.settings.language === 'en' ? 'MOVIE' : 'فیلم');
    const dubBadge = item.bilingual
      ? `<span class="poster-dub-badge">${escapeHtml(t('dual_badge'))}</span>`
      : (item.dubbed ? `<span class="poster-dub-badge">${escapeHtml(t('dub_badge'))}</span>` : '');
    card.innerHTML = `
      <div class="poster-fallback">${escapeHtml(displayTitle)}</div>
      ${item.posterUrl ? `<img class="poster-img" src="${escapeHtml(item.posterUrl)}" alt="${escapeHtml(displayTitle)}" onerror="this.remove()" />` : ''}
      <span class="poster-badge">${badge}</span>
      ${dubBadge}
      <div class="poster-overlay">
        <div class="poster-title">${escapeHtml(displayTitle)}</div>
        <div class="poster-meta">${escapeHtml(meta)}</div>
        <div class="poster-actions">
          <button type="button" class="btn primary btn-watch">${escapeHtml(t('watch'))}</button>
          <button type="button" class="btn btn-dl">${escapeHtml(t('download'))}</button>
        </div>
      </div>
    `;
    card.onclick = (e) => {
      if (e.target.closest('.btn-dl')) return;
      handleMovieClick(item, false);
    };
    card.querySelector('.btn-dl').onclick = (e) => {
      e.stopPropagation();
      handleMovieClick(item, true);
    };
    grid.appendChild(card);
  }
}

function handleMovieClick(item, autoDownload) {
  const displayTitle = localizedMovieTitle(item);
  openModal(`${displayTitle} — ${t('choose_server_title')}`, (body) => {
    const irBtn = document.createElement('button');
    irBtn.type = 'button';
    irBtn.className = 'server-choice-btn iran';
    irBtn.innerHTML = `
      <div>
        <div style="display:flex;align-items:center;gap:6px;font-weight:700">
          <img src="../assets/ic_flag_ir.png" class="inline-ir-flag" alt="IR" />
          <span>${escapeHtml(t('server_iran_title'))}</span>
        </div>
        <div class="muted">${escapeHtml(t('server_iran_sub'))}</div>
      </div>
      <span>→</span>
    `;
    irBtn.onclick = () => { closeModal(); playViaMovieLand(item, autoDownload); };
    body.appendChild(irBtn);

    const extBtn = document.createElement('button');
    extBtn.type = 'button';
    extBtn.className = 'server-choice-btn';
    extBtn.innerHTML = `
      <div>
        <div style="font-weight:700">${escapeHtml(t('server_foreign_title'))}</div>
        <div class="muted">${escapeHtml(t('server_foreign_sub'))}</div>
      </div>
      <span>→</span>
    `;
    extBtn.onclick = () => { closeModal(); playViaSweetFox(item, autoDownload); };
    body.appendChild(extBtn);

    const note = document.createElement('div');
    note.className = 'server-footnote';
    note.textContent = t('iran_hp_note');
    body.appendChild(note);
  });
}

async function playViaMovieLand(item, autoDownload) {
  let target = item;
  if (!target.mlUid && !target.mlSlug) {
    toast('Searching Iran server…');
    try {
      const m = await window.tveasy.findMovieLandMatch({
        titleEn: item.titleEn || item.title,
        titleFa: item.titleFa || '',
        mediaType: item.mediaType,
        year: item.year
      });
      if (m) target = { ...item, ...m };
    } catch (_) {}
  }
  if (!target.mlUid && !target.mlSlug) {
    toast(t('not_on_iran_srv'));
    return playViaSweetFox(item, autoDownload);
  }
  const title = localizedMovieTitle(target);
  if (target.mediaType === 'tv') {
    const seasons = await window.tveasy.fetchMovieLandSeriesSeasons(target.mlSlug).catch(() => []);
    if (!seasons.length) {
      toast(t('not_on_iran_srv'));
      return playViaSweetFox(item, autoDownload);
    }
    showMlSeasonModal(target, title, seasons, autoDownload);
    return;
  }
  const stream = await window.tveasy.fetchMovieLandMovieStream(target.mlUid).catch(() => null);
  if (!stream || !stream.url) {
    toast(t('not_on_iran_srv'));
    return playViaSweetFox(item, autoDownload);
  }
  if (autoDownload) {
    state.portalTitle = title;
    return showDownloadOptions({ url: stream.url, referer: stream.referer });
  }
  openVodPlayer({ title, url: stream.url, referer: stream.referer, isIranHalfPrice: true });
}

function showMlSeasonModal(series, displayTitle, seasons, autoDownload) {
  openModal(`${displayTitle} — ${t('select_season')}`, (body) => {
    const grid = document.createElement('div');
    grid.className = 'modal-grid';
    seasons.forEach((s, sIdx) => {
      const b = document.createElement('button');
      b.type = 'button';
      b.className = 'btn';
      b.textContent = `${t('season_n')} ${s.seasonNumber} (${s.episodeCount})`;
      b.onclick = () => showMlEpisodeModal(series, displayTitle, seasons, sIdx, autoDownload);
      grid.appendChild(b);
    });
    body.appendChild(grid);
  });
}

function showMlEpisodeModal(series, displayTitle, seasons, seasonIdx, autoDownload) {
  const season = seasons[seasonIdx];
  openModal(`${displayTitle} — S${season.seasonNumber} ${t('select_episode')}`, (body) => {
    const grid = document.createElement('div');
    grid.className = 'modal-grid';
    (season.episodes || []).forEach((ep, epIdx) => {
      const b = document.createElement('button');
      b.type = 'button';
      b.className = 'btn';
      b.textContent = `${t('episode_n')} ${ep.number}`;
      b.onclick = async () => {
        closeModal();
        const stream = await window.tveasy.fetchMovieLandEpisodeStream(ep.uid || ep.id).catch(() => null);
        if (!stream || !stream.url) return toast('Stream unavailable');
        const epTitle = `${displayTitle} S${season.seasonNumber}E${ep.number}`;
        if (autoDownload) {
          state.portalTitle = epTitle;
          return showDownloadOptions({ url: stream.url, referer: stream.referer });
        }
        openVodPlayer({
          title: epTitle,
          url: stream.url,
          referer: stream.referer,
          isIranHalfPrice: true,
          seriesCtx: { source: 'movieland', displayTitle, seasons, seasonIdx, epIdx }
        });
      };
      grid.appendChild(b);
    });
    body.appendChild(grid);
  });
}

async function resolveAndDownloadSilently(title, servers) {
  if (!window.tveasy.resolveStreamSilent) {
    return openPortal({ title, servers, autoDownload: true });
  }
  state.portalTitle = title;
  let cancelled = false;
  openModal(title, (body) => {
    body.innerHTML = `
      <div style="display:flex;align-items:center;gap:14px;padding:10px 4px">
        <div class="discover-spinner"></div>
        <div class="discover-copy">
          <strong>${escapeHtml(t('resolving_stream'))}</strong>
          <span id="silentResolveStep" class="muted">${escapeHtml(t('resolving_server_step'))} 1 / ${Math.min(6, servers.length)}</span>
        </div>
      </div>
      <div class="modal-actions">
        <button id="btnCancelSilentRes" type="button" class="btn danger-outline">${escapeHtml(t('cancel'))}</button>
      </div>
    `;
    body.querySelector('#btnCancelSilentRes').onclick = () => {
      cancelled = true;
      window.tveasy.cancelResolveSilent();
      closeModal();
    };
  });

  try {
    const res = await window.tveasy.resolveStreamSilent({
      urls: (servers || []).map((s) => s.url).filter(Boolean),
      referer: ''
    });
    if (cancelled) return;
    closeModal();
    if (res && res.ok && res.stream && res.stream.url) {
      await showDownloadOptions(res.stream);
    } else if (res && !res.cancelled) {
      toast(t('no_new_servers'));
    }
  } catch (e) {
    if (!cancelled) {
      closeModal();
      toast(e.message || 'Download resolve failed');
    }
  }
}

async function playViaSweetFox(item, autoDownload) {
  let target = item;
  if (!target.tmdbId) {
    try {
      const q = item.titleEn || item.title;
      const results = await window.tveasy.searchSweetFox({ query: q, page: 1 });
      target = results.find((r) => r.title.toLowerCase() === q.toLowerCase()) || results[0];
    } catch (_) {}
  }
  if (!target || !target.tmdbId) {
    const base = String(state.settings.sweetfoxUrl || '').replace(/\/+$/, '');
    if (!base) return toast('Source URL not configured');
    const fallbackUrl = `${base}/search/${encodeURIComponent(item.titleEn || item.title)}`;
    if (autoDownload) return resolveAndDownloadSilently(localizedMovieTitle(item), [{ label: 'Source', url: fallbackUrl }]);
    return openPortal({ title: localizedMovieTitle(item), servers: [{ label: 'Browser', url: fallbackUrl }], autoDownload });
  }
  if (target.mediaType === 'tv') {
    const seasons = await window.tveasy.fetchSweetFoxSeasons(target.tmdbId).catch(() => [{ seasonNumber: 1, episodeCount: 12, name: 'Season 1' }]);
    showSeasonModal(target, seasons, autoDownload);
  } else {
    const servers = await window.tveasy.buildSweetFoxServers({ mediaType: 'movie', tmdbId: target.tmdbId, season: 1, episode: 1 });
    if (autoDownload) return resolveAndDownloadSilently(localizedMovieTitle(item), servers);
    openPortal({ title: localizedMovieTitle(item), servers, autoDownload: false });
  }
}

function showSeasonModal(series, seasons, autoDownload) {
  openModal(`${series.title} — ${t('select_season')}`, (body) => {
    const grid = document.createElement('div');
    grid.className = 'modal-grid';
    for (const s of seasons) {
      const b = document.createElement('button');
      b.type = 'button';
      b.className = 'btn';
      b.textContent = `${t('season_n')} ${s.seasonNumber} (${s.episodeCount})`;
      b.onclick = () => showEpisodeModal(series, seasons, s, autoDownload);
      grid.appendChild(b);
    }
    body.appendChild(grid);
  });
}

function showEpisodeModal(series, seasons, season, autoDownload) {
  openModal(`${series.title} — S${season.seasonNumber} ${t('select_episode')}`, (body) => {
    const grid = document.createElement('div');
    grid.className = 'modal-grid';
    const maxEp = Math.min(200, season.episodeCount || 12);
    for (let ep = 1; ep <= maxEp; ep++) {
      const b = document.createElement('button');
      b.type = 'button';
      b.className = 'btn';
      b.textContent = `${t('episode_n')} ${ep}`;
      b.onclick = async () => {
        closeModal();
        const servers = await window.tveasy.buildSweetFoxServers({ mediaType: 'tv', tmdbId: series.tmdbId, season: season.seasonNumber, episode: ep });
        const epTitle = `${series.title} S${season.seasonNumber}E${ep}`;
        if (autoDownload) {
          resolveAndDownloadSilently(epTitle, servers);
          return;
        }
        openPortal({
          title: epTitle,
          servers,
          autoDownload: false,
          seriesCtx: { source: 'sweetfox', displayTitle: series.title, tmdbId: series.tmdbId, seasons, seasonNumber: season.seasonNumber, episodeNumber: ep }
        });
      };
      grid.appendChild(b);
    }
    body.appendChild(grid);
  });
}

/* ===== Portal & Download Manager Chooser ===== */
async function openPortal({ title, servers, autoDownload = false, seriesCtx = null }) {
  stopCinemaPlayback();
  window.closeSportsInlinePlayer?.();
  closeVodPlayer();
  document.body.classList.remove('portal-pip');
  state.portalTitle = title;
  state.portalServers = servers;
  state.portalSeriesCtx = seriesCtx || null;
  renderSeriesNav('portal', seriesCtx);
  state.portalDetectedStream = null;
  state.portalAutoDownload = Boolean(autoDownload);
  state.portalBlockedCount = await window.tveasy.resetPortalBlocked();

  $('portalTitle').textContent = title;
  $('portalStatus').textContent = `${t('blocked_ads')} 0`;
  $('portalPlayNative').classList.add('hidden');
  $('portalDownloadBtn').classList.add('hidden');

  const sel = $('portalServerSelect');
  sel.innerHTML = '';
  if (servers.length > 1) {
    servers.forEach((s, i) => {
      const o = document.createElement('option');
      o.value = String(i);
      o.textContent = s.label || `Server ${i + 1}`;
      sel.appendChild(o);
    });
    sel.classList.remove('hidden');
  } else {
    sel.classList.add('hidden');
  }
  document.body.classList.add('portal-open');
  document.body.classList.remove('floating-pip');
  $('portalOverlay').classList.remove('hidden');
  $('portalWebview').src = servers[0].url;
}

function closePortal() {
  if (document.fullscreenElement) {
    document.exitFullscreen().catch(() => {});
  }
  const wasOpen = document.body.classList.contains('portal-open');
  document.body.classList.remove('portal-open', 'portal-pip');
  $('portalOverlay').classList.add('hidden');
  const wv = $('portalWebview');
  if (wasOpen && wv) {
    try {
      if (typeof wv.loadURL === 'function') wv.loadURL('about:blank').catch(() => {});
      else wv.src = 'about:blank';
    } catch (_) {}
  }
  state.portalDetectedStream = null;
}

async function showDownloadOptions(stream) {
  const managers = await window.tveasy.detectDownloadManagers();
  openModal(t('download_video'), (body) => {
    const builtin = document.createElement('button');
    builtin.type = 'button';
    builtin.className = 'btn primary';
    builtin.textContent = t('dl_builtin');
    builtin.onclick = async () => {
      closeModal();
      const res = await window.tveasy.startDownload({ title: state.portalTitle, ...stream });
      toast(`${t('dl_started')} ${res.fileName}`);
      switchTab('downloads');
      closePortal();
    };
    body.appendChild(builtin);

    for (const m of managers) {
      const mb = document.createElement('button');
      mb.type = 'button';
      mb.className = 'btn';
      mb.textContent = m.name;
      mb.onclick = async () => {
        closeModal();
        const r = await window.tveasy.sendToDownloadManager({ managerId: m.id, url: stream.url, title: state.portalTitle });
        toast(`Sent to ${r.used}`);
      };
      body.appendChild(mb);
    }

    const copyBtn = document.createElement('button');
    copyBtn.type = 'button';
    copyBtn.className = 'btn';
    copyBtn.textContent = t('dl_copy');
    copyBtn.onclick = async () => {
      await window.tveasy.copyText(stream.url);
      closeModal();
      toast(t('link_copied'));
    };
    body.appendChild(copyBtn);
  });
}

/* ===== Downloads ===== */
function fmtBytes(b) {
  const n = Number(b || 0);
  if (n < 1024) return `${n} B`;
  if (n < 1048576) return `${(n / 1024).toFixed(1)} KB`;
  if (n < 1073741824) return `${(n / 1048576).toFixed(1)} MB`;
  return `${(n / 1073741824).toFixed(2)} GB`;
}

function renderDownloads() {
  const activeCount = (state.downloads || []).filter((d) => d.status === 'downloading').length;
  const badge = $('dlBadge');
  badge.textContent = String(activeCount);
  badge.classList.toggle('hidden', activeCount === 0);
  $('downloadsPathLabel').textContent = state.downloadsDir;
  $('settingDownloadFolder').value = state.downloadsDir;

  const box = $('downloadsList');
  box.innerHTML = '';
  if (!state.downloads.length) {
    box.innerHTML = `<div class="panel dl-card"><p class="muted">${escapeHtml(t('empty_downloads'))}</p></div>`;
    return;
  }
  for (const d of state.downloads) {
    const card = document.createElement('div');
    card.className = 'dl-card panel';
    const statusLabel = d.status === 'completed' ? t('completed') : (d.status === 'downloading' ? t('downloading') : (d.status === 'failed' ? t('failed') : t('cancelled')));
    const sizeInfo = d.totalBytes > 0 ? `${fmtBytes(d.receivedBytes)} / ${fmtBytes(d.totalBytes)}` : fmtBytes(d.receivedBytes);
    const speedInfo = d.status === 'downloading' && d.speedBps > 0 ? ` • ${fmtBytes(d.speedBps)}/s` : '';
    const segInfo = d.kind === 'hls' && d.segmentsTotal > 0 ? ` • ${d.segmentsDone}/${d.segmentsTotal}` : '';
    card.innerHTML = `
      <div class="dl-top">
        <strong>${escapeHtml(d.fileName || d.title)}</strong>
        <span class="mini-tag">${escapeHtml(statusLabel)} ${d.status === 'downloading' ? `${d.progress}%` : ''}</span>
      </div>
      <div class="muted">${escapeHtml(sizeInfo + speedInfo + segInfo)}${d.error ? ` • ${escapeHtml(d.error)}` : ''}</div>
      <div class="dl-bar"><i style="width:${Math.max(2, d.progress || 0)}%"></i></div>
      <div class="dl-actions">
        ${d.status === 'completed' && d.fileUrl ? `<button type="button" class="btn primary btn-play-off">${escapeHtml(t('play_offline'))}</button>` : ''}
        ${d.status === 'downloading' ? `<button type="button" class="btn btn-cancel">${escapeHtml(t('cancel'))}</button>` : ''}
        <button type="button" class="btn btn-folder">${escapeHtml(t('show_folder'))}</button>
        <button type="button" class="btn btn-del" style="color:var(--danger)">${escapeHtml(t('delete'))}</button>
      </div>
    `;
    card.querySelector('.btn-play-off')?.addEventListener('click', () => openVodPlayer({ title: d.fileName, url: d.fileUrl, offline: true }));
    card.querySelector('.btn-cancel')?.addEventListener('click', () => window.tveasy.cancelDownload(d.id));
    card.querySelector('.btn-folder')?.addEventListener('click', () => window.tveasy.showDownloadInFolder(d.filePath));
    card.querySelector('.btn-del')?.addEventListener('click', () => window.tveasy.removeDownload(d.id, true));
    box.appendChild(card);
  }
}

/* ===== Modals ===== */
function openModal(title, builder) {
  $('modalTitle').textContent = title;
  const body = $('modalBody');
  body.innerHTML = '';
  builder(body);
  $('modalOverlay').classList.remove('hidden');
}
function closeModal() {
  $('modalOverlay').classList.add('hidden');
  document.querySelector('#modalOverlay .modal-card')?.classList.remove('wide');
}

function renderCustomPlaylists() {
  const box = $('customPlaylistsBox');
  box.innerHTML = '';
  for (const pl of state.customPlaylists || []) {
    const row = document.createElement('div');
    row.className = 'mini-list-item';
    row.innerHTML = `<span>${escapeHtml(pl.name)} (${pl.channelCount})</span><button type="button" class="icon-btn danger">✕</button>`;
    row.querySelector('button').onclick = async () => {
      state.customPlaylists = await window.tveasy.deletePlaylist(pl.id);
      renderCustomPlaylists();
    };
    box.appendChild(row);
  }
}

async function handleChooseFolder() {
  state.downloadsDir = await window.tveasy.chooseDownloadsFolder();
  renderDownloads();
}

function bindEvents() {
  $('btnWinMin').onclick = () => window.tveasy.windowControl('minimize');
  $('btnWinMax').onclick = () => window.tveasy.windowControl('maximize');
  $('btnWinClose').onclick = () => window.tveasy.windowControl('close');
  $('btnMiniQuick').onclick = async () => {
    const nowMini = await window.tveasy.windowControl('miniPlayer');
    state.isMiniMode = Boolean(nowMini);
    document.body.classList.toggle('mini-mode', state.isMiniMode);
    $('btnMiniQuick').classList.toggle('active', state.isMiniMode);
    if (state.isMiniMode && !document.body.classList.contains('portal-open')) {
      document.body.classList.remove('floating-pip');
      switchTab('tv');
    }
  };
  $('btnFloatExpand').onclick = () => {
    document.body.classList.remove('floating-pip');
    switchTab('tv');
  };
  $('btnFloatClose').onclick = () => {
    destroyHls();
    const v = $('videoPlayer');
    v.pause();
    v.removeAttribute('src');
    v.load();
    state.currentChannel = null;
    $('videoPlaceholder').classList.remove('hidden');
    document.body.classList.remove('floating-pip');
  };
  $('modalClose').onclick = closeModal;
  $('modalOverlay').onclick = (e) => { if (e.target === $('modalOverlay')) closeModal(); };
  document.addEventListener('keydown', (e) => {
    if (document.body.classList.contains('vod-open')) {
      const tag = (document.activeElement?.tagName || '').toLowerCase();
      if (tag === 'input' || tag === 'textarea' || tag === 'select') {
        if (e.key === 'Escape') closeVodPlayer();
        return;
      }
      const vv = $('vodVideo');
      if (e.key === 'Escape') {
        if (!$('modalOverlay').classList.contains('hidden')) closeModal();
        else closeVodPlayer();
      } else if (e.key === ' ') {
        e.preventDefault();
        vv.paused ? vv.play().catch(() => {}) : vv.pause();
      } else if (e.key === 'ArrowLeft') {
        vv.currentTime = Math.max(0, (vv.currentTime || 0) - 10);
      } else if (e.key === 'ArrowRight') {
        vv.currentTime = Math.min(vv.duration || 0, (vv.currentTime || 0) + 10);
      } else if (e.key.toLowerCase() === 'm') {
        vv.muted = !vv.muted;
        updateVodMuteIcon(vv.muted);
      } else if (e.key.toLowerCase() === 'f') {
        document.fullscreenElement ? document.exitFullscreen() : $('vodVideoShell').requestFullscreen().catch(() => {});
      }
      return;
    }
    if (e.key !== 'Escape') return;
    if (!$('modalOverlay').classList.contains('hidden')) closeModal();
    else if (document.body.classList.contains('portal-open')) closePortal();
    else if (state.isMiniMode) $('btnMiniQuick').click();
  });

  // In-Place VOD Player Bindings
  const vodVideo = $('vodVideo');
  const vodSeekBar = $('vodSeekBar');
  vodVideo.onplay = () => updateVodPlayPauseIcon(false);
  vodVideo.onpause = () => updateVodPlayPauseIcon(true);
  vodVideo.onloadedmetadata = () => {
    $('vodTimeDur').textContent = formatVodTime(vodVideo.duration);
  };
  vodVideo.ontimeupdate = () => {
    if (!state.vodSeeking && vodVideo.duration > 0 && Number.isFinite(vodVideo.duration)) {
      vodSeekBar.value = String(Math.round((vodVideo.currentTime / vodVideo.duration) * 1000));
      $('vodTimeCur').textContent = formatVodTime(vodVideo.currentTime);
      $('vodTimeDur').textContent = formatVodTime(vodVideo.duration);
    }
  };
  vodVideo.onclick = () => { vodVideo.paused ? vodVideo.play().catch(() => {}) : vodVideo.pause(); };
  vodVideo.ondblclick = () => { document.fullscreenElement ? document.exitFullscreen() : $('vodVideoShell').requestFullscreen().catch(() => {}); };

  const endSeek = () => {
    if (vodVideo.duration > 0 && Number.isFinite(vodVideo.duration)) {
      vodVideo.currentTime = (Number(vodSeekBar.value) / 1000) * vodVideo.duration;
    }
    state.vodSeeking = false;
  };
  vodSeekBar.onpointerdown = () => { state.vodSeeking = true; };
  vodSeekBar.onmousedown = () => { state.vodSeeking = true; };
  vodSeekBar.oninput = () => {
    if (vodVideo.duration > 0 && Number.isFinite(vodVideo.duration)) {
      $('vodTimeCur').textContent = formatVodTime((Number(vodSeekBar.value) / 1000) * vodVideo.duration);
    }
  };
  vodSeekBar.onchange = endSeek;
  vodSeekBar.onpointerup = endSeek;

  $('vodClose').onclick = () => {
    if (document.fullscreenElement) document.exitFullscreen().catch(() => {});
    document.body.classList.add('vod-pip');
  };
  $('vodHardClose')?.addEventListener('click', (e) => {
    e.stopPropagation();
    closeVodPlayer();
  });
  $('vodOverlay')?.querySelector('.vod-topbar')?.addEventListener('click', (e) => {
    if (document.body.classList.contains('vod-pip') && !e.target.closest('button')) {
      document.body.classList.remove('vod-pip');
    }
  });
  $('vodPlayPause').onclick = () => { vodVideo.paused ? vodVideo.play().catch(() => {}) : vodVideo.pause(); };
  $('vodStop').onclick = () => {
    vodVideo.pause();
    vodVideo.currentTime = 0;
    vodSeekBar.value = '0';
    $('vodTimeCur').textContent = '00:00';
    updateVodPlayPauseIcon(true);
  };
  $('vodRew10').onclick = () => { vodVideo.currentTime = Math.max(0, (vodVideo.currentTime || 0) - 10); };
  $('vodFwd10').onclick = () => { vodVideo.currentTime = Math.min(vodVideo.duration || 0, (vodVideo.currentTime || 0) + 10); };
  $('vodMute').onclick = () => { vodVideo.muted = !vodVideo.muted; updateVodMuteIcon(vodVideo.muted); };
  $('vodVolSlider').oninput = (e) => {
    vodVideo.volume = Number(e.target.value);
    vodVideo.muted = vodVideo.volume === 0;
    updateVodMuteIcon(vodVideo.muted);
  };
  $('vodDownloadBtn').onclick = () => {
    if (!state.vodStream || state.storeEdition) return;
    state.portalTitle = state.vodStream.title;
    showDownloadOptions({ url: state.vodStream.url, referer: state.vodStream.referer || '' });
  };
  $('vodPipBtn').onclick = async () => {
    if (document.pictureInPictureElement) { document.exitPictureInPicture().catch(() => {}); return; }
    if (vodVideo.readyState >= 1 && typeof vodVideo.requestPictureInPicture === 'function') {
      try { await vodVideo.requestPictureInPicture(); } catch (_) {}
    }
  };
  $('vodFsBtn').onclick = () => {
    document.fullscreenElement ? document.exitFullscreen() : $('vodVideoShell').requestFullscreen().catch(() => {});
  };
  $('btnVodAudio').onclick = (e) => {
    e.stopPropagation();
    const open = $('vodAudioPopover').classList.contains('hidden');
    closeVodPopovers();
    if (open) $('vodAudioPopover').classList.remove('hidden');
  };
  $('btnVodSub').onclick = (e) => {
    e.stopPropagation();
    const open = $('vodSubPopover').classList.contains('hidden');
    closeVodPopovers();
    if (open) $('vodSubPopover').classList.remove('hidden');
  };
  $('btnVodQuality').onclick = (e) => {
    e.stopPropagation();
    const open = $('vodQualityPopover').classList.contains('hidden');
    closeVodPopovers();
    if (open) $('vodQualityPopover').classList.remove('hidden');
  };
  $('btnVodSpeed').onclick = (e) => {
    e.stopPropagation();
    const open = $('vodSpeedPopover').classList.contains('hidden');
    closeVodPopovers();
    if (open) $('vodSpeedPopover').classList.remove('hidden');
  };
  $('vodSubFileInput').onchange = async (e) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      let text = await file.text();
      if (/\.srt$/i.test(file.name) || !/^WEBVTT/i.test(text.trim())) {
        text = 'WEBVTT\n\n' + text.replace(/\r/g, '').replace(/(\d{2}:\d{2}:\d{2}),(\d{3})/g, '$1.$2');
      }
      clearLocalVodTracks();
      if (state.vodHls) { state.vodHls.subtitleTrack = -1; state.vodHls.subtitleDisplay = false; }
      state.vodSubBlobUrl = URL.createObjectURL(new Blob([text], { type: 'text/vtt' }));
      const track = document.createElement('track');
      track.kind = 'subtitles';
      track.label = file.name;
      track.srclang = 'fa';
      track.src = state.vodSubBlobUrl;
      track.default = true;
      track.setAttribute('data-local', '1');
      vodVideo.appendChild(track);
      setTimeout(() => {
        Array.from(vodVideo.textTracks || []).forEach((tt, idx) => { tt.mode = idx === vodVideo.textTracks.length - 1 ? 'showing' : 'disabled'; });
      }, 100);
      renderVodSubMenu(state.vodHls);
      toast(file.name);
    } catch (err) { toast(err.message); }
  };

  // Flag Language Dropdown
  $('langTrigger').onclick = (e) => {
    e.stopPropagation();
    $('langMenu').classList.toggle('hidden');
  };
  document.querySelectorAll('.lang-option').forEach((opt) => {
    opt.onclick = async () => {
      $('langMenu').classList.add('hidden');
      state.settings = await window.tveasy.updateSettings({ language: opt.dataset.lang });
      applyLocaleAndTheme();
    };
  });
  document.addEventListener('click', (e) => {
    if (!e.target.closest('#langDropdown')) $('langMenu').classList.add('hidden');
    if (!e.target.closest('.popover-anchor')) {
      closeHudPopovers();
      closeVodPopovers();
    }
  });

  $('btnThemeQuick').onclick = async () => {
    const next = state.settings.theme === 'light' ? 'dark' : 'light';
    state.settings = await window.tveasy.updateSettings({ theme: next });
    applyLocaleAndTheme();
  };

  document.querySelectorAll('.rail-btn[data-tab]').forEach((b) => { b.onclick = () => switchTab(b.dataset.tab); });

  $('tvSearchInput').oninput = () => loadChannels();
  $('btnSyncCountry').onclick = async () => {
    if (['FAV', 'RECENT', 'CUSTOM'].includes(state.activeCountry)) return;
    toast(`Syncing ${state.activeCountry}…`);
    try {
      const res = await window.tveasy.syncCountry(state.activeCountry);
      state.channels = res.channels;
      renderChannels();
      toast(`Synced ${res.count} channels`);
    } catch (e) { toast(e.message); }
  };

  // Player Controls
  const video = $('videoPlayer');
  video.onplay = () => updatePlayPauseIcon(false);
  video.onpause = () => updatePlayPauseIcon(true);
  $('btnPlayPause').onclick = () => { video.paused ? video.play().catch(() => {}) : video.pause(); };
  $('btnMute').onclick = () => { video.muted = !video.muted; updateMuteIcon(video.muted); };
  $('volumeSlider').oninput = (e) => {
    video.volume = Number(e.target.value);
    video.muted = video.volume === 0;
    updateMuteIcon(video.muted);
  };
  $('btnReloadStream').onclick = () => startStreamAt(state.currentServerIdx);
  $('btnServerMenu').onclick = (e) => {
    e.stopPropagation();
    $('qualityPopover').classList.add('hidden');
    $('audioPopover').classList.add('hidden');
    $('subPopover').classList.add('hidden');
    $('serverPopover').classList.toggle('hidden');
  };
  $('btnAudioMenu').onclick = (e) => {
    e.stopPropagation();
    $('serverPopover').classList.add('hidden');
    $('qualityPopover').classList.add('hidden');
    $('subPopover').classList.add('hidden');
    $('audioPopover').classList.toggle('hidden');
  };
  $('btnSubMenu').onclick = (e) => {
    e.stopPropagation();
    $('serverPopover').classList.add('hidden');
    $('qualityPopover').classList.add('hidden');
    $('audioPopover').classList.add('hidden');
    $('subPopover').classList.toggle('hidden');
  };
  $('btnQualityMenu').onclick = (e) => {
    e.stopPropagation();
    $('serverPopover').classList.add('hidden');
    $('audioPopover').classList.add('hidden');
    $('subPopover').classList.add('hidden');
    $('qualityPopover').classList.toggle('hidden');
  };
  $('btnPipPlayer').onclick = async () => {
    const v = $('videoPlayer');
    if (document.pictureInPictureElement) {
      document.exitPictureInPicture().catch(() => {});
      return;
    }
    if (v && v.readyState >= 1 && typeof v.requestPictureInPicture === 'function') {
      try {
        await v.requestPictureInPicture();
        return;
      } catch (_) {}
    }
    toast('Picture-in-Picture requires an active video');
  };
  $('btnFullscreen').onclick = () => {
    document.fullscreenElement ? document.exitFullscreen() : $('videoShell').requestFullscreen().catch(() => {});
  };
  $('btnPrevCh').onclick = () => {
    if (!state.currentChannel || !state.channels.length) return;
    const i = state.channels.findIndex((c) => c.id === state.currentChannel.id);
    playChannel(state.channels[(i - 1 + state.channels.length) % state.channels.length]);
  };
  $('btnNextCh').onclick = () => {
    if (!state.currentChannel || !state.channels.length) return;
    const i = state.channels.findIndex((c) => c.id === state.currentChannel.id);
    playChannel(state.channels[(i + 1) % state.channels.length]);
  };
  $('btnFavPlayer').onclick = async () => {
    if (!state.currentChannel || String(state.currentChannel.id).startsWith('DIRECT:')) return;
    const fav = await window.tveasy.toggleFavorite(state.currentChannel.id);
    state.currentChannel.isFavorite = fav;
    updateFavIcon(fav);
    loadChannels();
  };

  // Sports
  document.querySelectorAll('.seg-btn[data-sport-sub]').forEach((b) => {
    b.onclick = () => {
      state.sportSubTab = b.dataset.sportSub;
      document.querySelectorAll('.seg-btn[data-sport-sub]').forEach((x) => x.classList.toggle('active', x === b));
      state.sportSubTab === 'events' ? loadPpvEvents() : loadSportsChannels();
    };
  });
  $('sportsSearchInput').oninput = () => (state.sportSubTab === 'events' ? renderSports() : loadSportsChannels());
  $('btnRefreshPpv').onclick = () => (state.sportSubTab === 'events' ? loadPpvEvents() : loadSportsChannels());
  $('btnOpenPpvSite').onclick = () => { if (state.settings.ppvUrl) window.tveasy.openExternal(state.settings.ppvUrl); };

  // Cartoons
  document.querySelectorAll('.seg-btn[data-cartoon-sub]').forEach((b) => {
    b.onclick = () => {
      state.cartoonSubTab = b.dataset.cartoonSub;
      document.querySelectorAll('.seg-btn[data-cartoon-sub]').forEach((x) => x.classList.toggle('active', x === b));
      renderCartoonFilterChips();
      if (state.cartoonSubTab === 'live' && !state.ppvEvents.length) loadPpvEvents().then(() => renderCartoons());
      else if (state.cartoonSubTab === 'channels') loadCartoonChannels(state.cartoonChannels.length <= 4);
      else if (state.cartoonSubTab === 'animations' && !state.cartoonAnims.length) loadCartoonAnims();
      else renderCartoons();
    };
  });
  $('cartoonSearchInput').oninput = () => {
    if (state.cartoonSubTab === 'animations') return;
    renderCartoons();
  };
  $('cartoonSearchInput').onkeydown = (e) => {
    if (e.key === 'Enter' && state.cartoonSubTab === 'animations') loadCartoonAnims();
  };
  $('btnRefreshCartoons').onclick = () => {
    if (state.cartoonSubTab === 'live') loadPpvEvents().then(() => { renderCartoonFilterChips(); renderCartoons(); });
    else if (state.cartoonSubTab === 'channels') loadCartoonChannels(true);
    else loadCartoonAnims();
  };

  // Custom Channels (+)
  $('btnCustomAddChannel').onclick = openAddCustomChannelModal;
  $('btnCustomAddM3u').onclick = openAddCustomM3uModal;
  $('btnCustomImportM3u').onclick = handleImportPlaylistFile;
  $('btnCustomOpenLocal').onclick = handleOpenLocalVideo;
  $('customSearchInput').oninput = () => loadCustomChannels();

  // Movies Type Filter + Origin Toggle + Infinite Scroll
  document.querySelectorAll('.seg-btn[data-media-type]').forEach((b) => {
    b.onclick = () => {
      state.moviesMediaFilter = b.dataset.mediaType;
      document.querySelectorAll('.seg-btn[data-media-type]').forEach((x) => x.classList.toggle('active', x === b));
      loadMoviesPage(true);
    };
  });
  document.querySelectorAll('.seg-btn[data-origin]').forEach((b) => {
    b.onclick = () => {
      state.moviesOriginFilter = b.dataset.origin || 'all';
      document.querySelectorAll('.seg-btn[data-origin]').forEach((x) => x.classList.toggle('active', x === b));
      loadMoviesPage(true);
    };
  });
  document.querySelectorAll('.seg-btn[data-cartoon-origin]').forEach((b) => {
    b.onclick = () => {
      state.cartoonAnimOrigin = b.dataset.cartoonOrigin || 'all';
      document.querySelectorAll('.seg-btn[data-cartoon-origin]').forEach((x) => x.classList.toggle('active', x === b));
      loadCartoonAnims();
    };
  });
  $('btnSearchMovies').onclick = () => loadMoviesPage(true);
  $('movieSortSelect').onchange = (e) => { state.moviesSort = e.target.value || 'popular'; renderMovies(); };
  $('cartoonAnimSortSelect').onchange = (e) => { state.cartoonAnimSort = e.target.value || 'popular'; renderCartoons(); };
  $('movieSearchInput').onkeydown = (e) => { if (e.key === 'Enter') loadMoviesPage(true); };
  $('moviesGrid').addEventListener('scroll', () => {
    const g = $('moviesGrid');
    if (g.scrollHeight > g.clientHeight + 100 && state.moviesHasMore && !state.moviesLoading && g.scrollTop + g.clientHeight >= g.scrollHeight - 260) {
      loadMoviesPage(false);
    }
  });
  $('btnOpenSweetfox').onclick = () => { if (state.settings.sweetfoxUrl) window.tveasy.openExternal(state.settings.sweetfoxUrl); };
  $('btnAddMovieSite').onclick = () => {
    openModal(t('add_site'), (body) => {
      body.innerHTML = `
        <input id="newSiteName" class="field" placeholder="${escapeHtml(t('site_name'))}" />
        <input id="newSiteUrl" class="field" dir="ltr" placeholder="${escapeHtml(t('site_url'))}" />
        <button id="saveNewSite" type="button" class="btn primary">${escapeHtml(t('save'))}</button>
      `;
      body.querySelector('#saveNewSite').onclick = async () => {
        const n = body.querySelector('#newSiteName').value.trim();
        const u = body.querySelector('#newSiteUrl').value.trim();
        if (!n || !u) return;
        state.bookmarks = await window.tveasy.addBookmark(n, u);
        renderMovieBookmarks();
        closeModal();
      };
    });
  };

  // Downloads
  $('btnOpenDownloadsFolder').onclick = () => window.tveasy.openDownloadsDir();
  $('btnChangeDownloadsFolder').onclick = handleChooseFolder;
  $('btnSettingsChooseFolder').onclick = handleChooseFolder;

  // Portal (Back arrow returns straight to menu with corner Mini-Player, NOT previous episode/page)
  if (!state.storeEdition && $('portalClose')) {
    $('portalClose').onclick = closePortal;
    $('portalBack').onclick = () => {
      if (document.fullscreenElement) document.exitFullscreen().catch(() => {});
      document.body.classList.add('portal-pip');
    };
    $('portalTitle')?.addEventListener('click', () => {
      if (document.body.classList.contains('portal-pip')) document.body.classList.remove('portal-pip');
    });
    $('portalReload').onclick = () => $('portalWebview').reload();
    $('portalOpenExt').onclick = () => window.tveasy.openExternal($('portalWebview').src);
    $('portalFullscreen').onclick = () => {
      if (document.body.classList.contains('portal-pip')) {
        document.body.classList.remove('portal-pip');
        return;
      }
      document.fullscreenElement ? document.exitFullscreen() : $('portalOverlay').requestFullscreen().catch(() => {});
    };
    $('portalServerSelect').onchange = (e) => {
      const s = state.portalServers[Number(e.target.value)];
      if (!s) return;
      state.portalDetectedStream = null;
      $('portalPlayNative').classList.add('hidden');
      $('portalDownloadBtn').classList.add('hidden');
      $('portalWebview').src = s.url;
    };
    $('portalPlayNative').onclick = () => {
      const s = state.portalDetectedStream;
      if (!s) return;
      const isMediaTab = state.activeTab === 'movies' || state.activeTab === 'cartoons';
      closePortal();
      if (isMediaTab) openVodPlayer({ title: state.portalTitle, ...s });
      else playDirectStream({ title: state.portalTitle, ...s });
    };
    $('portalDownloadBtn').onclick = () => {
      if (state.portalDetectedStream) showDownloadOptions(state.portalDetectedStream);
    };
  }

  // Settings
  $('settingLanguage').onchange = async (e) => { state.settings = await window.tveasy.updateSettings({ language: e.target.value }); applyLocaleAndTheme(); };
  $('settingTheme').onchange = async (e) => { state.settings = await window.tveasy.updateSettings({ theme: e.target.value }); applyLocaleAndTheme(); };
  $('settingFontSize').onchange = async (e) => { state.settings = await window.tveasy.updateSettings({ fontScale: Number(e.target.value) || 1 }); applyLocaleAndTheme(); };
  $('settingAutoFailover').onchange = async (e) => { state.settings = await window.tveasy.updateSettings({ autoFailover: e.target.checked }); };
  $('settingPreferIranHalfPrice').onchange = async (e) => {
    state.settings = await window.tveasy.updateSettings({ preferIranHalfPrice: e.target.checked });
    loadChannels();
  };
  $('settingTimeout').onchange = async (e) => { state.settings = await window.tveasy.updateSettings({ failoverTimeoutSeconds: Math.max(5, Number(e.target.value) || 12) }); };
  $('btnSaveUrls').onclick = async () => {
    state.settings = await window.tveasy.updateSettings({
      sweetfoxUrl: $('settingSweetfoxUrl').value.trim(),
      ppvUrl: $('settingPpvUrl').value.trim()
    });
    toast(t('saved'));
  };
  $('btnAddPlaylist').onclick = async () => {
    const name = $('playlistNameInput').value.trim();
    const url = $('playlistUrlInput').value.trim();
    if (!url) return;
    try {
      const res = await window.tveasy.addPlaylist(name || 'M3U', url);
      state.customPlaylists = res.playlists;
      $('playlistNameInput').value = '';
      $('playlistUrlInput').value = '';
      renderCustomPlaylists();
      renderCountries();
      toast(`Added (${res.count})`);
    } catch (e) { toast(e.message); }
  };
  $('btnOpenGithub').onclick = () => window.tveasy.openExternal('https://github.com/arshiatxd/TVZ---TvEasy');
  $('btnCheckUpdate').onclick = async () => {
    try {
      const info = await window.tveasy.checkUpdate();
      if (info.hasUpdate) {
        openModal(`${t('update_available')} ${info.tagName}`, (body) => {
          const lang = state.settings.language === 'en' ? 'en' : 'fa';
          const blocks = (info.parsedNotes && info.parsedNotes[lang]) || [];
          const notesBox = renderReleaseNotesDom(blocks, info.notes, lang);
          body.appendChild(notesBox);
          const btn = document.createElement('button');
          btn.type = 'button';
          btn.className = 'btn primary';
          btn.textContent = info.asset ? `Download ${info.asset.name}` : 'Open Releases';
          btn.onclick = () => window.tveasy.openExternal(info.asset?.browser_download_url || info.htmlUrl);
          body.appendChild(btn);
        });
      } else {
        toast(`${t('up_to_date')} (v${state.version})`);
      }
    } catch (e) { toast(e.message); }
  };

  if (!state.storeEdition) {
    window.tveasy.onDownloadsUpdated((list) => { state.downloads = list; renderDownloads(); });
    window.tveasy.onPortalBlockedCount((count) => {
      state.portalBlockedCount = count;
      if (!state.portalDetectedStream && $('portalStatus')) $('portalStatus').textContent = `${t('blocked_ads')} ${count}`;
    });
    window.tveasy.onPortalStreamDetected((stream) => {
      state.portalDetectedStream = stream;
      if ($('portalPlayNative')) $('portalPlayNative').classList.remove('hidden');
      if ($('portalDownloadBtn')) $('portalDownloadBtn').classList.remove('hidden');
      if ($('portalStatus')) $('portalStatus').textContent = 'Stream detected';
      if (state.portalAutoDownload) {
        state.portalAutoDownload = false;
        showDownloadOptions(stream);
      }
    });
    if (window.tveasy.onDiscoverProgress) {
      window.tveasy.onDiscoverProgress((data) => {
        const txt = $('discoverProgressText');
        const stxt = $('sipDiscoverProgressText');
        const line = data?.msg || '';
        if (txt && line) txt.textContent = line;
        if (stxt && line) stxt.textContent = line;
      });
    }
    if (window.tveasy.onSilentResolveProgress) {
      window.tveasy.onSilentResolveProgress((data) => {
        const el = $('silentResolveStep');
        if (el && data?.index && data?.total) {
          el.textContent = `${t('resolving_server_step')} ${data.index} / ${data.total}`;
        }
      });
    }
  }
  $('btnCancelDiscover')?.addEventListener('click', () => {
    window.tveasy.cancelDiscoverServers?.();
    hideDiscoverOverlay();
  });
  setupFsIdleAutoHide();
}

let fsIdleTimer = null;
function setupFsIdleAutoHide() {
  const getTargets = () => [
    $('portalOverlay'),
    $('vodVideoShell'),
    $('videoShell'),
    $('sipVideoShell')
  ].filter(Boolean);
  const clearAll = () => getTargets().forEach((el) => el.classList.remove('fs-idle'));
  const bump = () => {
    clearTimeout(fsIdleTimer);
    clearAll();
    const fsEl = document.fullscreenElement;
    if (!fsEl) return;
    fsIdleTimer = setTimeout(() => {
      if (document.fullscreenElement === fsEl) fsEl.classList.add('fs-idle');
    }, 2200);
  };
  ['mousemove', 'pointermove', 'mousedown', 'keydown', 'touchstart'].forEach((ev) => {
    window.addEventListener(ev, bump, { passive: true });
  });
  document.addEventListener('fullscreenchange', bump);
}

function appendInlineRuns(el, runs) {
  for (const run of runs || []) {
    if (!run || !run.text) continue;
    if (run.code) {
      const code = document.createElement('code');
      code.textContent = run.text;
      el.appendChild(code);
    } else if (run.bold) {
      const strong = document.createElement('strong');
      strong.textContent = run.text;
      el.appendChild(strong);
    } else {
      el.appendChild(document.createTextNode(run.text));
    }
  }
}

function renderReleaseNotesDom(blocks, rawFallback, lang) {
  const box = document.createElement('div');
  box.className = 'release-notes-box';
  const isFa = lang !== 'en';
  box.dir = isFa ? 'rtl' : 'ltr';

  if (!Array.isArray(blocks) || !blocks.length) {
    const p = document.createElement('p');
    p.textContent = String(rawFallback || '').replace(/<\/?[a-zA-Z][^>]*>/g, '').trim();
    box.appendChild(p);
    return box;
  }

  let currentList = null;
  let currentSubList = null;
  for (const block of blocks) {
    if (block.type === 'bullet') {
      if (!currentList) {
        currentList = document.createElement('ul');
        box.appendChild(currentList);
        currentSubList = null;
      }
      const li = document.createElement('li');
      appendInlineRuns(li, block.runs);
      if (block.indent > 0 && currentList.lastElementChild) {
        if (!currentSubList) {
          currentSubList = document.createElement('ul');
          currentList.lastElementChild.appendChild(currentSubList);
        }
        currentSubList.appendChild(li);
      } else {
        currentSubList = null;
        currentList.appendChild(li);
      }
      continue;
    }

    currentList = null;
    currentSubList = null;
    if (block.type === 'heading') {
      const h = document.createElement('h4');
      h.className = block.level <= 2 ? 'rn-h-main' : 'rn-h-sub';
      appendInlineRuns(h, block.runs);
      box.appendChild(h);
    } else {
      const p = document.createElement('p');
      appendInlineRuns(p, block.runs);
      box.appendChild(p);
    }
  }
  return box;
}

async function handleImportPlaylistFile() {
  try {
    const res = await window.tveasy.importPlaylistFile();
    if (!res || res.canceled) return;
    state.customPlaylists = res.playlists || [];
    renderCustomPlaylists();
    renderCountries();
    if (res.code) {
      state.activeCountry = res.code;
      renderCountries();
      await loadChannels();
    } else {
      await loadCustomChannels();
    }
    toast(`${res.name} (${res.count})`);
  } catch (e) { toast(e.message); }
}

async function handleOpenLocalVideo() {
  try {
    const res = await window.tveasy.openLocalVideo();
    if (!res || res.canceled || !res.fileUrl) return;
    openVodPlayer({ title: res.title, url: res.fileUrl, offline: true, isIranHalfPrice: false });
  } catch (e) { toast(e.message); }
}

async function init() {
  const boot = await window.tveasy.bootstrap();
  state.version = boot.version;
  state.storeEdition = Boolean(boot.storeEdition);
  state.settings = boot.settings;
  state.countries = boot.countries;
  state.enabledCountries = Array.isArray(boot.enabledCountries) ? boot.enabledCountries : [];
  state.bookmarks = boot.bookmarks;
  state.customPlaylists = boot.customPlaylists;
  state.downloadsDir = boot.downloadsDir;
  state.downloads = boot.downloads;
  state.downloadManagers = boot.downloadManagers || [];
  $('versionPill').textContent = `v${boot.version}`;

  if (state.storeEdition) {
    document.body.classList.add('store-edition');
    state.activeCountry = 'IR_SAT';
    document.querySelectorAll('[data-non-store="true"]').forEach((el) => {
      if (el.id === 'portalOverlay') el.remove();
      else el.classList.add('hidden');
    });
  }

  bindEvents();
  window.__TVEASY_BIND_DONE = true;
  if (typeof window.TVEASY_V09_INIT === 'function') window.TVEASY_V09_INIT();
  applyLocaleAndTheme();
  renderMovieBookmarks();
  renderCustomPlaylists();
  await loadChannels();
}

init();
