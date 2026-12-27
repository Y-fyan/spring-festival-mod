package com.springfestival.client;

import com.springfestival.firework.CountdownDigits;
import com.springfestival.firework.FireworkPalette;
import com.springfestival.firework.FireworkPattern;
import com.springfestival.firework.SparklerItem;
import com.springfestival.network.CountdownBurstPayload;
import com.springfestival.network.FireworkBurstPayload;
import com.springfestival.network.FountainBurstPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.Mth;

import java.util.Random;

public final class ClientParticleHandler {
    private static SpriteSet sparkSprites;
    private static SpriteSet bloomSprites;
    private static SpriteSet confettiSprites;
    private static final Random RNG = new Random();

    private ClientParticleHandler() {}

    public static void setSparkSprites(SpriteSet sprites) {
        sparkSprites = sprites;
    }

    public static void setBloomSprites(SpriteSet sprites) {
        bloomSprites = sprites;
    }

    public static void setConfettiSprites(SpriteSet sprites) {
        confettiSprites = sprites;
    }

    public static void handleFireworkBurst(FireworkBurstPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || sparkSprites == null || bloomSprites == null) {
            return;
        }

        double x = payload.x();
        double y = payload.y();
        double z = payload.z();
        FireworkPalette palette = payload.palette();
        float scale = payload.scale();
        float yawRad = (float) Math.toRadians(payload.yaw());

        // Bright core flash bloom!
        addBloom(level, x, y, z, 0xFFFFF5D0, 1.8F * scale, 9);
        addBloom(level, x, y, z, palette.primaryColor(), 2.8F * scale, 13);

        switch (payload.pattern()) {
            case PEONY -> spawnPeony(level, x, y, z, palette, scale);
            case WILLOW -> spawnWillow(level, x, y, z, palette, scale);
            case DOUBLE_RING -> spawnDoubleRing(level, x, y, z, palette, scale);
            case HEART -> spawnHeart(level, x, y, z, palette, scale, yawRad);
            case STAR -> spawnStar(level, x, y, z, palette, scale, yawRad);
            case BROCADE -> spawnBrocade(level, x, y, z, palette, scale);
            case FU_BURST -> spawnFuBurst(level, x, y, z, palette, scale, yawRad);
        }
    }

    private static void spawnPeony(ClientLevel level, double x, double y, double z, FireworkPalette palette, float scale) {
        int outerCount = (int) (110 * Math.min(scale, 1.8F));
        for (int i = 0; i < outerCount; i++) {
            double theta = RNG.nextDouble() * Math.PI * 2.0;
            double phi = Math.acos(2.0 * RNG.nextDouble() - 1.0);
            double speed = (0.38 + RNG.nextDouble() * 0.14) * scale;
            double vx = Math.sin(phi) * Math.cos(theta) * speed;
            double vy = Math.cos(phi) * speed;
            double vz = Math.sin(phi) * Math.sin(theta) * speed;
            int col = palette.pick(i);
            addSpark(level, x, y, z, vx, vy, vz, col, 0xFFFFD066,
                    0.28F * Math.min(scale, 1.5F), 38 + RNG.nextInt(22), 0.16F, 0.94F, true, scale >= 1.1F && i % 3 == 0);
        }
        // Bright inner pistil sphere
        int innerCount = (int) (42 * Math.min(scale, 1.6F));
        for (int i = 0; i < innerCount; i++) {
            double theta = RNG.nextDouble() * Math.PI * 2.0;
            double phi = Math.acos(2.0 * RNG.nextDouble() - 1.0);
            double speed = (0.18 + RNG.nextDouble() * 0.08) * scale;
            addSpark(level, x, y, z,
                    Math.sin(phi) * Math.cos(theta) * speed,
                    Math.cos(phi) * speed,
                    Math.sin(phi) * Math.sin(theta) * speed,
                    0xFFFFF8D6, palette.secondaryColor(),
                    0.22F * Math.min(scale, 1.5F), 28 + RNG.nextInt(14), 0.12F, 0.92F, true, false);
        }
    }

    private static void spawnWillow(ClientLevel level, double x, double y, double z, FireworkPalette palette, float scale) {
        int count = (int) (105 * Math.min(scale, 1.6F));
        for (int i = 0; i < count; i++) {
            double theta = RNG.nextDouble() * Math.PI * 2.0;
            double phi = Math.acos(2.0 * RNG.nextDouble() - 1.0);
            double speed = (0.30 + RNG.nextDouble() * 0.22) * scale;
            double vx = Math.sin(phi) * Math.cos(theta) * speed;
            double vy = Math.cos(phi) * speed + 0.08 * scale;
            double vz = Math.sin(phi) * Math.sin(theta) * speed;
            int col = (palette == FireworkPalette.RAINBOW_FEST) ? palette.pick(i) : (i % 3 == 0 ? 0xFFFFF2B0 : 0xFFFFC940);
            addSpark(level, x, y, z, vx, vy, vz, col, 0xFFE86A10,
                    0.25F * Math.min(scale, 1.4F), 62 + RNG.nextInt(26), 0.34F, 0.93F, true, i % 2 == 0);
        }
    }

    private static void spawnDoubleRing(ClientLevel level, double x, double y, double z, FireworkPalette palette, float scale) {
        int perRing = 64;
        for (int ring = 0; ring < 2; ring++) {
            double tiltX = ring == 0 ? 0.45 : -0.55;
            double tiltZ = ring == 0 ? 0.3 : -0.35;
            int col = ring == 0 ? palette.primaryColor() : palette.secondaryColor();
            for (int i = 0; i < perRing; i++) {
                double a = (Math.PI * 2.0 * i) / perRing;
                double rx = Math.cos(a) * 0.44 * scale;
                double ry = 0.0;
                double rz = Math.sin(a) * 0.44 * scale;
                // Rotate tilted ring
                double y1 = ry * Math.cos(tiltX) - rz * Math.sin(tiltX);
                double z1 = ry * Math.sin(tiltX) + rz * Math.cos(tiltX);
                double x2 = rx * Math.cos(tiltZ) - y1 * Math.sin(tiltZ);
                double y2 = rx * Math.sin(tiltZ) + y1 * Math.cos(tiltZ);
                addSpark(level, x, y, z, x2, y2, z1, col, 0xFFFFFFFF,
                        0.28F * Math.min(scale, 1.45F), 44 + RNG.nextInt(14), 0.10F, 0.945F, true, i % 4 == 0);
            }
        }
        // Center diamond flash
        for (int i = 0; i < 28; i++) {
            double a = RNG.nextDouble() * Math.PI * 2.0;
            double p = Math.acos(2.0 * RNG.nextDouble() - 1.0);
            double s = (0.14 + RNG.nextDouble() * 0.06) * scale;
            addSpark(level, x, y, z, Math.sin(p) * Math.cos(a) * s, Math.cos(p) * s, Math.sin(p) * Math.sin(a) * s,
                    0xFFFFFFFF, palette.pick(i), 0.22F, 28, 0.08F, 0.91F, true, false);
        }
    }

    private static void spawnHeart(ClientLevel level, double x, double y, double z, FireworkPalette palette, float scale, float yawRad) {
        int points = 92;
        double cosY = -Math.cos(yawRad);
        double sinY = -Math.sin(yawRad);
        for (int i = 0; i < points; i++) {
            double t = (Math.PI * 2.0 * i) / points;
            double hx = 16.0 * Math.pow(Math.sin(t), 3) / 16.0;
            double hy = (13.0 * Math.cos(t) - 5.0 * Math.cos(2 * t) - 2.0 * Math.cos(3 * t) - Math.cos(4 * t)) / 16.0;
            double s = 0.42 * scale;
            double vx = hx * s * cosY;
            double vz = hx * s * sinY;
            double vy = hy * s;
            int col = (i % 4 == 0) ? 0xFFFFD885 : (palette == FireworkPalette.CRIMSON_GOLD ? 0xFFFF3666 : palette.pick(i));
            addSpark(level, x, y, z, vx, vy, vz, col, 0xFFFF9EC8,
                    0.32F * Math.min(scale, 1.4F), 52 + RNG.nextInt(14), 0.05F, 0.945F, true, i % 5 == 0);
        }
        // Subtle inner echo heart
        for (int i = 0; i < 40; i++) {
            double t = (Math.PI * 2.0 * i) / 40.0;
            double hx = 16.0 * Math.pow(Math.sin(t), 3) / 16.0;
            double hy = (13.0 * Math.cos(t) - 5.0 * Math.cos(2 * t) - 2.0 * Math.cos(3 * t) - Math.cos(4 * t)) / 16.0;
            double s = 0.24 * scale;
            addSpark(level, x, y, z, hx * s * cosY, hy * s, hx * s * sinY,
                    0xFFFFF0F5, palette.secondaryColor(), 0.24F, 40, 0.05F, 0.94F, true, false);
        }
    }

    private static void spawnStar(ClientLevel level, double x, double y, double z, FireworkPalette palette, float scale, float yawRad) {
        double cosY = -Math.cos(yawRad);
        double sinY = -Math.sin(yawRad);
        int points = 100;
        for (int i = 0; i < points; i++) {
            double frac = (double) i / points;
            double edge = frac * 10.0;
            int seg = (int) edge;
            double localT = edge - seg;
            double a0 = Math.PI / 2.0 + seg * Math.PI / 5.0;
            double a1 = Math.PI / 2.0 + (seg + 1) * Math.PI / 5.0;
            double r0 = (seg % 2 == 0) ? 1.0 : 0.42;
            double r1 = ((seg + 1) % 2 == 0) ? 1.0 : 0.42;
            double sx = Mth.lerp(localT, Math.cos(a0) * r0, Math.cos(a1) * r1) * 0.46 * scale;
            double sy = Mth.lerp(localT, Math.sin(a0) * r0, Math.sin(a1) * r1) * 0.46 * scale;
            int col = seg % 2 == 0 ? 0xFFFFEB70 : palette.primaryColor();
            addSpark(level, x, y, z, sx * cosY, sy, sx * sinY, col, 0xFFFF8822,
                    0.30F * Math.min(scale, 1.4F), 48 + RNG.nextInt(12), 0.07F, 0.945F, true, i % 5 == 0);
        }
    }

    private static void spawnBrocade(ClientLevel level, double x, double y, double z, FireworkPalette palette, float scale) {
        int count = (int) (135 * Math.min(scale, 1.5F));
        for (int i = 0; i < count; i++) {
            double theta = RNG.nextDouble() * Math.PI * 2.0;
            double phi = Math.acos(2.0 * RNG.nextDouble() - 1.0);
            double speed = (0.32 + RNG.nextDouble() * 0.25) * scale;
            double vx = Math.sin(phi) * Math.cos(theta) * speed;
            double vy = Math.cos(phi) * speed + 0.06 * scale;
            double vz = Math.sin(phi) * Math.sin(theta) * speed;
            int col = i % 2 == 0 ? 0xFFFFDE66 : palette.pick(i);
            addSpark(level, x, y, z, vx, vy, vz, col, 0xFFCC4400,
                    0.28F * Math.min(scale, 1.45F), 66 + RNG.nextInt(28), 0.26F, 0.935F, true, i % 2 == 0);
        }
    }

    private static void spawnFuBurst(ClientLevel level, double x, double y, double z, FireworkPalette palette, float scale, float yawRad) {
        double cosY = -Math.cos(yawRad);
        double sinY = -Math.sin(yawRad);
        String[] bitmap = FireworkPattern.FU_BITMAP;
        int rows = bitmap.length;
        int cols = bitmap[0].length();
        double spacing = 0.056 * scale;

        // Crisp glowing "福" character facing the player!
        for (int r = 0; r < rows; r++) {
            String line = bitmap[r];
            for (int c = 0; c < line.length(); c++) {
                if (line.charAt(c) == '#') {
                    double lx = (c - (cols - 1) / 2.0) * spacing;
                    double ly = ((rows - 1) / 2.0 - r) * spacing;
                    // Double layer for super readability from afar
                    addSpark(level, x, y, z, lx * cosY, ly, lx * sinY,
                            0xFFFFE566, 0xFFFF4522,
                            0.36F * Math.min(scale, 1.6F), 76 + RNG.nextInt(14), 0.025F, 0.955F, true, false);
                }
            }
        }
        // Surrounding rotated diamond crimson & gold border ring!
        int ringPts = 64;
        for (int i = 0; i < ringPts; i++) {
            double t = (double) i / ringPts * 4.0;
            int side = (int) t;
            double f = t - side;
            double dx, dy;
            double rad = 0.46 * scale;
            switch (side) {
                case 0 -> { dx = Mth.lerp(f, 0, rad); dy = Mth.lerp(f, rad, 0); }
                case 1 -> { dx = Mth.lerp(f, rad, 0); dy = Mth.lerp(f, 0, -rad); }
                case 2 -> { dx = Mth.lerp(f, 0, -rad); dy = Mth.lerp(f, -rad, 0); }
                default -> { dx = Mth.lerp(f, -rad, 0); dy = Mth.lerp(f, 0, rad); }
            }
            int col = i % 2 == 0 ? 0xFFFF2E2E : palette.secondaryColor();
            addSpark(level, x, y, z, dx * cosY, dy, dx * sinY, col, 0xFFFFD055,
                    0.30F * Math.min(scale, 1.5F), 72 + RNG.nextInt(14), 0.03F, 0.952F, true, i % 6 == 0);
        }
        // Outer golden ambient sparkle halo
        for (int i = 0; i < 42; i++) {
            double theta = RNG.nextDouble() * Math.PI * 2.0;
            double phi = Math.acos(2.0 * RNG.nextDouble() - 1.0);
            double s = (0.52 + RNG.nextDouble() * 0.16) * scale;
            addSpark(level, x, y, z, Math.sin(phi) * Math.cos(theta) * s, Math.cos(phi) * s, Math.sin(phi) * Math.sin(theta) * s,
                    0xFFFFF4C0, 0xFFFFB020, 0.22F, 50 + RNG.nextInt(20), 0.18F, 0.93F, true, false);
        }
    }

    public static void handleCountdownBurst(CountdownBurstPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || sparkSprites == null || bloomSprites == null) {
            return;
        }
        String text = payload.text();
        if (text == null || text.isEmpty()) {
            return;
        }
        double x = payload.x();
        double y = payload.y();
        double z = payload.z();
        FireworkPalette palette = payload.palette();
        float scale = payload.scale();
        double yawRad = Math.toRadians(payload.yaw());
        double rightX = -Math.cos(yawRad);
        double rightZ = -Math.sin(yawRad);

        int len = text.length();
        boolean isSingle = (len == 1);
        boolean isYear = (len >= 4);
        double step = (isYear ? 0.044 : (isSingle ? 0.088 : 0.068)) * scale;
        double digitAdvance = (CountdownDigits.WIDTH + 1.6) * step;
        double totalWidth = (len - 1) * digitAdvance + (CountdownDigits.WIDTH - 1) * step;

        // Luminous sky flash
        addBloom(level, x, y, z, 0xFFFFF5D0, (isYear ? 3.2F : 2.1F) * scale, isYear ? 14 : 10);
        addBloom(level, x, y, z, palette.primaryColor(), (isYear ? 4.4F : 2.9F) * scale, isYear ? 18 : 13);

        for (int idx = 0; idx < len; idx++) {
            String[] glyph = CountdownDigits.glyph(text.charAt(idx));
            if (glyph == null) {
                continue;
            }
            double digitStartX = -totalWidth / 2.0 + idx * digitAdvance;
            for (int r = 0; r < glyph.length; r++) {
                String row = glyph[r];
                for (int c = 0; c < row.length(); c++) {
                    if (row.charAt(c) == '#') {
                        double lx = digitStartX + c * step;
                        double ly = ((CountdownDigits.HEIGHT - 1) / 2.0 - r) * step;
                        int col = isYear
                                ? (r % 2 == 0 ? 0xFFFFEE88 : 0xFFFF4A2A)
                                : (isSingle ? 0xFFFFF4C0 : palette.pick(idx + r));
                        int endCol = isYear ? 0xFFFF9020 : palette.secondaryColor();
                        float pSize = (isYear ? 0.36F : (isSingle ? 0.42F : 0.34F)) * Math.min(scale, 2.0F);
                        int maxAge = isYear ? (78 + RNG.nextInt(14)) : (isSingle ? 24 : 22);
                        addSpark(level, x, y, z, lx * rightX, ly, lx * rightZ,
                                col, endCol, pSize, maxAge, 0.012F, isYear ? 0.96F : 0.945F, true, false);
                    }
                }
            }
        }

        // Dramatic ring frame around final single-digit countdown (9..1)!
        if (isSingle) {
            int ringCount = 52;
            double radius = 0.46 * scale;
            for (int i = 0; i < ringCount; i++) {
                double a = (Math.PI * 2.0 * i) / ringCount;
                double rx = Math.cos(a) * radius;
                double ry = Math.sin(a) * radius;
                int col = i % 2 == 0 ? palette.primaryColor() : 0xFFFFD84D;
                addSpark(level, x, y, z, rx * rightX, ry, rx * rightZ,
                        col, 0xFFFF7A22, 0.28F * Math.min(scale, 1.8F), 24, 0.025F, 0.94F, true, i % 6 == 0);
            }
        }
    }

    public static void handleFountainBurst(FountainBurstPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || sparkSprites == null || bloomSprites == null || confettiSprites == null) {
            return;
        }
        double x = payload.x();
        double y = payload.y();
        double z = payload.z();
        FireworkPalette palette = payload.palette();
        float intensity = payload.intensity();

        switch (payload.kind()) {
            case FountainBurstPayload.KIND_FOUNTAIN -> {
                int count = (int) (12 * intensity);
                for (int i = 0; i < count; i++) {
                    double spread = 0.08 + 0.07 * intensity;
                    double vx = (RNG.nextDouble() - 0.5) * spread;
                    double vz = (RNG.nextDouble() - 0.5) * spread;
                    double vy = (0.34 + RNG.nextDouble() * 0.24) * Math.sqrt(intensity);
                    addSpark(level, x, y, z, vx, vy, vz, palette.pick(i + RNG.nextInt(6)), 0xFFFF7A18,
                            0.18F + RNG.nextFloat() * 0.08F, 26 + RNG.nextInt(18), 0.55F, 0.95F, true, i % 4 == 0);
                }
                addBloom(level, x, y, z, palette.secondaryColor(), 0.55F * intensity, 4);
            }
            case FountainBurstPayload.KIND_FIRECRACKER -> {
                int sparks = (int) (16 * intensity);
                for (int i = 0; i < sparks; i++) {
                    double a = RNG.nextDouble() * Math.PI * 2.0;
                    double spd = (0.14 + RNG.nextDouble() * 0.24) * Math.min(intensity, 1.8F);
                    addSpark(level, x, y, z,
                            Math.cos(a) * spd, (RNG.nextDouble() - 0.2) * 0.28 * Math.min(intensity, 1.8F), Math.sin(a) * spd,
                            i % 2 == 0 ? 0xFFFFE066 : 0xFFFF4A24, 0xFFB02208,
                            0.18F, 10 + RNG.nextInt(8), 0.45F, 0.90F, true, false);
                }
                int confetti = (int) (14 * intensity);
                for (int i = 0; i < confetti; i++) {
                    double vx = (RNG.nextDouble() - 0.5) * 0.26 * Math.min(intensity, 1.8F);
                    double vy = 0.05 + RNG.nextDouble() * 0.22;
                    double vz = (RNG.nextDouble() - 0.5) * 0.26 * Math.min(intensity, 1.8F);
                    int col = i % 5 == 0 ? 0xFFFFC833 : (i % 2 == 0 ? 0xFFD91E26 : 0xFFB01218);
                    mc.particleEngine.add(new FestivalConfettiParticle(
                            level, x, y, z, vx, vy, vz, col, 0.095F + RNG.nextFloat() * 0.04F,
                            55 + RNG.nextInt(45), confettiSprites));
                }
                addBloom(level, x, y, z, 0xFFFFAA33, 0.65F * intensity, 4);
            }
            case FountainBurstPayload.KIND_FUSE -> {
                for (int i = 0; i < 6; i++) {
                    addSpark(level, x, y, z,
                            (RNG.nextDouble() - 0.5) * 0.14, 0.08 + RNG.nextDouble() * 0.16, (RNG.nextDouble() - 0.5) * 0.14,
                            0xFFFFF4C0, 0xFFFF6618, 0.13F, 9 + RNG.nextInt(6), 0.55F, 0.92F, false, false);
                }
                addBloom(level, x, y, z, 0xFFFFD866, 0.35F, 3);
            }
            case FountainBurstPayload.KIND_MUZZLE -> {
                addBloom(level, x, y, z, 0xFFFFF2B0, 0.85F * intensity, 5);
                for (int i = 0; i < 12; i++) {
                    addSpark(level, x, y, z,
                            (RNG.nextDouble() - 0.5) * 0.18, (RNG.nextDouble() - 0.2) * 0.22, (RNG.nextDouble() - 0.5) * 0.18,
                            palette.pick(i), 0xFFFF6622, 0.16F * Math.min(intensity, 1.5F), 10 + RNG.nextInt(8), 0.35F, 0.90F, false, false);
                }
            }
            case FountainBurstPayload.KIND_SPARKLER_POP -> spawnSparklerTip(x, y, z, SparklerItem.Variant.GOLDEN, 16, 1.4F);
        }
    }

    public static void spawnCometTrail(double x, double y, double z, double vx, double vy, double vz,
                                       FireworkPalette palette, float scale) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || sparkSprites == null || bloomSprites == null) {
            return;
        }
        addBloom(level, x, y, z, 0xFFFFF5CC, 0.55F * scale, 4);
        int count = scale >= 1.3F ? 5 : 3;
        for (int i = 0; i < count; i++) {
            addSpark(level, x, y, z,
                    -vx * 0.08 + (RNG.nextDouble() - 0.5) * 0.06,
                    -vy * 0.08 + (RNG.nextDouble() - 0.5) * 0.06,
                    -vz * 0.08 + (RNG.nextDouble() - 0.5) * 0.06,
                    i == 0 ? 0xFFFFF4C0 : palette.pick(RNG.nextInt(7)), 0xFFFF7A18,
                    0.18F * scale, 14 + RNG.nextInt(10), 0.12F, 0.91F, true, false);
        }
    }

    public static void spawnSparklerTip(double x, double y, double z, SparklerItem.Variant variant, int count, float speedScale) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || sparkSprites == null || bloomSprites == null) {
            return;
        }
        int baseColor;
        int endColor;
        if (variant == SparklerItem.Variant.RAINBOW) {
            float hue = ((System.currentTimeMillis() % 2000L) / 2000.0F + RNG.nextFloat() * 0.18F) % 1.0F;
            baseColor = Mth.hsvToRgb(hue, 0.78F, 1.0F);
            endColor = Mth.hsvToRgb((hue + 0.15F) % 1.0F, 0.95F, 0.9F);
        } else if (variant == SparklerItem.Variant.CRIMSON) {
            baseColor = RNG.nextBoolean() ? 0xFFFFD8A0 : 0xFFFF5533;
            endColor = 0xFFB81414;
        } else {
            baseColor = RNG.nextInt(3) == 0 ? 0xFFFFFFFF : 0xFFFFDD66;
            endColor = 0xFFFF7B1A;
        }

        addBloom(level, x, y, z, baseColor, 0.22F, 3);
        for (int i = 0; i < count; i++) {
            double theta = RNG.nextDouble() * Math.PI * 2.0;
            double phi = Math.acos(2.0 * RNG.nextDouble() - 1.0);
            double spd = (0.045 + RNG.nextDouble() * 0.095) * speedScale;
            int colStart = (i % 3 == 0) ? 0xFFFFFFE6 : baseColor;
            addSpark(level, x, y, z,
                    Math.sin(phi) * Math.cos(theta) * spd,
                    Math.cos(phi) * spd + 0.015,
                    Math.sin(phi) * Math.sin(theta) * spd,
                    colStart, endColor,
                    0.075F + RNG.nextFloat() * 0.038F,
                    7 + RNG.nextInt(8), 0.36F, 0.89F, true, false);
        }
    }

    private static void addSpark(ClientLevel level, double x, double y, double z,
                                 double vx, double vy, double vz,
                                 int colorStart, int colorEnd,
                                 float size, int maxAge, float gravity, float drag,
                                 boolean twinkle, boolean trail) {
        Minecraft.getInstance().particleEngine.add(new FestivalSparkParticle(
                level, x, y, z, vx, vy, vz,
                colorStart, colorEnd, size, maxAge, gravity, drag,
                twinkle, trail, sparkSprites, sparkSprites
        ));
    }

    private static void addBloom(ClientLevel level, double x, double y, double z, int color, float size, int maxAge) {
        Minecraft.getInstance().particleEngine.add(new FestivalBloomParticle(
                level, x, y, z, color, size, maxAge, bloomSprites
        ));
    }
}
