package com.springfestival.couplet;

import com.springfestival.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CoupletItem extends BlockItem {
    private final CoupletType defaultType;

    public CoupletItem(Block block, CoupletType defaultType, Properties properties) {
        super(block, properties);
        this.defaultType = defaultType;
    }

    public CoupletData getCoupletData(ItemStack stack) {
        CoupletData data = stack.get(ModDataComponents.COUPLET_DATA.get());
        return data != null ? data : CoupletData.defaultFor(defaultType);
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player,
                                                  ItemStack stack, BlockState state) {
        boolean handled = super.updateCustomBlockEntityTag(pos, level, player, stack, state);
        if (level.getBlockEntity(pos) instanceof CoupletBlockEntity be) {
            be.setData(getCoupletData(stack));
            return true;
        }
        return handled;
    }

    @Override
    public Component getName(ItemStack stack) {
        CoupletData data = getCoupletData(stack);
        String label = switch (data.type()) {
            case UPPER -> "上联";
            case LOWER -> "下联";
            case HORIZONTAL -> "横批";
            case FU -> data.inverted() ? "倒福" : "福字";
        };
        return Component.literal(label + "「" + data.text() + "」")
                .withStyle(data.style() == CoupletStyle.IMPERIAL_YELLOW ? ChatFormatting.YELLOW : ChatFormatting.GOLD);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CoupletData data = getCoupletData(stack);
        tooltip.add(Component.literal("底纹：" + data.style().getDisplayName() + "  墨色：" + data.ink().getDisplayName())
                .withStyle(ChatFormatting.GRAY));
        if (data.type() == CoupletType.FU) {
            tooltip.add(Component.literal(data.inverted() ? "状态：倒贴（福到了）" : "状态：正贴")
                    .withStyle(ChatFormatting.RED));
            tooltip.add(Component.literal("贴墙后空手右键可切换正/倒贴")
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            String sizeLabel = data.type().isVertical()
                    ? (data.wideOrTall() ? "大门双格联" : "单格小联")
                    : (data.wideOrTall() ? "双开门宽幅横批" : "标准横批");
            tooltip.add(Component.literal("尺寸：" + sizeLabel).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("贴墙后潜行+右键可微调对齐")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
