package com.yelf42.chonk.fabric.client;

import com.yelf42.chonk.client.renderer.blockentity.InvertedEggBlockEntityRenderer;
import com.yelf42.chonk.client.renderer.entity.FallingInvertedEggBlockEntityRenderer;
import com.yelf42.chonk.registry.ModBlockEntities;
import com.yelf42.chonk.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public final class ChonkFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Block Entities
        BlockEntityRenderers.register(ModBlockEntities.INVERTED_EGG.get(), InvertedEggBlockEntityRenderer::new);

        // Entities
        EntityRendererRegistry.register(ModEntities.FALLING_INVERTED_EGG.get(), FallingInvertedEggBlockEntityRenderer::new);
    }
}
