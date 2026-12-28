// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.item.ChemicalForms;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.RareEarths.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class RareEarthProcessing {
    private RareEarthProcessing() {}

    public static void register(RecipeBook book) {
        base(book);
        extraction(book, null);
    }

    private static void base(RecipeBook book) {
        var DIGESTION_TREATMENT_RECIPES = book.machine(ChemicalProcess.DIGESTION_TREATMENT);
        if (DIGESTION_TREATMENT_RECIPES != null) {
            book.recipe(DIGESTION_TREATMENT_RECIPES, "monazite_rare_earth_turbid_liquid1")
                    .inputItems(dust, Monazite, 2)
                    .inputFluids(NitricAcid, 400)
                    .outputItems(dust, SiliconDioxide, 1)
                    .outputFluids(MonaziteRareEarthTurbidLiquid.getFluid(400))
                    .duration(200)
                    .EUt(1920)
                    .blastFurnaceTemp(1440)
                    .save(book.output());
            book.recipe(DIGESTION_TREATMENT_RECIPES, "concentrated_cerium_chloride_solution26")
                    .inputItems(dust, CeriumRichMixturePowder, 1)
                    .inputFluids(Chlorine, 10000)
                    .outputItems(dust, SiliconDioxide, 1)
                    .outputFluids(ConcentratedCeriumChlorideSolution.getFluid(1000))
                    .duration(40)
                    .EUt(122880)
                    .blastFurnaceTemp(3820)
                    .save(book.output());
            book.recipe(DIGESTION_TREATMENT_RECIPES, "samarium_rare_earth_turbid_liquid35")
                    .inputItems(dust, SamariumRefinedPowder, 16)
                    .inputFluids(NitricAcid, 200)
                    .outputItems(dust, ThoriumPhosphateRefinedPowder, 1)
                    .outputFluids(SamariumRrareEearthTurbidLiquid.getFluid(800))
                    .duration(200)
                    .EUt(1920)
                    .blastFurnaceTemp(2680)
                    .save(book.output());
            book.recipe(DIGESTION_TREATMENT_RECIPES, "monazite_rare_earth_turbid_liquid_output44")
                    .inputItems(dust, SamariumRefinedPowder, 1)
                    .inputFluids(Chlorine, 10000)
                    .outputItems(dust, SiliconDioxide, 1)
                    .outputFluids(SamariumChlorideConcentrateSolution.getFluid(1000))
                    .duration(40)
                    .EUt(122880)
                    .blastFurnaceTemp(3820)
                    .save(book.output());
            book.recipe(DIGESTION_TREATMENT_RECIPES, "fluoro_carbon_lanthanide_cerium_solution47")
                    .inputItems(dust, Bastnasite, 2)
                    .inputFluids(NitricAcid, 400)
                    .outputItems(dust, SiliconDioxide, 1)
                    .outputFluids(FluoroCarbonLanthanideCeriumSolution.getFluid(400))
                    .duration(200)
                    .EUt(1920)
                    .blastFurnaceTemp(1440)
                    .save(book.output());
        }
        var DISSOLUTION_TREATMENT_RECIPES = book.machine(ChemicalProcess.DISSOLUTION_TREATMENT);
        if (DISSOLUTION_TREATMENT_RECIPES != null) {
            book.recipe(DISSOLUTION_TREATMENT_RECIPES, "diluted_monazite_slurry2")
                    .inputItems(dust, Saltpeter, 90)
                    .inputFluids(MonaziteRareEarthTurbidLiquid, 90000)
                    .inputFluids(Water, 100000)
                    .outputItems(dust, ThoritePowder, 90)
                    .outputFluids(DilutedMonaziteSlurry.getFluid(100000))
                    .duration(1600)
                    .EUt(480)
                    .save(book.output());
            book.recipe(DISSOLUTION_TREATMENT_RECIPES, "samarium_rare_earth_turbid_liquid36")
                    .inputFluids(SamariumRrareEearthTurbidLiquid, 10000)
                    .inputFluids(NitricAcid, 10000)
                    .chancedOutput(dust, CeriumRichMixturePowder, 10, 6000)
                    .chancedOutput(dust, CeriumOxide, 10, 8000)
                    .outputFluids(SamariumRareEarthSlurry.getFluid(20000))
                    .duration(800)
                    .EUt(1920)
                    .save(book.output());
            book.recipe(DISSOLUTION_TREATMENT_RECIPES, "samarium_rare_earth_slurry37")
                    .inputFluids(SamariumRareEarthSlurry, 10000)
                    .inputFluids(Water, 10000)
                    .chancedOutput(dust, NeodymiumRareEarthConcentratePowder, 10, 9000)
                    .chancedOutput(dust, NeodymiumRareEarthConcentratePowder, 10, 6000)
                    .outputFluids(SamariumRareEarthDilutedSolution.getFluid(10000))
                    .duration(1200)
                    .EUt(1920)
                    .save(book.output());
            book.recipe(DISSOLUTION_TREATMENT_RECIPES, "diluted_fluoro_carbon_lanthanide_slurry51")
                    .inputItems(dust, Saltpeter, 10)
                    .inputFluids(ModulatedFluoroCarbonLanthanideSlurry, 10000)
                    .inputFluids(Water, 10000)
                    .outputItems(dust, Stone, 10)
                    .outputFluids(DilutedFluoroCarbonLanthanideSlurry.getFluid(20000))
                    .duration(800)
                    .EUt(1920)
                    .save(book.output());
        }
        book.recipe(SIFTER_RECIPES, "diluted_monazite_slurry3")
                .inputFluids(DilutedMonaziteSlurry, 1000)
                .chancedOutput(dust, AcidicMonazitePowder, 1, 9000)
                .chancedOutput(dust, SiliconDioxide, 1, 7500)
                .chancedOutput(dust, Rutile, 1, 2000)
                .chancedOutput(dust, RedZirconPowder, 1, 500)
                .chancedOutput(dust, Ilmenite, 1, 2000)
                .duration(400)
                .EUt(120)
                .save(book.output());
        book.recipe(SIFTER_RECIPES, "acidic_monazite_powder7")
                .inputItems(dust, AcidicMonazitePowder, 1)
                .chancedOutput(dust, ConcentratedMonaziteRareEarthHydroxidePowder, 1, 8000)
                .chancedOutput(dust, ThoriumPhosphateRefinedPowder, 1, 7000)
                .chancedOutput(dust, UraniumFilterResiduePowder, 1, 4000)
                .chancedOutput(dust, UraniumFilterResiduePowder, 1, 2000)
                .duration(300)
                .EUt(256)
                .save(book.output());
        book.recipe(THERMAL_CENTRIFUGE_RECIPES, "thorium_phosphate_refined_powder9")
                .inputItems(dust, ThoriumPhosphateRefinedPowder, 1)
                .outputItems(dust, Phosphate, 1)
                .chancedOutput(dust, Monazite, 1, 3000)
                .duration(200)
                .EUt(240)
                .save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "uranium_filter_residue_powder12")
                .inputItems(dust, UraniumFilterResiduePowder, 1)
                .inputFluids(HydrofluoricAcid, 100)
                .chancedOutput(dust, Uranium235, 1, 4000)
                .chancedOutput(dust, Uranium235, 1, 3000)
                .chancedOutput(dust, Uranium235, 1, 2000)
                .chancedOutput(dust, Uranium235, 1, 1000)
                .duration(180)
                .EUt(120)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "concentrated_nitride_monazite_rare_earth_solution16")
                .inputItems(dust, ConcentratedMonaziteRareEarthHydroxidePowder, 2)
                .inputItems(dust, CeriumRichMixturePowder, 3)
                .circuitMeta(2)
                .inputFluids(NitricAcid, 1000)
                .outputFluids(NitricLeachateFromMonazite.getFluid(2000))
                .duration(240)
                .EUt(120)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "concentrated_nitride_monazite_rare_earth_solution17")
                .inputItems(dust, ConcentratedMonaziteRareEarthHydroxidePowder, 2)
                .circuitMeta(1)
                .inputFluids(NitricAcid, 1000)
                .outputFluids(NitricLeachateFromMonazite.getFluid(1000))
                .duration(200)
                .EUt(120)
                .save(book.output());
        book.recipe(ELECTROLYZER_RECIPES, "cerium_rich_mixture_powder18")
                .inputItems(dust, Bastnasite, 6)
                .outputItems(dust, CeriumRichMixturePowder, 1)
                .outputItems(dust, Carbon, 1)
                .outputFluids(Oxygen.getFluid(3000))
                .outputFluids(Fluorine.getFluid(1000))
                .duration(120)
                .EUt(90)
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "cerium_chloride_powder19")
                .inputItems(dust, CeriumRichMixturePowder, 15)
                .inputFluids(HydrofluoricAcid, 750)
                .outputItems(dust, CeriumChloridePowder, 1)
                .outputItems(dust, Monazite, 1)
                .outputFluids(Water.getFluid(750))
                .duration(300)
                .EUt(480)
                .save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "cerium_oxalate_powder20")
                .inputItems(dust, CeriumChloridePowder, 15)
                .inputFluids(OxalicAcid, 3000)
                .outputItems(dust, CeriumOxalatePowder, 1)
                .outputFluids(HydrochloricAcid.getFluid(6000))
                .duration(300)
                .EUt(480)
                .save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "oxalic_acid21")
                .notConsumable(dust, VanadiumPentoxidePowder, 1)
                .inputFluids(Oxygen, 40000)
                .inputFluids(Ethanol, 9000)
                .outputFluids(OxalicAcid.getFluid(9000))
                .outputFluids(Water.getFluid(20000))
                .duration(400)
                .EUt(240)
                .save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "oxalic_acid22")
                .notConsumable(dust, VanadiumPentoxidePowder, 1)
                .inputFluids(Oxygen, 27000)
                .inputFluids(Methanol, 9000)
                .inputFluids(CarbonMonoxide, 9000)
                .outputFluids(OxalicAcid.getFluid(9000))
                .outputFluids(Water.getFluid(20000))
                .duration(400)
                .EUt(240)
                .save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "oxalic_acid23")
                .notConsumable(dust, VanadiumPentoxidePowder, 1)
                .inputItems(dust, Sugar, 24)
                .inputFluids(NitricAcid, 6000)
                .outputFluids(OxalicAcid.getFluid(3000))
                .outputFluids(NitricOxide.getFluid(6000))
                .duration(300)
                .EUt(120)
                .save(book.output());
        book.recipe(SIFTER_RECIPES, "concentrated_nitric_leachate_from_monazite27")
                .inputFluids(NitricLeachateFromMonazite, 1000)
                .chancedOutput(dust, MonaziteRareEarthPrecipitatePowder, 1, 9000)
                .chancedOutput(dust, CeriumOxide, 1, 1000)
                .chancedOutput(dust, EuropiumOxide, 1, 500)
                .duration(200)
                .EUt(240)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "saturated_monazite_rare_earth_powder30")
                .inputItems(dust, MonaziteRareEarthPrecipitatePowder, 1)
                .inputItems(dust, SamariumRefinedPowder, 2)
                .inputFluids(Acetone, 1000)
                .outputItems(dust, SaturatedMonaziteRareEarthPowder, 3)
                .duration(200)
                .EUt(240)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "saturated_monazite_rare_earth_powder32")
                .inputItems(dust, MonaziteRareEarthPrecipitatePowder, 1)
                .inputItems(dust, Salt, 1)
                .inputFluids(Acetone, 1000)
                .outputItems(dust, SaturatedMonaziteRareEarthPowder, 2)
                .duration(200)
                .EUt(240)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "samarium_precipitate_powder33")
                .inputItems(dust, SaturatedMonaziteRareEarthPowder, 4)
                .outputItems(dust, RareEarth, 5)
                .outputItems(dust, SamariumPrecipitatePowder, 3)
                .outputFluids(Chloromethane.getFluid(400))
                .duration(160)
                .EUt(1920)
                .save(book.output());
        book.recipe(SIFTER_RECIPES, "samarium_precipitate_powder34")
                .inputItems(dust, SamariumPrecipitatePowder, 3)
                .outputItems(dust, Samarium, 2)
                .chancedOutput(dust, Gadolinium, 1, 2000)
                .duration(160)
                .EUt(1920)
                .save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "lanthanum_chloride38")
                .inputItems(dust, NeodymiumRareEarthConcentratePowder, 1)
                .inputFluids(HydrochloricAcid, 2000)
                .outputItems(dust, LanthanumChloride, 1)
                .outputItems(dust, NeodymiumOxide, 1)
                .duration(450)
                .EUt(120)
                .save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "samarium_oxalate_with_impurities39")
                .inputFluids(SamariumRareEarthDilutedSolution, 2000)
                .inputFluids(OxalicAcid, 3000)
                .outputItems(dust, SamariumOxalateWithImpurities, 5)
                .chancedOutput(dust, PhosphorusFreeSamariumConcentratePowder, 3, 1000)
                .outputFluids(SamariumRrareEearthTurbidLiquid.getFluid(50))
                .duration(280)
                .EUt(480)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "samarium40")
                .inputItems(dust, PhosphorusFreeSamariumConcentratePowder, 1)
                .chancedOutput(dust, Samarium, 1, 9000)
                .chancedOutput(dust, ThoritePowder, 2, 8000)
                .duration(100)
                .EUt(1920)
                .save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "samarium_chloride_concentrate_solution41")
                .inputItems(dust, SamariumOxalateWithImpurities, 5)
                .inputFluids(HydrochloricAcid, 6000)
                .outputItems(dust, SamariumChlorideWithImpurities, 8)
                .outputFluids(CarbonMonoxide.getFluid(6000))
                .duration(100)
                .EUt(960)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "samarium_chloride_sodium_chloride_mixture_powder42")
                .inputItems(dust, Salt, 1)
                .inputItems(dust, SamariumChlorideWithImpurities, 2)
                .outputItems(dust, SamariumChlorideSodiumChlorideMixturePowder, 3)
                .duration(80)
                .EUt(30)
                .save(book.output());
        book.recipe(ELECTROLYZER_RECIPES, "samarium43")
                .inputItems(dust, SamariumChlorideSodiumChlorideMixturePowder, 6)
                .outputItems(dust, Samarium, 1)
                .outputItems(dust, Sodium, 1)
                .outputFluids(Chlorine.getFluid(4000))
                .duration(20)
                .EUt(7680)
                .save(book.output());
        book.recipe(DISTILLERY_RECIPES, "lanthanum_chloride_with_impurities45")
                .inputItems(dust, Lanthanum, 9)
                .inputFluids(SamariumChlorideWithImpurities, 5184)
                .outputItems(dust, LanthanumChlorideWithImpurities, 36)
                .outputFluids(Samarium.getFluid(2304))
                .duration(100)
                .EUt(122880)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "lanthanum_chloride_with_impurities46")
                .inputItems(dust, LanthanumChlorideWithImpurities, 36)
                .outputItems(dust, LanthanumChloride, 36)
                .duration(100)
                .EUt(1920)
                .save(book.output());
        book.recipe(CRACKING_RECIPES, "steam_cracked_fluoro_carbon_lanthanide_slurry48")
                .inputFluids(FluoroCarbonLanthanideCeriumSolution, 1000)
                .inputFluids(Steam, 1000)
                .outputFluids(SteamCrackedFluoroCarbonLanthanideSlurry.getFluid(2000))
                .duration(300)
                .EUt(480)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "fluoro_carbon_lanthanide_cerium_solution49")
                .inputFluids(SteamCrackedFluoroCarbonLanthanideSlurry, 1000)
                .inputFluids(NitricAcid, 400)
                .outputFluids(ModulatedFluoroCarbonLanthanideSlurry.getFluid(1320))
                .duration(200)
                .EUt(120)
                .save(book.output());
        book.recipe(SIFTER_RECIPES, "filtered_fluoro_carbon_lanthanide_slurry52")
                .inputFluids(DilutedFluoroCarbonLanthanideSlurry, 1000)
                .chancedOutput(dust, SiliconDioxide, 1, 9000)
                .chancedOutput(dust, Rutile, 1, 7500)
                .chancedOutput(dust, FluoroCarbonLanthanideCeriumOxidePowder, 1, 5000)
                .chancedOutput(dust, RedZirconPowder, 1, 1000)
                .chancedOutput(dust, Ilmenite, 1, 500)
                .duration(200)
                .EUt(240)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "samarium_rare_earth_concentrate_powder61")
                .inputFluids(FluoroCarbonLanthanideCeriumRareEarthSuspension, 1000)
                .chancedOutput(dust, NeodymiumRareEarthConcentratePowder, 1, 8000)
                .chancedOutput(dust, SamariumRareEarthConcentratePowder, 1, 5000)
                .outputFluids(Acetone.getFluid(450))
                .duration(450)
                .EUt(120)
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "fluorinated_samarium_concentrate_powder62")
                .inputItems(dust, SamariumRareEarthConcentratePowder, 1)
                .inputFluids(HydrofluoricAcid, 2000)
                .outputItems(dust, RareEarth, 4)
                .outputItems(dust, FluorinatedSamariumConcentratePowder, 1)
                .duration(300)
                .EUt(480)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "nitrided_samarium_terbium_mixture_powder64")
                .inputItems(dust, SamariumTerbiumMixturePowder, 1)
                .inputItems(dust, AmmoniumChloride, 9)
                .outputItems(dust, NitridedSamariumTerbiumMixturePowder, 1)
                .duration(300)
                .EUt(480)
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "terbium_nitrate_powder65")
                .inputItems(dust, NitridedSamariumTerbiumMixturePowder, 4)
                .inputItems(dust, Copper, 1)
                .outputItems(dust, TerbiumNitratePowder, 2)
                .outputItems(dust, SamariumPrecipitatePowder, 2)
                .duration(320)
                .EUt(1920)
                .save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "make_p507_1")
                .inputItems(ChemicalForms.CATALYST, Copper)
                .inputFluids(SeedOil, 3000)
                .inputFluids(Hydrogen, 8000)
                .outputFluids(EthylHexanol.getFluid(1000))
                .duration(400)
                .EUt(480)
                .save(book.output());
        var REACTION_FURNACE_RECIPES = book.machine(ChemicalProcess.REACTION_FURNACE);
        if (REACTION_FURNACE_RECIPES != null) {
            book.recipe(REACTION_FURNACE_RECIPES, "vanadium_pentoxide_powder24")
                    .inputItems(dust, Vanadium, 2)
                    .inputFluids(Oxygen, 5000)
                    .outputItems(dust, VanadiumPentoxidePowder, 7)
                    .duration(200)
                    .EUt(120)
                    .blastFurnaceTemp(2500)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "cerium_oxalate_powder25")
                    .inputItems(dust, CeriumOxalatePowder, 5)
                    .inputItems(dust, Carbon, 3)
                    .outputItems(dust, CeriumOxide, 5)
                    .outputFluids(CarbonMonoxide.getFluid(9000))
                    .duration(200)
                    .EUt(480)
                    .blastFurnaceTemp(800)
                    .save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "calcined_rare_earth_oxide_powder55")
                    .inputItems(dust, FluoroCarbonLanthanideCeriumOxidePowder, 1)
                    .inputFluids(HydrochloricAcid, 500)
                    .inputFluids(Acetone, 1000)
                    .outputFluids(FluoroCarbonLanthanideCeriumRareEarthSuspension.getFluid(1000))
                    .duration(240)
                    .EUt(120)
                    .blastFurnaceTemp(1200)
                    .save(book.output());
        }
        var RARE_EARTH_CENTRIFUGAL_RECIPES = book.machine(ChemicalProcess.RARE_EARTH_CENTRIFUGAL);
        if (RARE_EARTH_CENTRIFUGAL_RECIPES != null) {
            book.recipe(RARE_EARTH_CENTRIFUGAL_RECIPES, "concentrated_cerium_chloride_solution66")
                    .inputFluids(ConcentratedCeriumChlorideSolution, 1000)
                    .outputItems(dust, CeriumOxide, 4)
                    .outputFluids(ConcentratedRareEarthChlorideSolution.getFluid(1000))
                    .duration(20)
                    .EUt(491520)
                    .save(book.output());
            book.recipe(RARE_EARTH_CENTRIFUGAL_RECIPES, "samarium_chloride_concentrate_solution67")
                    .inputFluids(SamariumChlorideConcentrateSolution, 1000)
                    .outputItems(dust, SamariumOxide, 4)
                    .outputFluids(ConcentratedRareEarthChlorideSolution.getFluid(1000))
                    .duration(20)
                    .EUt(491520)
                    .save(book.output());
            book.recipe(RARE_EARTH_CENTRIFUGAL_RECIPES, "samarium_chloride_concentrate_solution69")
                    .inputFluids(EnrichedRareEarthChlorideSolution, 1000)
                    .outputFluids(DilutedRareEarthChlorideSolution.getFluid(1000))
                    .outputItems(dustSmall, LanthanumOxide, 1)
                    .outputItems(dustSmall, PraseodymiumOxide, 1)
                    .outputItems(dustSmall, NeodymiumOxide, 1)
                    .outputItems(dustSmall, CeriumOxide, 1)
                    .outputItems(dustSmall, EuropiumOxide, 1)
                    .outputItems(dustSmall, GadoliniumOxide, 1)
                    .outputItems(dustSmall, SamariumOxide, 1)
                    .outputItems(dustSmall, TerbiumOxide, 1)
                    .outputItems(dustSmall, DysprosiumOxide, 1)
                    .outputItems(dustSmall, HolmiumOxide, 1)
                    .outputItems(dustSmall, ErbiumOxide, 1)
                    .outputItems(dustSmall, ThuliumOxide, 1)
                    .outputItems(dustSmall, YtterbiumOxide, 1)
                    .outputItems(dustSmall, LutetiumOxide, 1)
                    .outputItems(dustSmall, ScandiumOxide, 1)
                    .outputItems(dustSmall, YttriumOxide, 1)
                    .outputItems(dustSmall, PromethiumOxide, 1)
                    .duration(20)
                    .EUt(491520)
                    .save(book.output());
            book.recipe(RARE_EARTH_CENTRIFUGAL_RECIPES, "samarium_chloride_concentrate_solution70")
                    .inputFluids(DilutedRareEarthChlorideSolution, 1000)
                    .outputFluids(RedMud.getFluid(1000))
                    .outputItems(dustSmall, LanthanumOxide, 1)
                    .outputItems(dustSmall, PraseodymiumOxide, 1)
                    .outputItems(dustSmall, NeodymiumOxide, 1)
                    .outputItems(dustSmall, CeriumOxide, 1)
                    .outputItems(dustSmall, EuropiumOxide, 1)
                    .outputItems(dustSmall, GadoliniumOxide, 1)
                    .outputItems(dustSmall, SamariumOxide, 1)
                    .outputItems(dustSmall, TerbiumOxide, 1)
                    .outputItems(dustSmall, DysprosiumOxide, 1)
                    .outputItems(dustSmall, HolmiumOxide, 1)
                    .outputItems(dustSmall, ErbiumOxide, 1)
                    .outputItems(dustSmall, ThuliumOxide, 1)
                    .outputItems(dustSmall, YtterbiumOxide, 1)
                    .outputItems(dustSmall, LutetiumOxide, 1)
                    .outputItems(dustSmall, ScandiumOxide, 1)
                    .outputItems(dustSmall, YttriumOxide, 1)
                    .outputItems(dustSmall, PromethiumOxide, 1)
                    .duration(20)
                    .EUt(491520)
                    .save(book.output());
        }
    }

    private record Resin(MaterialRegistryEntry metal, MaterialRegistryEntry fresh, MaterialRegistryEntry loaded) {}

    private static void extraction(RecipeBook book, Inputs inputs) {
        // Keep the index stable because both engraving machines share this order.
        Resin[] columns = {
                new Resin(Lanthanum, LanthanumExtractionNanoResin, LanthanumExtractedNanoResin),
                new Resin(Cerium, CeriumExtractionNanoResin, CeriumExtractedNanoResin),
                new Resin(Praseodymium, PraseodymiumExtractionNanoResin, PraseodymiumExtractedNanoResin),
                new Resin(Neodymium, NeodymiumExtractionNanoResin, NeodymiumExtractedNanoResin),
                new Resin(Promethium, PromethiumExtractionNanoResin, PromethiumExtractedNanoResin),
                new Resin(Samarium, SamariumExtractionNanoResin, SamariumExtractedNanoResin),
                new Resin(Europium, EuropiumExtractionNanoResin, EuropiumExtractedNanoResin),
                new Resin(Gadolinium, GadoliniumExtractionNanoResin, GadoliniumExtractedNanoResin),
                new Resin(Terbium, TerbiumExtractionNanoResin, TerbiumExtractedNanoResin),
                new Resin(Dysprosium, DysprosiumExtractionNanoResin, DysprosiumExtractedNanoResin),
                new Resin(Holmium, HolmiumExtractionNanoResin, HolmiumExtractedNanoResin),
                new Resin(Erbium, ErbiumExtractionNanoResin, ErbiumExtractedNanoResin),
                new Resin(Thulium, ThuliumExtractionNanoResin, ThuliumExtractedNanoResin),
                new Resin(Ytterbium, YtterbiumExtractionNanoResin, YtterbiumExtractedNanoResin),
                new Resin(Lutetium, LutetiumExtractionNanoResin, LutetiumExtractedNanoResin),
                new Resin(Scandium, ScandiumExtractionNanoResin, ScandiumExtractedNanoResin),
                new Resin(Yttrium, YttriumExtractionNanoResin, YttriumExtractedNanoResin)
        };
        for (int i = 0; i < columns.length; i++) {
            Resin column = columns[i];
            String path = "make_extraction_nano_resin_" + i;
            if (inputs == null) {
                engrave(book.recipe(LARGE_CHEMICAL_RECIPES, path).inputItems(dust, Carbon), column)
                        .save(book.output());
            } else {
                engrave(book.recipe(LASER_ENGRAVER_RECIPES, path).inputItems(inputs.nanites(), Carbon), column)
                        .addData("special", true).save(book.output());
                engrave(book.recipe(inputs.engravingArray(), path).inputItems(inputs.nanites(), Carbon), column)
                        .save(book.output());
            }
            book.recipe(LARGE_CHEMICAL_RECIPES, "extraction_nano_resin_a_" + i)
                    .inputFluids(column.fresh, 1000).inputFluids(ConcentratedRareEarthChlorideSolution, 1000)
                    .outputFluids(EnrichedRareEarthChlorideSolution.getFluid(1000))
                    .outputFluids(column.loaded.getFluid(1000)).duration(20).EUt(491520).save(book.output());
            book.recipe(LARGE_CHEMICAL_RECIPES, "extraction_nano_resin_b_" + i)
                    .inputFluids(column.fresh, 1000).inputFluids(EnrichedRareEarthChlorideSolution, 1000)
                    .outputFluids(DilutedRareEarthChlorideSolution.getFluid(1000))
                    .outputFluids(column.loaded.getFluid(1000)).duration(80).EUt(491520).save(book.output());
            book.recipe(LARGE_CHEMICAL_RECIPES, "extraction_nano_resin_c_" + i)
                    .inputFluids(column.fresh, 1000).inputFluids(DilutedRareEarthChlorideSolution, 1000)
                    .outputFluids(column.loaded.getFluid(1000)).duration(320).EUt(491520).save(book.output());
            book.recipe(ELECTROLYZER_RECIPES, "break_down_extracted_nano_resin_" + i)
                    .inputFluids(column.loaded, 1000).outputItems(dust, column.metal)
                    .outputFluids(column.fresh.getFluid(1000)).outputFluids(Chlorine.getFluid(3000))
                    .duration(100).EUt(122880).save(book.output());
        }
    }

    private static GTRecipeBuilder engrave(GTRecipeBuilder recipe, Resin column) {
        return recipe.notConsumable(lens, NetherStar, 1)
                .inputFluids(column.metal, 4000).inputFluids(P507, 4000).outputFluids(column.fresh.getFluid(1000))
                .duration(1200).EUt(491520);
    }

    public interface Inputs {
        MaterialRegistryEntry adamantineCompounds();
        GTRecipeTypeEntry engravingArray();
        MaterialRegistryEntry fluorite();
        TagPrefixEntry nanites();
        MaterialRegistryEntry rareEarthMetal();
        MaterialRegistryEntry zircon();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        base(book);
        extraction(book, inputs);
        book.recipe(CENTRIFUGE_RECIPES, "red_zircon_powder4")
                .inputItems(dust, RedZirconPowder, 4)
                .outputItems(dust, inputs.zircon(), 3)
                .outputItems(dust, RedGranite, 2)
                .duration(320)
                .EUt(90)
                .save(book.output());
        var REACTION_FURNACE_RECIPES = book.machine(ChemicalProcess.REACTION_FURNACE);
        if (REACTION_FURNACE_RECIPES != null) {
            book.recipe(REACTION_FURNACE_RECIPES, "samarium_terbium_mixture_powder63")
                    .inputItems(dust, FluorinatedSamariumConcentratePowder, 4)
                    .inputItems(dust, Calcium, 4)
                    .outputItems(dust, Holmium, 1)
                    .outputItems(dust, SamariumTerbiumMixturePowder, 4)
                    .outputItems(dust, inputs.fluorite(), 12)
                    .duration(200)
                    .EUt(1920)
                    .blastFurnaceTemp(1200)
                    .save(book.output());
        }
        var RARE_EARTH_CENTRIFUGAL_RECIPES = book.machine(ChemicalProcess.RARE_EARTH_CENTRIFUGAL);
        if (RARE_EARTH_CENTRIFUGAL_RECIPES != null) {
            book.recipe(RARE_EARTH_CENTRIFUGAL_RECIPES, "adamantine_compounds_dust")
                    .inputItems(TagPrefix.dust, NaquadahContainRareEarth)
                    .chancedOutput(TagPrefix.dust, inputs.adamantineCompounds(), 5000)
                    .outputItems(TagPrefix.dust, GTMaterials.EnrichedNaquadahSulfate, 6)
                    .outputItems(TagPrefix.dust, GTMaterials.NaquadriaSulfate, 6)
                    .EUt(7864320)
                    .duration(200)
                    .save(book.output());
            book.recipe(RARE_EARTH_CENTRIFUGAL_RECIPES, "rare_earth_centrifugal")
                    .inputItems(TagPrefix.dust, inputs.rareEarthMetal())
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Lanthanum)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Cerium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Neodymium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Promethium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Samarium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Europium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Praseodymium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Gadolinium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Terbium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Dysprosium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Holmium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Erbium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Thulium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Ytterbium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Scandium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Lutetium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Yttrium)
                    .EUt(491520)
                    .duration(200)
                    .save(book.output());
        }
    }
}
