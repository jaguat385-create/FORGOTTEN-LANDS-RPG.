package br.com.mkd.weight;

/**
 * Per-player strength progression model.
 *
 * A successful crouch/strength repetition adds 2% of the currently carried
 * mass to the player's carry capacity. The backpack's own 20 kg limit is
 * deliberately independent from this trained player capacity.
 */
public final class CarryProgress {
    public static final double STARTING_CAPACITY_KG = 20.0;
    public static final double BACKPACK_LIMIT_KG = 20.0;
    private double capacityKg = STARTING_CAPACITY_KG;

    public double capacityKg() {
        return capacityKg;
    }

    public double trainOnCrouch(double carriedWeightKg) {
        if (!Double.isFinite(carriedWeightKg) || carriedWeightKg <= 0) return 0.0;
        double gain = carriedWeightKg * 0.02;
        capacityKg += gain;
        return gain;
    }

    /** Movement reaches zero at twice the trained carrying capacity. */
    public boolean isImmobile(double carriedWeightKg) {
        return carriedWeightKg >= capacityKg * 2.0;
    }

    /** Linear encumbrance: full speed unloaded, zero at 2x capacity. */
    public double movementMultiplier(double carriedWeightKg) {
        if (!Double.isFinite(carriedWeightKg) || carriedWeightKg <= 0) return 1.0;
        return Math.max(0.0, Math.min(1.0, 1.0 - carriedWeightKg / (capacityKg * 2.0)));
    }
}
