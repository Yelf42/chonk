package com.yelf42.chonk.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.yelf42.chonk.blocks.VoidCellBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class VoidCellBlockEntityRenderer implements BlockEntityRenderer<VoidCellBlockEntity> {

    // TODO better texture
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("chonk", "textures/block/void_cell_roots.png");

    private static final float CROSS_HALF_WIDTH = (float) (Math.sqrt(2) / 2);
    private static final int TOTAL_PAIRS = 24;
    private static final int FADE_START_LAYER = 4;

    public VoidCellBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(VoidCellBlockEntity blockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight, int packedOverlay) {
        //Chonk.LOGGER.info("tick: " + (blockEntity != null));
        voidCellRenderRoots(poseStack, multiBufferSource, packedOverlay, 1.0f);
    }

    public static void voidCellRenderRoots(PoseStack poseStack, MultiBufferSource multiBufferSource, int packedOverlay, float globalAlpha) {
        int pairs = TOTAL_PAIRS;
        poseStack.pushPose();
        poseStack.translate(0.5, -0.75, 0.5);
        VertexConsumer consumer = multiBufferSource.getBuffer(RenderType.entityTranslucent(TEXTURE));

        for (int layer = 0; layer < pairs; layer++) {
            poseStack.pushPose();

            poseStack.translate(0, 0.5 - layer, 0);
            renderCross(poseStack, consumer, packedOverlay, globalAlpha, layer, pairs);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static void renderCross(PoseStack poseStack, VertexConsumer consumer, int overlay, float globalAlpha, int layer, int totalPairs) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(45));
        addDoubleSidedQuad(poseStack, consumer, overlay, globalAlpha, layer, totalPairs);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(135));
        addDoubleSidedQuad(poseStack, consumer, overlay, globalAlpha, layer, totalPairs);
        poseStack.popPose();
    }

    private static void addDoubleSidedQuad(PoseStack poseStack, VertexConsumer consumer, int overlay, float globalAlpha, int layer, int totalPairs) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();

        quad(mat, pose, consumer, overlay, globalAlpha, layer, totalPairs);
    }

    private static void quad(Matrix4f mat, PoseStack.Pose pose, VertexConsumer consumer, int overlay, float globalAlpha, int layer, int totalPairs) {
        float h = CROSS_HALF_WIDTH;
        float alpha = (fadeAlpha(layer, totalPairs) / 4.0f) * globalAlpha;

        consumer.addVertex(mat, -h, -0.5f, 0.0f).setColor(1.0f, 1.0f, 1.0f, alpha).setUv(0f, 1f).setOverlay(overlay).setLight(1).setNormal(pose, 0, 0, 1.0f);
        consumer.addVertex(mat,  h, -0.5f, 0.0f).setColor(1.0f, 1.0f, 1.0f, alpha).setUv(1f, 1f).setOverlay(overlay).setLight(1).setNormal(pose, 0, 0, 1.0f);
        consumer.addVertex(mat,  h,  0.5f, 0.0f).setColor(1.0f, 1.0f, 1.0f, alpha).setUv(1f, 0f).setOverlay(overlay).setLight(1).setNormal(pose, 0, 0, 1.0f);
        consumer.addVertex(mat, -h,  0.5f, 0.0f).setColor(1.0f, 1.0f, 1.0f, alpha).setUv(0f, 0f).setOverlay(overlay).setLight(1).setNormal(pose, 0, 0, 1.0f);

    }

    private static float fadeAlpha(int layer, int totalPairs) {
        if (layer <= FADE_START_LAYER) {
            return 1.0f;
        }
        float t = (layer - FADE_START_LAYER) / (float) (totalPairs - FADE_START_LAYER);
        return Math.clamp(1.0f - t, 0.0f, 1.0f);
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
