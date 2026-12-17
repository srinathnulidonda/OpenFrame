---
name: Device / playback report
about: Report device-specific playback, codec, display or permission behavior
title: '[DEVICE] '
labels: ['device-report']
assignees: ''
---

<!-- Playback support varies by chipset, ROM and Android version. Reports like this help map what works where. -->

## 📱 Device
| | |
|---|---|
| **Model** | e.g. Pixel 8 Pro, Xiaomi 14 |
| **SoC / chipset** | e.g. Tensor G3, Snapdragon 8 Gen 3 |
| **Android version** | e.g. 15 (API 35) |
| **ROM / build** | Stock / LineageOS / other |
| **OpenFrame version** | e.g. 0.1.0 |

## 🎞️ Playback matrix
<!-- Fill in what you tested. Use ✅ works · ⚠️ partial · ❌ fails · — not tested -->

| Container | Codec | Resolution / HDR | Result | Notes |
|---|---|---|---|---|
| MP4 | H.264 | 1080p | | |
| MP4 | HEVC (H.265) | 4K | | |
| MKV | H.264 | 1080p | | |
| MKV | HEVC 10-bit | 4K | | |
| WebM | VP9 | 1080p | | |
| MP4 / MKV | AV1 | 1080p | | |
| Any | HDR10 / HLG / Dolby Vision | 4K | | |

## 🔊 Audio
| Audio codec | Result | Notes |
|---|---|---|
| AAC | | |
| AC-3 / E-AC-3 | | |
| DTS | | |
| FLAC | | |
| Opus | | |

Output used: Speaker / Wired / Bluetooth / USB / HDMI

## 🖥️ Display & UI
- **Thumbnails load correctly:** Yes / No
- **Orientation toggle (portrait ↔ landscape):** Works / Broken
- **Controls auto-hide and double-tap seek (±10 s):** Works / Broken
- **Frame Glass navigation bar renders correctly:** Yes / No
- **System animation scale:** Default / Off (reduced effects)

## 🔐 Media permission
- **Access granted:** Full / Selected only (Android 14+) / Denied
- **Library lists the expected videos:** Yes / No

## 📋 Logs
<details>
<summary>logcat output</summary>

```
adb logcat --pid=$(adb shell pidof -s com.sn.openframe) -d
```
Paste output here.
</details>

## 📝 Additional notes
<!-- Workarounds, quirks, anything surprising. -->