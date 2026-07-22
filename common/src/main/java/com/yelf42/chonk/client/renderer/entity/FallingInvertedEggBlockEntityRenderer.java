package com.yelf42.chonk.client.renderer.entity;

import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.entities.FallingInvertedEggBlockEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class FallingInvertedEggBlockEntityRenderer extends GeoEntityRenderer<FallingInvertedEggBlockEntity> {

    public FallingInvertedEggBlockEntityRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DefaultedBlockGeoModel<>(Chonk.identifier("inverted_egg")));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

}
