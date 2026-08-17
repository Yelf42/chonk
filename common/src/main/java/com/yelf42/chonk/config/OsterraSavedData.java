package com.yelf42.chonk.config;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;

// Stores the location of OsterraCoreBlock's
// Use to find Osterra to link teleportation attractor to
public class OsterraSavedData extends SavedData {
    private static final String ID = "chonk_osterra_locations";

    private final Set<BlockPos> locations = new HashSet<>();

    public static OsterraSavedData getOrCreate(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(
                        OsterraSavedData::new,
                        OsterraSavedData::load,
                        DataFixTypes.LEVEL
                ),
                ID
        );
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag locationsTag = new ListTag();
        for (BlockPos pos : locations) {
            CompoundTag posTag = new CompoundTag();
            posTag.putIntArray("pos", new int[]{pos.getX(),pos.getY(),pos.getZ()});
            locationsTag.add(posTag);
        }
        tag.put("locations", locationsTag);

        return tag;
    }

    public static OsterraSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        OsterraSavedData osterraSavedData = new OsterraSavedData();

        ListTag locationsTag = tag.getList("locations", Tag.TAG_COMPOUND);
        for (int i = 0; i < locationsTag.size(); i++) {
            CompoundTag posTag = locationsTag.getCompound(i);
            int[] xyz = posTag.getIntArray("pos");
            osterraSavedData.locations.add(new BlockPos(xyz[0], xyz[1], xyz[2]));
        }

        return osterraSavedData;
    }

    ///  API

    public void add(BlockPos pos) {
        if (locations.add(pos)) {
            setDirty();
        }
    }

    public void remove(BlockPos pos) {
        if (locations.remove(pos)) {
            setDirty();
        }
    }

    public List<BlockPos> getNearby(BlockPos pos, int radius) {
        List<BlockPos> nearby = new ArrayList<>();
        for (BlockPos location : locations) {
            if (location.distManhattan(pos) <= radius) nearby.add(location);
        }
        return nearby;
    }

    public Set<BlockPos> getLocations() {
        return locations;
    }

}
