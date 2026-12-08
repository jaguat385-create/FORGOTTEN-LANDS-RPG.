package br.com.mkd.backpack;

import br.com.mkd.MKD;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

public final class BackpackItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MKD.MOD_ID);

    public static final DeferredItem<Item> BACKPACK = ITEMS.register("backpack",
            () -> new BackpackItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> MKD_LEATHER = ITEMS.register("leather",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> COPPER_COIN = ITEMS.register("copper_coin",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> SILVER_COIN = ITEMS.register("silver_coin",
            () -> new Item(new Item.Properties()));

    private BackpackItems() {}
}
