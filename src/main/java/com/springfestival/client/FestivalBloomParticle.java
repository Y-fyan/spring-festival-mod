package com.springfestival.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;

public class FestivalBloomParticle extends TextureSheetParticle {
    private final float baseSize;

    public FestivalBloomParticle(ClientLevel level, double x, double y, double z,
                                 int color, float size, int maxAge, SpriteSet sprites) {
        super(level, x, y, z, 0, 0, 0);
        this.rCol = ((color >> 16) & 0xFF) / 255.0F;
        this.gCol = ((color >> 8) & 0xFF) / 255.0F;
        this.bCol = (color & 0xFF) / 255.0F;
        this.baseSize = size;
        this.quadSize = size;
        this.lifetime = Math.max(2, maxAge);
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.pickSprite(sprites);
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
        float p = (float) this.age / (float) this.lifetime;
        this.quadSize = this.baseSize * (1.0F + p * 0.65F);
        this.alpha = Math.max(0.0F, (1.0F - p) * (1.0F - p) * 0.9F);
    }

    @Override
    protected int getLightColor(float partialTick) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
