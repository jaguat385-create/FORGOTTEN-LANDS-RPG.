package br.com.mkd.weight;

import br.com.mkd.backpack.BackpackItems;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class GameplayEvents {
    private static final String CAPACITY_KEY = "mkdCarryCapacityKg";
    private static final String CROUCH_KEY = "mkdWasCrouching";
    private static final ResourceLocation ENCUMBRANCE_ID =
            ResourceLocation.fromNamespaceAndPath("mkd", "encumbrance");

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        boolean clientSide = player.level().isClientSide;
        if (!clientSide) {
            RecipeWeightCache.refresh(player.level().getRecipeManager(), player.level().registryAccess());
        }

        double capacity = getCapacity(player);
        double carried = totalPlayerWeight(player);
        boolean crouching = player.isCrouching();
        boolean wasCrouching = player.getPersistentData().getBoolean(CROUCH_KEY);

        // One training repetition per press/release of crouch.
        if (crouching && !wasCrouching && carried > 0.0) {
            double gain = carried * 0.02;
            capacity += gain;
            player.getPersistentData().putDouble(CAPACITY_KEY, capacity);
            if (!clientSide) {
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "message.mkd.training",
                        String.format(java.util.Locale.ROOT, "%.2f", gain),
                        String.format(java.util.Locale.ROOT, "%.2f", capacity)), true);
            }
        }
        player.getPersistentData().putBoolean(CROUCH_KEY, crouching);

        // Carrying more mass progressively reduces movement speed.
        double multiplier = Math.max(0.0, Math.min(1.0, 1.0 - carried / (capacity * 2.0)));
        AttributeInstance movement = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movement != null) {
            movement.removeModifier(ENCUMBRANCE_ID);
            if (multiplier < 0.9999) {
                movement.addTransientModifier(new AttributeModifier(ENCUMBRANCE_ID,
                        multiplier - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
    }

    @SubscribeEvent
    public void onItemPickup(ItemEntityPickupEvent.Pre event) {
        Player player = event.getPlayer();
        ItemStack incoming = event.getItemEntity().getItem();
        double current = totalPlayerWeight(player);
        double capacity = getCapacity(player);
        if (current >= capacity - 1.0e-6
                || current + stackWeight(incoming, player) > capacity + 1.0e-6) {
            // The item remains in the world; it is not destroyed or consumed.
            event.setCanPickup(TriState.FALSE);
        }
    }

    public static double getCapacity(Player player) {
        if (!player.getPersistentData().contains(CAPACITY_KEY)) {
            player.getPersistentData().putDouble(CAPACITY_KEY, CarryProgress.STARTING_CAPACITY_KG);
        } else if (player.getPersistentData().getDouble(CAPACITY_KEY) <= 20.0 + 1.0e-6) {
            // Migrate players whose old default capacity was 20 kg; trained players keep their progress.
            player.getPersistentData().putDouble(CAPACITY_KEY, CarryProgress.STARTING_CAPACITY_KG);
        }
        return Math.max(CarryProgress.STARTING_CAPACITY_KG,
                player.getPersistentData().getDouble(CAPACITY_KEY));
    }

    public static double totalPlayerWeight(Player player) {
        double total = 0.0;
        for (ItemStack stack : player.getInventory().items) total += stackWeight(stack, player);
        for (ItemStack stack : player.getInventory().armor) total += stackWeight(stack, player);
        for (ItemStack stack : player.getInventory().offhand) total += stackWeight(stack, player);
        return total;
    }

    public static double stackWeight(ItemStack stack, Player player) {
        if (stack.isEmpty()) return 0.0;
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        double weight = WeightRules.stackWeightKg(id, stack.getCount());

        // Items stored inside the backpack count toward the player's carried mass.
        if (stack.is(BackpackItems.BACKPACK.get())) {
            var custom = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
            if (custom != null) {
                var root = custom.copyTag();
                if (root.contains("BackpackInventory")) {
                    NonNullList<ItemStack> storedItems = NonNullList.withSize(108, ItemStack.EMPTY);
                    net.minecraft.world.ContainerHelper.loadAllItems(
                            root.getCompound("BackpackInventory"), storedItems,
                            player.level().registryAccess());
                    for (ItemStack stored : storedItems) {
                        if (!stored.isEmpty()) {
                            weight += WeightRules.stackWeightKg(
                                    BuiltInRegistries.ITEM.getKey(stored.getItem()).toString(),
                                    stored.getCount());
                        }
                    }
                }
            }
        }
        return weight;
    }
}
