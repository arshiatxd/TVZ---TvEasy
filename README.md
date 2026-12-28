# TvEasy (`v0.6`)

**English** | [فارسی (Persian)](README.fa.md) | [Changelog / Patch Notes](CHANGELOG.md)

Lightweight, ad-free native **Android TV**, **Android Phone**, and **Windows Desktop** IPTV/streaming app. Android is built with **Kotlin, XML Views, Media3 ExoPlayer, and embedded LibVLC 3.6.5** (optimized for low-RAM Android 8.0 TVs like **TELENOVA 40S8001 / TTX-V033** as well as phones); Windows is built with **Electron + `hls.js`** using a clean, matte, TV-inspired 3-column desktop UI with Dark & Light themes.

## Key Features

- **Android TV, Android Phone & Windows Desktop (`v0.6`)**
  - **Android TV (`tv` flavor):** Remote-friendly 3-column D-Pad layout + virtual mouse cursor for web portals.
  - **Android Phone (`phone` flavor):** Clean touch layout with Android 15 / 3-button navigation bar & cutout safe insets (`v0.6`).
  - **Windows Desktop (`windows/`):** Compact matte **3-column TV-style layout** (slim 54px icon rail, vertical circular-flag country list with all 28+ vector flags, channel list, cinema player), bare transparent header logo, circular-flag language dropdown, sleek SVG player HUD, custom toggle switches, Dark & Light themes, Persian RTL & English LTR, mini-player mode, and both **Portable** and **NSIS Setup Installer** builds.
- **Movies, Series, Sports Filters & Infinite Scroll (`v0.6`)**
  - **Movies & Series:** Type filter (**All / Movies / Series**), **Genre filter** (Action, Comedy, Drama, Sci-Fi, Thriller, Horror, Crime, Romance, Animation, Documentary, Family), interleaved popular TV series discovery, **infinite scroll**, hover title overlay on Windows posters, and **Open in Browser**.
  - **Sports:** Renamed cleanly to **Sports** (no `PPV` labels), **Sport category filter** (Football, Basketball, UFC & Combat, Wrestling, Tennis, Motorsport, Hockey & Other), and **Open in Browser**.
- **Movie Downloads, Download Managers & Custom Folder (`v0.6`)**
  - **Android:** Direct `.mp4`/`.mkv`/`.webm` via `DownloadManager`, native **HLS `.m3u8` downloader** with **AES-128** decryption, **ADM / 1DM external download manager** & Copy Link options, **custom SAF download folder** in Settings, and offline playback inside **Movies → Downloads**.
  - **Windows:** Built-in direct + HLS downloader (lossless `ffmpeg` `.mp4` remux when installed), auto-detected **IDM / FDM** handoff + Copy Link, and **Change Download Folder** inside Downloads and Settings.
- **Typography, Player Polish & Star TV Refresh (`v0.6`)**
  - **Font Size** setting (`Small / Medium / Large / Extra Large`) on Android & Windows.
  - Compact **top-center server-switching pill** inside the player across all platforms.
  - Refreshed **Star TV** mirrors (`PuhuTV Official`, `Star TV Web`, `Star TV Mirror`) with `Referer: https://www.startv.com.tr/` and two active Turkish M3U feeds.
- **Embedded LibVLC 3.6.5 & Legacy Smart TV Audio Fix (`v0.5`)**
  - 5 selectable engines (`LibVLC OpenSL ES` default on TV, `LibVLC AudioTrack`, `ExoPlayer TV PCM`, `ExoPlayer Standard`, `System MediaPlayer`), `AudioRouteFixer`, audio diagnostic & 440Hz beep tests, and WebView 61 optimizations.

## Release Downloads (`v0.6` — 8 Files)

Attach all **8 files** when publishing GitHub Release `v0.6`:
- `releases/windows/TvEasy-Windows-v0.6-Setup.exe` — Windows x64 Installer (**77.31 MB**)
- `releases/windows/TvEasy-Windows-v0.6-Portable.exe` — Windows x64 Portable (**77.10 MB**)
- `releases/android-tv/TvEasy-TV-v0.6.apk` — Android TV Universal (`arm64-v8a` + `armeabi-v7a`, no `x86`)
- `releases/android-tv/TvEasy-TV-v0.6_arm64.apk` — Android TV 64-bit (`arm64-v8a`)
- `releases/android-tv/TvEasy-TV-v0.6_arm32.apk` — Android TV 32-bit (`armeabi-v7a`)
- `releases/android-phone/TvEasy-Phone-v0.6.apk` — Android Phone Universal (`arm64-v8a` + `armeabi-v7a`, no `x86`)
- `releases/android-phone/TvEasy-Phone-v0.6_arm64.apk` — Android Phone 64-bit (`arm64-v8a`)
- `releases/android-phone/TvEasy-Phone-v0.6_arm32.apk` — Android Phone 32-bit (`armeabi-v7a`)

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
Outputs: `windows/dist/TvEasy-Windows-v0.6-Portable.exe` and `windows/dist/TvEasy-Windows-v0.6-Setup.exe`.
