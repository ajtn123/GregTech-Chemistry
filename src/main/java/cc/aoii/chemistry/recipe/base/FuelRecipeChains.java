// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import net.minecraft.data.recipes.RecipeOutput;

import static cc.aoii.chemistry.reaction.SpecialReaction.Process.*;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CHEMICAL_RECIPES;

final class FuelRecipeChains {

    public static void init(RecipeOutput provider) {
        // Nitrobenzene
        special(REAGENT_PREPARATION, CHEMICAL_RECIPES, "nitrobenzene", 160, VA[HV])
                .feed(Benzene.getFluid(5000))
                .feed(NitrationMixture.getFluid(2000))
                .feed(DistilledWater.getFluid(2000))
                .yieldFluid(Nitrobenzene.getFluid(8000))
                .yieldFluid(DilutedSulfuricAcid.getFluid(1000))
                .register(provider);
    }
}
