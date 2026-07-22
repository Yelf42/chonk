package com.yelf42.chonk.client.renderer.blockentity;

import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.blocks.InvertedEggBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class InvertedEggBlockEntityRenderer extends GeoBlockRenderer<InvertedEggBlockEntity> {
    public InvertedEggBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new DefaultedBlockGeoModel<>(Chonk.identifier("inverted_egg")));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
