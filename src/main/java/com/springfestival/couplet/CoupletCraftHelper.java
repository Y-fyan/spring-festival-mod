package com.springfestival.couplet;

import com.springfestival.network.CraftCoupletPayload;
import com.springfestival.registry.ModDataComponents;
import com.springfestival.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

public final class CoupletCraftHelper {
    private CoupletCraftHelper() {}

    public static void handleCraft(ServerPlayer player, CraftCoupletPayload payload) {
        if (!(player.containerMenu instanceof CoupletTableMenu menu) || !menu.stillValid(player)) {
            return;
        }
        boolean fullSet = payload.craftFullSet();
        if (!menu.hasMaterialsFor(fullSet, player)) {
            int paperNeeded = fullSet ? 3 : 1;
            player.displayClientMessage(
                    Component.literal("§c材料不足！需要 红纸×" + paperNeeded + " 与 金墨×1"),
                    true
            );
            return;
        }

        menu.consumeMaterials(fullSet, player);

        if (fullSet) {
            giveItem(player, makeCoupletStack(
                    CoupletData.sanitized(payload.upperText(), CoupletType.UPPER, payload.style(), payload.ink(), false, payload.wideOrTall())));
            giveItem(player, makeCoupletStack(
                    CoupletData.sanitized(payload.lowerText(), CoupletType.LOWER, payload.style(), payload.ink(), false, payload.wideOrTall())));
            giveItem(player, makeCoupletStack(
                    CoupletData.sanitized(payload.horizontalText(), CoupletType.HORIZONTAL, payload.style(), payload.ink(), false, false)));
            player.displayClientMessage(Component.literal("§6挥毫成联！已生成上联、下联与横批三件套！"), true);
        } else {
            String rawText = switch (payload.coupletType()) {
                case UPPER -> payload.upperText();
                case LOWER -> payload.lowerText();
                case HORIZONTAL -> payload.horizontalText();
                case FU -> payload.fuText();
            };
            CoupletData data = CoupletData.sanitized(rawText, payload.coupletType(), payload.style(), payload.ink(), payload.inverted(), payload.wideOrTall());
            giveItem(player, makeCoupletStack(data));
            player.displayClientMessage(Component.literal("§6已题写：" + data.type().getDisplayName() + "「" + data.text() + "」"), true);
        }

        player.level().playSound(null, player.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT,
                SoundSource.PLAYERS, 0.9F, 1.05F);
    }

    public static ItemStack makeCoupletStack(CoupletData data) {
        ItemStack stack = switch (data.type()) {
            case UPPER, LOWER -> new ItemStack(ModItems.COUPLET_VERTICAL.get());
            case HORIZONTAL -> new ItemStack(ModItems.COUPLET_HORIZONTAL.get());
            case FU -> new ItemStack(ModItems.FU_CHARACTER.get());
        };
        stack.set(ModDataComponents.COUPLET_DATA.get(), data);
        return stack;
    }

    private static void giveItem(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
