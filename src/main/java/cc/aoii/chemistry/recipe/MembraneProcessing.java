// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.item.ChemicalForms;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;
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

/** Membrane assembly, specialist baths and machine-specific steps. The catalog supplies their feedstocks. */
public final class MembraneProcessing {
    private MembraneProcessing() {}

    public static void register(RecipeBook book) {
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
    }

    public interface Inputs {
        Item aerographene();
        MaterialRegistryEntry amberGoldNanoFusilli();
        MaterialRegistryEntry amprosium();
        MaterialRegistryEntry animalCells();
        MaterialRegistryEntry bacterialGrowthMedium();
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
