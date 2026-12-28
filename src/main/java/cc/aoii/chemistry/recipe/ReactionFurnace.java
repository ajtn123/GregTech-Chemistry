// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.item.ChemicalForms;
import cc.aoii.chemistry.reaction.ReactionCatalog.Group;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.item.Item;

import static cc.aoii.chemistry.material.Atmospheres.*;
import static cc.aoii.chemistry.material.Catalysts.*;
import static cc.aoii.chemistry.material.IndustrialGases.*;
import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.RareEarths.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static cc.aoii.chemistry.material.WaterTreatment.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class ReactionFurnace {
    private ReactionFurnace() {}

    public static void register(RecipeBook book) {
        ReactionRecipes.industrial(book, Group.ROASTING);
        var REACTION_FURNACE_RECIPES = book.machine(ChemicalProcess.REACTION_FURNACE);
        if (REACTION_FURNACE_RECIPES != null) {
            book.recipe(REACTION_FURNACE_RECIPES, "actinium_hydride_dust")
                    .inputItems(TagPrefix.dust, ActiniumOxalate, 13)
                    .inputItems(TagPrefix.dust, SodiumHydride, 6)
                    .inputItems(TagPrefix.dust, GTMaterials.Sodium)
                    .inputFluids(CarbonTetrachloride, 3000)
                    .outputItems(TagPrefix.dust, ActiniumHydride, 4)
                    .outputItems(TagPrefix.dust, GTMaterials.Salt, 8)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(5000))
                    .EUt(122880)
                    .duration(400)
                    .blastFurnaceTemp(10700)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "strontium_europium_aluminate_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Aluminium, 2)
                    .inputItems(TagPrefix.dust, GTMaterials.Europium)
                    .inputItems(TagPrefix.dust, GTMaterials.Strontium)
                    .inputFluids(GTMaterials.Oxygen, 4000)
                    .outputItems(TagPrefix.dust, StrontiumEuropiumAluminate, 8)
                    .EUt(120)
                    .duration(340)
                    .blastFurnaceTemp(1200)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "borocarbide_dust")
                    .inputItems(TagPrefix.dust, BoronFranciumCarbide, 15)
                    .inputItems(TagPrefix.dust, MixedAstatideSalts, 14)
                    .outputItems(TagPrefix.dust, Borocarbide, 29)
                    .EUt(120)
                    .duration(15000)
                    .blastFurnaceTemp(11300)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "thallium_thulium_doped_caesium_iodide_dust")
                    .inputItems(TagPrefix.dust, CaesiumIodide)
                    .inputItems(TagPrefix.dustSmall, GTMaterials.Thulium)
                    .inputItems(TagPrefix.dustSmall, GTMaterials.Thallium)
                    .outputItems(TagPrefix.dust, ThalliumThuliumDopedCaesiumIodide)
                    .EUt(120)
                    .duration(260)
                    .blastFurnaceTemp(2853)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "zylon_dust")
                    .inputItems(TagPrefix.dust, PreZylon)
                    .outputItems(TagPrefix.dust, Zylon)
                    .outputFluids(GTMaterials.Propane.getFluid(2000))
                    .EUt(120)
                    .duration(16000)
                    .blastFurnaceTemp(10000)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "molybdenum_flue")
                    .inputItems(TagPrefix.dust, MolybdenumConcentrate, 4)
                    .inputFluids(GTMaterials.Oxygen, 7250)
                    .outputItems(TagPrefix.dust, MolybdenumTrioxide, 4)
                    .outputFluids(MolybdenumFlue.getFluid(3000))
                    .EUt(120)
                    .duration(340)
                    .blastFurnaceTemp(2400)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "bismuth_germanate_dust")
                    .inputItems(TagPrefix.dust, GermaniumDioxide, 3)
                    .inputFluids(BismuthNitrateSolution, 4000)
                    .outputItems(TagPrefix.dust, BismuthGermanate, 33)
                    .outputFluids(GTMaterials.NitrogenDioxide.getFluid(12000))
                    .EUt(5000000)
                    .duration(80)
                    .blastFurnaceTemp(7600)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "bisethylenedithiotetraselenafulvalene_dust")
                    .inputItems(TagPrefix.dust, LithiumThiinediselenide, 28)
                    .inputItems(TagPrefix.dust, CyclopentadienylTitaniumTrichloride)
                    .inputFluids(GTMaterials.Tetrafluoroethylene, 1000)
                    .outputItems(TagPrefix.dust, LithiumFluoride, 8)
                    .outputItems(TagPrefix.dust, Bisethylenedithiotetraselenafulvalene, 26)
                    .EUt(120)
                    .duration(7680)
                    .blastFurnaceTemp(4600)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "bisethylenedithiotetraselenafulvalene_perrhenate_dust")
                    .inputItems(TagPrefix.dust, Bisethylenedithiotetraselenafulvalene, 26)
                    .inputFluids(AmmoniumPerrhenate, 1000)
                    .outputItems(TagPrefix.dust, BisethylenedithiotetraselenafulvalenePerrhenate, 31)
                    .outputFluids(GTMaterials.Ammonia.getFluid(1000))
                    .EUt(120)
                    .duration(9840)
                    .blastFurnaceTemp(5000)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "zeolite_sieving_pellets_dust")
                    .inputItems(TagPrefix.dust, SilicaAluminaGel)
                    .inputItems(TagPrefix.dust, GTMaterials.Zeolite)
                    .outputItems(TagPrefix.dust, ZeoliteSievingPellets)
                    .EUt(120)
                    .duration(400)
                    .blastFurnaceTemp(4500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "francium_caesium_cadmium_bromide_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Cadmium, 2)
                    .inputItems(TagPrefix.dust, GTMaterials.Francium)
                    .inputItems(TagPrefix.dust, GTMaterials.Caesium)
                    .inputFluids(GTMaterials.Bromine, 6000)
                    .outputItems(TagPrefix.dust, FranciumCaesiumCadmiumBromide, 10)
                    .EUt(120)
                    .duration(250)
                    .blastFurnaceTemp(2200)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "trifluoromethanesulfonic_acid")
                    .inputFluids(GTMaterials.Chloroform, 1000)
                    .inputFluids(GTMaterials.HydrofluoricAcid, 3000)
                    .inputFluids(ChlorosulfonicAcid, 1000)
                    .outputFluids(TrifluoromethanesulfonicAcid.getFluid(1000))
                    .outputFluids(GTMaterials.HydrochloricAcid.getFluid(4000))
                    .EUt(1920)
                    .blastFurnaceTemp(800)
                    .duration(1200)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "ultra_low_viscosity_ionic_carrier")
                    .inputFluids(GTMaterials.Silver.getFluid(FluidStorageKeys.PLASMA, 4000))
                    .inputFluids(FullereneDopedNanotubes, 3000)
                    .inputFluids(SupercriticalCarbonDioxide, 4000)
                    .outputFluids(UltraLowViscosityIonicCarrier.getFluid(10000))
                    .EUt(140000)
                    .blastFurnaceTemp(7900)
                    .duration(1200)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "hyplatinum_sdb_resin_catalystdrogen")
                    .inputItems(ChemicalForms.CATALYST, PlatinumSDBResin)
                    .inputFluids(HydrogenDeuterium, 1000)
                    .outputFluids(com.gregtechceu.gtceu.common.data.GTMaterials.Hydrogen.getFluid(1000))
                    .outputFluids(GTMaterials.Deuterium.getFluid(1000))
                    .duration(160).EUt(VA[EV])
                    .blastFurnaceTemp(2100)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "boron_oxygen_framework_dust")
                    .inputItems(TagPrefix.dust, PreformedBoronOxygenFramework)
                    .outputItems(TagPrefix.dust, BoronOxygenFramework)
                    .EUt(1566L)
                    .duration(3272)
                    .blastFurnaceTemp(8192)
                    .save(book.output());
        }
    }

    public interface Inputs {
        Item aerographene();
        Item blazeCasing();
        MaterialRegistryEntry cubicZirconia();
        Item dustBlizz();
        Item dustCryotheum();
        MaterialRegistryEntry enderium();
        MaterialRegistryEntry lithiumOxideCeramics();
        MaterialRegistryEntry siliconNitrideCeramic();
        MaterialRegistryEntry tellurateCeramics();
        MaterialRegistryEntry thuliumHexaborideCeramics();
        MaterialRegistryEntry titanium50();
        MaterialRegistryEntry titanium50Tetrachloride();
        MaterialRegistryEntry titaniumNitrideCeramic();
        MaterialRegistryEntry triniumCompound();
        MaterialRegistryEntry tungstenBoronMixture();
        MaterialRegistryEntry tungstenTetraborideCeramics();
        MaterialRegistryEntry zircon();
        MaterialRegistryEntry zirconiaCeramic();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        var REACTION_FURNACE_RECIPES = book.machine(ChemicalProcess.REACTION_FURNACE);
        if (REACTION_FURNACE_RECIPES != null) {
            book.recipe(REACTION_FURNACE_RECIPES, "cubic_zirconia_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Zirconium)
                    .inputFluids(GTMaterials.Oxygen, 2000)
                    .outputItems(TagPrefix.dust, inputs.cubicZirconia(), 3)
                    .EUt(480)
                    .duration(360)
                    .blastFurnaceTemp(2600)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "dust_cryotheum")
                    .inputItems(inputs.dustBlizz())
                    .inputItems(TagPrefix.dust, inputs.enderium())
                    .outputItems(inputs.dustCryotheum(), 2)
                    .EUt(7864320)
                    .duration(160)
                    .blastFurnaceTemp(8300)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "blaze_casing")
                    .inputItems(GCYMBlocks.CASING_HIGH_TEMPERATURE_SMELTING.asItem())
                    .inputItems(TagPrefix.foil, GTMaterials.Tin, 32)
                    .inputFluids(GTMaterials.Blaze, 1440)
                    .inputFluids(GTMaterials.GalliumArsenide, 576)
                    .inputFluids(GTMaterials.VanadiumGallium, 288)
                    .outputItems(inputs.blazeCasing())
                    .EUt(1920)
                    .duration(900)
                    .blastFurnaceTemp(4500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "aerographene")
                    .inputItems(TagPrefix.dust, DryGrapheneGel)
                    .inputFluids(SupercriticalCarbonDioxide, 1000)
                    .outputItems(inputs.aerographene())
                    .EUt(120)
                    .duration(400)
                    .blastFurnaceTemp(5000)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "trinium_compound_dust")
                    .inputItems(TagPrefix.dust, CrystallineNitricAcid, 40)
                    .inputItems(TagPrefix.dust, inputs.triniumCompound(), 16)
                    .inputItems(TagPrefix.dust, SodiumPerchlorate, 6)
                    .inputFluids(GTMaterials.SulfurDioxide, 8000)
                    .outputItems(TagPrefix.dust, GTMaterials.Astatine, 8)
                    .outputItems(TagPrefix.dust, SeleniumOxide, 24)
                    .outputFluids(NitratedTriniiteCompoundSolution.getFluid(4000))
                    .EUt(122880)
                    .duration(265)
                    .blastFurnaceTemp(9400)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "hot_titanium_50_ingot")
                    .inputItems(TagPrefix.dust, GTMaterials.Magnesium, 2)
                    .inputFluids(inputs.titanium50Tetrachloride(), 1000)
                    .outputItems(TagPrefix.ingotHot, inputs.titanium50())
                    .outputItems(TagPrefix.dust, GTMaterials.MagnesiumChloride, 6)
                    .EUt(480)
                    .duration(600)
                    .blastFurnaceTemp(2142)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "tungsten_tetraboride_ceramics_dust")
                    .inputItems(TagPrefix.dust, inputs.tungstenBoronMixture())
                    .outputItems(TagPrefix.dust, inputs.tungstenTetraborideCeramics())
                    .EUt(480)
                    .duration(100)
                    .blastFurnaceTemp(3475)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "tellurate_ceramics_dust")
                    .circuitMeta(3)
                    .inputItems(TagPrefix.dust, GTMaterials.Tellurium)
                    .inputFluids(GTMaterials.Oxygen, 3000)
                    .outputItems(TagPrefix.dust, inputs.tellurateCeramics())
                    .EUt(480)
                    .duration(5)
                    .blastFurnaceTemp(8600)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "thulium_hexaboride_ceramics_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Thulium)
                    .inputItems(TagPrefix.dust, GTMaterials.Boron, 6)
                    .inputFluids(GTMaterials.Argon, 1000)
                    .outputItems(TagPrefix.dust, inputs.thuliumHexaborideCeramics())
                    .EUt(960)
                    .duration(5)
                    .blastFurnaceTemp(2775)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "silicon_nitride_ceramic_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Silicon, 3)
                    .circuitMeta(5)
                    .inputFluids(GTMaterials.Nitrogen, 4000)
                    .outputItems(TagPrefix.dust, inputs.siliconNitrideCeramic())
                    .EUt(240)
                    .duration(5)
                    .blastFurnaceTemp(4500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "lithium_oxide_ceramics_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Lithium, 2)
                    .circuitMeta(5)
                    .inputFluids(GTMaterials.Oxygen, 1000)
                    .outputItems(TagPrefix.dust, inputs.lithiumOxideCeramics(), 2)
                    .EUt(240)
                    .duration(5)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "titanium_nitride_ceramic_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Titanium, 2)
                    .inputFluids(GTMaterials.Nitrogen, 1000)
                    .outputItems(TagPrefix.dust, inputs.titaniumNitrideCeramic(), 2)
                    .EUt(480)
                    .duration(5)
                    .blastFurnaceTemp(3400)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "zirconia_ceramic_dust")
                    .inputItems(TagPrefix.dust, inputs.zircon(), 6)
                    .outputItems(TagPrefix.dust, inputs.zirconiaCeramic())
                    .outputItems(TagPrefix.dust, GTMaterials.SiliconDioxide, 3)
                    .EUt(960)
                    .duration(5)
                    .blastFurnaceTemp(6500)
                    .save(book.output());
        }
    }
}
