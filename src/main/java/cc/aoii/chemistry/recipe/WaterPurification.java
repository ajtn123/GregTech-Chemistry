// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.WaterTreatment.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class WaterPurification {
    private WaterPurification() {}

    public static void register(RecipeBook book) {
        var WATER_PURIFICATION_PLANT_RECIPES = book.machine(ChemicalProcess.WATER_PURIFICATION_PLANT);
        if (WATER_PURIFICATION_PLANT_RECIPES != null) {
            book.recipe(WATER_PURIFICATION_PLANT_RECIPES, "a")
                    .inputFluids(GTMaterials.Water, 1000)
                    .outputFluids(FilteredSater.getFluid(900))
                    .duration(2400)
                    .addData("tier", 1)
                    .save(book.output());
            book.recipe(WATER_PURIFICATION_PLANT_RECIPES, "b")
                    .inputFluids(FilteredSater, 1000)
                    .outputFluids(OzoneWater.getFluid(900))
                    .duration(2400)
                    .addData("tier", 2)
                    .save(book.output());
            book.recipe(WATER_PURIFICATION_PLANT_RECIPES, "c")
                    .inputFluids(OzoneWater, 1000)
                    .outputFluids(FlocculentWater.getFluid(900))
                    .duration(2400)
                    .addData("tier", 3)
                    .save(book.output());
            book.recipe(WATER_PURIFICATION_PLANT_RECIPES, "d")
                    .inputFluids(FlocculentWater, 1000)
                    .outputFluids(PHNeutralWater.getFluid(900))
                    .duration(2400)
                    .addData("tier", 4)
                    .save(book.output());
            book.recipe(WATER_PURIFICATION_PLANT_RECIPES, "e")
                    .inputFluids(PHNeutralWater, 1000)
                    .outputFluids(ExtremeTemperatureWater.getFluid(900))
                    .duration(2400)
                    .addData("tier", 5)
                    .save(book.output());
            book.recipe(WATER_PURIFICATION_PLANT_RECIPES, "f")
                    .inputFluids(ExtremeTemperatureWater, 1000)
                    .outputFluids(ElectricEquilibriumWater.getFluid(900))
                    .duration(2400)
                    .addData("tier", 6)
                    .save(book.output());
            book.recipe(WATER_PURIFICATION_PLANT_RECIPES, "g")
                    .inputFluids(ElectricEquilibriumWater, 1000)
                    .outputFluids(DegassedWater.getFluid(900))
                    .duration(2400)
                    .addData("tier", 7)
                    .save(book.output());
            book.recipe(WATER_PURIFICATION_PLANT_RECIPES, "h")
                    .inputFluids(DegassedWater, 1000)
                    .outputFluids(BaryonicPerfectionWater.getFluid(900))
                    .duration(2400)
                    .addData("tier", 8)
                    .save(book.output());
        }
    }
}
