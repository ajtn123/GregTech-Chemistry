// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.Species.Form.GAS;
import static cc.aoii.chemistry.reaction.Species.Form.LIQUID;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** The hot loop supplies heat. The water loop produces one grade of steam at GT's 160:1 expansion. */
public record HeatRecovery(Species hot, Species coolant, Species water, Species startup, Species continuous) {
    public static final int CYCLE_TICKS = 200;
    public static final int WARMUP_TICKS = 4 * CYCLE_TICKS;
    public static final long HEAT = 12_800L;
    private static final int WATER_MB = 160;
    public static final int STEAM_MB = WATER_MB * 160;

    static void register(ReactionCatalog.Builder catalog) {
        var nak = Species.of("gtceu:sodium_potassium", LIQUID, 1000, "NaK");
        var compressed = InorganicReactions.pressureGrade(STEAM, 250);
        // 62.5 mB per H2O. Use two molecules so all binding units remain integers.
        var critical = Species.of("gregtech_chemistry:supercritical_steam", GAS, 125, "H4O2");
        catalog.exchange(new HeatRecovery(nak.grade("gregtech_chemistry:hot_sodium_potassium", LIQUID, 1000),
                nak, WATER, STEAM, compressed));
        catalog.exchange(new HeatRecovery(nak.grade("gregtech_chemistry:supercritical_sodium_potassium", LIQUID, 1000),
                nak, DISTILLED_WATER, compressed, critical));
    }

    public HeatRecovery {
        if (hot.form() != LIQUID || coolant.form() != LIQUID || hot.unassayed() || hot.id().equals(coolant.id()) ||
                !hot.atoms().equals(coolant.atoms()) || hot.units() != coolant.units() || hot.charge() != coolant.charge()) {
            throw new IllegalArgumentException("Coolant must return unchanged except for temperature");
        }
        if (!water.equals(WATER) && !water.equals(DISTILLED_WATER)) {
            throw new IllegalArgumentException("Expected water on the steam side");
        }
        int initial = steam(startup).amount();
        if (initial > STEAM_MB || startup.id().equals(continuous.id()) || initial <= steam(continuous).amount()) {
            throw new IllegalArgumentException("Continuous operation must produce denser steam");
        }
    }

    private static Species.Portion steam(Species grade) {
        int molecules = grade.atoms().getOrDefault("O", 0);
        if (grade.form() != GAS || grade.charge() != 0 || molecules == 0 ||
                !grade.atoms().equals(Map.of("O", molecules, "H", Math.multiplyExact(2, molecules)))) {
            throw new IllegalArgumentException("Expected a steam grade: " + grade.id());
        }
        long volume = (long) STEAM_MB * grade.units();
        long divisor = (long) STEAM.units() * molecules;
        if (volume % divisor != 0) throw new IllegalArgumentException("Fractional steam volume: " + grade.id());
        return grade.amount(Math.toIntExact(volume / divisor));
    }

    public String path() {
        return hot.path();
    }

    public Map<Species, Integer> inputs() {
        return amounts(hot.amount(1), water.amount(WATER_MB));
    }

    /** Both grades are indexed by the viewer. Machines select one before checking output space. */
    public Map<Species, Integer> preview() {
        return amounts(coolant.amount(1), steam(startup), steam(continuous));
    }

    public Map<Species, Integer> outputs(long previousTicks) {
        return amounts(coolant.amount(1), steam(warmedUp(previousTicks) ? continuous : startup));
    }

    public static boolean warmedUp(long previousTicks) {
        return previousTicks >= WARMUP_TICKS;
    }
}
