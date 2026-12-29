// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.BREWING_RECIPES;

final class BrewingRecipes {

    public static void init(RecipeOutput provider) {
        for (Material material : new Material[] { Talc.value(), Soapstone.value(), Redstone.value() }) {
            BREWING_RECIPES.recipeBuilder("lubricant_from_oil_and_" + material.getName())
                    .inputItems(dust, material)
                    .inputFluids(Oil.getFluid(1000))
                    .outputFluids(Lubricant.getFluid(1000))
                    .duration(128).EUt(4).save(provider);

            BREWING_RECIPES.recipeBuilder("lubricant_from_creosote_and_" + material.getName())
                    .inputItems(dust, material)
                    .inputFluids(Creosote.getFluid(1000))
                    .outputFluids(Lubricant.getFluid(1000))
                    .duration(128).EUt(4).save(provider);

            BREWING_RECIPES.recipeBuilder("lubricant_from_seed_oil_and_" + material.getName())
                    .inputItems(dust, material)
                    .inputFluids(SeedOil.getFluid(1000))
                    .outputFluids(Lubricant.getFluid(1000))
                    .duration(128).EUt(4).save(provider);
        }

        // Biomass
        BREWING_RECIPES.recipeBuilder("biomass_from_sapling").duration(800).EUt(3).inputItems(ItemTags.SAPLINGS)
                .inputFluids(Water.getFluid(100)).outputFluids(Biomass.getFluid(100)).save(provider);
    }
}
