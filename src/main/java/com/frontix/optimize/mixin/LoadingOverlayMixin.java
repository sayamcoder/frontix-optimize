package com.frontix.optimize.mixin;

import com.frontix.optimize.core.BootOptimizer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {

    @Shadow
    private long fadeOutStart;

    @Inject(
        method = "render",
        at = @At("HEAD"),
        require = 0
    )
    private void frontix$instantSplashDismiss(
        GuiGraphics graphics,
        int mouseX,
        int mouseY,
        float partialTick,
        CallbackInfo ci
    ) {
        if (BootOptimizer.fastSplashEnabled && this.fadeOutStart > 0L) {
            // Skip the artificial ~1s fade-out wait as soon as reload completes
            this.fadeOutStart = 1L;
        }
    }
}