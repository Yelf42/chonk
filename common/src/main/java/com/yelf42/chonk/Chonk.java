package com.yelf42.chonk;

import com.yelf42.chonk.config.ChonkConfig;
import com.yelf42.chonk.registry.*;
import dev.architectury.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// TODO
//  lab structure
//  palette-ise
//  needle

public final class Chonk {
    public static final String MOD_ID = "chonk";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static ChonkConfig CONFIG;

    public static final TagKey<Biome> BIOME_BLACKLIST = TagKey.create(Registries.BIOME, identifier( "chonk_blacklist"));
    public static final TagKey<DimensionType> DIMENSION_WHITELIST = TagKey.create(Registries.DIMENSION_TYPE, identifier( "chonk_whitelist"));

    public static final int[] PALETTE = new int[]{
            FastColor.ARGB32.color(255, 38, 13, 52),    //#260d34
            FastColor.ARGB32.color(255, 69, 36, 89),    //#452459
            FastColor.ARGB32.color(255, 135, 40, 106),  //#87286a
            FastColor.ARGB32.color(255, 208, 55, 145),  //#d03791
            FastColor.ARGB32.color(255, 254, 108, 144), //#fe6c90
            FastColor.ARGB32.color(255, 255, 204, 216)  //#ffccd8
    };

    public static void init() {
        ModParticles.PARTICLE_TYPES.register();
        ModSounds.SOUNDS.register();
        ModEffects.MOB_EFFECTS.register();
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
