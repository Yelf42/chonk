package com.yelf42.chonk.config;

import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.blocks.OsterraCoreBlockEntity;
import dev.ryanhcode.sable.companion.SableCompanion;
import it.unimi.dsi.fastutil.longs.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

// TODO test sable
public class RedirectorSavedData extends SavedData {
    private static final String ID = "chonk_redirector_locations";

    private static final int CELL_SHIFT = 6; // 64 block cell size
    private final Long2ObjectMap<LongSet> grid = new Long2ObjectOpenHashMap<>();
    private final LongSet subLevelLocations = new LongOpenHashSet();

    public static RedirectorSavedData getOrCreate(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(
                        RedirectorSavedData::new,
                        RedirectorSavedData::load,
                        DataFixTypes.LEVEL
                ),
                ID
        );
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        LongList all = new LongArrayList();
        for (LongSet bucket : grid.values()) {
            all.addAll(bucket);
        }
        tag.putLongArray("locations", all.toLongArray());

        tag.putLongArray("subLevelLocations", subLevelLocations.toLongArray());
        return tag;
    }

    public static RedirectorSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        RedirectorSavedData data = new RedirectorSavedData();
        for (long packed : tag.getLongArray("locations")) {
            data.grid.computeIfAbsent(cellKey(BlockPos.of(packed)), k -> new LongOpenHashSet()).add(packed);
        }

        for (long loc : tag.getLongArray("subLevelLocations")) {
            data.subLevelLocations.add(loc);
        }
        return data;
    }

    /// API

    public void add(ServerLevel level, BlockPos pos) {
        if (SableCompanion.INSTANCE.isInPlotGrid(level, pos)) {
            if (subLevelLocations.add(pos.asLong())) setDirty();
            return;
        }
        if (grid.computeIfAbsent(cellKey(pos), k -> new LongOpenHashSet()).add(pos.asLong())) {
            setDirty();

            OsterraSavedData osterraSavedData = OsterraSavedData.getOrCreate(level);
            long radiusSq = (long) Chonk.CONFIG.redirectorRadius * Chonk.CONFIG.redirectorRadius;
            for (BlockPos osterraPos : osterraSavedData.getLocations()) {
                if (level.getBlockEntity(osterraPos) instanceof OsterraCoreBlockEntity osterraCore) {
                    BlockPos closestRedirector = osterraCore.getClosestRedirector();
                    Chonk.LOGGER.info("currentClosestRedirector: " + closestRedirector);
                    double distSq = (Vec3.atCenterOf(pos)).distanceToSqr((Vec3.atCenterOf(osterraPos)));
                    if (distSq <= radiusSq) {
                        if (closestRedirector == null) {
                            osterraCore.setClosestRedirector(pos);
                            Chonk.LOGGER.info("setClosestRedirector: " + pos);
                            return;
                        } else {
                            double currDistSq = (Vec3.atCenterOf(closestRedirector)).distanceToSqr((Vec3.atCenterOf(osterraPos)));
                            if (currDistSq > distSq) {
                                osterraCore.setClosestRedirector(pos);
                                return;
                            }
                        }
                    }

                } else {
                    osterraSavedData.remove(osterraPos);
                }
            }
        }
    }

    public void remove(ServerLevel level, BlockPos pos) {
        if (subLevelLocations.remove(pos.asLong())) {
            setDirty();
            return;
        }
        long key = cellKey(pos);
        LongSet bucket = grid.get(key);
        if (bucket != null && bucket.remove(pos.asLong())) {
            if (bucket.isEmpty()) grid.remove(key);
            setDirty();
        }
    }

    public @Nullable BlockPos getNearby(ServerLevel level, BlockPos pos) {
        Vec3 globalQuery = SableCompanion.INSTANCE.projectOutOfSubLevel(level, (Position) Vec3.atCenterOf(pos));
        long radiusSq = (long) Chonk.CONFIG.redirectorRadius * Chonk.CONFIG.redirectorRadius;
        BlockPos closest = null;
        double closestDistSq = Double.MAX_VALUE;

        int cellRadius = (Chonk.CONFIG.redirectorRadius >> CELL_SHIFT) + 1;
        int cx = Mth.floor(globalQuery.x) >> CELL_SHIFT;
        int cy = Mth.floor(globalQuery.y) >> CELL_SHIFT;
        int cz = Mth.floor(globalQuery.z) >> CELL_SHIFT;

        for (int dx = -cellRadius; dx <= cellRadius; dx++)
            for (int dy = -cellRadius; dy <= cellRadius; dy++)
                for (int dz = -cellRadius; dz <= cellRadius; dz++) {
                    LongSet bucket = grid.get(cellKeyFromCell(cx + dx, cy + dy, cz + dz));
                    if (bucket == null) continue;
                    for (long packed : bucket) {
                        BlockPos candidate = BlockPos.of(packed);
                        double distSq = globalQuery.distanceToSqr(Vec3.atCenterOf(candidate));
                        if (distSq <= radiusSq && distSq < closestDistSq) {
                            closestDistSq = distSq;
                            closest = candidate;
                        }
                    }
                }

        for (long packed : subLevelLocations) {
            BlockPos candidate = BlockPos.of(packed);
            Vec3 candidateGlobal = SableCompanion.INSTANCE.projectOutOfSubLevel(level, (Position) Vec3.atCenterOf(candidate));
            double distSq = globalQuery.distanceToSqr(candidateGlobal);
            if (distSq <= radiusSq && distSq < closestDistSq) {
                closestDistSq = distSq;
                closest = candidate;
            }
        }
        return closest;
    }

    public @Nullable BlockPos getStaticNearby(ServerLevel level, BlockPos pos) {
        Vec3 globalQuery = SableCompanion.INSTANCE.projectOutOfSubLevel(level, (Position) Vec3.atCenterOf(pos));
        long radiusSq = (long) Chonk.CONFIG.redirectorRadius * Chonk.CONFIG.redirectorRadius;
        BlockPos closest = null;
        double closestDistSq = Double.MAX_VALUE;

        int cellRadius = (Chonk.CONFIG.redirectorRadius >> CELL_SHIFT) + 1;
        int cx = Mth.floor(globalQuery.x) >> CELL_SHIFT;
        int cy = Mth.floor(globalQuery.y) >> CELL_SHIFT;
        int cz = Mth.floor(globalQuery.z) >> CELL_SHIFT;

        for (int dx = -cellRadius; dx <= cellRadius; dx++)
            for (int dy = -cellRadius; dy <= cellRadius; dy++)
                for (int dz = -cellRadius; dz <= cellRadius; dz++) {
                    LongSet bucket = grid.get(cellKeyFromCell(cx + dx, cy + dy, cz + dz));
                    if (bucket == null) continue;
                    for (long packed : bucket) {
                        BlockPos candidate = BlockPos.of(packed);
                        double distSq = globalQuery.distanceToSqr(Vec3.atCenterOf(candidate));
                        if (distSq <= radiusSq && distSq < closestDistSq) {
                            closestDistSq = distSq;
                            closest = candidate;
                        }
                    }
                }
        return closest;
    }

    private static long cellKey(BlockPos pos) {
        return cellKeyFromCell(pos.getX() >> CELL_SHIFT, pos.getY() >> CELL_SHIFT, pos.getZ() >> CELL_SHIFT);
    }

    private static long cellKeyFromCell(int cx, int cy, int cz) {
        return BlockPos.asLong(cx, cy, cz);
    }
}
