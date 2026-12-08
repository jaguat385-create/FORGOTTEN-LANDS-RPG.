package br.com.mkd;

import br.com.mkd.backpack.BackpackItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class MKDCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MKD.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MKD_TAB =
            CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mkd.main"))
                    .icon(() -> new ItemStack(BackpackItems.BACKPACK.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(BackpackItems.BACKPACK.get());
                        output.accept(BackpackItems.MKD_LEATHER.get());
                        output.accept(BackpackItems.COPPER_COIN.get());
                        output.accept(BackpackItems.SILVER_COIN.get());
                    })
                    .build());

    private MKDCreativeTabs() {}
}
