package br.com.mkd;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import br.com.mkd.backpack.BackpackItems;
import br.com.mkd.backpack.BackpackMenus;
import br.com.mkd.weight.GameplayEvents;
import br.com.mkd.weight.WeightTooltipEvents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(MKD.MOD_ID)
public final class MKD {
    public static final String MOD_ID = "mkd";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MKD(IEventBus modEventBus) {
        MKDCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        BackpackItems.ITEMS.register(modEventBus);
        BackpackMenus.MENUS.register(modEventBus);
        NeoForge.EVENT_BUS.register(new GameplayEvents());
        NeoForge.EVENT_BUS.register(new WeightTooltipEvents());
        LOGGER.info("MKD loaded: backpack item, storage menu and carry-weight events registered");
    }
}
