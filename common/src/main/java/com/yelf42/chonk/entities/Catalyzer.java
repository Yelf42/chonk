package com.yelf42.chonk.entities;

import com.yelf42.chonk.registry.ModEntities;
import com.yelf42.chonk.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Catalyzer extends ThrowableItemProjectile {

    public static final int MIN_CELLS = 3;
    public static final int EXTRA_CELLS = 4;

    public static final int CELL_SPREAD = 8;
    public static final int CELL_ATTEMPTS = 16;

    public Catalyzer(EntityType<? extends Catalyzer> entityType, Level level) {
        super(entityType, level);
    }

    public Catalyzer(Level level, LivingEntity livingEntity) {
        super(ModEntities.CATALYZER.get(), livingEntity, level);
    }

    public Catalyzer(Level level, double d, double e, double f) {
        super(ModEntities.CATALYZER.get(), d, e, f, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.CATALYZER.get();
    }

    private ParticleOptions getParticle() {
        // TODO
        return ParticleTypes.ITEM_SNOWBALL;
    }

    @Override
    public void handleEntityEvent(byte b) {
        // TODO wasted sfx/particles
        if (b == 3) {
            ParticleOptions particleOptions = this.getParticle();
            for (int i = 0; i < 8; i++) {
                this.level().addParticle(particleOptions, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        // TODO maybe something more interesting here?
        super.onHit(hitResult);
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte)3);
            this.discard();
        }
    }

    @Override
    public void tick() {
        if (this.level().dimension() == Level.END && this.getY() <= this.level().getMinBuildHeight() - 12) {
            int cellCount = MIN_CELLS + this.getRandom().nextInt(EXTRA_CELLS);
            int attempts = CELL_ATTEMPTS;

            Set<BlockPos> prevPositions = new HashSet<>();

            while (cellCount > 0 && attempts > 0) {
                BlockPos attempt = new BlockPos((int) this.getRandomX(CELL_SPREAD), this.level().getMinBuildHeight(), (int) this.getRandomZ(CELL_SPREAD));
                if (!prevPositions.contains(attempt) && this.level().getBlockState(attempt).isAir() && this.level().getBlockState(attempt.above()).isAir()) {
                    RisingVoidCellEntity risingVoidCell = new RisingVoidCellEntity(
                            this.level(),
                            attempt.getX() + 0.5,
                            (int) (this.getRandomY() + this.getRandom().nextInt(4) - 2),
                            attempt.getZ() + 0.5);
                    this.level().addFreshEntity(risingVoidCell);
                    prevPositions.add(attempt);
                    cellCount--;
                } else {
                    attempts--;
                }
            }
            this.discard();
        }
        super.tick();
    }
}