# TvEasy (`v0.1`)

Universal lightweight Android TV & Android Phone IPTV / streaming app built with Kotlin, XML Views, and Media3 ExoPlayer. Designed specifically for low-RAM Android 8.0 TVs (tested target: **TELENOVA TTX-V033** — Android 8.0.0, 1 GB RAM, 8 GB storage, Cortex-A35 quad-core) as well as modern Android phones.

## Features (v0.1)

- **Clean, Mom-Friendly Dark UI**
  - **Android TV:** 3-column layout with slim icon rail, vertical country list with circular flags (Iran uses the **Lion & Sun** vector flag), spacious single-column channel list with crisp white focus indicator, and right spotlight panel (no heavy live preview).
  - **Android Phone:** Minimal top bar, horizontal circular flag strip, spacious channel rows, and bottom tab navigation.
- **Iran Satellite vs Iran National Split**
  - **ماهواره ایران (`IR_SAT`)** (Persiana group, Iran International, BBC/VOA Persian, Manoto, GEM, 4U TV, Avang, PMC, Tapesh, Afra, etc.) and **ایران (ملی) (`IR`)** (IRIB 1–5, Nasim, Varzesh, Namayesh, iFilm, Mostanad, Pooya, IRINN, provincial channels) appear as separate entries — both displaying Iran's **Lion & Sun** circular vector flag.
- **Top-25 Popular Channels First**
  - Curated priority ranking puts each country's main ~25 channels at the very top of the list (including **Persiana Sport / Fight**, **IRIB Varzesh**, **TRT Spor**, **TRT Spor Yildiz**, **A Spor**, **HT Spor**, **Tivibu Spor**, **beIN SPORTS XTRA**, **CBS Sports Golazo**, **FIFA+**, **Real Madrid TV HD**, **Eurosport 1 & 2** in Football & Sports), followed alphabetically by the rest.
- **Accurate Category Filtering**
  - 3-tier classification accurately separates **Movies & Series**, **Music**, **Sports**, **News**, **Entertainment**, **Kids**, and **Documentary** without false positives.
- **Multi-Server Playback & Smart Failover**
  - Automatic failover on HTTP 403/404/network/decoder errors or buffering stall (configurable timeout, default 8s), remembers last working server per channel, and includes instant manual switching in the fullscreen HUD.
  - Automatic **Low-RAM Mode** on ≤1.5 GB RAM devices (capped ExoPlayer buffer + RGB_565 logos with 6% heap & 20 MB disk limits).
- **PPV.ST Live Sports & SweetFox Movies**
  - **PPV.ST:** Native live events feed from `https://api.ppv.st/api/streams` (Football prioritized) with substream server switching and direct embed playback.
  - **SweetFox:** Native trending catalog from `https://sweetfox.st/catalog.js` plus upgraded `WebPortalActivity` with ad/popup blocking, TV virtual mouse cursor, ES2022 polyfills, Android 8.0 Let's Encrypt TLS compatibility, and `.m3u8`/`.mpd`/`.mp4` stream handoff to ExoPlayer.
- **Turkey-IP Networking**
  - Optional Cloudflare DNS-over-HTTPS (`1.1.1.1`), HTTP/SOCKS proxy support, per-stream `Referer`/`User-Agent`, and non-geoblocked mirror prioritization.
- **Bilingual:** Persian (RTL, default) and English (LTR).

## Build Flavors & Separate Folders

- **Android TV flavor (`tv`):** Always launches in the calm 3-column D-Pad TV layout with virtual mouse cursor support — ideal even on budget Android 8.0 TVs (like TELENOVA TTX-V033) that omit `FEATURE_LEANBACK`.
  - Release output: `releases/android-tv/TvEasy-TV-v0.1.apk`
- **Android Phone flavor (`phone`):** Always launches in the clean touch mobile layout with bottom navigation bar.
  - Release output: `releases/android-phone/TvEasy-Phone-v0.1.apk`

## Build Requirements

- JDK 21 (`JAVA_HOME` pointing to OpenJDK 21)
- Android SDK Platform 35, Build Tools 35.0.0 (`minSdk 26`, `targetSdk 35`)

```bash
./gradlew testTvDebugUnitTest testPhoneDebugUnitTest assembleTvRelease assemblePhoneRelease
```
