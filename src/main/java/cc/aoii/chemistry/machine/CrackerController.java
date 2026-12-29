// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

/** Warm-up advances only on completed batches. Searching or rejecting a recipe cannot heat the cracker. */
public final class CrackerController {
    public static final CrackingCurve CURVE = new CrackingCurve(450, 1200, 450, 40, 95);
    private int completed;

    public GTRecipe prepare(GTRecipe source, int kelvin, long runningTicks) {
        if (runningTicks == 0) reset();
        return Refinery.crack(CURVE, source, kelvin, completed);
    }

    public void finish(RecipeLogic logic) {
        // GT8 also calls afterWorking when cancelling a job.
        if (logic.getDuration() > 0 && logic.getProgress() >= logic.getDuration()) {
            completed = Math.min(CURVE.warmupBatches(), completed + 1);
        }
    }

    public void stop(RecipeLogic logic) {
        reset();
        // A fresh search may otherwise reuse the previous hot fraction split.
        // Leave any paid charge alone. Continuous cycles reapply the modifier at delivery.
        logic.markLastRecipeDirty();
    }

    public void reset() {
        completed = 0;
    }
}
