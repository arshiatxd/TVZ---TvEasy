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
  <img src="docs/images/promo-hero.png" alt="TvEasy v0.9 Showcase" width="100%" />
</p>

---

## Showcase

<p align="center">
  <img src="docs/images/promo-devices.png" alt="TvEasy Across Desktop, Android TV, Phone & Web" width="100%" />
</p>

<p align="center">
  <img src="docs/images/promo-android.png" alt="TvEasy Android — Circular Flags, Cartoons, Sports & Movies" width="100%" />
</p>

## Screenshots

### Windows Desktop
| Live TV (Persian RTL — 3-Column) | Cartoons & Anime (`All` Default) |
| :---: | :---: |
| <img src="docs/images/desktop-tv-fa.png" alt="Windows Live TV" width="100%" /> | <img src="docs/images/desktop-cartoons-fa.png" alt="Windows Cartoons & Anime" width="100%" /> |
| **Live Sports & YouTube-Style Player** | **Movies & Series (`All / Iranian / Foreign`)** |
| <img src="docs/images/desktop-sports-fa.png" alt="Windows Live Sports" width="100%" /> | <img src="docs/images/desktop-movies-fa.png" alt="Windows Movies & Series" width="100%" /> |

### Android (Phone & TV)
| Live TV (Circular Flags) | `+ Add Country` (43 Flags) | Movies & Series | Sports (Dropdown Filters) |
| :---: | :---: | :---: | :---: |
| <img src="docs/images/phone-tv.png" alt="Android Live TV" width="190" /> | <img src="docs/images/phone-flags.png" alt="Android Add Country Flags" width="190" /> | <img src="docs/images/phone-movies.png" alt="Android Movies" width="190" /> | <img src="docs/images/phone-sports.png" alt="Android Sports" width="190" /> |

| Phone Landscape (Side Rail & 2-Col Sports) | Android TV Home |
| :---: | :---: |
| <img src="docs/images/phone-sports-land.png" alt="Android Phone Landscape Sports" width="420" /> | <img src="docs/images/tv-home.png" alt="Android TV Home" width="420" /> |

---

## Key Features (`v0.9`)

- **True 1:1 Circular Flags for All 43 Countries:** Crisp, unclipped circular flags across Windows, Android Phone, Android TV, Samsung Tizen, and Web — including the **Lion-and-Sun Iran flag**, full **UAE red hoist bar**, **Saudi shahada/sword**, **Iraq**, and traditional **Afghanistan** tricolor.
- **Global Diaspora & Europe / Germany Support (`204` Starter Channels):** `starterVersion = 13` adds 19 verified live Germany (`DE`) and global Iranian Satellite (`IR_SAT`) channels plus 20 backup mirrors (total **`204` starter channels** synced across all platforms), with global CDN tier ranking when Iran half-price mode is off.
- **In-Place YouTube-Style Sports Player & Accurate Broadcasters:** Windows plays Sports broadcasters inline with a full YouTube-style Live HUD (red progress line, NO timestamp, Prev/Play-Pause/Next, Mute+Volume, `S1` server & Quality popovers, Fav, Reload, PiP, Fullscreen, Find Servers). ESPN schedule cards show **real verified broadcasters only** (zero fake injections) with broadcaster logos and on-demand country sync.
- **Android Sports Dropdowns, Phone Landscape Rail & Matte Pill Nav:** Compact single-row matte dropdowns (`Sport / Status / Sort`) on Android Sports matching Movies & Cartoons, scrollable Hero card, automatic side-rail navigation + 2-column grids in Phone Landscape, and a unified icon-only matte bottom pill in Portrait.
- **Cartoons `All` Default, Iranian Animations & Persian-Dubbed Content:** Default `All` tab blends Kitsu Anime, Iranian Animations, Persian-Dubbed cartoons, Kids TV, and 24/7 streams with cached TMDB artwork enrichment and clean empty-state handling.
- **Silent Desktop Downloads, Corner Mini-Player & Auto-Discover Servers:** Silent in-app downloads on Windows, Back arrow returns straight to the menu with corner mini-player (`portal-pip` / `vod-pip`), fullscreen top-bar auto-hide, **+12% larger** status/discover overlays, and cancelable automatic new-server discovery when all servers fail.
- **Cross-Platform Editions:** Android TV (`tv`), Android Phone (`phone`), Windows x64 (`Setup.exe`, `Portable.exe`, `Portable.zip`), DMCA-safe Microsoft Store (`.appx`), and Samsung Smart TV (`Tizen .wgt` 3.0–8.0+).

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

> **Microsoft Partner Center Note:** Before uploading `TvEasy-Windows-v0.9-Store.appx` to Microsoft Store, replace `build.appx.identityName`, `build.appx.publisher`, and `build.appx.publisherDisplayName` in `windows/package.json` with the exact values assigned to your app in Partner Center.
