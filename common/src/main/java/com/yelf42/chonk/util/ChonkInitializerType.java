package com.yelf42.chonk.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.phys.Vec3;

interface ChonkInitializer {
    void populateChonk(ProtoChunk chunk, BlockPos origin, int cube, BlockState filler, FastNoiseLite fastNoiseLite);
}

public enum ChonkInitializerType implements ChonkInitializer {

    PERLIN(ChonkInitializerType::perlin),
    WAVY(ChonkInitializerType::wavy),
    SPIKY(ChonkInitializerType::spiky),
    CHECKER(ChonkInitializerType::checker), // TODO placeholder testing
    HOLLOW(ChonkInitializerType::hollow);

    private final ChonkInitializer delegate;

    ChonkInitializerType(ChonkInitializer delegate) {
        this.delegate = delegate;
    }

    @Override
    public void populateChonk(ProtoChunk chunk, BlockPos origin, int cube, BlockState filler, FastNoiseLite fastNoiseLite) {
        delegate.populateChonk(chunk, origin, cube, filler, fastNoiseLite);
    }

    private static void perlin(ProtoChunk chunk, BlockPos origin, int cube, BlockState filler, FastNoiseLite fastNoiseLite) {
        float scale = 10f;
        for (int x = 0; x < cube; x++) {
            for (int y = 0; y < cube; y++) {
                for (int z = 0; z < cube; z++) {
                    float noiseVal = fastNoiseLite.GetNoise((x * scale), (y * scale), (z * scale));
                    if (noiseVal > 0.0f) {
                        chunk.setBlockState(
                                new BlockPos(origin.getX() + x, origin.getY() + y, origin.getZ() + z),
                                filler,
                                false
                        );
                    }
                }
            }
        }
    }

    private static void hollow(ProtoChunk chunk, BlockPos origin, int cube, BlockState filler, FastNoiseLite fastNoiseLite) {
        Vec3 center = new Vec3(cube / 2.0, cube / 2.0, cube / 2.0);
        double radius = cube / 3f;
        for (int x = 0; x < cube; x++) {
            for (int y = 0; y < cube; y++) {
                for (int z = 0; z < cube; z++) {
                    if (center.distanceToSqr(x + 0.5,y + 0.5,z+ 0.5) > radius * radius) {
                        chunk.setBlockState(
                                new BlockPos(origin.getX() + x, origin.getY() + y, origin.getZ() + z),
                                filler,
                                false
                        );
                    }
                }
            }
        }
    }

    private static void checker(ProtoChunk chunk, BlockPos origin, int cube, BlockState filler, FastNoiseLite fastNoiseLite) {
        for (int x = 0; x < cube; x++) {
            for (int y = 0; y < cube; y++) {
                for (int z = 0; z < cube; z++) {
                    if (x % 2 == 0 && y % 2 == 0 && z % 2 == 0) {
                        chunk.setBlockState(
                                new BlockPos(origin.getX() + x, origin.getY() + y, origin.getZ() + z),
                                filler,
                                false
                        );
                    }
                }
            }
        }
    }

    private static void spiky(ProtoChunk chunk, BlockPos origin, int cube, BlockState filler, FastNoiseLite fastNoiseLite) {
        float scale = 10f;
        for (int x = 0; x < cube; x++) {
            for (int y = 0; y < cube; y++) {
                for (int z = 0; z < cube; z++) {
                    float noiseVal = fastNoiseLite.GetNoise((x * scale), (z * scale));
                    if (noiseVal > ((float) y / cube)) {
                        chunk.setBlockState(
                                new BlockPos(origin.getX() + x, origin.getY() + y, origin.getZ() + z),
                                filler,
                                false
                        );
                    }
                }
            }
        }
    }

    private static void wavy(ProtoChunk chunk, BlockPos origin, int cube, BlockState filler, FastNoiseLite fastNoiseLite) {
        float scale = 10f;
        for (int x = 0; x < cube; x++) {
            for (int z = 0; z < cube; z++) {

                // Simplified remap from [-1, 1] to [0.25, 0.5]
                float noiseVal = 0.125f * fastNoiseLite.GetNoise((x * scale), (z * scale)) + 0.275f;

                for (int y = 0; y < cube * noiseVal; y++) {
                    chunk.setBlockState(
                            new BlockPos(origin.getX() + x, origin.getY() + y, origin.getZ() + z),
                            filler,
                            false
                    );
                }
            }
        }
    }

}
