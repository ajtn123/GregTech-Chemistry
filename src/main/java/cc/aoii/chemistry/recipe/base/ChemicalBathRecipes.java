// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import com.gregtechceu.gtceu.common.data.GTBlocks;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;

import static cc.aoii.chemistry.reaction.SpecialReaction.Process.*;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CHEMICAL_BATH_RECIPES;

final class ChemicalBathRecipes {

    public static void init(RecipeOutput provider) {
        // Fixed charges live in BathReactions. Keep the full plank tag here.
        special(WORKPIECE, CHEMICAL_BATH_RECIPES, "treated_planks", 100, VA[ULV])
                .feed(ItemTags.PLANKS)
                .feed(Creosote.getFluid(100))
                .yieldItem(GTBlocks.TREATED_WOOD_PLANK.asStack())
                .register(provider);
    }
}
