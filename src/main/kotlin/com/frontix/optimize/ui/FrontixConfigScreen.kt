package com.frontix.optimize.ui

import com.frontix.optimize.config.ConfigManager
import com.frontix.optimize.core.BootOptimizer
import com.frontix.optimize.core.MemoryManager
import com.frontix.optimize.core.VanillaOptionsTuner
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

class FrontixConfigScreen(private val parent: Screen?) :
    Screen(Component.translatable("screen.frontix_optimize.title")) {

    private var statusMessage: String = ""

    override fun init() {
        clearWidgets()
        val cfg = ConfigManager.config
        val cx = width / 2
        val colW = 152
        val gap = 8
        val leftX = cx - colW - gap / 2
        val rightX = cx + gap / 2
        val fullW = colW * 2 + gap
        val h = 20
        val step = 23
        var y = 46

        // Preset full-width bar
        addRenderableWidget(
            Button.builder(Component.literal("Preset: §b${cfg.preset.displayName}")) {
                val next = cfg.preset.next()
                ConfigManager.applyPresetAndSave(next)
                rebuildWidgets()
            }.bounds(leftX, y, fullW, h).build()
        )
        y += step + 3

        // Row 1: Entity & Block Entity Culling
        addRenderableWidget(
            Button.builder(toggleLabel("Entities (${cfg.hostileCullDistance}m)", cfg.entityCullingEnabled)) { btn ->
                cfg.entityCullingEnabled = !cfg.entityCullingEnabled
                ConfigManager.save()
                btn.message = toggleLabel("Entities (${cfg.hostileCullDistance}m)", cfg.entityCullingEnabled)
            }.bounds(leftX, y, colW, h).build()
        )
        addRenderableWidget(
            Button.builder(toggleLabel("Block Ent. (${cfg.blockEntityCullDistance}m)", cfg.blockEntityCullingEnabled)) { btn ->
                cfg.blockEntityCullingEnabled = !cfg.blockEntityCullingEnabled
                ConfigManager.save()
                btn.message = toggleLabel("Block Ent. (${cfg.blockEntityCullDistance}m)", cfg.blockEntityCullingEnabled)
            }.bounds(rightX, y, colW, h).build()
        )
        y += step

        // Row 2: Occlusion Culling & Fast Leaves
        addRenderableWidget(
            Button.builder(toggleLabel("Wall Occlusion", cfg.occlusionCullingEnabled)) { btn ->
                cfg.occlusionCullingEnabled = !cfg.occlusionCullingEnabled
                ConfigManager.save()
                btn.message = toggleLabel("Wall Occlusion", cfg.occlusionCullingEnabled)
            }.bounds(leftX, y, colW, h).build()
        )
        addRenderableWidget(
            Button.builder(toggleLabel("Fast Leaves", cfg.fastLeafCulling)) { btn ->
                cfg.fastLeafCulling = !cfg.fastLeafCulling
                ConfigManager.save()
                btn.message = toggleLabel("Fast Leaves", cfg.fastLeafCulling)
                statusMessage = "Press F3+A to reload chunks for leaf culling"
            }.bounds(rightX, y, colW, h).build()
        )
        y += step

        // Row 3: Particles & Animations
        addRenderableWidget(
            Button.builder(toggleLabel("Particles (${cfg.particleSpawnThrottlePercent}%)", cfg.particleOptimizerEnabled)) { btn ->
                cfg.particleOptimizerEnabled = !cfg.particleOptimizerEnabled
                ConfigManager.save()
                btn.message = toggleLabel("Particles (${cfg.particleSpawnThrottlePercent}%)", cfg.particleOptimizerEnabled)
            }.bounds(leftX, y, colW, h).build()
        )
        addRenderableWidget(
            Button.builder(animLabel(cfg.freezeAnimations, cfg.animationUpdateInterval)) { btn ->
                when {
                    cfg.freezeAnimations -> {
                        cfg.freezeAnimations = false
                        cfg.animationUpdateInterval = 3
                    }
                    cfg.animationUpdateInterval > 1 -> {
                        cfg.animationUpdateInterval = 1
                    }
                    else -> {
                        cfg.freezeAnimations = true
                        cfg.animationUpdateInterval = 0
                    }
                }
                ConfigManager.save()
                btn.message = animLabel(cfg.freezeAnimations, cfg.animationUpdateInterval)
            }.bounds(rightX, y, colW, h).build()
        )
        y += step

        // Row 4: Dynamic FPS & Performance HUD
        addRenderableWidget(
            Button.builder(toggleLabel("Dynamic Bg FPS", cfg.dynamicFpsEnabled)) { btn ->
                cfg.dynamicFpsEnabled = !cfg.dynamicFpsEnabled
                ConfigManager.save()
                btn.message = toggleLabel("Dynamic Bg FPS", cfg.dynamicFpsEnabled)
            }.bounds(leftX, y, colW, h).build()
        )
        addRenderableWidget(
            Button.builder(toggleLabel("Perf HUD", cfg.showHud)) { btn ->
                cfg.showHud = !cfg.showHud
                ConfigManager.save()
                btn.message = toggleLabel("Perf HUD", cfg.showHud)
            }.bounds(rightX, y, colW, h).build()
        )
        y += step

        // Row 5: Fast Boot & Instant Splash
        addRenderableWidget(
            Button.builder(toggleLabel("Fast Boot*", cfg.fastBootEnabled)) { btn ->
                cfg.fastBootEnabled = !cfg.fastBootEnabled
                ConfigManager.save()
                btn.message = toggleLabel("Fast Boot*", cfg.fastBootEnabled)
                statusMessage = "*Fast Boot takes effect on next launch"
            }.bounds(leftX, y, colW, h).build()
        )
        addRenderableWidget(
            Button.builder(toggleLabel("Instant Splash", cfg.fastSplashEnabled)) { btn ->
                cfg.fastSplashEnabled = !cfg.fastSplashEnabled
                ConfigManager.save()
                btn.message = toggleLabel("Instant Splash", cfg.fastSplashEnabled)
            }.bounds(rightX, y, colW, h).build()
        )
        y += step + 4

        // Row 6: Actions
        addRenderableWidget(
            Button.builder(Component.literal("Apply Video Tweaks")) {
                VanillaOptionsTuner.applyForPreset(minecraft, cfg.preset)
                statusMessage = "Applied vanilla tweaks for ${cfg.preset.displayName}"
            }.bounds(leftX, y, colW, h).build()
        )
        addRenderableWidget(
            Button.builder(Component.literal("Trim Memory Now")) {
                val freed = MemoryManager.trimNow()
                statusMessage = "Memory trimmed (~${freed} MB freed)"
            }.bounds(rightX, y, colW, h).build()
        )

        // Done
        addRenderableWidget(
            Button.builder(Component.literal("Done")) {
                onClose()
            }.bounds(cx - 100, height - 26, 200, h).build()
        )
    }

    private fun toggleLabel(name: String, state: Boolean): Component =
        Component.literal("$name: ${if (state) "§aON" else "§cOFF"}")

    private fun animLabel(frozen: Boolean, interval: Int): Component =
        when {
            frozen || interval == 0 -> Component.literal("Anims: §cFROZEN")
            interval == 1 -> Component.literal("Anims: §aFULL")
            else -> Component.literal("Anims: §e1/${interval}x")
        }

    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(graphics, mouseX, mouseY, partialTick)
        graphics.drawCenteredString(font, Component.literal("§lFrontix Optimize v0.2.1"), width / 2, 14, 0xFFFFFFFF.toInt())
        graphics.drawCenteredString(
            font,
            Component.literal("FPS: §a${minecraft.fps}§7  |  RAM: ${MemoryManager.usedMemoryMb()}/${MemoryManager.maxMemoryMb()} MB  |  Boot: §b${BootOptimizer.formattedBootTime()}"),
            width / 2,
            28,
            0xFFAAAAAA.toInt()
        )
        if (statusMessage.isNotEmpty()) {
            graphics.drawCenteredString(
                font,
                Component.literal("§e$statusMessage"),
                width / 2,
                height - 42,
                0xFFFFFF55.toInt()
            )
        }
    }

    override fun onClose() {
        minecraft.setScreen(parent)
    }
}