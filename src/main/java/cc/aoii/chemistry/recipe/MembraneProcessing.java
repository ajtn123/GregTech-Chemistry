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
        // The dry succinic_acid_dust charge accepts the same two dust types and spends both.
        // Keep the wet recipe's original registration order, reusable tool and circuit-free lookup.
        var BIOCHEMICAL_REACTION_RECIPES = book.machine(ChemicalProcess.BIOCHEMICAL_REACTION);
        if (BIOCHEMICAL_REACTION_RECIPES != null) {
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "malic_acid")
                    .notConsumable(dust, inputs.eschericiaColi())
                    .inputItems(dust, Sugar)
                    .inputFluids(Water, 1000)
                    .outputItems(dust, MalicAcid)
                    .outputFluids(Hydrogen.getFluid(1000))
                    .duration(400).EUt(VA[EV]).save(book.output());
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
