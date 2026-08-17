package com.yelf42.chonk.features;

import com.mojang.serialization.Codec;
import com.yelf42.chonk.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class VoidBubbleFeature extends Feature<VoidBubbleFeatureConfiguration> {

    private record Sphere(Vec3 pos, double radius) {
        private boolean isWithinDistance(BlockPos blockPos) {
            return blockPos.distToCenterSqr(pos) <= radius * radius;
        }
    }

    public VoidBubbleFeature(Codec<VoidBubbleFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<VoidBubbleFeatureConfiguration> context) {
        WorldGenLevel world = context.level();
        BlockPos centerPos = context.origin();
        RandomSource random = context.random();
        int radius = context.config().radius().getMaxValue();

        // Seed center block
        BlockState toPlace = ModBlocks.VOID_BUBBLE.get().defaultBlockState();
        this.setBlock(world, centerPos, toPlace);

        // Generate spheres
        Vec3 trueCenter = Vec3.atBottomCenterOf(centerPos);
        List<Sphere> spheres = new ArrayList<>();
        spheres.add(new Sphere(trueCenter, radius + 2));
        for (int i = 0; i <= random.nextInt(3); i++) {
            double newRadius = 1.5 + random.nextDouble() * (radius / 2.0);
            Vec3 newCenter = randomPointOnSphere(trueCenter, radius + 2, random);
            spheres.add(new Sphere(newCenter, newRadius));
        }

        // Try placing blocks and such
        Iterable<BlockPos> iterable = BlockPos.withinManhattan(centerPos, radius + 3,radius + 3,radius + 3);
        for(BlockPos blockPos : iterable) {
            if (!hasNeighbours(world, blockPos)
                    || !inSphere(blockPos, spheres)
                    || !isReplaceable(world, blockPos)) continue;
            this.setBlock(world, blockPos, toPlace);
        }
        return true;
    }

    private Vec3 randomPointOnSphere(Vec3 center, double radius, RandomSource random){
        var theta = 2 * Math.PI * random.nextDouble();
        var phi = Math.acos(2 * random.nextDouble() - 1);
        var x = center.x() + (radius * Math.sin(phi) * Math.cos(theta));
        var y = center.y() + (radius * Math.sin(phi) * Math.sin(theta));
        var z = center.z() + (radius * Math.cos(phi));
        return new Vec3(x,y,z);
    }

    private boolean hasNeighbours(LevelAccessor world, BlockPos pos) {
        if (world.getBlockState(pos.north()).is(ModBlocks.VOID_BUBBLE.get())) return true;
        if (world.getBlockState(pos.east()).is(ModBlocks.VOID_BUBBLE.get())) return true;
        if (world.getBlockState(pos.south()).is(ModBlocks.VOID_BUBBLE.get())) return true;
        if (world.getBlockState(pos.west()).is(ModBlocks.VOID_BUBBLE.get())) return true;
        if (world.getBlockState(pos.above()).is(ModBlocks.VOID_BUBBLE.get())) return true;
        return (world.getBlockState(pos.below()).is(ModBlocks.VOID_BUBBLE.get()));
    }

    private boolean inSphere(BlockPos pos, List<Sphere> spheres) {
        for (Sphere sphere : spheres) {
            if (sphere.isWithinDistance(pos)) return true;
        }
        return false;
    }

    private static boolean isReplaceable(WorldGenLevel world, BlockPos pos) {
        //if (world.getBlockState(pos).isAir()) return false;
        return world.isStateAtPosition(pos, (state) -> state.getDestroySpeed(null, null) >= 0.0);
    }
}
