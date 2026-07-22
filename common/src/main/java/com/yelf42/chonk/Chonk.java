package com.yelf42.chonk;

import com.yelf42.chonk.registry.ModBlockEntities;
import com.yelf42.chonk.registry.ModBlocks;
import com.yelf42.chonk.registry.ModEntities;
import com.yelf42.chonk.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// TODO
//  Inverted Egg, holding it gives Responsibility (super high gravity)
//      Can wrap in shulker shells to keep safe
//  Void crafting, falling blocks through void in End return changed
//  Slowly grow egg into mouth, then mouth into bigger mouth
//      World Bone
//  Breaking should be difficult and traumatic
//  Spits you out with feather falling if you fall into mouth
//  Some sort of fruit to feed mouth?

// TODO stretch
//  Shader to make mouth look deep?
public final class Chonk {
    public static final String MOD_ID = "chonk";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static void init() {
        ModBlocks.BLOCKS.register();
        ModItems.ITEMS.register();
        ModItems.TABS.register();

        ModBlockEntities.BLOCK_ENTITY_TYPES.register();

        ModEntities.ENTITY_TYPES.register();
        ModEntities.registerAttributes();
    }

    public static ResourceLocation identifier(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
