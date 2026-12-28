// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.LARGE_CHEMICAL_RECIPES;

final class LCRCombined {

    public static void init(RecipeOutput provider) {
        LARGE_CHEMICAL_RECIPES.recipeBuilder("diesel_shortcut")
                .circuitMeta(24)
                .inputFluids(LightFuel.getFluid(20000))
                .inputFluids(HeavyFuel.getFluid(4000))
                .outputFluids(Diesel.getFluid(24000))
                .duration(100).EUt(VA[HV]).save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder("cetane_diesel_from_diesel_shortcut")
                .circuitMeta(24)
                .inputFluids(Diesel.getFluid(10000))
                .inputFluids(Tetranitromethane.getFluid(200))
                .outputFluids(CetaneBoostedDiesel.getFluid(10000))
                .duration(120).EUt(VA[HV]).save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder("cetane_diesel_from_bio_diesel_shortcut")
                .circuitMeta(24)
                .inputFluids(BioDiesel.getFluid(10000))
                .inputFluids(Tetranitromethane.getFluid(400))
                .outputFluids(CetaneBoostedDiesel.getFluid(7500))
                .duration(120).EUt(VA[HV]).save(provider);

    }
}
