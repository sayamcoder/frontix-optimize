## v0.2.1+1.21.11 (Initial Modrinth Release)
- **Performance Hotfix:** Replaced synchronous per-frame raycasts with a tick-budgeted FastUtil occlusion cache (max 12 checks/tick, single primitive lookup in `shouldRender`).
- **Entity & Block Entity Culling:** Squared-distance culling + 6-face solid enclosure check for boxed block entities.
- **Fast Inner-Leaf Culling:** Skips hidden interior leaf faces during chunk meshing.
- **Particle Limiter:** Drops distant/throttled particles prior to allocation.
- **Animation Optimizer:** Throttles or freezes `TextureAtlas` animation updates (cached pause/menu check on tick).
- **Fast Boot Suite:** Skips eager DFU optimization, uses no-op narrator fallback, removes splash fade-out delay, and logs real boot time.
- **UI & Commands:** 2-column `F9` settings menu, performance HUD, and `/frontix` command suite.
- **Dynamic Background FPS & Memory Manager:** Reduces unfocused/minimized FPS and safely trims memory on world exit.