// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import static cc.aoii.chemistry.reaction.SpecialReaction.Process.EVAPORATION;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
import static com.gregtechceu.gtceu.common.data.GTMaterials.SaltWater;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Water;

/** A historical salt-water yield from the whole evaporator charge, with no separately recoverable vapor. */
public final class Evaporation {
    private Evaporation() {}

    public static void register(RecipeBook book) {
        var plant = book.machine(ChemicalProcess.EVAPORATION);
        if (plant != null) special(EVAPORATION, plant, "salt_water", 600, 30)
                .feedFluid(Water, 50000)
                .yieldFluid(SaltWater.getFluid(1000))
                .register(book);
    }
}
