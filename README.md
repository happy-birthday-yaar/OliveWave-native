<div align="center">

<img src="assets/olivewave_banner.svg" alt="OliveWave Banner" width="100%" style="border-radius: 16px;" />

<h1>OliveWave</h1>

**Simple Android YouTube Music client with Material UI, Liquid Glass, Bit-Perfect playback, Automix, Lossless addons & advanced audiophile features.**

<br/>

<p align="center">
  <a href="https://t.me/clashprojects" target="_blank"><img src="docs/badges/btn_telegram_support.svg" alt="Telegram Support" height="42" /></a>
  <a href="https://t.me/MaterialYouApp" target="_blank"><img src="docs/badges/btn_telegram_channel.svg" alt="Telegram Channel" height="42" /></a>
  <a href="https://discord.gg/DmyM2p2fMe" target="_blank"><img src="docs/badges/btn_discord.svg" alt="Discord Community" height="42" /></a>
</p>

<p align="center">
  <a href="https://fmhy.net/mobile#youtube-music" target="_blank" rel="noopener noreferrer">
    <img src="https://cdn.jsdelivr.net/gh/JMcrafter26/badges@main/src/assets/available/fmhy/cozy.svg" alt="OliveWave | FMHY" height="55" />
  </a>
</p>
</div>

---

## Sponsors

<table align="center">
  <tr>
    <td align="center" width="300">
      <a href="https://app.greptile.com/signup?ref=MTY0NjAxOjkxMmI2MWJhLTU4NTEtNDJjNS04NTcxLTRjNDQ2ZTk1ZGYwYQ==">
        <img src="docs/badges/btn_greptile.svg" height="32" alt="Code Reviews By Greptile" />
      </a>
      <br />
      <sub>Code Review</sub>
    </td>
    <td align="center" width="300">
      <a href="https://crowdin.com/project/lastwave-native">
        <img src="https://img.shields.io/badge/Crowdin-Localization-2E3340?style=for-the-badge&logo=crowdin&logoColor=white" height="32" alt="Crowdin" />
      </a>
      <br />
      <sub>Community Localization</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="300">
      <a href="https://www.blacksmith.sh/">
        <img src="docs/badges/btn_blacksmith.svg" height="32" alt="CI Powered By Blacksmith" />
      </a>
      <br />
      <sub>CI Runners &amp; Caching</sub>
    </td>
    <td align="center" width="300">
      <a href="https://sentry.io/">
        <img src="docs/badges/btn_sentry.svg" height="32" alt="Error Monitoring By Sentry" />
      </a>
      <br />
      <sub>Error Monitoring</sub>
    </td>
  </tr>
</table>

---

## Overview

OliveWave is a fast, native YouTube Music client for Android that looks great and sounds even better. Built with Material 3 Expressive and Liquid Glass UI, it gives you a clean, fluid design that adapts to your music.

For audio lovers, OliveWave packs Bit-Perfect USB DAC output, Lossless FLAC addon support, AutoEQ headphone presets with parametric EQ, smooth Automix transitions, Spotify Canvas & integration, and real-time synced lyrics, all in a lightweight app.

---


## Features

<table>
  <tr>
    <td width="50%" valign="top">

#### Playback
- Stream any track or video from YouTube Music
- Background playback with lockscreen & Android Auto controls
- High-res audio downloads with embedded tags & `.lrc` lyrics
- Download & cache for offline listening
- Skip silence & sleep timer

</td>
    <td width="50%" valign="top">

#### Audio
- Bit-Perfect USB DAC output (direct hardware bypass)
- Lossless FLAC addon support (up to 24-bit Hi-Res)
- 15-band Parametric Equalizer & AutoEQ headphone presets
- Smart Automix transitions & smooth crossfade
- Audio normalization (ReplayGain / LUFS)
- Real-time tempo & pitch control

</td>
  </tr>
  <tr>
    <td width="50%" valign="top">

#### Lyrics & Discovery
- Live millisecond-synchronized lyrics (LRCLIB)
- Lyrics romanization for non-Latin scripts (Japanese, Korean, etc.)
- Multi-language lyrics translation
- Spotify Canvas & animated video backgrounds (Apple Music & Tidal)
- Personalized quick picks, mood radios & genre discovery
- Search songs, albums, artists, videos, and playlists

</td>
    <td width="50%" valign="top">

#### Library & Account
- Full library management & offline cached library
- Spotify Integration (Account login, Liked Songs sync & deep links)
- Import public playlists from Spotify & Apple Music
- YouTube Music account login & bidirectional sync
- Local & cloud playlists with custom reordering
- Custom audio tag editing & cover art selection

</td>
  </tr>
  <tr>
    <td width="50%" valign="top">

#### Social
- Listen together with friends in real-time
- Built-in Last.fm scrobbler with background tracking
- Safe Discord Rich Presence with live album art
- Export and share lyrics as aesthetic quote cards

</td>
    <td width="50%" valign="top">

#### Interface
- Material 3 Expressive & Liquid Glass UI
- Real-time backdrop refraction shaders
- Dynamic Monet theming + 19 preset color palettes
- Light, Dark, Pure Black (AMOLED), and Dynamic modes
- Interactive home screen widgets & fluid tactile haptics

</td>
  </tr>
</table>

---



## Getting Started

### Installation

| Channel | Source | Compatibility |
|:---|:---|:---|
| **Stable Release** | [GitHub Releases](https://github.com/happy-birthday-yaar/OliveWave-native/releases) | Recommended for all users • Android 7.0+ (API 24+) |
| **Nightly Builds** | [GitHub Actions](https://github.com/happy-birthday-yaar/OliveWave-native/actions) | Latest automated builds with bleeding-edge features |
| **Desktop App** | [OliveWave-Desktop](https://github.com/happy-birthday-yaar/OliveWave-native-Desktop) | Official desktop client for Windows, macOS & Linux |

### Quick Setup

1. Install the APK on your Android device.
2. *(Optional)* Navigate to **Settings → Audio** to configure:
   - **Bit-Perfect Output:** Enable exclusive USB DAC mode for bit-perfect audio.
   - **AutoEQ Presets:** Search for your headphones/IEMs to apply calibrated parametric EQ curves.
   - **Lossless Addons:** Enable the modular addon service for 24-bit Hi-Res FLAC playback.
3. Start streaming music, listening to customized radios, and enjoying synced lyrics!

---

## Building from Source

### Prerequisites
- **JDK:** OpenJDK 17 or higher
- **Android SDK:** API Level 34+ with CMake & Android NDK installed (for native audio C++ engine & USB driver)

### Build Instructions

```bash
# Clone the repository
git clone https://github.com/happy-birthday-yaar/OliveWave-native.git
cd OliveWave-native

# Build the release APK
./gradlew assembleRelease

# The generated APK will be at:
# app/build/outputs/apk/release/app-release-unsigned.apk
```

> [!TIP]
> For local development and debugging, run `./gradlew assembleDebug` or install directly to a connected device via `./gradlew installDebug`.

---

## Support the Project

If OliveWave has been useful to you, consider supporting its development.

<div align="left">
  <table style="margin: 0 auto; border-collapse: collapse; border: none;">
    <tr>
      <td align="center" style="padding: 15px; border: none;">
        <a href="https://buymeacoffee.com/ajisth" target="_blank" style="text-decoration:none;"><img src="docs/badges/bmac.png" alt="Buy Me A Coffee" width="140" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/></a>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <a href="https://buymeachai.ezee.li/ajisth69" target="_blank" style="text-decoration:none;"><img src="docs/badges/upi.png" alt="UPI (Buy Me A Chai)" width="140" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/></a>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <a href="https://github.com/sponsors/ajisth69" target="_blank" style="text-decoration:none;"><img src="docs/badges/github_sponsors.svg" alt="GitHub Sponsors" width="140" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/></a>
      </td>
    </tr>
  </table>
</div>



---


## Acknowledgements

OliveWave is made possible thanks to these open-source projects:

- **[Metrolist](https://github.com/MetrolistGroup/Metrolist)** — InnerTubeX & stream resolving
- **[SimpMusic](https://github.com/maxrave-dev/SimpMusic)** — Canvas extraction & Liquid Glass inspiration
- **[InnerTune](https://github.com/z-huang/InnerTune)** — InnerTube extraction architecture
- **[Decent USB Audio Driver](https://github.com/silva96/decent-usb-audio-driver)** — Bit-perfect direct USB DAC audio engine
- **[AutoEQ](https://github.com/jaakkopasanen/AutoEq)** — Headphone & IEM frequency-response calibration targets
- **[NewPipe](https://github.com/TeamNewPipe/NewPipeExtractor)** — Stream extraction & media URL resolving
- **[SponsorBlock](https://sponsor.ajay.app/)** — Video segment detection for music video intro skit synchronization
- **[LRCLIB](https://lrclib.net/)** — Real-time millisecond-synchronized lyrics database

[Here are many more who helped us a lot, thankuuuuuuuuu >3333](docs/credits.md)

---

## Contributors

OliveWave wouldn't be possible without our incredible community of contributors. Thank you for making it better every day!

<p align="center">
  <a href="https://github.com/happy-birthday-yaar/OliveWave-native/graphs/contributors">
    <img src="https://contrib.rocks/image?repo=happy-birthday-yaar/OliveWave-native" alt="Contributors" />
  </a>
</p>

---

<h2 align="center">Translations</h2>

<p align="center">
  <a href="https://crowdin.com/project/lastwave-native">
    <img src="https://lastwave-crowdin-badges.clashgram.workers.dev/badge.svg" alt="Translated" />
  </a>
</p>

<p align="center">
  We use <a href="https://crowdin.com/project/lastwave-native">Crowdin</a> to translate OliveWave. <a href="https://crowdin.com/project/lastwave-native">Contribute a translation</a>.
</p>

<p align="center">
  <a href="https://crowdin.com/project/lastwave-native">
    <img src="https://lastwave-crowdin-badges.clashgram.workers.dev/chart.svg" alt="Translation Progress" />
  </a>
</p>

---


## Disclaimer

OliveWave is an open-source, non-commercial application developed strictly for educational and research purposes.

- **No Affiliation:** This project is not affiliated with, funded, authorized, endorsed by, or in any way associated with Google LLC, YouTube, YouTube Music, Spotify, Apple Inc., Last.fm, or any of their subsidiaries.
- **Content Delivery:** OliveWave does not host, store on private servers, or distribute copyrighted media. All playback streams and metadata are resolved directly from public endpoints.
- **Trademarks:** All product names, logos, trademarks, and registered trademarks belong to their respective owners.

<!-- [![GitGem](https://gitgem.org/api/badge/github/happy-birthday-yaar/OliveWave-native.svg)](https://gitgem.org/github/happy-birthday-yaar/OliveWave-native) -->
<a href="https://gitgem.org/github/happy-birthday-yaar/OliveWave-native"><img src="https://gitgem.org/api/badge/github/happy-birthday-yaar/OliveWave-native.svg" width="0" height="0" alt="" /></a>
