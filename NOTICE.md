# NOTICE — Third-Party Attributions & GPL-3.0 §7 Compliance

**MineDroid** is an **unofficial, independent open-source modification** of **ZalithLauncher2**.
It is **not affiliated with, endorsed by, or sponsored by** Mojang AB, Microsoft Corporation,
ZalithLauncher, or PojavLauncher.

This software is distributed under the **GNU General Public License v3.0 (GPL-3.0)**.
In accordance with GPL-3.0 Section 7, this document preserves upstream copyright
notices, marks MineDroid as a modified derivative work, and records the major
changes made from upstream sources.

---

## 1. Upstream Project & Copyright Notices

- **ZalithLauncher2** — `Copyright (C) 2025-2026 MovTery and contributors`
  - Original Android Minecraft: Java Edition launcher foundation from which MineDroid is derived.
  - Licensed under GPL-3.0.
- **PojavLauncher** — PojavLauncherTeam and contributors
  - Upstream Minecraft: Java Edition Android runtime architecture and launch heritage.
- **HMCL (Hello Minecraft! Launcher)** — huanghongxun and contributors
  - Reference algorithms and metadata/launcher ecosystem components.
- **Terracotta** — Terracotta contributors
  - Multiplayer networking/P2P integration components.
- **TouchController** — TouchController contributors
  - Touch control protocol/integration support.
- **SDL3** — Simple DirectMedia Layer contributors
  - Cross-platform input, windowing, and audio backend.
- **LWJGL (Lightweight Java Game Library)** — LWJGL contributors
  - Native bindings for OpenGL, OpenAL, and input used by Minecraft: Java Edition.

### Graphics Renderers & Translation Layers

- **MobileGlues** — OpenGL / OpenGL ES translation renderer.
- **SimpleFPEWrapper** — Fixed-function pipeline wrapper renderer.
- **ANGLE** — OpenGL ES translation layer.
- **Mesa / Freedreno / Panfrost** — Open-source GPU driver stack and Vulkan/OpenGL implementations.
- **NG-GL4ES** — OpenGL-to-OpenGL ES translation renderer.
- **Kopper Zink** — OpenGL-on-Vulkan (Zink) renderer via Kopper.
- **VirGL** — Virtual 3D GPU renderer.

For TextMate grammar and theme third-party attributions (MIT License), see
`MineDroid/src/main/assets/textmate/NOTICE.md`.

---

## 2. Summary of Modifications in MineDroid

The following notable modifications have been made in MineDroid relative to
upstream ZalithLauncher2:

1. **Rebranding & Identity**: Renamed project, package/app branding, launcher
   adaptive icon, monochrome themed icon, and splash screen to **MineDroid**,
   explicitly identifying it as an unofficial independent derivative.
2. **Liquid Glass `#00FF89` AMOLED Redesign**: Updated default XML themes and
   launcher visual identity to an AMOLED pure-black (`#000000`) theme with
   emerald-mint (`#00FF89`) and dark-glass (`#001A0E` / `#003B20`) accents.
3. **Removal of Proprietary Legal Docs & Hardcoded Keystores**: Removed
   upstream-specific legal/branding documents and any hardcoded signing
   keystore references not owned by MineDroid.
4. **Control Presets & Quick Tuning**: Added and tuned MineDroid-specific
   control presets and quick-tuning improvements.
