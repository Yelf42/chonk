package com.yelf42.chonk.blocks;

import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.config.OsterraSavedData;
import com.yelf42.chonk.registry.ModBlockEntities;
import com.yelf42.chonk.registry.ModBlocks;
import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class InvertedEggBlockEntity extends BlockEntity implements GeoBlockEntity {

    protected static final RawAnimation DEPLOY_ANIM = RawAnimation.begin().thenLoop("idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public InvertedEggBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.INVERTED_EGG.get(), blockPos, blockState);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, (state) -> state.setAndContinue(DEPLOY_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    // TODO neat animation? maybe it should be in OsterraCore though
    public static void tick(Level level, BlockPos pos, BlockState state, InvertedEggBlockEntity egg) {
        if (level instanceof ServerLevel serverLevel && level.getGameTime() % 20 == 0) {
            if (SableCompanion.INSTANCE.isInPlotGrid(level, pos)) return;
            if (checkForBone(serverLevel, pos)) {
                OsterraSavedData osterraSavedData = OsterraSavedData.getOrCreate(serverLevel);
                osterraSavedData.add(pos);
                serverLevel.setBlock(pos, ModBlocks.OSTERRA_CORE.get().defaultBlockState(), 2);
                for (int x = -1; x < 2; x++) {
                    for (int z = -1; z < 2; z++) {
                        if (x != 0 || z != 0) {
                            serverLevel.setBlock(pos.offset(x, 0, z), OsterraBlock.getOsterraState(pos.offset(x, 0, z), pos, 1), 2);
                        }
                        serverLevel.setBlock(pos.offset(x, -1, z), OsterraBlock.getOsterraState(pos.offset(x, -1, z), pos, 1), 2);
                    }
                }
            }
        }
    }

    private static boolean checkForBone(Level level, BlockPos pos) {
        for (int x = -1; x < 2; x++) {
            for (int z = -1; z < 2; z++) {
                if (!level.getBlockState(pos.offset(x, -1, z)).is(ModBlocks.WORLD_BONE.get())) return false;
                if (x == 0 && z == 0) continue;
                if (!level.getBlockState(pos.offset(x, 0, z)).is(ModBlocks.WORLD_BONE.get())) return false;
            }
        }
        return true;
    }

}
