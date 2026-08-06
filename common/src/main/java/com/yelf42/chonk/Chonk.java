package com.yelf42.chonk;

import com.yelf42.chonk.config.ChonkConfig;
import com.yelf42.chonk.registry.ModBlockEntities;
import com.yelf42.chonk.registry.ModBlocks;
import com.yelf42.chonk.registry.ModEntities;
import com.yelf42.chonk.registry.ModItems;
import dev.architectury.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.dimension.DimensionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// TODO
//  Inverted Egg, holding it gives Responsibility (super high gravity)
//  Breaking should be difficult and traumatic
//  Void bubbles, produced by destroying egg/mouth, hard to get rid of
//  Selection of biomes grows as mouth grows
//  Inject custom features

// TODO stretch
//  Shader to make mouth look deep?
public final class Chonk {
    public static final String MOD_ID = "chonk";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static ChonkConfig CONFIG;

    // TODO move to config
    public static final TagKey<Biome> BIOME_BLACKLIST = TagKey.create(Registries.BIOME, identifier( "chonk_blacklist"));
    public static final TagKey<DimensionType> DIMENSION_WHITELIST = TagKey.create(Registries.DIMENSION_TYPE, identifier( "chonk_whitelist"));

    public static void init() {
        ModBlocks.BLOCKS.register();
        ModItems.ITEMS.register();
        ModItems.TABS.register();

        ModBlockEntities.BLOCK_ENTITY_TYPES.register();

        ModEntities.ENTITY_TYPES.register();
        ModEntities.registerAttributes();

        CONFIG = ChonkConfig.createToml(Platform.getConfigFolder(), "", "chonk", ChonkConfig.class);
    }

    public static ResourceLocation identifier(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
