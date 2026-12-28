// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.common.data.GTMaterials;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Evaporation {
    private Evaporation() {}

    public static void register(RecipeBook book) {
        var EVAPORATION_RECIPES = book.machine(ChemicalProcess.EVAPORATION);
        if (EVAPORATION_RECIPES != null) {
            book.recipe(EVAPORATION_RECIPES, "salt_water")
                    .inputFluids(GTMaterials.Water, 50000)
                    .outputFluids(GTMaterials.SaltWater.getFluid(1000))
                    .EUt(30)
                    .duration(600)
                    .save(book.output());
        }
    }
}
