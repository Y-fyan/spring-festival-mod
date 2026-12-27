package com.springfestival.couplet;

import com.springfestival.registry.ModBlocks;
import com.springfestival.registry.ModItems;
import com.springfestival.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CoupletTableMenu extends AbstractContainerMenu {
    public static final int SLOT_PAPER = 0;
    public static final int SLOT_INK = 1;

    private final Container inputContainer;
    private final ContainerLevelAccess access;
    private final BlockPos tablePos;

    public CoupletTableMenu(int containerId, Inventory playerInv, FriendlyByteBuf extraData) {
        this(containerId, playerInv, extraData.readBlockPos());
    }

    public CoupletTableMenu(int containerId, Inventory playerInv, BlockPos pos) {
        super(ModMenuTypes.COUPLET_TABLE.get(), containerId);
        this.tablePos = pos;
        this.access = ContainerLevelAccess.create(playerInv.player.level(), pos);
        this.inputContainer = new SimpleContainer(2) {
            @Override
            public void setChanged() {
                super.setChanged();
                CoupletTableMenu.this.slotsChanged(this);
            }
        };

        // Material slots positioned inside the left side of the 262x220 GUI
        this.addSlot(new Slot(inputContainer, SLOT_PAPER, 18, 131) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.RED_PAPER.get());
            }
        });
        this.addSlot(new Slot(inputContainer, SLOT_INK, 44, 131) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.GOLD_INK.get());
            }
        });

        // Player inventory (3x9)
        int invX = 88;
        int invY = 131;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, invX + col * 18, invY + row * 18));
            }
        }
        // Hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, invX + col * 18, invY + 58));
        }
    }

    public Container getInputContainer() {
        return inputContainer;
    }

    public BlockPos getTablePos() {
        return tablePos;
    }

    public boolean hasMaterialsFor(boolean fullSet, Player player) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        int paperNeeded = fullSet ? 3 : 1;
        return inputContainer.getItem(SLOT_PAPER).getCount() >= paperNeeded
                && inputContainer.getItem(SLOT_INK).getCount() >= 1;
    }

    public void consumeMaterials(boolean fullSet, Player player) {
        if (player.getAbilities().instabuild) {
            return;
        }
        int paperNeeded = fullSet ? 3 : 1;
        inputContainer.removeItem(SLOT_PAPER, paperNeeded);
        inputContainer.removeItem(SLOT_INK, 1);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < 2) {
                if (!this.moveItemStackTo(stack, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (stack.is(ModItems.RED_PAPER.get())) {
                if (!this.moveItemStackTo(stack, SLOT_PAPER, SLOT_PAPER + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (stack.is(ModItems.GOLD_INK.get())) {
                if (!this.moveItemStackTo(stack, SLOT_INK, SLOT_INK + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < 29) {
                if (!this.moveItemStackTo(stack, 29, 38, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 2, 29, false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
        }
        return result;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.inputContainer));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.COUPLET_TABLE.get());
    }
}
