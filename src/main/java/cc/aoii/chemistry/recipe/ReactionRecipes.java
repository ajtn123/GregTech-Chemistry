// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.machine.Retort;
import cc.aoii.chemistry.machine.RetortCondition;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;
import cc.aoii.chemistry.reaction.ReactionCatalog.Plan;
import cc.aoii.chemistry.reaction.Species;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Locale;

import static cc.aoii.chemistry.reaction.InorganicReactions.CATALOG;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

/** Bind the same validated plans to the native recipe pass and the pack's reload-scoped recipe book. */
public final class ReactionRecipes {
    private ReactionRecipes() {}

    public static void base(RecipeOutput output) {
        // Do not emit a second large reactor copy. CHEMICAL_RECIPES already does that on save.
        nativeRecipes(output, REACTOR, CHEMICAL_RECIPES);
        nativeRecipes(output, LARGE_REACTOR, LARGE_CHEMICAL_RECIPES);
        nativeRecipes(output, MIXER, MIXER_RECIPES);
        nativeRecipes(output, CENTRIFUGE, CENTRIFUGE_RECIPES);
        nativeRecipes(output, ELECTROLYZER, ELECTROLYZER_RECIPES);
        nativeRecipes(output, DISTILLATION, DISTILLATION_RECIPES);
        nativeRecipes(output, BLAST_FURNACE, BLAST_RECIPES);
        for (var plan : CATALOG.routes(RETORT)) {
            var recipe = Retort.RECIPES.recipeBuilder(Chemistry.id(plan.route().path()));
            recipe.addCondition(new RetortCondition(plan.route().path()));
            write(plan, recipe, output);
        }
        Retort.crafting(output);
    }

    private static void nativeRecipes(RecipeOutput output, Equipment equipment, GTRecipeTypeEntry type) {
        for (var plan : CATALOG.routes(equipment)) {
            write(plan, type.recipeBuilder(plan.route().path()), output);
        }
    }

    static void industrial(RecipeBook book, Equipment equipment, GTRecipeTypeEntry type) {
        for (var plan : CATALOG.routes(equipment)) {
            write(plan, book.recipe(type, plan.route().path()), book.output());
        }
    }

    private static void write(Plan plan, GTRecipeBuilder recipe, RecipeOutput output) {
        var route = plan.route();
        recipe.addData("chemistry_reaction", plan.reaction());
        recipe.addData("chemistry_direction", route.direction().name().toLowerCase(Locale.ROOT));
        if (route.circuit() > 0) recipe.circuitMeta(route.circuit());
        if (route.coilKelvin() > 0) recipe.blastFurnaceTemp(route.coilKelvin());
        plan.equation().inputs().forEach((species, amount) -> {
            var material = material(species);
            if (species.form() == Species.Form.DUST) recipe.inputItems(dust, material, amount);
            else recipe.inputFluids(fluid(material, species, amount));
        });
        plan.equation().outputs().forEach((species, amount) -> {
            var material = material(species);
            if (species.form() == Species.Form.DUST) recipe.outputItems(dust, material, amount);
            else recipe.outputFluids(fluid(material, species, amount));
        });
        recipe.duration(route.cost().ticks()).EUt(route.cost().euPerTick()).save(output);
    }

    private static FluidStack fluid(Material material, Species species, int amount) {
        var phase = switch (species.form()) {
            case GAS -> FluidStorageKeys.GAS;
            case LIQUID -> FluidStorageKeys.LIQUID;
            case DUST -> throw new IllegalArgumentException("Expected a fluid for " + species.id());
        };
        var fluid = material.getFluid(phase, amount);
        if (fluid.isEmpty()) throw new IllegalStateException("Missing " + species.form() + " for " + species.id());
        return fluid;
    }

    private static Material material(Species species) {
        var material = GTRegistries.MATERIALS.getValue(Identifier.parse(species.id()));
        if (material == null) throw new IllegalStateException("Unbound reaction material " + species.id());
        return material;
    }
}
