package com.yelf42.chonk.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.blocks.OsterraCoreBlockEntity;
import com.yelf42.chonk.client.ModRenderTypes;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

// TODO test multiple instances
public class OsterraCoreBlockEntityRenderer implements BlockEntityRenderer<OsterraCoreBlockEntity> {

    private static final ModelPart CUBE_MODEL = createCubeModel();
    private static final double BUFFER = Math.cbrt(2.0);
    private static final int OUTLINE_COLOR = Chonk.PALETTE[1];
    private static final ResourceLocation BEAM_TEXTURE = ResourceLocation.fromNamespaceAndPath("chonk", "textures/misc/flash_mono.png");

    public OsterraCoreBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    private static ModelPart createCubeModel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("cube",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-8, -8, -8, 16, 16, 16),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16).bakeRoot().getChild("cube");
    }

    @Override
    public void render(OsterraCoreBlockEntity core, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j) {
        int radius = core.getRadius();

        if (ModRenderTypes.mouthShader == null) return;
        renderMouthSurface(core, poseStack, multiBufferSource, radius);

        if (ModRenderTypes.unshadedColorShader == null
                || ModRenderTypes.unshadedRepaletteShader == null
                || ModRenderTypes.creationShader == null) return;

        if (core.getPlacementProgress() > 0) {
            double p = getLinearDropOff(core.getPlacementProgress());
            //double p = (core.getPlacementProgress());

            float time = (core.getLevel().getGameTime() + f) / 45.0f;

            poseStack.pushPose();

            double maxSize = core.getCubeSideLength() * BUFFER;
            double s = Math.pow(p, 1.0 / 2f);
            double tCurve = 1.0 - Math.pow(1.0 - s, 3f);
            float targetScale = (float) (maxSize * tCurve + 1);

            float displayed = core.getDisplayedScale();
            if (displayed < 0f) {
                displayed = targetScale;
            } else {
                displayed += (targetScale - displayed) * 0.2f;
            }
            core.setDisplayedScale(displayed);

            renderCubes(core, poseStack, multiBufferSource, displayed, time);
            renderCentralColumn(poseStack, multiBufferSource, radius + OsterraCoreBlockEntity.HEIGHT_OFFSET - 0.5f, displayed / 4f, time);
            renderFlashes(core, poseStack, multiBufferSource, displayed / 2f, time);

            poseStack.popPose();
        } else {
            core.setDisplayedScale(-1f);
        }

    }

    private static void renderCubes(OsterraCoreBlockEntity core, PoseStack poseStack, MultiBufferSource multiBufferSource, float displayed, float time) {
        poseStack.pushPose();

        poseStack.translate(0.5, core.getRadius() + OsterraCoreBlockEntity.HEIGHT_OFFSET - 0.5, 0.5);
        poseStack.scale(displayed, displayed, displayed);

        float wX = (1f/displayed) * (float) (1.3f * Math.sin(time));
        float wY = (1f/displayed) * (float) (1.3f * Math.cos(0.8f * time));
        float wZ = (1f/displayed) * (float) (1.3f * Math.sin(1.6f * time));

        poseStack.pushPose();
        poseStack.mulPose(new Quaternionf().rotateY(time).rotateZ(wX).rotateX(wY));
        renderCubeSurface(poseStack, multiBufferSource, ModRenderTypes.CREATION);
        poseStack.scale(-1.025f, -1.025f, -1.025f);
        renderCubeSurface(poseStack, multiBufferSource, ModRenderTypes.UNSHADED_COLOR, OUTLINE_COLOR);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.mulPose(new Quaternionf().rotateY((float) (Math.PI / 4.0) + time).rotateZ(wZ).rotateX(wX));
        renderCubeSurface(poseStack, multiBufferSource, ModRenderTypes.CREATION);
        poseStack.scale(-1.025f, -1.025f, -1.025f);
        renderCubeSurface(poseStack, multiBufferSource, ModRenderTypes.UNSHADED_COLOR, OUTLINE_COLOR);
        poseStack.popPose();

        poseStack.popPose();
    }

    private static void renderCubeSurface(PoseStack poseStack, MultiBufferSource multiBufferSource, RenderType renderType) {
        renderCubeSurface(poseStack, multiBufferSource, renderType, -1);
    }

    private static void renderCubeSurface(PoseStack poseStack, MultiBufferSource multiBufferSource, RenderType renderType, int color) {
        poseStack.pushPose();
        VertexConsumer consumer = multiBufferSource.getBuffer(renderType);
        CUBE_MODEL.render(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color);
        poseStack.popPose();
    }

    private static void renderMouthSurface(OsterraCoreBlockEntity core, PoseStack poseStack, MultiBufferSource multiBufferSource, int radius) {
        poseStack.pushPose();
        poseStack.translate(0.5f, 0.55f, 0.5f);
        poseStack.mulPose(new Quaternionf(-0.7071068, 0, 0, 0.7071068));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        VertexConsumer consumer = multiBufferSource.getBuffer(ModRenderTypes.MOUTH);
        float h = (radius - 0.5f);

        float width = (2.0f * radius - 1.0f) / 255.0f;

        consumer.addVertex(mat, -h, -h, 0.0f).setColor(width, 0.0f, 0.0f, 1.0f).setUv(0f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 0, 1.0f);
        consumer.addVertex(mat,  h, -h, 0.0f).setColor(width, 0.0f, 0.0f, 1.0f).setUv(1f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 0, 1.0f);
        consumer.addVertex(mat,  h,  h, 0.0f).setColor(width, 0.0f, 0.0f, 1.0f).setUv(1f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 0, 1.0f);
        consumer.addVertex(mat, -h,  h, 0.0f).setColor(width, 0.0f, 0.0f, 1.0f).setUv(0f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 0, 1.0f);

        poseStack.popPose();
    }

    private static void renderFlashes(OsterraCoreBlockEntity core, PoseStack poseStack, MultiBufferSource multiBufferSource, float length, float time) {
        poseStack.pushPose();

        poseStack.translate(0.5, (core.getRadius() + OsterraCoreBlockEntity.HEIGHT_OFFSET - 0.5), 0.5);

        int flashes = core.getRadius() * 3;
        float angleOffset = (float) (Math.TAU / flashes);
        for (int i = 0; i < flashes; i++) {
            poseStack.pushPose();

            Quaternionf rot = new Quaternionf().rotateX((float) ((Math.PI / 2.0) + 0.3 * Math.sin(2f * time + i))).rotateZ( angleOffset * i  - time / 2.0f).rotateY(time);

            poseStack.mulPose(rot);
            poseStack.translate(0, length, 0);
            poseStack.scale(length / 5f, length * 1.2f, length / 5f);

            renderColumn(poseStack, multiBufferSource, ModRenderTypes.UNSHADED_REPALETTE.apply(BEAM_TEXTURE), OUTLINE_COLOR);

            poseStack.scale(-1, -1, -1);
            Quaternionf rot2 = new Quaternionf().rotateX((float) Math.PI);

            poseStack.mulPose(rot2);
            renderColumn(poseStack, multiBufferSource, ModRenderTypes.UNSHADED_REPALETTE.apply(BEAM_TEXTURE), OUTLINE_COLOR);

            poseStack.scale(1.2f, 1.005f, 1.2f);
            renderColumn(poseStack, multiBufferSource, ModRenderTypes.UNSHADED_COLOR, OUTLINE_COLOR);

            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private static void renderCentralColumn(PoseStack poseStack, MultiBufferSource multiBufferSource, float length, float scale, float time) {
        poseStack.pushPose();


        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.scale(scale, 1, scale);
        poseStack.mulPose(new Quaternionf().rotateY(2f * time));

        int ringCount = 16;
        for (int i = 0; i < ringCount; i++) {
            poseStack.pushPose();
            float progress = (((time / 2f) + (i / 8f)) % 1f);
            poseStack.translate(0, progress * length, 0);
            poseStack.scale(1.1f, 0.3f, 1.1f);
            renderColumn(poseStack, multiBufferSource, ModRenderTypes.UNSHADED_COLOR, Chonk.PALETTE[Math.min((int) Math.floor((progress + 0.18) * Chonk.PALETTE.length), Chonk.PALETTE.length - 1)]);
            poseStack.popPose();
        }

        poseStack.scale(1, length, 1);
        renderColumn(poseStack, multiBufferSource, ModRenderTypes.UNSHADED_REPALETTE.apply(BEAM_TEXTURE), OUTLINE_COLOR);

        poseStack.popPose();
    }

    private static void renderColumn(PoseStack poseStack, MultiBufferSource multiBufferSource, RenderType renderType, int color) {
        poseStack.pushPose();
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(renderType);
        PoseStack.Pose pose = poseStack.last();
        renderQuad(pose, vertexConsumer, color,  0.5f, -0.5f, -0.5f, -0.5f);
        renderQuad(pose, vertexConsumer, color, -0.5f,  0.5f,  0.5f,  0.5f);
        renderQuad(pose, vertexConsumer, color,  0.5f,  0.5f,  0.5f, -0.5f);
        renderQuad(pose, vertexConsumer, color, -0.5f, -0.5f, -0.5f,  0.5f);
        poseStack.popPose();
    }

    private static void renderQuad(PoseStack.Pose pose, VertexConsumer vertexConsumer, int color, float x1, float z1, float x2, float z2) {
        vertexConsumer.addVertex(pose, x1, 1f, z1).setColor(color).setUv(0f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vertexConsumer.addVertex(pose, x1, 0f, z1).setColor(color).setUv(1f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vertexConsumer.addVertex(pose, x2, 0f, z2).setColor(color).setUv(1f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vertexConsumer.addVertex(pose, x2, 1f, z2).setColor(color).setUv(0f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    public static double getLinearDropOff(double x) {
        double x2  = x * x;
        double x4  = x2 * x2;
        double x5  = x4 * x;
        double x10 = x5 * x5;
        double x20 = x10 * x10;

        return x * (1.0 - x20);
    }
}
