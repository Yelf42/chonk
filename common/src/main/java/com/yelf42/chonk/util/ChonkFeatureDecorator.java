package com.yelf42.chonk.util;

import com.yelf42.chonk.Chonk;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;

// TODO seems to have an issue where it generates a stripe of features only?
public final class ChonkFeatureDecorator {

    private ChonkFeatureDecorator() {}

    private static class Session {
        final ChonkGenLevel genLevel;
        final ChunkGenerator generator;
        final List<HolderSet<PlacedFeature>> featuresByStep;
        final WorldgenRandom random;
        final BlockPos origin;

        long decorationSeed;

        Session(
                ChonkGenLevel genLevel,
                ChunkGenerator generator,
                List<HolderSet<PlacedFeature>> featuresByStep,
                WorldgenRandom random,
                long decorationSeed,
                BlockPos origin
        ) {
            this.genLevel = genLevel;
            this.generator = generator;
            this.featuresByStep = featuresByStep;
            this.random = random;
            this.decorationSeed = decorationSeed;
            this.origin = origin;
        }

        public void regenerateDecorationSeed() {
            this.decorationSeed = random.setDecorationSeed(this.decorationSeed, origin.getX(), origin.getZ());
        }
    }

    public static void decorateChunkByStep(
            ServerLevel level,
            ChunkGenerator generator,
            ChunkAccess protoChunk,
            Holder<Biome> biome,
            long seed,
            BlockPos origin
    ) {
        List<HolderSet<PlacedFeature>> featuresByStep = biome.value().getGenerationSettings().features();
        ChonkGenLevel genLevel = new ChonkGenLevel(level, protoChunk, biome);

        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
        long decorationSeed = random.setDecorationSeed(seed, origin.getX(), origin.getZ());

        Session s = new Session(genLevel, generator, featuresByStep, random, decorationSeed, origin);

        runStep(GenerationStep.Decoration.RAW_GENERATION, s);
        //runStep(GenerationStep.Decoration.LAKES, s);
        runStep(GenerationStep.Decoration.LOCAL_MODIFICATIONS, s);
        repeatRunStep(GenerationStep.Decoration.UNDERGROUND_ORES, s, 8);
        runStep(GenerationStep.Decoration.UNDERGROUND_DECORATION, s);
        //runStep(GenerationStep.Decoration.FLUID_SPRINGS, s);
        runStep(GenerationStep.Decoration.VEGETAL_DECORATION, s);
        runStep(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, s);
    }

    private static void runStep(GenerationStep.Decoration step, Session s) {
        int ordinal = step.ordinal();
        if (ordinal >= s.featuresByStep.size()) return;

        HolderSet<PlacedFeature> stepFeatures = s.featuresByStep.get(ordinal);
        int index = 0;
        for (Holder<PlacedFeature> placedFeature : stepFeatures) {
            s.random.setFeatureSeed(s.decorationSeed, index++, ordinal);
            try {
                placedFeature.value().placeWithBiomeCheck(s.genLevel, s.generator, s.random, s.origin);
            } catch (Exception e) {
                Chonk.LOGGER.error("Chonk failed to place " + step + " feature");
            }
        }
    }

    private static void repeatRunStep(GenerationStep.Decoration step, Session s, int n) {
        for (int i = 0; i < n; i++) {
            runStep(step, s);
            s.regenerateDecorationSeed();
        }
    }
}