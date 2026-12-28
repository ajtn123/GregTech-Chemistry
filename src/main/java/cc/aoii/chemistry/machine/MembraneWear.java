// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine;

/** The maximum batch and its inverse durability cost, saturated to GT8's integer parallel limit. */
public enum MembraneWear {
    STANDARD, ADVANCED;

    public int limit(int durability) {
        if (durability <= 0) return 0;
        long squared = (long) durability * durability;
        if (squared >= Integer.MAX_VALUE) return Integer.MAX_VALUE;
        long capacity = this == ADVANCED ? squared * squared : squared;
        return (int) Math.min(capacity, Integer.MAX_VALUE);
    }

    public int cost(int batch) {
        if (batch <= 0) return 0;
        double root = Math.sqrt(batch);
        return (int) Math.ceil(this == ADVANCED ? Math.sqrt(root) : root);
    }
}
