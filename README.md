# MineDroid

[![Download MineDroid v1.0.0 APK](https://img.shields.io/badge/Download-MineDroid%20v1.0.0%20APK-00FF89?style=for-the-badge&logo=android&logoColor=000000&labelColor=000000)](https://github.com/earnlnk/MineDroid/releases/latest)

**⬇️ Direct Download:** [Download MineDroid v1.0.0 APK from GitHub Releases](https://github.com/earnlnk/MineDroid/releases/latest)

![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-00FF89?style=flat-square&labelColor=000000)
![Android API 26–35](https://img.shields.io/badge/Android-API%2026%E2%80%9335-00FF89?style=flat-square&labelColor=000000)
![Kotlin / Jetpack Compose](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-00FF89?style=flat-square&labelColor=000000)
[![Build CI](https://img.shields.io/github/actions/workflow/status/earnlnk/MineDroid/push_ci.yml?branch=main&style=flat-square&label=build&labelColor=000000&color=00FF89)](https://github.com/earnlnk/MineDroid/actions/workflows/push_ci.yml)

**MineDroid** is a modern Android launcher for **Minecraft: Java Edition**, redesigned with a **Liquid Glass** AMOLED-black interface and streamlined touch/gamepad controls on top of the **PojavLauncher** and **ZalithLauncher2** core.

> [!IMPORTANT]
> **Unofficial Modification Notice (GPL-3.0 §7):**
> MineDroid is an **independent, unofficial fork** of [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) and [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher). It is **not affiliated with, endorsed by, or supported by** Mojang AB, Microsoft, ZalithLauncher, or PojavLauncher.
> In accordance with GPL-3.0 Section 7, this fork uses a distinct name (`MineDroid`), retains upstream copyright notices, displays an unofficial-fork notice in the app, and does not bundle proprietary upstream legal documents.

---

## ✨ Highlights

- **Liquid Glass AMOLED UI** — iOS-inspired translucent glass surfaces over pure AMOLED black (`#000000`) with a crisp `#00FF89` accent.
- **Adaptive Blur & Performance** — Real hardware `RenderEffect` blur on **Android 12+ (API 31+)** with a smooth fallback on **API 26–30**.
- **Low-End Friendly** — Built-in **glass-simplification toggle** reduces visual overhead for older or budget devices.
- **Refined Navigation & Motion** — Floating glass navigation chrome, spring-driven animations, plus a new vector app icon and splash screen.
- **No Joystick Auto-Walk Lock** — Smooth, predictable movement without accidental forward-lock traps.
- **One-Tap Vulkan/Renderer Auto-Downloader & Safe OpenGL Fallback** — Easily install compatible renderer/driver modules and automatically fall back to OpenGL if Vulkan isn't available.
- **Auto-Update Check on Every Launch** — Checks GitHub Releases on every cold start and offers a one-tap download matching your device's CPU architecture.
- **Crystal-Clear Plain-Language Settings** — Straightforward EN/RU descriptions that explain what each setting does, when to toggle it, and how to fix common issues.

---

## 🎮 Controls Out of the Box

- **Curated Touch Presets** — Ready-to-play layouts included out of the box:
  - `Classic Touch`
  - `Claw PvP`
  - `Minimal Gamepad`
- **`TouchController` Override** — Per-profile mode switch: `Auto` / `ForceOn` / `ForceOff`.
- **Peripheral Support** — Physical **mouse & keyboard** input alongside direct **SDL3 gamepad** support.
- **In-Game Quick Controls Drawer** — Adjust sensitivity and deadzone on the fly without leaving your session.

---

## ⚙️ Core & Renderers

MineDroid preserves the full PojavLauncher launch pipeline — including **Microsoft OAuth** sign-in and **SHA-1 asset verification** — together with a complete set of mobile OpenGL/Vulkan renderers:

| Renderer | Notes |
| --- | --- |
| **MobileGlues + SFPEW** | Modern OpenGL ES translation with SimpleFPEWrapper |
| **ANGLE** | OpenGL ES backend over Vulkan / GLES |
| **Mesa (Freedreno / Panfrost)** | Open-source Adreno & Mali GPU drivers |
| **NG-GL4ES** | Next-generation GL4ES implementation |
| **Kopper Zink** | OpenGL-on-Vulkan via Zink/Kopper |
| **VirGL** | Virtualized OpenGL renderer |
| **GL4ES** | Classic OpenGL-to-GLES compatibility layer |

---

## 🛠️ Building & CI

### Prerequisites

- **JDK 21** (Temurin recommended)
- **Android SDK** (`minSdk 26`, `targetSdk 35`) & **NDK `27.0.12077973`**
- **Rust** toolchain with Android targets (`aarch64-linux-android`, `armv7-linux-androideabi`, `i686-linux-android`, `x86_64-linux-android`)
- **`cargo-ndk` `4.1.2`**

### Local Build

```bash
git clone https://github.com/earnlnk/MineDroid.git
cd MineDroid

# Fast ARM64 debug APK build
./gradlew :MineDroid:assembleDebug -Darch=arm64

# Release build (falls back to debug signing when no keystore is configured)
./gradlew :MineDroid:assembleRelease -Darch=all
```

### Optional Environment Variables / Secrets

**Zero secrets are committed in this repository.** All signing and API keys are optional:

| Variable | Purpose |
| --- | --- |
| `OAUTH_CLIENT_ID` | Microsoft OAuth client ID |
| `CURSEFORGE_API_KEY` | CurseForge mod/modpack API key |
| `KEYSTORE_BASE64` | Base64-encoded release keystore (decoded in CI to `$RUNNER_TEMP/minedroid-release.jks`) |
| `KEYSTORE_PATH` | Path to a local `.jks`/`.keystore` file for release signing |
| `STORE_PASSWORD` | Release keystore password |
| `KEY_ALIAS` | Release key alias |
| `KEY_PASSWORD` | Release key password |

### GitHub Actions

- **Push CI** (`.github/workflows/push_ci.yml`) — Runs on pushes to `main` and builds the `arm64` Debug APK for fast verification.
- **Release CI** (`.github/workflows/release_ci.yml`) — Runs on published GitHub Releases and builds Release APKs + ProGuard mappings across `all`, `arm`, `arm64`, `x86`, and `x86_64`.

---

## 🇷🇺 Кратко о проекте (RU)

[![Скачать MineDroid v1.0.0 APK](https://img.shields.io/badge/%D0%A1%D0%BA%D0%B0%D1%87%D0%B0%D1%82%D1%8C-MineDroid%20v1.0.0%20APK-00FF89?style=for-the-badge&logo=android&logoColor=000000&labelColor=000000)](https://github.com/earnlnk/MineDroid/releases/latest)

**⬇️ Прямая ссылка:** [Скачать MineDroid v1.0.0 APK с GitHub Releases](https://github.com/earnlnk/MineDroid/releases/latest)

**MineDroid** — неофициальный форк [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) и [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher) под лицензией **GPL-3.0**. Проект **не связан** с Mojang AB, Microsoft, ZalithLauncher или PojavLauncher.

- **Дизайн Liquid Glass** — полупрозрачные стеклянные поверхности на чистом AMOLED-чёрном (`#000000`) с акцентом `#00FF89`, аппаратным `RenderEffect`-блюром на Android 12+ (с плавным fallback на API 26–30), переключателем упрощения стекла для слабых устройств, плавающей навигацией и пружинными анимациями.
- **Удобство без лишней головной боли** — без случайной блокировки автоходьбы на джойстике, автозагрузка модулей Vulkan/рендереров в одно нажатие с безопасным откатом на OpenGL, автоматическая проверка обновлений при каждом запуске через GitHub Releases и понятные настройки простым языком.
- **Управление из коробки** — пресеты `Classic Touch`, `Claw PvP`, `Minimal Gamepad`, режим `TouchController` (`Auto` / `ForceOn` / `ForceOff`), поддержка мыши/клавиатуры, геймпадов через `SDL3` и внутриигровая панель быстрой настройки чувствительности и мёртвой зоны.
- **Ядро и рендереры** — сохранено ядро PojavLauncher (Microsoft OAuth, SHA-1 проверка ресурсов) и рендереры: `MobileGlues + SFPEW`, `ANGLE`, `Mesa (Freedreno / Panfrost)`, `NG-GL4ES`, `Kopper Zink`, `VirGL`, `GL4ES`.
- **Сборка** — `./gradlew :MineDroid:assembleDebug -Darch=arm64` (JDK 21, Rust + `cargo-ndk`, NDK `27.0.12077973`). В репозитории нет секретов; `KEYSTORE_BASE64`, `OAUTH_CLIENT_ID` и `CURSEFORGE_API_KEY` опциональны.

---

## 📜 License & Credits

MineDroid is licensed under the **[GNU General Public License v3.0](LICENSE)** (GPL-3.0). See [NOTICE.md](NOTICE.md) for upstream attribution details.

Special thanks to the open-source projects that make MineDroid possible, including:

- [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher) — Launch core & runtime foundation
- [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) — Upstream Compose launcher base
- [MobileGlues](https://github.com/MobileGL-Dev/MobileGlues) & [SimpleFPEWrapper](https://github.com/MobileGL-Dev/SimpleFPEWrapper) (LGPL-2.1 / LGPL-3.0)
- [ANGLE](http://angleproject.org/) (BSD-3-Clause), [Mesa](https://mesa3d.org/) (MIT), [NG-GL4ES](https://github.com/BZLZHH/NG-GL4ES) (MIT)
- [SDL3](https://github.com/libsdl-org/SDL) & [sdl2-compat](https://github.com/libsdl-org/sdl2-compat) (Zlib)
- [TouchController](https://github.com/TouchController/TouchController) (LGPL-3.0)
- [LWJGL 3](https://github.com/LWJGL/lwjgl3) (BSD-3-Clause), [MMKV](https://github.com/Tencent/MMKV) (BSD-3-Clause), [Coil](https://github.com/coil-kt/coil) (Apache-2.0), [Ktor](https://ktor.io) (Apache-2.0), [OkHttp](https://github.com/square/okhttp) (Apache-2.0)
