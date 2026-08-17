package com.yelf42.chonk.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.yelf42.chonk.Chonk;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.SurfaceRuleData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class ChonkGenerator {

    private final RandomState randomState;
    private final LevelHeightAccessor heightAccessor;
    private final net.minecraft.core.Registry<Biome> biomeRegistry;
    private final NoiseGeneratorSettings settings;
    private final int yLevel;
    private final SurfaceRules.RuleSource surfaceRules;
    private final BlockState defaultFill;
    private final Set<Holder<Biome>> biomes;

    private final RandomSource random;

    private static final DensityFunctions.BeardifierOrMarker NO_BEARDIFIER =
        new DensityFunctions.BeardifierOrMarker() {
            @Override
            public double compute(DensityFunction.FunctionContext context) {return 0.0;}

            @Override
            public double minValue() {return 0.0;}

            @Override
            public double maxValue() {return 0.0;}
    };

    private static final Aquifer.FluidPicker NO_FLUID = (x, y, z) -> new Aquifer.FluidStatus(Integer.MIN_VALUE, Blocks.AIR.defaultBlockState());

    public ChonkGenerator(
            RegistryAccess registryAccess,
            ResourceKey<NoiseGeneratorSettings> settings,
            int yLevel,
            int minBuildHeight,
            int totalBuildHeight,
            SurfaceRules.RuleSource surfaceRules,
            BlockState defaultFill,
            Set<Holder<Biome>> biomes
    ) {
        this.heightAccessor = new LevelHeightAccessor() {
            @Override
            public int getHeight() {
                return totalBuildHeight;
            }

            @Override
            public int getMinBuildHeight() {
                return minBuildHeight;
            }
        };

        this.biomeRegistry =
                registryAccess.registryOrThrow(Registries.BIOME);

        this.randomState = RandomState.create(
                registryAccess.asGetterLookup(),
                settings,
                1337
        );

        this.settings =
                registryAccess
                        .lookupOrThrow(Registries.NOISE_SETTINGS)
                        .getOrThrow(settings)
                        .value();

        this.yLevel = yLevel;

        this.surfaceRules = surfaceRules;

        this.defaultFill = defaultFill;

        this.biomes = biomes;

        this.random = RandomSource.create();
    }

    public Holder<Biome> selectBiome(Queue<Holder<Biome>> recentBiomes, int maxRecent) {
        List<Holder<Biome>> candidates = this.biomes.stream()
                .filter(biome -> !recentBiomes.contains(biome))
                .toList();

        if (candidates.isEmpty()) {
            candidates = List.copyOf(this.biomes);
        }

        Holder<Biome> chosen = candidates.get(this.random.nextInt(candidates.size()));

        recentBiomes.add(chosen);
        while (recentBiomes.size() > maxRecent) {
            recentBiomes.poll();
        }

        return chosen;
    }

    public CompletableFuture<GeneratedChonk> generateAsync(
            ServerLevel level,
            Holder<Biome> biome,
            BlockPos placementOrigin,
            int cube,
            ChonkInitializerType initializer,
            Executor executor
    ) {
        return CompletableFuture.supplyAsync(() -> doGenerate(level, biome, placementOrigin, cube, initializer), executor);
    }

    private GeneratedChonk doGenerate(ServerLevel level, Holder<Biome> biome, BlockPos placementOrigin, int cube, ChonkInitializerType initializer) {
        long seed = level.getRandom().nextLong();
        int originX = level.getRandom().nextInt(0, Integer.MAX_VALUE >> 2) - (Integer.MAX_VALUE >> 4);
        int originZ = level.getRandom().nextInt(0, Integer.MAX_VALUE >> 2) - (Integer.MAX_VALUE >> 4);
        int originY = this.yLevel;
        BlockPos scaffoldOrigin = new BlockPos(originX, originY, originZ);
        ChunkPos chunkPos = new ChunkPos(originX >> 4, originZ >> 4);

        ProtoChunk chunk = new ProtoChunk(chunkPos, UpgradeData.EMPTY, heightAccessor, biomeRegistry, null);

        FastNoiseLite fastNoiseLite = new FastNoiseLite();
        fastNoiseLite.SetSeed((int) (seed % 50000));
        initializer.populateChonk(chunk, scaffoldOrigin, cube, this.defaultFill, fastNoiseLite);

        chunk.getOrCreateHeightmapUnprimed(Types.WORLD_SURFACE_WG);
        Heightmap.primeHeightmaps(chunk, EnumSet.of(Types.WORLD_SURFACE_WG));

        BiomeManager biomeManager = new BiomeManager((x, y, z) -> biome, 0L);

        NoiseChunk noiseChunk = NoiseChunk.forChunk(
                chunk, randomState, NO_BEARDIFIER, this.settings, NO_FLUID, Blender.empty()
        );

        randomState.surfaceSystem().buildSurface(
                randomState,
                biomeManager,
                biomeRegistry,
                false,
                new WorldGenerationContext(level.getChunkSource().getGenerator(), heightAccessor),
                chunk,
                noiseChunk,
                this.surfaceRules
        );

        BlockPos featureOrigin = new BlockPos(
                chunkPos.getMinBlockX(),
                originY,
                chunkPos.getMinBlockZ()
        );
        ChonkFeatureDecorator.decorateChunkByStep(level, level.getChunkSource().getGenerator(), chunk, biome, seed, featureOrigin);

        List<GeneratedChonk.PlacedBlock> blocks = new ArrayList<>(cube * cube * (cube + 1));
        for (int x = 0; x < cube; x++) {
            for (int y = 0; y < cube; y++) {
                for (int z = 0; z < cube; z++) {
                    BlockState state = chunk.getBlockState(new BlockPos(originX + x, originY + y, originZ + z));

                    //if (state.isAir()) continue;

                    // Ignore indestructible blocks
                    if (state.getDestroySpeed(null, null) < 0.0f) continue;

                    // Try to remove fluids from block, else ignore
                    if (!Chonk.CONFIG.fluidCreation && !state.getFluidState().isEmpty()) {
                        if (!state.hasProperty(BlockStateProperties.WATERLOGGED)) continue;
                        state = state.setValue(BlockStateProperties.WATERLOGGED, false);
                    }

                    blocks.add(new GeneratedChonk.PlacedBlock(new BlockPos(x, y, z), state));
                }
            }
        }

        // Add 1 layer on top, for snow and plants etc
        for (int x = 0; x < cube; x++) {
            for (int z = 0; z < cube; z++) {
                BlockState state = chunk.getBlockState(new BlockPos(originX + x, originY + cube, originZ + z));

                if (state.blocksMotion() || state.isAir()) continue;
                if (!(state.getBlock() instanceof BushBlock) && !(state.getBlock() instanceof SnowLayerBlock)) continue;
                if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER) continue;

                // Ignore indestructible blocks
                if (state.getDestroySpeed(null, null) < 0.0f) continue;

                // Try to remove fluids from block, else ignore
                if (!Chonk.CONFIG.fluidCreation && !state.getFluidState().isEmpty()) {
                    if (!state.hasProperty(BlockStateProperties.WATERLOGGED)) continue;
                    state = state.setValue(BlockStateProperties.WATERLOGGED, false);
                }

                blocks.add(new GeneratedChonk.PlacedBlock(new BlockPos(x, cube, z), state));
            }
        }

        return new GeneratedChonk(placementOrigin, spiralOrder(blocks, cube));
    }

    private static List<GeneratedChonk.PlacedBlock> spiralOrder(List<GeneratedChonk.PlacedBlock> blocks, int cube) {
        double center = (cube - 1) / 2.0;

        Comparator<GeneratedChonk.PlacedBlock> byDistance = Comparator.comparingDouble(b -> {
            double dx = b.relative().getX() - center;
            double dy = b.relative().getY() - center;
            double dz = b.relative().getZ() - center;
            return dx * dx + dy * dy + dz * dz;
        });
        Comparator<GeneratedChonk.PlacedBlock> byAngle = Comparator.comparingDouble(b -> {
            double dx = b.relative().getX() - center;
            double dz = b.relative().getZ() - center;
            return Math.atan2(dz, dx);
        });

        List<GeneratedChonk.PlacedBlock> sorted = new ArrayList<>(blocks);
        sorted.sort(byDistance.thenComparing(byAngle));
        return sorted;
    }

    public record GeneratedChonk(BlockPos placementOrigin, List<PlacedBlock> blocks) {

        public record PlacedBlock(BlockPos relative, BlockState state) {
            public static final Codec<PlacedBlock> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    BlockPos.CODEC.fieldOf("pos").forGetter(PlacedBlock::relative),
                    BlockState.CODEC.fieldOf("state").forGetter(PlacedBlock::state)
            ).apply(instance, PlacedBlock::new));
        }

        public static final Codec<GeneratedChonk> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockPos.CODEC.fieldOf("origin").forGetter(GeneratedChonk::placementOrigin),
                PlacedBlock.CODEC.listOf().fieldOf("blocks").forGetter(GeneratedChonk::blocks)
        ).apply(instance, GeneratedChonk::new));
    }

}