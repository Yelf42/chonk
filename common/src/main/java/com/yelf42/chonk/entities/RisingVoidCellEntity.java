package com.yelf42.chonk.entities;

import com.yelf42.chonk.registry.ModBlocks;
import com.yelf42.chonk.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class RisingVoidCellEntity extends Entity {

    private static final int DISCARD_DELAY_TICKS = 1;
    private static final double MAX_RISE_SPEED = 0.2;
    private static final double BRAKE_DISTANCE = 3.0;
    private static final double MIN_RISE_SPEED = 0.01;

    private static final EntityDataAccessor<Integer> TARGET_Y =
            SynchedEntityData.defineId(RisingVoidCellEntity.class, EntityDataSerializers.INT);

    private int ticksUntilDiscard = -1;

    public RisingVoidCellEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public RisingVoidCellEntity(Level level, double d, int e, double f) {
        this(ModEntities.RISING_VOID_CELL.get(), level);
        this.blocksBuilding = true;
        this.setPos(d, e, f);
        this.setDeltaMovement(Vec3.ZERO);
        this.xo = d;
        this.yo = e;
        this.zo = f;
        this.entityData.set(TARGET_Y, pickTargetY(level, e));
    }

    // TODO avoid possible ceilings?
    private static int pickTargetY(Level level, double startY) {
        int minY = level.getMinBuildHeight();
        int earliestStop = (int) Math.max(startY, minY + 1);
        int hardCap = minY + 10;
        if (earliestStop >= hardCap) {
            return hardCap;
        }
        return earliestStop + level.getRandom().nextInt(hardCap - earliestStop + 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TARGET_Y, 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        this.ticksUntilDiscard = compoundTag.getInt("ticksUntilDiscard");
        this.entityData.set(TARGET_Y, compoundTag.getInt("targetY"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.putInt("ticksUntilDiscard", this.ticksUntilDiscard);
        compoundTag.putInt("targetY", this.entityData.get(TARGET_Y));
    }

    @Override
    public boolean shouldRender(double d, double e, double f) {
        return this.blockPosition().distToCenterSqr(d, e, f) < 256 * 256;
    }

    @Override
    public void tick() {
        if (ticksUntilDiscard < 0) {
            double clearance = distanceToStop();
            double targetSpeed = clearance < BRAKE_DISTANCE
                    ? Math.max(MIN_RISE_SPEED, MAX_RISE_SPEED * (clearance / BRAKE_DISTANCE))
                    : MAX_RISE_SPEED;

            Vec3 motion = this.getDeltaMovement();
            double newVy = Math.min(motion.y + 0.02, targetSpeed);
            this.setDeltaMovement(motion.x, newVy, motion.z);
        }

        this.move(MoverType.SELF, this.getDeltaMovement());

        if (!this.level().isClientSide()) {
            if (ticksUntilDiscard >= 0) {
                if (ticksUntilDiscard-- == 0) {
                    this.discard();
                }
            } else {
                BlockPos blockPos = this.blockPosition();
                BlockState aboveState = this.level().getBlockState(blockPos.above());
                if (!aboveState.isAir() || blockPos.getY() >= this.entityData.get(TARGET_Y)) {

                    this.setPos(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                    this.level().setBlock(blockPos, ModBlocks.VOID_CELL.get().defaultBlockState(), 2);
                    ticksUntilDiscard = DISCARD_DELAY_TICKS;
                }
            }
        }
    }

    private double distanceToStop() {
        return (this.entityData.get(TARGET_Y) + 1) - this.getY();
    }


    @Override
    public InteractionResult interact(Player player, InteractionHand interactionHand) {
        if (player.getMainHandItem().isEmpty()) {
            // TODO sfx
            player.addItem(new ItemStack(ModBlocks.VOID_CELL.get().asItem(), 1));
            if (!this.level().isClientSide()) {
                this.discard();
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        return super.interact(player, interactionHand);
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override
    public boolean causeFallDamage(float f, float g, DamageSource damageSource) {
        return false;
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    public boolean onlyOpCanSetNbt() {
        return true;
    }

    @Override
    protected double getDefaultGravity() {
        return 0;
    }
}
