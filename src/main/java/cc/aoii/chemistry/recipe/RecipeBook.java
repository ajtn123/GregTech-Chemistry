// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.ReactionCatalog;
import cc.aoii.chemistry.reaction.ReactionCatalog.Conditions;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import cc.aoii.chemistry.reaction.Reactions;
import cc.aoii.chemistry.reaction.Species;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;

import java.util.function.Function;

/**
 * A reload-scoped recipe writer. The pack supplies its own recipe IDs, filtering output and machine types.
 * A missing machine omits only the routes that require it.
 */
public record RecipeBook(RecipeOutput output, String namespace, Function<ChemicalProcess, GTRecipeTypeEntry> machines,
                         Requirements requirements, ReactionCatalog catalog,
                         Function<Species.Form, TagPrefixEntry> prefixes) {
    @FunctionalInterface
    public interface Requirements {
        void apply(GTRecipeTypeEntry machine, String id, GTRecipeBuilder recipe, Conditions conditions);
    }

    public RecipeBook(RecipeOutput output, String namespace, Function<ChemicalProcess, GTRecipeTypeEntry> machines) {
        this(output, namespace, machines, (machine, id, recipe, conditions) -> {
            if (conditions.zeroGravity()) throw new IllegalStateException("Missing gravity integration for " + id);
        }, Reactions.standalone(), ReactionRecipes::itemPrefix);
    }

    public GTRecipeTypeEntry machine(ChemicalProcess machine) {
        return machines.apply(machine);
    }

    public GTRecipeBuilder recipe(GTRecipeTypeEntry type, String path) {
        return recipe(type, path, Conditions.NONE);
    }

    GTRecipeBuilder recipe(GTRecipeTypeEntry type, Route route) {
        return recipe(type, route.path(), route.conditions());
    }

    private GTRecipeBuilder recipe(GTRecipeTypeEntry type, String path, Conditions conditions) {
        var recipe = type.recipeBuilder(Identifier.fromNamespaceAndPath(namespace, path));
        requirements.apply(type, path, recipe, conditions);
        return recipe;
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
        Flotation.register(book);
        CrystalGrowth.register(book);
        VacuumDrying.register(book);
        Evaporation.register(book);
        GasCompression.register(book);
        Electroplating.register(book);
        Centrifugation.register(book);
        Autoclaving.register(book);
        Fermentation.register(book);
        Heating.register(book);
        Cooling.register(book);
        Mixing.register(book);
        NaquadahProcessing.register(book);
        MineralSeparation.register(book);
        Digestion.register(book);
        Desulfurization.register(book);
        HeatExchange.register(book);
        BiochemicalReactions.register(book);
        SteamCracking.register(book);
    }
}
