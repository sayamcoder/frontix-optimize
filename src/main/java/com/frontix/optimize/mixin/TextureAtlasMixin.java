package com.frontix.optimize.mixin;

import com.frontix.optimize.core.AnimationOptimizerModule;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureAtlas.class)
public abstract class TextureAtlasMixin {

    @Inject(
        method = "cycleAnimationFrames",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private void frontix$throttleAnimations(CallbackInfo ci) {
        if (AnimationOptimizerModule.shouldSkipCycle()) {
            ci.cancel();
        }
    }
}