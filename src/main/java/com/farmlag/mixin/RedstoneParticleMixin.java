package com.farmlag.mixin;

import com.farmlag.Config;
import net.minecraft.world.level.block.RedStoneWireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RedStoneWireBlock.class)
public class RedstoneParticleMixin {
    @Inject(method = "animateTick", at = @At("HEAD"), cancellable = true)
    private void farmlag$noParticles(CallbackInfo ci) {
        if (Config.noRedstoneParticles) ci.cancel();
    }
}
