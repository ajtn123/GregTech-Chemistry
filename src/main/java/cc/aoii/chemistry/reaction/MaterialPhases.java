// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b, MaterialRecipeHandler. See NOTICE.md for attribution.
package cc.aoii.chemistry.reaction;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.AUTOCLAVE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.VACUUM_FREEZER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static cc.aoii.chemistry.reaction.Species.stream;

/** GT selects the materials with the required forms and resolves their vacuum freezer overrides. */
public final class MaterialPhases {
    private static final Species WATER = stream("gtceu:water", LIQUID);
    private static final Species DISTILLED = stream("gtceu:distilled_water", LIQUID);
    private static final Species LIQUID_HELIUM = stream("gtceu:helium", LIQUID);
    private static final Species HELIUM = stream("gtceu:helium", GAS);

    private MaterialPhases() {}

    public static void crystallize(ReactionCatalog.Builder catalog, String materialId) {
        var dust = stream(materialId, DUST);
        var gem = stream(materialId, GEM);
        String path = "autoclave_dust_" + dust.path();
        var water = run(AUTOCLAVE, path + "_water", 1200, 24);
        var distilled = run(AUTOCLAVE, path + "_distilled", 600, 24);
        catalog.recover("material/autoclave/" + water.path(),
                new Recovery(amounts(dust.amount(1), WATER.amount(250)), Map.of(),
                        List.of(Recovery.roll(gem, 1, 7500)), "Each attempt spends the dust and water, even on a miss.",
                        Map.of(WATER, 250)),
                water);
        catalog.recover("material/autoclave/" + distilled.path(),
                new Recovery(amounts(dust.amount(1), DISTILLED.amount(50)), Map.of(gem, 1), List.of(),
                        "Distilled water guarantees a gem and is spent in full.", Map.of(DISTILLED, 50)),
                distilled);
    }

    public static void cool(ReactionCatalog.Builder catalog, String materialId, int blastKelvin, int ticks, int euPerTick) {
        if (blastKelvin <= 0) throw new IllegalArgumentException("Missing blast temperature for " + materialId);
        var hot = stream(materialId, HOT_INGOT);
        var ingot = stream(materialId, INGOT);
        String path = "cool_hot_" + hot.path() + "_ingot";
        var batch = blastKelvin < 5000
                ? Recovery.of("Cooling preserves one ingot of the same material.", Map.of(hot, 1), Map.of(ingot, 1))
                : new Recovery(amounts(hot.amount(1), LIQUID_HELIUM.amount(500)),
                        amounts(ingot.amount(1), HELIUM.amount(250)), List.of(),
                        "Cooling recovers half the liquid helium charge as gas.", Map.of(HELIUM, 250));
        catalog.recover("material/vacuum_freezer/" + path, batch, run(VACUUM_FREEZER, path, ticks, euPerTick));
    }
}
