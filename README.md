# Clino-converter

Clino-converter is a lightweight Android app for measuring tree height using the two-angle clinometer method. Enter the horizontal distance to a tree and two sighting angles, and the app calculates its height — no climbing, no direct measurement required. It works fully offline and needs no login.

## Table of Contents

- [Screenshots](#screenshots)
- [Features](#features)
- [Formula](#formula)
- [Installation](#installation)
- [Tech Stack](#tech-stack)
- [Building from Source](#building-from-source)
- [Localization](#localization)
- [License](#license)

## Screenshots

| Phone | Tablet |
|---|---|
| <img src="docs/screenshots/phone.png" alt="Phone screen with inputs above the calculated tree height" width="240"> | <img src="docs/screenshots/tablet.png" alt="Tablet screen with inputs on the left and the calculated tree height on the right" width="560"> |

## Features

| Feature | Description |
|---|---|
| **Tree height calculation** | Computes tree height from distance and two sighting angles with the tree base below or above eye level. |
| **Visual formula guide** | An in-app popup with an illustrated diagram, the formula breakdown, step-by-step instructions, and accuracy tips. |
| **Offline, no login** | No account, and no internet permission. The GitHub link in the About dialog opens in your browser. |
| **Input checks** | Out-of-range values are explained next to the field. Decimals can be typed with a comma or a dot. |
| **Bilingual support** | Indonesian and English, switchable from the intro, the globe icon, or the About dialog. The selection persists automatically. |
| **Consistent, lightweight UI** | Light theme locked regardless of system dark mode, no animations, and optimized for multitasking on low-RAM devices. |
| **Phone and tablet layouts** | One APK for both: a single column on phones, inputs and result side by side on wide tablets. |

## Formula

```
Base below eye level:  Height = Distance × (tan(Top Angle) + tan(Base Angle))
Base above eye level:  Height = Distance × (tan(Top Angle) − tan(Base Angle))
```

Distance is horizontal, and both angles are entered as positive numbers. Below eye level is the default, since that is the usual case on flat ground. For example, at 10 m with a top angle of 45° and a base angle of 9°, the height is 11.58 m with the base below eye level and 8.42 m with it above. The formula is meant for trees at least 2 meters tall; measurement tips are in the app under **"How the formula works"**.

> **Measured with v1.0.0?** That version always subtracted, so heights came out too low whenever the tree base was below eye level. Recalculate those measurements.

## Installation

### Download the APK

Download the latest APK from the [Releases](../../releases) page and install it directly on your device.

> **Upgrading from v1.0.0 (Udiners):** uninstall the old version first, then install this one. No calculation data is lost; only the language choice resets.

### Build from source

See [Building from Source](#building-from-source) below.

## Tech Stack

- **Language:** Kotlin
- **UI:** Android View Binding, Material Components 3
- **Minimum SDK:** 26 (Android 8.0)
- **Target/Compile SDK:** 34

## Building from Source

```bash
git clone https://github.com/mardiansyahgunting1314/clino-converter.git
cd clino-converter
./gradlew assembleDebug
```

The generated APK will be located at `app/build/outputs/apk/debug/app-debug.apk`.

## Localization

The app ships with full Indonesian and English translations. The app starts in Indonesian on Indonesian-language phones and in English on all others. The language can be changed at any time from within the app.

## License

Created and owned by [Mardiansyah Gunting](https://github.com/mardiansyahgunting1314). Open source under the [MIT License](LICENSE).
