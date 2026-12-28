// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.recipe.HeatExchange;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;

/** A stopped machine loses its warm-up, but a paid cycle keeps its selected output. */
public final class HeatExchangeLogic extends RecipeLogic {
    @Override
    public void findAndHandleRecipe() {
        // GT8 can retry the last modified recipe directly, including its old grade and parallel count.
        // Only a new search needs a fresh selection. Uninterrupted cycles already reapply modifiers.
        if (lastUnrolledRecipe != null && lastUnrolledRecipe.data.contains(HeatExchange.PROGRAM)) {
            markLastRecipeDirty();
        }
        super.findAndHandleRecipe();
    }
}
