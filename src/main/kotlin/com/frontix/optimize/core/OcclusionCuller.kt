package com.frontix.optimize.core

import com.frontix.optimize.config.FrontixConfig
import it.unimi.dsi.fastutil.ints.IntOpenHashSet
import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.block.entity.BlockEntity
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Ultra-lightweight tick-budgeted occlusion cache (v0.2.1).
 *
 * Hot render path (shouldRender) does ONLY a single primitive FastUtil set lookup (~2ns).
 * All block lookups run on END_CLIENT_TICK with a strict cap of 12 checks per tick.
 */
object OcclusionCuller {
    @JvmField var enabled: Boolean = true
    @JvmField var minDistSq: Double = 8.0 * 8.0

    private const val MAX_CHECKS_PER_TICK: Int = 12
    private const val MAX_BLOCK_ENTITY_QUEUE: Int = 256
    private const val MAX_RAY_DIST_SQ: Double = 48.0 * 48.0

    // Primitive zero-boxing caches read during rendering
    private val hiddenEntities = IntOpenHashSet(128)
    private val hiddenBlockEntities = LongOpenHashSet(256)

    // Queues updated strictly on client thread
    private val pendingBlockEntities = LongOpenHashSet(256)
    private var beCursor = LongArray(0)
    private var beIndex = 0
    private var entityScanCursor = 0

    // Camera movement detector to invalidate stale occlusion instantly
    private var lastCamX = 0.0
    private var lastCamY = 0.0
    private var lastCamZ = 0.0
    private var lastLevel: ClientLevel? = null

    private val probePos = BlockPos.MutableBlockPos()

    fun refreshCache(cfg: FrontixConfig) {
        enabled = cfg.occlusionCullingEnabled
        minDistSq = (cfg.occlusionMinDistance * cfg.occlusionMinDistance).toDouble()
        if (!enabled) clearAll()
    }

    fun clearAll() {
        hiddenEntities.clear()
        hiddenBlockEntities.clear()
        pendingBlockEntities.clear()
        beCursor = LongArray(0)
        beIndex = 0
        entityScanCursor = 0
    }

    /**
     * Called inside render hot path: SINGLE primitive int lookup. Zero raycasts!
     */
    @JvmStatic
    fun isEntityOccluded(entity: Entity, camX: Double, camY: Double, camZ: Double): Boolean {
        if (!enabled || hiddenEntities.isEmpty()) return false
        return hiddenEntities.contains(entity.id)
    }

    /**
     * Called inside render hot path: SINGLE primitive long lookup + lazy queue. Zero raycasts!
     */
    @JvmStatic
    fun isBlockEntityOccluded(blockEntity: BlockEntity): Boolean {
        if (!enabled) return false
        val key = blockEntity.blockPos.asLong()
        if (pendingBlockEntities.size < MAX_BLOCK_ENTITY_QUEUE) {
            pendingBlockEntities.add(key)
        }
        return !hiddenBlockEntities.isEmpty() && hiddenBlockEntities.contains(key)
    }

    /**
     * Strictly budgeted update run ONCE per client tick (NOT per frame).
     */
    fun onClientTick(client: Minecraft) {
        if (!enabled) return
        val level = client.level
        val player = client.player
        if (level == null || player == null) {
            if (lastLevel != null) {
                clearAll()
                lastLevel = null
            }
            return
        }

        if (level !== lastLevel) {
            clearAll()
            lastLevel = level
        }

        val camX = player.x
        val camY = player.eyeY
        val camZ = player.z

        // If player moved > 1.25 blocks, drop stale cache so nothing ever stays hidden around corners
        val mdx = camX - lastCamX
        val mdy = camY - lastCamY
        val mdz = camZ - lastCamZ
        if (mdx * mdx + mdy * mdy + mdz * mdz > 1.56) {
            hiddenEntities.clear()
            hiddenBlockEntities.clear()
            lastCamX = camX
            lastCamY = camY
            lastCamZ = camZ
        }

        var budget = MAX_CHECKS_PER_TICK

        // 1. Check up to 6 entities per tick
        var entityBudget = budget / 2
        val entities = level.entitiesForRendering()
        var idx = 0
        for (entity in entities) {
            if (idx++ < entityScanCursor) continue
            if (entityBudget-- <= 0) break

            val id = entity.id
            if (entity === player) {
                hiddenEntities.remove(id)
                continue
            }

            val dx = entity.x - camX
            val dy = (entity.y + entity.bbHeight * 0.5) - camY
            val dz = entity.z - camZ
            val distSq = dx * dx + dy * dy + dz * dz

            if (distSq < minDistSq || distSq > MAX_RAY_DIST_SQ) {
                hiddenEntities.remove(id)
                continue
            }

            val occluded =
                isRayBlocked(level, camX, camY, camZ, entity.x, entity.y + entity.bbHeight * 0.5, entity.z, distSq) &&
                isRayBlocked(level, camX, camY, camZ, entity.x, entity.y + entity.bbHeight * 0.9, entity.z, distSq)

            if (occluded) hiddenEntities.add(id) else hiddenEntities.remove(id)
            budget--
        }
        entityScanCursor = if (entityBudget >= 0) 0 else idx

        // 2. Check remaining budget on queued Block Entities (6-face box check first, then fast ray)
        if (budget > 0 && pendingBlockEntities.isNotEmpty()) {
            if (beIndex >= beCursor.size) {
                beCursor = pendingBlockEntities.toLongArray()
                pendingBlockEntities.clear()
                beIndex = 0
            }
            while (budget > 0 && beIndex < beCursor.size) {
                val key = beCursor[beIndex++]
                val bx = BlockPos.getX(key)
                val by = BlockPos.getY(key)
                val bz = BlockPos.getZ(key)

                if (isSolid(level, bx + 1, by, bz) &&
                    isSolid(level, bx - 1, by, bz) &&
                    isSolid(level, bx, by + 1, bz) &&
                    isSolid(level, bx, by - 1, bz) &&
                    isSolid(level, bx, by, bz + 1) &&
                    isSolid(level, bx, by, bz - 1)
                ) {
                    hiddenBlockEntities.add(key)
                    budget--
                    continue
                }

                val tx = bx + 0.5
                val ty = by + 0.5
                val tz = bz + 0.5
                val dx = tx - camX
                val dy = ty - camY
                val dz = tz - camZ
                val distSq = dx * dx + dy * dy + dz * dz

                if (distSq < minDistSq || distSq > MAX_RAY_DIST_SQ) {
                    hiddenBlockEntities.remove(key)
                } else if (isRayBlocked(level, camX, camY, camZ, tx, ty, tz, distSq)) {
                    hiddenBlockEntities.add(key)
                } else {
                    hiddenBlockEntities.remove(key)
                }
                budget--
            }
        }
    }

    private fun isSolid(level: ClientLevel, x: Int, y: Int, z: Int): Boolean {
        probePos.set(x, y, z)
        return level.getBlockState(probePos).isSolidRender
    }

    private fun isRayBlocked(
        level: ClientLevel,
        x0: Double, y0: Double, z0: Double,
        x1: Double, y1: Double, z1: Double,
        distSq: Double
    ): Boolean {
        val dist = sqrt(distSq)
        val steps = max(2, (dist * 0.8).toInt()).coerceAtMost(20)
        val inv = 1.0 / steps
        val stepX = (x1 - x0) * inv
        val stepY = (y1 - y0) * inv
        val stepZ = (z1 - z0) * inv

        var lastBx = Int.MIN_VALUE
        var lastBy = Int.MIN_VALUE
        var lastBz = Int.MIN_VALUE
        var rx = x0 + stepX
        var ry = y0 + stepY
        var rz = z0 + stepZ

        for (i in 1 until steps) {
            val bx = floor(rx).toInt()
            val by = floor(ry).toInt()
            val bz = floor(rz).toInt()
            if (bx != lastBx || by != lastBy || bz != lastBz) {
                probePos.set(bx, by, bz)
                if (level.getBlockState(probePos).isSolidRender) {
                    return true
                }
                lastBx = bx
                lastBy = by
                lastBz = bz
            }
            rx += stepX
            ry += stepY
            rz += stepZ
        }
        return false
    }
}