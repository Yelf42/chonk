package com.yelf42.chonk.client.renderer.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yelf42.chonk.client.renderer.blockentity.VoidCellBlockEntityRenderer;
import com.yelf42.chonk.entities.RisingVoidCellEntity;
import com.yelf42.chonk.registry.ModBlocks;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class RisingVoidCellEntityRenderer extends EntityRenderer<RisingVoidCellEntity> {

    private static final float FADE_IN_SECONDS = 4.0f;
    private final BlockRenderDispatcher dispatcher;

    public RisingVoidCellEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.dispatcher = context.getBlockRenderDispatcher();
    }

    public void render(RisingVoidCellEntity voidCellEntity, float f, float partialTick, PoseStack poseStack, MultiBufferSource multiBufferSource, int i) {
        BlockState blockState = ModBlocks.VOID_CELL.get().defaultBlockState();
        Level level = voidCellEntity.level();
        if (blockState != level.getBlockState(voidCellEntity.blockPosition())) {

            float ageInTicks = voidCellEntity.tickCount + partialTick;
            float alpha = Math.clamp(ageInTicks / (FADE_IN_SECONDS * 20.0f), 0.0f, 1.0f);

            poseStack.pushPose();
            poseStack.translate(-0.5, 0.0, -0.5);
            VoidCellBlockEntityRenderer.voidCellRenderRoots(poseStack, multiBufferSource, OverlayTexture.NO_OVERLAY, alpha);
            poseStack.popPose();

            poseStack.pushPose();
            BlockPos blockPos = BlockPos.containing(voidCellEntity.getX(), voidCellEntity.getBoundingBox().maxY, voidCellEntity.getZ());
            poseStack.translate(-0.5, 0.0, -0.5);
            RenderType moveBlockType = RenderType.translucentMovingBlock();
            VertexConsumer buffer = multiBufferSource.getBuffer(moveBlockType);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha);
            this.dispatcher.getModelRenderer().tesselateBlock(
                    level,
                    this.dispatcher.getBlockModel(blockState),
                    blockState,
                    blockPos,
                    poseStack,
                    buffer,
                    false,
                    RandomSource.create(),
                    0,
                    OverlayTexture.NO_OVERLAY
            );
            if (multiBufferSource instanceof MultiBufferSource.BufferSource bufferSource) {
                bufferSource.endBatch(moveBlockType);
            }
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            poseStack.popPose();
        }
    }

    public ResourceLocation getTextureLocation(RisingVoidCellEntity voidCellEntity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public boolean shouldRender(RisingVoidCellEntity entity, Frustum frustum, double d, double e, double f) {
        return entity.shouldRender(d, e, f);
    }
}
