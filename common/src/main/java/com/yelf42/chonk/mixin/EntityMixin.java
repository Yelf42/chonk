package com.yelf42.chonk.mixin;

import com.yelf42.chonk.blocks.RedirectorBlock;
import com.yelf42.chonk.util.RedirectingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

// TODO entities teleport when spawning in?
@Mixin(Entity.class)
public abstract class EntityMixin implements RedirectingEntity {

    @Shadow
    private Level level;

    @Shadow
    public abstract Level level();

    @Unique
    private int chonk$redirecting = 0;

    @Unique
    private static final int REDIRECTING_COOLDOWN = 20;

    @Override
    public boolean chonk$isRedirecting() {
        return this.chonk$redirecting > 0;
    }

    @Override
    public void chonk$setRedirecting() {
        this.chonk$redirecting = REDIRECTING_COOLDOWN;
    }

    @Inject(method = "teleportTo(DDD)V", at = @At("HEAD"), cancellable = true)
    private void redirectTeleport(double d, double e, double f, CallbackInfo ci) {
        if (chonk$isRedirecting()) return;
        if (this.level() instanceof ServerLevel serverLevel) {
            if (RedirectorBlock.redirectTeleport(serverLevel, (Entity) (Object) this)) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FF)Z", at = @At("HEAD"), cancellable = true)
    private void redirectTeleport(ServerLevel serverLevel, double d, double e, double f, Set<RelativeMovement> set, float g, float h, CallbackInfoReturnable<Boolean> cir) {
        if (chonk$isRedirecting()) return;
        if (serverLevel != this.level) return;
        if (RedirectorBlock.redirectTeleport(serverLevel, (Entity) (Object) this)) {
            cir.cancel();
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "baseTick", at = @At("HEAD"))
    private void redirectingCooldown(CallbackInfo ci) {
        if (chonk$isRedirecting()) {
            chonk$redirecting--;
        }
    }

}
