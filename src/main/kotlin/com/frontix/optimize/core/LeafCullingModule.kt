package com.frontix.optimize.core

import com.frontix.optimize.config.FrontixConfig

object LeafCullingModule {
    @JvmField var enabled: Boolean = true

    fun refreshCache(cfg: FrontixConfig) {
        enabled = cfg.fastLeafCulling
    }
}