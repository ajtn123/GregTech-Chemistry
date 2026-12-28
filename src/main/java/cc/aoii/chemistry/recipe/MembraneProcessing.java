// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.item.ChemicalForms;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.recipe.condition.CleanroomCondition;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import static cc.aoii.chemistry.material.Catalysts.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class MembraneProcessing {
    private MembraneProcessing() {}

    public static void register(RecipeBook book) {
        reactions(book);
        book.recipe(LARGE_CHEMICAL_RECIPES, "dimethylformamide")
                .inputFluids(Methanol, 2000)
                .inputFluids(Ammonia, 1000)
                .inputFluids(CarbonMonoxide, 1000)
                .outputFluids(Dimethylformamide.getFluid(3000))
                .outputFluids(Water.getFluid(1000))
                .duration(240).EUt(VA[HV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "dioxane_14")
                .inputFluids(EthyleneGlycol, 2000)
                .inputItems(ChemicalForms.CATALYST, GTMaterials.Magnesium)
                .outputFluids(Dioxane14.getFluid(1000))
                .outputFluids(Water.getFluid(1000))
                .duration(200).EUt(VA[HV]).save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "tetraethylammonium_hexafluorophosphate")
                .inputItems(dust, Phosphorus)
                .inputFluids(Methanol, 4000)
                .inputFluids(Ammonia, 1000)
                .inputFluids(Fluorine, 6000)
                .outputItems(dust, TetraethylammoniumHexafluorophosphate, 10)
                .outputFluids(Hydrogen.getFluid(2000))
                .duration(400).EUt(VA[EV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "acrylamide")
                .inputFluids(Acrylonitrile, 1000)
                .inputFluids(Water, 1000)
                .outputItems(dust, Acrylamide, 2)
                .duration(200).EUt(VA[HV]).save(book.output());
        book.recipe(FLUID_HEATER_RECIPES, "acrylamide_monomer")
                .inputItems(dust, Acrylamide)
                .outputFluids(AcrylamideMonomer.getFluid(1000))
                .duration(100).EUt(VA[MV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "sodium_citrate")
                .inputItems(dust, Sodium, 3)
                .inputFluids(CitricAcid, 1000)
                .outputItems(dust, SodiumCitrate, 3)
                .outputFluids(Hydrogen.getFluid(1000))
                .duration(160).EUt(VA[HV]).save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "hexadecyl_phosphate")
                .inputItems(dust, HexadecylBromide)
                .inputFluids(PhosphoricAcid, 1000)
                .inputFluids(Water, 1000)
                .outputItems(dust, HexadecylPhosphate, 2)
                .outputFluids(HydrobromicAcid.getFluid(1000))
                .duration(240).EUt(VA[EV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "sulfonated_hydroquinone")
                .inputItems(TagPrefix.dust, HydroquinoneDiacetate, 2)
                .inputFluids(GTMaterials.SulfuricAcid, 1000)
                .outputFluids(SulfonatedHydroquinone.getFluid(1000))
                .outputFluids(GTMaterials.AceticAcid.getFluid(2000))
                .EUt(1920L)
                .duration(200)
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "hydroquinone_diacetate")
                .inputFluids(Hydroquinone, 1000)
                .inputFluids(AceticAcid, 2000)
                .outputItems(dust, HydroquinoneDiacetate, 2)
                .outputFluids(Water.getFluid(1000))
                .duration(240).EUt(VA[EV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "z_difluoroethylene")
                .inputFluids(Ethylene, 1000)
                .inputFluids(Fluorine, 2000)
                .outputFluids(ZDifluoroethylene.getFluid(1000))
                .outputFluids(HydrofluoricAcid.getFluid(2000))
                .circuitMeta(5)
                .duration(200).EUt(VA[HV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "ethyl_acrylate2")
                .inputFluids(AcrylicAcid, 1000)
                .inputFluids(GTMaterials.Methanol, 1000)
                .inputFluids(GTMaterials.SulfuricAcid, 1000)
                .outputFluids(MethylAcrylate.getFluid(1000))
                .outputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(1000))
                .EUt(120L)
                .duration(600)
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "peroxyacetic_acid")
                .inputFluids(GTMaterials.AceticAnhydride, 1000)
                .inputFluids(GTMaterials.HydrogenPeroxide, 1000)
                .outputFluids(PeroxyaceticAcid.getFluid(1000))
                .outputFluids(GTMaterials.AceticAcid.getFluid(1000))
                .EUt(120L)
                .duration(600)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "polysulfone_polyvinylpyrrolidone_blend")
                .inputItems(dust, Polysulfone, 2)
                .inputFluids(Polyvinylpyrrolidone, 144)
                .outputItems(dust, PolysulfonePolyvinylpyrrolidoneBlend, 3)
                .duration(240).EUt(VA[UV]).save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "bpdc_ni_ppy_hydrogel")
                .inputItems(dust, DicarboxyBiphenyl)
                .inputItems(dust, Nickel)
                .inputItems(dust, Polypyrrole)
                .inputFluids(Water, 1000)
                .inputFluids(Dioxane14, 1000)
                .outputItems(dust, BPDCNiPPYHydrogel, 4)
                .outputFluids(Dioxane14.getFluid(1000))
                .duration(600).EUt(VA[IV]).save(book.output());
        book.recipe(MIXER_RECIPES, "tetrachloroauric_acid_silver_nitrate_premix_solution")
                .inputFluids(SilverNitrateSolution, 1000)
                .inputFluids(ChloroauricAcid, 1000)
                .outputFluids(TetrachloroauricAcidSilverNitratePremixSolution.getFluid(2000))
                .EUt(30L)
                .duration(200)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "sdbhic_resin_ion_membrane")
                .inputItems(TagPrefix.foil, SDBHICResin, 16)
                .inputItems(ChemicalForms.CATALYST, RhodiumRheniumNaquadahCatalyst)
                .inputItems(Items.SPONGE)
                .outputItems(ChemicalForms.ION_MEMBRANE, SDBHICResin)
                .inputFluids(GTMaterials.Polycaprolactam, 144)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "polypyrrole_ion_membrane")
                .inputItems(TagPrefix.foil, Polypyrrole, 16)
                .inputItems(ChemicalForms.CATALYST, RhodiumRheniumNaquadahCatalyst)
                .outputItems(ChemicalForms.ION_MEMBRANE, Polypyrrole)
                .inputItems(Items.SPONGE)
                .inputFluids(GTMaterials.Polycaprolactam, 144)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "polyvinylidene_fluoride_ion_membrane")
                .inputItems(TagPrefix.foil, PolyvinylideneFluoride, 16)
                .inputItems(ChemicalForms.CATALYST, Silver)
                .inputItems(Items.SPONGE)
                .outputItems(ChemicalForms.ION_MEMBRANE, PolyvinylideneFluoride)
                .inputFluids(GTMaterials.Polycaprolactam, 144)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "polytetrafluoroethylene_ion_membrane")
                .inputItems(TagPrefix.foil, GTMaterials.Polytetrafluoroethylene, 16)
                .inputItems(ChemicalForms.CATALYST, Nickel)
                .inputItems(Items.SPONGE.asItem())
                .outputItems(ChemicalForms.ION_MEMBRANE, GTMaterials.Polytetrafluoroethylene)
                .inputFluids(GTMaterials.Polycaprolactam, 144)
                .EUt(8168)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "graphene_ion_membrane")
                .inputItems(TagPrefix.foil, GTMaterials.Graphene, 16)
                .inputItems(ChemicalForms.CATALYST, Platinum)
                .inputItems(Items.SPONGE.asItem())
                .outputItems(ChemicalForms.ION_MEMBRANE, GTMaterials.Graphene)
                .inputFluids(GTMaterials.Polycaprolactam, 144)
                .EUt(8168)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "polous_polyolefin_sulfonate_ion_membrane")
                .inputItems(TagPrefix.foil, PolousPolyolefinSulfonate, 16)
                .inputItems(ChemicalForms.CATALYST, TitaniumDioxideNanotubes)
                .inputItems(Items.SPONGE.asItem())
                .outputItems(ChemicalForms.ION_MEMBRANE, PolousPolyolefinSulfonate)
                .inputFluids(GTMaterials.Polycaprolactam, 144)
                .EUt(8168)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "perfluorosulfonic_acid_polytetrafluoroethylene_copolymer_ion_membrane")
                .inputItems(TagPrefix.foil, PerfluorosulfonicAcidPolytetrafluoroethyleneCopolymer, 16)
                .inputItems(ChemicalForms.CATALYST, RhodiumRheniumNaquadahCatalyst)
                .inputItems(Items.SPONGE.asItem())
                .outputItems(ChemicalForms.ION_MEMBRANE, PerfluorosulfonicAcidPolytetrafluoroethyleneCopolymer)
                .inputFluids(GTMaterials.Polycaprolactam, 144)
                .EUt(8168)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "polyacrylic_acid_ion_membrane")
                .inputItems(TagPrefix.foil, PolyacrylicAcid, 16)
                .inputItems(ChemicalForms.CATALYST, Palladium)
                .inputItems(Items.SPONGE)
                .outputItems(ChemicalForms.ION_MEMBRANE, PolyacrylicAcid)
                .inputFluids(GTMaterials.Polycaprolactam, 144)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        var POLYMERIZATION_REACTOR_RECIPES = book.machine(ChemicalProcess.POLYMERIZATION_REACTOR);
        if (POLYMERIZATION_REACTOR_RECIPES != null) {
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polyacrylamide")
                    .notConsumable(GTItems.BLACKLIGHT.asItem())
                    .outputItems(TagPrefix.dust, Polyacrylamide)
                    .inputFluids(AcrylamideMonomer, 1000)
                    .EUt(1920L)
                    .duration(300)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polypyrrole")
                    .inputItems(dust, Pyrrole, 2)
                    .inputFluids(PeroxyaceticAcid, 1000)
                    .outputItems(dust, Polypyrrole, 2)
                    .outputFluids(Water.getFluid(1000))
                    .outputFluids(AceticAcid.getFluid(1000))
                    .duration(400).EUt(VA[IV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "sodium_fluoride_dust")
                    .inputItems(TagPrefix.dust, Difluorobenzophenone, 24)
                    .inputItems(TagPrefix.dust, GTMaterials.SodaAsh, 6)
                    .outputItems(TagPrefix.dust, SodiumFluoride)
                    .inputFluids(SulfonatedHydroquinone, 1000)
                    .outputFluids(SulfonatedPolyetherEtherKetone.getFluid(2592))
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(1000))
                    .EUt(122880L)
                    .duration(250)
                    .addCondition(new CleanroomCondition(false, CleanroomType.CLEANROOM))
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polysulfone_dust")
                    .outputItems(TagPrefix.dust, Polysulfone, 4)
                    .inputFluids(Hydroquinone, 1000)
                    .inputFluids(ChlorosulfonicAcid, 1000)
                    .outputFluids(GTMaterials.HydrochloricAcid.getFluid(1000))
                    .EUt(7680L)
                    .duration(400)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polyvinylidene_fluoride_dust")
                    .outputItems(TagPrefix.dust, PolyvinylideneFluoride, 2)
                    .inputFluids(Oxygen, 1000)
                    .inputFluids(ZDifluoroethylene, 192)
                    .circuitMeta(1)
                    .EUt(30L)
                    .duration(160)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polyacrylic_acid_dust")
                    .outputItems(TagPrefix.dust, PolyacrylicAcid, 16)
                    .inputFluids(MethylAcrylate, 4000)
                    .inputFluids(GTMaterials.AceticAcid, 4000)
                    .inputFluids(GTMaterials.TitaniumTetrachloride, 100)
                    .outputFluids(GTMaterials.MethylAcetate.getFluid(4000))
                    .EUt(300L)
                    .duration(200)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "perfluorosulfonic_acid_polytetrafluoroethylene_copolymer_dust")
                    .inputItems(dust, BenzoylPeroxide)
                    .inputItems(dust, BromoSuccinamide)
                    .inputFluids(Tetrafluoroethylene, 6000)
                    .inputFluids(PerfluorooctanesulfonicAcid, 4000)
                    .outputItems(dust, PerfluorosulfonicAcidPolytetrafluoroethyleneCopolymer, 10)
                    .EUt(72000)
                    .duration(1200)
                    .save(book.output());
        }
        var REACTION_FURNACE_RECIPES = book.machine(ChemicalProcess.REACTION_FURNACE);
        if (REACTION_FURNACE_RECIPES != null) {
            book.recipe(REACTION_FURNACE_RECIPES, "hydrofluoric_acidperfluorooctanesulfonic_acid")
                    .inputFluids(Octane, 1000)
                    .inputFluids(Fluorine, 36000)
                    .inputFluids(ChlorosulfonicAcid, 1000)
                    .outputFluids(HydrofluoricAcid.getFluid(72000))
                    .outputFluids(PerfluorooctanesulfonicAcid.getFluid(1000))
                    .outputFluids(HydrochloricAcid.getFluid(1000))
                    .EUt(3600)
                    .blastFurnaceTemp(6000)
                    .duration(1200)
                    .save(book.output());
        }
    }

    private static void reactions(RecipeBook book) {
        var REACTION_FURNACE_RECIPES = book.machine(ChemicalProcess.REACTION_FURNACE);
        if (REACTION_FURNACE_RECIPES != null) {
            book.recipe(REACTION_FURNACE_RECIPES, "polyvinyl_alcohol_dust")
                    .outputItems(dust, PolyvinylAlcohol, 2)
                    .inputFluids(PolyvinylAcetate, 1000)
                    .notConsumableFluid(SodiumHydroxideSolution.getFluid(1000))
                    .outputFluids(AceticAcid.getFluid(1000))
                    .EUt(1830L)
                    .duration(200)
                    .blastFurnaceTemp(2000)
                    .save(book.output());
        }
    }

    public interface Inputs {
        Item aerographene();
        MaterialRegistryEntry amberGoldNanoFusilli();
        MaterialRegistryEntry amprosium();
        MaterialRegistryEntry animalCells();
        MaterialRegistryEntry bacterialGrowthMedium();
        MaterialRegistryEntry cryolite();
        MaterialRegistryEntry eschericiaColi();
        MaterialRegistryEntry metallochaperoneProtein();
        Item nafion();
        MaterialRegistryEntry nanoScaleRhenium();
        MaterialRegistryEntry nanoScaleTungsten();
        MaterialRegistryEntry osmoticPumpProtein();
        MaterialRegistryEntry protonPumpATPSynthase();
        MaterialRegistryEntry tritiumNanonetLayer();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        book.recipe(LARGE_CHEMICAL_RECIPES, "cryolite")
                .inputItems(dust, Sodium, 3)
                .inputItems(dust, Aluminium)
                .inputFluids(Fluorine, 6000)
                .outputItems(dust, inputs.cryolite(), 10)
                .duration(240).EUt(VA[HV]).save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "nafion")
                .inputItems(ChemicalForms.ION_MEMBRANE, PerfluorosulfonicAcidPolytetrafluoroethyleneCopolymer)
                .inputItems(dustSmall, inputs.amprosium())
                .inputFluids(SulfuricAcid, 1000)
                .inputFluids(DistilledWater, 1000)
                .outputItems(inputs.nafion())
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(1200).EUt(VA[UV]).save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "amber_gold_nano_fusilli")
                .inputItems(dust, SodiumCitrate)
                .inputFluids(TetrachloroauricAcidSilverNitratePremixSolution, 1000)
                .chancedInput(Dimethylformamide.getFluid(1000), 1000)
                .outputItems(dust, inputs.amberGoldNanoFusilli(), 2)
                .duration(600).EUt(VA[IV]).save(book.output());
        book.recipe(MIXER_RECIPES, "metallochaperone_biomaterial")
                .inputItems(dust, inputs.metallochaperoneProtein(), 2)
                .inputItems(dust, inputs.osmoticPumpProtein())
                .inputItems(dust, inputs.tritiumNanonetLayer())
                .inputItems(dust, PolyvinylAlcohol, 2)
                .outputItems(dust, MetallochaperoneBiomaterial, 6)
                .duration(600).EUt(VA[LuV]).save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "polyvinyl_alcohol_ion_membrane")
                .inputItems(TagPrefix.foil, PolyvinylAlcohol, 16)
                .inputItems(ChemicalForms.CATALYST, inputs.nanoScaleTungsten())
                .inputItems(Items.SPONGE)
                .outputItems(ChemicalForms.ION_MEMBRANE, PolyvinylAlcohol)
                .inputFluids(GTMaterials.Polycaprolactam, 144)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "ce_ox_poly_dopamine_reinforced_polytetrafluoroethylene_ion_membrane")
                .inputItems(TagPrefix.foil, CeOxPolyDopamineReinforcedPolytetrafluoroethylene, 16)
                .inputItems(ChemicalForms.CATALYST, Hafnium)
                .outputItems(ChemicalForms.ION_MEMBRANE, CeOxPolyDopamineReinforcedPolytetrafluoroethylene)
                .inputItems(inputs.nafion())
                .inputFluids(Polyimide, 144)
                .EUt(8168)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "nanocrack_regulated_self_humidifying_composite_material_ion_membrane")
                .inputItems(TagPrefix.foil, NanocrackRegulatedSelfHumidifyingCompositeMaterial, 16)
                .inputItems(ChemicalForms.CATALYST, RhodiumTriphenylphosphineChloride)
                .outputItems(ChemicalForms.ION_MEMBRANE, NanocrackRegulatedSelfHumidifyingCompositeMaterial)
                .inputItems(inputs.nafion())
                .inputFluids(Polyimide, 144)
                .EUt(8168)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "sulfonated_polyether_ether_ketone_ion_membrane")
                .inputItems(TagPrefix.foil, SulfonatedPolyetherEtherKetone, 16)
                .inputItems(ChemicalForms.CATALYST, BisCyclopentadienylHafniumOxide)
                .inputItems(inputs.aerographene())
                .outputItems(ChemicalForms.ION_MEMBRANE, SulfonatedPolyetherEtherKetone)
                .inputFluids(Polyimide, 144)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "polyacrylamide_ion_membrane")
                .inputItems(TagPrefix.foil, Polyacrylamide, 16)
                .inputItems(ChemicalForms.CATALYST, BisCyclopentadienylHafniumOxide)
                .inputItems(inputs.aerographene())
                .outputItems(ChemicalForms.ION_MEMBRANE, Polyacrylamide)
                .inputFluids(Polyimide, 144)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "boron_oxygen_framework_ion_membrane")
                .inputItems(TagPrefix.foil, BoronOxygenFramework, 16)
                .inputItems(ChemicalForms.CATALYST, inputs.nanoScaleRhenium())
                .inputItems(inputs.nafion())
                .outputItems(ChemicalForms.ION_MEMBRANE, BoronOxygenFramework)
                .inputFluids(Polyimide, 144)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "polyimide_ion_membrane")
                .inputItems(ChemicalForms.CATALYST, GTMaterials.Copper)
                .inputItems(inputs.aerographene())
                .outputItems(ChemicalForms.ION_MEMBRANE, Polyimide)
                .inputFluids(Polyimide, 576)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "polybenzimidazole_ion_membrane")
                .inputItems(TagPrefix.foil, GTMaterials.Polybenzimidazole, 16)
                .inputItems(ChemicalForms.CATALYST, CoAcAbCatalyst)
                .inputItems(inputs.aerographene())
                .outputItems(ChemicalForms.ION_MEMBRANE, GTMaterials.Polybenzimidazole)
                .inputFluids(Polyimide, 144)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "polysulfone_ion_membrane")
                .inputItems(TagPrefix.foil, Polysulfone, 16)
                .inputItems(ChemicalForms.CATALYST, inputs.amberGoldNanoFusilli())
                .inputItems(inputs.nafion())
                .outputItems(ChemicalForms.ION_MEMBRANE, Polysulfone)
                .inputFluids(Polyimide, 144)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "polysulfone_polyvinylpyrrolidone_blend_ion_membrane")
                .inputItems(TagPrefix.foil, PolysulfonePolyvinylpyrrolidoneBlend, 16)
                .inputItems(ChemicalForms.CATALYST, DMAP)
                .inputItems(inputs.nafion())
                .outputItems(ChemicalForms.ION_MEMBRANE, PolysulfonePolyvinylpyrrolidoneBlend)
                .inputFluids(Polyimide, 144)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "bpdc_ni_ppy_hydrogel_ion_membrane")
                .inputItems(TagPrefix.foil, BPDCNiPPYHydrogel, 16)
                .inputItems(ChemicalForms.CATALYST, DMAP)
                .inputItems(inputs.nafion())
                .inputFluids(Polyimide, 144)
                .outputItems(ChemicalForms.ION_MEMBRANE, BPDCNiPPYHydrogel)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        book.recipe(ASSEMBLER_RECIPES, "metallochaperone_biomaterial_ion_membrane")
                .inputItems(TagPrefix.foil, MetallochaperoneBiomaterial, 16)
                .inputItems(ChemicalForms.CATALYST, inputs.protonPumpATPSynthase())
                .inputItems(inputs.nafion())
                .outputItems(ChemicalForms.ION_MEMBRANE, MetallochaperoneBiomaterial)
                .inputFluids(Polyimide, 144)
                .EUt(8168L)
                .duration(600)
                .save(book.output());
        var BIOCHEMICAL_REACTION_RECIPES = book.machine(ChemicalProcess.BIOCHEMICAL_REACTION);
        if (BIOCHEMICAL_REACTION_RECIPES != null) {
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "malic_acid")
                    .notConsumable(dust, inputs.eschericiaColi())
                    .inputItems(dust, Sugar)
                    .inputFluids(Water, 1000)
                    .outputItems(dust, MalicAcid)
                    .outputFluids(Hydrogen.getFluid(1000))
                    .duration(400).EUt(VA[EV]).save(book.output());
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "adenosine_triphosphate_disodium_salt")
                    .inputItems(dust, Sugar, 2)
                    .inputItems(dust, Sodium, 2)
                    .inputItems(dust, Phosphorus, 3)
                    .inputFluids(Ammonia, 5000)
                    .inputFluids(inputs.bacterialGrowthMedium(), 1000)
                    .outputItems(dust, AdenosineTriphosphateDisodiumSalt, 12)
                    .outputFluids(Water.getFluid(1000))
                    .cleanroom(CleanroomType.STERILE_CLEANROOM)
                    .duration(600).EUt(VA[IV]).save(book.output());
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "metallochaperone_protein")
                    .inputItems(dust, Glutamine)
                    .inputItems(dust, Copper)
                    .inputFluids(inputs.animalCells(), 1000)
                    .outputItems(dust, inputs.metallochaperoneProtein(), 3)
                    .cleanroom(CleanroomType.STERILE_CLEANROOM)
                    .duration(600).EUt(VA[IV]).save(book.output());
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "osmotic_pump_protein")
                    .inputItems(dust, Glutamine)
                    .inputItems(dust, AdenosineTriphosphateDisodiumSalt)
                    .inputFluids(inputs.animalCells(), 1000)
                    .outputItems(dust, inputs.osmoticPumpProtein(), 3)
                    .cleanroom(CleanroomType.STERILE_CLEANROOM)
                    .duration(600).EUt(VA[IV]).save(book.output());
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "proton_pump_atp_synthase")
                    .inputItems(dust, inputs.osmoticPumpProtein(), 2)
                    .inputItems(dust, AdenosineTriphosphateDisodiumSalt)
                    .outputItems(dust, inputs.protonPumpATPSynthase(), 3)
                    .cleanroom(CleanroomType.STERILE_CLEANROOM)
                    .duration(800).EUt(VA[LuV]).save(book.output());
        }
        var PHYSICAL_VAPOR_DEPOSITION_RECIPES = book.machine(ChemicalProcess.PHYSICAL_VAPOR_DEPOSITION);
        if (PHYSICAL_VAPOR_DEPOSITION_RECIPES != null) {
            book.recipe(PHYSICAL_VAPOR_DEPOSITION_RECIPES, "tritium_nanonet_layer_dust")
                    .chancedInput(new ItemStack(ChemicalHelper.getItem(TagPrefix.wireFine, CarbonNanotubes)), 8976)
                    .outputItems(TagPrefix.dust, inputs.tritiumNanonetLayer())
                    .inputFluids(GTMaterials.Tritanium, 144)
                    .EUt(30000L)
                    .duration(200)
                    .save(book.output());
        }
    }
}
