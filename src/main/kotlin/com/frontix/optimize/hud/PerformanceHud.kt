package com.frontix.optimize.hud

import com.frontix.optimize.FrontixOptimize
import com.frontix.optimize.config.ConfigManager
import com.frontix.optimize.core.MemoryManager
import com.frontix.optimize.metrics.FrameMetrics
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.Identifier

object PerformanceHud {
    private val HUD_ID: Identifier =
        Identifier.fromNamespaceAndPath(FrontixOptimize.MOD_ID, "perf_hud")

    fun register() {
        HudElementRegistry.addLast(HUD_ID) { graphics, deltaTracker ->
            render(graphics, deltaTracker)
        }
    }

    private fun render(graphics: GuiGraphics, @Suppress("UNUSED_PARAMETER") delta: DeltaTracker) {
        val cfg = ConfigManager.config
        if (!cfg.showHud) return

        val client = Minecraft.getInstance()
        if (client.options.hideGui || client.debugOverlay.showDebugScreen()) return

        val font = client.font
        val fps = client.fps
        val memUsed = MemoryManager.usedMemoryMb()
        val memMax = MemoryManager.maxMemoryMb()

        val line1 = "FPS: $fps  |  Frontix: ${cfg.preset.name}"
        graphics.fill(4, 4, 8 + font.width(line1), if (cfg.hudCompact) 16 else 26, 0x70000000)
        graphics.drawString(font, line1, 6, 6, 0xFF55FF55.toInt(), true)

        if (!cfg.hudCompact) {
            val culled = FrameMetrics.totalCulledPerSec()
            val line2 = "RAM: ${memUsed}/${memMax}MB  |  Culled/s: $culled"
            val w = maxOf(font.width(line1), font.width(line2))
            if (w > font.width(line1)) {
                graphics.fill(8 + font.width(line1), 4, 8 + w, 26, 0x70000000)
            }
            graphics.drawString(font, line2, 6, 16, 0xFFE0E0E0.toInt(), true)
        }
    }
}
