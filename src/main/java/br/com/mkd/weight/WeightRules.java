package br.com.mkd.weight;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central item-weight policy. Values are kilograms per single item.
 * Explicit values override the category rules; every unknown item receives
 * a non-zero fallback so modded items are never weightless.
 */
public final class WeightRules {
    private static final double UNKNOWN_ITEM_KG = 0.10;
    private static final Map<String, Double> OVERRIDES = new ConcurrentHashMap<>();

    static {
        // Lightweight materials and food
        set("mkd:backpack", 1.50);
        set("minecraft:feather", 0.01);
        set("minecraft:string", 0.02);
        set("minecraft:stick", 0.05);
        set("minecraft:apple", 0.20);
        set("minecraft:bread", 0.30);
        set("minecraft:rotten_flesh", 0.25);
        set("minecraft:iron_ingot", 0.50);
        set("minecraft:gold_ingot", 0.50);
        set("minecraft:diamond", 0.10);
        set("minecraft:netherite_ingot", 1.00);
        set("minecraft:oak_log", 2.00);
        set("minecraft:stone", 1.00);
        set("minecraft:cobblestone", 1.00);
        set("minecraft:iron_block", 9.00);
        set("minecraft:anvil", 50.00);
    }

    private WeightRules() {}

    public static void set(String itemId, double kilograms) {
        if (itemId == null || itemId.isBlank() || !Double.isFinite(kilograms) || kilograms < 0) {
            throw new IllegalArgumentException("Item ID and a non-negative finite weight are required");
        }
        OVERRIDES.put(normalize(itemId), kilograms);
    }

    public static double unitWeightKg(String itemId) {
        String id = normalize(itemId);
        Double explicit = OVERRIDES.get(id);
        if (explicit != null) return explicit;

        String path = id.substring(id.indexOf(':') + 1);
        if (path.endsWith("_sword") || path.endsWith("_pickaxe") || path.endsWith("_axe")
                || path.endsWith("_shovel") || path.endsWith("_hoe")) return 1.50;
        if (path.endsWith("_helmet") || path.endsWith("_boots")) return 1.50;
        if (path.endsWith("_chestplate") || path.endsWith("_leggings")) return 3.00;
        if (path.endsWith("_log") || path.endsWith("_wood") || path.endsWith("_stem")) return 2.00;
        if (path.endsWith("_planks") || path.endsWith("_slab")) return 1.00;
        if (path.endsWith("_stairs") || path.endsWith("_fence") || path.endsWith("_door")) return 1.50;
        if (path.endsWith("_ore") || path.endsWith("_block")) return 4.00;
        if (path.contains("raw_")) return 1.00;
        if (path.contains("soup") || path.contains("stew")) return 0.50;
        if (path.contains("fish") || path.contains("meat") || path.contains("beef")
                || path.contains("porkchop") || path.contains("chicken")) return 0.40;
        if (path.contains("flower") || path.contains("seeds") || path.contains("petal")) return 0.03;
        if (path.contains("boat") || path.contains("minecart")) return 8.00;
        if (path.contains("bucket")) return 1.00;
        return UNKNOWN_ITEM_KG;
    }

    public static double stackWeightKg(String itemId, int count) {
        if (count < 0) throw new IllegalArgumentException("count cannot be negative");
        return unitWeightKg(itemId) * count;
    }

    private static String normalize(String id) {
        String value = id.toLowerCase(java.util.Locale.ROOT);
        return value.indexOf(':') >= 0 ? value : "minecraft:" + value;
    }
}
