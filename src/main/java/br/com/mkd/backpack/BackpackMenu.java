package br.com.mkd.backpack;

import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.MenuType;

public class BackpackMenu extends AbstractContainerMenu {
    private final Inventory playerInventory;
    private final int backpackSlot;
    private final ItemStack backpackStack;
    private final SimpleContainer storage = new SimpleContainer(BackpackStorage.TOTAL_SLOTS);

    public BackpackMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(containerId, inventory, data.readVarInt());
    }

    public BackpackMenu(int containerId, Inventory inventory, int backpackSlot) {
        super(BackpackMenus.BACKPACK.get(), containerId);
        this.playerInventory = inventory;
        this.backpackSlot = backpackSlot;
        this.backpackStack = getStackAt(inventory, backpackSlot);
        loadStorage();

        // Four independent compartments, each containing 27 slots (9 x 3).
        for (int section = 0; section < 4; section++) {
            int sectionX = 8 + (section % 2) * 166;
            int sectionY = 18 + (section / 2) * 58;
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 9; column++) {
                    int index = section * 27 + row * 9 + column;
                    addSlot(new Slot(storage, index, sectionX + column * 18, sectionY + row * 18));
                }
            }
        }

        // Player inventory and hotbar.
        int inventoryStartY = 160;
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9,
                        98 + column * 18, inventoryStartY + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 98 + column * 18, inventoryStartY + 58));
        }
    }

    private static ItemStack getStackAt(Inventory inventory, int slot) {
        if (slot == 40) return inventory.offhand.get(0);
        if (slot >= 0 && slot < inventory.items.size()) return inventory.items.get(slot);
        return ItemStack.EMPTY;
    }

    private void loadStorage() {
        if (backpackStack.isEmpty() || !backpackStack.is(BackpackItems.BACKPACK.get())) return;
        CustomData custom = backpackStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag root = custom.copyTag();
        if (root.contains("BackpackInventory")) {
            ContainerHelper.loadAllItems(root.getCompound("BackpackInventory"), storage.getItems(),
                    playerInventory.player.registryAccess());
        }
    }

    private void saveStorage() {
        if (backpackStack.isEmpty() || !backpackStack.is(BackpackItems.BACKPACK.get())) return;
        CustomData.update(DataComponents.CUSTOM_DATA, backpackStack, root -> {
            CompoundTag inventoryTag = new CompoundTag();
            ContainerHelper.saveAllItems(inventoryTag, storage.getItems(),
                    playerInventory.player.registryAccess());
            root.put("BackpackInventory", inventoryTag);
        });
    }

    public double getStorageWeightKg() {
        return storage.getItems().stream().filter(stack -> !stack.isEmpty())
                .mapToDouble(stack -> br.com.mkd.weight.WeightRules.stackWeightKg(
                        net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
                        stack.getCount())).sum();
    }

    @Override
    public void removed(Player player) {
        saveStorage();
        super.removed(player);
    }

    @Override
    public boolean stillValid(Player player) {
        return !backpackStack.isEmpty() && backpackStack.is(BackpackItems.BACKPACK.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack empty = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return empty;
        ItemStack original = slot.getItem();
        ItemStack copy = original.copy();

        if (index < BackpackStorage.TOTAL_SLOTS) {
            if (!moveItemStackTo(original, BackpackStorage.TOTAL_SLOTS, slots.size(), true)) return empty;
        } else {
            if (!moveItemStackTo(original, 0, BackpackStorage.TOTAL_SLOTS, false)) return empty;
        }

        if (original.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (original.getCount() == copy.getCount()) return empty;
        slot.onTake(player, original);
        saveStorage();
        return copy;
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == storage) saveStorage();
    }
}
