package br.com.mkd;

import br.com.mkd.backpack.BackpackMenus;
import br.com.mkd.backpack.BackpackScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = MKD.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MKDClientEvents {
    private MKDClientEvents() {}

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(BackpackMenus.BACKPACK.get(), BackpackScreen::new);
    }
}
