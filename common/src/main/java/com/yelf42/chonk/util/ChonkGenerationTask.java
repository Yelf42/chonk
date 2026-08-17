package com.yelf42.chonk.util;

import com.yelf42.chonk.Chonk;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class ChonkGenerationTask {

    private enum Phase { GENERATING, PLACING, DONE }

    @Nullable
    private final CompletableFuture<ChonkGenerator.GeneratedChonk> future;
    private Phase phase;
    @Nullable
    private ChonkGenerator.GeneratedChonk result;
    private int cursor;
    private double carry;
    private int generatingCooldown = 0;

    public ChonkGenerationTask(
            ChonkGenerator generator,
            ServerLevel level,
            Holder<Biome> biome,
            BlockPos placementOrigin,
            int cube,
            ChonkInitializerType initializer,
            Executor executor
    ) {
        Chonk.LOGGER.info("Starting new ChonkGenerationTask with {}", biome.getRegisteredName());
        this.future = generator.generateAsync(level, biome, placementOrigin, cube, initializer, executor);
        this.phase = Phase.GENERATING;
        this.cursor = 0;
        this.carry = 0.0;
        this.generatingCooldown = cube * Chonk.CONFIG.minGenerationTime;
    }

    // Create from previous data (post restart)
    // Discards generation, only continues with placing
    private ChonkGenerationTask(ChonkGenerator.GeneratedChonk result, int cursor, double carry) {
        this.future = null;
        this.result = result;
        this.cursor = Math.min(cursor, result.blocks().size());
        this.carry = carry;
        this.phase = this.cursor >= result.blocks().size() ? Phase.DONE : Phase.PLACING;
    }

    public boolean isDone() {
        return phase == Phase.DONE;
    }

    public boolean isGenerated() {
        return phase != Phase.GENERATING;
    }

    public double getProgress() {
        if (result == null) return 0.0;
        int total = result.blocks().size();
        return total == 0 ? 1.0 : (double) cursor / total;
    }

    public int getPlacedCount() {
        return cursor;
    }

    public int getTotalCount() {
        return result == null ? 0 : result.blocks().size();
    }

    public void tick(ServerLevel level, double blocksPerTick) {
        if (generatingCooldown > 0) {
            generatingCooldown--;
            if (generatingCooldown <= 0) Chonk.LOGGER.info("taskCooldown over"); // TODO placeholder
        }

        if (phase == Phase.GENERATING) {
            if (future == null || !future.isDone()) return;
            try {
                result = future.join();
            } catch (Exception e) {
                Chonk.LOGGER.error("Chonk generation failed: ", e);
                phase = Phase.DONE;
                return;
            }
            phase = Phase.PLACING;
        }

        if (phase == Phase.PLACING) {
            carry += blocksPerTick;
            int toPlace = (int) Math.floor(carry);
            carry -= toPlace;

            var blocks = result.blocks();
            int end = Math.min(cursor + toPlace, blocks.size());
            for (int i = cursor; i < end; i++) {
                ChonkGenerator.GeneratedChonk.PlacedBlock placed = blocks.get(i);
                BlockState replacing = level.getBlockState(result.placementOrigin().offset(placed.relative()));
                if (replacing.isAir() || replacing.canBeReplaced()) {
                    level.setBlock(result.placementOrigin().offset(placed.relative()), placed.state(), 18);
                }
            }
            cursor = end;
            if (cursor >= blocks.size()) {
                phase = Phase.DONE;
            }
        }
    }

    public CompoundTag save(CompoundTag tag) {
        if (result != null) {
            ChonkGenerator.GeneratedChonk.CODEC.encodeStart(NbtOps.INSTANCE, result)
                    .resultOrPartial(error -> Chonk.LOGGER.error("Failed to save GeneratedChonk: {}", error))
                    .ifPresent(encoded -> tag.put("chonk", encoded));
            tag.putInt("cursor", cursor);
            tag.putDouble("carry", carry);
        }
        return tag;
    }

    public static Optional<ChonkGenerationTask> load(CompoundTag tag) {
        if (!tag.contains("chonk")) {
            return Optional.empty();
        }
        return ChonkGenerator.GeneratedChonk.CODEC.parse(NbtOps.INSTANCE, tag.get("chonk"))
                .resultOrPartial(error -> Chonk.LOGGER.error("Failed to load GeneratedChonk: {}", error))
                .map(chonk -> new ChonkGenerationTask(chonk, tag.getInt("cursor"), tag.getDouble("carry")));
    }
}