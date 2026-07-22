package com.yelf42.chonk.neoforge;

import com.yelf42.chonk.client.renderer.blockentity.InvertedEggBlockEntityRenderer;
import com.yelf42.chonk.client.renderer.entity.FallingInvertedEggBlockEntityRenderer;
import com.yelf42.chonk.registry.ModBlockEntities;
import com.yelf42.chonk.registry.ModBlocks;
import com.yelf42.chonk.registry.ModEntities;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public class ChonkNeoForgeClient {

    @SubscribeEvent
    public static void registerBlocks(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            //ItemBlockRenderTypes.setRenderLayer(ModBlocks.DIGITAL_GRASS_BLOCK, RenderType.solid());
        });
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // Block entity renderers
        event.registerBlockEntityRenderer(ModBlockEntities.INVERTED_EGG.get(), InvertedEggBlockEntityRenderer::new);

        // Entity renderers
        event.registerEntityRenderer(ModEntities.FALLING_INVERTED_EGG.get(), FallingInvertedEggBlockEntityRenderer::new);
    }

}
