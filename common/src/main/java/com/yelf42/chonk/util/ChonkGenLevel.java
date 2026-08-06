package com.yelf42.chonk.util;

import com.yelf42.chonk.Chonk;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraft.world.ticks.WorldGenTickAccess;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ChonkGenLevel implements WorldGenLevel {

    private final ServerLevel level;
    private final ChunkPos centerPos;
    private final Map<ChunkPos, ChunkAccess> chunks;
    private final Holder<Biome> biome;
    private final long seed;
    private final LevelData levelData;
    private final RandomSource random;
    private final DimensionType dimensionType;
    private final BiomeManager biomeManager;
    private final WorldGenTickAccess<Block> blockTicks;
    private final WorldGenTickAccess<Fluid> fluidTicks;
    private final AtomicLong subTickCount = new AtomicLong();
    private final LevelHeightAccessor heightAccessor;

    @Nullable
    private Supplier<String> currentlyGenerating;

    public ChonkGenLevel(ServerLevel level, ChunkAccess centerChunk, Holder<Biome> biome) {
        this.level = level;
        this.centerPos = centerChunk.getPos();
        this.biome = biome;

        this.heightAccessor = new LevelHeightAccessor() {
            @Override public int getHeight() { return centerChunk.getHeight(); }
            @Override public int getMinBuildHeight() { return centerChunk.getMinBuildHeight(); }
        };
        Registry<Biome> biomeRegistry = level.registryAccess().registryOrThrow(Registries.BIOME);

        this.chunks = new HashMap<>(9);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                ChunkPos pos = new ChunkPos(centerPos.x + dx, centerPos.z + dz);
                if (dx == 0 && dz == 0) {
                    this.chunks.put(pos, centerChunk);
                } else {
                    this.chunks.put(pos, buildPaddingChunk(pos, heightAccessor, biomeRegistry));
                }
            }
        }

        this.blockTicks = new WorldGenTickAccess<>(pos -> resolveOrCenter(pos).getBlockTicks());
        this.fluidTicks = new WorldGenTickAccess<>(pos -> resolveOrCenter(pos).getFluidTicks());

        this.seed = level.getSeed();
        this.levelData = level.getLevelData();
        this.random = level.getChunkSource().randomState()
                .getOrCreateRandomFactory(ResourceLocation.fromNamespaceAndPath("chonk", "gen_level_random"))
                .at(this.centerPos.getWorldPosition());
        this.dimensionType = level.dimensionType();
        // TODO this.dimensionType = level.registryAccess().registryOrThrow(Registries.DIMENSION_TYPE).get(BuiltinDimensionTypes.NETHER);
        this.biomeManager = new BiomeManager((x, y, z) -> this.biome, BiomeManager.obfuscateSeed(this.seed));
    }

    private static ChunkAccess buildPaddingChunk(ChunkPos pos, LevelHeightAccessor heightAccessor, Registry<Biome> biomeRegistry) {
        ProtoChunk padding = new ProtoChunk(pos, UpgradeData.EMPTY, heightAccessor, biomeRegistry, null);
        padding.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        Heightmap.primeHeightmaps(padding, EnumSet.of(Heightmap.Types.WORLD_SURFACE_WG));
        return padding;
    }

    private boolean inRange(int sectionX, int sectionZ) {
        return Math.abs(sectionX - this.centerPos.x) <= 1 && Math.abs(sectionZ - this.centerPos.z) <= 1;
    }

    private ChunkAccess resolveOrCenter(BlockPos pos) {
        ChunkAccess c = getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        return c != null ? c : this.chunks.get(this.centerPos);
    }

    @Override
    public void setCurrentlyGenerating(@Nullable Supplier<String> supplier) {
        this.currentlyGenerating = supplier;
    }

    @Nullable
    @Override
    public ChunkAccess getChunk(int i, int j) {
        return getChunk(i, j, ChunkStatus.EMPTY, false);
    }

    @Nullable
    @Override
    public ChunkAccess getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        if (!inRange(i, j)) return null;
        return this.chunks.get(new ChunkPos(i, j));
    }

    @Override
    public boolean hasChunk(int i, int j) {
        return inRange(i, j);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        ChunkAccess c = getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        return c != null ? c.getBlockState(pos) : Blocks.AIR.defaultBlockState();
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        ChunkAccess c = getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        return c != null ? c.getFluidState(pos) : Blocks.AIR.defaultBlockState().getFluidState();
    }

    @Nullable
    @Override
    public Player getNearestPlayer(double x, double y, double z, double range, Predicate<Entity> predicate) {
        return null;
    }

    @Override
    public int getSkyDarken() {
        return 0;
    }

    @Override
    public BiomeManager getBiomeManager() {
        return this.biomeManager;
    }

    @Override
    public Holder<Biome> getUncachedNoiseBiome(int i, int j, int k) {
        return this.biome;
    }

    @Override
    public float getShade(Direction direction, boolean bl) {
        return 1.0F;
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return this.level.getLightEngine();
    }

    @Override
    public boolean destroyBlock(BlockPos pos, boolean drop, @Nullable Entity entity, int recursionLeft) {
        BlockState state = getBlockState(pos);
        if (state.isAir()) return false;
        return setBlock(pos, Blocks.AIR.defaultBlockState(), 3, recursionLeft);
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        ChunkAccess c = getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        return c != null ? c.getBlockEntity(pos) : null;
    }

    @Override
    public boolean ensureCanWrite(BlockPos pos) {
        return inRange(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    @Override
    public boolean setBlock(BlockPos pos, BlockState state, int flags, int recursionLeft) {
        if (!ensureCanWrite(pos)) return false;

        ChunkAccess c = getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        if (c == null) return false; // shouldn't happen given ensureCanWrite just passed, but stay defensive

        BlockState old = c.setBlockState(pos, state, false);
        if (old != null) {
            this.level.onBlockStateChange(pos, old, state);
        }

        if (state.hasBlockEntity()) {
            if (c.getPersistedStatus().getChunkType() == ChunkType.LEVELCHUNK) {
                BlockEntity be = ((EntityBlock) state.getBlock()).newBlockEntity(pos, state);
                if (be != null) c.setBlockEntity(be);
                else c.removeBlockEntity(pos);
            }
        } else if (old != null && old.hasBlockEntity()) {
            c.removeBlockEntity(pos);
        }

        if (state.hasPostProcess(this, pos)) {
            c.markPosForPostprocessing(pos);
        }
        return true;
    }

    @Override
    public boolean addFreshEntity(Entity entity) {
        return false;
//        int i = SectionPos.blockToSectionCoord(entity.getBlockX());
//        int j = SectionPos.blockToSectionCoord(entity.getBlockZ());
//        ChunkAccess c = getChunk(i, j, ChunkStatus.EMPTY, false);
//        if (c != null) {
//            c.addEntity(entity);
//            return true;
//        }
//        return false;
    }

    @Override
    public boolean removeBlock(BlockPos pos, boolean move) {
        return setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    @Override
    public WorldBorder getWorldBorder() {
        return this.level.getWorldBorder();
    }

    @Override
    public boolean isClientSide() {
        return false;
    }

    @Deprecated
    @Override
    public ServerLevel getLevel() {
        return this.level;
    }

    @Override
    public RegistryAccess registryAccess() {
        return this.level.registryAccess();
    }

    @Override
    public FeatureFlagSet enabledFeatures() {
        return this.level.enabledFeatures();
    }

    @Override
    public LevelData getLevelData() {
        return this.levelData;
    }

    @Override
    public DifficultyInstance getCurrentDifficultyAt(BlockPos pos) {
        return new DifficultyInstance(this.level.getDifficulty(), this.level.getDayTime(), 0L, this.level.getMoonBrightness());
    }

    @Nullable
    @Override
    public MinecraftServer getServer() {
        return this.level.getServer();
    }

    @Override
    public ChunkSource getChunkSource() {
        return this.level.getChunkSource();
    }

    @Override
    public long getSeed() {
        return this.seed;
    }

    @Override
    public LevelTickAccess<Block> getBlockTicks() {
        return this.blockTicks;
    }

    @Override
    public LevelTickAccess<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }

    @Override
    public int getSeaLevel() {
        return this.level.getSeaLevel();
    }

    @Override
    public RandomSource getRandom() {
        return this.random;
    }

    @Override
    public int getHeight(Heightmap.Types types, int x, int z) {
        if (types.equals(Heightmap.Types.OCEAN_FLOOR_WG)) {
            // Bit hacky, but helps and doesn't affect much
            return 512;
        }
        ChunkAccess c = getChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z));
        return c != null ? c.getHeight(types, x & 15, z & 15) + 1
                : this.level.getMinBuildHeight();
    }

    @Override
    public void playSound(@Nullable Player player, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch) {}

    @Override
    public void addParticle(ParticleOptions options, double x, double y, double z, double vx, double vy, double vz) {}

    @Override
    public void levelEvent(@Nullable Player player, int type, BlockPos pos, int data) {}

    @Override
    public void gameEvent(Holder<GameEvent> event, Vec3 pos, GameEvent.Context context) {}

    @Override
    public DimensionType dimensionType() {
        return this.dimensionType;
    }

    @Override
    public boolean isStateAtPosition(BlockPos pos, Predicate<BlockState> predicate) {
        return predicate.test(getBlockState(pos));
    }

    @Override
    public boolean isFluidAtPosition(BlockPos pos, Predicate<FluidState> predicate) {
        return predicate.test(getFluidState(pos));
    }

    @Override
    public <T extends Entity> List<T> getEntities(EntityTypeTest<Entity, T> test, AABB box, Predicate<? super T> predicate) {
        return Collections.emptyList();
    }

    @Override
    public List<Entity> getEntities(@Nullable Entity except, AABB box, @Nullable Predicate<? super Entity> predicate) {
        return Collections.emptyList();
    }

    @Override
    public List<Player> players() {
        return Collections.emptyList();
    }

    @Override
    public int getMinBuildHeight() {
        return this.heightAccessor.getMinBuildHeight();
    }

    @Override
    public int getHeight() {
        return this.heightAccessor.getHeight();
    }

    @Override
    public long nextSubTickCount() {
        return this.subTickCount.getAndIncrement();
    }
}