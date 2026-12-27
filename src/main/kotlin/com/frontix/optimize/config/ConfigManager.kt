package com.frontix.optimize.config

import com.frontix.optimize.FrontixOptimize
import com.frontix.optimize.core.AnimationOptimizerModule
import com.frontix.optimize.core.BlockEntityCullingModule
import com.frontix.optimize.core.BootOptimizer
import com.frontix.optimize.core.EntityCullingModule
import com.frontix.optimize.core.LeafCullingModule
import com.frontix.optimize.core.OcclusionCuller
import com.frontix.optimize.core.ParticleOptimizerModule
import com.google.gson.GsonBuilder
import net.fabricmc.loader.api.FabricLoader
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

object ConfigManager {
    private val gson = GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()
    private val configPath: Path =
        FabricLoader.getInstance().configDir.resolve("frontix_optimize.json")

    @JvmStatic
    var config: FrontixConfig = FrontixConfig()
        private set

    fun load() {
        var needsSave = false
        try {
            if (Files.exists(configPath)) {
                Files.newBufferedReader(configPath, StandardCharsets.UTF_8).use { reader ->
                    val parsed = gson.fromJson(reader, FrontixConfig::class.java)
                    if (parsed != null) {
                        if (parsed.configVersion < FrontixConfig.CURRENT_VERSION) {
                            val keepPreset = parsed.preset
                            val keepHud = parsed.showHud
                            parsed.applyPreset(keepPreset)
                            parsed.showHud = keepHud
                            needsSave = true
                            FrontixOptimize.LOGGER.info("Migrated config to v{} (preset: {}).", FrontixConfig.CURRENT_VERSION, keepPreset)
                        }
                        parsed.clampValues()
                        config = parsed
                    }
                }
            } else {
                config = FrontixConfig().apply { applyPreset(OptimizationPreset.BALANCED) }
                needsSave = true
            }
        } catch (ex: Exception) {
            FrontixOptimize.LOGGER.warn("Failed to load Frontix config, using defaults.", ex)
            config = FrontixConfig().apply { applyPreset(OptimizationPreset.BALANCED) }
            needsSave = true
        }
        if (needsSave) {
            save()
        } else {
            syncHotPathCaches()
        }
    }

    fun save() {
        try {
            config.configVersion = FrontixConfig.CURRENT_VERSION
            config.clampValues()
            Files.createDirectories(configPath.parent)
            Files.newBufferedWriter(configPath, StandardCharsets.UTF_8).use { writer ->
                gson.toJson(config, writer)
            }
        } catch (ex: Exception) {
            FrontixOptimize.LOGGER.error("Failed to save Frontix config.", ex)
        }
        syncHotPathCaches()
    }

    fun applyPresetAndSave(preset: OptimizationPreset) {
        config.applyPreset(preset)
        save()
    }

    fun syncHotPathCaches() {
        EntityCullingModule.refreshCache(config)
        BlockEntityCullingModule.refreshCache(config)
        ParticleOptimizerModule.refreshCache(config)
        OcclusionCuller.refreshCache(config)
        AnimationOptimizerModule.refreshCache(config)
        LeafCullingModule.refreshCache(config)
        BootOptimizer.refreshCache(config)
    }
}