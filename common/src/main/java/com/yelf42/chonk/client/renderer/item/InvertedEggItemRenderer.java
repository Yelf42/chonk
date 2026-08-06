package com.yelf42.chonk.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.items.InvertedEggItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class InvertedEggItemRenderer extends GeoItemRenderer<InvertedEggItem> {

    public InvertedEggItemRenderer() {
        super(new DefaultedBlockGeoModel<>(Chonk.identifier("inverted_egg")));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    protected void renderInGui(ItemDisplayContext transformType, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, float partialTick) {
        poseStack.pushPose();
        poseStack.translate(0f, -0.5f, 0f);
        super.renderInGui(transformType, poseStack, bufferSource, packedLight, packedOverlay, partialTick);
        poseStack.popPose();
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext transformType, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        switch (transformType) {
            case FIRST_PERSON_RIGHT_HAND -> {
                poseStack.scale(0.5f, 0.5f, 0.5f);
                poseStack.translate(0.8f, 0.0f, 0f);
            }
            case FIRST_PERSON_LEFT_HAND, GROUND -> {
                poseStack.scale(0.5f, 0.5f, 0.5f);
            }
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> {
                poseStack.scale(0.5f, 0.5f, 0.5f);
                poseStack.translate(0.5f, 0.3f, 0.8f);
            }
            case FIXED -> {
                poseStack.translate(0f, -0.5f, 0f);
            }
        }

        super.renderByItem(stack, transformType, poseStack, bufferSource, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
