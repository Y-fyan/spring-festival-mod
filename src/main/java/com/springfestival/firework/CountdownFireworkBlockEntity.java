package com.springfestival.firework;

import com.springfestival.network.FountainBurstPayload;
import com.springfestival.network.ModNetworking;
import com.springfestival.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.time.ZoneId;

public class CountdownFireworkBlockEntity extends BlockEntity {
    private boolean armed = false;
    private boolean rehearsal = false;
    private long targetEpochMillis = 0L;
    private int targetYear = 2027;
    /** Next countdown number to LAUNCH (30 down to 0; -1 means midnight launched, running finale barrage). */
    private int nextLaunchSecond = CountdownTimeHelper.START_SECONDS;
    private int finaleTicks = 0;
    private boolean notifiedOneMinute = false;
    private boolean notifiedReady = false;

    public CountdownFireworkBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COUNTDOWN_FIREWORK.get(), pos, state);
    }

    public long getTargetEpochMillis() {
        return targetEpochMillis;
    }

    public int getTargetYear() {
        return targetYear;
    }

    public boolean isRehearsal() {
        return rehearsal;
    }

    public void arm(long targetEpochMillis, int targetYear, boolean rehearsal) {
        this.armed = true;
        this.rehearsal = rehearsal;
        this.targetEpochMillis = targetEpochMillis;
        this.targetYear = targetYear;
        this.nextLaunchSecond = CountdownTimeHelper.START_SECONDS;
        this.finaleTicks = 0;
        this.notifiedOneMinute = false;
        this.notifiedReady = false;

        // If armed inside the final 30s window, skip already-missed launches cleanly
        long now = System.currentTimeMillis();
        while (this.nextLaunchSecond >= 0 && CountdownTimeHelper.launchEpochMillis(targetEpochMillis, this.nextLaunchSecond) + 350L < now) {
            this.nextLaunchSecond--;
        }
        setChanged();
    }

    public void disarm() {
        this.armed = false;
        this.finaleTicks = 0;
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CountdownFireworkBlockEntity be) {
        if (!be.armed || !(level instanceof ServerLevel sl)) {
            return;
        }
        long now = System.currentTimeMillis();
        Direction facing = state.getValue(CountdownFireworkBlock.FACING);
        // Audience stands on `facing` side looking toward `facing.getOpposite()`
        float audienceYaw = facing.getOpposite().toYRot();

        // Post-midnight celebration barrage (6 seconds after target time!)
        if (be.nextLaunchSecond < 0) {
            if (now >= be.targetEpochMillis) {
                be.finaleTicks++;
                if (be.finaleTicks == 1) {
                    broadcastNearby(sl, pos, "§6§l🎉 新年快乐！" + be.targetYear + " 大吉！岁岁平安，万事如意！");
                }
                if (be.finaleTicks <= 120 && be.finaleTicks % 10 == 0) {
                    FireworkPalette[] palettes = FireworkPalette.values();
                    FireworkPattern[] patterns = {
                            FireworkPattern.BROCADE, FireworkPattern.WILLOW,
                            FireworkPattern.PEONY, FireworkPattern.DOUBLE_RING,
                            FireworkPattern.HEART, FireworkPattern.FU_BURST
                    };
                    int idx = be.finaleTicks / 10;
                    double ox = (sl.random.nextDouble() - 0.5) * 1.0;
                    double oz = (sl.random.nextDouble() - 0.5) * 1.0;
                    GrandMortarShellEntity shell = new GrandMortarShellEntity(
                            sl, pos.getX() + 0.5 + ox, pos.getY() + 1.15, pos.getZ() + 0.5 + oz,
                            palettes[idx % palettes.length],
                            patterns[idx % patterns.length],
                            1.85F, 30, audienceYaw
                    );
                    shell.setDeltaMovement(
                            (sl.random.nextDouble() - 0.5) * 0.42,
                            1.58 + sl.random.nextDouble() * 0.14,
                            (sl.random.nextDouble() - 0.5) * 0.42
                    );
                    sl.addFreshEntity(shell);
                    sl.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 2.0F, 0.8F + sl.random.nextFloat() * 0.35F);
                }
                if (be.finaleTicks >= 130) {
                    be.armed = false;
                    be.finaleTicks = 0;
                    sl.setBlock(pos, state.setValue(CountdownFireworkBlock.LIT, false), Block.UPDATE_ALL);
                    be.setChanged();
                }
            }
            return;
        }

        long remToTarget = be.targetEpochMillis - now;

        // Friendly heads-up messages & warning fuse sparks
        if (!be.rehearsal && !be.notifiedOneMinute && remToTarget <= 60_000L && remToTarget > 35_000L) {
            be.notifiedOneMinute = true;
            broadcastNearby(sl, pos, "§e距离 " + be.targetYear + " 年还有最后 1 分钟！倒计时烟花已就绪！");
        }
        if (!be.notifiedReady && remToTarget <= 35_000L && remToTarget > 30_000L) {
            be.notifiedReady = true;
            broadcastNearby(sl, pos, "§6§l✦ 倒计时即将开始！请抬头仰望夜空！");
        }
        if (remToTarget <= 35_000L && remToTarget > 0 && sl.getGameTime() % 3 == 0) {
            ModNetworking.broadcastFountainBurst(sl, new FountainBurstPayload(
                    pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
                    FountainBurstPayload.KIND_FUSE, FireworkPalette.CRIMSON_GOLD, 1.1F
            ));
        }

        // Launch exact countdown shells compensated for flight time so they BURST at exact target - N*1000 ms!
        while (be.nextLaunchSecond >= 0 && now >= CountdownTimeHelper.launchEpochMillis(be.targetEpochMillis, be.nextLaunchSecond)) {
            int sec = be.nextLaunchSecond;
            long burstTime = CountdownTimeHelper.burstEpochMillis(be.targetEpochMillis, sec);
            int flightTicks = CountdownTimeHelper.computeFlightTicks(now, burstTime);

            if (sec == 0) {
                launchNewYearSalvo(sl, pos, be.targetYear, flightTicks, audienceYaw);
            } else {
                launchCountdownDigit(sl, pos, sec, flightTicks, audienceYaw);
            }

            be.nextLaunchSecond--;
            be.setChanged();
        }
    }

    private static void launchCountdownDigit(ServerLevel sl, BlockPos pos, int sec, int flightTicks, float audienceYaw) {
        String text = Integer.toString(sec);
        FireworkPalette palette;
        float scale;
        double targetHeight;
        if (sec <= 3) {
            palette = FireworkPalette.CRIMSON_GOLD;
            scale = 2.05F;
            targetHeight = 38.0;
        } else if (sec <= 10) {
            palette = (sec % 2 == 0) ? FireworkPalette.CRIMSON_GOLD : FireworkPalette.RAINBOW_FEST;
            scale = 1.75F;
            targetHeight = 36.0;
        } else {
            FireworkPalette[] rot = {
                    FireworkPalette.CRIMSON_GOLD, FireworkPalette.ROYAL_SAPPHIRE,
                    FireworkPalette.IMPERIAL_JADE, FireworkPalette.VIOLET_DAWN
            };
            palette = rot[sec % rot.length];
            scale = 1.48F;
            targetHeight = 34.0;
        }
        double vy = CountdownTimeHelper.computeLaunchVelocityY(flightTicks, targetHeight);
        CountdownShellEntity shell = new CountdownShellEntity(
                sl, pos.getX() + 0.5, pos.getY() + 1.12, pos.getZ() + 0.5,
                text, palette, scale, flightTicks, audienceYaw, sec <= 3
        );
        shell.setDeltaMovement(0.0, vy, 0.0);
        sl.addFreshEntity(shell);

        ModNetworking.broadcastFountainBurst(sl, new FountainBurstPayload(
                pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
                FountainBurstPayload.KIND_MUZZLE, palette, sec <= 3 ? 2.0F : 1.3F
        ));
        float pitch = sec <= 3 ? 0.65F : (sec <= 10 ? 0.9F : 1.15F);
        sl.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 2.2F, pitch);
    }

    private static void launchNewYearSalvo(ServerLevel sl, BlockPos pos, int year, int flightTicks, float audienceYaw) {
        // Center hero: exact year number (e.g., "2027") bursting AT exact 00:00:00.000!
        double vyCenter = CountdownTimeHelper.computeLaunchVelocityY(flightTicks, 40.0);
        CountdownShellEntity hero = new CountdownShellEntity(
                sl, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5,
                Integer.toString(year), FireworkPalette.CRIMSON_GOLD, 1.95F, flightTicks, audienceYaw, true
        );
        hero.setDeltaMovement(0.0, vyCenter, 0.0);
        sl.addFreshEntity(hero);

        // Flanking celebratory aerial bursts timed to arrive at the exact same millisecond!
        double yawRad = Math.toRadians(audienceYaw);
        double rightX = -Math.cos(yawRad);
        double rightZ = -Math.sin(yawRad);
        double sideVy = CountdownTimeHelper.computeLaunchVelocityY(flightTicks, 34.0);
        double highVy = CountdownTimeHelper.computeLaunchVelocityY(flightTicks, 48.0);

        FireworkPattern[] sidePatterns = {FireworkPattern.FU_BURST, FireworkPattern.BROCADE, FireworkPattern.WILLOW, FireworkPattern.HEART};
        FireworkPalette[] sidePalettes = {FireworkPalette.CRIMSON_GOLD, FireworkPalette.RAINBOW_FEST, FireworkPalette.IMPERIAL_JADE, FireworkPalette.VIOLET_DAWN};
        double[] rightOffsets = {-0.45, 0.45, -0.22, 0.22};
        double[] vys = {sideVy, sideVy, highVy, highVy};

        for (int i = 0; i < 4; i++) {
            GrandMortarShellEntity shell = new GrandMortarShellEntity(
                    sl, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5,
                    sidePalettes[i], sidePatterns[i], i == 0 ? 2.1F : 1.85F, flightTicks, audienceYaw
            );
            shell.setDeltaMovement(rightX * rightOffsets[i], vys[i], rightZ * rightOffsets[i]);
            sl.addFreshEntity(shell);
        }

        ModNetworking.broadcastFountainBurst(sl, new FountainBurstPayload(
                pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
                FountainBurstPayload.KIND_MUZZLE, FireworkPalette.RAINBOW_FEST, 2.8F
        ));
        sl.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 3.0F, 0.6F);
        sl.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.85F, 1.5F);
    }

    private static void broadcastNearby(ServerLevel sl, BlockPos pos, String message) {
        Component comp = Component.literal(message);
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5;
        for (ServerPlayer player : sl.players()) {
            if (player.distanceToSqr(cx, cy, cz) <= 220.0 * 220.0) {
                player.sendSystemMessage(comp);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Armed", armed);
        tag.putBoolean("Rehearsal", rehearsal);
        tag.putLong("TargetMs", targetEpochMillis);
        tag.putInt("TargetYear", targetYear);
        tag.putInt("NextLaunch", nextLaunchSecond);
        tag.putInt("FinaleTicks", finaleTicks);
        tag.putBoolean("Notif1m", notifiedOneMinute);
        tag.putBoolean("NotifReady", notifiedReady);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.armed = tag.getBoolean("Armed");
        this.rehearsal = tag.getBoolean("Rehearsal");
        this.targetEpochMillis = tag.getLong("TargetMs");
        this.targetYear = tag.getInt("TargetYear");
        if (this.targetYear <= 0) {
            this.targetYear = 2027;
        }
        this.nextLaunchSecond = tag.getInt("NextLaunch");
        this.finaleTicks = tag.getInt("FinaleTicks");
        this.notifiedOneMinute = tag.getBoolean("Notif1m");
        this.notifiedReady = tag.getBoolean("NotifReady");
    }
}
