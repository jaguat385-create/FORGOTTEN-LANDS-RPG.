package br.com.mkd;

import br.com.mkd.backpack.BackpackMenus;
import br.com.mkd.backpack.BackpackScreen;
import br.com.mkd.weight.GameplayEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = MKD.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MKDClientEvents {
    private MKDClientEvents() {}

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(BackpackMenus.BACKPACK.get(), BackpackScreen::new);
    }

    @EventBusSubscriber(modid = MKD.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static final class InventoryOverlay {
        private InventoryOverlay() {}

        @SubscribeEvent
        public static void drawCarryCapacity(ContainerScreenEvent.Render.Foreground event) {
            if (!(event.getContainerScreen() instanceof InventoryScreen screen)) return;
            var player = Minecraft.getInstance().player;
            if (player == null) return;

            double current = GameplayEvents.totalPlayerWeight(player);
            double capacity = GameplayEvents.getCapacity(player);
            double ratio = Math.max(0.0, Math.min(1.0, current / capacity));
            int x = screen.getGuiLeft() + 88;
            int y = screen.getGuiTop() + 17;
            var graphics = event.getGuiGraphics();

            graphics.fill(x - 2, y - 2, x + 84, y + 17, 0xD0201B16);
            graphics.drawString(Minecraft.getInstance().font,
                    Component.translatable("gui.mkd.carry.label",
                            String.format(java.util.Locale.ROOT, "%.1f", current),
                            String.format(java.util.Locale.ROOT, "%.1f", capacity)),
                    x, y, current >= capacity ? 0xFFFF7777 : 0xFFF0E2C8, false);
            graphics.fill(x, y + 11, x + 80, y + 15, 0xFF51483C);
            graphics.fill(x, y + 11, x + (int) (80 * ratio), y + 15,
                    ratio >= 1.0 ? 0xFFB83D35 : 0xFFC5A66D);
        }
    }
}
