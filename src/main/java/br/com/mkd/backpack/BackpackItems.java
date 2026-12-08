package br.com.mkd.backpack;

import br.com.mkd.MKD;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

public final class BackpackItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MKD.MOD_ID);

    public static final DeferredItem<Item> BACKPACK = ITEMS.register("backpack",
            () -> new BackpackItem(new Item.Properties().stacksTo(1).equippable(EquipmentSlot.CHEST)));

    private BackpackItems() {}
}
