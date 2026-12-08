package br.com.mkd.backpack;

import br.com.mkd.weight.WeightRules;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Data model for four backpack compartments: 9 + 9 + 18 + 27 = 63 slots.
 * The 50 kg backpack limit is independent of the player's 35 kg starting capacity.
 */
public final class BackpackStorage {
    public static final int SECTION_COUNT = 4;
    public static final int[] SECTION_SIZES = {9, 9, 18, 27};
    public static final int TOTAL_SLOTS = 63;
    public static final double MAX_WEIGHT_KG = 50.0;

    public record Entry(String itemId, int count, double unitWeightKg) {
        public Entry {
            Objects.requireNonNull(itemId, "itemId");
            if (count <= 0 || !Double.isFinite(unitWeightKg) || unitWeightKg < 0) {
                throw new IllegalArgumentException("Invalid backpack entry");
            }
        }
        public double weightKg() { return count * unitWeightKg; }
    }

    private final List<Entry> slots = new ArrayList<>(Collections.nCopies(TOTAL_SLOTS, null));

    public double weightKg() {
        return slots.stream().filter(Objects::nonNull).mapToDouble(Entry::weightKg).sum();
    }

    public int occupiedSlots() {
        return (int) slots.stream().filter(Objects::nonNull).count();
    }

    public Entry get(int section, int slot) {
        return slots.get(index(section, slot));
    }

    /** Inserts a whole stack into an empty slot, or leaves storage unchanged. */
    public boolean insert(int section, int slot, String itemId, int count) {
        int index = index(section, slot);
        if (slots.get(index) != null || count <= 0) return false;
        double unit = WeightRules.unitWeightKg(itemId);
        Entry entry = new Entry(itemId, count, unit);
        if (weightKg() + entry.weightKg() > MAX_WEIGHT_KG + 1.0e-9) return false;
        slots.set(index, entry);
        return true;
    }

    public Entry remove(int section, int slot) {
        int index = index(section, slot);
        Entry old = slots.get(index);
        slots.set(index, null);
        return old;
    }

    public List<Entry> snapshot() {
        return Collections.unmodifiableList(new ArrayList<>(slots));
    }

    private static int index(int section, int slot) {
        if (section < 0 || section >= SECTION_COUNT || slot < 0 || slot >= SECTION_SIZES[section]) {
            throw new IndexOutOfBoundsException("Invalid backpack compartment or slot");
        }
        int offset = 0;
        for (int i = 0; i < section; i++) offset += SECTION_SIZES[i];
        return offset + slot;
    }
}
