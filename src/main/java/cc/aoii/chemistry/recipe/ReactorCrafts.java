// SPDX-License-Identifier: LGPL-3.0-only
// Uses GregTech CEu's machine components (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import static com.gregtechceu.gtceu.api.GTValues.MV;
import static com.gregtechceu.gtceu.api.GTValues.ULV;
import static com.gregtechceu.gtceu.api.GTValues.VA;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.*;

/** A reactor per line, with the same physical components per machine in a factory batch. */
public final class ReactorCrafts {
    private ReactorCrafts() {}

    /** The wall and pipe casings supply the lining. The controller only needs MV hardware. */
    public static void large(RecipeOutput output) {
        VanillaRecipeHelper.addShapedRecipe(output, true, "large_chemical_reactor",
                GTMultiMachines.LARGE_CHEMICAL_REACTOR.asStack(), "CRC", "PMP", " H ",
                'C', CIRCUIT.get(MV), 'R', ChemicalHelper.get(TagPrefix.rotor, GTMaterials.Steel),
                'P', ChemicalHelper.get(TagPrefix.pipeNormalFluid, GTMaterials.Steel),
                'M', MOTOR.get(MV), 'H', HULL.get(MV));
    }

    public static void tiered(RecipeOutput output) {
        for (var entry : GTMachines.CHEMICAL_REACTOR) {
            if (entry == null) continue;
            var machine = entry.get();
            int tier = machine.getTier();
            register(output, GTCEu.id(machine.getName()), tier, machine.asStack(), MOTOR.get(tier), PIPE_REACTOR.get(tier));
        }
    }

    /** The pack supplies its own ULV machines and motor. GT8's motor component starts at LV. */
    public static void ulv(RecipeOutput output, Identifier id, ItemStack machine, ItemStack motor) {
        register(output, id, ULV, machine, motor, Blocks.GLASS.asItem());
    }

    private static void register(RecipeOutput output, Identifier id, int tier, ItemStack machine, Object motor, Object pipe) {
        var hull = HULL.get(tier);
        var rotor = ROTOR.get(tier);
        var cable = CABLE.get(tier);
        var circuit = CIRCUIT.get(tier);

        // GT's shaped recipe values the hardware for recycling and ignores circuit tags.
        // Keep the hardware quantities per reactor identical and register material data only once.
        VanillaRecipeHelper.addShapedRecipe(output, true, id, machine, "GR", "WE", "CM",
                'G', pipe, 'R', rotor, 'W', cable, 'E', motor, 'C', circuit, 'M', hull);
        ASSEMBLER_RECIPES.recipeBuilder(id.withSuffix("_batch"))
                .inputItems(hull, 4).inputItems(motor, 4).inputItems(rotor, 4)
                .inputItems(pipe, 4).inputItems(cable, 4).inputItems(circuit, 2)
                .outputItems(machine.copyWithCount(4))
                .duration(400).EUt(VA[tier]).save(output);
    }
}
