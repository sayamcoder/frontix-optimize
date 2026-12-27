package com.frontix.optimize.core

import com.frontix.optimize.config.FrontixConfig
import net.minecraft.client.Minecraft

object AnimationOptimizerModule {
    @JvmField var freezeAll: Boolean = false
    @JvmField var updateInterval: Int = 3
    @JvmField var shouldPauseCycles: Boolean = false
    private var tickCounter: Int = 0

    fun refreshCache(cfg: FrontixConfig) {
        freezeAll = cfg.freezeAnimations
        updateInterval = cfg.animationUpdateInterval.coerceIn(0, 10)
    }

    fun onClientTick(client: Minecraft) {
        shouldPauseCycles = client.level == null || client.isPaused
    }

    @JvmStatic
    fun shouldSkipCycle(): Boolean {
        if (freezeAll || updateInterval == 0 || shouldPauseCycles) return true
        if (updateInterval <= 1) return false
        tickCounter++
        if (tickCounter >= updateInterval) {
            tickCounter = 0
            return false
        }
        return true
    }
}