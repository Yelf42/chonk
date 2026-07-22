package com.yelf42.chonk.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class ChonkGenerationTask {

    private enum Phase { GENERATING, PLACING, DONE }

    private final CompletableFuture<ChonkGenerator.GeneratedChonk> future;
    private Phase phase = Phase.GENERATING;
    private ChonkGenerator.GeneratedChonk result;
    private int cursor = 0;

    public ChonkGenerationTask(
            ChonkGenerator generator,
            ServerLevel level,
            Holder<Biome> biome,
            BlockPos placementOrigin,
            ChonkInitializerType initializer,
            Executor executor
    ) {
        this.future = generator.generateAsync(level, biome, placementOrigin, initializer, executor);
    }

    public boolean isDone() {
        return phase == Phase.DONE;
    }

    public boolean isGenerated() {
        return phase != Phase.GENERATING;
    }

    public void tick(ServerLevel level, int blocksPerTick) {
        if (phase == Phase.GENERATING) {
            if (!future.isDone()) return;
            result = future.join();
            phase = Phase.PLACING;
        }

        if (phase == Phase.PLACING) {
            var blocks = result.blocks();
            int end = Math.min(cursor + blocksPerTick, blocks.size());
            for (int i = cursor; i < end; i++) {
                ChonkGenerator.GeneratedChonk.PlacedBlock placed = blocks.get(i);
                level.setBlock(result.placementOrigin().offset(placed.relative()), placed.state(), 3);
            }
            cursor = end;
            if (cursor >= blocks.size()) {
                phase = Phase.DONE;
            }
        }
    }
}
