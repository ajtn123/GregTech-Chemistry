// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import com.gregtechceu.gtceu.common.data.GTBlocks;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CHEMICAL_BATH_RECIPES;

final class ChemicalBathRecipes {

    public static void init(RecipeOutput provider) {
        // Fixed charges live in BathReactions. Keep the full plank tag here.
        CHEMICAL_BATH_RECIPES.recipeBuilder("treated_planks")
                .inputItems(ItemTags.PLANKS)
                .inputFluids(Creosote.getFluid(100))
                .outputItems(GTBlocks.TREATED_WOOD_PLANK.asStack())
                .duration(100).EUt(VA[ULV]).save(provider);
    }
}
