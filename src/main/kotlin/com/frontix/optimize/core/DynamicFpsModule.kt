package com.frontix.optimize.core

import com.frontix.optimize.config.ConfigManager
import net.minecraft.client.Minecraft
import org.lwjgl.glfw.GLFW

object DynamicFpsModule {
    @JvmStatic
    fun adjustFramerateLimit(currentLimit: Int): Int {
        val cfg = ConfigManager.config
        if (!cfg.dynamicFpsEnabled) return currentLimit

        val client = Minecraft.getInstance()
        val window = client.window

        if (GLFW.glfwGetWindowAttrib(window.handle(), GLFW.GLFW_ICONIFIED) == GLFW.GLFW_TRUE) {
            return minOf(currentLimit, cfg.minimizedFpsLimit)
        }

        if (!client.isWindowActive) {
            return minOf(currentLimit, cfg.unfocusedFpsLimit)
        }

        return currentLimit
    }
}
