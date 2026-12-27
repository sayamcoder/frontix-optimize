package com.frontix.optimize.input

import com.frontix.optimize.FrontixOptimize
import com.frontix.optimize.ui.FrontixConfigScreen
import com.mojang.blaze3d.platform.InputConstants
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.resources.Identifier

object FrontixKeybinds {
    private val CATEGORY: KeyMapping.Category = KeyMapping.Category.register(
        Identifier.fromNamespaceAndPath(FrontixOptimize.MOD_ID, "main")
    )

    private lateinit var openConfigKey: KeyMapping

    fun register() {
        openConfigKey = KeyBindingHelper.registerKeyBinding(
            KeyMapping(
                "key.frontix_optimize.open_config",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_F9,
                CATEGORY
            )
        )
    }

    fun onClientTick(client: Minecraft) {
        while (openConfigKey.consumeClick()) {
            if (client.screen == null) {
                client.setScreen(FrontixConfigScreen(null))
            }
        }
    }
}
