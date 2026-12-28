// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.item.ChemicalForms;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.item.Item;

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

    public interface Inputs {
        MaterialRegistryEntry asteroidFragment();
        MaterialRegistryEntry cleanInertResidues();
        MaterialRegistryEntry diamagneticResidues();
        MaterialRegistryEntry exoticHeavyResidues();
        MaterialRegistryEntry ferromagneticResidues();
        MaterialRegistryEntry heavyDiamagneticResidues();
        MaterialRegistryEntry heavyFerromagneticResidues();
        MaterialRegistryEntry heavyMetallicResidues();
        MaterialRegistryEntry heavyOxidizedResidues();
        MaterialRegistryEntry heavyParamagneticResidues();
        MaterialRegistryEntry metallicResidues();
        Item microfocusXRayTube();
        MaterialRegistryEntry oxidizedResidues();
        MaterialRegistryEntry paramagneticResidues();
        MaterialRegistryEntry partiallyOxidizedResidues();
        Item protonatedFullereneSievingMatrix();
        Item saturatedFullereneSievingMatrix();
        Item saturnRingGrunt();
        Item separationElectromagnet();
        MaterialRegistryEntry uncommonResidues();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        book.recipe(CHEMICAL_RECIPES, "uncommon_residues_output")
                .inputFluids(SodiumHydroxideSolution, 1000)
                .inputItems(dust, StoneDustResidue, 24)
                .outputItems(dust, inputs.uncommonResidues(), 1)
                .outputItems(dust, Magnetite, 1)
                .outputFluids(SodiumHydroxideSolution.getFluid(925))
                .outputFluids(RedMud.getFluid(75))
                .duration(40).EUt(VA[MV])
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "partially_oxidized_residues_output")
                .inputItems(dust, inputs.uncommonResidues(), 1)
                .inputFluids(DioxygenDifluoride, 1000)
                .outputItems(dust, inputs.partiallyOxidizedResidues(), 1)
                .duration(80).EUt(VA[MV])
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "dioxygen_difluoride_output")
                .notConsumable(inputs.microfocusXRayTube())
                .inputFluids(Oxygen, 2000)
                .inputFluids(Fluorine, 2000)
                .outputFluids(DioxygenDifluoride.getFluid(1000))
                .duration(80).EUt(200)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "ultraacidic_residue_solution_output")
                .inputFluids(HeliumIIIHydride, 1000)
                .inputItems(dust, inputs.cleanInertResidues(), 1)
                .outputFluids(UltraacidicResidueSolution.getFluid(1000))
                .duration(160).EUt(VA[EV])
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "metallic_residues_input")
                .notConsumable(inputs.separationElectromagnet())
                .inputItems(dust, inputs.metallicResidues(), 10)
                .outputItems(dust, inputs.diamagneticResidues(), 3)
                .outputItems(dust, inputs.paramagneticResidues(), 3)
                .outputItems(dust, inputs.ferromagneticResidues(), 3)
                .outputItems(dust, inputs.uncommonResidues(), 1)
                .duration(80).EUt(VA[IV])
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "heavy_metallic_residues_input")
                .notConsumable(inputs.separationElectromagnet())
                .inputItems(dust, inputs.heavyMetallicResidues(), 10)
                .outputItems(dust, inputs.heavyDiamagneticResidues(), 3)
                .outputItems(dust, inputs.heavyParamagneticResidues(), 3)
                .outputItems(dust, inputs.heavyFerromagneticResidues(), 3)
                .outputItems(dust, inputs.exoticHeavyResidues(), 1)
                .duration(80).EUt(VA[IV])
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "diamagnetic_residues_input")
                .inputItems(dust, inputs.diamagneticResidues(), 6)
                .chancedOutput(dust, Calcium, 1, 2500)
                .chancedOutput(dust, Zinc, 1, 2500)
                .chancedOutput(dust, Copper, 1, 2500)
                .chancedOutput(dust, Gallium, 1, 2500)
                .chancedOutput(dust, Beryllium, 1, 2500)
                .chancedOutput(dust, Tin, 1, 2500)
                .duration(100).EUt(3000)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "paramagnetic_residues_input")
                .inputItems(dust, inputs.paramagneticResidues(), 6)
                .chancedOutput(dust, Sodium, 1, 2500)
                .chancedOutput(dust, Potassium, 1, 2500)
                .chancedOutput(dust, Magnesium, 1, 2500)
                .chancedOutput(dust, Titanium, 1, 2500)
                .chancedOutput(dust, Vanadium, 1, 2500)
                .chancedOutput(dust, Manganese, 1, 2500)
                .duration(100).EUt(3000)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "ferromagnetic_residues_input")
                .inputItems(dust, inputs.ferromagneticResidues(), 6)
                .chancedOutput(dust, Iron, 1, 2500)
                .chancedOutput(dust, Nickel, 1, 2500)
                .chancedOutput(dust, Cobalt, 1, 2500)
                .duration(100).EUt(3000)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "heavy_diamagnetic_residues_input")
                .inputItems(dust, inputs.heavyDiamagneticResidues(), 6)
                .chancedOutput(dust, Lead, 1, 2500)
                .chancedOutput(dust, Cadmium, 1, 2500)
                .chancedOutput(dust, Indium, 1, 2500)
                .chancedOutput(dust, Gold, 1, 2500)
                .chancedOutput(dust, Bismuth, 1, 2500)
                .outputFluids(Mercury.getFluid(36))
                .duration(120).EUt(3000)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "heavy_paramagnetic_residues_input")
                .inputItems(dust, inputs.heavyParamagneticResidues(), 6)
                .chancedOutput(dust, Thorium, 1, 2500)
                .chancedOutput(dust, Uranium235, 1, 2500)
                .chancedOutput(dust, Tungsten, 1, 2500)
                .chancedOutput(dust, Hafnium, 1, 2500)
                .chancedOutput(dust, Tantalum, 1, 2500)
                .chancedOutput(dust, Thallium, 1, 2500)
                .duration(120).EUt(3000)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "heavy_ferromagnetic_residues_input")
                .inputItems(dust, inputs.heavyFerromagneticResidues(), 6)
                .chancedOutput(dust, Dysprosium, 1, 2500)
                .duration(120).EUt(3000)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "exotic_heavy_residues_input")
                .inputItems(dust, inputs.exoticHeavyResidues(), 16)
                .inputItems(dust, SodiumHydroxide, 3)
                .inputItems(inputs.protonatedFullereneSievingMatrix())
                .inputFluids(Water, 2000)
                .outputItems(inputs.saturatedFullereneSievingMatrix())
                .outputFluids(SodiumHydroxideSolution.getFluid(1000))
                .duration(40).EUt(VA[UHV])
                .save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "asteroid_fragment_dust")
                .inputItems(inputs.saturnRingGrunt())
                .outputItems(TagPrefix.dust, inputs.asteroidFragment())
                .inputFluids(GTMaterials.SulfuricAcid, 100)
                .outputFluids(TitanylSulfate.getFluid(100))
                .EUt(1920)
                .duration(400)
                .save(book.output());
        var DEHYDRATOR_RECIPES = book.machine(ChemicalProcess.DEHYDRATOR);
        if (DEHYDRATOR_RECIPES != null) {
            book.recipe(DEHYDRATOR_RECIPES, "oxidized_residues_output")
                    .inputFluids(OxidizedResidualSolution, 2000)
                    .outputItems(dust, inputs.oxidizedResidues(), 1)
                    .outputItems(dust, inputs.heavyOxidizedResidues(), 1)
                    .duration(80).EUt(3000)
                    .save(book.output());
        }
        var REACTION_FURNACE_RECIPES = book.machine(ChemicalProcess.REACTION_FURNACE);
        if (REACTION_FURNACE_RECIPES != null) {
            book.recipe(REACTION_FURNACE_RECIPES, "metallic_residues_output")
                    .inputItems(dust, inputs.oxidizedResidues(), 10)
                    .inputFluids(Hydrogen, 60000)
                    .outputItems(dust, inputs.metallicResidues(), 1)
                    .outputFluids(DiluteHydrofluoricAcid.getFluid(40000))
                    .duration(1600).EUt(VA[EV])
                    .blastFurnaceTemp(3500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "heavy_metallic_residues_output")
                    .inputItems(dust, inputs.heavyOxidizedResidues(), 10)
                    .inputFluids(Hydrogen, 60000)
                    .outputItems(dust, inputs.heavyMetallicResidues(), 1)
                    .outputFluids(DiluteHydrofluoricAcid.getFluid(40000))
                    .duration(1600).EUt(VA[EV])
                    .blastFurnaceTemp(3500)
                    .save(book.output());
        }
    }
}
