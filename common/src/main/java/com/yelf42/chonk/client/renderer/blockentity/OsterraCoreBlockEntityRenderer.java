package com.yelf42.chonk.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yelf42.chonk.blocks.OsterraCoreBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.joml.AxisAngle4f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class OsterraCoreBlockEntityRenderer implements BlockEntityRenderer<OsterraCoreBlockEntity> {

    public OsterraCoreBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(OsterraCoreBlockEntity blockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j) {
        poseStack.pushPose();
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(new Quaternionf(-0.7071068, 0, 0, 0.7071068));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        VertexConsumer consumer = multiBufferSource.getBuffer(RenderType.endPortal());
        quad(mat, pose, consumer, j, blockEntity.getRadius());
        poseStack.popPose();
    }

    private static void quad(Matrix4f mat, PoseStack.Pose pose, VertexConsumer consumer, int overlay, int radius) {
        float h = (radius - 0.5f);
        float alpha = 1.0f;

        consumer.addVertex(mat, -h, -h, 0.0f).setColor(1.0f, 1.0f, 1.0f, alpha).setUv(0f, 1f).setOverlay(overlay).setLight(1).setNormal(pose, 0, 0, 1.0f);
        consumer.addVertex(mat,  h, -h, 0.0f).setColor(1.0f, 1.0f, 1.0f, alpha).setUv(1f, 1f).setOverlay(overlay).setLight(1).setNormal(pose, 0, 0, 1.0f);
        consumer.addVertex(mat,  h,  h, 0.0f).setColor(1.0f, 1.0f, 1.0f, alpha).setUv(1f, 0f).setOverlay(overlay).setLight(1).setNormal(pose, 0, 0, 1.0f);
        consumer.addVertex(mat, -h,  h, 0.0f).setColor(1.0f, 1.0f, 1.0f, alpha).setUv(0f, 0f).setOverlay(overlay).setLight(1).setNormal(pose, 0, 0, 1.0f);

    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
