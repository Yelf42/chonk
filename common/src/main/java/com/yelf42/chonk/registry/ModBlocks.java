package com.yelf42.chonk.registry;

import com.yelf42.chonk.blocks.*;
import com.yelf42.chonk.items.InvertedEggItem;
import com.yelf42.chonk.items.VoidCellItem;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.BiFunction;
import java.util.function.Function;

import static com.yelf42.chonk.Chonk.MOD_ID;

public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(MOD_ID, Registries.BLOCK);

    public static final RegistrySupplier<Block> VOID_CELL = registerBlockWithItem(
            "void_cell",
            VoidCellBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(0.0F, 0.0F)
                    .noTerrainParticles()
                    .noOcclusion()
                    .noCollission()
                    .lightLevel((state) -> 12)
                    .sound(SoundType.EMPTY)
                    .noLootTable(),
            VoidCellItem::new,
            p -> p
                    .rarity(Rarity.EPIC)
    );

    public static final RegistrySupplier<Block> INVERTED_EGG = registerBlockWithItem(
            "inverted_egg",
            InvertedEggBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(-1.0F, 17.1F) // makes TNT too weak to destroy, but end crystals can
                    .noTerrainParticles()
                    .noLootTable(),
            InvertedEggItem::new,
            p -> p
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)
    );

    public static final RegistrySupplier<Block> WORLD_BONE = registerBlockWithItem(
            "world_bone",
            WorldBoneBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 9.0F)
    );

    public static final RegistrySupplier<Block> OSTERRA = registerBlockWithoutItem(
            "osterra",
            OsterraBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .noTerrainParticles()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .isValidSpawn(((blockState, blockGetter, blockPos, object) -> false))
    );
    public static final RegistrySupplier<Block> OSTERRA_CORE = registerBlockWithoutItem(
            "osterra_core",
            OsterraCoreBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .isValidSpawn(((blockState, blockGetter, blockPos, object) -> false))
    );

    public static final RegistrySupplier<Block> REDIRECTOR = registerBlockWithItem(
            "redirector",
            RedirectorBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.GLASS)
                    .pushReaction(PushReaction.BLOCK)
                    .noOcclusion()
                    .lightLevel((s) -> 6)
                    .strength(2.0F, 9.0F),
            p -> p
                    .rarity(Rarity.EPIC)
    );

    public static final RegistrySupplier<Block> VOID_BUBBLE = registerBlockWithItem(
            "void_bubble",
            VoidBubbleBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .requiresCorrectToolForDrops()
                    .pushReaction(PushReaction.PUSH_ONLY)
                    .noOcclusion()
                    .noCollission()
                    .noTerrainParticles()
                    .sound(SoundType.EMPTY)
                    .strength(0.0F, 3600000.0F),
            p -> p
                    .rarity(Rarity.EPIC)
    );

    public static <T extends Block> RegistrySupplier<T> registerBlockWithoutItem(String name, Function<Block.Properties, T> factory, BlockBehaviour.Properties properties) {
        return BLOCKS.register(name, () -> factory.apply(properties));
    }

    public static <T extends Block> RegistrySupplier<T> registerBlockWithItem(String name, Function<BlockBehaviour.Properties, T> blockFactory, BlockBehaviour.Properties blockProperties) {
        return registerBlockWithItem(name, blockFactory, blockProperties, Function.identity());
    }

    public static <T extends Block> RegistrySupplier<T> registerBlockWithItem(String name, Function<BlockBehaviour.Properties, T> blockFactory, BlockBehaviour.Properties blockProperties, Function<Item.Properties, Item.Properties> itemPropertiesFn ) {
        return registerBlockWithItem(name, blockFactory, blockProperties, BlockItem::new, itemPropertiesFn);
    }

    public static <T extends Block, I extends BlockItem> RegistrySupplier<T> registerBlockWithItem(
            String name,
            Function<BlockBehaviour.Properties, T> blockFactory,
            BlockBehaviour.Properties blockProperties,
            BiFunction<T, Item.Properties, I> itemFactory,
            Function<Item.Properties, Item.Properties> itemPropertiesFn
    ) {
        RegistrySupplier<T> block = registerBlockWithoutItem(name, blockFactory, blockProperties);
        ModItems.ITEMS.register(name, () ->
                itemFactory.apply(block.get(), itemPropertiesFn.apply(new Item.Properties()))
        );
        return block;
    }

}
