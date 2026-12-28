// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.item.ChemicalForms;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.Catalysts.*;
import static cc.aoii.chemistry.material.IndustrialGases.*;
import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.RareEarths.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class MineralSeparation {
    private MineralSeparation() {}

    public static void register(RecipeBook book) {
        book.recipe(MIXER_RECIPES, "dirty_hexafluorosilicic_acid_output")
                .inputItems(dust, Stone, 24)
                .inputFluids(HydrofluoricAcid, 6000)
                .outputFluids(DirtyHexafluorosilicicAcid.getFluid(3000))
                .duration(40).EUt(VA[LV])
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "stone_dust_residue_output")
                .inputFluids(DirtyHexafluorosilicicAcid, 3000)
                .outputFluids(DiluteHexafluorosilicicAcid.getFluid(3000))
                .outputItems(dust, StoneDustResidue, 12)
                .duration(40).EUt(VA[LV])
                .save(book.output());
        book.recipe(DISTILLATION_RECIPES, "dilute_hexafluorosilicic_acid")
                .inputFluids(DiluteHexafluorosilicicAcid, 3000)
                .outputFluids(Water.getFluid(2000))
                .outputFluids(FluorosilicicAcid.getFluid(1000))
                .duration(160).EUt(VA[MV])
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "ammonium_fluoride_output")
                .inputFluids(Water, 2000)
                .inputFluids(Ammonia, 6000)
                .inputFluids(FluorosilicicAcid, 1000)
                .outputItems(dust, SiliconDioxide, 3)
                .outputFluids(AmmoniumFluoride.getFluid(6000))
                .duration(320).EUt(VA[HV])
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "ammonium_bifluoride_output")
                .inputFluids(AmmoniumFluoride, 2000)
                .outputItems(dust, AmmoniumBifluoride, 8)
                .outputFluids(Ammonia.getFluid(1000))
                .duration(340).EUt(VA[MV])
                .save(book.output());
        book.recipe(MIXER_RECIPES, "ammonium_bifluoride_soluition_output")
                .inputFluids(Water, 1000)
                .inputItems(dust, AmmoniumBifluoride, 8)
                .outputFluids(AmmoniumBifluorideSolution.getFluid(2000))
                .duration(140).EUt(VA[LV])
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "ammonium_bifluoride_solution")
                .inputFluids(AmmoniumBifluorideSolution, 2000)
                .outputFluids(Ammonia.getFluid(1000))
                .outputFluids(HydrofluoricAcid.getFluid(2000))
                .outputFluids(Water.getFluid(1000))
                .duration(260).EUt(VA[MV])
                .save(book.output());
        book.recipe(MIXER_RECIPES, "sodium_hydroxide_solution_output")
                .circuitMeta(2)
                .inputItems(dust, SodiumHydroxide, 3)
                .inputFluids(Water, 1000)
                .outputFluids(SodiumHydroxideSolution.getFluid(1000))
                .duration(60).EUt(VA[LV])
                .save(book.output());
        book.recipe(MIXER_RECIPES, "neutralised_red_mud_output")
                .inputFluids(RedMud, 1000)
                .inputFluids(HydrochloricAcid, 4000)
                .outputFluids(NeutralisedRedMud.getFluid(2000))
                .duration(100).EUt(VA[MV])
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "red_slurry_output")
                .inputFluids(NeutralisedRedMud, 2000)
                .outputFluids(RedSlurry.getFluid(500))
                .outputFluids(FerricReeChloride.getFluid(500))
                .outputFluids(Hydrogen.getFluid(4000))
                .duration(100).EUt(VA[MV])
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "titanyl_sulfate_output")
                .inputFluids(SulfuricAcid, 1000)
                .inputFluids(RedSlurry, 2000)
                .outputFluids(TitanylSulfate.getFluid(1000))
                .outputFluids(Water.getFluid(2000))
                .duration(160).EUt(VA[MV])
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "titanyl_sulfate")
                .inputFluids(HydrochloricAcid, 4000)
                .inputFluids(TitanylSulfate, 1000)
                .outputFluids(TitaniumTetrachloride.getFluid(1000))
                .outputFluids(SulfuricAcid.getFluid(1000))
                .duration(160).EUt(960)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "ferric_ree_chloride")
                .inputFluids(FerricReeChloride, 2000)
                .outputFluids(RareEarthChlorides.getFluid(1000))
                .outputFluids(Iron3Chloride.getFluid(1000))
                .outputFluids(Water.getFluid(3000))
                .duration(320).EUt(VA[HV])
                .save(book.output());
        book.recipe(DISTILLATION_RECIPES, "helium_iii_hydride_output")
                .inputFluids(TritiumHydride, 10000)
                .outputFluids(HeliumIIIHydride.getFluid(100))
                .outputFluids(TritiumHydride.getFluid(9900))
                .duration(800).EUt(200)
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "tritium_hydride_output")
                .inputItems(ChemicalForms.CATALYST, PlatinumSDBResin)
                .inputFluids(Hydrogen, 1000)
                .inputFluids(Tritium, 1000)
                .outputFluids(TritiumHydride.getFluid(1000))
                .duration(160).EUt(VA[EV])
                .save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "xenic_acid_output")
                .inputFluids(Xenon, 1000)
                .inputFluids(Oxygen.getFluid(FluidStorageKeys.LIQUID, 4000))
                .inputFluids(UltraacidicResidueSolution, 2000)
                .outputFluids(XenicAcid.getFluid(1000))
                .outputFluids(DustyLiquidHeliumIII.getFluid(2000))
                .duration(120).EUt(VA[EV])
                .save(book.output());
        book.recipe(ELECTROLYZER_RECIPES, "ozone_output_1")
                .inputFluids(XenicAcid, 2000)
                .outputFluids(Xenon.getFluid(2000))
                .outputFluids(Water.getFluid(1000))
                .outputFluids(Ozone.getFluid(1000))
                .outputFluids(HydrogenPeroxide.getFluid(1000))
                .outputFluids(Oxygen.getFluid(2000))
                .duration(120).EUt(VA[HV])
                .save(book.output());
        book.recipe(DISTILLATION_RECIPES, "hydrofluoric_acid_output")
                .inputFluids(DiluteHydrofluoricAcid, 2000)
                .outputFluids(Water.getFluid(1000))
                .outputFluids(HydrofluoricAcid.getFluid(1000))
                .duration(80).EUt(200)
                .save(book.output());
        var REACTION_FURNACE_RECIPES = book.machine(ChemicalProcess.REACTION_FURNACE);
        if (REACTION_FURNACE_RECIPES != null) {
            book.recipe(REACTION_FURNACE_RECIPES, "tritium_hydride_output_inverted")
                    .inputItems(ChemicalForms.CATALYST, PlatinumSDBResin)
                    .inputFluids(TritiumHydride, 1000)
                    .outputFluids(com.gregtechceu.gtceu.common.data.GTMaterials.Hydrogen.getFluid(1000))
                    .outputFluids(GTMaterials.Tritium.getFluid(1000))
                    .blastFurnaceTemp(2100)
                    .duration(160).EUt(VA[EV])
                    .save(book.output());
        }
        var ARC_GENERATOR_RECIPES = book.machine(ChemicalProcess.ARC_GENERATOR);
        if (ARC_GENERATOR_RECIPES != null) {
            book.recipe(ARC_GENERATOR_RECIPES, "nitrogen_pentoxide")
                    .circuitMeta(6)
                    .inputFluids(Oxygen, 6000)
                    .outputFluids(Ozone.getFluid(2000))
                    .duration(120).EUt(VA[HV])
                    .save(book.output());
        }
    }
}
