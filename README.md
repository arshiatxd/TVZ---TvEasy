# TvEasy (`v0.6`)

**English** | [فارسی (Persian)](README.fa.md) | [Changelog / Patch Notes](CHANGELOG.md)

Lightweight, ad-free native **Android TV**, **Android Phone**, and **Windows Liquid Glass Desktop** IPTV/streaming app. Android is built with **Kotlin, XML Views, Media3 ExoPlayer, and embedded LibVLC 3.6.5** (engineered for low-RAM Android 8.0 TVs like **TELENOVA 40S8001 / TTX-V033** as well as modern phones); Windows is built with **Electron + `hls.js`** featuring an Apple/iOS-style **Liquid Glass** Dark & Light UI.

## Key Features

- **Cross-Platform: Android TV, Android Phone & Windows Liquid Glass (`v0.6`)**
  - **Android TV (`tv` flavor):** Remote-friendly 3-column D-Pad layout + virtual mouse cursor for web portals.
  - **Android Phone (`phone` flavor):** Clean touch layout with Android 15 / 3-button navigation bar & cutout safe insets (`v0.6`).
  - **Windows Desktop (`windows/`):** Frameless **Liquid Glass** translucent UI (Windows 11 Acrylic + animated aurora orbs + `backdrop-filter: blur(28px)`), Dark & Light glass modes, Persian RTL & English LTR, Live TV (`hls.js` + YouTube-style live HUD), Sports/PPV.ST, SweetFox + 11 servers, mini-player mode, and built-in Download Manager.
- **Movie Downloads from Websites (`v0.6`)**
  - **Android:** Direct `.mp4`/`.mkv`/`.webm` downloads via `DownloadManager` (scoped cleanly for API 26–28 & `MediaStore` on API 29+), plus native **HLS `.m3u8` downloader** with **AES-128** decryption and offline playback inside **Movies → Downloads**. Long-press any SweetFox card or tap the download button inside `WebPortalActivity`.
  - **Windows:** Intercepts website `will-download` links AND downloads/decrypts `.m3u8` streams (losslessly remuxed to `.mp4` via `ffmpeg` if installed), with live speed/progress, Cancel, Show in Folder, and Play Offline.
- **Embedded LibVLC 3.6.5 & Legacy Smart TV Audio Fix (`v0.5`)**
  - 5 selectable engines (`LibVLC OpenSL ES` default on TV, `LibVLC AudioTrack`, `ExoPlayer TV PCM`, `ExoPlayer Standard`, `System MediaPlayer`), `AudioRouteFixer` (`CONTENT_TYPE_MUSIC`), audio diagnostic & 440Hz beep tests, and WebView 61 (`Chrome 61`) optimizations.
- **Iran Satellite vs Iran National Split + Top-25 Ranking**
  - **Iran (Satellite) (`IR_SAT`)** and **Iran (National) (`IR`)** appear separately with the authentic **Lion & Sun** circular flag; Top-25 flagship channels per country appear first with 15-server caps and **24 verified Filbox backup mirrors** for Turkish channels.
- **Built-in GitHub Releases Auto-Updater**
  - Android checks `releases/latest` every 6 hours, ignores Windows `.exe` assets, picks the smaller `_arm64` / `_arm32` APK on `v0.5+`, and keeps the Universal APK alphabetically first for `v0.4.1` compatibility. Windows checks for `TvEasy-Windows-*.exe`.

## Release Downloads (`v0.6` — 7 Files)

Attach all **7 files** when publishing GitHub Release `v0.6`:
- `releases/android-tv/TvEasy-TV-v0.6.apk` — Android TV Universal (`arm64-v8a` + `armeabi-v7a`, no `x86`, **91.91 MB**)
- `releases/android-tv/TvEasy-TV-v0.6_arm64.apk` — Android TV 64-bit (`arm64-v8a`, **54.01 MB**)
- `releases/android-tv/TvEasy-TV-v0.6_arm32.apk` — Android TV 32-bit (`armeabi-v7a`, **41.91 MB**)
- `releases/android-phone/TvEasy-Phone-v0.6.apk` — Android Phone Universal (`arm64-v8a` + `armeabi-v7a`, no `x86`, **91.91 MB**)
- `releases/android-phone/TvEasy-Phone-v0.6_arm64.apk` — Android Phone 64-bit (`arm64-v8a`, **54.01 MB**)
- `releases/android-phone/TvEasy-Phone-v0.6_arm32.apk` — Android Phone 32-bit (`armeabi-v7a`, **41.91 MB**)
- `releases/windows/TvEasy-Windows-v0.6-Portable.exe` — Windows x64 Portable (`Liquid Glass`, **77.09 MB**)

Using `_arm64` / `_arm32` keeps the Universal APK (`'.'` ASCII 46) alphabetically **before** the ABI splits (`'_'` ASCII 95) so `v0.4.1` clients always receive the safe Universal APK. Keep the same signing keystore across Android releases for seamless in-place upgrades.

## Build Instructions

### Android (JDK 21, SDK Platform 35, Build Tools 35.0.0)
```bash
./gradlew testTvDebugUnitTest testPhoneDebugUnitTest assembleTvRelease assemblePhoneRelease
```

### Windows Desktop (`windows/`, Node.js 20+)
```bash
cd windows
npm install
npm test
npm run build:win
```
Output: `windows/dist/TvEasy-Windows-v0.6-Portable.exe`.
