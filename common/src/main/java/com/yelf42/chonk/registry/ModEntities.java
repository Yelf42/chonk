package com.yelf42.chonk.registry;

import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.entities.FallingInvertedEggBlockEntity;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.function.Supplier;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Chonk.MOD_ID, Registries.ENTITY_TYPE);

    public static final RegistrySupplier<EntityType<FallingInvertedEggBlockEntity>> FALLING_INVERTED_EGG = registerEntity("falling_inverted_egg", () ->
            EntityType.Builder.<FallingInvertedEggBlockEntity>of(FallingInvertedEggBlockEntity::new, MobCategory.MISC)
                    .sized(0.3F, 0.3F)
                    .clientTrackingRange(10)
                    .updateInterval(20)
                    .build(Chonk.identifier("falling_inverted_egg").toString()));

    private static <T extends EntityType<?>> RegistrySupplier<T> registerEntity(final String path, final Supplier<T> type) {
        return ENTITY_TYPES.register(path, type);
    }

    public static void registerAttributes() {
        //EntityAttributeRegistry.register(BEACH_BALL, BeachBallEntity::createMobAttributes);
    }

}
