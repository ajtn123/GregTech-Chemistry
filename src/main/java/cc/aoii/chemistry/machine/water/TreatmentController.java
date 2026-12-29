// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine.water;

import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import it.unimi.dsi.fastutil.objects.Object2BooleanRBTreeMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanSortedMap;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Comparator;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** One cycle per plant. Unit discovery, ownership and the source of power are supplied by the host machine. */
public final class TreatmentController<U extends TreatmentUnit> {
    private final Object2BooleanSortedMap<U> units = new Object2BooleanRBTreeMap<>(
            Comparator.<U>comparingLong(unit -> unit.multiple).reversed()
                    .thenComparingLong(unit -> unit.getBlockPos().asLong()));

    public Set<U> units() { return Collections.unmodifiableSet(units.keySet()); }
    public boolean selected(U unit) { return units.getBoolean(unit); }

    /** Preserve an attached unit's running state when a chunk is reloaded during a long cycle. */
    public void link(Iterable<U> formed, Predicate<U> available, Predicate<U> attached, Consumer<U> claim) {
        units.keySet().removeIf(unit -> !available.test(unit));
        for (var unit : formed) {
            if (!available.test(unit)) continue;
            boolean own = attached.test(unit);
            units.putIfAbsent(unit, own && unit.isRunning());
            if (!own) claim.accept(unit);
        }
    }

    public @Nullable GTRecipe prepare(long voltage) {
        long remaining = voltage;
        for (var entry : units.object2BooleanEntrySet()) {
            entry.setValue(false);
            U unit = entry.getKey();
            var logic = unit.getRecipeLogic();
            // A fresh plant cycle cannot certify an orphan's work. Only finish() settles a paid cycle.
            if (unit.isRunning()) {
                logic.resetRecipeLogic();
                continue;
            }
            if (!logic.isIdle() || unit.hasPendingOutputs()) continue;
            long cost = unit.prepare(remaining);
            if (cost <= 0 || cost > remaining) continue;
            remaining -= cost;
            entry.setValue(true);
        }
        if (voltage == remaining) return null;
        return GTRecipeBuilder.ofRaw().duration(Purification.CYCLE_TICKS).EUt(voltage - remaining).build();
    }

    public void start() {
        for (var entry : units.object2BooleanEntrySet()) {
            if (!entry.getBooleanValue()) continue;
            var unit = entry.getKey();
            var job = unit.getPreparedRecipe();
            var logic = unit.getRecipeLogic();
            logic.resetRecipeLogic();
            if (job != null) logic.setupRecipe(job);
            entry.setValue(logic.isWorking());
        }
    }

    public void tick(int progress) {
        for (var entry : units.object2BooleanEntrySet()) {
            if (!entry.getBooleanValue()) continue;
            var unit = entry.getKey();
            var logic = unit.getRecipeLogic();
            if (logic.getLastRecipe() == null) {
                entry.setValue(false);
                continue;
            }
            if (logic.isWaiting()) logic.setStatus(RecipeLogic.Status.WORKING);
            unit.onCycleTick();
            logic.setProgress(progress);
        }
    }

    public void pause() {
        for (var entry : units.object2BooleanEntrySet()) {
            if (entry.getBooleanValue()) entry.getKey().getRecipeLogic().setWaiting(null);
        }
    }

    public void finish() { end(true); }
    public void abort() { end(false); }

    private void end(boolean success) {
        for (var entry : units.object2BooleanEntrySet()) {
            if (!entry.getBooleanValue()) continue;
            var logic = entry.getKey().getRecipeLogic();
            if (success && logic.getLastRecipe() != null && logic.getMaxProgress() > 0 &&
                    logic.getProgress() >= logic.getMaxProgress()) logic.onRecipeFinish();
            else logic.resetRecipeLogic();
            entry.setValue(false);
        }
    }
}
