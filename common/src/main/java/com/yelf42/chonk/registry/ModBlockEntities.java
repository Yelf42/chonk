package com.yelf42.chonk.registry;

import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.blocks.InvertedEggBlockEntity;
import com.yelf42.chonk.blocks.OsterraCoreBlockEntity;
import com.yelf42.chonk.blocks.RedirectorBlockEntity;
import com.yelf42.chonk.blocks.VoidCellBlockEntity;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Chonk.MOD_ID, Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<BlockEntityType<InvertedEggBlockEntity>> INVERTED_EGG = registerBlockEntity("inverted_egg", () -> BlockEntityType.Builder.of(InvertedEggBlockEntity::new, ModBlocks.INVERTED_EGG.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<OsterraCoreBlockEntity>> OSTERRA_CORE = registerBlockEntity("osterra_core", () -> BlockEntityType.Builder.of(OsterraCoreBlockEntity::new, ModBlocks.OSTERRA_CORE.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<VoidCellBlockEntity>> VOID_CELL = registerBlockEntity("void_cell", () -> BlockEntityType.Builder.of(VoidCellBlockEntity::new, ModBlocks.VOID_CELL.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<RedirectorBlockEntity>> REDIRECTOR = registerBlockEntity("redirector", () -> BlockEntityType.Builder.of(RedirectorBlockEntity::new, ModBlocks.REDIRECTOR.get()).build(null));



    private static <T extends BlockEntityType<?>> RegistrySupplier<T> registerBlockEntity(final String path, final Supplier<T> type) {
        return BLOCK_ENTITY_TYPES.register(Chonk.identifier(path), type);
    }



}
