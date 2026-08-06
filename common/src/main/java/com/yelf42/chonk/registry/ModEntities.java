package com.yelf42.chonk.registry;

import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.entities.Catalyzer;
import com.yelf42.chonk.entities.FallingInvertedEggBlockEntity;
import com.yelf42.chonk.entities.RisingVoidCellEntity;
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

    public static final RegistrySupplier<EntityType<RisingVoidCellEntity>> RISING_VOID_CELL = registerEntity("rising_void_cell", () ->
            EntityType.Builder.<RisingVoidCellEntity>of(RisingVoidCellEntity::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build(Chonk.identifier("rising_void_cell").toString()));

    public static final RegistrySupplier<EntityType<Catalyzer>> CATALYZER = registerEntity("catalyzer", () ->
            EntityType.Builder.<Catalyzer>of(Catalyzer::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(10)
                    .updateInterval(10)
                    .build(Chonk.identifier("catalyzer").toString()));

    private static <T extends EntityType<?>> RegistrySupplier<T> registerEntity(final String path, final Supplier<T> type) {
        return ENTITY_TYPES.register(path, type);
    }

    public static void registerAttributes() {
        //EntityAttributeRegistry.register(BEACH_BALL, BeachBallEntity::createMobAttributes);
    }

}
