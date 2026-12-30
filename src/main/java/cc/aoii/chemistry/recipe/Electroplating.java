// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.reaction.SpecialReaction.Process.ELECTRODE;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
import static cc.aoii.chemistry.material.IndustrialGases.*;
import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.Solutions.*;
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
        for (var program : book.catalog().electrodes()) {
            if (program.requiresPack() && inputs == null) continue;
            var recipe = special(ELECTRODE, machine, program.path(), program.cost().ticks(), program.cost().euPerTick())
                    .half(program.transfer());
            switch (program.tool()) {
                case NONE -> {}
                case PLATINUM_PLATE -> recipe.using(ChemicalHelper.getItem(plate, Platinum));
                case CARBON_FIBER_PLATE -> recipe.using(GTItems.CARBON_FIBER_PLATE.asItem());
                case GRAPHENE_FOILS -> recipe.using(foil, Graphene, 16);
                case WORKPIECE, PACK_WORKPIECE -> {
                    workpiece(program.path(), recipe, inputs).register(book);
                    continue;
                }
            }
            recipe.feeds(program.inputs()).products(program.outputs()).register(book);
        }
    }

    /** Core supplies two workpiece bindings and the counterelectrodes for supercritical processing. */
    private static SpecialRecipe workpiece(String path, SpecialRecipe recipe, Inputs inputs) {
        return switch (path) {
            case "supercritical_carbon_dioxide" -> recipe
                    .feed(TagPrefix.dust, GTMaterials.ActivatedCarbon)
                    .yieldFluid(SupercriticalCarbonDioxide.getFluid(3000));
            case "titanium_nanotube_precursor" -> recipe
                    .feed(foil, Titanium, 16)
                    .using(foil, Platinum, 16)
                    .feed(DiethyleneGlycol.getFluid(96 * 16))
                    .feedFluid(AmmoniumBifluorideSolution, 1600)
                    .feedFluid(GTMaterials.DistilledWater, 1600)
                    .yieldItem(dust, TitaniumNanotubePrecursor)
                    .yieldFluid(DiethyleneGlycol.getFluid(72 * 16))
                    .yieldFluid(GTMaterials.HydrofluoricAcid.getFluid(72 * 16));
            case "eutron_reflector" -> recipe
                    .feed(TagPrefix.plate, GTMaterials.Ruridit)
                    .feed(TagPrefix.plateDouble, GTMaterials.TungstenCarbide, 2)
                    .yieldItem(GTItems.NEUTRON_REFLECTOR)
                    .feedFluid(GTMaterials.TinAlloy, 9216)
                    .yieldFluid(GTMaterials.TinAlloy.getFluid(4608));
            case "beryllium_plating" -> recipe
                    .feed(TagPrefix.plate, GTMaterials.Beryllium, 3)
                    .feedFluid(GTMaterials.Aluminium, 432)
                    .yieldFluid(GTMaterials.Beryllium.getFluid(144))
                    .yieldFluid(GTMaterials.Aluminium.getFluid(288));
            case "prussian_blue_copper_i_nanotubes_dust" -> recipe
                    .feed(TagPrefix.dust, GTMaterials.PrussianBlue)
                    .feed(TagPrefix.dust, GTMaterials.CupricOxide)
                    .yieldItem(TagPrefix.dust, PrussianBlueCopperINanotubes, 2)
                    .using(GTMaterials.DistilledWater.getFluid(1000));
            case "rhodium_plated_palladium_ingot" -> recipe
                    .feed(TagPrefix.plate, GTMaterials.Palladium, 6)
                    .feed(TagPrefix.dust, GTMaterials.AmmoniumChloride, 2)
                    .yieldItem(TagPrefix.ingot, GTMaterials.RhodiumPlatedPalladium, 8)
                    .using(GTMaterials.Water.getFluid(1000))
                    .yieldFluid(GTMaterials.Ammonia.getFluid(2000));
            case "rhodium_plating" -> recipe
                    .feed(TagPrefix.plate, GTMaterials.Rhodium)
                    .consumeChance(TrisHydrochlorideSolution.getFluid(1000), 20);
            case "emerald_plating" -> recipe
                    .using(TagPrefix.plate, GTMaterials.Platinum)
                    .feed(TagPrefix.dust, SodiumFluoride, 6)
                    .feed(TagPrefix.gem, GTMaterials.Emerald)
                    .yieldItem(TagPrefix.dust, GTMaterials.SiliconDioxide, 6)
                    .yieldItem(TagPrefix.dust, inputs.cryolite());
            case "nano_gold_deposited_carbon_nanotube_dust" -> recipe
                    .feed(TagPrefix.dust, inputs.etchedCarbonNanotube())
                    .yieldItem(TagPrefix.dust, inputs.nanoGoldDepositedCarbonNanotube())
                    .feedFluid(ChloroauricAcid, 1000);
            default -> throw new IllegalArgumentException("Unknown electrochemical workpiece " + path);
        };
    }
}
