package com.frontix.optimize.core

import com.frontix.optimize.config.FrontixConfig
import com.frontix.optimize.metrics.FrameMetrics
import net.minecraft.client.Minecraft
import net.minecraft.world.level.block.entity.BeaconBlockEntity
import net.minecraft.world.level.block.entity.BlockEntity

object BlockEntityCullingModule {
    @JvmField var enabled: Boolean = true
    @JvmField var maxDistSq: Double = 36.0 * 36.0

    @JvmField var camX: Double = 0.0
    @JvmField var camY: Double = 0.0
    @JvmField var camZ: Double = 0.0
    @JvmField var hasAnchor: Boolean = false

    fun refreshCache(cfg: FrontixConfig) {
        enabled = cfg.blockEntityCullingEnabled
        maxDistSq = (cfg.blockEntityCullDistance * cfg.blockEntityCullDistance).toDouble()
    }

    fun updateAnchor(client: Minecraft) {
        val player = client.player
        if (player == null) {
            hasAnchor = false
            return
        }
        camX = player.x
        camY = player.eyeY
        camZ = player.z
        hasAnchor = true
    }

    @JvmStatic
    fun shouldCull(blockEntity: BlockEntity): Boolean {
        if (!enabled || !hasAnchor) return false
        if (blockEntity is BeaconBlockEntity) return false

        val pos = blockEntity.blockPos
        val dx = (pos.x + 0.5) - camX
        val dy = (pos.y + 0.5) - camY
        val dz = (pos.z + 0.5) - camZ

        if ((dx * dx + dy * dy + dz * dz) > maxDistSq) {
            FrameMetrics.blockEntitiesCulledWindow++
            return true
        }

        if (OcclusionCuller.isBlockEntityOccluded(blockEntity)) {
            FrameMetrics.blockEntitiesCulledWindow++
            return true
        }

        return false
    }
}