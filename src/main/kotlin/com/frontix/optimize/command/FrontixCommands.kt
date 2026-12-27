package com.frontix.optimize.command

import com.frontix.optimize.config.ConfigManager
import com.frontix.optimize.config.OptimizationPreset
import com.frontix.optimize.core.BootOptimizer
import com.frontix.optimize.core.MemoryManager
import com.frontix.optimize.core.VanillaOptionsTuner
import com.frontix.optimize.metrics.FrameMetrics
import com.mojang.brigadier.arguments.StringArgumentType
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component

object FrontixCommands {
    fun register() {
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(
                literal("frontix")
                    .then(literal("status").executes { ctx ->
                        val cfg = ConfigManager.config
                        val msg = buildString {
                            append("§a[Frontix v0.2]§r Preset: §e${cfg.preset.displayName}§r | ")
                            append("FPS: §b${Minecraft.getInstance().fps}§r | ")
                            append("Boot: §b${BootOptimizer.formattedBootTime()}§r | ")
                            append("RAM: §b${MemoryManager.usedMemoryMb()}/${MemoryManager.maxMemoryMb()}MB§r | ")
                            append("Culled/s: E=${FrameMetrics.entitiesCulledPerSec}, ")
                            append("BE=${FrameMetrics.blockEntitiesCulledPerSec}, ")
                            append("P=${FrameMetrics.particlesDroppedPerSec}")
                        }
                        ctx.source.sendFeedback(Component.literal(msg))
                        1
                    })
                    .then(literal("hud").executes { ctx ->
                        val cfg = ConfigManager.config
                        cfg.showHud = !cfg.showHud
                        ConfigManager.save()
                        ctx.source.sendFeedback(Component.literal("§a[Frontix]§r HUD: ${if (cfg.showHud) "§aON" else "§cOFF"}"))
                        1
                    })
                    .then(literal("occlusion").executes { ctx ->
                        val cfg = ConfigManager.config
                        cfg.occlusionCullingEnabled = !cfg.occlusionCullingEnabled
                        ConfigManager.save()
                        ctx.source.sendFeedback(Component.literal("§a[Frontix]§r Wall Occlusion: ${if (cfg.occlusionCullingEnabled) "§aON" else "§cOFF"}"))
                        1
                    })
                    .then(literal("leaves").executes { ctx ->
                        val cfg = ConfigManager.config
                        cfg.fastLeafCulling = !cfg.fastLeafCulling
                        ConfigManager.save()
                        ctx.source.sendFeedback(Component.literal("§a[Frontix]§r Fast Leaves: ${if (cfg.fastLeafCulling) "§aON" else "§cOFF"} (press F3+A to refresh chunks)"))
                        1
                    })
                    .then(literal("animations").executes { ctx ->
                        val cfg = ConfigManager.config
                        cfg.freezeAnimations = !cfg.freezeAnimations
                        ConfigManager.save()
                        ctx.source.sendFeedback(Component.literal("§a[Frontix]§r Animations Frozen: ${if (cfg.freezeAnimations) "§cYES" else "§aNO"}"))
                        1
                    })
                    .then(literal("trim").executes { ctx ->
                        val freed = MemoryManager.trimNow()
                        ctx.source.sendFeedback(Component.literal("§a[Frontix]§r Trimmed memory (~${freed} MB freed)."))
                        1
                    })
                    .then(literal("reload").executes { ctx ->
                        ConfigManager.load()
                        ctx.source.sendFeedback(Component.literal("§a[Frontix]§r Reloaded config."))
                        1
                    })
                    .then(
                        literal("preset")
                            .then(
                                argument("mode", StringArgumentType.word())
                                    .suggests { _, builder ->
                                        OptimizationPreset.entries.forEach { builder.suggest(it.name.lowercase()) }
                                        builder.buildFuture()
                                    }
                                    .executes { ctx ->
                                        val raw = StringArgumentType.getString(ctx, "mode")
                                        val preset = OptimizationPreset.fromId(raw)
                                        if (preset == null) {
                                            ctx.source.sendError(Component.literal("Unknown preset '$raw'. Use: ultra_low, balanced, quality, off"))
                                            return@executes 0
                                        }
                                        ConfigManager.applyPresetAndSave(preset)
                                        VanillaOptionsTuner.applyForPreset(Minecraft.getInstance(), preset)
                                        ctx.source.sendFeedback(Component.literal("§a[Frontix]§r Switched preset to §e${preset.displayName}§r."))
                                        1
                                    }
                            )
                    )
            )
        }
    }
}