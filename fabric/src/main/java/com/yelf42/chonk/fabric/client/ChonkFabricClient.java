package com.yelf42.chonk.fabric.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.client.ModRenderTypes;
import com.yelf42.chonk.client.particle.OsterraRippleParticle;
import com.yelf42.chonk.client.particle.SuctionParticle;
import com.yelf42.chonk.client.renderer.blockentity.InvertedEggBlockEntityRenderer;
import com.yelf42.chonk.client.renderer.blockentity.OsterraCoreBlockEntityRenderer;
import com.yelf42.chonk.client.renderer.blockentity.RedirectorBlockEntityRenderer;
import com.yelf42.chonk.client.renderer.blockentity.VoidCellBlockEntityRenderer;
import com.yelf42.chonk.client.renderer.entity.FallingInvertedEggBlockEntityRenderer;
import com.yelf42.chonk.client.renderer.entity.RisingVoidCellEntityRenderer;
import com.yelf42.chonk.registry.ModBlockEntities;
import com.yelf42.chonk.registry.ModBlocks;
import com.yelf42.chonk.registry.ModEntities;
import com.yelf42.chonk.registry.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public final class ChonkFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Shaders
        CoreShaderRegistrationCallback.EVENT.register(context -> {
            context.register(
                    Chonk.identifier("unshaded_color"),
                    DefaultVertexFormat.NEW_ENTITY,
                    ModRenderTypes::setUnshadedColorShader
            );

            context.register(
                    Chonk.identifier("unshaded_texture"),
                    DefaultVertexFormat.NEW_ENTITY,
                    ModRenderTypes::setUnshadedTextureShader
            );

            context.register(
                    Chonk.identifier("unshaded_repalette"),
                    DefaultVertexFormat.NEW_ENTITY,
                    ModRenderTypes::setUnshadedRepaletteShader
            );

            context.register(
                    Chonk.identifier("creation"),
                    DefaultVertexFormat.NEW_ENTITY,
                    ModRenderTypes::setCreationShader
            );

            context.register(
                    Chonk.identifier("mouth"),
                    DefaultVertexFormat.NEW_ENTITY,
                    ModRenderTypes::setMouthShader
            );
        });


        // Blocks
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.REDIRECTOR.get(), RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.VOID_BUBBLE.get(), RenderType.cutout());

        // Block Entities
        BlockEntityRenderers.register(ModBlockEntities.INVERTED_EGG.get(), InvertedEggBlockEntityRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.VOID_CELL.get(), VoidCellBlockEntityRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.OSTERRA_CORE.get(), OsterraCoreBlockEntityRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.REDIRECTOR.get(), RedirectorBlockEntityRenderer::new);

        // Entities
        EntityRendererRegistry.register(ModEntities.FALLING_INVERTED_EGG.get(), FallingInvertedEggBlockEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.RISING_VOID_CELL.get(), RisingVoidCellEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.CATALYZER.get(), ThrownItemRenderer::new);

        // Particles
        ParticleFactoryRegistry.getInstance().register(ModParticles.SUCTION.get(), SuctionParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.OSTERRA_RIPPLE.get(), OsterraRippleParticle.Provider::new);
    }
}
