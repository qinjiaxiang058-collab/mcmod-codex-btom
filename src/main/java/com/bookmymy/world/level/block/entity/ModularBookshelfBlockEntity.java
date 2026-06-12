package com.bookmymy.world.level.block.entity;

import com.bookmymy.registry.ModBlockEntities;
import com.bookmymy.registry.ModBlocks;
import com.bookmymy.registry.ModTags;
import com.bookmymy.world.inventory.ModularBookshelfMenu;
import com.bookmymy.world.level.block.ModularBookshelfBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class ModularBookshelfBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_COUNT = 27;
    private static final String ITEMS_TAG = "Items";

    private boolean suppressAppearanceUpdates;
    private final ItemStackHandler items = new ItemStackHandler(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(ModTags.Items.BOOKSHELF_STORABLE);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (suppressAppearanceUpdates) {
                ModularBookshelfBlockEntity.this.setChanged();
            } else {
                ModularBookshelfBlockEntity.this.updateAppearance();
            }
        }
    };

    public ModularBookshelfBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.MODULAR_BOOKSHELF.get(), pos, blockState);
    }

    public ItemStackHandler getItems() {
        return this.items;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.book_my_my.modular_bookshelf");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ModularBookshelfMenu(
                containerId,
                playerInventory,
                this.items,
                ContainerLevelAccess.create(player.level(), this.worldPosition)
        );
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(ITEMS_TAG, this.items.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(ITEMS_TAG)) {
            this.items.deserializeNBT(registries, tag.getCompound(ITEMS_TAG));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        this.saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        this.loadAdditional(tag, registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.updateNeighbourForOutputSignal(this.worldPosition, this.getBlockState().getBlock());
        }
    }

    public void updateAppearance() {
        if (this.level == null || this.level.isClientSide) {
            return;
        }

        BlockState state = this.getBlockState();
        if (!ModBlocks.isModularBookshelf(state.getBlock())) {
            this.setChanged();
            return;
        }

        int itemCount = this.countStoredItems();
        int stage = calculateFillStage(itemCount);
        int variant = stage == 0 ? 0 : Math.floorMod(Mth.getSeed(this.worldPosition) + itemCount * 31 + this.countStoredMaps() * 17, 3);
        BlockState newState = state
                .setValue(ModularBookshelfBlock.FILL_STAGE, stage)
                .setValue(ModularBookshelfBlock.VISUAL_VARIANT, variant);

        if (newState != state) {
            this.level.setBlock(this.worldPosition, newState, Block.UPDATE_ALL);
        }
        this.setChanged();
    }

    public void dropContents(Level level, BlockPos pos) {
        this.suppressAppearanceUpdates = true;
        try {
            for (int slot = 0; slot < this.items.getSlots(); slot++) {
                ItemStack stack = this.items.getStackInSlot(slot);
                if (!stack.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack.copy());
                    this.items.setStackInSlot(slot, ItemStack.EMPTY);
                }
            }
        } finally {
            this.suppressAppearanceUpdates = false;
        }
        this.setChanged();
    }

    public int getComparatorSignal() {
        int itemCount = this.countStoredItems();
        if (itemCount <= 0) {
            return 0;
        }
        return Mth.ceil(itemCount * 15.0F / SLOT_COUNT);
    }

    private int countStoredItems() {
        int count = 0;
        for (int slot = 0; slot < this.items.getSlots(); slot++) {
            if (!this.items.getStackInSlot(slot).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    private int countStoredMaps() {
        int count = 0;
        for (int slot = 0; slot < this.items.getSlots(); slot++) {
            ItemStack stack = this.items.getStackInSlot(slot);
            if (stack.is(Items.MAP) || stack.is(Items.FILLED_MAP)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static int calculateFillStage(int itemCount) {
        if (itemCount <= 0) {
            return 0;
        }
        if (itemCount <= 8) {
            return 1;
        }
        if (itemCount <= 18) {
            return 2;
        }
        return 3;
    }
}
