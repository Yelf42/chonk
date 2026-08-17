package com.yelf42.chonk.blocks;

import com.mojang.serialization.MapCodec;
import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.features.VoidBubbleFeature;
import com.yelf42.chonk.features.VoidBubbleFeatureConfiguration;
import com.yelf42.chonk.registry.ModBlockEntities;
import com.yelf42.chonk.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class OsterraCoreBlock extends BaseEntityBlock {

    public static final MapCodec<InvertedEggBlock> CODEC = simpleCodec(InvertedEggBlock::new);

    public static final VoxelShape SHAPE = Block.box(0.0F, 0.0F, 0.0F, 16.0F, 8.0F, 16.0F);

    private static final VoidBubbleFeature VOID_BUBBLE_FEATURE = new VoidBubbleFeature(VoidBubbleFeatureConfiguration.CODEC);

    public OsterraCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new OsterraCoreBlockEntity(blockPos, blockState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, ModBlockEntities.OSTERRA_CORE.get(), OsterraCoreBlockEntity::tick);
    }

    public static void die(ServerLevel serverLevel, BlockPos blockPos) {
        // TODO particles/sfx
        BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos);
        if (blockEntity instanceof OsterraCoreBlockEntity core) {
            int radius = core.getRadius();

            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    serverLevel.setBlock(blockPos.offset(x, -1, z), ModBlocks.WORLD_BONE.get().defaultBlockState(), 2);
                    serverLevel.setBlock(blockPos.offset(x, 0, z), ModBlocks.WORLD_BONE.get().defaultBlockState(), 2);
                }
            }

            VOID_BUBBLE_FEATURE.place(new VoidBubbleFeatureConfiguration(radius), serverLevel, serverLevel.getChunkSource().getGenerator(), serverLevel.getRandom(), blockPos);
        }
    }
}
