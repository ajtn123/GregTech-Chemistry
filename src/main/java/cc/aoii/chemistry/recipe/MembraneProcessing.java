// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.item.ChemicalForms;
import cc.aoii.chemistry.reaction.ReactionCatalog.Group;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import static cc.aoii.chemistry.reaction.SpecialReaction.Process.*;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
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
        ReactionRecipes.industrial(book, Group.MEMBRANE_ASSEMBLY);
    }

    public interface Inputs {
        MaterialRegistryEntry amberGoldNanoFusilli();
        MaterialRegistryEntry amprosium();
        MaterialRegistryEntry eschericiaColi();
        Item nafion();
        MaterialRegistryEntry tritiumNanonetLayer();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        special(MEMBRANE_TREATMENT, CHEMICAL_BATH_RECIPES, "nafion", 1200, VA[UV])
                .feed(ChemicalForms.ION_MEMBRANE, PerfluorosulfonicAcidPolytetrafluoroethyleneCopolymer)
                .feed(dustSmall, inputs.amprosium())
                .feedFluid(SulfuricAcid, 1000)
                .feedFluid(DistilledWater, 1000)
                .yieldItem(inputs.nafion())
                .room(CleanroomType.CLEANROOM)
                .register(book);
        special(MEMBRANE_TREATMENT, CHEMICAL_BATH_RECIPES, "amber_gold_nano_fusilli", 600, VA[IV])
                .feed(dust, SodiumCitrate)
                .feedFluid(TetrachloroauricAcidSilverNitratePremixSolution, 1000)
                .consumeChance(Dimethylformamide.getFluid(1000), 1000)
                .yieldItem(dust, inputs.amberGoldNanoFusilli(), 2)
                .register(book);
        // The dry succinic_acid_dust charge accepts the same two dust types and spends both.
        // Keep the wet recipe's original registration order, reusable tool and circuit-free lookup.
        var BIOCHEMICAL_REACTION_RECIPES = book.machine(ChemicalProcess.BIOCHEMICAL_REACTION);
        if (BIOCHEMICAL_REACTION_RECIPES != null) {
            special(FERMENTATION, BIOCHEMICAL_REACTION_RECIPES, "malic_acid", 400, VA[EV])
                    .using(dust, inputs.eschericiaColi())
                    .feed(dust, Sugar)
                    .feedFluid(Water, 1000)
                    .yieldItem(dust, MalicAcid)
                    .yieldFluid(Hydrogen.getFluid(1000))
                    .register(book);
        }
        var PHYSICAL_VAPOR_DEPOSITION_RECIPES = book.machine(ChemicalProcess.PHYSICAL_VAPOR_DEPOSITION);
        if (PHYSICAL_VAPOR_DEPOSITION_RECIPES != null) {
            special(DEPOSITION, PHYSICAL_VAPOR_DEPOSITION_RECIPES, "tritium_nanonet_layer_dust", 200, 30000L)
                    .consumeChance(new ItemStack(ChemicalHelper.getItem(TagPrefix.wireFine, CarbonNanotubes)), 8976)
                    .yieldItem(TagPrefix.dust, inputs.tritiumNanonetLayer())
                    .feedFluid(GTMaterials.Tritanium, 144)
                    .register(book);
        }
    }
}
