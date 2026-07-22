package com.yelf42.chonk.mixin;

import com.yelf42.chonk.entities.FallingInvertedEggBlockEntity;
import com.yelf42.chonk.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingBlockEntity.class)
public class FallingBlockEntityMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    public void convertBetweenEggs(CallbackInfo ci) {
        FallingBlockEntity self = (FallingBlockEntity) (Object) this;
        if (self.level().dimension() == Level.END) {
            BlockPos blockPos = self.blockPosition();
            if (blockPos.getY() < self.level().getMinBuildHeight() - 10) {
                BlockPos newPos = new BlockPos(blockPos.getX(), self.level().getMaxBuildHeight() + 5, blockPos.getZ());
                FallingInvertedEggBlockEntity fallingBlockEntity = new FallingInvertedEggBlockEntity(self.level(), (double)newPos.getX() + (double)0.5F, newPos.getY(), (double)newPos.getZ() + (double)0.5F);
                self.level().addFreshEntity(fallingBlockEntity);
                self.discard();
            }
        }
    }

}
