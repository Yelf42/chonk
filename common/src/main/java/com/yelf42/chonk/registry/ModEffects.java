package com.yelf42.chonk.registry;

import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.effects.ResponsibilityMobEffect;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class ModEffects {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Chonk.MOD_ID, Registries.MOB_EFFECT);

    public static final RegistrySupplier<MobEffect> RESPONSIBILITY = MOB_EFFECTS.register("responsibility",
            () -> new ResponsibilityMobEffect(MobEffectCategory.NEUTRAL, 0).addAttributeModifier(
                    Attributes.JUMP_STRENGTH,
                    Chonk.identifier("effect.responsibility"),
                    -1.0f,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    public static MobEffectInstance responsibilityInstance() {
        Holder<MobEffect> holder = BuiltInRegistries.MOB_EFFECT.getHolderOrThrow(RESPONSIBILITY.getKey());
        return new MobEffectInstance(holder, 100);
    }
}
