// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.item.ChemicalForms;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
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
        reactions(book);
        var REACTION_FURNACE_RECIPES = book.machine(ChemicalProcess.REACTION_FURNACE);
        if (REACTION_FURNACE_RECIPES != null) {
            book.recipe(REACTION_FURNACE_RECIPES, "tetrahedrite_metallurgy")
                    .duration(120).EUt(VA[MV]).blastFurnaceTemp(1200)
                    .inputItems(dust, Tetrahedrite)
                    .inputFluids(Oxygen, 3000)
                    .outputItems(dust, CupricOxide)
                    .outputItems(dustTiny, AntimonyTrioxide, 3)
                    .outputFluids(SulfurDioxide.getFluid(2000))
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "cobaltite_metallurgy")
                    .duration(120).EUt(VA[MV]).blastFurnaceTemp(1200)
                    .inputItems(dust, Cobaltite)
                    .inputFluids(Oxygen, 3000)
                    .outputItems(dust, CobaltOxide)
                    .outputItems(dust, ArsenicTrioxide)
                    .outputFluids(SulfurDioxide.getFluid(1000))
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "galena_metallurgy")
                    .duration(120).EUt(VA[MV]).blastFurnaceTemp(1200)
                    .inputItems(dust, Galena)
                    .inputFluids(Oxygen, 3000)
                    .outputItems(dust, Massicot)
                    .outputItems(nugget, Silver, 6)
                    .outputFluids(SulfurDioxide.getFluid(1000))
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "chalcopyrite_metallurgy")
                    .duration(120).EUt(VA[MV]).blastFurnaceTemp(1200)
                    .inputItems(dust, Chalcopyrite)
                    .inputItems(dust, SiliconDioxide)
                    .inputFluids(Oxygen, 3000)
                    .outputItems(dust, CupricOxide)
                    .outputItems(dust, Ferrosilite)
                    .outputFluids(SulfurDioxide.getFluid(2000))
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "blast_silicon_dioxide")
                    .duration(240).EUt(VA[MV]).blastFurnaceTemp(2273)
                    .inputItems(dust, SiliconDioxide, 3)
                    .inputItems(dust, Carbon, 2)
                    .outputItems(ingotHot, Silicon)
                    .chancedOutput(dust, Ash, 1111)
                    .outputFluids(CarbonMonoxide.getFluid(2000))
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "aluminium_from_ruby_dust")
                    .duration(400).EUt(100).inputItems(dust, Ruby)
                    .outputItems(nugget, Aluminium, 3).chancedOutput(dust, Ash, 1111).blastFurnaceTemp(1200)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "aluminium_from_ruby_gem")
                    .duration(320).EUt(100).inputItems(gem, Ruby)
                    .outputItems(nugget, Aluminium, 3).chancedOutput(dust, Ash, 1111).blastFurnaceTemp(1200)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "aluminium_from_green_sapphire_dust")
                    .duration(400).EUt(100)
                    .inputItems(dust, GreenSapphire).outputItems(nugget, Aluminium, 3).chancedOutput(dust, Ash, 1111)
                    .blastFurnaceTemp(1200).save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "aluminium_from_green_sapphire_gem")
                    .duration(320).EUt(100)
                    .inputItems(gem, GreenSapphire).outputItems(nugget, Aluminium, 3).chancedOutput(dust, Ash, 1111)
                    .blastFurnaceTemp(1200).save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "aluminium_from_sapphire_dust")
                    .duration(400).EUt(100).inputItems(dust, Sapphire)
                    .outputItems(nugget, Aluminium, 3).blastFurnaceTemp(1200).save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "aluminium_from_sapphire_gem")
                    .duration(320).EUt(100).inputItems(gem, Sapphire)
                    .outputItems(nugget, Aluminium, 3).blastFurnaceTemp(1200).save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "sodium_aluminate")
                    .inputItems(TagPrefix.dust, GTMaterials.Bauxite, 5)
                    .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide, 6)
                    .outputItems(TagPrefix.dust, SodiumAluminate, 8)
                    .EUt(120)
                    .duration(120)
                    .blastFurnaceTemp(700)
                    .save(book.output());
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
            book.recipe(REACTION_FURNACE_RECIPES, "europium_dust")
                    .inputItems(TagPrefix.dust, EuropiumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Europium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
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
            book.recipe(REACTION_FURNACE_RECIPES, "hafnium_dust")
                    .inputItems(TagPrefix.dust, HafniumChloride, 5)
                    .inputItems(TagPrefix.dust, GTMaterials.Magnesium, 2)
                    .outputItems(TagPrefix.dust, GTMaterials.Hafnium)
                    .outputItems(TagPrefix.dust, GTMaterials.MagnesiumChloride, 6)
                    .EUt(120)
                    .duration(300)
                    .blastFurnaceTemp(3400)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "boron_carbide_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .inputItems(TagPrefix.dust, GTMaterials.Boron, 4)
                    .outputItems(TagPrefix.dust, BoronCarbide, 7)
                    .EUt(120)
                    .duration(550)
                    .blastFurnaceTemp(4000)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "rhenium_chloride_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Rhenium)
                    .inputFluids(GTMaterials.Chlorine, 5000)
                    .outputItems(TagPrefix.dust, RheniumChloride, 6)
                    .EUt(120)
                    .duration(930)
                    .blastFurnaceTemp(12500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "yttrium_dust")
                    .inputItems(TagPrefix.dust, YttriumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Yttrium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "gadolinium_dust")
                    .inputItems(TagPrefix.dust, GadoliniumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Gadolinium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "hassium_chloride_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Hassium)
                    .inputFluids(GTMaterials.Chlorine, 4000)
                    .outputItems(TagPrefix.dust, HassiumChloride, 5)
                    .EUt(120)
                    .duration(930)
                    .blastFurnaceTemp(12000)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "borocarbide_dust")
                    .inputItems(TagPrefix.dust, BoronFranciumCarbide, 15)
                    .inputItems(TagPrefix.dust, MixedAstatideSalts, 14)
                    .outputItems(TagPrefix.dust, Borocarbide, 29)
                    .EUt(120)
                    .duration(15000)
                    .blastFurnaceTemp(11300)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "cadmium_sulfide_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Cadmium)
                    .inputItems(TagPrefix.dust, GTMaterials.Sulfur)
                    .outputItems(TagPrefix.dust, CadmiumSulfide, 2)
                    .EUt(30)
                    .duration(400)
                    .blastFurnaceTemp(1200)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "lanthanum_dust")
                    .inputItems(TagPrefix.dust, LanthanumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Lanthanum, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "sodium_thiosulfate_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide, 18)
                    .inputItems(TagPrefix.dust, GTMaterials.Sulfur, 4)
                    .outputItems(TagPrefix.dust, SodiumThiosulfate, 7)
                    .outputItems(TagPrefix.dust, GTMaterials.SodiumSulfide, 6)
                    .outputFluids(GTMaterials.Steam.getFluid(3000))
                    .EUt(120)
                    .duration(210)
                    .blastFurnaceTemp(4500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "iridium_dioxide_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.IridiumMetalResidue, 6)
                    .inputItems(TagPrefix.dust, SodiumChlorate, 5)
                    .inputFluids(GTMaterials.Hydrogen, 1000)
                    .outputItems(TagPrefix.dust, IridiumDioxide, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Salt, 2)
                    .chancedOutput(TagPrefix.dust, GTMaterials.PlatinumSludgeResidue, 8000)
                    .outputFluids(GTMaterials.DilutedHydrochloricAcid.getFluid(1000))
                    .EUt(120)
                    .duration(200)
                    .blastFurnaceTemp(790)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "dysprosium_dust")
                    .inputItems(TagPrefix.dust, DysprosiumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Dysprosium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "erbium_dust")
                    .inputItems(TagPrefix.dust, ErbiumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Erbium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "silver_iodide_dust")
                    .inputItems(TagPrefix.dust, SilverIodide, 4)
                    .inputFluids(GTMaterials.Oxygen, 1000)
                    .outputItems(TagPrefix.dust, SilverOxide, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Iodine, 2)
                    .EUt(125)
                    .duration(210)
                    .blastFurnaceTemp(1100)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "germanium_dust")
                    .inputItems(TagPrefix.dust, GermaniumDioxide, 3)
                    .inputFluids(GTMaterials.Hydrogen, 4000)
                    .outputItems(TagPrefix.dust, GTMaterials.Germanium)
                    .EUt(120)
                    .duration(200)
                    .blastFurnaceTemp(680)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "calcium_carbide_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .inputItems(TagPrefix.dust, GTMaterials.Quicklime, 2)
                    .outputItems(TagPrefix.dust, CalciumCarbide, 3)
                    .outputFluids(GTMaterials.CarbonMonoxide.getFluid(1000))
                    .EUt(120)
                    .duration(100)
                    .blastFurnaceTemp(800)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "phosphorus_pentasulfide_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Sulfur, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Phosphorus, 4)
                    .outputItems(TagPrefix.dust, PhosphorusPentasulfide, 14)
                    .EUt(480)
                    .duration(190)
                    .blastFurnaceTemp(900)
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
            book.recipe(REACTION_FURNACE_RECIPES, "ytterbium_dust")
                    .inputItems(TagPrefix.dust, YtterbiumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Ytterbium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "zylon_dust")
                    .inputItems(TagPrefix.dust, PreZylon)
                    .outputItems(TagPrefix.dust, Zylon)
                    .outputFluids(GTMaterials.Propane.getFluid(2000))
                    .EUt(120)
                    .duration(16000)
                    .blastFurnaceTemp(10000)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "promethium_dust")
                    .inputItems(TagPrefix.dust, PromethiumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Promethium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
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
            book.recipe(REACTION_FURNACE_RECIPES, "lutetium_dust")
                    .inputItems(TagPrefix.dust, LutetiumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Lutetium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "cadmium_tungstate_dust")
                    .inputItems(TagPrefix.dust, TungstenTrioxide, 4)
                    .inputItems(TagPrefix.dust, CadmiumSulfide, 2)
                    .inputFluids(GTMaterials.Oxygen, 3000)
                    .outputItems(TagPrefix.dust, CadmiumTungstate, 6)
                    .outputFluids(GTMaterials.SulfurDioxide.getFluid(1000))
                    .EUt(120)
                    .duration(320)
                    .blastFurnaceTemp(2800)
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
            book.recipe(REACTION_FURNACE_RECIPES, "scandium_dust")
                    .inputItems(TagPrefix.dust, ScandiumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Scandium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "terbium_dust")
                    .inputItems(TagPrefix.dust, TerbiumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Terbium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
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
            book.recipe(REACTION_FURNACE_RECIPES, "holmium_dust")
                    .inputItems(TagPrefix.dust, HolmiumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Holmium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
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
            book.recipe(REACTION_FURNACE_RECIPES, "cerium_dust")
                    .inputItems(TagPrefix.dust, CeriumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Cerium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "thulium_dust")
                    .inputItems(TagPrefix.dust, ThuliumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Thulium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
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
            book.recipe(REACTION_FURNACE_RECIPES, "samarium_dust")
                    .inputItems(TagPrefix.dust, SamariumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Samarium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "tellurium_oxide_dust")
                    .circuitMeta(2)
                    .inputItems(TagPrefix.dust, GTMaterials.Tellurium)
                    .inputFluids(GTMaterials.Oxygen, 2000)
                    .outputItems(TagPrefix.dust, TelluriumOxide, 3)
                    .EUt(128)
                    .duration(100)
                    .blastFurnaceTemp(1760)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "neodymium_dust")
                    .inputItems(TagPrefix.dust, NeodymiumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Neodymium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "praseodymium_dust")
                    .inputItems(TagPrefix.dust, PraseodymiumOxide, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Praseodymium, 4)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(3000))
                    .EUt(480)
                    .duration(200)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "alumina_ceramic_dust")
                    .circuitMeta(2)
                    .inputItems(TagPrefix.dust, AluminiumHydroxide, 14)
                    .outputItems(TagPrefix.dust, Alumina, 5)
                    .outputFluids(Steam.getFluid(10000))
                    .EUt(120)
                    .duration(100)
                    .blastFurnaceTemp(2600)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "carbon_dioxide")
                    .inputItems(TagPrefix.dust, GTMaterials.Magnesite, 5)
                    .outputItems(TagPrefix.dust, GTMaterials.Magnesia, 2)
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(1000))
                    .EUt(30)
                    .duration(240)
                    .blastFurnaceTemp(1255)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "poly_aluminium_chloride")
                    .circuitMeta(1)
                    .inputItems(TagPrefix.dust, AluminiumChloride, 4)
                    .inputItems(TagPrefix.dust, AluminiumHydroxide, 7)
                    .outputFluids(PolyAluminiumChloride.getFluid(1000))
                    .EUt(480)
                    .duration(360)
                    .blastFurnaceTemp(2145)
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

    private static void reactions(RecipeBook book) {
        var furnace = book.machine(ChemicalProcess.REACTION_FURNACE);
        if (furnace == null) return;
        roast(book, furnace, Stibnite, AntimonyTrioxide, 1500);
        roast(book, furnace, Sphalerite, Zincite, 1000);
        roast(book, furnace, Pyrite, Hematite, 2000);
        roast(book, furnace, Pentlandite, Garnierite, 1000);
        book.recipe(furnace, "chromic_acid_from_potassium_dichromate")
                .inputItems(dust, PotassiumDichromate, 22).inputItems(dust, ChromiumTrioxide, 8)
                .inputFluids(SulfuricAcid, 22000)
                .outputItems(dust, PotassiumSulfate, 28).outputFluids(ChromicAcid.getFluid(3000))
                .blastFurnaceTemp(800).duration(120).EUt(480).save(book.output());
    }

    private static void roast(RecipeBook book, GTRecipeTypeEntry furnace, MaterialRegistryEntry sulfide,
                              MaterialRegistryEntry oxide, int gas) {
        book.recipe(furnace, sulfide.getName() + "_metallurgy")
                .inputItems(dust, sulfide).inputFluids(Oxygen, 3000)
                .outputItems(dust, oxide).chancedOutput(dust, Ash, 1111).outputFluids(SulfurDioxide.getFluid(gas))
                .blastFurnaceTemp(1200).duration(120).EUt(VA[MV]).save(book.output());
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
