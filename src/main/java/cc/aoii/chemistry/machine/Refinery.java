// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.reaction.HeatRecovery;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;

import java.util.ArrayList;

public final class Refinery {
    private Refinery() {}

    /** Work on fresh contents. GT8 reuses the source recipe for later searches and different temperatures. */
    public static GTRecipe crack(CrackingCurve curve, GTRecipe recipe, int temperature, int batches) {
        var cap = FluidRecipeCapability.CAP;
        var products = recipe.getOutputContents(cap);
        if (products.size() != 2) return null;
        int severe = cap.of(products.getFirst().content()).amount();
        int light = cap.of(products.getLast().content()).amount();
        if (severe <= 0 || light <= 0) return null;
        var split = curve.split((long) severe + light, temperature, batches);
        if (split == null) return null;
        var changed = new ArrayList<Content>(2);
        // The split already has exact mB. Scaling 200 mB by 410 / 200 would truncate to 409.
        if (split.severe() > 0) changed.add(products.getFirst().copy(cap,
                ContentModifier.addition(split.severe() - severe)));
        if (split.light() > 0) changed.add(products.getLast().copy(cap,
                ContentModifier.addition(split.light() - light)));
        var result = recipe.copy();
        result.outputs.put(cap, changed);
        return result;
    }

    /** Keep the cooled feed and exactly one steam grade. A hot cycle starts after four full cycles. */
    public static GTRecipe exchange(GTRecipe source, long runningTicks) {
        var cap = FluidRecipeCapability.CAP;
        var streams = source.getOutputContents(cap);
        if (streams.size() != 3 || source.getInputContents(cap).size() != 2) return null;
        var cycle = source.copy();
        var products = new ArrayList<Content>(2);
        products.add(streams.getFirst());
        products.add(streams.get(HeatRecovery.warmedUp(runningTicks) ? 2 : 1));
        cycle.outputs.put(cap, products);
        cycle.duration = HeatRecovery.CYCLE_TICKS;
        return cycle;
    }

    public static boolean canDistill(int top, int bottom) {
        return top >= 0 && bottom >= 400;
    }

    public static double distillationDuration(int top, int bottom, long ticks) {
        if (!canDistill(top, bottom)) return 0;
        if (bottom == 400) return 1;
        double heat = (double) bottom * Math.clamp(ticks / 1000, 1, 2);
        return 800 * Math.sqrt(Math.max(1, top - 350)) / heat;
    }

    public static ModifierFunction distill(int top, int bottom, long ticks) {
        double multiplier = distillationDuration(top, bottom, ticks);
        if (multiplier == 0) return ModifierFunction.NULL;
        return recipe -> {
            var heated = recipe.copy();
            heated.tickInputs.remove(EURecipeCapability.CAP);
            heated.conditions.add(new ThermalTower.Baths());
            heated.duration = Math.max(1, (int) (recipe.duration * multiplier));
            return heated.copy(); // Recompute the cached EU/t after switching to thermal power.
        };
    }
}
