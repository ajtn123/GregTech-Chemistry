// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;

import static cc.aoii.chemistry.reaction.SpecialReaction.Process.*;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.BREWING_RECIPES;

final class BrewingRecipes {

    public static void init(RecipeOutput provider) {
        // Biomass
        special(BREWING, BREWING_RECIPES, "biomass_from_sapling", 800, 3)
                .feed(ItemTags.SAPLINGS)
                .feed(Water.getFluid(100))
                .yieldFluid(Biomass.getFluid(100))
                .register(provider);
    }
}
