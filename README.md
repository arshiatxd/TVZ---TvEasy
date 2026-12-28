# TvEasy (`v0.4.1`)

**English** | [فارسی (Persian)](README.fa.md) | [Changelog / Patch Notes](CHANGELOG.md)

Lightweight, ad-free native Android TV & Android Phone IPTV/streaming app built with **Kotlin, XML Views, and Media3 ExoPlayer**. Engineered specifically for low-RAM Android 8.0 TVs (**TELENOVA TTX-V033** — Android 8.0.0, 1 GB RAM, 8 GB storage, Cortex-A35 quad-core) as well as Android phones.

## Key Features

- **Separate Android TV & Phone Builds**
  - **Android TV (`tv` flavor):** Always opens in a calm, remote-friendly **3-column D-Pad layout** (slim icon rail, vertical circular-flag country selector, spacious single-column channel list with crisp white focus bar, and right spotlight panel) + built-in TV virtual mouse cursor for web portals — even on budget Android 8.0 TVs lacking `FEATURE_LEANBACK`.
  - **Android Phone (`phone` flavor):** Always opens in a clean touch layout with horizontal circular country flags and bottom navigation bar.
- **Built-in GitHub Releases Auto-Updater (`v0.2`)**
  - Automatically checks `releases/latest` (every 6 hours silently on launch, or manually via **Settings → Check for Updates**).
  - Picks the exact APK for your device flavor (`TvEasy-TV-*.apk` or `TvEasy-Phone-*.apk`), streams download with progress directly to cache, requests Android 8+ install permission once if needed, launches installer via `FileProvider`, and cleans up temporary APK files on next start to preserve 8 GB TV storage.
- **Iran Satellite vs Iran National Split**
  - **Iran (Satellite) (`IR_SAT`)** (Persiana group, Iran International, BBC/VOA Persian, Manoto, GEM, 4U TV, Avang, PMC, Tapesh, Afra, etc.) and **Iran (National) (`IR`)** (IRIB 1–5, Nasim, Varzesh, Namayesh, iFilm, Mostanad, Pooya, IRINN, provincial channels) appear separately — both displaying the **Lion & Sun** circular vector flag.
- **Top-25 Popular Channels First + Accurate Filters**
  - Each country's ~25 primary flagship channels appear immediately at the top of the list (followed alphabetically by the rest).
  - 3-tier classification accurately separates **Movies & Series**, **Music**, **Sports**, **News**, **Entertainment**, **Kids**, and **Documentary** without false positives.
- **Multi-Server Playback, TV Audio Fix & Anti-Lag (`v0.4`)**
  - **3-Layer TV Audio Fix:** Prioritizes built-in Android software audio decoders (`OMX.google.*` / `c2.android.*`), forces stereo 16-bit PCM `AudioSink`, disables TV audio-focus preemption, and includes a built-in **System `MediaPlayer`** fallback engine plus **Open in External Player** (`VLC` / `MX Player`).
  - **Anti-Lag Low-RAM Profile:** Caps TV/Low-RAM `AUTO` streams to 720p @ 2.8 Mbps / 30fps (plus manual 480p option), tunes `10s / 24s` time-prioritized buffering, enables chunkless HLS prep, and uses **`SmartFallbackDns`** (local DNS first, auto Cloudflare DoH fallback on errors or Turkish ISP sinkhole IPs).
  - **Phone Mini-Player (PiP):** Picture-in-Picture button and auto-PiP on leaving the player/portal on phones with Play/Pause & Next Channel controls.
  - Immediate failover on HTTP 403/404/network/decoder errors and configurable stall timeout (default 12s); remembers last working server per channel.
- **Football / PPV.ST & SweetFox Movies (`v0.4`)**
  - **PPV.ST:** Native live events feed from `https://api.ppv.st/api/streams` (Football prioritized, JWPlayer + Clappr fallback variants in framed WebView with DoH bridge) + **Persiana Sport / Fight**, **IRIB Varzesh**, **TRT Spor**, **TRT Spor Yildiz**, **A Spor**, **HT Spor**, **Tivibu Spor**, **beIN SPORTS XTRA**, **CBS Sports Golazo**, **FIFA+**, **Real Madrid TV HD**, **Eurosport 1 & 2**, and more.
  - **SweetFox:** Live trending & real-time search via `https://sweetfox.st/tmdb/*`, Season/Episode picker for series, direct switching across all **11 official embed servers**, hardened `WebPortalActivity` with DoH/Proxy bridge, popunder blocking, ES2022 polyfills, Android 8.0 TLS compat, and MIME/URL stream handoff to ExoPlayer or external players.
- **Turkey-IP Friendly Networking**
  - Optional Cloudflare DNS-over-HTTPS (`1.1.1.1`), HTTP/SOCKS proxy support, per-stream `Referer`/`User-Agent`, and non-geoblocked mirror prioritization.
- **Bilingual UI:** Persian (`fa`, RTL — default) and English (`en`, LTR).

## Download & Publishing Releases (Auto-Updater)

When publishing a new GitHub Release (e.g. tag `v0.4.1`), attach both release APKs:
- `releases/android-tv/TvEasy-TV-v0.4.1.apk` → **Android TV**
- `releases/android-phone/TvEasy-Phone-v0.4.1.apk` → **Android Phone**

Keep the **same signing keystore** across releases so updates install seamlessly in-place without clearing favorites or settings.

## Build Instructions

Requires **JDK 21** and Android SDK Platform **35** / Build Tools **35.0.0** (`minSdk 26`, `targetSdk 35`):

```bash
./gradlew testTvDebugUnitTest testPhoneDebugUnitTest assembleTvRelease assemblePhoneRelease
```

Release APK outputs:
- `app/build/outputs/apk/tv/release/app-tv-release.apk` → copied to `releases/android-tv/TvEasy-TV-v0.4.1.apk`
- `app/build/outputs/apk/phone/release/app-phone-release.apk` → copied to `releases/android-phone/TvEasy-Phone-v0.4.1.apk`
