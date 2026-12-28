// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

public enum Ions {
    PROTON(1), CHLORIDE(-1), SODIUM(1), RHODIUM(3), BERYLLIUM(2), CUPRIC(2), TITANIUM3(3),
    HYDROXIDE(-1), GOLD_CHLORIDE(-1), SUPERCRITICAL_OXYGEN(-2), ANIMIUM(-1);

    private final int charge;

    Ions(int charge) {
        this.charge = charge;
    }

    public int charge() {
        return charge;
    }

    boolean requiresDeposition() {
        return switch (this) {
            case RHODIUM, BERYLLIUM, CUPRIC, TITANIUM3, GOLD_CHLORIDE -> true;
            default -> false;
        };
    }
}
