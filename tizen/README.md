# TvEasy for Samsung Smart TV (Tizen `.wgt`) — v0.9

ES5-compatible Samsung Smart TV web widget supporting **Tizen 3.0 through 8.0+**.

## Features
- **Hardware AVPlay + `hls.js` Fallback:** Uses Samsung `webapis.avplay` on physical TVs with automatic multi-server failover and `hls.js` fallback for emulators.
- **Full Remote Control Support:** Arrow navigation, `OK`, `Return/Back`, `CH+/CH-`, `Play/Pause`, and `Right/Next Server`.
- **Live TV + Preloaded Channels:** Iran Satellite, Iran National, Turkey, Sports, Kids & Cartoons, US, UK, DE, FR, IT, ES, CA (157 channels / 389 servers).
- **Sports Schedule:** Live online ESPN scoreboard schedule + TV broadcaster info.
- **Custom M3U & GitHub Playlists:** Supports direct `.m3u/.m3u8` and automatic GitHub `blob` → `raw` conversion.
- **Bilingual Settings:** Persian (RTL) & English (LTR), Dark & Light matte themes, 25% font presets + custom ±5% scaling, and Iran half-price server priority.

## Build
```bash
node tizen/build-wgt.js
```
Output: `releases/samsung-tizen/TvEasy-Tizen-v0.9.wgt`

## Sideload on Samsung TV
1. Enable **Developer Mode** on your Samsung Smart TV (Apps → press `12345` on remote → enable Developer Mode & enter your PC's IP).
2. Connect using Tizen Studio Device Manager (`sdb connect <TV_IP>`).
3. Install the signed widget via Tizen CLI (`tizen install -n TvEasy-Tizen-v0.9.wgt`) after signing with your Samsung Tizen certificate profile.
   - Note: Samsung TVs require a developer/author certificate signature via Tizen Studio Certificate Manager before installation on retail firmware.
