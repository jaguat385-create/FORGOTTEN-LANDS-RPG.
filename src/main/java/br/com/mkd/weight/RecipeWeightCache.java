package br.com.mkd.weight;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

/**
 * Derives the mass of recipe outputs from the total mass of their ingredients.
 * Items without a recipe continue to use their explicit/category estimate.
 */
public final class RecipeWeightCache {
    private static final Map<String, Double> DERIVED = new HashMap<>();
    private static RecipeManager lastManager;

    private RecipeWeightCache() {}

    public static synchronized void refresh(RecipeManager manager, HolderLookup.Provider registries) {
        if (manager == lastManager) return;
        Map<String, Double> next = new HashMap<>();
        for (RecipeHolder<?> holder : manager.getRecipes()) {
            ItemStack result = holder.value().getResultItem(registries);
            if (result.isEmpty()) continue;

            double ingredientsKg = 0.0;
            boolean valid = true;
            for (Ingredient ingredient : holder.value().getIngredients()) {
                if (ingredient.isEmpty()) continue;
                double lightestOption = Double.POSITIVE_INFINITY;
                for (ItemStack option : ingredient.getItems()) {
                    if (!option.isEmpty()) {
                        String id = BuiltInRegistries.ITEM.getKey(option.getItem()).toString();
                        lightestOption = Math.min(lightestOption,
                                WeightRules.unitWeightKg(id) * option.getCount());
                    }
                }
                if (!Double.isFinite(lightestOption)) {
                    valid = false;
                    break;
                }
                ingredientsKg += lightestOption;
            }
            if (!valid || ingredientsKg <= 0.0) continue;

            String resultId = BuiltInRegistries.ITEM.getKey(result.getItem()).toString();
            double perItem = ingredientsKg / result.getCount();
            // If multiple recipes create the same item, use the lightest valid recipe.
            next.merge(resultId, perItem, Math::min);
        }
        DERIVED.clear();
        DERIVED.putAll(next);
        lastManager = manager;
    }

    public static synchronized double get(String itemId) {
        return DERIVED.getOrDefault(itemId.toLowerCase(java.util.Locale.ROOT), Double.NaN);
    }
}
