package com.yelf42.chonk.mixin;

import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.util.ChonkGenerator;
import com.yelf42.chonk.util.ChonkGeneratorProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.SurfaceRuleData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.SurfaceRules;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;
import java.util.stream.Collectors;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements ChonkGeneratorProvider {

    @Shadow
    @Final
    private Map<ResourceKey<Level>, ServerLevel> levels;

    @Shadow
    public abstract RegistryAccess.Frozen registryAccess();

    @Shadow
    @Final
    private RandomSource random;

    @Unique
    Map<ResourceKey<Level>, ChonkGenerator> chonk$levelsToChonkGenerators = new HashMap<>();

    @Unique
    List<Pair<ResourceKey<Level>, Integer>> chonk$levelWeights = new ArrayList<>();
    @Unique
    int chonk$totalWeight = 0;
    @Unique
    private Optional<ResourceKey<Level>> chonk$pickWeightedLevel() {
        List<WeightedEntry.Wrapper<ResourceKey<Level>>> wrapped = chonk$levelWeights.stream()
                .map(pair -> WeightedEntry.wrap(pair.getLeft(), pair.getRight()))
                .toList();

        return WeightedRandom.getRandomItem(this.random, wrapped, chonk$totalWeight)
                .map(WeightedEntry.Wrapper::data);
    }

    @Inject(method = "prepareLevels", at = @At("TAIL"))
    private void createChonkGenerators(ChunkProgressListener chunkProgressListener, CallbackInfo ci) {
        try {
            List<Map.Entry<ResourceKey<Level>, ServerLevel>> filteredLevels = this.levels.entrySet()
                    .stream().filter(entry -> entry.getValue().dimension().location().getNamespace().equals("minecraft")
                            || entry.getValue().dimensionTypeRegistration().is(Chonk.DIMENSION_WHITELIST))
                    .toList();

            for (Map.Entry<ResourceKey<Level>, ServerLevel> entry : filteredLevels) {
                ServerLevel l = entry.getValue();
                ResourceKey<NoiseGeneratorSettings> noiseGeneratorSettingsResourceKey = (l.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator noiseBasedChunkGenerator) ?
                        noiseBasedChunkGenerator.generatorSettings().unwrapKey().orElse(NoiseGeneratorSettings.OVERWORLD) : NoiseGeneratorSettings.OVERWORLD;

                BlockState defaultBlockState = registryAccess().registry(Registries.NOISE_SETTINGS)
                        .flatMap(registry -> registry.getOptional(noiseGeneratorSettingsResourceKey))
                        .map(NoiseGeneratorSettings::defaultBlock)
                        .orElse(Blocks.STONE.defaultBlockState());

                SurfaceRules.RuleSource surfaceRules = registryAccess().registry(Registries.NOISE_SETTINGS)
                        .flatMap(registry -> registry.getOptional(noiseGeneratorSettingsResourceKey))
                        .map(NoiseGeneratorSettings::surfaceRule)
                        .orElse(SurfaceRuleData.overworldLike(false, false, false));

                Set<Holder<Biome>> biomes = l.getChunkSource().getGenerator().getBiomeSource().possibleBiomes()
                        .stream().filter((biomeHolder -> !biomeHolder.is(Chonk.BIOME_BLACKLIST))).collect(Collectors.toSet());

//                Chonk.LOGGER.info("level: {}, noiseGenSettings: {}, defaultBlock: {}",
//                        entry.getKey().location(),
//                        noiseGeneratorSettingsResourceKey.location(),
//                        defaultBlockState.getBlock());
//                Chonk.LOGGER.info("biomes: ");
//                for (Holder<Biome> biome : biomes) {
//                    Chonk.LOGGER.info(" - " + biome.getRegisteredName());
//                }

                chonk$levelWeights.add(Pair.of(entry.getKey(), biomes.size()));
                chonk$totalWeight += biomes.size();

                chonk$levelsToChonkGenerators.put(entry.getKey(),
                        new ChonkGenerator(
                                this.registryAccess(),
                                noiseGeneratorSettingsResourceKey,
                                chonk$handleSpecialYLevels(entry.getKey(), l.getMinBuildHeight(), l.getMaxBuildHeight()),
                                l.getMinBuildHeight(),
                                l.getLogicalHeight(),
                                chonk$handleSpecialSurfaceRules(entry.getKey(), surfaceRules),
                                defaultBlockState,
                                biomes
                        )
                );

            }
        } catch (Exception e) {
            Chonk.LOGGER.error("Failed to create one or more ChonkGenerator's");
        }
    }

    @Unique
    private int chonk$handleSpecialYLevels(ResourceKey<Level> levelKey, int min, int max) {
        if (levelKey == Level.OVERWORLD) {
            return 0;
        }
        return (max + min) / 4;
    }

    @Unique
    private SurfaceRules.RuleSource chonk$handleSpecialSurfaceRules(ResourceKey<Level> levelKey, SurfaceRules.RuleSource surfaceRules) {
        if (levelKey == Level.OVERWORLD) {
            return SurfaceRuleData.overworldLike(false, false, false);
        }
        return surfaceRules;
    }

    /// ChonkGeneratorProvider implementations

    @Override
    public Map<ResourceKey<Level>, ChonkGenerator> chonk$getGenerators() {
        return this.chonk$levelsToChonkGenerators;
    }

    @Override
    public @Nullable ChonkGenerator chonk$getGeneratorFromLevelKey(ResourceKey<Level> levelResourceKey) {
        return this.chonk$levelsToChonkGenerators.get(levelResourceKey);
    }

    @Override
    public ChonkGenerator chonk$getRandomGenerator() {
        return chonk$getGeneratorFromLevelKey(chonk$pickWeightedLevel().orElse(Level.OVERWORLD));
    }
}
