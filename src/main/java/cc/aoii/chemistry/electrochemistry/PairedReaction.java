// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.reaction.ElectrodeProgram;
import cc.aoii.chemistry.recipe.ReactionRecipes;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;

import java.util.ArrayList;

/** The two demands must remain distinct for machines with separate input hatches. */
public record PairedReaction(GTRecipe left, GTRecipe right, GTRecipe combined) {
    public record Electrode(GTRecipe recipe, HalfReaction reaction) {
        GTRecipe scaled(long times) {
            return recipe.copy(ContentModifier.multiplier(times), false);
        }
    }

    public static PairedReaction pair(Electrode a, Electrode b, IonMembrane membrane, GTRecipeTypeEntry type,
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
        long u = left.getInputEUt().getTotalEU();
        long v = right.getInputEUt().getTotalEU();
        long work = Math.addExact(Math.multiplyExact(u, left.duration), Math.multiplyExact(v, right.duration));
        long duration = charging ? 20 : work / Math.max(1, Math.addExact(u, v) / 2);
        long draw = charging ? 2 : Math.addExact(u / x, v / y);
        var output = type.recipeBuilder(Chemistry.id("paired/" + left.id.getPath() + "/" + right.id.getPath()))
                .addData(GTRecipe.WAIT_FOR_OUTPUTS, true)
                .duration(Math.max(1, (int) (duration * membrane.durationMultiplier())))
                .EUt(Math.max(1, (long) ((draw / 2) * membrane.euMultiplier())));

        var products = CellProducts.collect(first.transfer(), second.transfer(), ratio, membrane.type());
        ReactionRecipes.outputs(output, ElectrodeProgram.byproducts(products));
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
