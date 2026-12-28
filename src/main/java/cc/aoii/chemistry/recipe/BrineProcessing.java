// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import static cc.aoii.chemistry.material.Brines.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class BrineProcessing {
    private BrineProcessing() {}

    public static void register(RecipeBook book) {
        var EVAPORATION_RECIPES = book.machine(ChemicalProcess.EVAPORATION);
        if (EVAPORATION_RECIPES != null) {
            book.recipe(EVAPORATION_RECIPES, "brine_evaporation")
                    .inputFluids(SaltWater, 20000)
                    .outputFluids(RawBrine.getFluid(1000))
                    .duration(1000).EUt(VA[HV]).save(book.output());
        }
        book.recipe(FLUID_HEATER_RECIPES, "brine_heating")
                .inputFluids(RawBrine, 1000)
                .outputFluids(HotBrine.getFluid(1000))
                .duration(12000).EUt(VA[HV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "brine_chlorination")
                .inputFluids(HotBrine, 1000)
                .inputFluids(Chlorine, 1000)
                .outputFluids(HotChlorinatedBrominatedBrine.getFluid(2000))
                .duration(100).EUt(VA[HV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "brine_filtration")
                .inputFluids(HotChlorinatedBrominatedBrine, 1000)
                .inputFluids(Chlorine, 1000)
                .inputFluids(Steam, 1000)
                .outputFluids(HotAlkalineDebrominatedBrine.getFluid(1000))
                .outputFluids(BrominatedChlorineVapor.getFluid(2000))
                .duration(300).EUt(VA[HV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "brominated_chlorine_vapor_condensation")
                .inputFluids(BrominatedChlorineVapor, 1000)
                .inputFluids(Water, 1000)
                .outputFluids(AcidicBromineSolution.getFluid(1000))
                .outputFluids(Water.getFluid(1000))
                .duration(200).EUt(VA[HV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "bromine_vapor_concentration")
                .inputFluids(AcidicBromineSolution, 1000)
                .inputFluids(Steam, 1000)
                .outputFluids(ConcentratedBromineSolution.getFluid(1000))
                .outputFluids(AcidicBromineExhaust.getFluid(1000))
                .duration(100).EUt(VA[HV]).save(book.output());
        book.recipe(DISTILLATION_RECIPES, "bromine_distillation")
                .inputFluids(ConcentratedBromineSolution, 1000)
                .outputFluids(Chlorine.getFluid(500))
                .outputFluids(Bromine.getFluid(1000))
                .duration(500).EUt(VA[HV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "brine_neutralization")
                .inputFluids(HotAlkalineDebrominatedBrine, 3000)
                .inputItems(dust, Potassium, 1)
                .outputFluids(HotDebrominatedBrine.getFluid(2000))
                .outputItems(dust, RockSalt, 2)
                .duration(100).EUt(VA[HV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "debrominated_brine_raw_brine_mixing")
                .inputFluids(RawBrine, 1000)
                .inputFluids(HotDebrominatedBrine, 1000)
                .outputFluids(HotBrine.getFluid(1000))
                .outputFluids(DebrominatedBrine.getFluid(1000))
                .duration(200).EUt(VA[HV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "acidic_bromine_exhaust_heating")
                .inputFluids(AcidicBromineExhaust, 1000)
                .inputFluids(HotBrine, 1000)
                .outputFluids(HotChlorinatedBrominatedBrine.getFluid(1000))
                .outputFluids(Steam.getFluid(3000))
                .duration(100).EUt(VA[HV]).save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "debrominated_brine_decomposition")
                .inputFluids(DebrominatedBrine, 2000)
                .outputFluids(SaltWater.getFluid(1000))
                .duration(60).EUt(VA[MV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "brine_acidification")
                .inputFluids(HotBrine, 2000)
                .inputFluids(HydrochloricAcid, 1000)
                .outputFluids(HotAlkalineDebrominatedBrine.getFluid(2000))
                .outputFluids(HydrogenIodide.getFluid(1000))
                .duration(100).EUt(VHA[HV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "iodine")
                .inputFluids(HydrogenIodide, 2000)
                .inputFluids(Oxygen, 1000)
                .outputItems(dust, Iodine, 1)
                .outputFluids(Water.getFluid(1000))
                .duration(1000).EUt(VHA[HV]).save(book.output());
    }
}
