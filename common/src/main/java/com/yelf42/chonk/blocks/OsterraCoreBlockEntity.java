package com.yelf42.chonk.blocks;

import com.yelf42.chonk.Chonk;
import com.yelf42.chonk.registry.ModBlockEntities;
import com.yelf42.chonk.registry.ModBlocks;
import com.yelf42.chonk.util.*;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.*;
import java.util.concurrent.LinkedBlockingDeque;

// TODO osterra walls get thicker with radius?
// TODO add cooldown, retain fullness
public class OsterraCoreBlockEntity extends BlockEntity {

    private static final int MAX_RADIUS = 7;
    private static final int RADIUS_INC = 2;
    private static final AABB TELEPORT_BOX = new AABB(0, 0.5, 0, 1, 1, 1);
    private static final int MAX_BIOME_HISTORY_LENGTH = 5;

    private Deque<Holder<Biome>> biomeHistory = new ArrayDeque<>(MAX_BIOME_HISTORY_LENGTH);
    private int radius = 1;
    private ChonkGenerationTask activeTask;
    private int fullness = 0;

    public OsterraCoreBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.OSTERRA_CORE.get(), blockPos, blockState);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return saveWithoutMetadata(provider);
    }

    @Override
    protected void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.loadAdditional(compoundTag, provider);
        this.radius = compoundTag.getInt("radius");
        this.fullness = compoundTag.getInt("fullness");
        activeTask = ChonkGenerationTask.load(compoundTag).orElse(null);

        biomeHistory.clear();
        HolderLookup<Biome> biomeLookup = provider.lookupOrThrow(Registries.BIOME);

        ListTag historyTag = compoundTag.getList("biomeHistory", Tag.TAG_STRING);
        for (Tag t : historyTag) {
            ResourceLocation id = ResourceLocation.parse(t.getAsString());
            biomeLookup.get(ResourceKey.create(Registries.BIOME, id))
                    .ifPresent(biomeHistory::addLast);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.saveAdditional(compoundTag, provider);
        compoundTag.putInt("radius", this.radius);
        compoundTag.putInt("fullness", this.fullness);
        if (activeTask != null) {
            activeTask.save(compoundTag);
        }

        ListTag historyTag = new ListTag();
        for (Holder<Biome> biome : biomeHistory) {
            biome.unwrapKey().ifPresent(key ->
                    historyTag.add(StringTag.valueOf(key.location().toString())));
        }
        compoundTag.put("biomeHistory", historyTag);
    }

    private void incRadius() {
        this.radius += RADIUS_INC;
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
    public int getRadius() {
        return this.radius;
    }

    public void setFullness(int f) {
        this.fullness = f;
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
    public void increaseFullness(int f) {
        this.fullness += f;
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, OsterraCoreBlockEntity core) {
        if (level instanceof ServerLevel serverLevel) {
            mouthCollision(level, pos, core);

            if (core.activeTask != null) {
                core.activeTask.tick(serverLevel, 1.0);
                if (core.activeTask.isDone()) {
                    // TODO indication of generation done
                    core.activeTask = null;
                }
                return;
            }

            if (level.getGameTime() % 60 == 0 && core.canGrow()) {
                // Try to grow mouth
                if (core.radius + RADIUS_INC <= MAX_RADIUS && checkForBone(level, pos, core.radius + RADIUS_INC)) {
                    core.incRadius();
                    for (int x = -core.radius; x <= core.radius; x++) {
                        for (int z = -core.radius; z <= core.radius; z++) {
                            if (Math.abs(Math.abs(x) - core.radius) > RADIUS_INC && Math.abs(Math.abs(z) - core.radius) > RADIUS_INC) continue;
                            level.setBlock(pos.offset(x, 0, z), OsterraBlock.getOsterraState(pos.offset(x, 0, z), pos, core.radius), 2);
                            level.setBlock(pos.offset(x, -1, z), OsterraBlock.getOsterraState(pos.offset(x, -1, z), pos, core.radius), 2);
                        }
                    }
                    core.fullness = 0;

                // Try to generate chonk
                } else if (core.canGenerate() && core.activeTask == null) {
                    // TODO indication of generation start
                    ChonkGeneratorProvider generatorProvider = ((ChonkGeneratorProvider) serverLevel.getServer());
                    ChonkGenerator generator = generatorProvider.chonk$getRandomGenerator();
                    Chonk.LOGGER.info("before "+core.biomeHistory.toString());
                    if (generator != null) {
                        core.activeTask = new ChonkGenerationTask(
                                generator,
                                serverLevel,
                                generator.selectBiome(core.biomeHistory, MAX_BIOME_HISTORY_LENGTH),
                                pos.offset(-core.radius + 1, 3, -core.radius + 1),
                                (core.radius * 2) - 1,
                                ChonkInitializerType.values()[serverLevel.getRandom().nextInt(ChonkInitializerType.values().length)],
                                Util.backgroundExecutor()
                        );
                        core.fullness = 0;
                    } else {
                        Chonk.LOGGER.error("ChonkGeneratorProvider returned null generator");
                    }
                    Chonk.LOGGER.info("after "+core.biomeHistory.toString());

                }
            }

        }
    }

    // TODO balance
    private boolean canGrow() {
        return this.fullness >= Chonk.CONFIG.voidCellMultiplier * (Math.max(3, (this.radius * this.radius) / 4));
    }
    private boolean canGenerate() {
        return this.radius > 3 && this.fullness >= Chonk.CONFIG.voidCellMultiplier * ((this.radius * this.radius) / 2.0f);
    }

    private static boolean checkForBone(Level level, BlockPos pos, int nextRadius) {
        for (int x = -nextRadius; x <= nextRadius; x++) {
            for (int z = -nextRadius; z <= nextRadius; z++) {
                //Chonk.LOGGER.info("pos: {}, state: {}", pos.offset(x, 0, z), level.getBlockState(pos.offset(x, 0, z)));
                if (Math.abs(Math.abs(x) - nextRadius) > RADIUS_INC - 1 && Math.abs(Math.abs(z) - nextRadius) > RADIUS_INC - 1) continue;
                if (!level.getBlockState(pos.offset(x, -1, z)).is(ModBlocks.WORLD_BONE.get())) return false;
                if (!level.getBlockState(pos.offset(x, 0, z)).is(ModBlocks.WORLD_BONE.get())) return false;
            }
        }
        return true;
    }

    // TODO Maybe add a nearby entity check to avoid calling this often if nothing nearby?
    private static void mouthCollision(Level level, BlockPos pos, OsterraCoreBlockEntity core) {
        if (!level.isClientSide()) {
            List<Entity> inMouth = level.getEntities(null, TELEPORT_BOX.move(pos).inflate(core.radius - 1, 0 , core.radius - 1));
            for (Entity entity : inMouth) {
                if (core.activeTask == null && entity instanceof ItemEntity item) {
                    if (item.getItem().is(ModBlocks.VOID_CELL.get().asItem())) {
                        core.increaseFullness(item.getItem().getCount());
                        //Chonk.LOGGER.info("fullness: {}, canGrow: {}, canGenerate: {}", core.fullness, core.canGrow(), core.canGenerate());
                        entity.discard();
                        // TODO sfx/animation to show consumption
                        continue;
                    }
                }

                // Teleport out of mouth
                for(int i = 0; i < 16; ++i) {
                    if (entity.isPassenger()) {
                        entity.stopRiding();
                    }

                    double d,f;
                    double e = Mth.clamp(entity.getY() + (double)(entity.getRandom().nextInt(16) - 8), level.getMinBuildHeight(), level.getMinBuildHeight() + ((ServerLevel)level).getLogicalHeight() - 1);
                    double outerSide = 4.0 * Math.max(core.radius, 6);
                    double innerSide = core.radius + 2;

                    do {
                        d = (entity.getRandom().nextDouble() - 0.5) * outerSide;
                        f = (entity.getRandom().nextDouble() - 0.5) * outerSide;
                    } while (Math.abs(d) < innerSide && Math.abs(f) < innerSide);

                    Vec3 vec3 = entity.position();
                    if (randomTeleport(entity, d + vec3.x, e, f + vec3.z, true)) {
                        level.gameEvent(GameEvent.TELEPORT, vec3, GameEvent.Context.of(entity));
                        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.NEUTRAL);
                        entity.resetFallDistance();
                        break;
                    }
                }
            }


        }
    }

    public static boolean randomTeleport(Entity entity, double d, double e, double f, boolean bl) {
        double g = entity.getX();
        double h = entity.getY();
        double i = entity.getZ();
        double j = e;
        boolean bl2 = false;
        BlockPos blockPos = BlockPos.containing(d, j, f);
        Level level = entity.level();
        if (level.hasChunkAt(blockPos)) {
            boolean bl3 = false;

            while (!bl3 && blockPos.getY() > level.getMinBuildHeight()) {
                BlockPos blockPos2 = blockPos.below();
                BlockState blockState = level.getBlockState(blockPos2);
                if (blockState.blocksMotion()) {
                    bl3 = true;
                } else {
                    j--;
                    blockPos = blockPos2;
                }
            }

            if (bl3) {
                entity.teleportTo(d, j, f);
                if (level.noCollision(entity) && !level.containsAnyLiquid(entity.getBoundingBox())) {
                    bl2 = true;
                }
            }
        }

        if (!bl2) {
            entity.teleportTo(g, h, i);
            return false;
        }

        if (bl) {
            level.broadcastEntityEvent(entity, (byte)46);
        }

        if (entity instanceof PathfinderMob pathfinderMob) {
            pathfinderMob.getNavigation().stop();
        }

        return true;
    }
}
