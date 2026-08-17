package com.yelf42.chonk.features;

import com.mojang.serialization.Codec;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public class VoidBubbleFeatureConfiguration implements FeatureConfiguration {

    public static final Codec<VoidBubbleFeatureConfiguration> CODEC = IntProvider.codec(0, 256).fieldOf("radius").xmap(VoidBubbleFeatureConfiguration::new, VoidBubbleFeatureConfiguration::radius).codec();
    private final IntProvider radius;

    public VoidBubbleFeatureConfiguration(int i) {
        this.radius = ConstantInt.of(i);
    }

    public VoidBubbleFeatureConfiguration(IntProvider intProvider) {
        this.radius = intProvider;
    }

    public IntProvider radius() {
        return this.radius;
    }
}
