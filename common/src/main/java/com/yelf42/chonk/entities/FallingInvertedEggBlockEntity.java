package com.yelf42.chonk.entities;

import com.yelf42.chonk.registry.ModBlocks;
import com.yelf42.chonk.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class FallingInvertedEggBlockEntity extends Entity implements GeoEntity {

    protected static final RawAnimation DEPLOY_ANIM = RawAnimation.begin().thenLoop("idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public int time;
    public boolean forceTickAfterTeleportToDuplicate;
    protected static final EntityDataAccessor<BlockPos> DATA_START_POS = SynchedEntityData.defineId(FallingInvertedEggBlockEntity.class, EntityDataSerializers.BLOCK_POS);

    public FallingInvertedEggBlockEntity(EntityType<FallingInvertedEggBlockEntity> entityType, Level level) {
        super(entityType, level);
    }

    public FallingInvertedEggBlockEntity(Level level, double d, int e, double f) {
        this(ModEntities.FALLING_INVERTED_EGG.get(), level);
        this.blocksBuilding = true;
        this.setPos(d, e, f);
        this.setDeltaMovement(Vec3.ZERO);
        this.xo = d;
        this.yo = e;
        this.zo = f;
        this.setStartPos(this.blockPosition());
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, (state) -> state.setAndContinue(DEPLOY_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public static void fall(Level level, BlockPos blockPos, BlockState blockState) {
        FallingInvertedEggBlockEntity fallingBlockEntity = new FallingInvertedEggBlockEntity(
                level,
                blockPos.getX() + 0.5,
                blockPos.getY(),
                blockPos.getZ() + 0.5
        );
        level.setBlock(blockPos, blockState.getFluidState().createLegacyBlock(), 3);
        level.addFreshEntity(fallingBlockEntity);
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    public void setStartPos(BlockPos blockPos) {
        this.entityData.set(DATA_START_POS, blockPos);
    }

    public BlockPos getStartPos() {
        return this.entityData.get(DATA_START_POS);
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_START_POS, BlockPos.ZERO);
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }

    @Override
    public void tick() {
        Block block = ModBlocks.INVERTED_EGG.get();
        this.time++;
        this.applyGravity();
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.handlePortal();
        if (!this.level().isClientSide && (this.isAlive() || this.forceTickAfterTeleportToDuplicate)) {
            BlockPos blockPos = this.blockPosition();
            if (this.onGround()) {
                BlockState blockState = this.level().getBlockState(blockPos);
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, -0.5, 0.7));
                if (!blockState.is(Blocks.MOVING_PISTON)) {
                    boolean bl3 = blockState.canBeReplaced(new DirectionalPlaceContext(this.level(), blockPos, Direction.DOWN, ItemStack.EMPTY, Direction.UP));
                    boolean bl4 = FallingBlock.isFree(this.level().getBlockState(blockPos.below()));
                    boolean bl5 = block.defaultBlockState().canSurvive(this.level(), blockPos) && !bl4;
                    if (bl3 && bl5) {
                        if (this.level().setBlock(blockPos, block.defaultBlockState(), 3)) {
                            ((ServerLevel)this.level())
                                    .getChunkSource()
                                    .chunkMap
                                    .broadcast(this, new ClientboundBlockUpdatePacket(blockPos, this.level().getBlockState(blockPos)));
                            this.discard();
                        } else if (this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                            this.discard();
                            this.spawnAtLocation(block);
                        }
                    } else {
                        this.discard();
                        if (this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                            this.spawnAtLocation(block);
                        }
                    }
                }
            } else if (!this.level().isClientSide) {
                if (blockPos.getY() <= this.level().getMinBuildHeight() && this.level().dimension() == Level.END) {
                    BlockPos newPos = new BlockPos(this.getBlockX(), this.level().getMaxBuildHeight() + 5, this.getBlockZ());
                    FallingBlockEntity fallingBlockEntity = new FallingBlockEntity(this.level(), (double)newPos.getX() + (double)0.5F, newPos.getY(), (double)newPos.getZ() + (double)0.5F, Blocks.DRAGON_EGG.defaultBlockState());
                    this.level().addFreshEntity(fallingBlockEntity);
                    this.discard();
                } else if (this.time > 100 && (blockPos.getY() > this.level().getMaxBuildHeight() || blockPos.getY() <= this.level().getMinBuildHeight() || this.time > 600)) {
                    if (this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                        this.spawnAtLocation(block);
                    }

                    this.discard();
                }
            }
        }

        this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
    }

    @Override
    public boolean causeFallDamage(float f, float g, DamageSource damageSource) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.putInt("Time", this.time);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        this.time = compoundTag.getInt("Time");
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    protected Component getTypeName() {
        return Component.translatable("entity.chunk.falling_inverted_egg");
    }

    @Override
    public boolean onlyOpCanSetNbt() {
        return true;
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket clientboundAddEntityPacket) {
        super.recreateFromPacket(clientboundAddEntityPacket);
        this.blocksBuilding = true;
        double d = clientboundAddEntityPacket.getX();
        double e = clientboundAddEntityPacket.getY();
        double f = clientboundAddEntityPacket.getZ();
        this.setPos(d, e, f);
        this.setStartPos(this.blockPosition());
    }

    @Nullable
    @Override
    public Entity changeDimension(DimensionTransition dimensionTransition) {
        ResourceKey<Level> resourceKey = dimensionTransition.newLevel().dimension();
        ResourceKey<Level> resourceKey2 = this.level().dimension();
        boolean bl = (resourceKey2 == Level.END || resourceKey == Level.END) && resourceKey2 != resourceKey;
        Entity entity = super.changeDimension(dimensionTransition);
        this.forceTickAfterTeleportToDuplicate = entity != null && bl;
        return entity;
    }
}
