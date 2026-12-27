package com.frontix.optimize.mixin;

import com.frontix.optimize.core.BlockEntityCullingModule;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {

    @Inject(
        method = "tryExtractRenderState",
        at = @At("HEAD"),
        cancellable = true
    )
    private <E extends BlockEntity, S extends BlockEntityRenderState> void frontix$cullDistantBlockEntities(
        E blockEntity,
        float partialTick,
        @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress,
        CallbackInfoReturnable<@Nullable S> cir
    ) {
        if (BlockEntityCullingModule.shouldCull(blockEntity)) {
            cir.setReturnValue(null);
        }
    }
}
