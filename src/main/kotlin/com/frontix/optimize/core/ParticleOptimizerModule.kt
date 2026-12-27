package com.frontix.optimize.core

import com.frontix.optimize.config.FrontixConfig
import com.frontix.optimize.metrics.FrameMetrics

object ParticleOptimizerModule {
    @JvmField var enabled: Boolean = true
    @JvmField var maxDistSq: Double = 24.0 * 24.0
    @JvmField var throttlePercent: Int = 75

    private var spawnCounter: Int = 0

    fun refreshCache(cfg: FrontixConfig) {
        enabled = cfg.particleOptimizerEnabled
        maxDistSq = (cfg.particleCullDistance * cfg.particleCullDistance).toDouble()
        throttlePercent = cfg.particleSpawnThrottlePercent.coerceIn(0, 100)
    }

    @JvmStatic
    fun shouldDrop(x: Double, y: Double, z: Double): Boolean {
        if (!enabled || !BlockEntityCullingModule.hasAnchor) return false

        if (throttlePercent <= 0) {
            FrameMetrics.particlesDroppedWindow++
            return true
        }

        val dx = x - BlockEntityCullingModule.camX
        val dy = y - BlockEntityCullingModule.camY
        val dz = z - BlockEntityCullingModule.camZ

        if ((dx * dx + dy * dy + dz * dz) > maxDistSq) {
            FrameMetrics.particlesDroppedWindow++
            return true
        }

        if (throttlePercent < 100) {
            val bucket = (spawnCounter++ and 0x7FFFFFFF) % 100
            if (bucket >= throttlePercent) {
                FrameMetrics.particlesDroppedWindow++
                return true
            }
        }

        return false
    }
}
