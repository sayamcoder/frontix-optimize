# Frontix Optimize

A lightweight, client-side Minecraft optimization mod built with **Kotlin** for **Fabric 1.21.11**, focused on smoother frame times, lower draw-call overhead, and faster startup on low-end PCs.

## Features
- **Entity Distance Culling** — Skips rendering distant mobs, animals, and dropped items (players, bosses, glowing entities, and vehicles are always kept visible).
- **Block Entity Distance Culling** — Reduces draw calls from distant chests, signs, banners, and campfires (beacon beams are always preserved).
- **Tick-Budgeted Wall Occlusion Culling** — Zero-allocation visibility cache updated with a strict per-tick budget (12 checks/tick, single primitive lookup per render call) to skip entities and enclosed block entities behind solid blocks.
- **Fast Inner-Leaf Culling** — Hides interior faces between adjacent leaf blocks during chunk meshing to lower GPU overdraw in forests and jungles.
- **Smart Particle Limiter** — Rejects distant or throttled particles *before* object allocation to reduce CPU and garbage-collection overhead.
- **Animated Texture Freezer / Throttler** — Reduces or pauses `TextureAtlas` animation uploads (helpful on older GPUs and in menus/paused states).
- **Dynamic Background FPS** — Lowers framerate limits when unfocused or minimized to reduce CPU/GPU usage.
- **Fast Boot Suite** — Skips eager DataFixer optimization and slow narrator initialization on launch, and removes the splash screen fade-out delay (with built-in startup timer).
- **Vanilla Video Tweaks & Safe Memory Cleanup** — One-click preset video tweaks and world-exit memory trimming.
- **In-Game Menu (`F9`), Overlay HUD & `/frontix` Commands** — Includes `ULTRA_LOW`, `BALANCED`, `QUALITY`, and `OFF` presets.

## Requirements
- **Minecraft:** `1.21.11`
- **Loader:** **Fabric**
- **Required Dependencies:**
  - **Fabric API**
  - **Fabric Language Kotlin**

## Controls & Commands
- **`F9`** — Open the Frontix Optimize settings menu
- `/frontix status` — Show preset, FPS, boot time, RAM, and culls/sec
- `/frontix preset <ultra_low|balanced|quality|off>` — Switch preset and apply video tweaks
- `/frontix hud` — Toggle the lightweight performance HUD
- `/frontix occlusion` — Toggle behind-walls occlusion culling
- `/frontix leaves` — Toggle fast inner-leaf culling (press `F3+A` to refresh chunks)
- `/frontix animations` — Toggle frozen block/item animations
- `/frontix trim` — Manually trim unused JVM memory
- `/frontix reload` — Reload `config/frontix_optimize.json`

## Notes
- **Client-side only** — safe for singleplayer and multiplayer (does not modify gameplay mechanics or grant unfair X-ray advantages).
- **Fast Boot** skips eager legacy world-upgrade schema compilation (`DataFixers.optimize`). Disable **Fast Boot** in `F9` if you are converting an old pre-1.21 world.
- **26.3 / 26.4 support** is planned after the 1.21.11 line stabilizes.

## License
MIT License — see `LICENSE`.