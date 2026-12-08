package br.com.mkd.backpack;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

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
