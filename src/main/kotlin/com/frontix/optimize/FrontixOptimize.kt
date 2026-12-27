package com.frontix.optimize

import com.frontix.optimize.command.FrontixCommands
import com.frontix.optimize.config.ConfigManager
import com.frontix.optimize.core.AnimationOptimizerModule
import com.frontix.optimize.core.BlockEntityCullingModule
import com.frontix.optimize.core.BootOptimizer
import com.frontix.optimize.core.MemoryManager
import com.frontix.optimize.core.OcclusionCuller
import com.frontix.optimize.hud.PerformanceHud
import com.frontix.optimize.input.FrontixKeybinds
import com.frontix.optimize.metrics.FrameMetrics
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object FrontixOptimize : ClientModInitializer {
    const val MOD_ID: String = "frontix_optimize"
    @JvmField
    val LOGGER: Logger = LoggerFactory.getLogger("Frontix Optimize")

    override fun onInitializeClient() {
        ConfigManager.load()
        FrontixKeybinds.register()
        FrontixCommands.register()
        PerformanceHud.register()

        ClientTickEvents.END_CLIENT_TICK.register { client ->
            BootOptimizer.recordBootIfReady(client) { secs ->
                LOGGER.info("Frontix Optimize v0.2.1 reached Main Menu in {}s (FastBoot: {}).", String.format("%.1f", secs), BootOptimizer.fastBootEnabled)
            }
            BlockEntityCullingModule.updateAnchor(client)
            AnimationOptimizerModule.onClientTick(client)
            OcclusionCuller.onClientTick(client)
            FrontixKeybinds.onClientTick(client)
            MemoryManager.onClientTick(client)
            FrameMetrics.onClientTick()
        }

        LOGGER.info("Frontix Optimize v0.2.1 initialized (preset: {}, fastBoot: {}).", ConfigManager.config.preset.name, BootOptimizer.fastBootEnabled)
    }
}