package br.com.mkd.backpack;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class PlacedBackpackBlock extends Block implements EntityBlock {
    public PlacedBackpackBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PlacedBackpackBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof PlacedBackpackBlockEntity backpackEntity)) {
            return InteractionResult.FAIL;
        }

        // Normal click: empty the backpack into the player's inventory, leaving the backpack placed.
        if (!player.isCrouching()) {
            boolean moved = backpackEntity.returnContentsTo(player);
            if (!moved) {
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "message.mkd.backpack.no_items_or_inventory_full"), true);
                return InteractionResult.FAIL;
            }
            if (backpackEntity.hasContents()) {
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "message.mkd.backpack.some_items_remaining"), true);
            }
            return InteractionResult.CONSUME;
        }

        // Crouch + click: pick up the backpack block itself.
        if (player.getInventory().getFreeSlot() < 0) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "message.mkd.backpack.inventory_full"), true);
            return InteractionResult.FAIL;
        }

        ItemStack backpack = backpackEntity.takeBackpackStack();
        if (backpack.isEmpty()) return InteractionResult.FAIL;
        if (!player.getInventory().add(backpack)) {
            backpackEntity.setBackpackStack(backpack);
            return InteractionResult.FAIL;
        }

        level.removeBlock(pos, false);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos,
                         BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof PlacedBackpackBlockEntity backpackEntity
                    && level instanceof ServerLevel serverLevel) {
                ItemStack backpack = backpackEntity.takeBackpackStack();
                if (!backpack.isEmpty()) {
                    Containers.dropItemStack(serverLevel, pos.getX() + 0.5,
                            pos.getY() + 0.5, pos.getZ() + 0.5, backpack);
                }
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
