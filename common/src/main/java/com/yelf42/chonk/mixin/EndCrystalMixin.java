package com.yelf42.chonk.mixin;

import com.yelf42.chonk.blocks.OsterraCoreBlock;
import com.yelf42.chonk.config.OsterraSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(EndCrystal.class)
public class EndCrystalMixin {

    @Inject(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;)Lnet/minecraft/world/level/Explosion;", shift = At.Shift.AFTER))
    private void destroyNearbyOsterra(DamageSource damageSource, float f, CallbackInfoReturnable<Boolean> cir) {
        EndCrystal self = (EndCrystal) (Object) this;
        if (self.level() instanceof ServerLevel serverLevel) {
            OsterraSavedData osterraSavedData = OsterraSavedData.getOrCreate(serverLevel);
            List<BlockPos> nearbyCores = osterraSavedData.getNearby(self.blockPosition(), 6);
            for (BlockPos corePos : nearbyCores) {
                OsterraCoreBlock.die(serverLevel, corePos);
            }
        }
    }

}
