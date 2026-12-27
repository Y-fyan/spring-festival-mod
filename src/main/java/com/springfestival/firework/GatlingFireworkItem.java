package com.springfestival.firework;

import com.springfestival.network.FountainBurstPayload;
import com.springfestival.network.ModNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class GatlingFireworkItem extends Item {
    public static final int MAX_SHOTS = 36;

    public GatlingFireworkItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            fireShot(serverLevel, player, stack);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remainingUseDuration) {
        if (!(living instanceof Player player) || level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int elapsed = getUseDuration(stack, living) - remainingUseDuration;
        if (elapsed > 0 && elapsed % 3 == 0) {
            boolean exhausted = fireShot(serverLevel, player, stack);
            if (exhausted) {
                player.stopUsingItem();
            }
        }
    }

    private boolean fireShot(ServerLevel level, Player player, ItemStack stack) {
        int shotIndex = stack.getDamageValue();
        boolean isFinale = shotIndex >= MAX_SHOTS - 1;
        boolean isBig = isFinale || ((shotIndex + 1) % 6 == 0);

        FireworkPalette palette = FireworkPalette.values()[shotIndex % FireworkPalette.values().length];
        FireworkPattern pattern;
        if (isFinale) {
            pattern = FireworkPattern.FU_BURST;
        } else if (isBig) {
            pattern = switch ((shotIndex / 6) % 3) {
                case 0 -> FireworkPattern.DOUBLE_RING;
                case 1 -> FireworkPattern.WILLOW;
                default -> FireworkPattern.HEART;
            };
        } else {
            pattern = FireworkPattern.PEONY;
        }

        Vec3 look = player.getLookAngle().normalize();
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        if (right.lengthSqr() < 1e-4) {
            right = new Vec3(1, 0, 0);
        } else {
            right = right.normalize();
        }
        Vec3 muzzle = player.getEyePosition().add(look.scale(0.95)).add(right.scale(0.2)).add(0, -0.22, 0);

        double spread = isFinale ? 0.02 : 0.14;
        Vec3 vel = look.scale(isBig ? 1.38 : 1.48).add(
                (level.random.nextDouble() - 0.5) * spread,
                0.05 + (level.random.nextDouble() - 0.5) * spread,
                (level.random.nextDouble() - 0.5) * spread
        );

        HandheldShellEntity shell = new HandheldShellEntity(
                level, muzzle.x, muzzle.y, muzzle.z,
                palette, pattern, isBig, isFinale ? 26 : (16 + level.random.nextInt(10))
        );
        shell.setDeltaMovement(vel);
        level.addFreshEntity(shell);

        ModNetworking.broadcastFountainBurst(level, new FountainBurstPayload(
                muzzle.x, muzzle.y, muzzle.z,
                FountainBurstPayload.KIND_MUZZLE, palette, isBig ? 1.4F : 0.9F
        ));
        float pitch = 1.45F + (shotIndex % 6) * 0.08F + level.random.nextFloat() * 0.12F;
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH,
                SoundSource.PLAYERS, isBig ? 1.0F : 0.72F, pitch);

        if (!player.getAbilities().instabuild) {
            int next = shotIndex + 1;
            if (next >= MAX_SHOTS) {
                stack.shrink(1);
                player.displayClientMessage(Component.literal("§6★ 新春加特林 36 连发完美谢幕！"), true);
                return true;
            }
            stack.setDamageValue(next);
        }
        return false;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.getDamageValue() > 0;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFFFF4040;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int remaining = MAX_SHOTS - stack.getDamageValue();
        tooltip.add(Component.literal("§c长按右键疯狂 36 连发彩色礼花弹幕！").withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("§7每 6 发附带一发高空大花，压轴发射「福」字礼花！").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("§6剩余发数：" + remaining + " / " + MAX_SHOTS).withStyle(ChatFormatting.GOLD));
    }
}
