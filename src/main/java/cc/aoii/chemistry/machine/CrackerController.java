// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;

/** Warm-up advances only on completed batches. Searching or rejecting a recipe cannot heat the cracker. */
public final class CrackerController {
    public static final CrackingCurve CURVE = new CrackingCurve(450, 1200, 450, 40, 95);
    private int completed;

    public GTRecipe prepare(GTRecipe source, int kelvin, long runningTicks) {
        if (runningTicks == 0) reset();
        return Refinery.crack(CURVE, source, kelvin, completed);
    }

    public void finish() {
        completed = Math.min(CURVE.warmupBatches(), completed + 1);
    }

    public void reset() {
        completed = 0;
    }
}
