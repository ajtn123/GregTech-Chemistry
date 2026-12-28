// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;

import java.util.function.Function;

/**
 * A reload-scoped recipe writer. The pack supplies its own recipe IDs, filtering output and machine types.
 * A missing machine omits only the routes that require it.
 */
public record RecipeBook(RecipeOutput output, String namespace, Function<ChemicalProcess, GTRecipeTypeEntry> machines) {
    public GTRecipeTypeEntry machine(ChemicalProcess machine) {
        return machines.apply(machine);
    }

    public GTRecipeBuilder recipe(GTRecipeTypeEntry type, String path) {
        return type.recipeBuilder(Identifier.fromNamespaceAndPath(namespace, path));
    }

    static void standalone(RecipeBook book) {
        BrineProcessing.register(book);
        MembraneProcessing.register(book);
        PlatinumGroup.register(book);
        RareEarthProcessing.register(book);
        ChemicalReactions.register(book);
        ChemicalBaths.register(book);
        VaporDeposition.register(book);
        Electrolysis.register(book);
        Cracking.register(book);
        Distillation.register(book);
        WaterPurification.register(book);
        Petrochemistry.register(book);
        Polymerization.register(book);
        ReactionFurnace.register(book);
        FuelRefining.register(book);
        Dissolution.register(book);
        Dehydration.register(book);
        Evaporation.register(book);
        GasCompression.register(book);
        Electroplating.register(book);
        Centrifugation.register(book);
        Autoclaving.register(book);
        Fermentation.register(book);
        Heating.register(book);
        Mixing.register(book);
        NaquadahProcessing.register(book);
        MineralSeparation.register(book);
        SteamCracking.register(book);
    }
}
