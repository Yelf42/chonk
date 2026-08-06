package com.yelf42.chonk.blocks;

import com.yelf42.chonk.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class OsterraBlock extends Block {


    public OsterraBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(SHAPE, OsterraShape.FULL));
    }

    public static final EnumProperty<OsterraShape> SHAPE = EnumProperty.create("shape", OsterraShape.class);
    protected static final VoxelShape FULL = Block.box(0, 0, 0, 16, 16, 16);
    protected static final VoxelShape CENTER = Block.box(0, 0, 0, 16, 8, 16);

    @Override
    protected VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return switch (blockState.getValue(SHAPE)) {
            case FULL -> FULL;
            case CENTER -> CENTER;
        };
    }

    public static BlockState getOsterraState(BlockPos selfPos, BlockPos corePos, int radius) {
        if ((selfPos.getY() < corePos.getY())) {
            return ModBlocks.OSTERRA.get().defaultBlockState().setValue(SHAPE, OsterraShape.FULL);
        }

        if (Math.abs(selfPos.getX() - corePos.getX()) < radius && Math.abs(selfPos.getZ() - corePos.getZ()) < radius) {
            return ModBlocks.OSTERRA.get().defaultBlockState().setValue(SHAPE, OsterraShape.CENTER);
        }

        return ModBlocks.OSTERRA.get().defaultBlockState().setValue(SHAPE, OsterraShape.FULL);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHAPE);
    }






    /// Old shape data, keeping cuz it was a pain to make
//    protected static final VoxelShape EDGE_S = Shapes.or(
//            CENTER,
//            Block.box(8, 0, 0, 16, 16, 16)
//    );
//    protected static final VoxelShape EDGE_N = Shapes.or(
//            CENTER,
//            Block.box(0, 0, 0, 8, 16, 16)
//    );
//    protected static final VoxelShape EDGE_E = Shapes.or(
//            CENTER,
//            Block.box(0, 0, 8, 16, 16, 16)
//    );
//    protected static final VoxelShape EDGE_W = Shapes.or(
//            CENTER,
//            Block.box(0, 0, 0, 16, 16, 8)
//    );
//
//    protected static final VoxelShape CORNER_NE = Shapes.or(EDGE_N, EDGE_E);
//    protected static final VoxelShape CORNER_NW = Shapes.or(EDGE_N, EDGE_W);
//    protected static final VoxelShape CORNER_SW = Shapes.or(EDGE_S, EDGE_W);
//    protected static final VoxelShape CORNER_SE = Shapes.or(EDGE_S, EDGE_E);
}
