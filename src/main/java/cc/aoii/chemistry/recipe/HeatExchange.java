// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.IndustrialGases.*;
import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class HeatExchange {
    private HeatExchange() {}

    public static void register(RecipeBook book) {
        reactions(book);
    }

    private static void reactions(RecipeBook book) {
        var HEAT_EXCHANGER_RECIPES = book.machine(ChemicalProcess.HEAT_EXCHANGER);
        if (HEAT_EXCHANGER_RECIPES != null) {
            book.recipe(HEAT_EXCHANGER_RECIPES, "hot_sodium_potassium")
                    .inputFluids(HotSodiumPotassium, 1)
                    .inputFluids(GTMaterials.Water, 160)
                    .outputFluids(GTMaterials.SodiumPotassium.getFluid(1))
                    .outputFluids(GTMaterials.Steam.getFluid(25600))
                    .outputFluids(HighPressureSteam.getFluid(6400))
                    .duration(200)
                    .addData("eu", 12800L)
                    .save(book.output());
            book.recipe(HEAT_EXCHANGER_RECIPES, "supercritical_sodium_potassium")
                    .inputFluids(SupercriticalSodiumPotassium, 1)
                    .inputFluids(GTMaterials.DistilledWater, 160)
                    .outputFluids(GTMaterials.SodiumPotassium.getFluid(1))
                    .outputFluids(HighPressureSteam.getFluid(6400))
                    .outputFluids(SupercriticalSteam.getFluid(1600))
                    .duration(200)
                    .addData("eu", 12800L)
                    .save(book.output());
        }
    }
}
