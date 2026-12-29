// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.level.block.Blocks;

import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.MACERATOR_RECIPES;

final class GrowthMediumRecipes {

    public static void init(RecipeOutput provider) {
        // Bio Chaff
        MACERATOR_RECIPES.recipeBuilder("bio_chaff").EUt(4).duration(200)
                .inputItems(PLANT_BALL, 2)
                .outputItems(BIO_CHAFF)
                .outputItems(BIO_CHAFF)
                .chancedOutput(BIO_CHAFF.asStack(), 5000)
                .chancedOutput(BIO_CHAFF.asStack(), 2500)
                .save(provider);

        MACERATOR_RECIPES.recipeBuilder("dirt_from_bio_chaff").EUt(4).duration(300)
                .inputItems(BIO_CHAFF)
                .outputItems(Blocks.DIRT.asItem())
                .save(provider);
    }
}
