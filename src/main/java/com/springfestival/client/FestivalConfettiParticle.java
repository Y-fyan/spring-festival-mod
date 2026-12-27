package com.springfestival.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

public class FestivalConfettiParticle extends TextureSheetParticle {
    private final float spinSpeed;

    public FestivalConfettiParticle(ClientLevel level, double x, double y, double z,
                                    double vx, double vy, double vz,
                                    int color, float size, int maxAge, SpriteSet sprites) {
        super(level, x, y, z, 0, 0, 0);
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        this.rCol = ((color >> 16) & 0xFF) / 255.0F;
        this.gCol = ((color >> 8) & 0xFF) / 255.0F;
        this.bCol = (color & 0xFF) / 255.0F;
        this.quadSize = size;
        this.lifetime = Math.max(12, maxAge);
        this.gravity = 0.22F;
        this.hasPhysics = true;
        this.spinSpeed = (this.random.nextFloat() - 0.5F) * 0.55F;
        this.roll = this.random.nextFloat() * 6.28F;
        this.oRoll = this.roll;
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.oRoll = this.roll;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        // Gentle paper flutter
        this.xd += Math.sin(this.age * 0.45 + this.z * 3.0) * 0.008;
        this.zd += Math.cos(this.age * 0.45 + this.x * 3.0) * 0.008;
        this.yd -= 0.04D * this.gravity;
        if (this.yd < -0.14) {
            this.yd = -0.14;
        }
        this.move(this.xd, this.yd, this.zd);
        this.xd *= 0.88;
        this.zd *= 0.88;
        if (this.onGround) {
            this.xd *= 0.5;
            this.zd *= 0.5;
        } else {
            this.roll += this.spinSpeed;
        }
        float p = (float) this.age / (float) this.lifetime;
        if (p > 0.72F) {
            this.alpha = (1.0F - p) / 0.28F;
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
