package com.yelf42.chonk.blocks;

import com.mojang.serialization.MapCodec;
import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.registry.ModBlocks;
import com.yelf42.chonk.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class VoidCellBlock extends BaseEntityBlock {

    public static final MapCodec<VoidCellBlock> CODEC = simpleCodec(VoidCellBlock::new);

    private static final VoxelShape SHAPE = Block.box(4, 5, 4, 12, 13, 12);

    public VoidCellBlock(Properties properties) {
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
    protected RenderShape getRenderShape(BlockState blockState) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new VoidCellBlockEntity(blockPos, blockState);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState blockState, Level level, BlockPos blockPos, Player player, BlockHitResult blockHitResult) {
        if (player.getMainHandItem().isEmpty()) {
            level.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 3);
            level.playSound(player, blockPos, ModSounds.VOID_CELL_PICK.get(), SoundSource.BLOCKS);
            player.addItem(new ItemStack(ModBlocks.VOID_CELL.get().asItem(), 1));
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useWithoutItem(blockState, level, blockPos, player, blockHitResult);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos blockPos, BlockState blockState, Player player) {
        level.playSound(player, blockPos, ModSounds.VOID_CELL_PICK.get(), SoundSource.BLOCKS);
        player.addItem(new ItemStack(ModBlocks.VOID_CELL.get().asItem(), 1));
        return super.playerWillDestroy(level, blockPos, blockState, player);
    }
}
