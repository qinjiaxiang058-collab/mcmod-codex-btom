package com.bookmymy.world.inventory;

import com.bookmymy.registry.ModBlocks;
import com.bookmymy.registry.ModMenus;
import com.bookmymy.registry.ModTags;
import com.bookmymy.world.level.block.entity.ModularBookshelfBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ModularBookshelfMenu extends AbstractContainerMenu {
    private static final int BOOKSHELF_ROWS = 3;
    private static final int BOOKSHELF_COLUMNS = 9;
    private static final int BOOKSHELF_SLOT_COUNT = ModularBookshelfBlockEntity.SLOT_COUNT;
    private static final int PLAYER_INVENTORY_ROWS = 3;
    private static final int PLAYER_INVENTORY_COLUMNS = 9;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = PLAYER_INVENTORY_ROWS * PLAYER_INVENTORY_COLUMNS;
    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final int PLAYER_INVENTORY_START = BOOKSHELF_SLOT_COUNT;
    private static final int HOTBAR_START = PLAYER_INVENTORY_START + PLAYER_INVENTORY_SLOT_COUNT;
    private static final int HOTBAR_END = HOTBAR_START + HOTBAR_SLOT_COUNT;

    private final ContainerLevelAccess access;

    public ModularBookshelfMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new ItemStackHandler(BOOKSHELF_SLOT_COUNT), ContainerLevelAccess.NULL);
    }

    public ModularBookshelfMenu(int containerId, Inventory playerInventory, IItemHandler bookshelfInventory, ContainerLevelAccess access) {
        super(ModMenus.MODULAR_BOOKSHELF.get(), containerId);
        if (bookshelfInventory.getSlots() != BOOKSHELF_SLOT_COUNT) {
            throw new IllegalArgumentException("Modular bookshelf inventory must have exactly " + BOOKSHELF_SLOT_COUNT + " slots");
        }
        this.access = access;

        for (int row = 0; row < BOOKSHELF_ROWS; row++) {
            for (int column = 0; column < BOOKSHELF_COLUMNS; column++) {
                int slot = column + row * BOOKSHELF_COLUMNS;
                this.addSlot(new BookshelfStorageSlot(bookshelfInventory, slot, 8 + column * 18, 18 + row * 18));
            }
        }

        int playerInventoryY = 85;
        for (int row = 0; row < PLAYER_INVENTORY_ROWS; row++) {
            for (int column = 0; column < PLAYER_INVENTORY_COLUMNS; column++) {
                int slot = column + row * PLAYER_INVENTORY_COLUMNS + HOTBAR_SLOT_COUNT;
                this.addSlot(new Slot(playerInventory, slot, 8 + column * 18, playerInventoryY + row * 18));
            }
        }

        int hotbarY = 143;
        for (int column = 0; column < HOTBAR_SLOT_COUNT; column++) {
            this.addSlot(new Slot(playerInventory, column, 8 + column * 18, hotbarY));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return this.access.evaluate(
                (level, pos) -> ModBlocks.isModularBookshelf(level.getBlockState(pos).getBlock())
                        && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D,
                true
        );
    }

    @Override
    public ItemStack quickMoveStack(Player player, int quickMovedSlotIndex) {
        ItemStack quickMovedStack = ItemStack.EMPTY;
        Slot quickMovedSlot = this.slots.get(quickMovedSlotIndex);

        if (quickMovedSlot != null && quickMovedSlot.hasItem()) {
            ItemStack rawStack = quickMovedSlot.getItem();
            quickMovedStack = rawStack.copy();

            if (quickMovedSlotIndex < BOOKSHELF_SLOT_COUNT) {
                if (!this.moveItemStackTo(rawStack, PLAYER_INVENTORY_START, HOTBAR_END, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (rawStack.is(ModTags.Items.BOOKSHELF_STORABLE)
                    && this.moveOnePerBookshelfSlot(rawStack)) {
                // Moved from player inventory into the bookshelf.
            } else if (quickMovedSlotIndex >= PLAYER_INVENTORY_START && quickMovedSlotIndex < HOTBAR_START) {
                if (!this.moveItemStackTo(rawStack, HOTBAR_START, HOTBAR_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (quickMovedSlotIndex >= HOTBAR_START && quickMovedSlotIndex < HOTBAR_END) {
                if (!this.moveItemStackTo(rawStack, PLAYER_INVENTORY_START, HOTBAR_START, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                return ItemStack.EMPTY;
            }

            if (rawStack.isEmpty()) {
                quickMovedSlot.set(ItemStack.EMPTY);
            } else {
                quickMovedSlot.setChanged();
            }

            if (rawStack.getCount() == quickMovedStack.getCount()) {
                return ItemStack.EMPTY;
            }

            quickMovedSlot.onTake(player, rawStack);
        }

        return quickMovedStack;
    }

    private boolean moveOnePerBookshelfSlot(ItemStack stack) {
        boolean moved = false;
        for (int slotIndex = 0; slotIndex < BOOKSHELF_SLOT_COUNT && !stack.isEmpty(); slotIndex++) {
            Slot slot = this.slots.get(slotIndex);
            if (!slot.hasItem() && slot.mayPlace(stack)) {
                slot.setByPlayer(stack.split(1));
                slot.setChanged();
                moved = true;
            }
        }
        return moved;
    }
}
