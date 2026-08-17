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

    @Comment("")
    @Comment("-------------------------------")
    @Comment("")
    @Comment("Minimum number of ticks for Osterra to generate?")
    @Comment("Scales with Osterra size")
    @Comment("20 ticks is 1 second")
    @Comment("Note: This does not affect time to open mouth or time to place")
    @IntegerRange(min=0, max = 1200)
    public int minGenerationTime = 8;

    @Comment("")
    @Comment("-------------------------------")
    @Comment("")
    @Comment("Cooldown time between Osterra generations?")
    @IntegerRange(min=0, max = 65536)
    public int generationCooldown = 200;

    @Comment("")
    @Comment("-------------------------------")
    @Comment("")
    @Comment("Radius of Redirector range?")
    @Comment("Note: decreasing below 64 will not improve performance")
    @Comment("Increasing above 64 can decrease performance")
    @IntegerRange(min=16, max = 256)
    public int redirectorRadius = 64;

    public FeatureConfig featureConfig = new FeatureConfig();
    public static class FeatureConfig implements Section {
        @Comment("Config settings for number of attempts to place each feature type")
        @Comment("Default values have been chosen to avoid fluids and maximise interesting generation")
        @Comment("The order here is the order steps are taken in-game (cannot be changed by rearranging)")
        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("Number of of INJECTION steps")
        @Comment("These are the extra PlacedFeatures defined in data/chonk/tags/worldgen/placed_feature/chonk_injection.json")
        @Comment("Injected features don't strip conditionals, so you can include RarityFilter to modify individual feature odds to place")
        @Comment("This does also mean certain filters could prevent placement, so it is recommended to make your own Placed/ConfiguredFeatures")
        @IntegerRange(min=0, max = 16)
        public int injectionSteps = 3;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("Number of of RAW_GENERATION steps")
        @Comment("Vanilla uses this for end island generation")
        @IntegerRange(min=0, max = 16)
        public int rawGenerationSteps = 0;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("Number of of LAKES steps")
        @Comment("Vanilla uses this for lava lake generation")
        @IntegerRange(min=0, max = 16)
        public int lakesSteps = 0;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("Number of of LOCAL_MODIFICATIONS steps")
        @Comment("Vanilla uses this for iceberg and geode generation")
        @IntegerRange(min=0, max = 16)
        public int localModificationSteps = 1;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("Number of of UNDERGROUND_ORES steps")
        @Comment("Vanilla uses this for overworld ore generation")
        @IntegerRange(min=0, max = 16)
        public int undergroundOreSteps = 8;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("Number of of UNDERGROUND_DECORATION steps")
        @Comment("Vanilla uses this for nether decoration generation, and cave biome decorations")
        @IntegerRange(min=0, max = 16)
        public int undergroundDecorationSteps = 8;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("Number of of FLUID_SPRINGS steps")
        @Comment("Vanilla uses this for flowing water/lava")
        @IntegerRange(min=0, max = 16)
        public int fluidSpringsSteps = 0;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("Number of of VEGETAL_DECORATION steps")
        @Comment("Vanilla uses this for plants n stuff")
        @IntegerRange(min=0, max = 16)
        public int vegetalDecorationSteps = 8;

        @Comment("")
        @Comment("-------------------------------")
        @Comment("")
        @Comment("Number of of TOP_LAYER_MODIFICATION steps")
        @Comment("Vanilla uses this for icy surfaces")
        @IntegerRange(min=0, max = 16)
        public int topLayerModificationSteps = 1;
    }

}
