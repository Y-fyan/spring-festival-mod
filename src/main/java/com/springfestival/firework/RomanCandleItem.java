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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class RomanCandleItem extends Item {
    public static final int MAX_SHOTS = 8;

    public RomanCandleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            int shotIndex = stack.getDamageValue();
            FireworkPalette[] palettes = FireworkPalette.values();
            FireworkPalette palette = palettes[shotIndex % palettes.length];
            FireworkPattern pattern = (shotIndex == MAX_SHOTS - 1) ? FireworkPattern.STAR : FireworkPattern.PEONY;

            Vec3 look = player.getLookAngle().normalize();
            Vec3 muzzle = player.getEyePosition().add(look.scale(0.85)).add(0, -0.18, 0);

            HandheldShellEntity shell = new HandheldShellEntity(level, muzzle.x, muzzle.y, muzzle.z,
                    palette, pattern, shotIndex == MAX_SHOTS - 1, 18 + level.random.nextInt(10));
            shell.setDeltaMovement(look.scale(1.22).add(
                    (level.random.nextDouble() - 0.5) * 0.06,
                    0.06 + (level.random.nextDouble() - 0.5) * 0.04,
                    (level.random.nextDouble() - 0.5) * 0.06
            ));
            level.addFreshEntity(shell);

            ModNetworking.broadcastFountainBurst(serverLevel, new FountainBurstPayload(
                    muzzle.x, muzzle.y, muzzle.z,
                    FountainBurstPayload.KIND_MUZZLE, palette, 1.0F
            ));
            level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.9F, 1.25F + level.random.nextFloat() * 0.25F);

            player.getCooldowns().addCooldown(this, 9);
            if (!player.getAbilities().instabuild) {
                int next = shotIndex + 1;
                if (next >= MAX_SHOTS) {
                    stack.shrink(1);
                    player.displayClientMessage(Component.literal("§e罗马烛光燃放完毕！"), true);
                } else {
                    stack.setDamageValue(next);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.getDamageValue() > 0;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFFFFB833;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int remaining = MAX_SHOTS - stack.getDamageValue();
        tooltip.add(Component.literal("§7手持右键朝任意方向发射彩光烟花弹").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("§6剩余发数：" + remaining + " / " + MAX_SHOTS).withStyle(ChatFormatting.GOLD));
    }
}
