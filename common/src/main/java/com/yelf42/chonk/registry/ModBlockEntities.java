package com.yelf42.chonk.registry;

import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.blocks.InvertedEggBlockEntity;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Chonk.MOD_ID, Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<BlockEntityType<InvertedEggBlockEntity>> INVERTED_EGG = registerBlockEntity("inverted_egg", () -> BlockEntityType.Builder.of(InvertedEggBlockEntity::new, ModBlocks.INVERTED_EGG.get()).build(null));

    private static <T extends BlockEntityType<?>> RegistrySupplier<T> registerBlockEntity(final String path, final Supplier<T> type) {
        return BLOCK_ENTITY_TYPES.register(Chonk.identifier(path), type);
    }



}
