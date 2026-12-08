package br.com.mkd.backpack;

import br.com.mkd.weight.RecipeWeightCache;
import br.com.mkd.weight.WeightRules;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.List;

public class BackpackMenu extends AbstractContainerMenu {
    private static final int[] SECTION_STARTS = {0, 9, 18, 36};
    private static final int[] SECTION_COLUMNS = {3, 3, 6, 9};

    private final Inventory playerInventory;
    private final ItemStack backpackStack;
    private final SimpleContainer storage = new SimpleContainer(BackpackStorage.TOTAL_SLOTS);
    private final List<Slot> backpackSlots = new ArrayList<>(BackpackStorage.TOTAL_SLOTS);
    private int activePage;

    public BackpackMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(containerId, inventory, data.readVarInt());
    }

    public BackpackMenu(int containerId, Inventory inventory, int backpackSlot) {
        super(BackpackMenus.BACKPACK.get(), containerId);
        this.playerInventory = inventory;
        this.backpackStack = getStackAt(inventory, backpackSlot);
        RecipeWeightCache.refresh(inventory.player.level().getRecipeManager(),
                inventory.player.level().registryAccess());
        loadStorage();

        // Four independent pages backed by one persistent 63-slot inventory.
        addCompartment(0, 9);
        addCompartment(9, 9);
        addCompartment(18, 18);
        addCompartment(36, 27);
        updateSlotVisibility();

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

        addDataSlot(new DataSlot() {
            @Override
            public int get() { return activePage; }

            @Override
            public void set(int value) {
                activePage = Math.max(0, Math.min(3, value));
                updateSlotVisibility();
            }
        });
    }

    private void addCompartment(int firstSlot, int size) {
        for (int slot = 0; slot < size; slot++) {
            backpackSlots.add(addSlot(new BackpackSlot(storage, firstSlot + slot, -10000, -10000)));
        }
    }

    private void updateSlotVisibility() {
        int start = SECTION_STARTS[activePage];
        int end = start + BackpackStorage.SECTION_SIZES[activePage];
        int columns = SECTION_COLUMNS[activePage];
        for (int i = 0; i < backpackSlots.size(); i++) {
            Slot slot = backpackSlots.get(i);
            if (i >= start && i < end) {
                int pageIndex = i - start;
                slot.x = 8 + (pageIndex % columns) * 18;
                slot.y = 42 + (pageIndex / columns) * 18;
            } else {
                slot.x = -10000;
                slot.y = -10000;
            }
        }
    }

    public int getActivePage() {
        return activePage;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id < 0 || id >= BackpackStorage.SECTION_COUNT) return false;
        activePage = id;
        updateSlotVisibility();
        return true;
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

    /** Sums all four pages, not just the currently visible page. */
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
            int start = SECTION_STARTS[activePage];
            int end = start + BackpackStorage.SECTION_SIZES[activePage];
            if (!moveItemStackTo(original, start, end, false)) return empty;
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
