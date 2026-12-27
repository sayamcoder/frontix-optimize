package com.frontix.optimize.core

import com.frontix.optimize.config.FrontixConfig
import net.minecraft.client.Minecraft
import java.lang.management.ManagementFactory
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

/**
 * Early-boot flags read BEFORE Gson/Minecraft bootstrap completes.
 * Zero heavy classloading on startup.
 */
object BootOptimizer {
    @JvmField var fastBootEnabled: Boolean = readEarlyFlag("fastBootEnabled", true)
    @JvmField var fastSplashEnabled: Boolean = readEarlyFlag("fastSplashEnabled", true)

    @Volatile var bootTimeSeconds: Double = -1.0
        private set

    private var bootRecorded: Boolean = false

    private fun readEarlyFlag(key: String, defaultValue: Boolean): Boolean {
        val sys = System.getProperty("frontix.$key")
        if (sys != null) return sys.equals("true", ignoreCase = true)

        return try {
            val path = Path.of("config", "frontix_optimize.json")
            if (!Files.exists(path)) return defaultValue
            val content = Files.readString(path, StandardCharsets.UTF_8)
            val marker = "\"$key\""
            val idx = content.indexOf(marker)
            if (idx < 0) return defaultValue
            val after = content.substring(idx + marker.length)
            val colon = after.indexOf(':')
            if (colon < 0) return defaultValue
            val valPart = after.substring(colon + 1).trimStart()
            when {
                valPart.startsWith("true", ignoreCase = true) -> true
                valPart.startsWith("false", ignoreCase = true) -> false
                else -> defaultValue
            }
        } catch (_: Throwable) {
            defaultValue
        }
    }

    fun refreshCache(cfg: FrontixConfig) {
        fastBootEnabled = cfg.fastBootEnabled
        fastSplashEnabled = cfg.fastSplashEnabled
    }

    fun recordBootIfReady(client: Minecraft, onBootComplete: (Double) -> Unit) {
        if (bootRecorded) return
        if (client.overlay == null && client.screen != null) {
            bootRecorded = true
            bootTimeSeconds = ManagementFactory.getRuntimeMXBean().uptime / 1000.0
            onBootComplete(bootTimeSeconds)
        }
    }

    fun formattedBootTime(): String =
        if (bootTimeSeconds > 0.0) String.format("%.1fs", bootTimeSeconds) else "..."
}