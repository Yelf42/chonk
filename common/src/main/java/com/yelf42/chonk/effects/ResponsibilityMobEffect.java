package com.yelf42.chonk.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

// TODO assets
public class ResponsibilityMobEffect extends MobEffect {
    public ResponsibilityMobEffect(MobEffectCategory mobEffectCategory, int color) {
        super(mobEffectCategory, color);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity instanceof Player)) {
            return true;
        }

        double vy = entity.getDeltaMovement().y();
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(1, (vy > 0) ? -2 : 2, 1));

        return true;
    }

    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

}
