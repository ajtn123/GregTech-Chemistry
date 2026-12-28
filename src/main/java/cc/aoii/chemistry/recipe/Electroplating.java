// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.electrochemistry.HalfReaction;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import static cc.aoii.chemistry.material.IndustrialGases.*;
import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class Electroplating {
    private Electroplating() {}

    public interface Inputs {
        MaterialRegistryEntry cryolite();
        MaterialRegistryEntry etchedCarbonNanotube();
        MaterialRegistryEntry nanoGoldDepositedCarbonNanotube();
    }

    public static void register(RecipeBook book) {
        register(book, null);
    }

    public static void register(RecipeBook book, Inputs inputs) {
        var machine = book.machine(ChemicalProcess.ELECTROPLATING);
        if (machine == null) return;
        for (var program : CATALOG.electrodes()) {
            if (program.requiresPack() && inputs == null) continue;
            var recipe = book.recipe(machine, program.path())
                    .addData(HalfReaction.KEY, HalfReaction.encode(program.transfer()))
                    .duration(program.cost().ticks()).EUt(program.cost().euPerTick());
            switch (program.tool()) {
                case NONE -> {}
                case PLATINUM_PLATE -> recipe.notConsumable(ChemicalHelper.getItem(plate, Platinum));
                case CARBON_FIBER_PLATE -> recipe.notConsumable(GTItems.CARBON_FIBER_PLATE.asItem());
                case GRAPHENE_FOILS -> recipe.notConsumable(foil, Graphene, 16);
                case WORKPIECE, PACK_WORKPIECE -> {
                    workpiece(program.path(), recipe, inputs).save(book.output());
                    continue;
                }
            }
            ReactionRecipes.inputs(recipe, program.inputs());
            ReactionRecipes.outputs(recipe, program.outputs());
            recipe.save(book.output());
        }
    }

    /** Core supplies two workpiece bindings and the counterelectrodes for supercritical processing. */
    private static GTRecipeBuilder workpiece(String path, GTRecipeBuilder recipe, Inputs inputs) {
        return switch (path) {
            case "supercritical_carbon_dioxide" -> recipe
                    .inputItems(TagPrefix.dust, GTMaterials.ActivatedCarbon)
                    .outputFluids(SupercriticalCarbonDioxide.getFluid(3000));
            case "titanium_nanotube_precursor" -> recipe
                    .inputItems(foil, Titanium, 16)
                    .notConsumable(foil, Platinum, 16)
                    .inputFluids(DiethyleneGlycol.getFluid(96 * 16))
                    .inputFluids(AmmoniumBifluorideSolution, 1600)
                    .inputFluids(GTMaterials.DistilledWater, 1600)
                    .outputItems(dust, TitaniumNanotubePrecursor)
                    .outputFluids(DiethyleneGlycol.getFluid(72 * 16))
                    .outputFluids(GTMaterials.HydrofluoricAcid.getFluid(72 * 16));
            case "eutron_reflector" -> recipe
                    .inputItems(TagPrefix.plate, GTMaterials.Ruridit)
                    .inputItems(TagPrefix.plateDouble, GTMaterials.TungstenCarbide, 2)
                    .outputItems(GTItems.NEUTRON_REFLECTOR)
                    .inputFluids(GTMaterials.TinAlloy, 9216)
                    .outputFluids(GTMaterials.TinAlloy.getFluid(4608));
            case "beryllium_plating" -> recipe
                    .inputItems(TagPrefix.plate, GTMaterials.Beryllium, 3)
                    .inputFluids(GTMaterials.Aluminium, 432)
                    .outputFluids(GTMaterials.Beryllium.getFluid(144))
                    .outputFluids(GTMaterials.Aluminium.getFluid(288));
            case "prussian_blue_copper_i_nanotubes_dust" -> recipe
                    .inputItems(TagPrefix.dust, GTMaterials.PrussianBlue)
                    .inputItems(TagPrefix.dust, GTMaterials.CupricOxide)
                    .outputItems(TagPrefix.dust, PrussianBlueCopperINanotubes, 2)
                    .notConsumableFluid(GTMaterials.DistilledWater.getFluid(1000));
            case "rhodium_plated_palladium_ingot" -> recipe
                    .inputItems(TagPrefix.plate, GTMaterials.Palladium, 6)
                    .inputItems(TagPrefix.dust, GTMaterials.AmmoniumChloride, 2)
                    .outputItems(TagPrefix.ingot, GTMaterials.RhodiumPlatedPalladium, 8)
                    .notConsumableFluid(GTMaterials.Water.getFluid(1000))
                    .outputFluids(GTMaterials.Ammonia.getFluid(2000));
            case "rhodium_plating" -> recipe
                    .inputItems(TagPrefix.plate, GTMaterials.Rhodium)
                    .chancedInput(TrisHydrochlorideSolution.getFluid(1000), 20);
            case "emerald_plating" -> recipe
                    .notConsumable(TagPrefix.plate, GTMaterials.Platinum)
                    .inputItems(TagPrefix.dust, SodiumFluoride, 6)
                    .inputItems(TagPrefix.gem, GTMaterials.Emerald)
                    .outputItems(TagPrefix.dust, GTMaterials.SiliconDioxide, 6)
                    .outputItems(TagPrefix.dust, inputs.cryolite());
            case "nano_gold_deposited_carbon_nanotube_dust" -> recipe
                    .inputItems(TagPrefix.dust, inputs.etchedCarbonNanotube())
                    .outputItems(TagPrefix.dust, inputs.nanoGoldDepositedCarbonNanotube())
                    .inputFluids(ChloroauricAcid, 1000);
            default -> throw new IllegalArgumentException("Unknown electrochemical workpiece " + path);
        };
    }
}
