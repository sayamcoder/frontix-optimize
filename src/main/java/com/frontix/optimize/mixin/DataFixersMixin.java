package com.frontix.optimize.mixin;

import com.frontix.optimize.core.BootOptimizer;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.DataFixers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Mixin(DataFixers.class)
public abstract class DataFixersMixin {

    @Inject(
        method = "optimize",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private static void frontix$skipEagerDfu(
        Set<DSL.TypeReference> references,
        CallbackInfoReturnable<CompletableFuture<?>> cir
    ) {
        if (BootOptimizer.fastBootEnabled) {
            cir.setReturnValue(CompletableFuture.completedFuture(null));
        }
    }
}