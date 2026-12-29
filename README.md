<p align="center">
  <img src="docs/images/logo.png" alt="TvEasy Logo" width="96" />
</p>

<h1 align="center">TvEasy</h1>

<p align="center">
  <strong>v0.9</strong> — Lightweight, ad-free Live TV, Sports, Cartoons, Anime &amp; Movies for <strong>Android TV</strong>, <strong>Android Phone</strong>, <strong>Windows Desktop</strong>, <strong>Microsoft Store</strong>, and <strong>Samsung Smart TV (Tizen)</strong>.
</p>

<p align="center">
  <strong>English</strong> | <a href="README.fa.md">فارسی (Persian)</a> | <a href="CHANGELOG.md">Changelog / Patch Notes</a>
</p>

<p align="center">
  <img src="docs/images/promo-hero.png" alt="TvEasy Desktop Showcase" width="100%" />
</p>

---

## Showcase

<p align="center">
  <img src="docs/images/promo-live-tv.png" alt="TvEasy Multi-Server Live TV & Sports" width="100%" />
</p>

<p align="center">
  <img src="docs/images/promo-android.png" alt="TvEasy Android — Persian Dubs & Server Picker" width="100%" />
</p>

## Screenshots

### Windows Desktop
| Live TV (Persian RTL — 3-Column) | Movies & Series (`All / Iranian / Foreign`) |
| :---: | :---: |
| <img src="docs/images/desktop-tv-fa.png" alt="Windows Live TV" width="100%" /> | <img src="docs/images/desktop-movies-en.png" alt="Windows Movies & Series" width="100%" /> |
| **Live Sports & Category Filters** | **In-Place VOD Player (`MovieLand` / Half-Price)** |
| <img src="docs/images/desktop-sports-en.png" alt="Windows Live Sports" width="100%" /> | <img src="docs/images/desktop-vod-fa.png" alt="Windows VOD Player" width="100%" /> |

### Android (Phone & TV)
| Live TV (English) | Live TV (Persian) | Movies & Series | Server Picker (`Iran *` / Foreign) |
| :---: | :---: | :---: | :---: |
| <img src="docs/images/android-tv-list-en.jpg" alt="Android Live TV EN" width="190" /> | <img src="docs/images/android-tv-list-fa.jpg" alt="Android Live TV FA" width="190" /> | <img src="docs/images/android-movies-en.jpg" alt="Android Movies" width="190" /> | <img src="docs/images/android-server-picker-en.jpg" alt="Android Server Picker EN" width="190" /> |

| Live Sports Player (Android) | Dual-Audio & Subtitles (Android VOD) |
| :---: | :---: |
| <img src="docs/images/android-player-live.jpg" alt="Android Live Sports Player" width="420" /> | <img src="docs/images/android-player-vod.jpg" alt="Android VOD Audio & Subtitles" width="420" /> |

---

## Key Features (`v0.8`)

- **Android TV, Android Phone & Windows Desktop (`Portable`, `Setup`, & `Microsoft Store .appx`)**
  - **Android TV (`tv` flavor):** Remote-friendly 3-column D-Pad layout, **Font Size** moved to the top of Settings (with Android 8 `fontScale` override fix + **TV Jumbo 145%** preset), embedded **LibVLC 3.6.5**, virtual cursor, and full **Fullscreen + Video Control HUD** inside Movies/Sports/Cartoons portals (`-10s`/`+10s`, Play/Pause, Mute, Server Picker, Native Player handoff).
  - **Android Phone (`phone` flavor):** Touch UI with Android 15 / 3-button nav safe insets and **silent-phone volume protection** (never unmutes or raises volume when opening a stream while muted).
  - **Windows Desktop (`windows/`):** Compact matte **3-column TV-style layout**, bare transparent logo, circular vector flags for 28+ countries, flag-based language dropdown, Dark & Light themes, RTL/LTR, floating corner mini-player, true portal fullscreen, and **Setup**, **Portable**, and **Microsoft Store (`.appx`)** packages.
- **Iran Satellite Connectivity & Multi-Server Auto-Failover**
  - Chained **Multi-DoH** DNS fallback (**Cloudflare → Google → Quad9**) with automatic **Iran ISP DNS sinkhole bypass (`10.10.34.*`)** and Turkey sinkhole detection (`195.175.254.2`).
  - Automatic **LibVLC → DoH-protected ExoPlayer** fallback when all servers fail, refreshed **BBC Persian, Iran International, VOA Persian, MBC Persia, Persiana Sport, and GEM** mirrors (`329` bundled servers across `113` channels), and clear ISP-filtering hint when a satellite host requires VPN/Proxy.
- **MovieLand + SweetFox Zero-Duplicate Archive, Dual Audio & Origin Toggle**
  - Composable **All / Iranian / Foreign** origin toggle (default: **All**) placed below **Open in Browser** across Movies, Series, Persian Dub, all Genres, Search, and Cartoon Animations.
  - Localized Persian titles with simultaneous Persian + English search, **Iran Server (MovieLand)** half-price `*` flag badge vs **Foreign Server (SweetFox)** chooser, and **single-stream invariant** (zero overlapping audio when switching from floating mini-player).
  - Full VOD controls: seekbar, `-10s`/`+10s`, Stop, real HLS quality selector (`Auto`, `240p`–`1080p`), speed (`0.75x`–`2x`), dual audio (Persian Dub / Original), HLS + local `.srt`/`.vtt` subtitles (Windows).
- **Sports, Cartoons, Custom `+` Tab & Offline Downloads**
  - Soccer-ball Sports tab with live count, sport filters, and unrelated streams removed; dedicated **Cartoons** tab (Live 24/7, Cartoon TV, Animations); dedicated **`+` Custom Channels** tab (multi-server channels + M3U playlists).
  - Built-in direct + HLS (AES-128) downloader, **IDM / FDM** (Windows) & **ADM / 1DM** (Android) handoff, and custom download folder.

## Release Downloads (`v0.9` — 12 Files)

Attach all **12 files** when publishing GitHub Release `v0.9`:
- `releases/windows/TvEasy-Windows-v0.9-Setup.exe` — Windows x64 Installer (**NSIS**)
- `releases/windows/TvEasy-Windows-v0.9-Portable.exe` — Windows x64 Portable (SFX)
- `releases/windows/TvEasy-Windows-v0.9-Portable.zip` — **Windows x64 Portable ZIP** (Defender-friendly, no SFX packer)
- `releases/windows/TvEasy-Windows-v0.9-Store.appx` — **Windows Microsoft Store Package (`.appx` v0.9.0.0 — DMCA-safe official FTA broadcasters + M3U/local)**
- `releases/windows/SHA256SUMS.txt` — SHA-256 checksums for Windows builds
- `releases/samsung-tizen/TvEasy-Tizen-v0.9.wgt` — **Samsung Smart TV Widget (Tizen 3.0–8.0+)**
- `releases/android-tv/TvEasy-TV-v0.9.apk` — Android TV Universal (`arm64-v8a` + `armeabi-v7a`, no `x86`)
- `releases/android-tv/TvEasy-TV-v0.9_arm64.apk` — Android TV 64-bit (`arm64-v8a`)
- `releases/android-tv/TvEasy-TV-v0.9_arm32.apk` — Android TV 32-bit (`armeabi-v7a`)
- `releases/android-phone/TvEasy-Phone-v0.9.apk` — Android Phone Universal (`arm64-v8a` + `armeabi-v7a`, no `x86`)
- `releases/android-phone/TvEasy-Phone-v0.9_arm64.apk` — Android Phone 64-bit (`arm64-v8a`)
- `releases/android-phone/TvEasy-Phone-v0.9_arm32.apk` — Android Phone 32-bit (`armeabi-v7a`)

Using `_arm64` / `_arm32` keeps the Universal APK (`'.'` ASCII 46) alphabetically **before** the ABI splits (`'_'` ASCII 95) so older auto-updaters always download the safe Universal APK. Keep the same signing keystore across Android releases for seamless in-place upgrades.

## Build Instructions

### Android (JDK 21, SDK Platform 35, Build Tools 35.0.0)
```bash
./gradlew testTvDebugUnitTest testPhoneDebugUnitTest assembleTvRelease assemblePhoneRelease
```

### Windows Desktop & Microsoft Store (`windows/`, Node.js 20+)
```bash
cd windows
npm install
npm test
npm run build:win    # Portable + NSIS Setup EXEs
npm run build:store  # Microsoft Store .appx package
```

> **Microsoft Partner Center Note:** Before uploading `TvEasy-Windows-v0.8-Store.appx` to Microsoft Store, replace `build.appx.identityName`, `build.appx.publisher`, and `build.appx.publisherDisplayName` in `windows/package.json` with the exact values assigned to your app in Partner Center.
