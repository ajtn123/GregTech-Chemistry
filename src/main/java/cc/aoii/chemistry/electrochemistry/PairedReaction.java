// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

import cc.aoii.chemistry.Chemistry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import java.util.ArrayList;
import java.util.EnumMap;

import static cc.aoii.chemistry.electrochemistry.Ions.*;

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
        if (!first.permits(second, membrane.type())) return null;
        ReactionBalance ratio;
        int storage = 0;
        if (charging) {
            if (first.fuel() == second.fuel()) return null;
            var fuel = first.fuel() ? a : b;
            var electrolyte = first.fuel() ? b : a;
            var batch = ReactionBalance.fuel(first.charge(), second.charge(), first.fuel(),
                    fuel.recipe.data.getLongOr(energyKey, 0), electrolyte.recipe.data.getLongOr(energyKey, 0),
                    (int) Math.round(100 * membrane.efficiency()));
            if (batch == null) return null;
            ratio = batch.balance();
            storage = batch.millibuckets();
        } else {
            ratio = ReactionBalance.cross(first.charge(), second.charge());
            if (ratio == null) return null;
        }
        long x = ratio.firstMultiplier();
        long y = ratio.secondMultiplier();
        if (!first.canSupply(x, second, y) || !second.canSupply(y, first, x)) return null;

        // The electrolyte recipe is a one-mB template. Its fluid volume and ionic coefficient can differ.
        GTRecipe left = a.scaled(charging && !first.fuel() ? storage : x);
        GTRecipe right = b.scaled(charging && !second.fuel() ? storage : y);
        long u = left.getInputEUt().getTotalEU();
        long v = right.getInputEUt().getTotalEU();
        long work = Math.addExact(Math.multiplyExact(u, left.duration), Math.multiplyExact(v, right.duration));
        long duration = charging ? 20 : work / Math.max(1, Math.addExact(u, v) / 2);
        long draw = charging ? 2 : Math.addExact(u / x, v / y);
        var output = type.recipeBuilder(Chemistry.id("paired/" + left.id.getPath() + "/" + right.id.getPath()))
                .duration(Math.max(1, (int) (duration * membrane.durationMultiplier())))
                .EUt(Math.max(1, (long) ((draw / 2) * membrane.euMultiplier())));

        var products = new Products(membrane.type());
        first.contribute(products.net, x);
        second.contribute(products.net, y);
        int water = products.consume(PROTON, HYDROXIDE);
        int acid = products.consume(PROTON, CHLORIDE);
        int salt = products.consume(SODIUM, CHLORIDE);
        int base = products.consume(SODIUM, HYDROXIDE);
        if (water != 0) output.outputFluids(GTMaterials.Water.getFluid(Math.multiplyExact(water, 1000)));
        if (acid != 0) output.outputFluids(GTMaterials.HydrochloricAcid.getFluid(Math.multiplyExact(acid, 1000)));
        if (salt != 0) output.outputItems(TagPrefix.dust, GTMaterials.Salt, salt);
        if (base != 0) output.outputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide, base);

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

    private static final class Products {
        final EnumMap<Ions, Long> net = new EnumMap<>(Ions.class);
        final MembraneType membrane;

        Products(MembraneType membrane) {
            this.membrane = membrane;
        }

        int consume(Ions positive, Ions negative) {
            if (!membrane.permits(positive) && !membrane.permits(negative)) return 0;
            long amount = Math.min(net.getOrDefault(positive, 0L), net.getOrDefault(negative, 0L));
            if (amount <= 0) return 0;
            net.put(positive, net.get(positive) - amount);
            net.put(negative, net.get(negative) - amount);
            return Math.toIntExact(amount);
        }
    }
}
