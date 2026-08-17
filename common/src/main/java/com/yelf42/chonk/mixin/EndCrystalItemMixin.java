package com.yelf42.chonk.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.yelf42.chonk.registry.ModBlocks;
import net.minecraft.world.item.EndCrystalItem;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EndCrystalItem.class)
public class EndCrystalItemMixin {

    @ModifyExpressionValue(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z", ordinal = 1))
    private boolean allowCustomBase(boolean original, @Local(name = "blockState") BlockState blockState) {
        return original || blockState.is(ModBlocks.OSTERRA_CORE) || blockState.is(ModBlocks.OSTERRA);
    }
}
