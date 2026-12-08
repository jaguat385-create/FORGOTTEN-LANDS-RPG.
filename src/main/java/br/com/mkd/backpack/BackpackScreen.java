package br.com.mkd.backpack;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BackpackScreen extends AbstractContainerScreen<BackpackMenu> {
    private static final int TAB_X = 8;
    private static final int TAB_Y = 16;
    private static final int TAB_WIDTH = 36;
    private static final int TAB_GAP = 3;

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

        for (int page = 0; page < BackpackStorage.SECTION_COUNT; page++) {
            int x = TAB_X + page * (TAB_WIDTH + TAB_GAP);
            boolean selected = menu.getActivePage() == page;
            int color = selected ? 0xFFB08A54 : 0xFF514638;
            graphics.fill(left + x, top + TAB_Y, left + x + TAB_WIDTH, top + TAB_Y + 18, color);
            graphics.fill(left + x + 1, top + TAB_Y + 1, left + x + TAB_WIDTH - 1,
                    top + TAB_Y + 17, selected ? 0xFF6B5438 : 0xFF30291F);
            graphics.drawCenteredString(font, Integer.toString(page + 1),
                    left + x + TAB_WIDTH / 2, top + TAB_Y + 5, 0xFFF1E2C5);
        }

        int columns = new int[]{3, 3, 6, 9}[menu.getActivePage()];
        int rows = menu.getActivePage() == 2 || menu.getActivePage() == 3 ? 3 : 3;
        drawSlotGrid(graphics, left, top, 8, 42, columns, rows);
    }

    private void drawSlotGrid(GuiGraphics graphics, int left, int top,
                              int startX, int startY, int columns, int rows) {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int x = left + startX + column * 18;
                int y = top + startY + row * 18;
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
        String[] keys = {
                "screen.mkd.backpack.tab.small_1",
                "screen.mkd.backpack.tab.small_2",
                "screen.mkd.backpack.tab.medium",
                "screen.mkd.backpack.tab.large"
        };
        graphics.drawString(font, Component.translatable(keys[menu.getActivePage()]),
                8, 135, 0xFFD6C3A2, false);
        graphics.drawString(font, Component.translatable("screen.mkd.backpack.weight",
                String.format(java.util.Locale.ROOT, "%.2f", menu.getStorageWeightKg()), "50.00"),
                190, 135, 0xFFF1E2C5, false);
        graphics.drawString(font, playerInventoryTitle, 98, inventoryLabelY, 0xFFF1E2C5, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            double relativeX = mouseX - leftPos;
            double relativeY = mouseY - topPos;
            if (relativeY >= TAB_Y && relativeY < TAB_Y + 18) {
                for (int page = 0; page < BackpackStorage.SECTION_COUNT; page++) {
                    int x = TAB_X + page * (TAB_WIDTH + TAB_GAP);
                    if (relativeX >= x && relativeX < x + TAB_WIDTH) {
                        if (minecraft != null && minecraft.gameMode != null && minecraft.player != null) {
                            menu.clickMenuButton(minecraft.player, page);
                            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, page);
                        }
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
