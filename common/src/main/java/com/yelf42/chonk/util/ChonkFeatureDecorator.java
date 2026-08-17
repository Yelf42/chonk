package com.yelf42.chonk.util;

import com.yelf42.chonk.Chonk;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.levelgen.placement.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ChonkFeatureDecorator {

    public static final TagKey<PlacedFeature> INJECTION = TagKey.create(Registries.PLACED_FEATURE, Chonk.identifier( "chonk_injection"));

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

        // Injected features
        injectionRunStep(level, s, Chonk.CONFIG.featureConfig.injectionSteps);

        // End islands
        forceRunStep(GenerationStep.Decoration.RAW_GENERATION, s, Chonk.CONFIG.featureConfig.rawGenerationSteps);

        // Lava lakes
        forceRunStep(GenerationStep.Decoration.LAKES, s, Chonk.CONFIG.featureConfig.lakesSteps);

        // Icebergs / Geodes
        forceRunStep(GenerationStep.Decoration.LOCAL_MODIFICATIONS, s, Chonk.CONFIG.featureConfig.localModificationSteps);

        forceRunStep(GenerationStep.Decoration.UNDERGROUND_ORES, s, Chonk.CONFIG.featureConfig.undergroundOreSteps);
        forceRunStep(GenerationStep.Decoration.UNDERGROUND_DECORATION, s, Chonk.CONFIG.featureConfig.undergroundDecorationSteps);

        forceRunStep(GenerationStep.Decoration.FLUID_SPRINGS, s, Chonk.CONFIG.featureConfig.fluidSpringsSteps);

        forceRunStep(GenerationStep.Decoration.VEGETAL_DECORATION, s, Chonk.CONFIG.featureConfig.vegetalDecorationSteps);

        // Ice surfaces
        forceRunStep(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, s, Chonk.CONFIG.featureConfig.topLayerModificationSteps);

    }

    private static void injectionRunStep(ServerLevel level, Session s, int n) {
        if (n <= 0) return;

        List<Holder<PlacedFeature>> stepFeatures = getInjectionFeatures(level);

        List<Holder<PlacedFeature>> workItems = new ArrayList<>(stepFeatures.size() * n);
        for (Holder<PlacedFeature> placedFeature : stepFeatures) {
            for (int i = 0; i < n; i++) {
                workItems.add(placedFeature);
            }
        }
        for (int i = workItems.size() - 1; i > 0; i--) {
            int j = s.random.nextInt(i + 1);
            Collections.swap(workItems, i, j);
        }

        int index = 0;
        for (Holder<PlacedFeature> placedFeature : workItems) {
            s.random.setFeatureSeed(s.decorationSeed, index++, 0);
            try {
                //Chonk.LOGGER.info("Attempting feature: " + placedFeature.getRegisteredName());
                if (placedFeature.value().placeWithBiomeCheck(s.genLevel, s.generator, s.random, s.origin)) {
                    //Chonk.LOGGER.info(" - PLACED feature: " + placedFeature.getRegisteredName());
                }
            } catch (Exception e) {
                //String fullStackTrace = Arrays.toString(e.getStackTrace());
                Chonk.LOGGER.error("Chonk failed to place INJECTION feature " + placedFeature.getRegisteredName() + "\n" + e);
            }
            s.regenerateDecorationSeed();
        }
    }

    private static void forceRunStep(GenerationStep.Decoration step, Session s, int n) {
        if (n <= 0) return;

        int ordinal = step.ordinal();
        if (ordinal >= s.featuresByStep.size()) return;

        HolderSet<PlacedFeature> stepFeatures = s.featuresByStep.get(ordinal);

        List<Holder<PlacedFeature>> workItems = new ArrayList<>(stepFeatures.size() * n);
        for (Holder<PlacedFeature> placedFeature : stepFeatures) {
            for (int i = 0; i < n; i++) {
                workItems.add(placedFeature);
            }
        }
        for (int i = workItems.size() - 1; i > 0; i--) {
            int j = s.random.nextInt(i + 1);
            Collections.swap(workItems, i, j);
        }

        int index = 0;
        for (Holder<PlacedFeature> placedFeature : workItems) {
            s.random.setFeatureSeed(s.decorationSeed, index++, ordinal);
            PlacedFeature forced = filterConditionals(placedFeature.value());
            try {
                //Chonk.LOGGER.info("Attempting feature: " + placedFeature.getRegisteredName());
                if (forced.placeWithBiomeCheck(s.genLevel, s.generator, s.random, s.origin)) {
                    //Chonk.LOGGER.info(" - PLACED feature: " + placedFeature.getRegisteredName());
                }
            } catch (Exception e) {
                //String fullStackTrace = Arrays.toString(e.getStackTrace());
                Chonk.LOGGER.error("Chonk failed to force-place " + step + " feature " + placedFeature.getRegisteredName() + "\n" + e);
            }
            s.regenerateDecorationSeed();
        }
    }

    private static PlacedFeature filterConditionals(PlacedFeature original) {
        List<PlacementModifier> filtered = original.placement().stream()
                .filter(modifier ->
                        !(modifier instanceof RarityFilter)
                                //&& !(modifier instanceof HeightmapPlacement)
                                //&& !(modifier instanceof CountPlacement)
                                //&& !(modifier instanceof NoiseBasedCountPlacement)
                                //&& !(modifier instanceof NoiseThresholdCountPlacement)
                                && !(modifier instanceof BiomeFilter)
                                //&& !(modifier instanceof InSquarePlacement)
                )
                .map(modifier -> {
                    if (modifier instanceof HeightRangePlacement) {
                        return HeightRangePlacement.of(UniformHeight.of(VerticalAnchor.BOTTOM, VerticalAnchor.TOP));
                    }

                    return modifier;
                })
                .toList();
        return new PlacedFeature(original.feature(), filtered);
    }

    public static List<Holder<PlacedFeature>> getInjectionFeatures(ServerLevel level) {
        return level.registryAccess()
                .registry(Registries.PLACED_FEATURE)
                .flatMap(registry -> registry.getTag(INJECTION))
                .map(tagSet -> tagSet.stream().toList())
                .orElse(Collections.emptyList());
    }
}