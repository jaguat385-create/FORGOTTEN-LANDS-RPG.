package br.com.mkd.backpack;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class PlacedBackpackBlockEntity extends BlockEntity {
    private ItemStack backpackStack = ItemStack.EMPTY;

    public PlacedBackpackBlockEntity(BlockPos pos, BlockState state) {
        super(BackpackBlocks.PLACED_BACKPACK_ENTITY.get(), pos, state);
    }

    public void setBackpackStack(ItemStack stack) {
        backpackStack = stack.copy();
        setChanged();
    }

    public ItemStack takeBackpackStack() {
        ItemStack result = backpackStack;
        backpackStack = ItemStack.EMPTY;
        setChanged();
        return result;
    }

    public ItemStack getBackpackStack() {
        return backpackStack;
    }

    public boolean hasContents() {
        if (backpackStack.isEmpty()) return false;
        CompoundTag root = backpackStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!root.contains("BackpackInventory")) return false;
        SimpleContainer stored = new SimpleContainer(BackpackStorage.TOTAL_SLOTS);
        ContainerHelper.loadAllItems(root.getCompound("BackpackInventory"), stored.getItems(),
                level.registryAccess());
        return stored.getItems().stream().anyMatch(stack -> !stack.isEmpty());
    }

    /**
     * Moves as many stored stacks as possible into the player's inventory.
     * Any stack that does not fit remains safely stored in the placed backpack.
     */
    public boolean returnContentsTo(Player player) {
        if (backpackStack.isEmpty() || level == null) return false;
        CustomData custom = backpackStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag root = custom.copyTag();
        if (!root.contains("BackpackInventory")) return false;

        SimpleContainer stored = new SimpleContainer(BackpackStorage.TOTAL_SLOTS);
        ContainerHelper.loadAllItems(root.getCompound("BackpackInventory"), stored.getItems(),
                level.registryAccess());

        boolean movedAny = false;
        for (int i = 0; i < stored.getContainerSize(); i++) {
            ItemStack storedStack = stored.getItem(i);
            if (storedStack.isEmpty()) continue;

            ItemStack remainder = storedStack.copy();
            player.getInventory().add(remainder);
            if (remainder.getCount() != storedStack.getCount() || remainder.isEmpty()) {
                movedAny = true;
                stored.setItem(i, remainder.isEmpty() ? ItemStack.EMPTY : remainder);
            }
        }

        if (!movedAny) return false;

        CustomData.update(DataComponents.CUSTOM_DATA, backpackStack, tag -> {
            if (stored.isEmpty()) {
                tag.remove("BackpackInventory");
            } else {
                CompoundTag inventoryTag = new CompoundTag();
                ContainerHelper.saveAllItems(inventoryTag, stored.getItems(), level.registryAccess());
                tag.put("BackpackInventory", inventoryTag);
            }
        });
        setChanged();
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!backpackStack.isEmpty()) {
            tag.put("BackpackStack", backpackStack.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        backpackStack = tag.contains("BackpackStack")
                ? ItemStack.parse(registries, tag.getCompound("BackpackStack")).orElse(ItemStack.EMPTY)
                : ItemStack.EMPTY;
    }
}
