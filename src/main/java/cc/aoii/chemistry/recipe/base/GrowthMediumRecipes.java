// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.level.block.Blocks;

import static cc.aoii.chemistry.reaction.SpecialReaction.Process.*;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.MACERATOR_RECIPES;

final class GrowthMediumRecipes {

    public static void init(RecipeOutput provider) {
        // Bio Chaff
        special(RECLAMATION, MACERATOR_RECIPES, "bio_chaff", 200, 4)
                .feed(PLANT_BALL, 2)
                .yieldItem(BIO_CHAFF)
                .yieldItem(BIO_CHAFF)
                .recover(BIO_CHAFF.asStack(), 5000)
                .recover(BIO_CHAFF.asStack(), 2500)
                .register(provider);

        special(RECLAMATION, MACERATOR_RECIPES, "dirt_from_bio_chaff", 300, 4)
                .feed(BIO_CHAFF)
                .yieldItem(Blocks.DIRT.asItem())
                .register(provider);
    }
}
