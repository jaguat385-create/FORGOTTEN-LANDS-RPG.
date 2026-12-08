package br.com.mkd.weight;

import br.com.mkd.backpack.BackpackMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public final class WeightTooltipEvents {
    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !(minecraft.player.containerMenu instanceof BackpackMenu)) return;

        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;
        double unit = WeightRules.unitWeightKg(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        double total = unit * stack.getCount();
        event.getToolTip().add(Component.translatable("tooltip.mkd.weight.unit",
                String.format(java.util.Locale.ROOT, "%.2f", unit)));
        event.getToolTip().add(Component.translatable("tooltip.mkd.weight.stack",
                String.format(java.util.Locale.ROOT, "%.2f", total)));
    }
}
