// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.Refining.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class FuelRefining {
    private FuelRefining() {}

    public static void register(RecipeBook book) {
        var FUEL_REFINING_RECIPES = book.machine(ChemicalProcess.FUEL_REFINING);
        if (FUEL_REFINING_RECIPES != null) {
            book.recipe(FUEL_REFINING_RECIPES, "dense_hydrazine_fuel_mixture")
                    .circuitMeta(3)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 32)
                    .inputFluids(GTMaterials.Hydrogen, 12000)
                    .inputFluids(GTMaterials.Oxygen, 8000)
                    .inputFluids(GTMaterials.Nitrogen, 10000)
                    .inputFluids(GTMaterials.HydrogenPeroxide, 4000)
                    .outputFluids(DenseHydrazineFuelMixture.getFluid(8000))
                    .EUt(1920)
                    .duration(800)
                    .blastFurnaceTemp(7400)
                    .save(book.output());
            book.recipe(FUEL_REFINING_RECIPES, "high_octane_gasoline")
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 44)
                    .inputFluids(GTMaterials.Oxygen, 12000)
                    .inputFluids(GTMaterials.Nitrogen, 8000)
                    .inputFluids(GTMaterials.Naphtha, 16000)
                    .inputFluids(GTMaterials.RefineryGas, 2000)
                    .inputFluids(GTMaterials.Toluene, 4000)
                    .inputFluids(GTMaterials.Octane, 3000)
                    .outputFluids(GTMaterials.HighOctaneGasoline.getFluid(50000))
                    .EUt(7680)
                    .duration(1200)
                    .blastFurnaceTemp(6800)
                    .save(book.output());
            book.recipe(FUEL_REFINING_RECIPES, "rocket_fuel")
                    .circuitMeta(1)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 8)
                    .inputFluids(GTMaterials.Hydrogen, 32000)
                    .inputFluids(GTMaterials.Oxygen, 14000)
                    .inputFluids(GTMaterials.Nitrogen, 12000)
                    .inputFluids(GTMaterials.Chlorine, 10000)
                    .outputFluids(GTMaterials.RocketFuel.getFluid(36000))
                    .EUt(1920)
                    .duration(1600)
                    .blastFurnaceTemp(5200)
                    .save(book.output());
            book.recipe(FUEL_REFINING_RECIPES, "cetane_boosted_diesel_b")
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 12)
                    .inputFluids(GTMaterials.Hydrogen, 10000)
                    .inputFluids(GTMaterials.Oxygen, 5000)
                    .inputFluids(GTMaterials.BioDiesel, 16000)
                    .inputFluids(GTMaterials.NitrationMixture, 4000)
                    .inputFluids(Cetane, 400)
                    .outputFluids(GTMaterials.CetaneBoostedDiesel.getFluid(14000))
                    .EUt(1920)
                    .duration(600)
                    .blastFurnaceTemp(3600)
                    .save(book.output());
            book.recipe(FUEL_REFINING_RECIPES, "rocket_fuel_h8n4c2o4")
                    .circuitMeta(2)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 18)
                    .inputFluids(GTMaterials.Hydrogen, 30000)
                    .inputFluids(GTMaterials.Nitrogen, 18000)
                    .inputFluids(GTMaterials.Oxygen, 24000)
                    .inputFluids(GTMaterials.Chlorine, 10000)
                    .outputFluids(RocketFuelH8n4c2o4.getFluid(12000))
                    .EUt(7680)
                    .duration(2000)
                    .blastFurnaceTemp(9000)
                    .save(book.output());
            book.recipe(FUEL_REFINING_RECIPES, "rocket_fuel_rp_1")
                    .circuitMeta(2)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 64)
                    .inputFluids(GTMaterials.CoalGas, 80000)
                    .inputFluids(GTMaterials.Oxygen, 10000)
                    .outputFluids(RocketFuelRp1.getFluid(4000))
                    .EUt(1920)
                    .duration(1200)
                    .blastFurnaceTemp(6300)
                    .save(book.output());
            book.recipe(FUEL_REFINING_RECIPES, "cetane_boosted_diesel")
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 16)
                    .inputFluids(GTMaterials.Hydrogen, 10000)
                    .inputFluids(GTMaterials.Oxygen, 5000)
                    .inputFluids(GTMaterials.LightFuel, 10000)
                    .inputFluids(GTMaterials.HeavyFuel, 2000)
                    .inputFluids(GTMaterials.NitrationMixture, 4000)
                    .inputFluids(Cetane, 400)
                    .outputFluids(GTMaterials.CetaneBoostedDiesel.getFluid(18000))
                    .EUt(1920)
                    .duration(400)
                    .blastFurnaceTemp(4800)
                    .save(book.output());
            book.recipe(FUEL_REFINING_RECIPES, "rocket_fuel_cn3h7o3")
                    .circuitMeta(4)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 12)
                    .inputFluids(GTMaterials.Hydrogen, 14000)
                    .inputFluids(GTMaterials.Nitrogen, 6000)
                    .inputFluids(GTMaterials.NitricAcid, 3000)
                    .inputFluids(GTMaterials.HydrogenPeroxide, 2000)
                    .outputFluids(RocketFuelCn3h7o3.getFluid(4000))
                    .EUt(7680)
                    .duration(1200)
                    .blastFurnaceTemp(8200)
                    .save(book.output());
        }
    }
}
