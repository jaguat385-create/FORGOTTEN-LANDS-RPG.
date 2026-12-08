package br.com.mkd;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Entry point for MKD. Gameplay systems are kept in small, testable classes
 * and are connected to NeoForge events as the UI and item assets are added.
 */
@Mod(MKD.MOD_ID)
public final class MKD {
    public static final String MOD_ID = "mkd";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MKD(IEventBus modEventBus) {
        MKDCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        LOGGER.info("MKD loading: backpack and carry-weight foundation");
    }
}
