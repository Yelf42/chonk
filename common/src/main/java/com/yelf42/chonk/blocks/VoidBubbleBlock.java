package com.yelf42.chonk.blocks;

import com.yelf42.chonk.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class VoidBubbleBlock extends Block {
    public VoidBubbleBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel serverLevel) {
            Direction face = getPlayerFacing(player).getOpposite();
            BlockPos moveTo = findOpenNeighbour(serverLevel, pos, face);
            if (moveTo != null) {
                // TODO squelch
                serverLevel.setBlock(moveTo, ModBlocks.VOID_BUBBLE.get().defaultBlockState(), 3);
            }
        }
        // TODO pop
        return super.playerWillDestroy(level, pos, state, player);
    }

    private Direction getPlayerFacing(Player player) {
        Vec3 look = player.getViewVector(1.0F);
        return Direction.getNearest(look.x, look.y, look.z);
    }

    public static final Direction[] OFFSETS = Direction.values();
    public static BlockPos findOpenNeighbour(ServerLevel serverLevel, BlockPos blockPos, Direction ignore) {
        // Prefer away from player facing
        BlockPos candidate = blockPos.relative(ignore.getOpposite());
        if (!serverLevel.getBlockState(candidate).blocksMotion() && !serverLevel.getBlockState(candidate.above()).blocksMotion()) return candidate;

        // Try the rest
        int indexOffset = serverLevel.getRandom().nextInt(OFFSETS.length);
        for (int i = 0; i < OFFSETS.length; i++) {
            int index = (i + indexOffset) % OFFSETS.length;
            Direction direction = OFFSETS[index];
            if (direction == ignore) continue;
            candidate = blockPos.relative(direction);
            if (serverLevel.getBlockState(candidate).blocksMotion() || serverLevel.getBlockState(candidate.above()).blocksMotion()) continue;
            return candidate;
        }

        return null;
    }

    @Override
    protected void entityInside(BlockState blockState, Level level, BlockPos blockPos, Entity entity) {
        entity.onInsideBubbleColumn(false);
    }
}
