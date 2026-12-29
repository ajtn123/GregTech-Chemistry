// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.reaction.ElectrodeProgram;
import cc.aoii.chemistry.recipe.ReactionRecipes;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/** The two demands must remain distinct for machines with separate input hatches. */
public record PairedReaction(GTRecipe left, GTRecipe right, GTRecipe combined) {
    public record Electrode(GTRecipe recipe, HalfReaction reaction) {
        // GT narrows the modified amount to int, silently saturating an oversized demand or product.
        // Retained tools and chanced rows are copied once by Content.copy regardless of the ratio.
        private static boolean fits(List<Content> rows, long times, ToIntFunction<Object> size) {
            for (var row : rows) {
                if (row.chance() >= row.maxChance() && !ReactionBalance.fitsStack(size.applyAsInt(row.content()), times))
                    return false;
            }
            return true;
        }

        GTRecipe scaled(long times) {
            if (times != 1) {
                var items = ItemRecipeCapability.CAP;
                var fluids = FluidRecipeCapability.CAP;
                if (!fits(recipe.getInputContents(items), times, value -> items.of(value).count()) ||
                        !fits(recipe.getOutputContents(items), times, value -> items.of(value).count()) ||
                        !fits(recipe.getInputContents(fluids), times, value -> fluids.of(value).amount()) ||
                        !fits(recipe.getOutputContents(fluids), times, value -> fluids.of(value).amount())) return null;
            }
            return recipe.copy(ContentModifier.multiplier(times), false);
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
        if (charging) {
            if (first.fuel() == second.fuel() || !first.permits(second, membrane.type())) return null;
            var fuel = first.fuel() ? a : b;
            var electrolyte = first.fuel() ? b : a;
            var batch = ReactionBalance.fuel(first.charge(), second.charge(), first.fuel(),
                    fuel.recipe.data.getLongOr(energyKey, 0), electrolyte.recipe.data.getLongOr(energyKey, 0),
                    (int) Math.round(100 * membrane.efficiency()));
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
