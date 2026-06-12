package com.bookmymy.client.gui.screens.inventory;

import com.bookmymy.world.inventory.ModularBookshelfMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ModularBookshelfScreen extends AbstractContainerScreen<ModularBookshelfMenu> {
    private static final int PANEL_COLOR = 0xFFC7A36B;
    private static final int PANEL_DARK = 0xFF4B321D;
    private static final int SLOT_COLOR = 0xFF8B6840;
    private static final int SLOT_INNER = 0xFF2A2018;

    public ModularBookshelfScreen(ModularBookshelfMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 168;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 74;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;
        guiGraphics.fill(left, top, left + this.imageWidth, top + this.imageHeight, PANEL_DARK);
        guiGraphics.fill(left + 3, top + 3, left + this.imageWidth - 3, top + this.imageHeight - 3, PANEL_COLOR);
        guiGraphics.fill(left + 6, top + 15, left + this.imageWidth - 6, top + 73, 0xFF5D4228);
        guiGraphics.fill(left + 6, top + 82, left + this.imageWidth - 6, top + 163, 0xFF5D4228);

        drawSlotGrid(guiGraphics, left + 7, top + 17, 3, 9);
        drawSlotGrid(guiGraphics, left + 7, top + 84, 3, 9);
        drawSlotGrid(guiGraphics, left + 7, top + 142, 1, 9);
    }

    private static void drawSlotGrid(GuiGraphics guiGraphics, int x, int y, int rows, int columns) {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int slotX = x + column * 18;
                int slotY = y + row * 18;
                guiGraphics.fill(slotX, slotY, slotX + 18, slotY + 18, SLOT_COLOR);
                guiGraphics.fill(slotX + 1, slotY + 1, slotX + 17, slotY + 17, SLOT_INNER);
            }
        }
    }
}
