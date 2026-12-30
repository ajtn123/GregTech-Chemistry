// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.reaction.ElectrodeProgram;
import cc.aoii.chemistry.recipe.ReactionRecipes;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredientExtensions;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;

/** The two demands must remain distinct for machines with separate input hatches. */
public record PairedReaction(GTRecipe left, GTRecipe right, GTRecipe combined) {
    /** Marks the coating's single guaranteed bucket as the sink for any unused Animium. */
    public static final String SPENT_ROTOR_BATH = "gregtech_chemistry:spent_rotor_bath";

    // GT narrows a modified amount to int. Retained tools and chanced rows are copied only once.
    private static int limit(List<Content> rows, ToIntFunction<Object> size) {
        int limit = Integer.MAX_VALUE;
        for (var row : rows) {
            if (row.chance() >= row.maxChance()) {
                limit = Math.min(limit, ReactionBalance.stackLimit(size.applyAsInt(row.content())));
            }
        }
        return limit;
    }

    private static int limit(Map<RecipeCapability<?>, List<Content>> contents) {
        var items = ItemRecipeCapability.CAP;
        var fluids = FluidRecipeCapability.CAP;
        return Math.min(limit(contents.getOrDefault(items, List.of()), value -> items.of(value).count()),
                limit(contents.getOrDefault(fluids, List.of()), value -> fluids.of(value).amount()));
    }

    /** Bound further multiplication after balancing, including recombined products and both private feeds. */
    int stackLimit() {
        return Math.min(limit(combined.outputs), Math.min(limit(left.inputs), limit(right.inputs)));
    }

    public record Electrode(GTRecipe recipe, HalfReaction reaction) {
        GTRecipe scaled(long times) {
            if (times < 1 || times > limit(recipe.inputs) || times > limit(recipe.outputs)) return null;
            return recipe.copy(ContentModifier.multiplier(times), false);
        }

        private boolean retains(CellProducts products, Electrode other) {
            String spent = recipe.data.getStringOr(SPENT_ROTOR_BATH, "");
            if (spent.isEmpty() || !products.retainedByRotorBath(reaction.transfer(), other.reaction.transfer()))
                return false;
            var items = recipe.getOutputContents(ItemRecipeCapability.CAP);
            var fluids = recipe.getOutputContents(FluidRecipeCapability.CAP);
            if (items.size() != 1 || fluids.size() != 1) return false;
            var rotor = items.getFirst();
            var bath = fluids.getFirst();
            var coated = SizedIngredientExtensions.getItems(ItemRecipeCapability.CAP.of(rotor.content()));
            var waste = SizedIngredientExtensions.getFluids(FluidRecipeCapability.CAP.of(bath.content()));
            return rotor.chance() == rotor.maxChance() && bath.chance() == bath.maxChance() &&
                    coated.length == 1 && coated[0].getCount() == 1 && coated[0].is(GTItems.COATED_TURBINE_ROTOR.asItem()) &&
                    waste.length == 1 && waste[0].getAmount() == 1000 &&
                    spent.equals(BuiltInRegistries.FLUID.getKey(waste[0].getFluid()).toString());
        }
    }

    public static PairedReaction pair(Electrode a, Electrode b, IonMembrane membrane, GTRecipeTypeEntry type,
                                      String energyKey, boolean charging, boolean sharedInputs) {
        try {
            return assemble(a, b, membrane, type, energyKey, charging, sharedInputs);
        } catch (ArithmeticException outOfRange) {
            // A dense electrolyte can require more recombined water than a single GT output can express.
            // Reject this candidate without aborting the controller's search for other valid pairs.
            return null;
        }
    }

    private static PairedReaction assemble(Electrode a, Electrode b, IonMembrane membrane, GTRecipeTypeEntry type,
                                           String energyKey, boolean charging, boolean sharedInputs) {
        var first = a.reaction;
        var second = b.reaction;
        ReactionBalance ratio;
        int storage = 0;
        int percent = (int) Math.round(100 * membrane.efficiency());
        if (charging) {
            if (first.fuel() == second.fuel() || !first.permits(second, membrane.type())) return null;
            var fuel = first.fuel() ? a : b;
            var electrolyte = first.fuel() ? b : a;
            var batch = ReactionBalance.fuel(first.charge(), second.charge(), first.fuel(),
                    fuel.recipe.data.getLongOr(energyKey, 0), electrolyte.recipe.data.getLongOr(energyKey, 0),
                    percent);
            if (batch == null) return null;
            ratio = batch.balance();
            if (!first.canSupply(ratio.firstMultiplier(), second, ratio.secondMultiplier()) ||
                    !second.canSupply(ratio.secondMultiplier(), first, ratio.firstMultiplier())) return null;
            storage = batch.millibuckets();
        } else {
            ratio = first.transfer().pair(second.transfer(), membrane.type());
            if (ratio == null) return null;
        }
        long x = ratio.firstMultiplier();
        long y = ratio.secondMultiplier();

        // The electrolyte recipe is a one-mB template. Its fluid volume and ionic coefficient can differ.
        GTRecipe left = a.scaled(charging && !first.fuel() ? storage : x);
        GTRecipe right = b.scaled(charging && !second.fuel() ? storage : y);
        if (left == null || right == null) return null;
        long duration = 20;
        long draw = 2;
        if (!charging) {
            long firstDraw = a.recipe.getInputEUt().getTotalEU();
            long secondDraw = b.recipe.getInputEUt().getTotalEU();
            long u = Math.multiplyExact(firstDraw, x);
            long v = Math.multiplyExact(secondDraw, y);
            long work = Math.addExact(Math.multiplyExact(u, left.duration), Math.multiplyExact(v, right.duration));
            duration = work / Math.max(1, Math.addExact(u, v) / 2);
            draw = Math.addExact(firstDraw, secondDraw);
        }
        double ticks = duration * membrane.durationMultiplier();
        double power = (draw / 2) * membrane.euMultiplier();
        if (ticks > Integer.MAX_VALUE || power >= 0x1p63) return null;
        var products = CellProducts.collect(first.transfer(), second.transfer(), ratio, membrane.type());
        if (charging) {
            if (!products.storedCharge(first.transfer(), second.transfer(), ratio, percent)) return null;
        } else if (!products.remainder().isEmpty() && !a.retains(products, b) && !b.retains(products, a)) {
            return null;
        }
        var streams = ElectrodeProgram.byproducts(products);
        var output = type.recipeBuilder(Chemistry.id("paired/" + left.id.getPath() + "/" + right.id.getPath()))
                .addData(GTRecipe.WAIT_FOR_OUTPUTS, true)
                .duration(Math.max(1, (int) ticks))
                .EUt(Math.max(1, (long) power));
        ReactionRecipes.outputs(output, streams);
        GTRecipe result = output.build().copy();
        for (GTRecipe half : new GTRecipe[] {left, right}) {
            half.outputs.forEach((cap, rows) -> result.outputs.computeIfAbsent(cap, k -> new ArrayList<>()).addAll(rows));
            if (sharedInputs) {
                half.inputs.forEach((cap, rows) -> result.inputs.computeIfAbsent(cap, k -> new ArrayList<>()).addAll(rows));
            }
            result.conditions.addAll(half.conditions);
        }
        return new PairedReaction(left, right, result);
    }
}
