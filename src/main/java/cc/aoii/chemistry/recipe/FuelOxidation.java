// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.

package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.electrochemistry.*;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.Nullable;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.function.Consumer;

import static cc.aoii.chemistry.reaction.SpecialReaction.Process.FUEL_OXIDATION;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.COMBUSTION_GENERATOR_FUELS;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.GAS_TURBINE_FUELS;

/** Recover each fuel's energy from its generator recipe in the current reload. */
public final class FuelOxidation {
    private FuelOxidation() {}

    /** Pass every original recipe through once. Discard the collected inputs at the end of this reload. */
    static void standalone(RecipeBook book, String energyKey, Consumer<RecipeOutput> nativeFuels) {
        var generators = new ArrayList<GTRecipe>();
        nativeFuels.accept(new RecipeOutput() {
            @Override public Advancement.Builder advancement() { return book.output().advancement(); }
            @Override public void includeRootAdvancement() { book.output().includeRootAdvancement(); }

            @Override
            public void accept(ResourceKey<Recipe<?>> key, Recipe<?> recipe, @Nullable AdvancementHolder advancement,
                               ICondition... conditions) {
                if (recipe instanceof GTRecipe fuel && (fuel.recipeType == COMBUSTION_GENERATOR_FUELS.get()
                        || fuel.recipeType == GAS_TURBINE_FUELS.get())) generators.add(fuel);
                book.output().accept(key, recipe, advancement, conditions);
            }
        });
        register(book, energyKey, generators, 1, Map.of());
    }

    public static void register(RecipeBook book, String energyKey, Iterable<GTRecipe> generators, int multiplier,
                                Map<String, FuelCellFuel> additional) {
        var type = book.machine(ChemicalProcess.FUEL_CELL_ENERGY_ABSORPTION);
        if (type == null || multiplier <= 0) return;
        var seen = new HashSet<String>();
        var cap = FluidRecipeCapability.CAP;
        for (var generator : generators) {
            var inputs = generator.getInputContents(cap);
            if (inputs.isEmpty()) continue;
            var input = cap.of(inputs.getFirst().content());
            if (input.amount() <= 0) continue;
            // A shared tag may list a foreign fluid before the member with a known composition.
            for (var holder : input.ingredient().fluids()) {
                String id = BuiltInRegistries.FLUID.getKey(holder.value()).toString();
                var fuel = additional.getOrDefault(id, FuelCellFuel.find(id));
                if (fuel == null) continue;
                if (!seen.add(id)) break;
                long total = Math.multiplyExact(generator.getOutputEUt().getTotalEU(), generator.duration);
                long scaled = Math.multiplyExact(total, multiplier);
                if (scaled > 0) {
                    reaction(book, type, energyKey, fuel, Math.multiplyExact(scaled, fuel.amount()) / input.amount());
                    // 1000 mB UDMH + oxygen produces 3000 mB of rocket fuel.
                    if (id.equals("gtceu:rocket_fuel") && seen.add("gtceu:dimethylhydrazine")) {
                        reaction(book, type, energyKey, FuelCellFuel.find("gtceu:dimethylhydrazine"),
                                Math.multiplyExact(scaled, 3000) / input.amount());
                    }
                }
                break;
            }
        }
    }

    static void reaction(RecipeBook book, GTRecipeTypeEntry type, String energyKey, FuelCellFuel fuel, long energy) {
        if (energy <= 0) return;
        var fluid = BuiltInRegistries.FLUID.getValue(Identifier.parse(fuel.fluidId()));
        var half = HalfReaction.builder(ElectrolyteType.WATER).fuel(true)
                .ions(new IonAmount(Ions.PROTON, fuel.protons()));
        if (fuel.chlorine() > 0) half.ions(new IonAmount(Ions.CHLORIDE, fuel.chlorine()));
        var recipe = special(FUEL_OXIDATION, type, fuel.fluidId().replace(':', '_'), 20, 1)
                .parameter(HalfReaction.KEY, HalfReaction.encode(half.build()))
                .feed(new FluidStack(fluid, Math.toIntExact(fuel.amount())))
                .parameter(energyKey, energy);
        long water = fuel.water();
        if (water > 0) recipe.feed(Water.getFluid(Math.toIntExact(water * 100)));
        if (water < 0) recipe.yieldFluid(Water.getFluid(Math.toIntExact(-water * 100)));
        if (fuel.carbon() > 0) recipe.yieldFluid(CarbonDioxide.getFluid(Math.toIntExact(fuel.carbon() * 100)));
        if (fuel.sulfur() > 0) recipe.yieldFluid(SulfurDioxide.getFluid(Math.toIntExact(fuel.sulfur() * 100)));
        if (fuel.nitrogen() > 0) recipe.yieldFluid(Nitrogen.getFluid(Math.toIntExact(fuel.nitrogen() * 50)));
        if (fuel.helium() > 0) recipe.yieldFluid(Helium.getFluid(Math.toIntExact(fuel.helium() * 100)));
        switch (fuel.fluidId()) {
            case "gtceu:coal_gas" -> recipe.yieldFluid(Creosote.getFluid(Math.toIntExact(fuel.amount() / 25)));
            case "gregtech_chemistry:explosivehydrazine" ->
                    recipe.yieldItem(TagPrefix.dustTiny, Saltpeter, Math.toIntExact(fuel.amount() * 2 / 1000));
        }
        recipe.register(book);
    }
}
