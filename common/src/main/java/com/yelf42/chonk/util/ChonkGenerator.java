package com.yelf42.chonk.util;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.SurfaceRuleData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class ChonkGenerator {

    private final RandomState randomState;
    private final LevelHeightAccessor heightAccessor;
    private final net.minecraft.core.Registry<Biome> biomeRegistry;
    private final NoiseGeneratorSettings settings;

    private final int cube;

    private final FastNoiseLite fastNoiseLite;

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

    public ChonkGenerator(RegistryAccess registryAccess, int cube) {
        this.heightAccessor = new LevelHeightAccessor() {
            @Override
            public int getHeight() {
                return 384;
            }

            @Override
            public int getMinBuildHeight() {
                return -64;
            }
        };

        this.biomeRegistry =
                registryAccess.registryOrThrow(Registries.BIOME);

        this.randomState = RandomState.create(
                registryAccess.asGetterLookup(),
                NoiseGeneratorSettings.OVERWORLD,
                1337
        );

        this.settings =
                registryAccess
                        .lookupOrThrow(Registries.NOISE_SETTINGS)
                        .getOrThrow(NoiseGeneratorSettings.OVERWORLD)
                        .value();

        this.fastNoiseLite = new FastNoiseLite();

        this.cube = cube;
    }

    @Deprecated
    public void testGenerate(
            ServerLevel level,
            BlockPos placementOrigin,
            ResourceKey<Biome> biomeKey,
            int originY
    ) {
        int originX = level.getRandom().nextInt(0, Integer.MAX_VALUE >> 2) - (Integer.MAX_VALUE >> 4);
        int originZ = level.getRandom().nextInt(0, Integer.MAX_VALUE >> 2) - (Integer.MAX_VALUE >> 4);
        ChunkPos chunkPos = new ChunkPos(originX >> 4, originZ >> 4);
        ProtoChunk chunk =
                new ProtoChunk(
                        chunkPos,
                        UpgradeData.EMPTY,
                        heightAccessor,
                        biomeRegistry,
                        null
                );

        BlockPos origin = new BlockPos(originX, originY, originZ);
        ChonkInitializerType.WAVY.populateChonk(chunk, origin, this.cube, Blocks.STONE.defaultBlockState(), this.fastNoiseLite);

        chunk.getOrCreateHeightmapUnprimed(Types.WORLD_SURFACE_WG);
        chunk.getOrCreateHeightmapUnprimed(Types.OCEAN_FLOOR_WG);
        Heightmap.primeHeightmaps(chunk, EnumSet.of(Types.WORLD_SURFACE_WG, Types.OCEAN_FLOOR_WG));

        Holder<Biome> biome = biomeRegistry.getHolderOrThrow(biomeKey);
        BiomeManager biomeManager = new BiomeManager((x,y,z) -> biome, 0L);

        NoiseChunk noiseChunk =
                NoiseChunk.forChunk(
                        chunk,
                        randomState,
                        NO_BEARDIFIER,
                        this.settings,
                        NO_FLUID,
                        Blender.empty()
                );

        randomState.surfaceSystem().buildSurface(
                randomState,
                biomeManager,
                biomeRegistry,
                false,
                new WorldGenerationContext(
                        level.getChunkSource().getGenerator(),
                        heightAccessor
                ),
                chunk,
                noiseChunk,
                SurfaceRuleData.overworldLike(false, false, false)
        );

        ChonkFeatureDecorator.decorateChunkByStep(
                level,
                level.getChunkSource().getGenerator(),
                chunk,
                biome,
                1337,
                new BlockPos(originX, originY, originZ)
        );

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        this.iterateOverCube((x,y,z) -> {
            cursor.set(placementOrigin.getX() + x, placementOrigin.getY() + y, placementOrigin.getZ() + z);
            level.setBlock(cursor, chunk.getBlockState(new BlockPos(originX + x, originY + y, originZ + z)), 3);
        });
    }

    public CompletableFuture<GeneratedChonk> generateAsync(
            ServerLevel level,
            Holder<Biome> biome,
            BlockPos placementOrigin,
            ChonkInitializerType initializer,
            Executor executor
    ) {
        return CompletableFuture.supplyAsync(() -> doGenerate(level, biome, placementOrigin, initializer), executor);
    }

    private GeneratedChonk doGenerate(ServerLevel level, Holder<Biome> biome, BlockPos placementOrigin, ChonkInitializerType initializer) {
        long seed = level.getRandom().nextLong();
        int originX = level.getRandom().nextInt(0, Integer.MAX_VALUE >> 2) - (Integer.MAX_VALUE >> 4);
        int originZ = level.getRandom().nextInt(0, Integer.MAX_VALUE >> 2) - (Integer.MAX_VALUE >> 4);
        int originY = placementOrigin.getY();
        BlockPos scaffoldOrigin = new BlockPos(originX, originY, originZ);
        ChunkPos chunkPos = new ChunkPos(originX >> 4, originZ >> 4);

        ProtoChunk chunk = new ProtoChunk(chunkPos, UpgradeData.EMPTY, heightAccessor, biomeRegistry, null);

        FastNoiseLite fastNoiseLite = new FastNoiseLite();
        fastNoiseLite.SetSeed((int) (seed % 50000));
        initializer.populateChonk(chunk, scaffoldOrigin, cube, Blocks.STONE.defaultBlockState(), fastNoiseLite);

        chunk.getOrCreateHeightmapUnprimed(Types.WORLD_SURFACE_WG);
        chunk.getOrCreateHeightmapUnprimed(Types.OCEAN_FLOOR_WG);
        Heightmap.primeHeightmaps(chunk, EnumSet.of(Types.WORLD_SURFACE_WG, Types.OCEAN_FLOOR_WG));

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
                SurfaceRuleData.overworldLike(false, false, false)
        );

        ChonkFeatureDecorator.decorateChunkByStep(level, level.getChunkSource().getGenerator(), chunk, biome, seed, scaffoldOrigin);

        List<GeneratedChonk.PlacedBlock> blocks = new ArrayList<>(cube * cube * cube);
        for (int x = 0; x < cube; x++) {
            for (int y = 0; y < cube; y++) {
                for (int z = 0; z < cube; z++) {
                    BlockState state = chunk.getBlockState(new BlockPos(originX + x, originY + y, originZ + z));
                    blocks.add(new GeneratedChonk.PlacedBlock(new BlockPos(x, y, z), state));
                }
            }
        }

        return new GeneratedChonk(placementOrigin, blocks);
    }

    @FunctionalInterface
    public interface CubeOperation {
        void modify(int x, int y, int z);
    }

    private void iterateOverCube(CubeOperation operation) {
        for (int x = 0; x < this.cube; x++) {
            for (int y = 0; y < this.cube; y++) {
                for (int z = 0; z < this.cube; z++) {
                    operation.modify(x,y,z);
                }
            }
        }
    }

    public record GeneratedChonk(BlockPos placementOrigin, List<PlacedBlock> blocks) {
        public record PlacedBlock(BlockPos relative, BlockState state) {}
    }

}