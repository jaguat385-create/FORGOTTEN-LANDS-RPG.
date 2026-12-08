package br.com.mkd.weight;

import java.util.Collection;
import java.util.Objects;

public final class InventoryWeight {
    private InventoryWeight() {}

    public record Stack(String itemId, int count) {
        public Stack {
            Objects.requireNonNull(itemId, "itemId");
            if (count < 0) throw new IllegalArgumentException("count cannot be negative");
        }
        public double weightKg() {
            return WeightRules.stackWeightKg(itemId, count);
        }
    }

    public static double totalKg(Collection<Stack> stacks) {
        return stacks.stream().mapToDouble(Stack::weightKg).sum();
    }
}
