package com.frontix.optimize.mixin;

import com.frontix.optimize.core.BootOptimizer;
import com.mojang.text2speech.Narrator;
import net.minecraft.client.GameNarrator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GameNarrator.class)
public abstract class GameNarratorMixin {

    @Redirect(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/text2speech/Narrator;getNarrator()Lcom/mojang/text2speech/Narrator;"
        ),
        require = 0
    )
    private Narrator frontix$skipSlowNarratorInit() {
        if (BootOptimizer.fastBootEnabled) {
        return new Narrator() {
            @Override
            public void say(String msg, boolean interrupt, float volume) {}

            @Override
            public boolean active() {
                return false;
            }

            @Override
            public void clear() {}

            @Override
            public void destroy() {}
        };
        }
        return Narrator.getNarrator();
    }
}