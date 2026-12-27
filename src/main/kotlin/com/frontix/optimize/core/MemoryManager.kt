package com.frontix.optimize.core

import com.frontix.optimize.config.ConfigManager
import net.minecraft.client.Minecraft

object MemoryManager {
    private var wasInWorld: Boolean = false

    fun usedMemoryMb(): Long {
        val rt = Runtime.getRuntime()
        return (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L)
    }

    fun maxMemoryMb(): Long =
        Runtime.getRuntime().maxMemory() / (1024L * 1024L)

    fun memoryUsagePercent(): Int {
        val max = maxMemoryMb()
        if (max <= 0L) return 0
        return ((usedMemoryMb() * 100L) / max).toInt()
    }

    fun onClientTick(client: Minecraft) {
        val inWorld = client.level != null
        if (wasInWorld && !inWorld && ConfigManager.config.trimOnWorldUnload) {
            trimNow()
        }
        wasInWorld = inWorld
    }

    fun trimNow(): Long {
        val before = usedMemoryMb()
        System.gc()
        val after = usedMemoryMb()
        return (before - after).coerceAtLeast(0L)
    }
}
