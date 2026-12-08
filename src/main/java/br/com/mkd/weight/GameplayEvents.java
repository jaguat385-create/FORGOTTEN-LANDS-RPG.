package br.com.mkd.weight;

import br.com.mkd.backpack.BackpackItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.EntityItemPickupEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class GameplayEvents {
    private static final String CAPACITY_KEY = "mkdCarryCapacityKg";
    private static final String CROUCH_KEY = "mkdWasCrouching";
    private static final ResourceLocation ENCUMBRANCE_ID = ResourceLocation.fromNamespaceAndPath("mkd", "encumbrance");

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;

        double capacity = getCapacity(player);
        double carried = totalPlayerWeight(player);
        boolean crouching = player.isCrou crouching();
        boolean wasCrouching = player.getPersistentData().getBoolean(CROUCH_KEY);

        if (crouching && !wasCrouching && carried > 0.0) {
            capacity += carried * 0.02;
            player.getPersistentData().putDouble(CAPACITY_KEY, capacity);
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "message.mkd.training", String.format(java.util.Locale.ROOT, "%.2f", carried * 0.02),
                    String.format(java.util.Locale.ROOT, "%.2f", capacity)), true);
        }
        player.getPersistentData().putBoolean(CROUCH_KEY, crouching);

        double multiplier = Math.max(0.0, Math.min(1.0, 1.0 - carried / (capacity * 2.0)));
        AttributeInstance movement = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movement != null) {
            movement.removeModifier(ENCUMBRANCE_ID);
            if (multiplier < 0.9999) {
                movement.addTransientModifier(new AttributeModifier(ENCUMBRANCE_ID,
                        multiplier - 1.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
    }

    @SubscribeEvent
    public void onItemPickup(EntityItemPickupEvent event) {
        Player player = event.getEntity();
        ItemStack incoming = event.getItem().getItem();
        double current = totalPlayerWeight(player);
        double capacity = getCapacity(player);
        double added = stackWeight(incoming);
        if (current >= capacity - 1.0e-6 || current + added > capacity + 1.0e-6) {
            event.setCanceled(true);
        }
    }

    public static double getCapacity(Player player) {
        if (!player.getPersistentData().contains(CAPACITY_KEY)) {
            player.getPersistentData().putDouble(CAPACITY_KEY, CarryProgress.STARTING_CAPACITY_KG);
        }
        return Math.max(CarryProgress.STARTING_CAPACITY_KG,
                player.getPersistentData().getDouble(CAPACITY_KEY));
    }

    public static double totalPlayerWeight(Player player) {
        double total = 0.0;
        for (ItemStack stack : player.getInventory().items) total += stackWeight(stack);
        for (ItemStack stack : player.getInventory().armor) total += stackWeight(stack);
        for (ItemStack stack : player.getInventory().offhand) total += stackWeight(stack);
        return total;
    }

    public static double stackWeight(ItemStack stack) {
        if (stack.isEmpty()) return 0.0;
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        double weight = WeightRules.stackWeightKg(id, stack.getCount());
        if (stack.is(BackpackItems.BACKPACK.get())) {
            var custom = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
            if (custom != null) {
                var root = custom.copyTag();
                if (root.contains("BackpackInventory")) {
                    var items = net.minecraft.world.ContainerHelper.loadAllItems(
                            root.getCompound("BackpackInventory"), net.minecraft.core.NonNullList.withSize(
                                    108, ItemStack.EMPTY), playerRegistry(stack));
                    for (ItemStack stored : items) weight += stackWeight(stored);
                }
            }
        }
        return weight;
    }

    private static net.minecraft.core.HolderLookup.Provider playerRegistry(ItemStack stack) {
        return net.minecraft.server.MinecraftServer.getServer().registryAccess();
    }
}
