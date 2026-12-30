// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import java.util.List;

import static cc.aoii.chemistry.material.WaterTreatment.*;
import static cc.aoii.chemistry.reaction.SpecialReaction.Process.WATER_TREATMENT;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Water;

/** Stage templates for the water plant. Its installed unit supplies power, reagents and the actual recovery. */
public final class WaterPurification {
    private WaterPurification() {}

    public static void register(RecipeBook book) {
        var plant = book.machine(ChemicalProcess.WATER_PURIFICATION_PLANT);
        if (plant == null) return;
        var grades = List.of(Water, FilteredSater, OzoneWater, FlocculentWater, PHNeutralWater,
                ExtremeTemperatureWater, ElectricEquilibriumWater, DegassedWater, BaryonicPerfectionWater);
        for (int tier = 1; tier < grades.size(); tier++) {
            String path = Character.toString('a' + tier - 1);
            special(WATER_TREATMENT, plant, path, 2400, 0)
                    .feedFluid(grades.get(tier - 1), 1000)
                    .yieldFluid(grades.get(tier).getFluid(900))
                    .parameter("tier", tier)
                    .register(book);
        }
    }
}
