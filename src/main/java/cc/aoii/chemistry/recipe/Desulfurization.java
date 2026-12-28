// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Desulfurization {
    private Desulfurization() {}

    public static void register(RecipeBook book) {
        reactions(book);
    }

    private static void reactions(RecipeBook book) {
        var DESULFURIZER_RECIPES = book.machine(ChemicalProcess.DESULFURIZER);
        if (DESULFURIZER_RECIPES != null) {
            book.recipe(DESULFURIZER_RECIPES, "naphtha")
                    .inputFluids(GTMaterials.SulfuricNaphtha, 12000)
                    .outputItems(TagPrefix.dust, GTMaterials.Sulfur)
                    .outputFluids(GTMaterials.Naphtha.getFluid(12000))
                    .EUt(30)
                    .duration(120)
                    .save(book.output());
            book.recipe(DESULFURIZER_RECIPES, "light_fuel")
                    .inputFluids(GTMaterials.SulfuricLightFuel, 12000)
                    .outputItems(TagPrefix.dust, GTMaterials.Sulfur)
                    .outputFluids(GTMaterials.LightFuel.getFluid(12000))
                    .EUt(30)
                    .duration(120)
                    .save(book.output());
            book.recipe(DESULFURIZER_RECIPES, "heavy_fuel")
                    .inputFluids(GTMaterials.SulfuricHeavyFuel, 12000)
                    .outputItems(TagPrefix.dust, GTMaterials.Sulfur)
                    .outputFluids(GTMaterials.HeavyFuel.getFluid(12000))
                    .EUt(30)
                    .duration(120)
                    .save(book.output());
            book.recipe(DESULFURIZER_RECIPES, "gas")
                    .inputFluids(GTMaterials.SulfuricGas, 16000)
                    .outputItems(TagPrefix.dust, GTMaterials.Sulfur)
                    .outputFluids(GTMaterials.RefineryGas.getFluid(16000))
                    .EUt(30)
                    .duration(120)
                    .save(book.output());
            book.recipe(DESULFURIZER_RECIPES, "natural_gas")
                    .inputFluids(NaturalGas, 16000)
                    .outputItems(TagPrefix.dust, GTMaterials.Sulfur)
                    .outputFluids(RefineryGas.getFluid(16000))
                    .EUt(30)
                    .duration(120)
                    .save(book.output());
        }
    }
}
