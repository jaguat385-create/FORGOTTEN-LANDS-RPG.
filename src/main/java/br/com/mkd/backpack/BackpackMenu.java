package br.com.mkd.backpack;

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
import br.com.mkd.weight.WeightRules;
import net.minecraft.core.registries.BuiltInRegistries;

public class BackpackMenu extends AbstractContainerMenu {
    private final Inventory playerInventory;
    private final ItemStack backpackStack;
    private final SimpleContainer storage = new SimpleContainer(BackpackStorage.TOTAL_SLOTS);

    public BackpackMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(containerId, inventory, data.readVarInt());
    }

    public BackpackMenu(int containerId, Inventory inventory, int backpackSlot) {
        super(BackpackMenus.BACKPACK.get(), containerId);
        this.playerInventory = inventory;
        this.backpackStack = getStackAt(inventory, backpackSlot);
        loadStorage();

        // Compartments: small 3x3, small 3x3, medium 6x3, large 9x3.
        addCompartment(0, 3, 8, 18);
        addCompartment(9, 3, 80, 18);
        addCompartment(18, 6, 8, 76);
        addCompartment(36, 9, 130, 18);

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

    private void addCompartment(int firstSlot, int columns, int x, int y) {
        for (int slot = 0; slot < BackpackStorage.SECTION_SIZES[
                firstSlot == 0 ? 0 : firstSlot == 9 ? 1 : firstSlot == 18 ? 2 : 3]; slot++) {
            int row = slot / columns;
            int column = slot % columns;
            addSlot(new BackpackSlot(storage, firstSlot + slot,
                    x + column * 18, y + row * 18));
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
                    playerInventory.player.level().registryAccess());
        }
    }

    private void saveStorage() {
        if (backpackStack.isEmpty() || !backpackStack.is(BackpackItems.BACKPACK.get())) return;
        CustomData.update(DataComponents.CUSTOM_DATA, backpackStack, root -> {
            CompoundTag inventoryTag = new CompoundTag();
            ContainerHelper.saveAllItems(inventoryTag, storage.getItems(),
                    playerInventory.player.level().registryAccess());
            root.put("BackpackInventory", inventoryTag);
        });
    }

    public double getStorageWeightKg() {
        return storage.getItems().stream().filter(stack -> !stack.isEmpty())
                .mapToDouble(stack -> WeightRules.stackWeightKg(
                        BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), stack.getCount())).sum();
    }

    private final class BackpackSlot extends Slot {
        private BackpackSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack incoming) {
            if (incoming.isEmpty() || incoming.is(BackpackItems.BACKPACK.get())) return false;
            ItemStack existing = storage.getItem(getSlotIndex());
            double current = getStorageWeightKg();
            if (!existing.isEmpty()) {
                current -= WeightRules.stackWeightKg(
                        BuiltInRegistries.ITEM.getKey(existing.getItem()).toString(), existing.getCount());
            }
            double proposed = existing.isEmpty() ? incoming.getCount() : existing.getCount() + incoming.getCount();
            double unit = WeightRules.unitWeightKg(BuiltInRegistries.ITEM.getKey(incoming.getItem()).toString());
            return current + proposed * unit <= BackpackStorage.MAX_WEIGHT_KG + 1.0e-6;
        }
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
