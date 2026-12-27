package com.frontix.optimize.core

import com.frontix.optimize.config.FrontixConfig
import com.frontix.optimize.metrics.FrameMetrics
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ExperienceOrb
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.entity.boss.wither.WitherBoss
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.player.Player

object EntityCullingModule {
    @JvmField var enabled: Boolean = true
    @JvmField var hostileSq: Double = 40.0 * 40.0
    @JvmField var passiveSq: Double = 32.0 * 32.0
    @JvmField var itemSq: Double = 20.0 * 20.0
    @JvmField var miscSq: Double = 28.0 * 28.0

    fun refreshCache(cfg: FrontixConfig) {
        enabled = cfg.entityCullingEnabled
        hostileSq = (cfg.hostileCullDistance * cfg.hostileCullDistance).toDouble()
        passiveSq = (cfg.passiveCullDistance * cfg.passiveCullDistance).toDouble()
        itemSq = (cfg.itemCullDistance * cfg.itemCullDistance).toDouble()
        miscSq = (cfg.miscCullDistance * cfg.miscCullDistance).toDouble()
    }

    @JvmStatic
    fun shouldCull(entity: Entity, camX: Double, camY: Double, camZ: Double): Boolean {
        if (!enabled) return false

        if (entity is Player ||
            entity is WitherBoss ||
            entity is EnderDragon ||
            entity.isCurrentlyGlowing ||
            entity.isVehicle
        ) {
            return false
        }

        val dx = entity.x - camX
        val dy = entity.y - camY
        val dz = entity.z - camZ
        val distSq = dx * dx + dy * dy + dz * dz

        val limitSq = when (entity) {
            is ItemEntity, is ExperienceOrb -> itemSq
            is Enemy -> hostileSq
            is Animal -> passiveSq
            else -> miscSq
        }

        if (distSq > limitSq) {
            FrameMetrics.entitiesCulledWindow++
            return true
        }

        if (OcclusionCuller.isEntityOccluded(entity, camX, camY, camZ)) {
            FrameMetrics.entitiesCulledWindow++
            return true
        }

        return false
    }
}