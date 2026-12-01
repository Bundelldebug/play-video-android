<div align="center">

<img src="docs/images/icon.png" width="96" alt="Play icon">

# Play

**A Liquid Glass local & stream video player for Android with cinema hero cards, subtitles, and hardware NPU assist**

Java · Android 8.0+ · AGSL Liquid Glass · Exo/Media3 · Hardware Audio & ProScaler

[![Latest release](https://img.shields.io/github/v/release/Bundelldebug/play-video-android?label=latest)](https://github.com/Bundelldebug/play-video-android/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Bundelldebug/play-video-android/total)](https://github.com/Bundelldebug/play-video-android/releases)
[![License](https://img.shields.io/github/license/Bundelldebug/play-video-android)](LICENSE)

[**Download APK**](https://github.com/Bundelldebug/play-video-android/releases/latest) · [All releases](https://github.com/Bundelldebug/play-video-android/releases) · [한국어](README-ko.md)

<table>
<tr>
<td width="33%"><img src="docs/images/phone-home-light.png" alt="Cinema home light"></td>
<td width="33%"><img src="docs/images/phone-home-dark.png" alt="Cinema home dark"></td>
<td width="33%"><img src="docs/images/phone-player.png" alt="Glass video player overlay"></td>
</tr>
<tr>
<td align="center">Cinema Home (Light)</td>
<td align="center">Cinema Home (Dark)</td>
<td align="center">Glass Video Player</td>
</tr>
</table>

</div>

> These captures are rendered from the Robolectric UI test suite (`PlayUiTest`) using sample clips (`인터스텔라 4K UHD`, `제주도 드론 브이로그`). Actual hardware MediaCodec decoding, NPU audio/upscaling, and widget behavior have not been verified on physical devices.

## Contents

[Features](#features) · [Home-screen Widget](#home-screen-widget) · [Install](#install) · [Privacy and network](#privacy-and-network) · [Known limits](#known-limits) · [Build](#build)

## Features

### Cinema Home, Folders & Library

<table>
<tr>
<td width="33%"><img src="docs/images/phone-folders.png" alt="Folder cards grid"></td>
<td width="33%"><img src="docs/images/phone-library.png" alt="Video library view"></td>
<td width="33%"><img src="docs/images/phone-settings.png" alt="Player settings"></td>
</tr>
<tr>
<td align="center">Folders</td>
<td align="center">Library</td>
<td align="center">Settings &amp; Style</td>
</tr>
</table>

- **Liquid Glass Cinema UI**: 16:10 featured hero banner with resume bar, resolution/subtitle badges (`4K`, `CC`), continue-watching carousel, and quick action chips (Open File, Network Stream URL, ProScaler, Subtitles).
- **Floating Gesture Player**: Brightness/volume swipe zones, gesture speed boost, A-B repeat, playback speed (`0.25x`–`4.0x`), lock screen, aspect ratio switching, and crisp outlined/boxed subtitle rendering.
- **On-Device Audio & ProScaler NPU**: Bit-perfect audio assist and video ProScaler chipset detection with encrypted local storage for AI/subtitle keys (`SecureVault` AES-256-GCM).
- **Adaptive Chrome**: Phone floating pill dock, foldable right-hand rail, and tablet split sidebar; switch between A Style (Liquid Glass) and G Style (flat translucent pills).

## Home-screen Widget

<table>
<tr>
<td width="50%"><img src="docs/images/widget-play-light.png" alt="Play Clear Liquid Glass widget light"></td>
<td width="50%"><img src="docs/images/widget-play-dark.png" alt="Play Clear Liquid Glass widget dark"></td>
</tr>
<tr>
<td align="center">Clear Liquid Glass Widget (Light)</td>
<td align="center">Clear Liquid Glass Widget (Dark)</td>
</tr>
</table>

Shows the active/latest video thumbnail, progress scrubber, quick transport actions, and up to two upcoming clips directly on your home screen.

## Install

**Requires:** Android 8.0 (API 26) or newer

1. Download `PlayVideo_Android.apk` from the [latest release](https://github.com/Bundelldebug/play-video-android/releases/latest) (or update via **State**).
2. Allow installing from your browser or file manager when prompted.

> **Self-signed APK.** Play Protect may ask you to confirm installation because the APK is signed with the project's own key. In-app updates verify GitHub Releases HTTPS URLs and match the installed signing certificate SHA-256 before opening the installer.

## Privacy and network

- **Device-first library**: Video index, folders, playlists, playback resume positions, and logs stay on your device.
- **Security hardening**: `usesCleartextTraffic=false`, HTTPS-only `network_security_config`, Android Keystore AES-256-GCM encrypted `SecureVault` for optional user API keys, and ZIP-bomb bounds (`4 MB` / `64` entries) for downloaded subtitles.

## Known limits

- Verified on host Robolectric tests (`OK (8 tests)`); **actual hardware video decoding, NPU acceleration, subtitle search API calls, and home-screen widget placement have not been tested on physical devices**.
- Report bugs in [Issues](https://github.com/Bundelldebug/play-video-android/issues) with your Android version and steps to reproduce.

## Build

Requires JDK 21 and Android SDK Build-Tools 35 (`aapt2`, `d8`, `zipalign`, `apksigner`).

```powershell
powershell -ExecutionPolicy Bypass -File build.ps1
```

Outputs `dist/PlayVideo_Android.apk`.

## License

[MIT License](LICENSE)

An independent open-source project, not affiliated with Samsung Electronics or Apple Inc. All trademarks belong to their respective owners.
