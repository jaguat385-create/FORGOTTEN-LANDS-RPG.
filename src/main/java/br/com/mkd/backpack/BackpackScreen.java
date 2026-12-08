package br.com.mkd.backpack;

import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;

public class BackpackScreen extends AbstractContainerScreen<BackpackMenu> {
    public BackpackScreen(BackpackMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 340;
        this.imageHeight = 236;
        this.inventoryLabelY = 148;
        this.titleLabelX = 8;
        this.titleLabelY = 5;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = leftPos;
        int top = topPos;
        graphics.fill(left, top, left + imageWidth, top + imageHeight, 0xFF24201B);
        graphics.fill(left + 2, top + 2, left + imageWidth - 2, top + imageHeight - 2, 0xFF39332B);
        graphics.fill(left + 5, top + 14, left + imageWidth - 5, top + 132, 0xFF171512);
        graphics.fill(left + 5, top + 140, left + imageWidth - 5, top + imageHeight - 5, 0xFF171512);

        // Minecraft-style recessed frames behind every backpack compartment slot.
        drawSlotGrid(graphics, left, top, 8, 18, 3, 3);
        drawSlotGrid(graphics, left, top, 80, 18, 3, 3);
        drawSlotGrid(graphics, left, top, 8, 76, 6, 3);
        drawSlotGrid(graphics, left, top, 130, 18, 9, 3);

        // Borders visually separate the compartments.
        graphics.fill(left + 70, top + 16, left + 72, top + 70, 0xFF75634B);
        graphics.fill(left + 124, top + 16, left + 126, top + 70, 0xFF75634B);
        graphics.fill(left + 8, top + 72, left + 116, top + 74, 0xFF75634B);
    }

    private void drawSlotGrid(GuiGraphics graphics, int left, int top,
                              int startX, int startY, int columns, int rows) {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int x = left + startX + column * 18;
                int y = top + startY + row * 18;
                // Dark outer rim, subtle highlight, and recessed center like vanilla slots.
                graphics.fill(x, y, x + 18, y + 18, 0xFF080808);
                graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
                graphics.fill(x + 1, y + 1, x + 16, y + 16, 0xFF373737);
                graphics.fill(x + 2, y + 2, x + 16, y + 16, 0xFF1B1B1B);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFF1E2C5, false);
        graphics.drawString(font, Component.translatable("screen.mkd.backpack.compartments"),
                8, 135, 0xFFD6C3A2, false);
        graphics.drawString(font, Component.translatable("screen.mkd.backpack.weight",
                String.format(java.util.Locale.ROOT, "%.2f", menu.getStorageWeightKg()), "50.00"),
                190, 135, 0xFFF1E2C5, false);
        graphics.drawString(font, playerInventoryTitle, 98, inventoryLabelY, 0xFFF1E2C5, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
