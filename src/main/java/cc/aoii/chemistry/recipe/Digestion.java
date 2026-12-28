// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.item.ChemicalForms;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.Catalysts.*;
import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.RareEarths.*;
import static cc.aoii.chemistry.material.Refining.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Digestion {
    private Digestion() {}

    public static void register(RecipeBook book) {
        reactions(book);
    }

    private static void reactions(RecipeBook book) {
        var DIGESTION_TREATMENT_RECIPES = book.machine(ChemicalProcess.DIGESTION_TREATMENT);
        if (DIGESTION_TREATMENT_RECIPES != null) {
            book.recipe(DIGESTION_TREATMENT_RECIPES, "rare_earth_oxide_dust")
                    .inputItems(TagPrefix.dust, SodiumOxide, 3)
                    .inputFluids(RareEarthChlorides, 1000)
                    .outputItems(TagPrefix.dust, RareEarthOxide)
                    .outputFluids(GTMaterials.SaltWater.getFluid(1000))
                    .EUt(1920)
                    .duration(800)
                    .blastFurnaceTemp(2580)
                    .save(book.output());
            book.recipe(DIGESTION_TREATMENT_RECIPES, "naquadah_contain_rare_earth_dust")
                    .inputItems(TagPrefix.dust, NaquadahContainRareEarthFluoride)
                    .inputFluids(GTMaterials.Hydrogen, 2000)
                    .outputItems(TagPrefix.dust, NaquadahContainRareEarth)
                    .outputFluids(GTMaterials.HydrofluoricAcid.getFluid(2000))
                    .EUt(491520)
                    .duration(800)
                    .blastFurnaceTemp(6800)
                    .save(book.output());
        }
        book.recipe(DISTILLATION_RECIPES, "diphenylmethane_diisocyanate_dust")
                .inputFluids(DiphenylmethanediisocyanateMixture, 1000)
                .outputItems(TagPrefix.dust, DiphenylmethaneDiisocyanate, 29)
                .outputFluids(GTMaterials.HydrochloricAcid.getFluid(5000))
                .EUt(1920)
                .duration(700)
                .save(book.output());
        book.recipe(DISTILLATION_RECIPES, "turpentine")
                .inputFluids(SteamCrackedTurpentine, 1000)
                .outputFluids(Turpentine.getFluid(1000))
                .outputFluids(GTMaterials.Naphtha.getFluid(900))
                .EUt(1920)
                .duration(400)
                .save(book.output());
        book.recipe(DISTILLATION_RECIPES, "rawradox")
                .inputFluids(RawRadox, 5000)
                .outputItems(TagPrefix.dust, GTMaterials.Ash, 5)
                .outputFluids(GTMaterials.HeavyOil.getFluid(600))
                .outputFluids(GTMaterials.Oil.getFluid(300))
                .outputFluids(GTMaterials.Creosote.getFluid(1000))
                .outputFluids(GTMaterials.Water.getFluid(1400))
                .outputFluids(GTMaterials.Bacteria.getFluid(50))
                .outputFluids(GTMaterials.FermentedBiomass.getFluid(50))
                .outputFluids(SuperHeavyRadox.getFluid(100))
                .outputFluids(HeavyRadox.getFluid(100))
                .outputFluids(DilutedXenoxene.getFluid(100))
                .outputFluids(LightRadox.getFluid(100))
                .outputFluids(SuperLightRadox.getFluid(100))
                .EUt(491520)
                .duration(800)
                .save(book.output());
        book.recipe(DISTILLATION_RECIPES, "dilutedxenoxene")
                .inputFluids(DilutedXenoxene, 1000)
                .outputItems(TagPrefix.dust, GTMaterials.Ash)
                .outputFluids(Xenoxene.getFluid(250))
                .outputFluids(LightRadox.getFluid(300))
                .EUt(491520)
                .duration(200)
                .save(book.output());
        book.recipe(DISTILLATION_RECIPES, "radox_gas")
                .inputFluids(CrackedRadox, 1000)
                .outputItems(TagPrefix.dust, GTMaterials.Ash)
                .outputFluids(RadoxGas.getFluid(100))
                .outputFluids(LightRadox.getFluid(200))
                .EUt(491520)
                .duration(600)
                .save(book.output());
        book.recipe(MIXER_RECIPES, "oleflex_catalyst_dust")
                .inputItems(dust, Platinum).inputItems(dust, Tin).inputItems(dust, Alumina, 7)
                .outputItems(dust, OleflexCatalyst, 9).cleanroom(CleanroomType.CLEANROOM)
                .duration(200).EUt(VA[EV]).save(book.output());

        var REACTION_FURNACE_RECIPES = book.machine(ChemicalProcess.REACTION_FURNACE);
        if (REACTION_FURNACE_RECIPES != null) {
            book.recipe(REACTION_FURNACE_RECIPES, "titanium_silicalite_1_dust")
                    .inputFluids(TitaniumTetrachloride, 500).inputFluids(SilicaGelBase, 1000)
                    .outputItems(dust, TS1, 12).outputItems(dust, Salt, 2)
                    .blastFurnaceTemp(5600).duration(600).EUt(VA[LuV]).save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "isobutylene")
                    .inputItems(ChemicalForms.CATALYST, ZnFeAlClCatalyst)
                    .inputItems(ChemicalForms.CATALYST, OleflexCatalyst)
                    .inputFluids(Butane, 1000)
                    .outputFluids(Isobutylene.getFluid(250)).outputFluids(Butene.getFluid(750))
                    .blastFurnaceTemp(4500).duration(200).EUt(VA[HV]).save(book.output());
        }

        book.recipe(LARGE_CHEMICAL_RECIPES, "propylene_oxide")
                .inputItems(ChemicalForms.CATALYST, TS1).notConsumableFluid(Methanol.getFluid(1000))
                .inputFluids(Propene, 1000).inputFluids(HydrogenPeroxide, 1000)
                .outputFluids(PropyleneOxide.getFluid(1000)).outputFluids(Water.getFluid(1000))
                .duration(200).EUt(VA[IV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "propylene_glycol")
                .inputFluids(PropyleneOxide, 1000).inputFluids(Water, 1000)
                .outputFluids(PropyleneGlycol.getFluid(1000))
                .duration(120).EUt(VA[EV]).save(book.output());
        var POLYMERIZATION_REACTOR_RECIPES = book.machine(ChemicalProcess.POLYMERIZATION_REACTOR);
        if (POLYMERIZATION_REACTOR_RECIPES != null) {
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polypropylene_glycol_425")
                    .notConsumable(dust, PotassiumHydroxide)
                    .inputFluids(PropyleneGlycol, 1000).inputFluids(PropyleneOxide, 6000)
                    .outputFluids(PolypropyleneGlycol425.getFluid(7200))
                    .duration(400).EUt(VA[IV]).save(book.output());
        }

        book.recipe(LARGE_CHEMICAL_RECIPES, "phosphine")
                .inputItems(dust, Phosphorus, 4).inputItems(dust, SodiumHydroxide, 9)
                .notConsumableFluid(Ethanol.getFluid(1000)).inputFluids(Water, 3000)
                .outputItems(dust, SodiumHypophosphite, 18).outputFluids(Phosphine.getFluid(1000))
                .duration(300).EUt(VA[IV]).save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "crude_diisobutylphosphine")
                .inputFluids(Isobutylene, 2000).inputFluids(Phosphine, 1000)
                .outputFluids(CrudeDiisobutylphosphine.getFluid(3000))
                .duration(300).EUt(VA[ZPM]).save(book.output());
        book.recipe(DISTILLATION_RECIPES, "diisobutylphosphine")
                .inputFluids(CrudeDiisobutylphosphine, 1250).outputFluids(Diisobutylphosphine.getFluid(1000))
                .duration(200).EUt(VA[LuV]).save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "sodium_diisobutyl_dithiophosphinate_solution")
                .inputItems(dust, Sulfur, 2).inputItems(dust, SodiumHydroxide, 3)
                .inputFluids(Diisobutylphosphine, 1000).inputFluids(Water, 12000)
                .outputFluids(SodiumDiisobutylDithiophosphinateSolution.getFluid(18000))
                .duration(240).EUt(VA[LuV]).save(book.output());
    }

    public interface Inputs {
        MaterialRegistryEntry rareEarthMetal();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        var DIGESTION_TREATMENT_RECIPES = book.machine(ChemicalProcess.DIGESTION_TREATMENT);
        if (DIGESTION_TREATMENT_RECIPES != null) {
            book.recipe(DIGESTION_TREATMENT_RECIPES, "rare_earth_metal_dust")
                    .inputItems(TagPrefix.dust, RareEarthOxide)
                    .inputFluids(GTMaterials.Hydrogen, 1000)
                    .outputItems(TagPrefix.dust, inputs.rareEarthMetal())
                    .outputFluids(GTMaterials.Water.getFluid(500))
                    .EUt(7680)
                    .duration(400)
                    .blastFurnaceTemp(1760)
                    .save(book.output());
        }
    }
}
