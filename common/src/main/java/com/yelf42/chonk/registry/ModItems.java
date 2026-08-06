package com.yelf42.chonk.registry;

import com.yelf42.chonk.items.CatalyzerItem;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import java.util.function.Function;

import static com.yelf42.chonk.Chonk.MOD_ID;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(MOD_ID, Registries.ITEM);

    public static RegistrySupplier<Item> CATALYZER = registerItem("catalyzer", CatalyzerItem::new, new Item.Properties()
            .rarity(Rarity.EPIC)
            .stacksTo(16)
    );

    public static RegistrySupplier<Item> registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        return ITEMS.register(ResourceLocation.fromNamespaceAndPath(MOD_ID, name), () -> factory.apply(properties));
    }


    /// Creative Tab
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(MOD_ID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<CreativeModeTab> CHONK_TAB = TABS.register("chonk", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .icon(() -> new ItemStack(ModBlocks.INVERTED_EGG.get()))
            .title(Component.translatable("creativetab.chonk.tab"))
            .displayItems((parameters, out) -> {
                out.accept(ModBlocks.INVERTED_EGG.get());
                out.accept(ModBlocks.WORLD_BONE.get());
                out.accept(ModBlocks.VOID_CELL.get());
                out.accept(ModItems.CATALYZER.get());
            }).build()
    );

}
