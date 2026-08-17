package com.yelf42.chonk.neoforge;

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
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

import java.io.IOException;

public class ChonkNeoForgeClient {

    @SubscribeEvent
    public static void registerBlocks(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.REDIRECTOR.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.VOID_BUBBLE.get(), RenderType.cutout());
        });
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // Block entity renderers
        event.registerBlockEntityRenderer(ModBlockEntities.INVERTED_EGG.get(), InvertedEggBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.VOID_CELL.get(), VoidCellBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.OSTERRA_CORE.get(), OsterraCoreBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.REDIRECTOR.get(), RedirectorBlockEntityRenderer::new);

        // Entity renderers
        event.registerEntityRenderer(ModEntities.FALLING_INVERTED_EGG.get(), FallingInvertedEggBlockEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.RISING_VOID_CELL.get(), RisingVoidCellEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.CATALYZER.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SUCTION.get(), SuctionParticle.Provider::new);
        event.registerSpriteSet(ModParticles.OSTERRA_RIPPLE.get(), OsterraRippleParticle.Provider::new);
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(
                    new ShaderInstance(event.getResourceProvider(), Chonk.identifier("unshaded_color"), DefaultVertexFormat.NEW_ENTITY),
                    ModRenderTypes::setUnshadedColorShader
            );

            event.registerShader(
                    new ShaderInstance(event.getResourceProvider(), Chonk.identifier("unshaded_texture"), DefaultVertexFormat.NEW_ENTITY),
                    ModRenderTypes::setUnshadedTextureShader
            );

            event.registerShader(
                    new ShaderInstance(event.getResourceProvider(), Chonk.identifier("unshaded_repalette"), DefaultVertexFormat.NEW_ENTITY),
                    ModRenderTypes::setUnshadedRepaletteShader
            );

            event.registerShader(
                    new ShaderInstance(event.getResourceProvider(), Chonk.identifier("creation"), DefaultVertexFormat.NEW_ENTITY),
                    ModRenderTypes::setCreationShader
            );

            event.registerShader(
                    new ShaderInstance(event.getResourceProvider(), Chonk.identifier("mouth"), DefaultVertexFormat.NEW_ENTITY),
                    ModRenderTypes::setMouthShader
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to register Paradise shaders", e);
        }
    }

}
