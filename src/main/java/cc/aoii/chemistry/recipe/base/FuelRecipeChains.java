// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CHEMICAL_RECIPES;

final class FuelRecipeChains {

    public static void init(RecipeOutput provider) {
        // Nitrobenzene
        CHEMICAL_RECIPES.recipeBuilder("nitrobenzene").EUt(VA[HV]).duration(160)
                .inputFluids(Benzene.getFluid(5000))
                .inputFluids(NitrationMixture.getFluid(2000))
                .inputFluids(DistilledWater.getFluid(2000))
                .outputFluids(Nitrobenzene.getFluid(8000))
                .outputFluids(DilutedSulfuricAcid.getFluid(1000))
                .save(provider);
    }
}
