package com.yelf42.chonk.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yelf42.chonk.Chonk;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

public class OsterraRippleParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private final double startingHeight;

    protected OsterraRippleParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        this.startingHeight = y;
        this.rCol = FastColor.ARGB32.red(Chonk.PALETTE[0]) / 255.0f;
        this.gCol = FastColor.ARGB32.green(Chonk.PALETTE[0]) / 255.0f;
        this.bCol = FastColor.ARGB32.blue(Chonk.PALETTE[0]) / 255.0f;
        Chonk.LOGGER.info("rgb {} {} {}",  this.rCol, this.gCol, this.bCol);
        this.lifetime = 25;
        this.sprites = sprites;
        this.setSpriteFromAge(sprites);
        this.scale(4.0f);
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.sprites);

        double a = ((double) this.age) / (double) this.lifetime;
        this.y = this.startingHeight + (0.5f * Math.sqrt(a) * Math.pow(1.0f - a, 3.0f));

        int index = (int) ((1.0 - a) * (Chonk.PALETTE.length - 1));
        this.rCol = FastColor.ARGB32.red(Chonk.PALETTE[index]) / 255.0f;
        this.gCol = FastColor.ARGB32.green(Chonk.PALETTE[index]) / 255.0f;
        this.bCol = FastColor.ARGB32.blue(Chonk.PALETTE[index]) / 255.0f;
    }

    @Override
    public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
        double a = ((double) this.age + partialTicks) / (double) this.lifetime;
        a = Mth.clamp(Math.pow(2.0f * a - 1.0f, 3.0f), 0.0F, 1.0F);
        this.alpha = (float) (1.0F - a);
        Quaternionf quaternionf = new Quaternionf();
        quaternionf.rotateX((float) (-Math.PI / 2.0));
        this.renderRotatedQuad(buffer, renderInfo, quaternionf, partialTicks);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprite) {
            this.sprites = sprite;
        }

        public Particle createParticle(ParticleOptions particleOptions, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            OsterraRippleParticle osterraRippleParticle = new OsterraRippleParticle(level, x, y, z, this.sprites);
            osterraRippleParticle.setAlpha(1.0F);
            return osterraRippleParticle;
        }
    }
}
