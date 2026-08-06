package com.yelf42.chonk.fabric.client;

import com.yelf42.chonk.client.renderer.blockentity.InvertedEggBlockEntityRenderer;
import com.yelf42.chonk.client.renderer.blockentity.OsterraCoreBlockEntityRenderer;
import com.yelf42.chonk.client.renderer.blockentity.VoidCellBlockEntityRenderer;
import com.yelf42.chonk.client.renderer.entity.FallingInvertedEggBlockEntityRenderer;
import com.yelf42.chonk.client.renderer.entity.RisingVoidCellEntityRenderer;
import com.yelf42.chonk.registry.ModBlockEntities;
import com.yelf42.chonk.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public final class ChonkFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {

        // Block Entities
        BlockEntityRenderers.register(ModBlockEntities.INVERTED_EGG.get(), InvertedEggBlockEntityRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.VOID_CELL.get(), VoidCellBlockEntityRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.OSTERRA_CORE.get(), OsterraCoreBlockEntityRenderer::new);

        // Entities
        EntityRendererRegistry.register(ModEntities.FALLING_INVERTED_EGG.get(), FallingInvertedEggBlockEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.RISING_VOID_CELL.get(), RisingVoidCellEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.CATALYZER.get(), ThrownItemRenderer::new);
    }
}
