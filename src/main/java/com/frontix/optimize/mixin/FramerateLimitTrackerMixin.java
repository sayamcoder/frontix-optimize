package com.frontix.optimize.mixin;

import com.frontix.optimize.core.DynamicFpsModule;
import com.mojang.blaze3d.platform.FramerateLimitTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitTrackerMixin {

    @Inject(
        method = "getFramerateLimit",
        at = @At("RETURN"),
        cancellable = true
    )
    private void frontix$applyDynamicFps(CallbackInfoReturnable<Integer> cir) {
        int baseLimit = cir.getReturnValueI();
        int adjusted = DynamicFpsModule.adjustFramerateLimit(baseLimit);
        if (adjusted != baseLimit) {
            cir.setReturnValue(adjusted);
        }
    }
}
