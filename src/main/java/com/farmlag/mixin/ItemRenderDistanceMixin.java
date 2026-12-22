package com.farmlag.mixin;

import com.farmlag.Config;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class ItemRenderDistanceMixin {
    @Inject(method = "shouldRenderAtSqrDistance", at = @At("HEAD"), cancellable = true)
    private void farmlag$limitDistance(double distance, CallbackInfoReturnable<Boolean> cir) {
        Object self = this;
        if (self instanceof Player) return;
        Entity entity = (Entity) self;
        Integer custom = Config.perEntity.get(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath());
        int limit = custom != null ? custom
                : self instanceof ItemEntity ? Config.itemDistance
                : self instanceof ExperienceOrb ? Config.orbDistance
                : self instanceof Mob ? Config.mobDistance
                : Config.otherDistance;
        if (limit > 0 && distance > (double) limit * limit) cir.setReturnValue(false);
    }
}
