package com.frontix.optimize.mixin;

import com.frontix.optimize.core.LeafCullingModule;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin {

    @Inject(
        method = "skipRendering",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private void frontix$cullInnerLeaves(
        BlockState state,
        BlockState adjacentState,
        Direction direction,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (LeafCullingModule.enabled
            && state.getBlock() instanceof LeavesBlock
            && adjacentState.getBlock() instanceof LeavesBlock
        ) {
            cir.setReturnValue(true);
        }
    }
}