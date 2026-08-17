package com.yelf42.chonk.blocks;

import com.yelf42.chonk.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class RedirectorBlockEntity extends BlockEntity {
    public RedirectorBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.REDIRECTOR.get(), blockPos, blockState);
    }
}
