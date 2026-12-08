package br.com.mkd;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Dedicated creative inventory tab for all MKD content.
 */
public final class MKDCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MKD.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MKD_TAB =
            CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mkd.main"))
                    .icon(() -> new ItemStack(Items.CHEST))
                    .displayItems((parameters, output) -> {
                        // MKD items and blocks will be added here as they are registered.
                    })
                    .build());

    private MKDCreativeTabs() {
    }
}
