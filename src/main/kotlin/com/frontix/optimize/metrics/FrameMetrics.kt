package com.frontix.optimize.metrics

object FrameMetrics {
    @JvmField var entitiesCulledWindow: Int = 0
    @JvmField var blockEntitiesCulledWindow: Int = 0
    @JvmField var particlesDroppedWindow: Int = 0

    @Volatile var entitiesCulledPerSec: Int = 0
        private set
    @Volatile var blockEntitiesCulledPerSec: Int = 0
        private set
    @Volatile var particlesDroppedPerSec: Int = 0
        private set

    private var tickCounter: Int = 0

    fun onClientTick() {
        tickCounter++
        if (tickCounter >= 20) {
            entitiesCulledPerSec = entitiesCulledWindow
            blockEntitiesCulledPerSec = blockEntitiesCulledWindow
            particlesDroppedPerSec = particlesDroppedWindow

            entitiesCulledWindow = 0
            blockEntitiesCulledWindow = 0
            particlesDroppedWindow = 0
            tickCounter = 0
        }
    }

    fun totalCulledPerSec(): Int =
        entitiesCulledPerSec + blockEntitiesCulledPerSec + particlesDroppedPerSec
}
