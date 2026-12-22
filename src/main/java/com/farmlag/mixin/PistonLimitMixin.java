package com.farmlag.mixin;

import com.farmlag.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonBaseBlock.class)
public class PistonLimitMixin {
    @Unique private static long farmlag$tick = -1;
    @Unique private static int farmlag$count;

    // Skips only extensions (b0 == 0). Retractions always run.
    @Inject(method = "triggerEvent", at = @At("HEAD"), cancellable = true)
    private void farmlag$limit(BlockState state, Level level, BlockPos pos, int b0, int b1,
                               CallbackInfoReturnable<Boolean> cir) {
        if (level.isClientSide() || Config.pistonLimit <= 0 || b0 != 0) return;
        if (level.getGameTime() != farmlag$tick) {
            farmlag$tick = level.getGameTime();
            farmlag$count = 0;
        }
        if (++farmlag$count > Config.pistonLimit) cir.setReturnValue(false);
    }
}
