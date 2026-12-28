// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CHEMICAL_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.LARGE_CHEMICAL_RECIPES;

final class AcidRecipes {

    public static void init(RecipeOutput provider) {
        sulfuricAcidRecipes(provider);
        phosphoricAcidRecipes(provider);
    }

    private static void sulfuricAcidRecipes(RecipeOutput provider) {
        LARGE_CHEMICAL_RECIPES.recipeBuilder("sulfuric_acid_from_sulfur")
                .circuitMeta(24)
                .inputItems(dust, Sulfur)
                .inputFluids(Water.getFluid(4000))
                .outputFluids(SulfuricAcid.getFluid(1000))
                .EUt(VA[HV])
                .duration(320)
                .save(provider);
    }

    private static void phosphoricAcidRecipes(RecipeOutput provider) {
        CHEMICAL_RECIPES.recipeBuilder("phosphorus_pentoxide_from_elements")
                .circuitMeta(1)
                .inputItems(dust, Phosphorus, 4)
                .inputFluids(Oxygen.getFluid(10000))
                .outputItems(dust, PhosphorusPentoxide, 14)
                .duration(40).EUt(VA[LV]).save(provider);

        CHEMICAL_RECIPES.recipeBuilder("phosphoric_acid_from_pentoxide")
                .inputItems(dust, PhosphorusPentoxide, 14)
                .inputFluids(Water.getFluid(6000))
                .outputFluids(PhosphoricAcid.getFluid(4000))
                .duration(40).EUt(VA[LV]).save(provider);

        CHEMICAL_RECIPES.recipeBuilder("phosphoric_acid_from_apatite")
                .inputItems(dust, Apatite, 9)
                .inputFluids(SulfuricAcid.getFluid(5000))
                .inputFluids(Water.getFluid(10000))
                .outputItems(dust, Gypsum, 40)
                .outputFluids(HydrochloricAcid.getFluid(1000))
                .outputFluids(PhosphoricAcid.getFluid(3000))
                .duration(320).EUt(VA[LV]).save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder("phosphoric_acid_from_elements")
                .circuitMeta(24)
                .inputItems(dust, Phosphorus, 2)
                .inputFluids(Water.getFluid(3000))
                .inputFluids(Oxygen.getFluid(5000))
                .outputFluids(PhosphoricAcid.getFluid(2000))
                .duration(320).EUt(VA[LV]).save(provider);
    }
}
