# Porting Frontix Optimize to Minecraft 26.3 & 26.4

| Area | 1.21.11 (Current) | 26.3 / 26.4 (Future) |
|---|---|---|
| Java | Java 21 | Java 25 |
| Loom Plugin | `net.fabricmc.fabric-loom-remap` 1.17.21 | `net.fabricmc.fabric-loom` 1.17+ (26.3) / 1.19+ (26.4) |
| Mappings | `loom.officialMojangMappings()` | None (unobfuscated) |
| Deps | `modImplementation(...)` | `implementation(...)` |
| Keybinds | `KeyBindingHelper` + GLFW | `KeyMappingHelper` + SDL scancodes |
| HUD / Screen | `GuiGraphics`, `drawString` | `GuiGraphicsExtractor`, `extractRenderState` |
| Unfocused check | `GLFW.glfwGetWindowAttrib` | SDL window minimized flag |
