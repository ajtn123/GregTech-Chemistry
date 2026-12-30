// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import net.minecraft.data.recipes.RecipeOutput;

import static cc.aoii.chemistry.reaction.SpecialReaction.Process.*;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

final class NuclearRecipes {

    public static void init(RecipeOutput provider) {
        special(REAGENT_PREPARATION, CHEMICAL_RECIPES, "uranium_hexafluoride", 200, VA[LV])
                .feed(dust, Uraninite, 3)
                .feed(HydrofluoricAcid.getFluid(4000))
                .feed(Fluorine.getFluid(2000))
                .yieldFluid(UraniumHexafluoride.getFluid(1000))
                .yieldFluid(Water.getFluid(2000))
                .register(provider);

        special(ISOTOPE_SEPARATION, CENTRIFUGE_RECIPES, "uranium_hexafluoride_separation", 160, VA[HV])
                .feed(UraniumHexafluoride.getFluid(1000))
                .yieldFluid(EnrichedUraniumHexafluoride.getFluid(100))
                .yieldFluid(DepletedUraniumHexafluoride.getFluid(900))
                .register(provider);
    }
}
