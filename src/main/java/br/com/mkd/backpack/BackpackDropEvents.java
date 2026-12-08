package br.com.mkd.backpack;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;

public final class BackpackDropEvents {
    @SubscribeEvent
    public void onBackpackToss(ItemTossEvent event) {
        ItemEntity droppedEntity = event.getEntity();
        ItemStack droppedStack = droppedEntity.getItem();
        if (!droppedStack.is(BackpackItems.BACKPACK.get())) return;
        if (!(event.getPlayer().level() instanceof ServerLevel level)) return;

        BlockPos position = event.getPlayer().blockPosition();
        if (!level.getBlockState(position).canBeReplaced()) {
            position = position.above();
        }
        if (!level.getBlockState(position).canBeReplaced()) return;

        boolean placed = level.setBlock(position,
                BackpackBlocks.PLACED_BACKPACK.get().defaultBlockState(), 3);
        if (!placed) return;

        if (level.getBlockEntity(position) instanceof PlacedBackpackBlockEntity blockEntity) {
            blockEntity.setBackpackStack(droppedStack.copy());
            event.setCanceled(true);
        } else {
            level.removeBlock(position, false);
        }
    }
}
