package br.com.mkd.backpack;

import br.com.mkd.MKD;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class BackpackBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MKD.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MKD.MOD_ID);

    public static final DeferredHolder<Block, PlacedBackpackBlock> PLACED_BACKPACK =
            BLOCKS.register("placed_backpack", () -> new PlacedBackpackBlock(
                    BlockBehaviour.Properties.of().strength(1.0F).noOcclusion().sound(SoundType.WOOL)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlacedBackpackBlockEntity>> PLACED_BACKPACK_ENTITY =
            BLOCK_ENTITIES.register("placed_backpack",
                    () -> BlockEntityType.Builder.of(PlacedBackpackBlockEntity::new,
                            PLACED_BACKPACK.get()).build(null));

    private BackpackBlocks() {}
}
