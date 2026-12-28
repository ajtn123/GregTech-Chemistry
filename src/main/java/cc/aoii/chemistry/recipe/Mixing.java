// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.fluid.ChemicalPhases;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import static cc.aoii.chemistry.material.Brines.*;
import static cc.aoii.chemistry.material.Catalysts.*;
import static cc.aoii.chemistry.material.Electrolytes.*;
import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.Refining.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Mixing {
    private Mixing() {}

    public static void register(RecipeBook book) {
        reactions(book);
        book.recipe(MIXER_RECIPES, "absolute_ethanol")
                .inputFluids(Ethanol, 1000)
                .inputItems(TagPrefix.dust, ZeoliteSievingPellets)
                .outputFluids(AbsoluteEthanol.getFluid(1000))
                .outputItems(TagPrefix.dust, WetZeoliteSievingPellets)
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(100).EUt(120).save(book.output());
        book.recipe(MIXER_RECIPES, "piranha_solution")
                .inputFluids(HydrogenPeroxide, 1000)
                .inputFluids(SulfuricAcid, 1000)
                .outputFluids(PiranhaSolution.getFluid(2000))
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(50).EUt(30).save(book.output());
        book.recipe(MIXER_RECIPES, "potassium_pyrosulfate_dust")
                .inputItems(TagPrefix.dust, GTMaterials.Potassium, 2)
                .inputItems(TagPrefix.dust, GTMaterials.Sulfur, 2)
                .inputFluids(GTMaterials.Oxygen, 7000)
                .outputItems(TagPrefix.dust, PotassiumPyrosulfate, 11)
                .EUt(120)
                .duration(120)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "actinoids_dust")
                .inputItems(TagPrefix.dust, ActinoidsMix1)
                .inputItems(TagPrefix.dust, ActinoidsMix2)
                .outputItems(TagPrefix.dust, ActinoidsMix, 2)
                .EUt(31457280)
                .duration(400)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "znfealcl_dust")
                .inputItems(TagPrefix.dust, GTMaterials.Zinc)
                .inputItems(TagPrefix.dust, GTMaterials.Iron)
                .inputItems(TagPrefix.dust, GTMaterials.Aluminium)
                .inputFluids(GTMaterials.Chlorine, 1000)
                .outputItems(TagPrefix.dust, ZnFeAlClCatalyst, 4)
                .EUt(15360)
                .duration(250)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "iridium_trichloride_solution")
                .inputItems(TagPrefix.dust, GTMaterials.IridiumChloride, 4)
                .inputFluids(GTMaterials.HypochlorousAcid, 1000)
                .inputFluids(GTMaterials.NitricAcid, 1000)
                .outputFluids(IridiumTrichlorideSolution.getFluid(1000))
                .EUt(1920)
                .duration(360)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "mixed_astatide_salts_dust")
                .inputItems(TagPrefix.dust, GTMaterials.Holmium)
                .inputItems(TagPrefix.dust, GTMaterials.Thulium)
                .inputItems(TagPrefix.dust, GTMaterials.Copernicium)
                .inputItems(TagPrefix.dust, GTMaterials.Flerovium)
                .inputFluids(AstatideSolution, 3000)
                .inputFluids(GTMaterials.DistilledWater, 3000)
                .outputItems(TagPrefix.dust, MixedAstatideSalts, 7)
                .outputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(6000))
                .EUt(122880)
                .duration(400)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "rocket_fuel_h8n4c2o4")
                .inputFluids(GTMaterials.Dimethylhydrazine, 1000)
                .inputFluids(GTMaterials.DinitrogenTetroxide, 1000)
                .outputFluids(RocketFuelH8n4c2o4.getFluid(1000))
                .EUt(1920)
                .duration(480)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "viscoelastic_polyurethane")
                .inputItems(TagPrefix.dust, GTMaterials.Calcite, 5)
                .inputFluids(Polyurethane, 1000)
                .inputFluids(EthyleneGlycol, 1000)
                .outputFluids(ViscoelasticPolyurethane.getFluid(2000))
                .EUt(120)
                .duration(110)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "astatide_solution")
                .inputItems(TagPrefix.dust, GTMaterials.Astatine)
                .inputFluids(GTMaterials.SulfuricAcid, 1000)
                .outputFluids(AstatideSolution.getFluid(1000))
                .EUt(1920)
                .duration(200)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "silica_alumina_gel_dust")
                .inputItems(TagPrefix.dust, Alumina, 5)
                .inputItems(TagPrefix.dust, SilicaGel, 3)
                .outputItems(TagPrefix.dust, SilicaAluminaGel)
                .EUt(120)
                .duration(60)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "sodium_nitrate_solution")
                .inputItems(TagPrefix.dust, SodiumNitrate, 5)
                .inputFluids(GTMaterials.Water, 1000)
                .outputFluids(SodiumNitrateSolution.getFluid(1000))
                .EUt(120)
                .duration(80)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "glucose_iron_solution")
                .inputItems(TagPrefix.dust, Glucose, 24)
                .inputFluids(GTMaterials.Iron3Chloride, 1000)
                .outputFluids(GlucoseIronSolution.getFluid(1000))
                .EUt(30)
                .duration(80)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "sodium_ethylate_dust")
                .inputItems(TagPrefix.dust, GTMaterials.Sodium)
                .inputFluids(GTMaterials.Ethanol, 1000)
                .outputItems(TagPrefix.dust, SodiumEthylate, 9)
                .outputFluids(GTMaterials.Hydrogen.getFluid(1000))
                .EUt(120)
                .duration(100)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "silica_gel_base")
                .inputItems(TagPrefix.dust, GTMaterials.SiliconDioxide, 3)
                .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide, 3)
                .inputFluids(GTMaterials.DistilledWater, 1000)
                .outputFluids(SilicaGelBase.getFluid(1000))
                .EUt(120)
                .duration(80)
                .cleanroom(CleanroomType.CLEANROOM)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "kelp_slurry")
                .inputItems(Items.DRIED_KELP.asItem(), 8)
                .inputFluids(GTMaterials.Water, 1000)
                .outputFluids(KelpSlurry.getFluid(1000))
                .EUt(30)
                .duration(600)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "rocket_fuel_cn3h7o3")
                .inputFluids(Monomethylhydrazine, 1000)
                .inputFluids(GTMaterials.NitricAcid, 1000)
                .outputFluids(RocketFuelCn3h7o3.getFluid(1000))
                .EUt(1920)
                .duration(200)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "gamma_rays_photoresist")
                .inputItems(TagPrefix.dust, Borocarbide, 29)
                .inputItems(TagPrefix.dust, LanthanumEmbeddedFullerene, 4)
                .inputFluids(EuvPhotoresist, 1000)
                .inputFluids(Trichloroflerane, 1000)
                .outputFluids(GammaRaysPhotoresist.getFluid(1000))
                .EUt(1966080)
                .duration(800)
                .cleanroom(CleanroomType.CLEANROOM)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "germanium_containing_precipitate_dust")
                .inputFluids(AshLeachingSolution, 1000)
                .inputFluids(Tannic, 1000)
                .outputItems(TagPrefix.dust, GermaniumContainingPrecipitate)
                .EUt(120)
                .duration(200)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "perlite_dust")
                .inputItems(TagPrefix.dust, GTMaterials.Obsidian, 2)
                .inputFluids(GTMaterials.Water, 1000)
                .outputItems(TagPrefix.dust, GTMaterials.Perlite, 3)
                .EUt(480)
                .duration(300)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "rocket_fuel_rp_1")
                .inputFluids(Rp1, 1000)
                .inputFluids(GTMaterials.Oxygen.getFluid(FluidStorageKeys.LIQUID, 1000))
                .outputFluids(RocketFuelRp1.getFluid(1000))
                .EUt(1920)
                .duration(16)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "euv_photoresist")
                .inputItems(TagPrefix.dust, BisethylenedithiotetraselenafulvalenePerrhenate, 31)
                .inputFluids(Photoresist, 1000)
                .inputFluids(PolyurethaneResin, 1000)
                .outputFluids(EuvPhotoresist.getFluid(1000))
                .EUt(524288)
                .duration(400)
                .cleanroom(CleanroomType.CLEANROOM)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "xenoxene_mixture")
                .inputItems(TagPrefix.dustTiny, Radox)
                .inputItems(TagPrefix.dust, GTMaterials.Antimony)
                .inputItems(TagPrefix.dust, GTMaterials.Osmium)
                .inputItems(TagPrefix.dust, GTMaterials.EnderEye)
                .inputFluids(Xenoxene, 1000)
                .inputFluids(GTMaterials.Xenon, 9000)
                .outputFluids(XenoxeneMixture.getFluid(10000))
                .EUt(1966080)
                .duration(800)
                .cleanroom(CleanroomType.CLEANROOM)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "dense_hydrazine_fuel_mixture")
                .inputFluids(Hydrazine, 1000)
                .inputFluids(GTMaterials.Methanol, 1000)
                .outputFluids(DenseHydrazineFuelMixture.getFluid(1000))
                .EUt(240)
                .duration(320)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "sodium_aluminium_hydride_dust")
                .inputItems(TagPrefix.dust, AluminiumHydride, 4)
                .inputItems(TagPrefix.dust, SodiumHydride, 2)
                .outputItems(TagPrefix.dust, SodiumAluminiumHydride, 6)
                .EUt(30)
                .duration(190)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "grass_block")
                .inputItems(Blocks.DIRT.asItem())
                .inputItems(Blocks.SHORT_GRASS.asItem())
                .outputItems(Blocks.GRASS_BLOCK.asItem())
                .EUt(16)
                .duration(200)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "graphene_gel_suspension_dust")
                .inputItems(TagPrefix.dust, GrapheneOxide, 3)
                .inputFluids(Resorcinol, 1000)
                .inputFluids(GTMaterials.Formaldehyde, 1000)
                .outputItems(TagPrefix.dust, GrapheneGelSuspension)
                .EUt(120)
                .duration(100)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "lanthanum_fullerene_mix_dust")
                .inputItems(TagPrefix.dust, GTMaterials.Lanthanum)
                .inputItems(TagPrefix.dust, UnfoldedFullerene)
                .outputItems(TagPrefix.dust, LanthanumFullereneMix, 2)
                .EUt(30720)
                .duration(200)
                .cleanroom(CleanroomType.CLEANROOM)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "rhodium_rhenium_naquadah_dust")
                .inputItems(TagPrefix.dust, GTMaterials.Rhenium)
                .inputItems(TagPrefix.dust, GTMaterials.Rhodium)
                .inputItems(TagPrefix.dust, GTMaterials.Naquadah)
                .outputItems(TagPrefix.dust, RhodiumRheniumNaquadahCatalyst)
                .EUt(84500)
                .duration(260)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "polycyclic_aromatic_mixture_dust")
                .inputItems(TagPrefix.dust, Tetracene, 2)
                .inputFluids(GTMaterials.Naphthalene, 1000)
                .outputItems(TagPrefix.dust, PolycyclicAromaticMixture, 3)
                .EUt(7680)
                .duration(240)
                .cleanroom(CleanroomType.CLEANROOM)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "boron_trifluoride_acetate")
                .inputFluids(DiethylEther, 1000)
                .inputFluids(BoronFluoride, 1000)
                .outputFluids(BoronTrifluorideAcetate.getFluid(1000))
                .EUt(125)
                .duration(150)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "explosivehydrazine")
                .notConsumable(GTItems.FIELD_GENERATOR_LuV.asItem())
                .inputItems(GTItems.GELLED_TOLUENE, 16)
                .inputItems(Items.FIRE_CHARGE.asItem(), 8)
                .inputFluids(GTMaterials.GlycerylTrinitrate, 1000)
                .inputFluids(DenseHydrazineFuelMixture, 3000)
                .outputFluids(ExplosiveHydrazine.getFluid(4000))
                .EUt(1920)
                .duration(480)
                .cleanroom(CleanroomType.CLEANROOM)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "viscoelastic_polyurethane_foam")
                .inputFluids(ViscoelasticPolyurethane, 1000)
                .inputFluids(GTMaterials.Air, 1000)
                .outputFluids(ViscoelasticPolyurethaneFoam.getFluid(2000))
                .EUt(120)
                .duration(150)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "naquadah_solution")
                .inputItems(TagPrefix.dust, GTMaterials.Naquadah, 2)
                .inputFluids(AmmoniumNitrateSolution, 1000)
                .outputFluids(NaquadahSolution.getFluid(1000))
                .EUt(30720)
                .duration(400)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "ti_al_chloride")
                .inputItems(TagPrefix.dust, AluminiumChloride, 4)
                .inputFluids(GTMaterials.TitaniumTetrachloride, 1000)
                .outputItems(TagPrefix.dust, TiAlChloride)
                .EUt(120)
                .duration(400)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "aluminium_hydroxide_dust")
                .inputItems(TagPrefix.dust, SodiumAluminate, 4)
                .inputFluids(GTMaterials.Water, 3000)
                .outputItems(TagPrefix.dust, AluminiumHydroxide, 7)
                .outputFluids(SodiumHydroxideSolution.getFluid(1000))
                .EUt(30)
                .duration(120)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "coolant_liquid")
                .inputItems(TagPrefix.dust, GTMaterials.Lazurite, 2)
                .inputFluids(GTMaterials.DistilledWater, 1000)
                .outputFluids(CoolantLiquid.getFluid(1000))
                .EUt(30)
                .duration(200)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "clear_ammonia_solution")
                .inputFluids(GTMaterials.Ammonia, 1000)
                .inputFluids(GTMaterials.DistilledWater, 1000)
                .outputFluids(ClearAmmoniaSolution.getFluid(1000))
                .EUt(480)
                .duration(100)
                .cleanroom(CleanroomType.CLEANROOM)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "potin")
                .inputItems(TagPrefix.dust, GTMaterials.Copper, 6)
                .inputItems(TagPrefix.dust, GTMaterials.Tin, 2)
                .inputItems(TagPrefix.dust, GTMaterials.Lead)
                .circuitMeta(3)
                .outputItems(TagPrefix.dust, GTMaterials.Potin, 9)
                .duration(400)
                .EUt(7)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "dna_extraction_solution")
                .inputItems(TagPrefix.dust, CTAB)
                .inputItems(TagPrefix.dust, EDTA)
                .inputFluids(DistilledWater, 12000)
                .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide, 4)
                .inputFluids(TrisHydrochlorideSolution, 4000)
                .outputFluids(DNAExtractionBuffer.getFluid(16000))
                .EUt(7680)
                .duration(200)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "iron_chromium_redox_flow_battery_electrolyte_energy_release_cathode")
                .inputItems(TagPrefix.dust, IronSulfate, 4)
                .inputItems(TagPrefix.dust, SodiumSulfate)
                .inputFluids(GTMaterials.SulfuricAcid, 4000)
                .inputFluids(GTMaterials.Oxygen, 1000)
                .outputFluids(IronChromiumRedoxFlowBatteryElectrolyte.getFluid(ChemicalPhases.ENERGY_RELEASE, 16000))
                .EUt(1920)
                .duration(220)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "cerium_4_sulfate")
                .inputItems(TagPrefix.dust, GTMaterials.Cerium)
                .inputFluids(GTMaterials.SulfuricAcid, 1000)
                .inputFluids(GTMaterials.Oxygen, 2000)
                .outputFluids(Cerium4Sulfate.getFluid(1000))
                .EUt(30)
                .duration(30)
                .save(book.output());
    }

    private static void reactions(RecipeBook book) {
        book.recipe(MIXER_RECIPES, "tin_alloy")
                .inputItems(TagPrefix.dust, GTMaterials.Iron)
                .inputFluids(GTMaterials.Tin, 144)
                .outputFluids(GTMaterials.TinAlloy.getFluid(288))
                .EUt(30)
                .duration(200)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "rooted_dirt")
                .chancedInput(new ItemStack(Blocks.MOSS_CARPET.asItem()), 1000)
                .inputItems(Blocks.DIRT.asItem())
                .outputItems(Blocks.ROOTED_DIRT.asItem())
                .EUt(16)
                .duration(200)
                .save(book.output());
    }

    public interface Inputs {
        MaterialRegistryEntry animalCells();
        MaterialRegistryEntry bacterialGrowthMedium();
        MaterialRegistryEntry bloodCells();
        MaterialRegistryEntry fluorite();
        MaterialRegistryEntry highEnergyMixture();
        Item micaBasedPulp();
        Item protonatedFullereneSievingMatrix();
        Item saturatedFullereneSievingMatrix();
        Item scrap();
        MaterialRegistryEntry taranium();
        MaterialRegistryEntry triniumCompoundFront();
        MaterialRegistryEntry tungstenBoronMixture();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        book.recipe(MIXER_RECIPES, "mica_based_pulp")
                .inputItems(TagPrefix.dust, GTMaterials.Mica, 3)
                .inputItems(TagPrefix.dust, GTMaterials.RawRubber, 2)
                .outputItems(inputs.micaBasedPulp(), 5)
                .EUt(8)
                .duration(300)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "high_energy_mixture_dust")
                .inputItems(TagPrefix.dust, GTMaterials.Glowstone, 4)
                .inputItems(TagPrefix.dust, GTMaterials.Redstone, 2)
                .inputItems(TagPrefix.dust, GTMaterials.Aluminium)
                .circuitMeta(3)
                .outputItems(TagPrefix.dust, inputs.highEnergyMixture(), 4)
                .EUt(480)
                .duration(600)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "fertilizer_")
                .inputItems(GTItems.FERTILIZER)
                .inputItems(inputs.scrap(), 2)
                .outputItems(GTItems.FERTILIZER, 2)
                .EUt(480)
                .duration(40)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "molten_calcium_salts")
                .inputItems(TagPrefix.dust, GTMaterials.Calcium)
                .inputFluids(inputs.fluorite(), 432)
                .outputFluids(MoltenCalciumSalts.getFluid(1000))
                .EUt(30)
                .duration(160)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "enriched_xenoxene")
                .inputItems(TagPrefix.dust, inputs.taranium())
                .inputFluids(PurifiedXenoxene, 10000)
                .inputFluids(RadoxGas, 100)
                .outputFluids(EnrichedXenoxene.getFluid(10000))
                .EUt(491520)
                .duration(600)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "actinium_trinium_hydroxides_dust")
                .inputItems(TagPrefix.dust, ActiniumTriniumHydroxides, 58)
                .inputItems(TagPrefix.dust, GTMaterials.Radium, 6)
                .inputItems(inputs.protonatedFullereneSievingMatrix())
                .inputFluids(GTMaterials.Water, 2000)
                .outputItems(inputs.saturatedFullereneSievingMatrix())
                .outputFluids(ActiniumRadiumHydroxideSolution.getFluid(2000))
                .EUt(245760)
                .duration(210)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "tungsten_boron_mixture_dust")
                .inputItems(TagPrefix.dust, GTMaterials.Tungsten)
                .inputItems(TagPrefix.dust, GTMaterials.Boron, 4)
                .circuitMeta(2)
                .outputItems(TagPrefix.dust, inputs.tungstenBoronMixture())
                .EUt(480)
                .duration(100)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "bacterial_growth_medium")
                .inputFluids(GTMaterials.DistilledWater, 1000)
                .inputFluids(inputs.bloodCells(), 1000)
                .outputFluids(inputs.bacterialGrowthMedium().getFluid(1000))
                .EUt(120)
                .duration(100)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "animal_cells")
                .inputItems(TagPrefix.dust, GTMaterials.Meat, 2)
                .inputFluids(GTMaterials.DistilledWater, 1000)
                .outputFluids(inputs.animalCells().getFluid(1000))
                .EUt(480)
                .duration(100)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "trinium_compound_front")
                .inputFluids(ActiniumRadiumHydroxideSolution, 1000)
                .inputFluids(ResidualTriniiteSolution, 2000)
                .outputFluids(inputs.triniumCompoundFront().getFluid(3000))
                .EUt(1920)
                .duration(800)
                .save(book.output());
    }
}
