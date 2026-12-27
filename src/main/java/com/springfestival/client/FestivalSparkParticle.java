package com.springfestival.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;

public class FestivalSparkParticle extends TextureSheetParticle {
    private final float rStart, gStart, bStart;
    private final float rEnd, gEnd, bEnd;
    private final float baseSize;
    private final float drag;
    private final boolean twinkle;
    private final boolean spawnTrail;
    private final SpriteSet trailSprites;

    public FestivalSparkParticle(ClientLevel level, double x, double y, double z,
                                 double vx, double vy, double vz,
                                 int colorStart, int colorEnd,
                                 float size, int maxAge, float gravity, float drag,
                                 boolean twinkle, boolean spawnTrail,
                                 SpriteSet sprites, SpriteSet trailSprites) {
        super(level, x, y, z, 0, 0, 0);
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        this.rStart = ((colorStart >> 16) & 0xFF) / 255.0F;
        this.gStart = ((colorStart >> 8) & 0xFF) / 255.0F;
        this.bStart = (colorStart & 0xFF) / 255.0F;
        this.rEnd = ((colorEnd >> 16) & 0xFF) / 255.0F;
        this.gEnd = ((colorEnd >> 8) & 0xFF) / 255.0F;
        this.bEnd = (colorEnd & 0xFF) / 255.0F;
        this.rCol = rStart;
        this.gCol = gStart;
        this.bCol = bStart;
        this.baseSize = size;
        this.quadSize = size;
        this.lifetime = Math.max(4, maxAge);
        this.gravity = gravity;
        this.drag = drag;
        this.twinkle = twinkle;
        this.spawnTrail = spawnTrail;
        this.trailSprites = trailSprites;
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
        float progress = (float) this.age / (float) this.lifetime;
        this.yd -= 0.04D * this.gravity;
        this.move(this.xd, this.yd, this.zd);
        this.xd *= this.drag;
        this.yd *= this.drag;
        this.zd *= this.drag;

        // Smooth color fade
        this.rCol = Mth.lerp(progress, rStart, rEnd);
        this.gCol = Mth.lerp(progress, gStart, gEnd);
        this.bCol = Mth.lerp(progress, bStart, bEnd);

        // Size & twinkle fade
        float fade = 1.0F - progress * progress;
        this.quadSize = this.baseSize * (0.28F + 0.72F * fade);
        if (this.twinkle && progress > 0.35F) {
            this.alpha = ((this.age + (int) (this.x * 13)) % 3 == 0) ? 0.18F : Math.min(1.0F, fade * 1.15F);
        } else {
            this.alpha = Math.min(1.0F, fade * 1.25F);
        }

        // Trailing micro-sparks (for willow/brocade/comet heads)
        if (this.spawnTrail && this.trailSprites != null && this.age % 2 == 0 && progress < 0.85F) {
            int col = packColor(this.rCol, this.gCol, this.bCol);
            FestivalSparkParticle tail = new FestivalSparkParticle(
                    this.level, this.x, this.y, this.z,
                    (this.random.nextDouble() - 0.5) * 0.015,
                    (this.random.nextDouble() - 0.5) * 0.015 - 0.01,
                    (this.random.nextDouble() - 0.5) * 0.015,
                    col, 0xFFB85400,
                    this.baseSize * 0.52F, 12 + this.random.nextInt(10), 0.12F, 0.90F,
                    false, false, this.trailSprites, null
            );
            Minecraft.getInstance().particleEngine.add(tail);
        }
    }

    private static int packColor(float r, float g, float b) {
        int ri = Mth.clamp((int) (r * 255), 0, 255);
        int gi = Mth.clamp((int) (g * 255), 0, 255);
        int bi = Mth.clamp((int) (b * 255), 0, 255);
        return (ri << 16) | (gi << 8) | bi;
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
