package com.yelf42.chonk.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.yelf42.chonk.blocks.RedirectorBlockEntity;
import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Position;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaterniondc;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class RedirectorBlockEntityRenderer implements BlockEntityRenderer<RedirectorBlockEntity> {

    public static final ItemStack DISPLAY_ITEM = new ItemStack(Items.ENDER_PEARL);
    private static final ModelPart CUBE_MODEL = createCubeModel();

    private final BlockEntityRenderDispatcher entityRenderDispatcher;

    public RedirectorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.entityRenderDispatcher = context.getBlockEntityRenderDispatcher();
    }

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
    public void render(RedirectorBlockEntity blockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j) {
        poseStack.pushPose();

        poseStack.translate(0.5, 0.5, 0.5);

        poseStack.pushPose();
        poseStack.scale(-0.99f, -0.99f, -0.99f);
        VertexConsumer consumer = multiBufferSource.getBuffer(RenderType.endPortal());
        CUBE_MODEL.render(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();

        Quaternionf orientation = calculateOrientation(new Quaternionf(), blockEntity);
        poseStack.mulPose(orientation);
        poseStack.scale(0.6f, 0.6f, 0.6f);

        Minecraft mc = Minecraft.getInstance();
        mc.getItemRenderer().renderStatic(
                DISPLAY_ITEM,
                ItemDisplayContext.NONE,
                LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                multiBufferSource,
                blockEntity.getLevel(),
                0
        );

        poseStack.popPose();
    }

    // TODO test in sable
    private Quaternionf calculateOrientation(Quaternionf quaternion, BlockEntity t) {
        Vec3 cameraPos = this.entityRenderDispatcher.camera.getPosition().add(0, 1, 0);

        Position tPos = t.getBlockPos().getBottomCenter().add(0, 1.5, 0);
        Position pos = SableCompanion.INSTANCE.projectOutOfSubLevel(t.getLevel(), tPos);
        SubLevelAccess subLevelAccess = SableCompanion.INSTANCE.getContaining(t);

        double dx = cameraPos.x() - pos.x();
        double dy = cameraPos.y() - pos.y();
        double dz = cameraPos.z() - pos.z();

        double worldYaw = Math.atan2(dx, dz);

        double horizontalDist = Math.sqrt(dx * dx + dz * dz);
        double worldPitch = Math.atan2(dy, horizontalDist);

        double localYaw = worldYaw;
        double localPitch = worldPitch;

        if (subLevelAccess != null) {
            Quaterniondc subLevelOrientation = subLevelAccess.logicalPose().orientation();
            Vector3d subLevelEuler = subLevelOrientation.getEulerAnglesYXZ(new Vector3d());
            double subLevelYaw = subLevelEuler.y();
            double subLevelPitch = subLevelEuler.x();

            localYaw = worldYaw - subLevelYaw;
            localPitch = worldPitch - subLevelPitch;
        }

        return quaternion.rotateY((float) localYaw).rotateX((float) -localPitch);
    }
}
