package com.yelf42.chonk.registry;

import com.yelf42.chonk.blocks.InvertedEggBlock;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

import static com.yelf42.chonk.Chonk.MOD_ID;

public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(MOD_ID, Registries.BLOCK);

    public static final RegistrySupplier<Block> INVERTED_EGG = registerBlockWithItem(
            "inverted_egg",
            InvertedEggBlock::new,
            BlockBehaviour.Properties.of(),
            p -> p.stacksTo(1).rarity(Rarity.EPIC)
    );

    public static <T extends Block> RegistrySupplier<T> registerBlockWithoutItem(String name, Function<Block.Properties, T> factory, BlockBehaviour.Properties properties) {
        return BLOCKS.register(name, () -> factory.apply(properties));
    }

    public static <T extends Block> RegistrySupplier<T> registerBlockWithItem(String name, Function<BlockBehaviour.Properties, T> blockFactory, BlockBehaviour.Properties blockProperties) {
        return registerBlockWithItem(name, blockFactory, blockProperties, Function.identity());
    }

    public static <T extends Block> RegistrySupplier<T> registerBlockWithItem(String name, Function<BlockBehaviour.Properties, T> blockFactory, BlockBehaviour.Properties blockProperties, Function<Item.Properties, Item.Properties> itemPropertiesFn ) {
        RegistrySupplier<T> block = registerBlockWithoutItem(name, blockFactory, blockProperties);
        ModItems.ITEMS.register(name, () ->
                new BlockItem(block.get(), itemPropertiesFn.apply(new Item.Properties()))
        );
        return block;
    }

}
