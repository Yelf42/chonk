package com.yelf42.chonk.mixin;

import com.yelf42.chonk.blocks.RedirectorBlock;
import com.yelf42.chonk.util.RedirectingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(method = "randomTeleport", at = @At("HEAD"), cancellable = true)
    private void redirectTeleport(double d, double e, double f, boolean bl, CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (((RedirectingEntity) self).chonk$isRedirecting()) return;
        if (self.level() instanceof ServerLevel serverLevel) {
            if (RedirectorBlock.redirectTeleport(serverLevel, self)) {
                cir.cancel();
                cir.setReturnValue(true);
            }
        }
    }

}
