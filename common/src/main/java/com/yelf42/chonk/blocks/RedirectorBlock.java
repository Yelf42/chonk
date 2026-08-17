package com.yelf42.chonk.blocks;

import com.mojang.serialization.MapCodec;
import com.yelf42.chonk.config.RedirectorSavedData;
import com.yelf42.chonk.registry.ModBlocks;
import com.yelf42.chonk.util.RedirectingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

// TODO different aesthetic if in sub-level
public class RedirectorBlock extends BaseEntityBlock {
    public static final MapCodec<RedirectorBlock> CODEC = simpleCodec(RedirectorBlock::new);

    public RedirectorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState blockState) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new RedirectorBlockEntity(blockPos, blockState);
    }

    @Override
    protected void onRemove(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        super.onRemove(blockState, level, blockPos, blockState2, bl);
        if (level instanceof ServerLevel serverLevel) {
            RedirectorSavedData redirectorSavedData = RedirectorSavedData.getOrCreate(serverLevel);
            redirectorSavedData.remove(serverLevel, blockPos);
        }
    }

    @Override
    protected void onPlace(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        super.onPlace(blockState, level, blockPos, blockState2, bl);
        if (level instanceof ServerLevel serverLevel) {
            RedirectorSavedData redirectorSavedData = RedirectorSavedData.getOrCreate(serverLevel);
            redirectorSavedData.add(serverLevel, blockPos);
        }
    }

    public static final Vec3i[] OFFSETS = new Vec3i[]{
            new Vec3i(-1, 0, -1),
            new Vec3i(-1, 0,  1),
            new Vec3i( 1, 0, -1),
            new Vec3i( 1, 0,  1),
            new Vec3i( 0, 0, -1),
            new Vec3i( 0, 0,  1),
            new Vec3i(-1, 0,  0),
            new Vec3i( 1, 0,  0)
    };
    public static BlockPos findSafeRedirection(ServerLevel serverLevel, BlockPos blockPos) {
        RedirectorSavedData redirectorSavedData = RedirectorSavedData.getOrCreate(serverLevel);
        if (!serverLevel.getBlockState(blockPos).is(ModBlocks.REDIRECTOR)) {
            redirectorSavedData.remove(serverLevel, blockPos);
            return null;
        }

        int indexOffset = serverLevel.getRandom().nextInt(8);
        for (int i = 0; i < 8; i++) {
            int index = (i + indexOffset) % 8;
            BlockPos candidate = blockPos.offset(OFFSETS[index]);
            if (serverLevel.getBlockState(candidate).blocksMotion() || serverLevel.getBlockState(candidate.above()).blocksMotion()) continue;
            return candidate;
        }

        return null;
    }

    public static boolean redirectTeleport(ServerLevel serverLevel, Entity entity) {
        RedirectorSavedData redirectorSavedData = RedirectorSavedData.getOrCreate(serverLevel);
        BlockPos redirectorPos = redirectorSavedData.getNearby(serverLevel, entity.getOnPos());
        if (redirectorPos == null) return false;
        BlockPos redirectTo = RedirectorBlock.findSafeRedirection(serverLevel, redirectorPos);

        return redirectTeleport(entity, redirectTo);
    }

    public static boolean redirectTeleport(ServerLevel serverLevel, Entity entity, BlockPos redirectorPos) {
        BlockPos redirectTo = RedirectorBlock.findSafeRedirection(serverLevel, redirectorPos);
        return redirectTeleport(entity, redirectTo);
    }

    public static boolean redirectTeleport(Entity entity, BlockPos redirectTo) {
        if (redirectTo == null) return false;

        RedirectingEntity redirecting = (RedirectingEntity) entity;
        redirecting.chonk$setRedirecting();
        entity.setDeltaMovement(Vec3.ZERO);
        entity.teleportTo(redirectTo.getX() + 0.5, redirectTo.getY() + 0.5, redirectTo.getZ() + 0.5);

        return true;
    }
}
