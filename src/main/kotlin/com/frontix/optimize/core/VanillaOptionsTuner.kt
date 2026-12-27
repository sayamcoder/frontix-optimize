package com.frontix.optimize.core

import com.frontix.optimize.config.OptimizationPreset
import net.minecraft.client.CloudStatus
import net.minecraft.client.Minecraft
import net.minecraft.server.level.ParticleStatus

object VanillaOptionsTuner {
    fun applyForPreset(client: Minecraft, preset: OptimizationPreset) {
        val options = client.options
        when (preset) {
            OptimizationPreset.ULTRA_LOW -> {
                options.cloudStatus().set(CloudStatus.OFF)
                options.particles().set(ParticleStatus.MINIMAL)
                options.entityShadows().set(false)
                options.biomeBlendRadius().set(0)
                options.mipmapLevels().set(0)
                options.entityDistanceScaling().set(0.5)
                options.simulationDistance().set(minOf(options.simulationDistance().get(), 5))
                options.renderDistance().set(minOf(options.renderDistance().get(), 6))
            }

            OptimizationPreset.BALANCED -> {
                options.cloudStatus().set(CloudStatus.FAST)
                options.particles().set(ParticleStatus.DECREASED)
                options.entityShadows().set(false)
                options.biomeBlendRadius().set(1)
                options.mipmapLevels().set(2)
                options.entityDistanceScaling().set(0.75)
                options.simulationDistance().set(minOf(options.simulationDistance().get(), 8))
            }

            OptimizationPreset.QUALITY -> {
                options.cloudStatus().set(CloudStatus.FAST)
                options.particles().set(ParticleStatus.ALL)
                options.entityShadows().set(true)
                options.biomeBlendRadius().set(2)
                options.mipmapLevels().set(4)
                options.entityDistanceScaling().set(1.0)
            }

            OptimizationPreset.OFF -> return
        }
        options.save()
    }
}
