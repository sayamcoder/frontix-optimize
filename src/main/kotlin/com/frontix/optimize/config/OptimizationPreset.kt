package com.frontix.optimize.config

enum class OptimizationPreset(val displayName: String) {
    ULTRA_LOW("Ultra Low (Max FPS)"),
    BALANCED("Balanced"),
    QUALITY("Quality"),
    OFF("Off (Vanilla)");

    fun next(): OptimizationPreset {
        val values = entries
        return values[(ordinal + 1) % values.size]
    }

    companion object {
        fun fromId(raw: String): OptimizationPreset? =
            entries.firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) }
    }
}
