package com.yelf42.chonk.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

// TODO assets
public class SuctionParticle extends TextureSheetParticle {

    private final double targetX;
    private final double targetY;
    private final double targetZ;
    private final double startX;
    private final double startY;
    private final double startZ;

    protected SuctionParticle(ClientLevel clientLevel, double x, double y, double z,
                              double targetX, double targetY, double targetZ) {
        super(clientLevel, x, y, z, 0.0, 0.0, 0.0);
        this.startX = x;
        this.startY = y;
        this.startZ = z;
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;

        this.gravity = 0.0f;
        this.hasPhysics = false;

        this.xd = 0.0;
        this.yd = 0.0;
        this.zd = 0.0;

        this.alpha = 0.0f;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        float t = (float) this.age / (float) this.lifetime;
        float eased = t * t / 5.0f;

        this.x = Mth.lerp(eased, this.startX, this.targetX);
        this.y = Mth.lerp(eased, this.startY, this.targetY);
        this.z = Mth.lerp(eased, this.startZ, this.targetZ);
        this.alpha = t * t;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }



    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double dx, double dy, double dz) {
            RandomSource random = level.getRandom();

            double offsetX = x + (random.nextDouble() - 0.5) * 0.5;
            double offsetY = y + (random.nextDouble() - 0.5) * 0.5;
            double offsetZ = z + (random.nextDouble() - 0.5) * 0.5;

            SuctionParticle particle = new SuctionParticle(level, offsetX, offsetY, offsetZ, dx, dy, dz);
            particle.pickSprite(sprites);
            particle.setLifetime(20);
            return particle;
        }
    }
}
