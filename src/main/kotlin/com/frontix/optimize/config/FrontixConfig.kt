package com.frontix.optimize.config

data class FrontixConfig(
    var configVersion: Int = CURRENT_VERSION,
    var preset: OptimizationPreset = OptimizationPreset.BALANCED,

    // Entity Distance Culling
    var entityCullingEnabled: Boolean = true,
    var hostileCullDistance: Int = 40,
    var passiveCullDistance: Int = 32,
    var itemCullDistance: Int = 20,
    var miscCullDistance: Int = 28,

    // Behind-Walls Occlusion Culling (v0.2.0)
    var occlusionCullingEnabled: Boolean = true,
    var occlusionMinDistance: Int = 8,

    // Block Entity Distance Culling
    var blockEntityCullingEnabled: Boolean = true,
    var blockEntityCullDistance: Int = 36,

    // Smart Particle Limiter
    var particleOptimizerEnabled: Boolean = true,
    var particleCullDistance: Int = 24,
    var particleSpawnThrottlePercent: Int = 75,

    // Animated Texture Freezer / Throttler (v0.2.0)
    // 0 = normal, 1 = freeze all, 2+ = update every Nth frame
    var freezeAnimations: Boolean = false,
    var animationUpdateInterval: Int = 3,

    // Fast Inner-Leaf Culling (v0.2.0 - requires chunk reload / F3+A to toggle visually)
    var fastLeafCulling: Boolean = true,

    // Fast Boot Suite (v0.2.0 - applies on next launch)
    var fastBootEnabled: Boolean = true,
    var fastSplashEnabled: Boolean = true,

    // Dynamic Background FPS
    var dynamicFpsEnabled: Boolean = true,
    var unfocusedFpsLimit: Int = 15,
    var minimizedFpsLimit: Int = 1,

    // Safe Memory Cleanup
    var trimOnWorldUnload: Boolean = true,

    // Lightweight Overlay HUD
    var showHud: Boolean = false,
    var hudCompact: Boolean = false
) {
    fun applyPreset(target: OptimizationPreset) {
        configVersion = CURRENT_VERSION
        preset = target
        when (target) {
            OptimizationPreset.ULTRA_LOW -> {
                entityCullingEnabled = true
                hostileCullDistance = 28
                passiveCullDistance = 20
                itemCullDistance = 14
                miscCullDistance = 18

                occlusionCullingEnabled = true
                occlusionMinDistance = 6

                blockEntityCullingEnabled = true
                blockEntityCullDistance = 24

                particleOptimizerEnabled = true
                particleCullDistance = 14
                particleSpawnThrottlePercent = 35

                freezeAnimations = true
                animationUpdateInterval = 0
                fastLeafCulling = true
                fastBootEnabled = true
                fastSplashEnabled = true

                dynamicFpsEnabled = true
                unfocusedFpsLimit = 10
                minimizedFpsLimit = 1
                trimOnWorldUnload = true
            }

            OptimizationPreset.BALANCED -> {
                entityCullingEnabled = true
                hostileCullDistance = 40
                passiveCullDistance = 32
                itemCullDistance = 20
                miscCullDistance = 28

                occlusionCullingEnabled = true
                occlusionMinDistance = 8

                blockEntityCullingEnabled = true
                blockEntityCullDistance = 36

                particleOptimizerEnabled = true
                particleCullDistance = 24
                particleSpawnThrottlePercent = 75

                freezeAnimations = false
                animationUpdateInterval = 3
                fastLeafCulling = true
                fastBootEnabled = true
                fastSplashEnabled = true

                dynamicFpsEnabled = true
                unfocusedFpsLimit = 15
                minimizedFpsLimit = 1
                trimOnWorldUnload = true
            }

            OptimizationPreset.QUALITY -> {
                entityCullingEnabled = true
                hostileCullDistance = 64
                passiveCullDistance = 52
                itemCullDistance = 32
                miscCullDistance = 44

                occlusionCullingEnabled = true
                occlusionMinDistance = 12

                blockEntityCullingEnabled = true
                blockEntityCullDistance = 56

                particleOptimizerEnabled = true
                particleCullDistance = 40
                particleSpawnThrottlePercent = 100

                freezeAnimations = false
                animationUpdateInterval = 1
                fastLeafCulling = false
                fastBootEnabled = true
                fastSplashEnabled = true

                dynamicFpsEnabled = true
                unfocusedFpsLimit = 20
                minimizedFpsLimit = 5
                trimOnWorldUnload = false
            }

            OptimizationPreset.OFF -> {
                entityCullingEnabled = false
                occlusionCullingEnabled = false
                blockEntityCullingEnabled = false
                particleOptimizerEnabled = false
                freezeAnimations = false
                animationUpdateInterval = 1
                fastLeafCulling = false
                fastBootEnabled = false
                fastSplashEnabled = false
                dynamicFpsEnabled = false
                trimOnWorldUnload = false
            }
        }
    }

    fun clampValues() {
        hostileCullDistance = hostileCullDistance.coerceIn(12, 128)
        passiveCullDistance = passiveCullDistance.coerceIn(10, 128)
        itemCullDistance = itemCullDistance.coerceIn(8, 96)
        miscCullDistance = miscCullDistance.coerceIn(8, 128)
        occlusionMinDistance = occlusionMinDistance.coerceIn(4, 32)
        blockEntityCullDistance = blockEntityCullDistance.coerceIn(12, 128)
        particleCullDistance = particleCullDistance.coerceIn(8, 96)
        particleSpawnThrottlePercent = particleSpawnThrottlePercent.coerceIn(0, 100)
        animationUpdateInterval = animationUpdateInterval.coerceIn(0, 10)
        unfocusedFpsLimit = unfocusedFpsLimit.coerceIn(1, 60)
        minimizedFpsLimit = minimizedFpsLimit.coerceIn(1, 30)
    }

    companion object {
        const val CURRENT_VERSION: Int = 2
    }
}