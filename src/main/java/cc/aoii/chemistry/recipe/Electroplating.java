// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.electrochemistry.*;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.IndustrialGases.*;
import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Electroplating {
    private Electroplating() {}

    public static void register(RecipeBook book) {
        var ELECTROPLATING_RECIPES = book.machine(ChemicalProcess.ELECTROPLATING);
        if (ELECTROPLATING_RECIPES != null) {
            book.recipe(ELECTROPLATING_RECIPES, "hydrogen_oxidation")
                    .addData(HalfReaction.KEY, HalfReaction.encode(ElectrolyteType.WATER, new IonAmount(Ions.PROTON, 2)))
                    .inputFluids(Hydrogen, 1000).duration(200).EUt(30).save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "oxygen_reduction")
                    .addData(HalfReaction.KEY, HalfReaction.encode(ElectrolyteType.WATER, new IonAmount(Ions.HYDROXIDE, 4)))
                    .inputFluids(Oxygen, 1000).inputFluids(Water, 2000).duration(200).EUt(30).save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "oxygen_reduction_acidic")
                    .addData(HalfReaction.KEY, HalfReaction.encode(HalfReaction.builder(ElectrolyteType.WATER).requiredIons(new IonAmount(Ions.PROTON, 4)).build()))
                    .inputFluids(Oxygen, 1000).outputFluids(Water.getFluid(2000)).duration(200).EUt(30).save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "sodium_oxidation")
                    .addData(HalfReaction.KEY, HalfReaction.encode(ElectrolyteType.MOLTEN_SALT, new IonAmount(Ions.SODIUM, 1)))
                    .inputItems(dust, Sodium).duration(200).EUt(30).save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "chlorine_reduction")
                    .addData(HalfReaction.KEY, HalfReaction.encode(ElectrolyteType.WATER, new IonAmount(Ions.CHLORIDE, 2)))
                    .inputFluids(Chlorine, 1000).duration(200).EUt(30).save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "supercritical_carbon_dioxide")
                    .addData(HalfReaction.KEY, HalfReaction.encode(
                            HalfReaction.builder(ElectrolyteType.SUPERCRITICAL_FLUID)
                                    .requiredIons(new IonAmount(Ions.SUPERCRITICAL_OXYGEN, 2L))
                                    .build()))
                    .inputItems(TagPrefix.dust, GTMaterials.ActivatedCarbon)
                    .outputFluids(SupercriticalCarbonDioxide.getFluid(3000))
                    .EUt(400L)
                    .duration(100)
                    .save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "aniline")
                    .addData(HalfReaction.KEY, HalfReaction.encode(
                            HalfReaction.builder(ElectrolyteType.ORGANIC)
                                    .requiredIons(new IonAmount(Ions.PROTON, 6L))
                                    .build()))
                    .notConsumable(GTItems.CARBON_FIBER_PLATE.asItem())
                    .inputFluids(GTMaterials.Nitrobenzene.getFluid(1000))
                    .outputFluids(Aniline.getFluid(1000))
                    .EUt(40L)
                    .duration(10)
                    .save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "acetaldehyde")
                    .addData(HalfReaction.KEY, HalfReaction.encode(
                            HalfReaction.builder(ElectrolyteType.ORGANIC)
                                    .ions(new IonAmount(Ions.PROTON, 2L))
                                    .build()))
                    .notConsumable(ChemicalHelper.getItem(TagPrefix.plate, GTMaterials.Platinum))
                    .inputFluids(GTMaterials.Ethanol.getFluid(1000))
                    .outputFluids(Acetaldehyde.getFluid(1000))
                    .EUt(40L)
                    .duration(10)
                    .save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "titanium_nanotube_precursor")
                    .addData(HalfReaction.KEY, HalfReaction.encode(ElectrolyteType.ORGANIC, new IonAmount(Ions.PROTON, 2)))
                    .inputItems(foil, Titanium, 16)
                    .notConsumable(foil, Platinum, 16)
                    .inputFluids(DiethyleneGlycol.getFluid(96 * 16))
                    .inputFluids(AmmoniumBifluorideSolution, 1600)
                    .inputFluids(GTMaterials.DistilledWater, 1600)
                    .outputItems(dust, TitaniumNanotubePrecursor)
                    .outputFluids(DiethyleneGlycol.getFluid(72 * 16))
                    .outputFluids(GTMaterials.HydrofluoricAcid.getFluid(72 * 16))
                    .EUt(60)
                    .duration(5400)
                    .save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "eutron_reflector")
                    .addData(HalfReaction.KEY, HalfReaction.encode(
                            HalfReaction.builder(ElectrolyteType.MOLTEN_SALT)
                                    .requiredIons(new IonAmount(Ions.BERYLLIUM, 4L))
                                    .build()))
                    .inputItems(TagPrefix.plate, GTMaterials.Ruridit)
                    .inputItems(TagPrefix.plateDouble, GTMaterials.TungstenCarbide, 2)
                    .outputItems(GTItems.NEUTRON_REFLECTOR)
                    .inputFluids(GTMaterials.TinAlloy, 9216)
                    .outputFluids(GTMaterials.TinAlloy.getFluid(4608))
                    .EUt(7500L)
                    .duration(20)
                    .save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "beryllium_plating")
                    .addData(HalfReaction.KEY, HalfReaction.encode(
                            HalfReaction.builder(ElectrolyteType.MOLTEN_SALT)
                                    .ions(new IonAmount(Ions.BERYLLIUM, 2L))
                                    .build()))
                    .inputItems(TagPrefix.plate, GTMaterials.Beryllium, 3)
                    .inputFluids(GTMaterials.Aluminium, 432)
                    .outputFluids(GTMaterials.Beryllium.getFluid(144))
                    .outputFluids(GTMaterials.Aluminium.getFluid(288))
                    .EUt(120L)
                    .duration(4000)
                    .save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "bipyridine")
                    .addData(HalfReaction.KEY, HalfReaction.encode(ElectrolyteType.ORGANIC, new IonAmount(Ions.PROTON, 2)))
                    .notConsumable(TagPrefix.foil, GTMaterials.Graphene, 16)
                    .inputFluids(Pyridine, 2000)
                    .outputFluids(Bipyridine.getFluid(2000))
                    .EUt(400)
                    .duration(150)
                    .save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "hydroquinone")
                    .addData(HalfReaction.KEY, HalfReaction.encode(
                            HalfReaction.builder(ElectrolyteType.ORGANIC)
                                    .requiredIons(new IonAmount(Ions.PROTON, 2L))
                                    .build()))
                    .notConsumable(GTItems.CARBON_FIBER_PLATE.asItem())
                    .inputFluids(ParaBenzoquinone, 1000)
                    .outputFluids(Hydroquinone.getFluid(1000))
                    .EUt(120L)
                    .duration(4000)
                    .save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "tetrahydrofuran")
                    .addData(HalfReaction.KEY, HalfReaction.encode(
                            HalfReaction.builder(ElectrolyteType.ORGANIC)
                                    .requiredIons(new IonAmount(Ions.PROTON, 4L))
                                    .build()))
                    .notConsumable(GTItems.CARBON_FIBER_PLATE.asItem())
                    .inputFluids(Acetylene, 1000)
                    .inputFluids(GTMaterials.Formaldehyde, 2000)
                    .outputFluids(Tetrahydrofuran.getFluid(1000))
                    .EUt(480L)
                    .duration(120)
                    .save(book.output());
            book.recipe(ELECTROPLATING_RECIPES, "prussian_blue_copper_i_nanotubes_dust")
                    .addData(HalfReaction.KEY, HalfReaction.encode(
                            HalfReaction.builder(ElectrolyteType.WATER)
                                    .ions(new IonAmount(Ions.HYDROXIDE, 1L))
                                    .build()))
                    .inputItems(TagPrefix.dust, GTMaterials.PrussianBlue)
                    .inputItems(TagPrefix.dust, GTMaterials.CupricOxide)
                    .outputItems(TagPrefix.dust, PrussianBlueCopperINanotubes, 2)
                    .notConsumableFluid(GTMaterials.DistilledWater.getFluid(1000))
                    .EUt(400L)
                    .duration(150)
                    .save(book.output());
        }
    }
}
