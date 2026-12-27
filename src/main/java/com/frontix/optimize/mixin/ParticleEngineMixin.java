package com.frontix.optimize.mixin;

import com.frontix.optimize.core.ParticleOptimizerModule;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {

    @Inject(
        method = "createParticle",
        at = @At("HEAD"),
        cancellable = true
    )
    private void frontix$limitParticles(
        ParticleOptions options,
        double x,
        double y,
        double z,
        double xd,
        double yd,
        double zd,
        CallbackInfoReturnable<@Nullable Particle> cir
    ) {
        if (ParticleOptimizerModule.shouldDrop(x, y, z)) {
            cir.setReturnValue(null);
        }
    }
}
