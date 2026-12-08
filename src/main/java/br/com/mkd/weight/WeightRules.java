package br.com.mkd.weight;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Item mass in kilograms per item. Explicit values take priority, then
 * material/category rules estimate every vanilla and modded item.
 */
public final class WeightRules {
    private static final double DEFAULT_ITEM_KG = 0.25;
    private record WeightProfile(double baseKg, double multiplier) {}
    private static final Map<String, WeightProfile> OVERRIDES = new ConcurrentHashMap<>();

    static {
        // Bags and containers
        set("mkd:backpack", 1.50);
        set("minecraft:bundle", 0.15);
        set("minecraft:shulker_box", 2.50);
        set("minecraft:ender_chest", 35.00);
        set("minecraft:chest", 4.00);
        set("minecraft:trapped_chest", 4.20);
        set("minecraft:barrel", 5.00);
        set("minecraft:hopper", 8.00);
        set("minecraft:chest_minecart", 18.00);

        // Raw resources and processed materials
        set("minecraft:feather", 0.01);
        set("minecraft:string", 0.02);
        set("minecraft:stick", 0.05);
        set("minecraft:flint", 0.10);
        set("minecraft:coal", 0.30);
        set("minecraft:charcoal", 0.25);
        set("minecraft:raw_iron", 0.80);
        set("minecraft:raw_copper", 0.80);
        set("minecraft:raw_gold", 1.00);
        set("minecraft:iron_ingot", 0.80);
        set("minecraft:copper_ingot", 0.80);
        set("minecraft:gold_ingot", 0.80);
        set("minecraft:netherite_ingot", 1.20);
        set("minecraft:iron_nugget", 0.08);
        set("minecraft:gold_nugget", 0.08);
        set("minecraft:diamond", 0.10);
        set("minecraft:emerald", 0.10);
        set("minecraft:lapis_lazuli", 0.05);
        set("minecraft:quartz", 0.10);
        set("minecraft:amethyst_shard", 0.05);
        set("minecraft:ancient_debris", 3.00);
        set("minecraft:obsidian", 8.00);
        set("minecraft:crying_obsidian", 8.00);

        // Common building blocks
        set("minecraft:stone", 1.50);
        set("minecraft:cobblestone", 1.50);
        set("minecraft:deepslate", 2.00);
        set("minecraft:cobbled_deepslate", 2.00);
        set("minecraft:dirt", 1.20);
        set("minecraft:coarse_dirt", 1.20);
        set("minecraft:rooted_dirt", 1.30);
        set("minecraft:grass_block", 1.50);
        set("minecraft:mud", 1.50);
        set("minecraft:sand", 1.20);
        set("minecraft:red_sand", 1.20);
        set("minecraft:gravel", 1.30);
        set("minecraft:clay", 1.50);
        set("minecraft:bricks", 2.00);
        set("minecraft:glass", 1.00);
        set("minecraft:iron_block", 9.00);
        set("minecraft:gold_block", 9.00);
        set("minecraft:copper_block", 9.00);
        set("minecraft:diamond_block", 9.00);
        set("minecraft:netherite_block", 18.00);
        set("minecraft:anvil", 50.00);
        set("minecraft:chipped_anvil", 45.00);
        set("minecraft:damaged_anvil", 40.00);

        // Food: realistic single-serving masses
        set("minecraft:apple", 0.18);
        set("minecraft:golden_apple", 0.20);
        set("minecraft:enchanted_golden_apple", 0.20);
        set("minecraft:bread", 0.30);
        set("minecraft:cookie", 0.03);
        set("minecraft:melon_slice", 0.20);
        set("minecraft:carrot", 0.10);
        set("minecraft:golden_carrot", 0.10);
        set("minecraft:potato", 0.18);
        set("minecraft:baked_potato", 0.18);
        set("minecraft:beetroot", 0.08);
        set("minecraft:beetroot_soup", 0.50);
        set("minecraft:mushroom_stew", 0.50);
        set("minecraft:rabbit_stew", 0.55);
        set("minecraft:suspicious_stew", 0.50);
        set("minecraft:pumpkin_pie", 0.45);
        set("minecraft:cake", 1.20);
        set("minecraft:rotten_flesh", 0.25);
        set("minecraft:spider_eye", 0.02);
        set("minecraft:egg", 0.06);
        set("minecraft:honey_bottle", 0.35);
        set("minecraft:milk_bucket", 1.10);
        set("minecraft:water_bucket", 1.10);
        set("minecraft:lava_bucket", 1.10);
        set("minecraft:powder_snow_bucket", 1.10);

        // Mob drops and natural materials
        set("minecraft:bone", 0.12);
        set("minecraft:bone_meal", 0.02);
        set("minecraft:leather", 0.25);
        set("minecraft:rabbit_hide", 0.05);
        set("minecraft:rabbit_foot", 0.08);
        set("minecraft:ink_sac", 0.05);
        set("minecraft:glow_ink_sac", 0.05);
        set("minecraft:slime_ball", 0.10);
        set("minecraft:ender_pearl", 0.10);
        set("minecraft:blaze_rod", 0.12);
        set("minecraft:ghast_tear", 0.10);
        set("minecraft:gunpowder", 0.10);
        set("minecraft:nautilus_shell", 0.10);
        set("minecraft:prismarine_shard", 0.08);
        set("minecraft:prismarine_crystals", 0.05);
        set("minecraft:nether_star", 0.30);
        set("minecraft:elytra", 2.00);
        set("minecraft:totem_of_undying", 0.30);

        // Transportation and heavy equipment
        set("minecraft:oak_boat", 12.00);
        set("minecraft:chest_boat", 16.00);
        set("minecraft:minecart", 18.00);
        set("minecraft:hopper_minecart", 25.00);
        set("minecraft:furnace_minecart", 25.00);
        set("minecraft:tnt_minecart", 22.00);
        set("minecraft:command_block_minecart", 25.00);
        set("minecraft:bell", 8.00);
        set("minecraft:conduit", 15.00);
        set("minecraft:beacon", 25.00);
        set("minecraft:respawn_anchor", 20.00);
        set("minecraft:lodestone", 20.00);
    }

    private WeightRules() {}

    /** Sets a real-world estimated base mass; the MKD multiplier is selected automatically. */
    public static void set(String itemId, double baseKilograms) {
        set(itemId, baseKilograms, multiplierFor(itemId));
    }

    /** Sets base mass and gameplay multiplier separately. */
    public static void set(String itemId, double baseKilograms, double multiplier) {
        if (itemId == null || itemId.isBlank()
                || !Double.isFinite(baseKilograms) || baseKilograms < 0
                || !Double.isFinite(multiplier) || multiplier < 1.0 || multiplier > 2.0) {
            throw new IllegalArgumentException("Item ID, non-negative base mass and multiplier from 1.0 to 2.0 are required");
        }
        OVERRIDES.put(normalize(itemId), new WeightProfile(baseKilograms, multiplier));
    }

    /** Exposes the estimated real-world mass before the MKD gameplay multiplier. */
    public static double baseWeightKg(String itemId) {
        String id = normalize(itemId);
        WeightProfile profile = OVERRIDES.get(id);
        return profile != null ? profile.baseKg() : estimatedBaseWeightKg(id);
    }

    /** Returns the applied MKD multiplier (x1.5 for ordinary items, x2 for heavy items). */
    public static double multiplier(String itemId) {
        WeightProfile profile = OVERRIDES.get(normalize(itemId));
        return profile != null ? profile.multiplier() : multiplierFor(itemId);
    }

    private static double multiplierFor(String itemId) {
        String path = normalize(itemId).substring(normalize(itemId).indexOf(':') + 1);
        if (path.contains("ore") || path.contains("anvil")
                || path.endsWith("_block") && contains(path, "iron", "gold", "copper", "diamond", "emerald", "netherite")
                || contains(path, "minecart", "furnace", "beacon", "respawn_anchor", "lodestone", "obsidian")
                || path.equals("hopper") || path.equals("bell") || path.equals("conduit")) {
            return 2.0;
        }
        return 1.5;
    }

    public static double unitWeightKg(String itemId) {
        String id = normalize(itemId);
        String path = id.substring(id.indexOf(':') + 1);
        if (path.equals("air") || path.endsWith("_air")) return 0.0;
        double recipeWeight = RecipeWeightCache.get(id);
        if (Double.isFinite(recipeWeight)) return recipeWeight;
        WeightProfile explicit = OVERRIDES.get(id);
        if (explicit != null) return explicit.baseKg() * explicit.multiplier();
        return estimatedBaseWeightKg(id) * multiplierFor(id);
    }

    private static double estimatedBaseWeightKg(String id) {
        String path = id.substring(id.indexOf(':') + 1);

        // Armor is estimated by material and piece.
        if (endsWith(path, "_helmet", "_chestplate", "_leggings", "_boots")) {
            double material = armorMaterial(path);
            if (path.endsWith("_helmet")) return material * 0.75;
            if (path.endsWith("_chestplate")) return material * 1.65;
            if (path.endsWith("_leggings")) return material * 1.35;
            return material * 0.65;
        }

        // Tools and weapons: the head material matters more than the handle.
        if (endsWith(path, "_sword")) return toolMaterial(path) * 1.15;
        if (endsWith(path, "_pickaxe", "_axe", "_shovel", "_hoe")) {
            double factor = path.endsWith("_axe") ? 1.45 : path.endsWith("_pickaxe") ? 1.35
                    : path.endsWith("_shovel") ? 0.85 : 0.75;
            return toolMaterial(path) * factor;
        }
        if (path.endsWith("_bow")) return 0.35;
        if (path.equals("crossbow")) return 1.50;
        if (path.equals("trident")) return 2.00;
        if (path.equals("shield")) return 3.00;
        if (path.equals("mace")) return 4.00;
        if (path.equals("fishing_rod")) return 0.40;
        if (path.equals("brush")) return 0.25;
        if (path.equals("shears")) return 0.35;
        if (path.equals("flint_and_steel")) return 0.20;

        // Wood and crafted building pieces.
        if (endsWith(path, "_log", "_wood", "_stem", "_hyphae")) return 2.00;
        if (endsWith(path, "_planks")) return 1.20;
        if (endsWith(path, "_stairs", "_fence", "_fence_gate", "_door", "_trapdoor")) return 1.50;
        if (endsWith(path, "_slab")) return 0.70;
        if (endsWith(path, "_pressure_plate", "_button")) return 0.20;
        if (endsWith(path, "_sign", "_hanging_sign")) return 0.60;
        if (endsWith(path, "_boat", "_chest_boat")) return 12.00;
        if (path.endsWith("_leaves")) return 0.15;
        if (path.endsWith("_sapling") || path.endsWith("_propagule")) return 0.05;

        // Ores, stone, metals and manufactured blocks.
        if (path.contains("ore")) return 3.00;
        if (path.endsWith("_block")) {
            if (contains(path, "iron", "gold", "copper", "diamond", "emerald", "netherite")) return 9.00;
            if (contains(path, "coal", "redstone", "lapis", "quartz", "amethyst")) return 4.00;
            return 2.00;
        }
        if (contains(path, "stone", "deepslate", "granite", "diorite", "andesite", "tuff", "basalt")) return 1.50;
        if (contains(path, "sand", "gravel", "dirt", "mud", "clay", "snow")) return 1.20;
        if (contains(path, "glass", "pane")) return 0.50;
        if (contains(path, "anvil")) return 40.00;
        if (contains(path, "furnace", "smoker", "blast_furnace", "dispenser", "dropper")) return 12.00;

        // Food, crops, plants and mob drops.
        if (contains(path, "soup", "stew", "salad")) return 0.50;
        if (contains(path, "fish", "salmon", "cod", "tropical", "meat", "beef", "porkchop",
                "chicken", "mutton", "rabbit")) return 0.40;
        if (contains(path, "bread", "pie", "cake")) return 0.35;
        if (contains(path, "apple", "carrot", "potato", "beetroot", "melon", "pumpkin")) return 0.18;
        if (contains(path, "seed", "flower", "petal", "tulip", "daisy", "orchid", "poppy")) return 0.03;
        if (contains(path, "sapling", "mushroom", "roots", "vines", "lichen", "grass", "fern")) return 0.05;
        if (contains(path, "feather", "string", "paper")) return 0.02;
        if (contains(path, "bone", "leather", "hide", "flesh")) return 0.20;
        if (contains(path, "bucket")) return 1.00;
        if (contains(path, "boat", "minecart")) return 12.00;
        if (contains(path, "banner", "carpet", "wool")) return 0.50;
        if (contains(path, "bed")) return 2.00;
        if (contains(path, "book")) return 0.35;
        if (contains(path, "potion", "bottle")) return 0.30;

        // Generic modded items receive a modest but non-zero mass.
        return DEFAULT_ITEM_KG;
    }

    public static double stackWeightKg(String itemId, int count) {
        if (count < 0) throw new IllegalArgumentException("count cannot be negative");
        return unitWeightKg(itemId) * count;
    }

    private static double toolMaterial(String path) {
        if (path.startsWith("wooden_")) return 0.90;
        if (path.startsWith("stone_")) return 1.30;
        if (path.startsWith("iron_")) return 1.80;
        if (path.startsWith("golden_")) return 1.40;
        if (path.startsWith("diamond_")) return 2.00;
        if (path.startsWith("netherite_")) return 2.40;
        return 1.20;
    }

    private static double armorMaterial(String path) {
        if (path.startsWith("leather_")) return 0.65;
        if (path.startsWith("chainmail_")) return 1.20;
        if (path.startsWith("iron_")) return 2.00;
        if (path.startsWith("golden_")) return 1.80;
        if (path.startsWith("diamond_")) return 2.60;
        if (path.startsWith("netherite_")) return 3.00;
        if (path.startsWith("turtle_")) return 1.00;
        return 1.50;
    }

    private static boolean endsWith(String value, String... suffixes) {
        for (String suffix : suffixes) if (value.endsWith(suffix)) return true;
        return false;
    }

    private static boolean contains(String value, String... parts) {
        for (String part : parts) if (value.contains(part)) return true;
        return false;
    }

    private static String normalize(String id) {
        String value = id.toLowerCase(java.util.Locale.ROOT);
        return value.indexOf(':') >= 0 ? value : "minecraft:" + value;
    }
}
