package com.yelf42.chonk.config;

import folk.sisby.kaleido.api.WrappedConfig;
import folk.sisby.kaleido.lib.quiltconfig.api.annotations.Comment;
import folk.sisby.kaleido.lib.quiltconfig.api.annotations.FloatRange;
import folk.sisby.kaleido.lib.quiltconfig.api.annotations.IntegerRange;

public class ChonkConfig extends WrappedConfig {

    @Comment("Multiply VoidCell requirements?")
    @FloatRange(min=0.5, max=Float.MAX_VALUE)
    public float voidCellMultiplier = 1.0f;

    @Comment("")
    @Comment("-------------------------------")
    @Comment("")
    @Comment("Should Osterra create fluids?")
    @Comment("Turn this on if you want a challenge lol")
    @Comment("Note: Waterlogged blocks will attempt to place without water")
    public boolean fluidCreation = false;

    public FeatureConfig featureConfig = new FeatureConfig();
    public static class FeatureConfig implements Section {
        @Comment("Config settings for number of attempts to place each feature type")
        @Comment("Default values have been chosen to avoid fluids and maximise interesting generation")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("# of RAW_GENERATION steps")
        @Comment("Vanilla uses this for end island generation")
        @IntegerRange(min=0, max = 16)
        public int rawGenerationSteps = 0;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("# of LAKES steps")
        @Comment("Vanilla uses this for lava lake generation")
        @IntegerRange(min=0, max = 16)
        public int lakesSteps = 0;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("# of LOCAL_MODIFICATIONS steps")
        @Comment("Vanilla uses this for iceberg and geode generation")
        @IntegerRange(min=0, max = 16)
        public int localModificationSteps = 1;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("# of UNDERGROUND_ORES steps")
        @Comment("Vanilla uses this for overworld ore generation")
        @IntegerRange(min=0, max = 16)
        public int undergroundOreSteps = 8;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("# of UNDERGROUND_DECORATION steps")
        @Comment("Vanilla uses this for nether decoration generation, and cave biome decorations")
        @IntegerRange(min=0, max = 16)
        public int undergroundDecorationSteps = 8;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("# of FLUID_SPRINGS steps")
        @Comment("Vanilla uses this for flowing water/lava")
        @IntegerRange(min=0, max = 16)
        public int fluidSpringsSteps = 0;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("# of VEGETAL_DECORATION steps")
        @Comment("Vanilla uses this for plants n stuff")
        @IntegerRange(min=0, max = 16)
        public int vegetalDecorationSteps = 8;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("# of TOP_LAYER_MODIFICATION steps")
        @Comment("Vanilla uses this for icy surfaces")
        @IntegerRange(min=0, max = 16)
        public int topLayerModificationSteps = 1;
    }

}
